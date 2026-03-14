/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.uimode;

import android.app.UiModeManager;
import android.content.Context;

import com.mitsubishielectric.ahu.hmi.MeaaHMI;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class UiMode extends MeaaHMI {
    private static final String TAG = UiMode.class.getSimpleName();

    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private ExtSrvManager mExtSrvManager;

    private static final int CPU_UI_MODE_CMD = 0xF9;
    private static final int CPU_UI_MODE_SUBCMD = 0x85;
    private final int UI_MODE_DAY = 0;
    private final int UI_MODE_NIGHT = 1;

    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private ICpuComServiceListener mCpuComCallback;
    private PlatformServicesManager mPlatformServicesManager;
    private CpuComManager mCpuComManager;

    @Override
    public void start() {
        GLog.d(TAG, "start");
        createCallbacks();
        connectToPlatformServices();
    }

    private void createCallbacks() {
        GLog.d(TAG, "createCallbacks");
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "onServiceStateChanged CPU binder= " + binder);
            if (binder == null) {
                return;
            }
            CpuComManager.setBinder(binder);
            mCpuComManager = CpuComManager.getInstance();
            subscribeToCpuCom();
        };

        mCpuComCallback = new ICpuComServiceListener.Stub() {
            @Override
            public void onReceiveCmd(CpuCommand cpuCommand) {
                if (cpuCommand.cmd == CPU_UI_MODE_CMD && cpuCommand.subCmd == CPU_UI_MODE_SUBCMD) {
                    int value = cpuCommand.data[0];
                    GLog.d(TAG, "onReceiveCmd, cpuCommand value=" + value);
                    enableUiMode(value);
                }
            }
        };
    }

    private void removeCallbacks() {
        GLog.d(TAG, "removeCallbacks");
        disconnectFromPlatformServices();
        unsubscribeFromCpuCom();
    }

    private void connectToPlatformServices() {
        GLog.d(TAG, "connectToServices");
        mPlatformServicesManager = new PlatformServicesManager(mContext);
        mPlatformServicesManager.subscribeCpuComService(mServiceStateChangedCallback);
    }

    private void disconnectFromPlatformServices() {
        GLog.d(TAG, "disconnectFromPlatformServices");
        if (mPlatformServicesManager != null && mServiceStateChangedCallback != null) {
            mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
            mServiceStateChangedCallback = null;
            mPlatformServicesManager = null;
        }
    }

    private void subscribeToCpuCom() {
        GLog.d(TAG, "subscribeToCpuCom " + mCpuComManager + ",callback=" + mCpuComCallback);
        if (mCpuComManager != null && mCpuComCallback != null) {
            mCpuComManager.subscribeCB(makeCpuComCommand(), mCpuComCallback);
        }
    }

    private void unsubscribeFromCpuCom() {
        GLog.d(TAG, "unsubscribe " + mCpuComManager + ",callback=" + mCpuComCallback);
        if (mCpuComManager != null && mCpuComCallback != null) {
            mCpuComManager.unsubscribeCB(makeCpuComCommand(), mCpuComCallback);
            mCpuComCallback = null;
            mCpuComManager = null;
        }
    }

    private CpuCommand makeCpuComCommand() {
        final CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CPU_UI_MODE_CMD;
        cpuCommand.subCmd = CPU_UI_MODE_SUBCMD;
        return cpuCommand;
    }

    private void enableUiMode(int value) {
        GLog.d(TAG, "enableUiMode, value=" + value);
        UiModeManager uiModeManager = (UiModeManager) mContext.getSystemService(Context.UI_MODE_SERVICE);
        int uiMode = UiModeManager.MODE_NIGHT_YES;

        switch (value) {
            case UI_MODE_DAY:
                uiMode = UiModeManager.MODE_NIGHT_NO;
                break;
            case UI_MODE_NIGHT:
                uiMode = UiModeManager.MODE_NIGHT_YES;
                break;
        }
        int currentMode = uiModeManager.getNightMode();
        GLog.d(TAG, "enableUiMode, set mode=" + uiMode + ", current=" + currentMode);
        if (uiMode != currentMode) {
            uiModeManager.setNightMode(uiMode);
            GLog.d(TAG, "enableUiMode, setNightMode=" + uiMode);
            removeCallbacks();
        } else {
            GLog.d(TAG, "enableUiMode, ignore to set mode, because is already set");
        }
    }

}
