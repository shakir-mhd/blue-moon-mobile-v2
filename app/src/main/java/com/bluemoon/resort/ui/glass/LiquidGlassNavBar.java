package com.bluemoon.resort.ui.glass;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bluemoon.resort.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Floating iOS 26–inspired Liquid Glass bottom navigation bar in pure Java.
 * Supports a glossy sliding glass pill lens with spring overshoot, liquid stretch during travel,
 * interactive drag-to-scrub across tabs, icon pop animation, and haptic ticks.
 */
public class LiquidGlassNavBar extends LiquidGlassContainer {

    public interface OnTabSelectedListener {
        void onTabSelected(@IdRes int tabId);
    }

    private static final class TabSpec {
        final int id;
        final String label;
        final int iconRes;
        LinearLayout container;
        ImageView iconView;
        TextView labelView;

        TabSpec(@IdRes int id, String label, @DrawableRes int iconRes) {
            this.id = id;
            this.label = label;
            this.iconRes = iconRes;
        }
    }

    private final List<TabSpec> tabs = new ArrayList<>();
    private final LinearLayout rowLayout;

    private final Paint lensFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lensRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF lensRect = new RectF();

    private final float density;
    private final int touchSlop;
    private final int activeContentTint;
    private final int inactiveTint;

    private int selectedIndex = 0;
    private float lensCenterIndex = 0f;
    private float lensStretch = 1f;
    private float lensLiftScale = 1f;

    private boolean isDragging = false;
    private float touchDownX = 0f;
    private int lastHapticIndex = 0;

    @Nullable
    private ValueAnimator lensAnimator;
    @Nullable
    private ValueAnimator liftAnimator;
    @Nullable
    private OnTabSelectedListener listener;

    public LiquidGlassNavBar(@NonNull Context context) {
        this(context, null);
    }

    public LiquidGlassNavBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LiquidGlassNavBar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = context.getResources().getDisplayMetrics().density;
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        activeContentTint = ContextCompat.getColor(context, R.color.resort_blue_950);
        inactiveTint = ContextCompat.getColor(context, R.color.white_a75);

        setPillShape(true);
        setWillNotDraw(false);

        int padH = Math.round(6 * density);
        int padV = Math.round(5 * density);
        setPadding(padH, padV, padH, padV);

        lensRimPaint.setStyle(Paint.Style.STROKE);
        lensRimPaint.setStrokeWidth(1.1f * density);

        rowLayout = new LinearLayout(context);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setGravity(Gravity.CENTER_VERTICAL);
        addView(rowLayout, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        buildDefaultTabs(context);
        updateTabVisuals(0, false);
    }

    private void buildDefaultTabs(@NonNull Context context) {
        tabs.clear();
        tabs.add(new TabSpec(R.id.nav_home, context.getString(R.string.nav_home), R.drawable.ic_home));
        tabs.add(new TabSpec(R.id.nav_rooms, context.getString(R.string.nav_rooms), R.drawable.ic_hotel));
        tabs.add(new TabSpec(R.id.nav_pricing, context.getString(R.string.nav_pricing), R.drawable.ic_payments));
        tabs.add(new TabSpec(R.id.nav_amenities, context.getString(R.string.nav_amenities), R.drawable.ic_pool));
        tabs.add(new TabSpec(R.id.nav_contact, context.getString(R.string.nav_contact), R.drawable.ic_phone));

        rowLayout.removeAllViews();
        int iconSize = Math.round(21 * density);

        for (int i = 0; i < tabs.size(); i++) {
            final int index = i;
            TabSpec spec = tabs.get(i);

            LinearLayout item = new LinearLayout(context);
            item.setId(spec.id);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(spec.label);
            item.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);

            ImageView icon = new ImageView(context);
            icon.setImageResource(spec.iconRes);
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
            item.addView(icon, iconLp);

            TextView label = new TextView(context);
            label.setText(spec.label);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            label.setSingleLine(true);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            labelLp.topMargin = Math.round(2 * density);
            item.addView(label, labelLp);

            item.setOnClickListener(v -> selectIndex(index, true, true));

            spec.container = item;
            spec.iconView = icon;
            spec.labelView = label;

            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            rowLayout.addView(item, itemLp);
        }
    }

    public void setOnTabSelectedListener(@Nullable OnTabSelectedListener listener) {
        this.listener = listener;
    }

    public void setSelectedTabId(@IdRes int tabId, boolean animate) {
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).id == tabId) {
                selectIndex(i, animate, false);
                return;
            }
        }
    }

    @IdRes
    public int getSelectedTabId() {
        return tabs.get(selectedIndex).id;
    }

    private void selectIndex(int index, boolean animate, boolean notifyListener) {
        if (index < 0 || index >= tabs.size()) {
            return;
        }
        boolean changed = index != selectedIndex;
        selectedIndex = index;

        if (animate) {
            animateLensTo(index);
            if (changed) {
                AppleMotion.performTickHaptic(this);
            }
        } else {
            cancelLensAnimator();
            lensCenterIndex = index;
            lensStretch = 1f;
            invalidate();
        }

        updateTabVisuals(index, animate);

        if (notifyListener && changed && listener != null) {
            listener.onTabSelected(tabs.get(index).id);
        }
    }

    private void animateLensTo(float targetIndex) {
        cancelLensAnimator();
        float start = lensCenterIndex;
        float distance = Math.abs(targetIndex - start);
        if (distance < 0.01f) {
            lensCenterIndex = targetIndex;
            lensStretch = 1f;
            invalidate();
            return;
        }
        lensAnimator = ValueAnimator.ofFloat(0f, 1f);
        lensAnimator.setDuration(distance > 1.5f ? 380L : 300L);
        lensAnimator.setInterpolator(new OvershootInterpolator(0.9f));
        lensAnimator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            lensCenterIndex = start + (targetIndex - start) * t;
            // Liquid stretch peaks mid-flight then settles smoothly back to 1.0
            float clamped = Math.max(0f, Math.min(1f, t));
            lensStretch = 1f + (float) Math.sin(clamped * Math.PI) * Math.min(0.22f, 0.09f * distance);
            invalidate();
        });
        lensAnimator.start();
    }

    private void animateLift(boolean lifted) {
        if (liftAnimator != null) {
            liftAnimator.cancel();
        }
        float target = lifted ? 1.08f : 1f;
        liftAnimator = ValueAnimator.ofFloat(lensLiftScale, target);
        liftAnimator.setDuration(lifted ? 110L : 180L);
        liftAnimator.setInterpolator(lifted ? new DecelerateInterpolator() : new OvershootInterpolator(1.2f));
        liftAnimator.addUpdateListener(anim -> {
            lensLiftScale = (float) anim.getAnimatedValue();
            invalidate();
        });
        liftAnimator.start();
    }

    private void cancelLensAnimator() {
        if (lensAnimator != null) {
            lensAnimator.cancel();
            lensAnimator = null;
        }
    }

    private void updateTabVisuals(int activeIndex, boolean bounce) {
        for (int i = 0; i < tabs.size(); i++) {
            TabSpec spec = tabs.get(i);
            boolean active = (i == activeIndex);
            spec.container.setSelected(active);
            spec.iconView.setColorFilter(active ? activeContentTint : inactiveTint);
            spec.labelView.setTextColor(active ? activeContentTint : inactiveTint);
            spec.labelView.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            spec.iconView.setAlpha(active ? 1f : 0.85f);

            if (active && bounce) {
                spec.iconView.animate().cancel();
                spec.iconView.setScaleX(0.84f);
                spec.iconView.setScaleY(0.84f);
                spec.iconView.animate()
                        .scaleX(1.06f)
                        .scaleY(1.06f)
                        .setDuration(220L)
                        .setInterpolator(new OvershootInterpolator(2.2f))
                        .withEndAction(() -> spec.iconView.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(120L)
                                .start())
                        .start();
            } else {
                spec.iconView.setScaleX(1f);
                spec.iconView.setScaleY(1f);
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        lensFillPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h,
                new int[]{
                        Color.argb(245, 224, 194, 134),
                        Color.argb(232, 197, 154, 88)
                },
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        lensRimPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h,
                new int[]{
                        Color.argb(185, 255, 255, 255),
                        Color.argb(55, 255, 255, 255),
                        Color.argb(90, 255, 240, 200)
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        // Let LiquidGlassContainer draw blurred backdrop + tint + sheen + rim first
        super.dispatchDraw(canvas);
    }

    @Override
    protected boolean drawChild(@NonNull Canvas canvas, android.view.View child, long drawingTime) {
        // Draw the sliding luminous liquid glass lens right behind the tab icons/labels
        if (child == rowLayout && !tabs.isEmpty()) {
            drawSelectionLens(canvas);
        }
        return super.drawChild(canvas, child, drawingTime);
    }

    private void drawSelectionLens(@NonNull Canvas canvas) {
        int innerLeft = getPaddingLeft();
        int innerRight = getWidth() - getPaddingRight();
        int innerTop = getPaddingTop();
        int innerBottom = getHeight() - getPaddingBottom();

        float availableWidth = innerRight - innerLeft;
        float availableHeight = innerBottom - innerTop;
        if (availableWidth <= 0 || availableHeight <= 0) {
            return;
        }

        float slotW = availableWidth / tabs.size();
        float centerX = innerLeft + (lensCenterIndex + 0.5f) * slotW;
        float centerY = innerTop + availableHeight * 0.5f;

        float pillW = Math.min(availableWidth, (slotW - 4 * density) * lensStretch * lensLiftScale);
        float pillH = Math.min(getHeight() - 4 * density, availableHeight * lensLiftScale);

        float left = Math.max(innerLeft, centerX - pillW * 0.5f);
        float right = Math.min(innerRight, centerX + pillW * 0.5f);
        if (right - left < pillW) {
            if (left == innerLeft) {
                right = Math.min(innerRight, left + pillW);
            } else {
                left = Math.max(innerLeft, right - pillW);
            }
        }
        float top = centerY - pillH * 0.5f;
        float bottom = centerY + pillH * 0.5f;

        lensRect.set(left, top, right, bottom);
        float radius = pillH * 0.5f;

        // Luminous gold-ivory glass pill under active tab (matches dark icon for WCAG AA contrast)
        canvas.drawRoundRect(lensRect, radius, radius, lensFillPaint);

        // Crisp specular rim on the lens pill
        float halfStroke = lensRimPaint.getStrokeWidth() * 0.5f;
        lensRect.inset(halfStroke, halfStroke);
        canvas.drawRoundRect(lensRect, Math.max(0f, radius - halfStroke), Math.max(0f, radius - halfStroke), lensRimPaint);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            touchDownX = ev.getX();
            isDragging = false;
            lastHapticIndex = selectedIndex;
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (Math.abs(ev.getX() - touchDownX) > touchSlop) {
                isDragging = true;
                cancelLensAnimator();
                animateLift(true);
                return true;
            }
        }
        return super.onInterceptTouchEvent(ev);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_MOVE && isDragging) {
            float innerLeft = getPaddingLeft();
            float availableWidth = getWidth() - getPaddingLeft() - getPaddingRight();
            if (availableWidth > 0) {
                float slotW = availableWidth / tabs.size();
                float rawIndex = ((ev.getX() - innerLeft) / slotW) - 0.5f;
                lensCenterIndex = Math.max(0f, Math.min(tabs.size() - 1f, rawIndex));
                int hovered = Math.round(lensCenterIndex);
                if (hovered != lastHapticIndex) {
                    lastHapticIndex = hovered;
                    AppleMotion.performTickHaptic(this);
                    updateTabVisuals(hovered, false);
                }
                invalidate();
            }
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (isDragging) {
                isDragging = false;
                animateLift(false);
                int target = Math.max(0, Math.min(tabs.size() - 1, Math.round(lensCenterIndex)));
                selectIndex(target, true, true);
                return true;
            }
        }
        return super.onTouchEvent(ev);
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelLensAnimator();
        if (liftAnimator != null) {
            liftAnimator.cancel();
            liftAnimator = null;
        }
        super.onDetachedFromWindow();
    }
}
