/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.tbm;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.service.tbm.TBMAppsStatusUpdateHandler;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */

public class TBMAppsStatusUpdateHandlerProvider
        extends ProviderStrongReference<TBMAppsStatusUpdateHandler> {
    private final Context mContext;

    public TBMAppsStatusUpdateHandlerProvider(Context context) {
        mContext = context;
    }

    @Override
    protected TBMAppsStatusUpdateHandler create() {
        return new TBMAppsStatusUpdateHandler(mContext);
    }
}
