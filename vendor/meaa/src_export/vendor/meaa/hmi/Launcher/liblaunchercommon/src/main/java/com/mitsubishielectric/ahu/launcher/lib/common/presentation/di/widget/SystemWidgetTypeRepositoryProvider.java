/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.systemwidgettype.SystemWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ConfigManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LidDataManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ProviderCommonProvider;


/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetTypeRepositoryProvider
        extends ProviderWeakReference<SystemWidgetTypeRepository> {
    private final ProviderCommonProvider mProviderCommonProvider;
    private final ConfigManagerProvider mConfigManagerProvider;
    private final LidDataManagerProvider mLidDataManagerProvider;
    private final Context mContext;

    public SystemWidgetTypeRepositoryProvider(ProviderCommonProvider providerCommonProvider,
                                              ConfigManagerProvider configManagerProvider,
                                              LidDataManagerProvider lidDataManagerProvider,
                                              Context context) {
        mProviderCommonProvider = providerCommonProvider;
        mConfigManagerProvider = configManagerProvider;
        mLidDataManagerProvider = lidDataManagerProvider;
        mContext = context;
    }

    @Override
    protected SystemWidgetTypeRepository create() {
        return new SystemWidgetTypeRepository(mProviderCommonProvider.get(),
                mConfigManagerProvider.get(), mLidDataManagerProvider.get(), mContext);
    }
}
