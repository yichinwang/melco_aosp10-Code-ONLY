/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.annotation.NonNull;
import android.graphics.Bitmap;

public class PopupImageInfo {
    private int mResourceId;
    private Bitmap mBitmap;

    public PopupImageInfo(int resourceId, @NonNull Bitmap bitmap) {
        mResourceId = resourceId;
        mBitmap = bitmap;
    }

    int getResourceId() {
        return mResourceId;
    }

    Bitmap getBitmap() {
        return mBitmap;
    }
}
