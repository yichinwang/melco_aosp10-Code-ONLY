/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EA_ON_FW_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EA_RECEIVE_ESM_REBOOT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EA_RECEIVE_ESM_REBOOT_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EA_RECEIVE_ESM_REBOOT_OK;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MIC_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_SIGNAL_PROCESSING_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTNETWORK_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

/**
 * This class is responsible for init "managers" for external dependencies
 * and provide this managers to other classes.
 */
public final class EsmAdapter extends BroadcastReceiver implements IFwServiceRestartEventReceiver {

    private ExtSrvManager mExtSrvManager;

    private CpuComManager mCpuComManager;
    private VehicleConfigManager mVehicleConfigManager;
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private ExtNetworkManager mExtNetworkManager;
    private AudioModeManager mAudioModeManager;
    private AudioMicManager mAudioMicManager;
    private AudioSignalProcessingService mAudioSignalProcessingService;
    private PopupManager mPopupManager;
    private ExternalInputKeyManager mExternalInputKeyManager;

    public EsmAdapter(ExtSrvManager extSrvManager) {
        mExtSrvManager = Objects.requireNonNull(extSrvManager,
                "TBM.EsmAdapter: ExtSrvManager should be not null");

        CpuComManager.setBinder(mExtSrvManager.getService(CPU_COM_SERVICE));
        mCpuComManager = CpuComManager.getInstance();

        VehicleConfigManager.setReaderBinder(
                mExtSrvManager.getService(VEHICLE_CONFIG_READER_SERVICE));
        mVehicleConfigManager = VehicleConfigManager.getInstance();

        VehiclePowerServiceManager.setBinder(mExtSrvManager.getService(VEHICLE_POWER_SERVICE));
        mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();

        ExtNetworkManager.setBinder(mExtSrvManager.getService(EXTNETWORK_SERVICE));
        mExtNetworkManager = ExtNetworkManager.getInstance();

        AudioModeManager.setBinder(mExtSrvManager.getService(AUDIO_MODE_SERVICE));
        mAudioModeManager = AudioModeManager.getInstance();

        AudioMicManager.setBinder(mExtSrvManager.getService(AUDIO_MIC_SERVICE));
        mAudioMicManager = AudioMicManager.getInstance();

        AudioSignalProcessingService.setBinder(mExtSrvManager.getService(AUDIO_SIGNAL_PROCESSING_SERVICE));
        mAudioSignalProcessingService = AudioSignalProcessingService.getInstance();

        PopupManager.setBinder(mExtSrvManager.getService(POPUP_SERVICE));
        mPopupManager = PopupManager.getInstance();

        ExternalInputKeyManager.setBinder(mExtSrvManager.getService(EXTERNAL_INPUT_KEY_SERVICE));
        mExternalInputKeyManager = ExternalInputKeyManager.getInstance();
    }

    public CpuComManager getCpuComManager() {
        return mCpuComManager;
    }

    public VehicleConfigManager getVehicleConfigReaderManager() {
        return mVehicleConfigManager;
    }

    public VehiclePowerServiceManager getVpsManger() {
        return mVehiclePowerServiceManager;
    }

    public ExtNetworkManager getExtNetworkManager() {
        return mExtNetworkManager;
    }

    public AudioModeManager getAudioModeManager() {
        return mAudioModeManager;
    }

    public AudioMicManager getAudioMicManager() {
        return mAudioMicManager;
    }

    public AudioSignalProcessingService getAudioSignalProcessingService() {
        return mAudioSignalProcessingService;
    }

    public PopupManager getPopupManager() {
        return mPopupManager;
    }

    public ExternalInputKeyManager getExternalInputKeyManager() {
        return mExternalInputKeyManager;
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        MLog.i(TBM_FUNCTION_ID, TBM_EA_ON_FW_RESTARTED,
                String.format("service name: '%s', binder: '%s'", serviceName, binder));

        switch (serviceName) {
            case EXTERNAL_INPUT_KEY_SERVICE:
                ExternalInputKeyManager.setBinder(binder);
                break;
            case VEHICLE_CONFIG_READER_SERVICE:
                VehicleConfigManager.setReaderBinder(binder);
                break;
            case EXTNETWORK_SERVICE:
                ExtNetworkManager.setBinder(binder);
                break;
            case AUDIO_MODE_MANAGER:
            case AUDIO_MODE_SERVICE:
                AudioModeManager.setBinder(binder);
                break;
            case AUDIO_MIC_SERVICE:
                AudioMicManager.setBinder(binder);
                break;
            case POPUP_SERVICE:
                PopupManager.setBinder(binder);
                break;
            case CPU_COM_SERVICE:
                CpuComManager.setBinder(binder);
                break;
            default:
                break;
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        MLog.i(TBM_FUNCTION_ID, TBM_EA_RECEIVE_ESM_REBOOT);

        Bundle extras = intent.getExtras();
        IBinder esmBinder;
        if (extras != null) {
             esmBinder = extras.getBinder(ESM_SERVICE);

            if (esmBinder != null) {
                MLog.i(TBM_FUNCTION_ID, TBM_EA_RECEIVE_ESM_REBOOT_OK);
                ExtSrvManager.setBinder(esmBinder);
                return;
            }
        }

        MLog.w(TBM_FUNCTION_ID, TBM_EA_RECEIVE_ESM_REBOOT_ERROR);
    }
}
