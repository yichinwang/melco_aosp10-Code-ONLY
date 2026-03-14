/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.SparseArray;

import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Created by Pavlo Samko on 17-JUL-2019
 */

public final class FcaCarService extends Service {
    static {
        /// INFO: MLog init with native part
        System.loadLibrary("fca_car_service_jni");
    }

    private AtomicReference<IComfortSeatServiceInterface> mComfortSeatServiceInterface =
            new AtomicReference<>();
    private ServiceConnection mVehicleServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_COMFORT_SERVICE_ON_CONNECT);
            FcaCarService.this.mComfortSeatServiceInterface
                    .set(IComfortSeatServiceInterface.Stub.asInterface(service));
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_COMFORT_SERVICE_ON_DISCONNECT);
        }
    };

    private AtomicReference<IipcManagerTelematicRequestInterface> mIipcManagerTelematicRequestInterface
            = new AtomicReference<>();
    private ServiceConnection mIpcServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_IPCMANAGER_SERVICE_ON_CONNECT);
            Iipcmanagerserviceinterface ipcManager = Iipcmanagerserviceinterface.Stub.asInterface(service);
            try {
                FcaCarService.this.mIipcManagerTelematicRequestInterface
                        .set(ipcManager.getBinderForTelematicRequest());
            } catch (RemoteException | NullPointerException e) {
                MLog.w(FcaCarServiceLog.FUNC_ID,
                        FcaCarServiceLog.LOG_ID_IPCMANAGER_SERVICE_TELEMATIC_REQUEST_FAILED);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_IPCMANAGER_SERVICE_ON_DISCONNECT);
        }
    };

    private final SparseArray<RemoteCallbackList<IFcaCarServiceCallback>> mChangeCallbacks = new SparseArray<>();
    private final Object mChangeCallbacksMonitor = new Object();

    private final SparseArray<RemoteCallbackList<IFcaCarServiceCallback>> mFailCallbacks = new SparseArray<>();
    private final Object mFailCallbacksMonitor = new Object();

    private boolean mSamStatus = false;
    private boolean mSamStatusReceived = false;
    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, mSamStatus);
                    mSamStatusReceived = true;

                    MLog.i(FcaCarServiceLog.FUNC_ID,
                            FcaCarServiceLog.LOG_ID_ON_SAM_STATUS_CHANGED,
                            mSamStatus ? 1 : 0);
                }
            }
        }
    };

    private void requestSamStatus() {
        if (!mSamStatusReceived) {
            Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            samStatusIntent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            samStatusIntent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, getPackageName());
            sendBroadcast(samStatusIntent);
        }
    }


    /// INFO: Sync with (JNI) JNI_OnLoad method !!!
    private static final int CAN_ARCHI_UNKNOWN = -1;
    private static final int CAN_ARCHI_PNET = 0;
    private static final int CAN_ARCHI_PNET2 = 1;
    private static final int CAN_ARCHI_ATLM = 2;
    private static final int CAN_ARCHI_ATLH = 3;
    private int mCanArchi = CAN_ARCHI_UNKNOWN;

    private static final int LID_TYPE_INT = 0;
    private static final int LID_TYPE_FLOAT = 1;
    private static final int LID_TYPE_LONG = 2;

    private final IFcaCarServiceInterface.Stub mBinder = new IFcaCarServiceInterface.Stub() {
        /**
         * Set new int value.
         *
         * @param lid LID.
         * @param value New int value.
         * @param callback Callback object if fails to set.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_SET_INT,
                lid, value, callback == null ? 0 : 1);

            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET], null);
            }

            synchronized (mFailCallbacksMonitor) {
                if (callback != null) {
                    RemoteCallbackList<IFcaCarServiceCallback> callbackList = mFailCallbacks.get(lid);
                    if (callbackList == null) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_INT_NEW_CB_LIST,
                                lid);
                        callbackList = new RemoteCallbackList<>();
                        mFailCallbacks.put(lid, callbackList);
                    }

                    if (!callbackList.register(callback, value)) {
                        MLog.e(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_INT_CB_REG_FAILED,
                                lid);
                        errno.code = ErrNo.ERR_GENERIC;
                        return;
                    }
                }
            }

            if (avoidSetConflict(lid, value)) {
                return;
            }

            FcaCarService.this.setInt(lid, value, errno);
        }

        /**
         * Set new long value.
         *
         * @param lid LID.
         * @param value New long value.
         * @param callback Callback object if fails to set.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_SET_LONG,
                lid, value, callback == null ? 0 : 1);

            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET], null);
            }

            synchronized (mFailCallbacksMonitor) {
                if (callback != null) {
                    RemoteCallbackList<IFcaCarServiceCallback> callbackList = mFailCallbacks.get(lid);
                    if (callbackList == null) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_LONG_NEW_CB_LIST,
                                lid);
                        callbackList = new RemoteCallbackList<>();
                        mFailCallbacks.put(lid, callbackList);
                    }

                    if (!callbackList.register(callback, value)) {
                        MLog.e(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_LONG_CB_REG_FAILED,
                                lid);
                        errno.code = ErrNo.ERR_GENERIC;
                        return;
                    }
                }
            }

            if (avoidSetConflict(lid, value)) {
                return;
            }

            FcaCarService.this.setLong(lid, value, errno);
        }

        /**
         * Set new float value.
         *
         * @param lid LID.
         * @param value New float value.
         * @param callback Callback object if fails to set.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_SET_FLOAT,
                lid, value, callback == null ? 0 : 1);

            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.SET], null);
            }

            synchronized (mFailCallbacksMonitor) {
                if (callback != null) {
                    RemoteCallbackList<IFcaCarServiceCallback> callbackList = mFailCallbacks.get(lid);
                    if (callbackList == null) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_FLOAT_NEW_CB_LIST,
                                lid);
                        callbackList = new RemoteCallbackList<>();
                        mFailCallbacks.put(lid, callbackList);
                    }

                    if (!callbackList.register(callback, value)) {
                        MLog.e(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_FLOAT_CB_REG_FAILED,
                                lid);
                        errno.code = ErrNo.ERR_GENERIC;
                        return;
                    }
                }
            }

            if (avoidSetConflict(lid, value)) {
                return;
            }

            FcaCarService.this.setFloat(lid, value, errno);
        }

        /**
         * Get current int value.
         *
         * @param lid LID.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public int getInt(int lid, ErrNo errno) {
            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET], null);
            }

            int value = FcaCarService.this.getInt(lid, errno);

            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_ON_GET_INT,
                    lid, value);

            return value;
        }


        /**
         * Get current long value.
         *
         * @param lid LID.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public long getLong(int lid, ErrNo errno) {
            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET], null);
            }

            long value = FcaCarService.this.getLong(lid, errno);

            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_ON_GET_LONG,
                    lid, (int)(value >> 32), (int)(value & 0xFFFFFFFF));

            return value;
        }

        /**
         * Get current float value.
         *
         * @param lid LID.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         */
        @Override
        public float getFloat(int lid, ErrNo errno) {
            if (!mSamStatus) {
                if (lid < 0 ||
                        lid >= FcaCarServicePermissions.COUNT ||
                        FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET] == null) {
                        throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.GET], null);
            }

            float value = FcaCarService.this.getFloat(lid, errno);

            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_ON_GET_FLOAT,
                    lid, value);

            return value;
        }

        /**
         * Registers a listener to LID value changes.
         *
         * The current value will be returned via the callback.
         *
         * @param lid LID.
         * @param callback Callback object if LID value change.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         * @return true for success.
         */
        @Override
        public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_ON_REGISTER_CHANGE,
                    lid, callback == null ? 0 : 1);

            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.REGISTER] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.REGISTER], null);
            }

            if (callback == null) {
                return true;
            }

            FcaCarService.this.checkLid(lid, errno);
            if (errno.code != ErrNo.ERR_OK) {
                return false;
            }

            synchronized (mChangeCallbacksMonitor) {
                RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.get(lid);
                if (callbackList == null) {
                    MLog.i(FcaCarServiceLog.FUNC_ID,
                            FcaCarServiceLog.LOG_ID_REGISTER_CHANGE_NEW_CB_LIST,
                            lid);
                    callbackList = new RemoteCallbackList<>();
                    mChangeCallbacks.put(lid, callbackList);
                }

                boolean result = callbackList.register(callback);
                if (!result) {
                    MLog.e(FcaCarServiceLog.FUNC_ID,
                            FcaCarServiceLog.LOG_ID_REGISTER_CHANGE_CB_REG_FAILED,
                            lid);
                } else {
                    // notify subscriber about current value of the LID after successful
                    // callback registration
                    ErrNo errno_get = new ErrNo();
                    try {
                        switch (FcaCarService.this.getLidType(lid, errno_get)) {
                            case LID_TYPE_INT:
                                int ret_int = FcaCarService.this.getInt(lid, errno_get);
                                callback.onIntChange(lid, ret_int, errno_get);
                                break;
                            case LID_TYPE_FLOAT:
                                float ret_float = FcaCarService.this.getFloat(lid, errno_get);
                                callback.onFloatChange(lid, ret_float, errno_get);
                                break;
                            case LID_TYPE_LONG:
                                long ret_long = FcaCarService.this.getLong(lid, errno_get);
                                callback.onLongChange(lid, ret_long, errno_get);
                                break;
                            default:
                                break;
                        }
                    } catch (RemoteException e) {
                        MLog.w(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_REGISTER_CHANGE_NOTIFY_RCB_EXCEPTION,
                                lid);
                    }
                }
                return result;
            }
        }

        /**
         * Unregisters a listener to LID value changes.
         *
         * @param lid LID.
         * @param callback Callback object if LID value change.
         * @param errno Error to indicate what went wrong. (PropertyNotSupported, ...)
         * @return true for success.
         */
        @Override
        public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_UNREGISTER_CHANGE,
                lid, callback == null ? 0 : 1);

            if (!mSamStatus) {
                if (lid < 0 ||
                    lid >= FcaCarServicePermissions.COUNT ||
                    FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.UNREGISTER] == null) {
                    throw new SecurityException();
                }
                enforceCallingPermission(FcaCarServicePermissions.PERMISSIONS[lid][FcaCarServicePermissions.UNREGISTER], null);
            }

            if (callback == null) {
                return true;
            }

            FcaCarService.this.checkLid(lid, errno);
            if (errno.code != ErrNo.ERR_OK) {
                return false;
            }

            synchronized (mChangeCallbacksMonitor) {
                RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.get(lid);
                if (callbackList == null) {
                    MLog.w(FcaCarServiceLog.FUNC_ID,
                            FcaCarServiceLog.LOG_ID_UNREG_CHANGE_SKIP_CB_LIST_NOT_FOUND, lid);
                    return false;
                }

                boolean result = callbackList.unregister(callback);

                if (callbackList.getRegisteredCallbackCount() == 0) {
                    MLog.i(FcaCarServiceLog.FUNC_ID,
                            FcaCarServiceLog.LOG_ID_UNREG_CHANGE_DROP_EMPTY_CB_LIST, lid);
                    mChangeCallbacks.remove(lid);
                }

                return result;
            }
        }
    };

    /**
     * @return current car line index
     */
    private native int create();

    private native void destroy();

    private native void setInt(int lid, int value, ErrNo errno);

    private native void setFloat(int lid, float value, ErrNo errno);

    private native void setLong(int lid, long value, ErrNo errno);

    private native int getInt(int lid, ErrNo errno);

    private native float getFloat(int lid, ErrNo errno);

    private native long getLong(int lid, ErrNo errno);

    private native void checkLid(int lid, ErrNo errno);

    private native int getLidType(int lid, ErrNo errno);

    private <T extends Number> boolean avoidSetConflict(int lid, T value) {
        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_AVOIDSETCONFLICT,
                lid);

        switch (lid) {
        case CAEStatic.ESaveReq:
            if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_E_SAVE);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.E_SAVE, value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_E_SAVE_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.FL_HS_RQ_TGW:
            if ((mCanArchi == CAN_ARCHI_PNET) || (mCanArchi == CAN_ARCHI_PNET2)) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_LEFT_HEATED_SEAT);
                        try {
                            mComfortSeatServiceInterface.get().setHeatedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_LEFT_HEATED_SEAT_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FL_HS_TLM);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.FL_HS_TLM,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FL_HS_TLM_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.FL_VS_RQ_TGW:
            if ((mCanArchi == CAN_ARCHI_PNET) || (mCanArchi == CAN_ARCHI_PNET2)) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_LEFT_VENTED_SEAT);
                        try {
                            mComfortSeatServiceInterface.get().setVentedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_LEFT_VENTED_SEAT_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FL_VS_TLM);
                        try {
                            mComfortSeatServiceInterface.get().setVentedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FL_VS_TLM_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.FR_HS_RQ_TGW:
            if ((mCanArchi == CAN_ARCHI_PNET) || (mCanArchi == CAN_ARCHI_PNET2)) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_RIGHT_HEATED_SEAT);
                        try {
                            mComfortSeatServiceInterface.get().setHeatedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_RIGHT_HEATED_SEAT_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FR_HS_TLM);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.FR_HS_TLM,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FR_HS_TLM_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.FR_VS_RQ_TGW:
            if ((mCanArchi == CAN_ARCHI_PNET) || (mCanArchi == CAN_ARCHI_PNET2)) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_RIGHT_VENTED_SEAT);
                        try {
                            mComfortSeatServiceInterface.get().setVentedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_CS_FRONT_RIGHT_VENTED_SEAT_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FR_VS_TLM);
                        try {
                            mComfortSeatServiceInterface.get().setVentedSeatStatus(
                                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                                    value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_FR_VS_TLM_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.HSW_RQ_TGW:
            if ((mCanArchi == CAN_ARCHI_PNET) || (mCanArchi == CAN_ARCHI_PNET2)) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_CS_HEATED_STEERING_WHEEL);
                        try {
                            mComfortSeatServiceInterface.get()
                                    .setHeatedSteeringStatus(value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_CS_HEATED_STEERING_WHEEL_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_HSW_TLM);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.HSW_TLM, value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_HSW_TLM_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.PowerLevelReq:
            if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_POWER_LEVEL);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.POWER_LEVEL,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_POWER_LEVEL_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.EV_ConsumptionUnit_Req:
            if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.ConsumptionUnit_Req:
            if (mCanArchi == CAN_ARCHI_ATLM) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            } else if (mCanArchi == CAN_ARCHI_ATLH) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_UNITS_FUEL_CONSUMPTION_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;

        case CAEStatic.Autoshow_Off_Rd_Req:
            if (mCanArchi == CAN_ARCHI_ATLH) {
                new AsyncTask<Void, Void, Void>() {
                    @Override
                    protected Void doInBackground(Void... voids) {
                        MLog.i(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_ASC_IMS_DISPLAY_AUTOSHOW_OFF_ROAD);
                        try {
                            mIipcManagerTelematicRequestInterface.get()
                                    .setStatus(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                                            value.intValue());
                        } catch (RemoteException | NullPointerException e) {
                            MLog.w(FcaCarServiceLog.FUNC_ID,
                                    FcaCarServiceLog.LOG_ID_ON_ASC_IMS_DISPLAY_AUTOSHOW_OFF_ROAD_FAILED);
                            onSetFailed(lid);
                        }
                        return null;
                    }
                }.execute();
                return true;
            }
            break;
        }

        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_AVOIDSETCONFLICT_SKIP);
        return false;
    }

    /**
     * Call all registered callbacks if set failed
     * <p>
     * For call from native code
     *
     * @param lid LID.
     */
    private void onSetFailed(int lid) {
        synchronized (mFailCallbacksMonitor) {
            MLog.i(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_ON_SET_FAILED,
                    lid);

            RemoteCallbackList<IFcaCarServiceCallback> callbackList = mFailCallbacks.get(lid);
            if (callbackList != null) {
                for (int i = 0, count = callbackList.beginBroadcast(); i < count; i++) {
                    try {
                        callbackList.getBroadcastItem(i).onSetFailed(lid);
                    } catch (RemoteException e) {
                        MLog.w(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_SET_FAILED_RCB_EXCEPTION,
                                lid);
                    }
                }
                callbackList.finishBroadcast();
            }
        }
    }

    /**
     * Call all registered callbacks if int value changed
     * <p>
     * For call from native code
     *
     * @param lid   LID.
     * @param value New int value.
     * @param valid Valid or not.
     */
    private void onIntChange(int lid, int value, boolean valid) {
        synchronized (mChangeCallbacksMonitor) {
        RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.get(lid);
            if (callbackList != null) {
                MLog.i(FcaCarServiceLog.FUNC_ID,
                        FcaCarServiceLog.LOG_ID_ON_INT_CHANGE,
                        lid,
                        value);

                ErrNo errno = new ErrNo(); // OK
                if (!valid) {
                    errno.code = ErrNo.ERR_INVALID; // INVALID
                }

                for (int i = 0, count = callbackList.beginBroadcast(); i < count; i++) {
                    try {
                        callbackList.getBroadcastItem(i).onIntChange(lid, value, errno);
                    } catch (RemoteException e) {
                        MLog.w(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_INT_CHANGE_RCB_EXCEPTION,
                                lid);
                    }
                }
                callbackList.finishBroadcast();
            }
        }
    }


    /**
     * Call all registered callbacks if long value changed
     * <p>
     * For call from native code
     *
     * @param lid   LID.
     * @param value New int value.
     * @param valid Valid or not.
     */
    private void onLongChange(int lid, long value, boolean valid) {
        synchronized (mChangeCallbacksMonitor) {
            RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.get(lid);
            if (callbackList != null) {
                MLog.i(FcaCarServiceLog.FUNC_ID,
                        FcaCarServiceLog.LOG_ID_ON_LONG_CHANGE,
                        lid,
                        (int)value);

                ErrNo errno = new ErrNo(); // OK
                if (!valid) {
                    errno.code = ErrNo.ERR_INVALID; // INVALID
                }

                for (int i = 0, count = callbackList.beginBroadcast(); i < count; i++) {
                    try {
                        callbackList.getBroadcastItem(i).onLongChange(lid, value, errno);
                    } catch (RemoteException e) {
                        MLog.w(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_LONG_CHANGE_RCB_EXCEPTION,
                                lid);
                    }
                }
                callbackList.finishBroadcast();
            }
        }
    }

    /**
     * Call all registered callbacks if float value changed
     * <p>
     * For call from native code
     *
     * @param lid   LID.
     * @param value New float value.
     * @param valid Valid or not.
     */
    private void onFloatChange(int lid, float value, boolean valid) {
        synchronized (mChangeCallbacksMonitor) {
            RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.get(lid);
            if (callbackList != null) {
                MLog.i(FcaCarServiceLog.FUNC_ID,
                        FcaCarServiceLog.LOG_ID_ON_FLOAT_CHANGE,
                        lid,
                        value);

                ErrNo errno = new ErrNo(); // OK
                if (!valid) {
                    errno.code = ErrNo.ERR_INVALID; // INVALID
                }

                for (int i = 0, count = callbackList.beginBroadcast(); i < count; i++) {
                    try {
                        callbackList.getBroadcastItem(i).onFloatChange(lid, value, errno);
                    } catch (RemoteException e) {
                        MLog.w(FcaCarServiceLog.FUNC_ID,
                                FcaCarServiceLog.LOG_ID_ON_FLOAT_CHANGE_RCB_EXCEPTION,
                                lid);
                    }
                }
                callbackList.finishBroadcast();
            }
        }
    }

    /**
     * onBind request handler.
     *
     * @param intent intent that was used to bind to this service, as given to bindService()
     * @return IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();

        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the service's
     * current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_START_COMMAND,
                flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaCarServiceLog.FUNC_ID, FcaCarServiceLog.logMessageFormats);

        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_CREATE);

        super.onCreate();

        mCanArchi = create();
        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_CREATE_WITH_CAN_ARCHI,
                mCanArchi);

        // SAM
        registerReceiver(mSamStatusReceiver, new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);

        // IComfortSeatServiceInterface
        Intent vehicleServiceIntent = new Intent();
        vehicleServiceIntent.setClassName(ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME,
                ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME + ComfortSeatInterfaceConstants.COMFORT_SEAT_CLASS_NAME);
        if (!bindService(vehicleServiceIntent, mVehicleServiceConnection, BIND_AUTO_CREATE)) {
            MLog.w(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_COMFORT_SERVICE_BIND_FAILED);
        }

        // Iipcmanagerserviceinterface
        Intent ipcServiceIntent = new Intent();
        ipcServiceIntent.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
        if (!bindService(ipcServiceIntent, mIpcServiceConnection, BIND_AUTO_CREATE)) {
            MLog.w(FcaCarServiceLog.FUNC_ID,
                    FcaCarServiceLog.LOG_ID_IPCMANAGER_SERVICE_BIND_FAILED);
        }
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaCarServiceLog.FUNC_ID,
                FcaCarServiceLog.LOG_ID_ON_DESTROY);

        destroy();

        // Iipcmanagerserviceinterface
        unbindService(mIpcServiceConnection);
        mIipcManagerTelematicRequestInterface = null;

        // IComfortSeatServiceInterface
        unbindService(mVehicleServiceConnection);
        mComfortSeatServiceInterface = null;

        synchronized (mChangeCallbacksMonitor) {
            for (int i = 0, nsize = mChangeCallbacks.size(); i < nsize; i++) {
                RemoteCallbackList<IFcaCarServiceCallback> callbackList = mChangeCallbacks.valueAt(i);
                callbackList.kill();
            }
            mChangeCallbacks.clear();
        }

        synchronized (mFailCallbacksMonitor) {
            for (int i = 0, nsize = mFailCallbacks.size(); i < nsize; i++) {
                RemoteCallbackList<IFcaCarServiceCallback> callbackList = mFailCallbacks.valueAt(i);
                callbackList.kill();
            }
            mFailCallbacks.clear();
        }

        // SAM
        unregisterReceiver(mSamStatusReceiver);
        mSamStatus = false;
        mSamStatusReceived = false;

        super.onDestroy();
    }
}
