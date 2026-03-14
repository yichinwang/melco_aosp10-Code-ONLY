/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.PluginInitHelper.*;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

public class PluginInitHelper {
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger = new Logger("ExtNetSrv", Constants.PumlTags.TAG_SERVICE);
    private final ExecutorService threadPool;
    private final IExtNetworkControllerBinder mControllerBinder;

    public PluginInitHelper(int pluginsCount, IExtNetworkControllerBinder controllerBinder) {
        threadPool = Executors.newFixedThreadPool(pluginsCount);
        mControllerBinder = controllerBinder;
    }

    public void registerPlugin(Supplier<IExtNetworkPlugin> creator) {
        mLogWrapper.d(REGISTER_PLUGIN).write();
        threadPool.execute(() -> register(creator.get()));
    }

    private void register(IExtNetworkPlugin plugin) {
        try {
            if (plugin != null) {
                plugin.onRegister(mControllerBinder);
            }
        } catch (RemoteException e) {
            mLogger.e("Plugin has RemoteException at onRegister method");
            mLogWrapper
                    .e(REGISTER_PLUGIN, "Plugin has RemoteException at onRegister method", e)
                    .write();
        }
    }
}
