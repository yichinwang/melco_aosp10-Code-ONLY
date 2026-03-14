/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view;

import android.os.Parcelable;

public final class MotionEvent extends InputEvent implements Parcelable {

    public static final int ACTION_OUTSIDE = 4;

    public final int getActionMasked() {
        return 0;
    }
}