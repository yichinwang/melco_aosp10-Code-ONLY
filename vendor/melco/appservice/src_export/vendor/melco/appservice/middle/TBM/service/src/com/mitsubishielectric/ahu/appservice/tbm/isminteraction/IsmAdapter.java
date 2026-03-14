/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_ACALL_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_AVAL_SUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_AVAL_UNSUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_ECALL_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_EERRORCALL_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_EERRORCALL_SLEEP_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_EERRORCALL_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_EMERGENCY_AUDIO_SUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_EMERGENCY_AUDIO_UNSUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_FAILED_TO_SET_ERROR_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_GET_ECALL_ERROR_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_SUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_UNSUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

/**
 * This class encapsulates all interactions with ISM's binder interface
 */
public final class IsmAdapter implements
        IIsmSystemStateSubscription,
        IIsmRearCameraStatusSubscription,
        IIsmCallNotification,
        IIsmAvailabilityChange,
        IIsmErrorCallNotification,
        IIsmEmergencyAudioStatusSubscription {

    private static final long ISM_REQUEST_DELAY_MS = 500;
    private final IInfotainmentStateManagerService mIsm;

    public IsmAdapter(IBinder ismBinder) {
        Objects.requireNonNull(ismBinder, "TBM. IsmAdapter ism's binder parameter is null");
        mIsm = IInfotainmentStateManagerService.Stub.asInterface(ismBinder);
    }

    @Override
    public void subscribeSystemState(ISystemStateListener listener) {
        try {
            mIsm.subscribeSystemState(listener);
        } catch (RemoteException e) {
            logException(ISMA_SUBSCRIBE_EXCEPTION, e);
        }
    }

    @Override
    public void unsubscribeSystemState(ISystemStateListener listener) {
        try {
            mIsm.unsubscribeSystemState(listener);
        } catch (RemoteException e) {
            logException(ISMA_UNSUBSCRIBE_EXCEPTION, e);
        }
    }

    @Override
    public void subscribeRearCameraStatus(IRearCameraDisplayStateListener listener) {
        try {
            mIsm.subscribeRearCameraDisplayState(listener);
        } catch (RemoteException e) {
            logException(ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION, e);
        }
    }

    @Override
    public void unsubscribeRearCameraStatus(IRearCameraDisplayStateListener listener) {
        try {
            mIsm.unsubscribeRearCameraDisplayState(listener);
        } catch (RemoteException e) {
            logException(ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION, e);
        }
    }

    @Override
    public void aCallStateChanged(EACallStatus aCallState) {
        try {
            mIsm.aCallStatusChanged(aCallState);
        } catch (RemoteException e) {
            logException(ISMA_ACALL_EXCEPTION, e);
        }
    }

    @Override
    public void eCallStateChanged(EECallStatus eCallState) {
        try {
            mIsm.eCallStatusChanged(eCallState);
        } catch (RemoteException e) {
            logException(ISMA_ECALL_EXCEPTION, e);
        }
    }

    @Override
    public void subscribeAvailability(IAvailabilityChangeListener listener) {
        try {
            mIsm.subscribeAvailability(listener);
        } catch (RemoteException e) {
            logException(ISMA_AVAL_SUBSCRIBE_EXCEPTION, e);
        }
    }

    @Override
    public void unsubscribeAvailability(IAvailabilityChangeListener listener) {
        try {
            mIsm.unsubscribeAvailability(listener);
        } catch (RemoteException e) {
            logException(ISMA_AVAL_UNSUBSCRIBE_EXCEPTION, e);
        }
    }

    @Override
    public void eCallErrorStatusChanged(EECallErrorStatus eCallErrorStatus) {
        EECallErrorStatus status = null;
        while (eCallErrorStatus != status) {
            try {
                mIsm.eCallErrorStatusChanged(eCallErrorStatus);
            } catch (RemoteException e) {
                logException(ISMA_EERRORCALL_EXCEPTION, e);
            }
            try {
                status = mIsm.getECallErrorStatus();
            } catch (RemoteException e) {
                logException(ISMA_GET_ECALL_ERROR_EXCEPTION, e);
            }
            if (eCallErrorStatus != status) {
                MLog.w(TBM_FUNCTION_ID, ISMA_FAILED_TO_SET_ERROR_STATUS, eCallErrorStatus.name());
                try {
                    Thread.sleep(ISM_REQUEST_DELAY_MS);
                } catch (InterruptedException e) {
                    logException(ISMA_EERRORCALL_SLEEP_EXCEPTION, e);
                    Thread.currentThread().interrupt();
                }
            } else {
                MLog.i(TBM_FUNCTION_ID, ISMA_EERRORCALL_SUCCESS, eCallErrorStatus.name());
            }
        }
    }

    @Override
    public void subscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener) {
        try {
            mIsm.subscribeEmergencyAudioStatus(listener);
        } catch (RemoteException e) {
            logException(ISMA_EMERGENCY_AUDIO_SUBSCRIBE_EXCEPTION, e);
        }
    }

    @Override
    public void unsubscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener) {
        try {
            mIsm.unsubscribeEmergencyAudioStatus(listener);
        } catch (RemoteException e) {
            logException(ISMA_EMERGENCY_AUDIO_UNSUBSCRIBE_EXCEPTION, e);
        }
    }
}
