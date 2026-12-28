package com.bluemoon.resort.ui.glass;

import android.annotation.SuppressLint;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bluemoon.resort.R;

/**
 * Pure-Java Apple-inspired motion, haptics, window blur, and floating-bar inset helpers.
 */
public final class AppleMotion {

    private static final float PRESSED_SCALE = 0.97f;
    private static final long PRESS_DOWN_MS = 90L;
    private static final long PRESS_UP_MS = 220L;
    private static final int PHONE_BAR_EXTRA_BOTTOM_DP = 104;
    private static final int TABLET_EXTRA_BOTTOM_DP = 28;
    private static final int DIALOG_BLUR_RADIUS_PX = 36;

    private AppleMotion() {
    }

    /**
     * Attaches subtle spring-like press scale feedback to a clickable card or button.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void attachPressScale(@Nullable View view) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate()
                        .scaleX(PRESSED_SCALE)
                        .scaleY(PRESSED_SCALE)
                        .setDuration(PRESS_DOWN_MS)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(PRESS_UP_MS)
                        .setInterpolator(new OvershootInterpolator(1.6f))
                        .start();
            }
            return false;
        });
    }

    /**
     * Plays a crisp subtle selection tick haptic if enabled on the device.
     */
    public static void performTickHaptic(@Nullable View view) {
        if (view == null) {
            return;
        }
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /**
     * Enables real cross-window frosted blur behind floating dialogs on Android 12+ (API 31+).
     */
    public static void applyDialogBackdropBlur(@Nullable Window window, float dimAmount) {
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.dimAmount = dimAmount;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            WindowManager wm = window.getWindowManager();
            boolean blurEnabled = wm != null && wm.isCrossWindowBlurEnabled();
            if (blurEnabled) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                lp.setBlurBehindRadius(DIALOG_BLUR_RADIUS_PX);
            }
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setAttributes(lp);
    }

    /**
     * Adds bottom padding to scrollable content so items scroll cleanly behind floating glass bars.
     */
    public static void applyFloatingScrollPadding(@NonNull View scrollable, @Nullable View hostRoot) {
        float density = scrollable.getResources().getDisplayMetrics().density;
        boolean hasFloatingBottomBar = hostRoot != null
                && hostRoot.findViewById(R.id.glass_bottom_nav) != null;
        int extraBottomPx = Math.round((hasFloatingBottomBar ? PHONE_BAR_EXTRA_BOTTOM_DP : TABLET_EXTRA_BOTTOM_DP) * density);

        int initialLeft = scrollable.getPaddingLeft();
        int initialTop = scrollable.getPaddingTop();
        int initialRight = scrollable.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(scrollable, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(initialLeft, initialTop, initialRight, bars.bottom + extraBottomPx);
            return insets;
        });
        ViewCompat.requestApplyInsets(scrollable);
    }

    /**
     * Adds extra top padding to header text groups when the floating glass top bar is visible.
     */
    public static void applyFloatingTopHeaderInset(@NonNull View headerTextGroup, @Nullable View hostRoot) {
        if (hostRoot == null || hostRoot.findViewById(R.id.top_bar_container) == null) {
            return;
        }
        float density = headerTextGroup.getResources().getDisplayMetrics().density;
        int extraTopPx = Math.round(72 * density);
        int initialLeft = headerTextGroup.getPaddingLeft();
        int initialTop = headerTextGroup.getPaddingTop();
        int initialRight = headerTextGroup.getPaddingRight();
        int initialBottom = headerTextGroup.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(headerTextGroup, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(initialLeft, initialTop + bars.top + extraTopPx, initialRight, initialBottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(headerTextGroup);
    }
}
