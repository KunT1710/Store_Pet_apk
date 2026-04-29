package com.example.android.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Animation Utilities - Dễ dàng tạo animation cho View
 */
public class AnimationUtils {

    private static final int DEFAULT_DURATION = 300;
    private static final int FAST_DURATION = 150;
    private static final int SLOW_DURATION = 500;

    // ==================== FADE ANIMATIONS ====================

    /**
     * Fade in với scale nhẹ
     */
    public static void fadeInScale(View view) {
        fadeInScale(view, DEFAULT_DURATION, null);
    }

    public static void fadeInScale(View view, int duration) {
        fadeInScale(view, duration, null);
    }

    public static void fadeInScale(View view, int duration, AnimationCallback callback) {
        if (view == null) return;
        
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setScaleX(0.9f);
        view.setScaleY(0.9f);

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 0.9f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0.9f, 1f);

        animatorSet.playTogether(alpha, scaleX, scaleY);
        animatorSet.setDuration(duration);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        addListener(animatorSet, callback);
        animatorSet.start();
    }

    /**
     * Fade out với scale nhẹ
     */
    public static void fadeOutScale(View view) {
        fadeOutScale(view, DEFAULT_DURATION, null);
    }

    public static void fadeOutScale(View view, int duration, AnimationCallback callback) {
        if (view == null) return;

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 0.9f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 0.9f);

        animatorSet.playTogether(alpha, scaleX, scaleY);
        animatorSet.setDuration(duration);
        animatorSet.setInterpolator(new AccelerateInterpolator());

        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
                if (callback != null) callback.onAnimationEnd();
            }
        });
        animatorSet.start();
    }

    /**
     * Fade in đơn giản
     */
    public static void fadeIn(View view) {
        fadeIn(view, DEFAULT_DURATION, null);
    }

    public static void fadeIn(View view, int duration, AnimationCallback callback) {
        if (view == null) return;
        
        view.setVisibility(View.VISIBLE);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        alpha.setDuration(duration);
        alpha.setInterpolator(new DecelerateInterpolator());
        
        if (callback != null) {
            alpha.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.onAnimationEnd();
                }
            });
        }
        alpha.start();
    }

    /**
     * Fade out đơn giản
     */
    public static void fadeOut(View view) {
        fadeOut(view, DEFAULT_DURATION, null);
    }

    public static void fadeOut(View view, int duration, AnimationCallback callback) {
        if (view == null) return;

        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);
        alpha.setDuration(duration);
        alpha.setInterpolator(new AccelerateInterpolator());
        
        alpha.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
                if (callback != null) callback.onAnimationEnd();
            }
        });
        alpha.start();
    }

    // ==================== SCALE ANIMATIONS ====================

    /**
     * Scale bounce in
     */
    public static void scaleBounceIn(View view) {
        scaleBounceIn(view, DEFAULT_DURATION, null);
    }

    public static void scaleBounceIn(View view, int duration, AnimationCallback callback) {
        if (view == null) return;
        
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setScaleX(0f);
        view.setScaleY(0f);

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 0f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0f, 1.1f, 1f);

        animatorSet.playTogether(alpha, scaleX, scaleY);
        animatorSet.setDuration(duration);
        animatorSet.setInterpolator(new OvershootInterpolator(2f));
        
        if (callback != null) {
            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.onAnimationEnd();
                }
            });
        }
        animatorSet.start();
    }

    /**
     * Scale shrink out
     */
    public static void scaleShrinkOut(View view, AnimationCallback callback) {
        if (view == null) return;

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 0f);

        animatorSet.playTogether(alpha, scaleX, scaleY);
        animatorSet.setDuration(DEFAULT_DURATION);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
                if (callback != null) callback.onAnimationEnd();
            }
        });
        animatorSet.start();
    }

    /**
     * Pulse animation
     */
    public static void pulse(View view) {
        pulse(view, 1.1f, DEFAULT_DURATION);
    }

    public static void pulse(View view, float scaleFactor, int duration) {
        if (view == null) return;

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, scaleFactor);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, scaleFactor);
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, View.SCALE_X, scaleFactor, 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, View.SCALE_Y, scaleFactor, 1f);

        AnimatorSet scaleUp = new AnimatorSet();
        scaleUp.playTogether(scaleUpX, scaleUpY);
        scaleUp.setDuration(duration / 2);
        scaleUp.setInterpolator(new DecelerateInterpolator());

        AnimatorSet scaleDown = new AnimatorSet();
        scaleDown.playTogether(scaleDownX, scaleDownY);
        scaleDown.setDuration(duration / 2);
        scaleDown.setInterpolator(new AccelerateInterpolator());

        animatorSet.playSequentially(scaleUp, scaleDown);
        animatorSet.start();
    }

    /**
     * Shake animation
     */
    public static void shake(View view) {
        if (view == null) return;

        ObjectAnimator animator = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 
                0f, 25f, -25f, 25f, -25f, 15f, -15f, 6f, -6f, 0f);
        animator.setDuration(500);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.start();
    }

    // ==================== SLIDE ANIMATIONS ====================

    /**
     * Slide in from right
     */
    public static void slideInFromRight(View view) {
        slideInFromRight(view, DEFAULT_DURATION, null);
    }

    public static void slideInFromRight(View view, int duration, AnimationCallback callback) {
        if (view == null) return;
        
        view.setVisibility(View.VISIBLE);
        view.setTranslationX(view.getWidth());
        view.setAlpha(0f);

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator translation = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, view.getWidth(), 0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);

        animatorSet.playTogether(translation, alpha);
        animatorSet.setDuration(duration);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        
        if (callback != null) {
            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.onAnimationEnd();
                }
            });
        }
        animatorSet.start();
    }

    /**
     * Slide out to left
     */
    public static void slideOutToLeft(View view, AnimationCallback callback) {
        if (view == null) return;

        int width = view.getWidth();
        
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator translation = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0f, -width);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);

        animatorSet.playTogether(translation, alpha);
        animatorSet.setDuration(DEFAULT_DURATION);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
                view.setTranslationX(0);
                if (callback != null) callback.onAnimationEnd();
            }
        });
        animatorSet.start();
    }

    /**
     * Slide in from bottom
     */
    public static void slideInFromBottom(View view) {
        slideInFromBottom(view, DEFAULT_DURATION, null);
    }

    public static void slideInFromBottom(View view, int duration, AnimationCallback callback) {
        if (view == null) return;
        
        view.setVisibility(View.VISIBLE);
        view.setTranslationY(view.getHeight());
        view.setAlpha(0f);

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator translation = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, view.getHeight(), 0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);

        animatorSet.playTogether(translation, alpha);
        animatorSet.setDuration(duration);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        
        if (callback != null) {
            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.onAnimationEnd();
                }
            });
        }
        animatorSet.start();
    }

    /**
     * Slide out to bottom
     */
    public static void slideOutToBottom(View view, AnimationCallback callback) {
        if (view == null) return;

        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator translation = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 0f, view.getHeight());
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);

        animatorSet.playTogether(translation, alpha);
        animatorSet.setDuration(DEFAULT_DURATION);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
                view.setTranslationY(0);
                if (callback != null) callback.onAnimationEnd();
            }
        });
        animatorSet.start();
    }

    // ==================== LIST ANIMATIONS ====================

    /**
     * Stagger animation cho list items
     */
    public static void staggerIn(ViewGroup parent, int startDelay) {
        staggerIn(parent, startDelay, 50);
    }

    public static void staggerIn(ViewGroup parent, int startDelay, int itemDelay) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(50f);
            
            child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(DEFAULT_DURATION)
                    .setStartDelay(startDelay + (i * itemDelay))
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    /**
     * Stagger out animation
     */
    public static void staggerOut(ViewGroup parent, AnimationCallback callback) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            final View child = parent.getChildAt(i);
            final int position = i;
            
            child.animate()
                    .alpha(0f)
                    .translationX(-50f)
                    .setDuration(FAST_DURATION)
                    .setStartDelay(i * 30)
                    .setInterpolator(new AccelerateInterpolator())
                    .withEndAction(() -> {
                        if (position == parent.getChildCount() - 1 && callback != null) {
                            callback.onAnimationEnd();
                        }
                    })
                    .start();
        }
    }

    // ==================== UTILITY METHODS ====================

    private static void addListener(AnimatorSet animatorSet, AnimationCallback callback) {
        if (callback != null) {
            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.onAnimationEnd();
                }
            });
        }
    }

    /**
     * Callback interface cho animation
     */
    public interface AnimationCallback {
        void onAnimationEnd();
    }

    // ==================== VIEW PROPERTY ANIMATIONS ====================

    /**
     * Rotate animation
     */
    public static void rotate(View view, float fromDegrees, float toDegrees) {
        if (view == null) return;
        
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, View.ROTATION, fromDegrees, toDegrees);
        animator.setDuration(DEFAULT_DURATION);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.start();
    }

    /**
     * Card press effect
     */
    public static void cardPressEffect(View view) {
        if (view == null) return;
        
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(FAST_DURATION)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(FAST_DURATION)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                })
                .start();
    }
}
