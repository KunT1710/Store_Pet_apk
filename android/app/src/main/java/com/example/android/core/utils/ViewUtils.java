package com.example.android.core.utils;

import android.app.Activity;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;

import java.util.Locale;

/**
 * Utility class for common view operations: visibility, animations, measurements
 */
public class ViewUtils {

    // ============ Visibility ============

    /**
     * Show view
     */
    public static void show(View view) {
        if (view != null && view.getVisibility() != View.VISIBLE) {
            view.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Hide view
     */
    public static void hide(View view) {
        if (view != null && view.getVisibility() != View.GONE) {
            view.setVisibility(View.GONE);
        }
    }

    /**
     * Set view invisible (still takes space)
     */
    public static void invisible(View view) {
        if (view != null && view.getVisibility() != View.INVISIBLE) {
            view.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Set visibility
     */
    public static void setVisibility(View view, boolean visible) {
        if (view != null) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Toggle visibility
     */
    public static void toggleVisibility(View view) {
        if (view != null) {
            view.setVisibility(view.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        }
    }

    /**
     * Show or hide based on data
     */
    public static void showIf(View view, boolean condition) {
        if (view != null) {
            view.setVisibility(condition ? View.VISIBLE : View.GONE);
        }
    }

    // ============ Dimensions ============

    /**
     * Convert dp to pixels
     */
    public static int dpToPx(Context context, float dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    /**
     * Convert pixels to dp
     */
    public static float pxToDp(Context context, int px) {
        return px / (context.getResources().getDisplayMetrics().density);
    }

    /**
     * Convert sp to pixels
     */
    public static int spToPx(Context context, float sp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sp, context.getResources().getDisplayMetrics());
    }

    /**
     * Get screen width in pixels
     */
    public static int getScreenWidth(Context context) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return metrics.widthPixels;
    }

    /**
     * Get screen height in pixels
     */
    public static int getScreenHeight(Context context) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return metrics.heightPixels;
    }

    /**
     * Get view width
     */
    public static int getViewWidth(View view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.width == ViewGroup.LayoutParams.WRAP_CONTENT) {
            view.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            return view.getMeasuredWidth();
        }
        return params.width;
    }

    /**
     * Get view height
     */
    public static int getViewHeight(View view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.height == ViewGroup.LayoutParams.WRAP_CONTENT) {
            view.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            return view.getMeasuredHeight();
        }
        return params.height;
    }

    /**
     * Set view margins
     */
    public static void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            params.setMargins(left, top, right, bottom);
            view.setLayoutParams(params);
        }
    }

    // ============ Animations ============

    /**
     * Fade in view
     */
    public static void fadeIn(View view) {
        fadeIn(view, 300);
    }

    /**
     * Fade in view with duration
     */
    public static void fadeIn(View view, long duration) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        view.animate()
                .alpha(1f)
                .setDuration(duration)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    /**
     * Fade out view
     */
    public static void fadeOut(View view) {
        fadeOut(view, 300);
    }

    /**
     * Fade out view with duration
     */
    public static void fadeOut(View view, long duration) {
        if (view == null) return;
        view.animate()
                .alpha(0f)
                .setDuration(duration)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    /**
     * Slide in from bottom
     */
    public static void slideInFromBottom(View view) {
        slideInFromBottom(view, 300);
    }

    /**
     * Slide in from bottom with duration
     */
    public static void slideInFromBottom(View view, long duration) {
        if (view == null) return;
        view.setTranslationY(view.getHeight());
        view.setVisibility(View.VISIBLE);
        view.animate()
                .translationY(0)
                .setDuration(duration)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    /**
     * Slide out to bottom
     */
    public static void slideOutToBottom(View view) {
        slideOutToBottom(view, 300);
    }

    /**
     * Slide out to bottom with duration
     */
    public static void slideOutToBottom(View view, long duration) {
        if (view == null) return;
        view.animate()
                .translationY(view.getHeight())
                .setDuration(duration)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        view.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    /**
     * Scale animation
     */
    public static void scale(View view, float fromScale, float toScale) {
        scale(view, fromScale, toScale, 200);
    }

    /**
     * Scale animation with duration
     */
    public static void scale(View view, float fromScale, float toScale, long duration) {
        if (view == null) return;
        view.setScaleX(fromScale);
        view.setScaleY(fromScale);
        view.animate()
                .scaleX(toScale)
                .scaleY(toScale)
                .setDuration(duration)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    /**
     * Shake animation (for validation errors)
     */
    public static void shake(View view) {
        if (view == null) return;
        Animation shake = AnimationUtils.loadAnimation(view.getContext(), R.anim.shake);
        view.startAnimation(shake);
    }

    /**
     * Pulse animation
     */
    public static void pulse(View view) {
        if (view == null) return;
        ValueAnimator animator = ValueAnimator.ofFloat(1f, 1.1f, 1f);
        animator.setDuration(300);
        animator.setRepeatCount(1);
        animator.addUpdateListener(animation -> {
            float scale = (float) animation.getAnimatedValue();
            view.setScaleX(scale);
            view.setScaleY(scale);
        });
        animator.start();
    }

    // ============ Focus & Keyboard ============

    /**
     * Show keyboard
     */
    public static void showKeyboard(Context context, View view) {
        if (context == null || view == null) return;
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    /**
     * Hide keyboard
     */
    public static void hideKeyboard(Context context) {
        if (context == null) return;
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && imm.isActive()) {
            View view = ((Activity) context).getCurrentFocus();
            if (view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    /**
     * Hide keyboard from view
     */
    public static void hideKeyboard(View view) {
        if (view == null) return;
        Context context = view.getContext();
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    /**
     * Request focus and show keyboard
     */
    public static void focusAndShowKeyboard(EditText editText) {
        if (editText == null) return;
        editText.requestFocus();
        showKeyboard(editText.getContext(), editText);
    }

    // ============ EditText Helpers ============

    /**
     * Set EditText error
     */
    public static void setError(EditText editText, String error) {
        if (editText == null) return;
        editText.setError(error);
        if (error != null) {
            editText.requestFocus();
        }
    }

    /**
     * Clear EditText error
     */
    public static void clearError(EditText editText) {
        if (editText == null) return;
        editText.setError(null);
    }

    /**
     * Get EditText text
     */
    public static String getText(EditText editText) {
        return editText != null ? editText.getText().toString().trim() : "";
    }

    /**
     * Set EditText text
     */
    public static void setText(EditText editText, String text) {
        if (editText != null) {
            editText.setText(text);
            if (text != null) {
                editText.setSelection(text.length());
            }
        }
    }

    // ============ RecyclerView Helpers ============

    /**
     * Check if RecyclerView can scroll up
     */
    public static boolean canScrollUp(RecyclerView recyclerView) {
        if (recyclerView == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            return recyclerView.canScrollVertically(-1);
        } else {
            return recyclerView.getScrollY() > 0;
        }
    }

    /**
     * Check if RecyclerView can scroll down
     */
    public static boolean canScrollDown(RecyclerView recyclerView) {
        if (recyclerView == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            return recyclerView.canScrollVertically(1);
        } else {
            return true;
        }
    }

    /**
     * Smooth scroll to top
     */
    public static void scrollToTop(RecyclerView recyclerView) {
        if (recyclerView != null) {
            recyclerView.smoothScrollToPosition(0);
        }
    }

    // ============ Other Helpers ============

    /**
     * Check if view is visible
     */
    public static boolean isVisible(View view) {
        return view != null && view.getVisibility() == View.VISIBLE;
    }

    /**
     * Check if view is gone
     */
    public static boolean isGone(View view) {
        return view == null || view.getVisibility() == View.GONE;
    }

    /**
     * Check if view is invisible
     */
    public static boolean isInvisible(View view) {
        return view != null && view.getVisibility() == View.INVISIBLE;
    }

    /**
     * Check if view is attached to window
     */
    public static boolean isAttachedToWindow(View view) {
        return view != null && view.getWindowToken() != null;
    }

    /**
     * Check if view is enabled
     */
    public static boolean isEnabled(View view) {
        return view != null && view.isEnabled();
    }

    /**
     * Enable/disable view
     */
    public static void setEnabled(View view, boolean enabled) {
        if (view != null) {
            view.setEnabled(enabled);
        }
    }

    /**
     * Set view clickable
     */
    public static void setClickable(View view, boolean clickable) {
        if (view != null) {
            view.setClickable(clickable);
        }
    }

    /**
     * Show toast
     */
    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Show long toast
     */
    public static void longToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
