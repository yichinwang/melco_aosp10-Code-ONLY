/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.text.TextUtils;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */

public class ApplicationIconBinder {
    private static final String TAG = ApplicationIconBinder.class.getSimpleName();

    public void setApplicationIcon(Context context, ImageView appIcon, R1LApplication app) {
        if (!TextUtils.isEmpty(app.getTemporaryImageRes())) {
            appIcon.setImageDrawable(Utils.findDrawableByName(context, app.getTemporaryImageRes()));
        } else if (app.getTemporaryImageData() != null) {
            appIcon.setImageBitmap(app.getTemporaryImageData());
        } else if (!TextUtils.isEmpty(app.getImageRes())) {
            appIcon.setImageDrawable(Utils.findDrawableByName(context, app.getImageRes()));
        } else if (app.isSecondPartyApp()) {
            // to prevent applying ColorFilter to original Drawable
            Bitmap result = null;
            try {
                result = Utils.createBitmapFromDrawable(
                        R1LApplication.getImageDrawable(context, app.getPackageName()));
            } catch (PackageManager.NameNotFoundException e) {
                GLog.d(TAG, "Name not found exception ");
            }
            appIcon.setImageBitmap(result);
        } else if (app.getImageData() != null) {
            appIcon.setImageBitmap(app.getImageData());
        } else {
            appIcon.setImageDrawable(context.getDrawable(R.drawable.ic_stub));
        }
    }
}
