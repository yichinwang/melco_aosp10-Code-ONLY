/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com
 */

public class PackageLaunchIntentBuilder extends AppIntentBuilder {

    private String mPackageName;

    public PackageLaunchIntentBuilder(String packageName) {
        mPackageName = packageName;
    }

    @Override
    @Nullable
    public Intent createIntent(Context context) {
        return context.getPackageManager().getLaunchIntentForPackage(mPackageName);
    }
}
