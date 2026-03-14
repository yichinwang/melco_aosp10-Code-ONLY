/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemProperties;

public class EngModeServiceManager {
    private Context mContext;
    private IEngModeService mEngModeService;
    public static final boolean AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE = false;
    public static final boolean PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE = true;
    public static final boolean CONDITION_CHECK_DEFAULT_VALUE = !isUserDebugBuild();
    public static final boolean SHOW_TOASTS_DEFAULT_VALUE = false;
    public static final boolean USE_DEV_SERVER_DEFAULT_VALUE = !isProductEnabled();
    public static final EVCPUBus VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE = EVCPUBus.UART;
    public static final ENetPath NETWORK_PATH_DEFAULT_VALUE = ENetPath.NONE;

    // For compatibility use only, TODO: fixme
    class Const {
        public static final String WIFI_PACKAGE = "com.mitsubishielectric.ahu.appservice.ota.rb";
        public static final String FOTA_ENG_MODE_SERVICE = WIFI_PACKAGE + ".engmode.EngModeService";
    }

    public EngModeServiceManager(Context context) {
        mContext = context;
    }

    private ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            mEngModeService = IEngModeService.Stub.asInterface(service);
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            mEngModeService = null;
        }
    };

    public void connect() {
       if (mEngModeService == null && mContext != null) {
           Intent intent = new Intent();
           intent.setClassName(Const.WIFI_PACKAGE, Const.FOTA_ENG_MODE_SERVICE);
           mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
       }
    }

    public void disconnect() {
       if (mEngModeService != null && mContext != null) {
           mContext.unbindService(mServiceConnection);
           mEngModeService = null;
       }
    }

    public void setAutoLogAfterUpdateSuccess(boolean value) throws  RemoteException {
        if (mEngModeService != null) {
            mEngModeService.setAutoLogAfterUpdateSuccess(value);
        }
    }

    public void setPkgFormatVerCheck(boolean value) throws  RemoteException {
       if (mEngModeService != null) {
           mEngModeService.setPkgFormatVerCheck(value);
       }
    }

    public void setConditionCheck(boolean value) throws  RemoteException {
       if (mEngModeService != null) {
           mEngModeService.setConditionCheck(value);
       }
    }

    public void setUseDevServer(boolean value) throws  RemoteException {
        if (mEngModeService != null) {
            mEngModeService.setUseDevServer(value);
        }
    }

    public void setVcpuUpdateCommunicationMethod(EVCPUBus value) throws  RemoteException {
        if (mEngModeService != null) {
            mEngModeService.setVcpuUpdateCommunicationMethod(value);
        }
    }

    public void setNetworkPath(ENetPath value) throws  RemoteException {
        if (mEngModeService != null) {
            mEngModeService.setNetworkPath(value);
        }
    }

    public void setFOTAServerConnectionStatus(boolean connected)  throws  RemoteException  {
        if (mEngModeService != null) {
            mEngModeService.setFOTAServerConnectionStatus(connected);
        }
    }

    public void updateDownloadHistory(String value)  throws  RemoteException  {
        if (mEngModeService != null) {
            mEngModeService.updateDownloadHistory(value);
        }
    }

    public boolean getAutoLogAfterUpdateSuccess() throws  RemoteException {
        boolean result = AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getAutoLogAfterUpdateSuccess();
        }
        return result;
    }

    public boolean getPkgFormatVerCheck() throws  RemoteException {
        boolean result = PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getPkgFormatVerCheck();
        }
        return result;
    }

    public boolean getConditionCheck() throws  RemoteException {
        boolean result = CONDITION_CHECK_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getConditionCheck();
        }
        return result;
    }

    public boolean getUseDevServer() throws  RemoteException {
        boolean result = USE_DEV_SERVER_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getUseDevServer();
        }
        return result;
    }

    public EVCPUBus getVcpuUpdateCommunicationMethod() throws  RemoteException {
        EVCPUBus result = VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getVcpuUpdateCommunicationMethod();
        }
        return result;
    }

    public ENetPath getNetworkPath() throws  RemoteException {
        ENetPath result = NETWORK_PATH_DEFAULT_VALUE;

        if (mEngModeService != null) {
            result = mEngModeService.getNetworkPath();
        }
        return result;
    }

    public String getFOTAClientVersion()  throws  RemoteException  {
        String result = "";
        if (mEngModeService != null) {
            result = mEngModeService.getFOTAClientVersion();
        }
        return result;
    }

    public boolean getFOTAServerConnectionStatus()  throws  RemoteException  {
        boolean result = false;
        if (mEngModeService != null) {
            result = mEngModeService.getFOTAServerConnectionStatus();
        }
        return result;
    }

    public String getDownloadHistory()  throws  RemoteException  {
        String result = null;
        if (mEngModeService != null) {
            result = mEngModeService.getDownloadHistory();
        }
        return result;
    }

    /**
     * Check whether PRODUCT_ENABLED build time parameter was set.
     * This could be checked in runtime using Android property ro.vendor.build.product
     *
     * @return <code>true</code> if ro.vendor.product.enabled = true
     */
    private static boolean isProductEnabled() {
        return new Boolean(SystemProperties.get("ro.vendor.build.product"));
    }

    private static boolean isUserDebugBuild() {
        return android.os.Build.TYPE.equals("userdebug");
    }
}
