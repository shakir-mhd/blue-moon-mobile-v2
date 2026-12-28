package com.bluemoon.resort.ui.glass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.bluemoon.resort.R;

/**
 * Floating capsule/panel with Apple Liquid Glass styling:
 * <ul>
 *     <li>API 33+: Live blurred backdrop + subtle AGSL specular rim refraction shader.</li>
 *     <li>API 31–32: Live blurred backdrop via {@link RenderNode} + {@link RenderEffect}.</li>
 *     <li>API 24–30: Smooth translucent frosted-glass fallback with specular rim highlights.</li>
 * </ul>
 */
public class LiquidGlassContainer extends FrameLayout {

    private static final float BLUR_DOWNSCALE = 0.5f;

    // Subtle AGSL lens-rim refraction sheen for API 33+
    private static final String GLASS_SHEEN_AGSL =
            "uniform float2 iResolution;\n"
                    + "uniform float iCorner;\n"
                    + "half4 main(float2 fragCoord) {\n"
                    + "  float2 halfSize = max(iResolution * 0.5, float2(1.0));\n"
                    + "  float2 p = fragCoord - halfSize;\n"
                    + "  float r = clamp(iCorner, 1.0, min(halfSize.x, halfSize.y));\n"
                    + "  float2 q = abs(p) - (halfSize - float2(r));\n"
                    + "  float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n"
                    + "  float rim = smoothstep(-3.0, 0.0, dist) * (1.0 - smoothstep(0.0, 1.5, dist));\n"
                    + "  float inner = exp(dist * 0.14);\n"
                    + "  float ny = clamp(fragCoord.y / max(iResolution.y, 1.0), 0.0, 1.0);\n"
                    + "  float topLight = pow(1.0 - ny, 2.2);\n"
                    + "  float bottomBounce = pow(ny, 3.0) * 0.45;\n"
                    + "  half3 coolWhite = half3(0.96, 0.98, 1.0);\n"
                    + "  half3 warmGold = half3(0.92, 0.80, 0.56);\n"
                    + "  half3 rimCol = mix(coolWhite, warmGold, half(ny * 0.65));\n"
                    + "  float alpha = rim * (0.28 + 0.34 * topLight + 0.18 * bottomBounce)\n"
                    + "              + inner * (0.06 * topLight + 0.03 * bottomBounce);\n"
                    + "  return half4(rimCol * half(alpha), half(alpha));\n"
                    + "}\n";

    private final RectF boundsRect = new RectF();
    private final Path clipPath = new Path();
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final int[] tempSourceLoc = new int[2];
    private final int[] tempSelfLoc = new int[2];

    @Nullable
    private View backdropSource;
    private boolean isCapturingBackdrop = false;

    private float cornerRadiusPx;
    private float blurRadiusPx;
    private boolean pillShape = true;
    @ColorInt
    private int glassTintColor;
    @ColorInt
    private int fallbackTintColor;

    @Nullable
    private Object backdropRenderNode; // RenderNode on API 31+
    @Nullable
    private Object agslShader; // RuntimeShader on API 33+
    private boolean shaderFailed = false;

    @Nullable
    private ValueAnimator transitionRefreshAnimator;

    private final ViewTreeObserver.OnScrollChangedListener scrollChangedListener = this::invalidateBackdropIfLive;
    private final ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener = this::invalidateBackdropIfLive;

    private void invalidateBackdropIfLive() {
        if (backdropSource != null && isShown() && getWidth() > 0 && getHeight() > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                invalidate();
            }
        }
    }

    public LiquidGlassContainer(@NonNull Context context) {
        this(context, null);
    }

    public LiquidGlassContainer(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LiquidGlassContainer(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWillNotDraw(false);
        setClipChildren(true);
        setClipToPadding(false);

        float density = context.getResources().getDisplayMetrics().density;
        cornerRadiusPx = 28f * density;
        blurRadiusPx = 22f * density;
        glassTintColor = Color.argb(145, 12, 26, 48);      // Translucent deep-blue glass over live blur
        fallbackTintColor = Color.argb(218, 12, 26, 48);   // Frosted blue glass fallback (API 24–30)

        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.LiquidGlassContainer);
            try {
                cornerRadiusPx = ta.getDimension(R.styleable.LiquidGlassContainer_glassCornerRadius, cornerRadiusPx);
                blurRadiusPx = ta.getDimension(R.styleable.LiquidGlassContainer_glassBlurRadius, blurRadiusPx);
                pillShape = ta.getBoolean(R.styleable.LiquidGlassContainer_glassPillShape, true);
                glassTintColor = ta.getColor(R.styleable.LiquidGlassContainer_glassTintColor, glassTintColor);
                fallbackTintColor = ta.getColor(R.styleable.LiquidGlassContainer_glassFallbackTintColor, fallbackTintColor);
            } finally {
                ta.recycle();
            }
        }

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.25f * density);

        innerHighlightPaint.setStyle(Paint.Style.STROKE);
        innerHighlightPaint.setStrokeWidth(density);

        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                float r = getEffectiveCornerRadius(view.getWidth(), view.getHeight());
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
            }
        });
        setClipToOutline(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            initApi31RenderNode();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            initApi33Shader();
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private void initApi31RenderNode() {
        RenderNode node = new RenderNode("LiquidGlassBackdrop");
        node.setRenderEffect(RenderEffect.createBlurEffect(
                blurRadiusPx * BLUR_DOWNSCALE,
                blurRadiusPx * BLUR_DOWNSCALE,
                Shader.TileMode.CLAMP
        ));
        backdropRenderNode = node;
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private void initApi33Shader() {
        try {
            RuntimeShader shader = new RuntimeShader(GLASS_SHEEN_AGSL);
            agslShader = shader;
            shaderPaint.setShader(shader);
        } catch (Throwable ignored) {
            shaderFailed = true;
            agslShader = null;
        }
    }

    public void setBackdropSource(@Nullable View source) {
        this.backdropSource = source;
        invalidate();
    }

    public void setPillShape(boolean pillShape) {
        this.pillShape = pillShape;
        invalidateOutline();
        updateShaders(getWidth(), getHeight());
        invalidate();
    }

    private float getEffectiveCornerRadius(int w, int h) {
        float maxRadius = Math.min(w, h) * 0.5f;
        return pillShape ? maxRadius : Math.min(cornerRadiusPx, maxRadius);
    }

    /**
     * Temporarily refreshes the live blurred backdrop during a bounded transition window
     * (such as a fragment cross-fade) and then stops cleanly with zero idle redraw overhead.
     */
    public void refreshBackdropFor(long durationMs) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || backdropSource == null || durationMs <= 0L) {
            invalidate();
            return;
        }
        if (transitionRefreshAnimator != null) {
            transitionRefreshAnimator.cancel();
        }
        transitionRefreshAnimator = ValueAnimator.ofFloat(0f, 1f);
        transitionRefreshAnimator.setDuration(durationMs);
        transitionRefreshAnimator.addUpdateListener(anim -> invalidateBackdropIfLive());
        transitionRefreshAnimator.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewTreeObserver vto = getViewTreeObserver();
        vto.addOnScrollChangedListener(scrollChangedListener);
        vto.addOnGlobalLayoutListener(globalLayoutListener);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (transitionRefreshAnimator != null) {
            transitionRefreshAnimator.cancel();
            transitionRefreshAnimator = null;
        }
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto.isAlive()) {
            vto.removeOnScrollChangedListener(scrollChangedListener);
            vto.removeOnGlobalLayoutListener(globalLayoutListener);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropRenderNode instanceof RenderNode node) {
            node.discardDisplayList();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boundsRect.set(0f, 0f, w, h);
        clipPath.reset();
        float r = getEffectiveCornerRadius(w, h);
        clipPath.addRoundRect(boundsRect, r, r, Path.Direction.CW);
        updateShaders(w, h);
        invalidateOutline();
    }

    private void updateShaders(int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        sheenPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h,
                new int[]{
                        Color.argb(60, 255, 255, 255),
                        Color.argb(18, 255, 255, 255),
                        Color.argb(6, 255, 255, 255),
                        Color.argb(26, 213, 183, 128)
                },
                new float[]{0f, 0.36f, 0.72f, 1f},
                Shader.TileMode.CLAMP
        ));

        borderPaint.setShader(new LinearGradient(
                0f, 0f, w * 0.65f, h,
                new int[]{
                        Color.argb(135, 255, 255, 255),
                        Color.argb(52, 255, 255, 255),
                        Color.argb(36, 197, 154, 88),
                        Color.argb(95, 213, 183, 128)
                },
                new float[]{0f, 0.42f, 0.75f, 1f},
                Shader.TileMode.CLAMP
        ));

        innerHighlightPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h * 0.55f,
                new int[]{
                        Color.argb(72, 255, 255, 255),
                        Color.argb(0, 255, 255, 255)
                },
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !shaderFailed && agslShader instanceof RuntimeShader shader) {
            shader.setFloatUniform("iResolution", (float) w, (float) h);
            shader.setFloatUniform("iCorner", getEffectiveCornerRadius(w, h));
        }
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            super.dispatchDraw(canvas);
            return;
        }

        int save = canvas.save();
        canvas.clipPath(clipPath);

        boolean drewLiveBlur = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && backdropSource != null
                && canvas.isHardwareAccelerated()
                && !isCapturingBackdrop
                && backdropRenderNode instanceof RenderNode) {
            drewLiveBlur = drawLiveBlurredBackdrop(canvas, w, h, (RenderNode) backdropRenderNode);
        }

        // Translucent tint wash over live blur (or frosted fallback on API 24–30 / Layout Editor)
        tintPaint.setColor(drewLiveBlur ? glassTintColor : fallbackTintColor);
        canvas.drawRect(boundsRect, tintPaint);

        // Specular top-down sheen gradient
        canvas.drawRect(boundsRect, sheenPaint);

        // Optional AGSL edge-refraction rim glow (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !shaderFailed && agslShader != null) {
            canvas.drawRect(boundsRect, shaderPaint);
        }

        // Draw child views inside the glass capsule
        super.dispatchDraw(canvas);

        // Crisp curved glass rim & top inner highlight drawn above edges
        float r = getEffectiveCornerRadius(w, h);
        float halfStroke = borderPaint.getStrokeWidth() * 0.5f;
        canvas.drawRoundRect(halfStroke, halfStroke, w - halfStroke, h - halfStroke, r, r, borderPaint);

        float inset = borderPaint.getStrokeWidth() + innerHighlightPaint.getStrokeWidth() * 0.5f;
        canvas.drawRoundRect(inset, inset, w - inset, h - inset, Math.max(0f, r - inset), Math.max(0f, r - inset), innerHighlightPaint);

        canvas.restoreToCount(save);
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private boolean drawLiveBlurredBackdrop(@NonNull Canvas canvas, int w, int h, @NonNull RenderNode node) {
        View source = this.backdropSource;
        if (source == null || source.getWidth() == 0 || source.getHeight() == 0) {
            return false;
        }
        isCapturingBackdrop = true;
        try {
            source.getLocationOnScreen(tempSourceLoc);
            getLocationOnScreen(tempSelfLoc);
            float dx = tempSourceLoc[0] - tempSelfLoc[0];
            float dy = tempSourceLoc[1] - tempSelfLoc[1];

            int scaledW = Math.max(1, Math.round(w * BLUR_DOWNSCALE));
            int scaledH = Math.max(1, Math.round(h * BLUR_DOWNSCALE));
            node.setPosition(0, 0, scaledW, scaledH);

            Canvas recordCanvas = node.beginRecording(scaledW, scaledH);
            recordCanvas.drawColor(Color.parseColor("#0C1A30"));
            recordCanvas.scale(BLUR_DOWNSCALE, BLUR_DOWNSCALE);
            recordCanvas.translate(dx, dy);
            source.draw(recordCanvas);
            node.endRecording();

            int blurSave = canvas.save();
            canvas.scale(1f / BLUR_DOWNSCALE, 1f / BLUR_DOWNSCALE);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(blurSave);
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            isCapturingBackdrop = false;
        }
    }
}
