/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;

import java.util.Objects;

/**
 * Class for using in ExtNetworkManager. Its purpose is to get IExtNetworkControllerBinder object
 */
public final class TbmNetworkPlugin extends IExtNetworkPlugin.Stub {
     private IExtNetworkControllerBinder mBinder;
     private final IPluginRegisteredNotifier mIPluginRegisteredNotifier;

    TbmNetworkPlugin(IPluginRegisteredNotifier notifier) {
        Objects.requireNonNull(notifier, "TBM.TbmNetworkPlugin: " +
                               "IPluginRegisteredNotifier shouldn't be null");
        mIPluginRegisteredNotifier = notifier;
    }

    @Override
    public void onRegister(IExtNetworkControllerBinder iExtNetworkControllerBinder) {
        mBinder = iExtNetworkControllerBinder;
        mIPluginRegisteredNotifier.onPluginRegistered();
    }

    public IExtNetworkControllerBinder getBinder() { return mBinder; }
}
