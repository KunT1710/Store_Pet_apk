package com.example.android.core.ui;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Interface for UI effects that need to be performed once
 * Effects are different from Events in that they typically modify UI directly
 * (like animations, focus, selection) rather than triggering navigation or dialogs
 */
public interface UiEffect {

    // ============ Animation Effects ============

    /**
     * Shake animation effect (for validation errors)
     */
    class ShakeView implements UiEffect {
        @NonNull
        private final View view;

        public ShakeView(@NonNull View view) {
            this.view = view;
        }

        @NonNull
        public View getView() {
            return view;
        }
    }

    /**
     * Fade animation effect
     */
    class FadeView implements UiEffect {
        @NonNull
        private final View view;
        private final boolean fadeIn;
        private final long duration;

        public FadeView(@NonNull View view, boolean fadeIn) {
            this(view, fadeIn, 300);
        }

        public FadeView(@NonNull View view, boolean fadeIn, long duration) {
            this.view = view;
            this.fadeIn = fadeIn;
            this.duration = duration;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public boolean isFadeIn() {
            return fadeIn;
        }

        public long getDuration() {
            return duration;
        }
    }

    /**
     * Scale animation effect
     */
    class ScaleView implements UiEffect {
        @NonNull
        private final View view;
        private final float fromScale;
        private final float toScale;
        private final long duration;

        public ScaleView(@NonNull View view, float fromScale, float toScale) {
            this(view, fromScale, toScale, 200);
        }

        public ScaleView(@NonNull View view, float fromScale, float toScale, long duration) {
            this.view = view;
            this.fromScale = fromScale;
            this.toScale = toScale;
            this.duration = duration;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public float getFromScale() {
            return fromScale;
        }

        public float getToScale() {
            return toScale;
        }

        public long getDuration() {
            return duration;
        }
    }

    /**
     * Highlight view effect (for new items)
     */
    class HighlightView implements UiEffect {
        @NonNull
        private final View view;
        private final int colorFrom;
        private final int colorTo;

        public HighlightView(@NonNull View view, int colorFrom, int colorTo) {
            this.view = view;
            this.colorFrom = colorFrom;
            this.colorTo = colorTo;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public int getColorFrom() {
            return colorFrom;
        }

        public int getColorTo() {
            return colorTo;
        }
    }

    // ============ Focus Effects ============

    /**
     * Request focus on view
     */
    class RequestFocus implements UiEffect {
        @NonNull
        private final View view;
        private final boolean selectAll;

        public RequestFocus(@NonNull View view) {
            this(view, false);
        }

        public RequestFocus(@NonNull View view, boolean selectAll) {
            this.view = view;
            this.selectAll = selectAll;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public boolean shouldSelectAll() {
            return selectAll;
        }
    }

    /**
     * Clear focus from view
     */
    class ClearFocus implements UiEffect {
        @NonNull
        private final View view;

        public ClearFocus(@NonNull View view) {
            this.view = view;
        }

        @NonNull
        public View getView() {
            return view;
        }
    }

    // ============ Selection Effects ============

    /**
     * Select item in RecyclerView
     */
    class SelectItem implements UiEffect {
        private final int position;
        private final boolean scrollToVisible;

        public SelectItem(int position) {
            this(position, true);
        }

        public SelectItem(int position, boolean scrollToVisible) {
            this.position = position;
            this.scrollToVisible = scrollToVisible;
        }

        public int getPosition() {
            return position;
        }

        public boolean shouldScrollToVisible() {
            return scrollToVisible;
        }
    }

    /**
     * Expand/collapse view
     */
    class ToggleExpand implements UiEffect {
        @NonNull
        private final View view;
        private final boolean expand;

        public ToggleExpand(@NonNull View view) {
            this(view, true);
        }

        public ToggleExpand(@NonNull View view, boolean expand) {
            this.view = view;
            this.expand = expand;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public boolean shouldExpand() {
            return expand;
        }
    }

    // ============ Visibility Effects ============

    /**
     * Toggle view visibility with animation
     */
    class ToggleVisibility implements UiEffect {
        @NonNull
        private final View view;
        private final boolean visible;

        public ToggleVisibility(@NonNull View view) {
            this.view = view;
            this.visible = view.getVisibility() != View.VISIBLE;
        }

        public ToggleVisibility(@NonNull View view, boolean visible) {
            this.view = view;
            this.visible = visible;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public boolean shouldBeVisible() {
            return visible;
        }
    }

    /**
     * Show view with fade in
     */
    class FadeIn implements UiEffect {
        @NonNull
        private final View view;
        private final long duration;

        public FadeIn(@NonNull View view) {
            this(view, 300);
        }

        public FadeIn(@NonNull View view, long duration) {
            this.view = view;
            this.duration = duration;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public long getDuration() {
            return duration;
        }
    }

    /**
     * Hide view with fade out
     */
    class FadeOut implements UiEffect {
        @NonNull
        private final View view;
        private final long duration;

        public FadeOut(@NonNull View view) {
            this(view, 300);
        }

        public FadeOut(@NonNull View view, long duration) {
            this.view = view;
            this.duration = duration;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public long getDuration() {
            return duration;
        }
    }

    // ============ Scroll Effects ============

    /**
     * Scroll RecyclerView to position
     */
    class RecyclerScrollTo implements UiEffect {
        private final int position;
        private final boolean smooth;

        public RecyclerScrollTo(int position) {
            this(position, true);
        }

        public RecyclerScrollTo(int position, boolean smooth) {
            this.position = position;
            this.smooth = smooth;
        }

        public int getPosition() {
            return position;
        }

        public boolean isSmooth() {
            return smooth;
        }
    }

    /**
     * Scroll NestedScrollView to view
     */
    class ScrollToView implements UiEffect {
        @NonNull
        private final View view;
        private final boolean smooth;

        public ScrollToView(@NonNull View view) {
            this(view, true);
        }

        public ScrollToView(@NonNull View view, boolean smooth) {
            this.view = view;
            this.smooth = smooth;
        }

        @NonNull
        public View getView() {
            return view;
        }

        public boolean isSmooth() {
            return smooth;
        }
    }

    // ============ Haptic Effects ============

    /**
     * Vibrate device (for feedback)
     */
    class Vibrate implements UiEffect {
        private final long duration;

        public Vibrate() {
            this(50);
        }

        public Vibrate(long duration) {
            this.duration = duration;
        }

        public long getDuration() {
            return duration;
        }
    }

    /**
     * Perform click feedback
     */
    class ClickFeedback implements UiEffect {
        @NonNull
        private final View view;

        public ClickFeedback(@NonNull View view) {
            this.view = view;
        }

        @NonNull
        public View getView() {
            return view;
        }
    }

    // ============ Text Effects ============

    /**
     * Set error on EditText
     */
    class SetEditTextError implements UiEffect {
        @NonNull
        private final android.widget.EditText editText;
        @Nullable
        private final String errorMessage;

        public SetEditTextError(@NonNull android.widget.EditText editText, @Nullable String errorMessage) {
            this.editText = editText;
            this.errorMessage = errorMessage;
        }

        @NonNull
        public android.widget.EditText getEditText() {
            return editText;
        }

        @Nullable
        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * Clear EditText error
     */
    class ClearEditTextError implements UiEffect {
        @NonNull
        private final android.widget.EditText editText;

        public ClearEditTextError(@NonNull android.widget.EditText editText) {
            this.editText = editText;
        }

        @NonNull
        public android.widget.EditText getEditText() {
            return editText;
        }
    }

    // ============ Factory Methods ============

    static ShakeView shake(@NonNull View view) {
        return new ShakeView(view);
    }

    static FadeView fade(@NonNull View view, boolean fadeIn) {
        return new FadeView(view, fadeIn);
    }

    static ScaleView scale(@NonNull View view, float fromScale, float toScale) {
        return new ScaleView(view, fromScale, toScale);
    }

    static RequestFocus requestFocus(@NonNull View view) {
        return new RequestFocus(view);
    }

    static SelectItem selectItem(int position) {
        return new SelectItem(position);
    }

    static Vibrate vibrate() {
        return new Vibrate();
    }

    static Vibrate vibrate(long duration) {
        return new Vibrate(duration);
    }

    static SetEditTextError setError(@NonNull android.widget.EditText editText, @Nullable String message) {
        return new SetEditTextError(editText, message);
    }

    static ClearEditTextError clearError(@NonNull android.widget.EditText editText) {
        return new ClearEditTextError(editText);
    }
}
