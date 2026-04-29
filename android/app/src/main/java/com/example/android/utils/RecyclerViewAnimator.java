package com.example.android.utils;

import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.recyclerview.widget.RecyclerView;

import com.example.android.R;

/**
 * RecyclerView Item Animator - Animation cho các item trong RecyclerView
 */
public class RecyclerViewAnimator {

    /**
     * Animate items when they appear
     */
    public static void animateItem(RecyclerView.ViewHolder holder, int position) {
        View view = holder.itemView;
        
        Animation animation = AnimationUtils.loadAnimation(view.getContext(), R.anim.anim_scale_in);
        animation.setStartOffset((long) (position * 50));
        view.startAnimation(animation);
    }

    /**
     * Animate items sliding in from bottom
     */
    public static void animateSlideIn(RecyclerView.ViewHolder holder, int position) {
        View view = holder.itemView;
        
        Animation animation = AnimationUtils.loadAnimation(view.getContext(), R.anim.anim_slide_up);
        animation.setStartOffset((long) (position * 80));
        view.startAnimation(animation);
    }

    /**
     * Animate items fading in
     */
    public static void animateFadeIn(RecyclerView.ViewHolder holder, int position) {
        View view = holder.itemView;
        
        Animation animation = AnimationUtils.loadAnimation(view.getContext(), R.anim.anim_fade_in);
        animation.setStartOffset((long) (position * 50));
        view.startAnimation(animation);
    }

    /**
     * Custom LayoutAnimationController setup
     */
    public static void setLayoutAnimation(RecyclerView recyclerView, int animResId) {
        Animation animation = AnimationUtils.loadAnimation(recyclerView.getContext(), animResId);
        recyclerView.setLayoutAnimation(AnimationUtils.loadLayoutAnimation(
                recyclerView.getContext(), R.anim.layout_animation_fall_down));
    }
}
