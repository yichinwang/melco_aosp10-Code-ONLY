/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common;

import android.app.ActivityView;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;

public class ActivityViewNavigationProvider extends ProviderStrongReference<ActivityView> {

    private final Context mContext;

    public ActivityViewNavigationProvider(Context c) {
        mContext = c;
    }

    @Override
    protected ActivityView create() {
        return new ActivityView(mContext);
    }
}
