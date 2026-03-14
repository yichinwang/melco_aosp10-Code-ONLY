/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;

public abstract class BasePlugin extends IExtNetworkPlugin.Stub {

    public static class Log {
        private Logger mLogger;

        public Log(String logTag) {
            if (Utils.isUserdebugBuild()) {
                mLogger = new Logger(logTag);
            }
        }

        public void i(String msg) {
            if (mLogger != null) {
                mLogger.d(msg);
            }
        }
    }

    private Log mLog;
    private ChainHolder mChainHolder;

    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();

    public BasePlugin(String logName) {
        mLog = new Log(logName);
    }

    /**
     * Register needed listeners Default implementation is used otherwise
     *
     * @return result code {@link ResultCode}
     */
    public int registerListeners() {
        return ResultCode.RC_OK.getCode();
    }

    /**
     * Abstract class that returns plugin config and needs to be implemented in each plugin
     *
     * @return IReader {@link IReader}
     */
    public abstract IReader getPluginConfig();

    /**
     * Abstract class that returns IEntityController implementation needs to be implemented in each
     * plugin
     *
     * @return IReader {@link IReader}
     */
    public abstract IEntityController getEntityController();

    /**
     * Abstract method that do custom actions with Entity chain Need to be implemented in each
     * plugin
     *
     * @return boolean result of the custom action
     */
    public abstract boolean chainPostActions(@NonNull ChainHolder chainHolder);

    /**
     * Registers ICapabilityResolver implementation if needed. Default implementation is used
     * otherwise
     *
     * @return result code {@link ResultCode}
     */
    public int registerCapabilityResolver() {
        return ResultCode.RC_OK.getCode();
    }

    /**
     * Checks custom options for plugin-specific logic Default implementation is used otherwise
     *
     * @return result code {@link ResultCode}
     */
    public int checkCustomOptions() {
        return ResultCode.RC_OK.getCode();
    }

    @Override
    public final void onRegister(IExtNetworkControllerBinder controller) {
        mLog.i("onRegister");
        if (controller != null) {
            ExtNetworkControllerManager.setBinder(controller.asBinder());
            if (mController.getService() != null) {
                ExtNetworkManager.setBinder(mController.getService().asBinder());
                PluginsHelper pluginsHelper = new PluginsHelper(controller);
                ChainHolder chainHolder =
                        pluginsHelper.buildEntityChains(getPluginConfig(), getEntityController());
                if (chainPostActions(chainHolder)) {
                    chainHolder.registerStartupChains();
                    if (!doInitConfig()) {
                        mLog.i("doInitConfig failed");
                    }
                } else {
                    mLog.i("chainPostActions failed");
                }
            } else {
                mLog.i("serviceBinder is null");
            }
        } else {
            mLog.i("Controller is null");
        }
    }

    private boolean doInitConfig() {
        boolean result = false;

        if (checkCustomOptions() == ResultCode.RC_OK.getCode()) {
            if (registerListeners() == ResultCode.RC_OK.getCode()) {
                if (registerCapabilityResolver() == ResultCode.RC_OK.getCode()) {
                    result = true;
                } else {
                    mLog.i("error registering CapabilityResolver. Init sequence aborted");
                }
            } else {
                mLog.i("error registering listeners. Init sequence aborted");
            }
        } else {
            mLog.i("Custom check failed. Init sequence aborted");
        }

        return result;
    }
}
