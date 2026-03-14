/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.graphics;

import android.os.Parcelable;

public final class Rect implements Parcelable {

    public int left;
    public int top;

    public Rect(int left, int top, int right, int bottom) {

    }

    public final int width() {
        return 0;
    }

    public final int height() {
        return 0;
    }
}