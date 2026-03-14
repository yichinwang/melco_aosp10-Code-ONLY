/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDS_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDS_NOTIF_STATE_OK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDS_RESET_CAMERA_STATE_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDS_VCPU_NOTIF_STATE_OK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/* This class starts notification process for RearCameraDisplayState change and issues VCPU commands
upon it */
public final class RearCameraDisplayState
        implements IRearCameraDisplayStateProcessor,
                IRearCameraNotificationProcessor,
                IVcpuActivationTypeListener,
                IVehiclePowerServiceStateListener {
    private List<IRearCameraDisplayStateProcessorListener> mRearCameraListeners = new ArrayList<>();
    private boolean mIgnoreVcpuNotification = false;

    public void addListener(IRearCameraDisplayStateProcessorListener listener) {
        mRearCameraListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "RearCameraDisplayState(): "
                                + "IRearCameraDisplayStateProcessorListener is NULL."));
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    @Override
    public synchronized void onAppStop() {
        final ERearCameraDisplayState state = ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;
        MLog.i(ISM_FUNCTION_ID, RCDS_RESET_CAMERA_STATE_APP_STOP, state.toString());
        onRearCameraDisplayStateChanged(state);
    }

    @Override
    public void onAppResume() {}

    /**
     * Process infotainment state change notified by V-CPU
     *
     * @param rearCameraState, infotainment state
     */
    @Override
    public synchronized void onRearCameraStateChanged(ERearCameraDisplayState rearCameraState) {
        if (!mIgnoreVcpuNotification) {
            notifyListeners(rearCameraState);
            MLog.i(ISM_FUNCTION_ID, RCDS_VCPU_NOTIF_STATE_OK, rearCameraState.toString());
        }
    }

    /**
     * Process rear camera state change notified by NormalRVC
     *
     * @param rearCameraState, rear camera state
     */
    @Override
    public synchronized void onRearCameraDisplayStateChanged(
            ERearCameraDisplayState rearCameraState) {
        mIgnoreVcpuNotification = true;
        notifyListeners(rearCameraState);
        MLog.i(ISM_FUNCTION_ID, RCDS_NOTIF_STATE_OK, rearCameraState.toString());
    }

    private void notifyListeners(ERearCameraDisplayState state) {
        for (IRearCameraDisplayStateProcessorListener listener : mRearCameraListeners) {
            try {
                listener.onRearCameraDisplayStateChanged(state);
            } catch (Exception e) {
                logException(RCDS_NOTIF_LISTENER_FAIL, e);
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL && !mIgnoreVcpuNotification) {
            onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        }
    }
}
