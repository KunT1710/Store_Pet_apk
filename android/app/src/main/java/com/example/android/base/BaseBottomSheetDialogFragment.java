package com.example.android.base;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

/**
 * Base BottomSheetDialogFragment with common functionality
 * Provides drag-to-dismiss, keyboard handling, and state callbacks
 */
public abstract class BaseBottomSheetDialogFragment extends DialogFragment {

    protected View contentView;
    private BottomSheetBehavior<View> bottomSheetBehavior;

    /**
     * Override to provide the layout resource ID
     */
    protected abstract int getLayoutResourceId();

    /**
     * Override to setup views after inflation
     */
    protected abstract void setupViews();

    /**
     * Override to setup click listeners
     */
    protected abstract void setupListeners();

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);

        // Enable edge-to-edge
        dialog.setCanceledOnTouchOutside(true);

        // Keep keyboard open
        if (getActivity() != null) {
            getActivity().getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        int layoutId = getLayoutResourceId();
        if (layoutId > 0) {
            contentView = inflater.inflate(layoutId, container, false);
        } else {
            contentView = super.onCreateView(inflater, container, savedInstanceState);
        }
        return contentView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupViews();
        setupListeners();
        setupBottomSheetBehavior(view);
    }

    private void setupBottomSheetBehavior(View view) {
        // Find bottom sheet container
        View bottomSheet = findBottomSheetView(view);
        if (bottomSheet != null) {
            bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);

            // Configure behavior
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            bottomSheetBehavior.setSkipCollapsed(false);
            bottomSheetBehavior.setHideable(true);

            // Set callbacks
            bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                        dismiss();
                    }
                    onBottomSheetStateChanged(newState);
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                    onBottomSheetSlide(slideOffset);
                }
            });
        }
    }

    /**
     * Find the actual bottom sheet view in the layout hierarchy
     */
    protected View findBottomSheetView(View view) {
        if (view instanceof CoordinatorLayout) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                View child = ((ViewGroup) view).getChildAt(i);
                if (child.getLayoutParams() instanceof CoordinatorLayout.LayoutParams) {
                    CoordinatorLayout.LayoutParams params = 
                            (CoordinatorLayout.LayoutParams) child.getLayoutParams();
                    if (params.getBehavior() instanceof BottomSheetBehavior) {
                        return child;
                    }
                }
            }
        }
        return view;
    }

    /**
     * Override to handle bottom sheet state changes
     */
    protected void onBottomSheetStateChanged(int state) {
        // Default implementation - can be overridden
    }

    /**
     * Override to handle bottom sheet slide progress
     * @param slideOffset Value between -1 and 1 indicating slide progress
     */
    protected void onBottomSheetSlide(float slideOffset) {
        // Default implementation - can be overridden
    }

    /**
     * Collapse the bottom sheet
     */
    protected void collapse() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    /**
     * Expand the bottom sheet
     */
    protected void expand() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    /**
     * Hide/dismiss the bottom sheet
     */
    protected void hide() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        }
        dismiss();
    }

    /**
     * Lock the bottom sheet in current state (prevent drag)
     */
    protected void lockBottomSheet() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setDraggable(false);
        }
    }

    /**
     * Unlock the bottom sheet (allow drag)
     */
    protected void unlockBottomSheet() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setDraggable(true);
        }
    }

    /**
     * Show the bottom sheet as expanded
     */
    public void showExpanded() {
        if (bottomSheetBehavior != null) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    /**
     * Check if bottom sheet is currently expanded
     */
    protected boolean isExpanded() {
        return bottomSheetBehavior != null && 
               bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED;
    }

    /**
     * Check if bottom sheet is currently collapsed
     */
    protected boolean isCollapsed() {
        return bottomSheetBehavior != null && 
               bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_COLLAPSED;
    }

    /**
     * Check if bottom sheet is currently hidden
     */
    protected boolean isBottomSheetHidden() {
        return bottomSheetBehavior != null && 
               bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_HIDDEN;
    }

    @Override
    public void onDestroyView() {
        // Clear content view reference
        contentView = null;
        bottomSheetBehavior = null;
        super.onDestroyView();
    }

    // ============ Helper methods for subclasses ============

    /**
     * Get the content view for this bottom sheet
     */
    @Nullable
    protected View getContentView() {
        return contentView;
    }

    /**
     * Show keyboard focused on a specific view
     */
    protected void showKeyboard(View focusView) {
        if (focusView != null && focusView.requestFocus()) {
            if (getActivity() != null) {
                android.os.Handler handler = new android.os.Handler();
                handler.postDelayed(() -> {
                    android.view.inputmethod.InputMethodManager imm = 
                            (android.view.inputmethod.InputMethodManager) 
                            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(focusView, 
                                android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                    }
                }, 100);
            }
        }
    }

    /**
     * Hide keyboard
     */
    protected void hideKeyboard() {
        if (getActivity() != null && getActivity().getCurrentFocus() != null) {
            android.view.inputmethod.InputMethodManager imm = 
                    (android.view.inputmethod.InputMethodManager) 
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(
                        getActivity().getCurrentFocus().getWindowToken(), 0);
            }
        }
    }
}
