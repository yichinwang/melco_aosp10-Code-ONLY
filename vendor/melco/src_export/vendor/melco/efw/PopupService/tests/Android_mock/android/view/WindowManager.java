/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view;

import android.os.Parcelable;

public interface WindowManager extends ViewManager {

    public static class LayoutParams extends ViewGroup.LayoutParams implements Parcelable {
        public static final int TYPE_NAVIGATION_BAR_PANEL = 0;
        public static final int FLAG_WATCH_OUTSIDE_TOUCH = 0x00040000;
        public static final int FLAG_NOT_FOCUSABLE      = 0x00000008;
        public static final int FLAG_NOT_TOUCH_MODAL    = 0x00000020;
        public static final int FLAG_TOUCHABLE_WHEN_WAKING = 0x00000040;
        public static final int FLAG_LAYOUT_IN_SCREEN   = 0x00000100;

        public int gravity;
        public int x;
        public int y;
        public int flags;

        public LayoutParams(int w, int h, int _type, int _flags, int _format) {

        }
    }
}