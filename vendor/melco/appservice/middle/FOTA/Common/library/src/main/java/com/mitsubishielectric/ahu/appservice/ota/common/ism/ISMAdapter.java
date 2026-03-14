package com.mitsubishielectric.ahu.appservice.ota.common.ism;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

/**
 * {@link ISMAdapter} is a helper class, which provides the {@link IInfotainmentStateManagerService}
 * and handles {@link IBinder} related stuff. Method {@link #onIsmConnectAction(IInfotainmentStateManagerService)}
 * must be defined by user, according needs/
 */
public abstract class ISMAdapter {
    private IInfotainmentStateManagerService mIsmService;
    private final ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            CommonLog.i(LibOtaCommonLog.LogID.ISM_CONNECTED);
            if (iBinder == null) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
                return;
            }
            mIsmService = IInfotainmentStateManagerService.Stub.asInterface(iBinder);
            try {
                onIsmConnectAction(mIsmService);
            } catch (RemoteException e) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, e.toString());

            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            // Do nothing
        }
    };

    public void vcpuUpdateStateChanged(EVcpuUpdateState state) {
        try {
            if (mIsmService.getVcpuUpdateState() == state) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_VCPU_STATE_CHANGE,  state.toString() + " ignored as far as already in this state");
            } else {
                mIsmService.vcpuUpdateStateChanged(state);
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_VCPU_STATE_CHANGE, state.toString());
            }
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void fotaUpdateStateChanged(EFotaUpdateState state) {
        try {
            mIsmService.fotaUpdateStateChanged(state);
            CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_FOTA_STATE_CHANGE, state.toString());
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void motaUpdateStateChanged(EMotaUpdateStatus state) {
        try {
            if (mIsmService.getMotaUpdateStatus() == state) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_MOTA_STATE_CHANGE, state.toString() + " ignored as far as already in this state");
            } else {
                mIsmService.motaUpdateStatusChanged(state);
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_MOTA_STATE_CHANGE, state.toString());
            }
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void tbmFotaUpdateStateChanged(ETbmFotaUpdateStatus state) {
        try {
            if (mIsmService.getTbmFotaUpdateStatus() == state) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_TBM_STATE_CHANGE, state.toString() + " ignored as far as already in this state");
            } else {
                mIsmService.tbmFotaUpdateStatusChanged(state);
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_TBM_STATE_CHANGE, state.toString());
            }
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void otaLockStateChanged(EOtaLockState lockState) {
        try {
            if (mIsmService.getOtaLockState() == lockState) {
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_LOCK_STATE_CHANGE, lockState.toString() + " ignored as far as already in this state");
            } else {
                mIsmService.otaLockStateChanged(lockState);
                CommonLog.w(LibOtaCommonLog.LogID.ISM_REPORT_LOCK_STATE_CHANGE, lockState.toString());
            }
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public EFotaUpdateState getFotaUpdateState() {
        EFotaUpdateState state = EFotaUpdateState.UNKNOWN;

        try {
            state = mIsmService.getFotaUpdateState();
            CommonLog.w(LibOtaCommonLog.LogID.ISM_FOTA_STATE_REQUESTED, state.toString());
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
        return state;
    }

    public ERearCameraDisplayState getRearCameraDisplayState() {
        ERearCameraDisplayState state = ERearCameraDisplayState.UNKNOWN;

        try {
            state = mIsmService.getRearCameraDisplayState();
            CommonLog.w(LibOtaCommonLog.LogID.ISM_REAR_CAMERA_STATE_REQUESTED, state.toString());
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
        return state;
    }

    public void subscribeRearCameraDisplayState(IRearCameraDisplayStateListener listener) {
        try {
            mIsmService.subscribeRearCameraDisplayState(listener);
            CommonLog.w(LibOtaCommonLog.LogID.ISM_SUBSCRIBED_FOR_REAR_CAMERA_STATE_CHANGE);
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void unsubscribeRearCameraDisplayState(IRearCameraDisplayStateListener listener) {
        try {
            mIsmService.unsubscribeRearCameraDisplayState(listener);
            CommonLog.w(LibOtaCommonLog.LogID.ISM_UNSUBSCRIBED_FROM_REAR_CAMERA_STATE_CHANGE);
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void subscribeSystemState(ISystemStateListener listener) {
        try {
            mIsmService.subscribeSystemState(listener);
            CommonLog.w(LibOtaCommonLog.LogID.ISM_SUBSCRIBED_FOR_SYSTEM_STATE_CHANGE);
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    public void unsubscribeSystemState(ISystemStateListener listener) {
        try {
            mIsmService.unsubscribeSystemState(listener);
            CommonLog.w(LibOtaCommonLog.LogID.ISM_UNSUBSCRIBED_FROM_SYSTEM_STATE_CHANGE);
        } catch (NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_BINDER_IS_NULL);
        } catch (RemoteException ec) {
            CommonLog.w(LibOtaCommonLog.LogID.ISM_EXCEPTION_IS, ec.toString());
        }
    }

    /**
     * Connect to InfotainmentStateManager
     * <p>
     * Binds with InfotainmentStateManager service
     * @param context user's app/service context
     */
    public void connectToISM(Context context) {
        if (mIsmService == null) {
            CommonLog.i(LibOtaCommonLog.LogID.ISM_CONNECT_TO_SERVICE);
            Intent intent = new Intent();
            intent.setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);
            context.bindService(intent, mIsmConnection, Context.BIND_AUTO_CREATE);
        }
    }

    public void reconnectToISM(Context context) {
        try {
            context.unbindService(mIsmConnection);
        } catch (IllegalArgumentException e) {
            CommonLog.i(LibOtaCommonLog.LogID.ISM_FOTA_STATE_REQUESTED, e.toString());
        }
        mIsmService = null;
        connectToISM(context);
    }

    /**
     * Disconnect InfotainmentStateManager service
     * <p>
     * unbinds InfotainmentStateManager service
     * @param context user's app/service context
     */
    public void disconnectISM(Context context) {
        if (mIsmService != null && mIsmConnection != null) {
            context.unbindService(mIsmConnection);
            mIsmService = null;
        }
    }

    /**
     *  Anstract method will be called when ISM was connected.
     *  When {@link IInfotainmentStateManagerService} is binded, this method has called.
     * @param ismService is a ready to use {@link IInfotainmentStateManagerService} interface.
     * @throws RemoteException from {@link IInfotainmentStateManagerService}
     */
    public abstract void onIsmConnectAction(IInfotainmentStateManagerService ismService) throws RemoteException;
}
