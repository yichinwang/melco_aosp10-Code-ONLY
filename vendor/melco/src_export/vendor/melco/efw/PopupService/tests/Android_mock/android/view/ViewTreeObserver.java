/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view;

public final class ViewTreeObserver {

    public interface OnGlobalLayoutListener {
        public void onGlobalLayout();
    }

    public interface OnTouchModeChangeListener {
        public void onTouchModeChanged(boolean isInTouchMode);
    }

    public interface OnPreDrawListener {
        public boolean onPreDraw();
    }

    public void addOnGlobalLayoutListener(OnGlobalLayoutListener listener) {
        listener.onGlobalLayout();
    }
}