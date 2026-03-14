/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view;

public abstract class ViewGroup extends View implements ViewParent, ViewManager {

    public static class LayoutParams {
        public static final int WRAP_CONTENT = -2;
        public static final int MATCH_PARENT = -1;
    }

    public static class MarginLayoutParams extends ViewGroup.LayoutParams {
        public int bottomMargin;
        public int topMargin;
        public int leftMargin;
        public int rightMargin;
    }

    public int getChildCount() {
        return 0;
    }

    public View getChildAt(int index) {
        return new View();
    }

    @Override
    public void removeView(View view) {

    }

    @Override
    public void addView(View child, LayoutParams params) {

    }

    @Override
    public void updateViewLayout(View view, ViewGroup.LayoutParams params) {

    }
}
