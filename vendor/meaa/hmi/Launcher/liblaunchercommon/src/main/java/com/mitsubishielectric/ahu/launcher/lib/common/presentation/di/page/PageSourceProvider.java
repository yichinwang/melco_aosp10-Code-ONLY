/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageSource;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public class PageSourceProvider extends ProviderWeakReference<PageSource> {

    private Context mContext;

    public PageSourceProvider(final Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    protected PageSource create() {
        return new PageSource(mContext);
    }
}
