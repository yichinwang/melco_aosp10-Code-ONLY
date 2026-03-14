/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.meaawidget;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.AppWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.MeaaWidgetHost;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class MeaaWidgetHostProvider extends AppWidgetHostProvider<MeaaWidgetHost> {
    public MeaaWidgetHostProvider(Context context) {
        super(context);
    }

    @Override
    protected MeaaWidgetHost create() {
        return new MeaaWidgetHost(mContext, HOST_ID);
    }
}
