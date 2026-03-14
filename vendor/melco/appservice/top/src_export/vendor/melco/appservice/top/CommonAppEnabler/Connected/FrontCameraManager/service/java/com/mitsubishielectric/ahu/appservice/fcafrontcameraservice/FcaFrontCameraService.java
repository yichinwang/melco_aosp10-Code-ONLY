/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcafrontcameraservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.appservice.fcafrontcameraservice.FcaFrontCameraServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaFrontCameraService;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaIFrontCameraFailCallback;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface.IServiceConnectionCallback;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraManagerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraListenerAidl;

/**
 * Created by Kyrylo Kravtsov on 25-JAN-2021
 */
public final class FcaFrontCameraService extends Service {

    private final static String FCA_PERMISSION_FRONTCAMERA_WRITE_HIGH =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_FRONTCAMERA_WRITE_HIGH";
    private final static String FCA_PERMISSION_FRONTCAMERA_READ_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_FRONTCAMERA_READ_LOW";

    private Context mContext;
    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private RemoteCallbackList<IFcaIFrontCameraFailCallback> mFcaIFrontCameraFailCallback =
            new RemoteCallbackList<>();
    private NormalRvcServiceInterface mNormalRvcInterface;
    private IRvcAppServiceCameraInterface mRvcAppServiceCameraInterface;
    private IFrontCameraManagerAidl mNormalFrontCameraManager;
    private boolean mCameraListenerRegistered;

    /** Listener implementation for the changes of the Normal Camera status. */
    private IFrontCameraListenerAidl mFrontCameraListener = new IFrontCameraListenerAidl.Stub() {

        /**
         * Handles changes of the Camera Status.
         * If the status value is FALSE, then all subscribers
         * will be notified via {@link FcaFrontCameraService#notifyFrontCameraFailed()}.
         *
         * @param status New status of the Camera.
         */
        @Override
        public void onCameraStatusChanged(boolean status) {
            if (!status) {
                notifyFrontCameraFailed();
            }
        }

    };

    /** The implementation of the callback for the Normal Camera Service connections/disconnection. */
    private IServiceConnectionCallback mNormalRvcConnectionCallback =
            new IServiceConnectionCallback() {

        /**
         * Handles the onServiceConnected event.
         * The goal here is to obtaint the IFrontCameraManagerAidl implementation.
         * If that implementation is obtained
         * and the {@link FcaFrontCameraService#mFcaIFrontCameraFailCallback} is not empty,
         * then registration of the Normal Camera listener will be performed.
         *
         * @param name Not used.
         * @param service Not used.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                    FcaFrontCameraServiceLog.LOG_ID_NC_SERVICE_CONNECTED);
            mRvcAppServiceCameraInterface = mNormalRvcInterface.getCameraInterface();
            if (mRvcAppServiceCameraInterface == null) {
                MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_NC_INTERFACE_NULL);
            } else {
                try {
                    mNormalFrontCameraManager =
                            mRvcAppServiceCameraInterface.getFrontCameraManager();
                    MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_OBTAINED);
                    if (registerCameraListener()) {
                        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_REGISTERED);
                    } else {
                        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_NOT_REGISTERED);
                    }
                } catch (RemoteException ex) {
                    MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_NOT_OBTAINED_REM_EXCEPTION);
                }
            }
        }

        /**
         * Handles the onServiceDisconnected event.
         * Unregisters the Normal Camera Listener. Drops references to
         * the Camera Interface and the Front Camera Manager.
         *
         * @param name Not used.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mRvcAppServiceCameraInterface = null;
            mNormalFrontCameraManager = null;
            MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                    FcaFrontCameraServiceLog.LOG_ID_NC_SERVICE_DISCONNECTED);
        }

    };

    /** Receiver for SAM's status updates. */
    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;
                    MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                        mSamStatus ? FcaFrontCameraServiceLog.LOG_ID_SAM_ENABLED
                        : FcaFrontCameraServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    /**
     * Registers the receiver for SAM's status updates.
     */
    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    /** Sends the SAM's status request. */
    private void requestSamStatus() {
        if (!mSamStatusReceived) {
            if(mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
            }
        }
    }

    /**
     * Checks permissions of the calling app to make shure that it has the required one.
     *
     * @param permission
     * @param message
     */
    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            enforceCallingPermission(permission, message);
        }
    }

    /** The implementation of this service's interface that will be returned from the {@link #onBind(Intent)}. */
    private final IFcaFrontCameraService.Stub mBinder = new IFcaFrontCameraService.Stub() {

        /**
         * Attempts to activate the Front Camera.
         * In case of failure, all subscribers
         * will be notified via {@link FcaFrontCameraService#notifyFrontCameraFailed()}.
         *
         * @return FALSE in case of
         *         - RemoteException,
         *         - the {@link FcaFrontCameraService#mNormalFrontCameraManager} is null,
         *         - fail status returned from the Normal Camera Service.
         *         TRUE otherwise.
         */
        @Override
        public boolean activateFrontCamera() {
            MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                   FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_CAMERA);

            checkPermission(FCA_PERMISSION_FRONTCAMERA_WRITE_HIGH, "activateFrontCamera()");

            boolean activated = false;
            if (mNormalFrontCameraManager != null) {
                try {
                    activated = mNormalFrontCameraManager.activateFrontCamera();
                } catch (RemoteException ex) {
                    MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_REMOTE_EXCEPTION);
                }
            } else {
                MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_IS_NULL);
            }

            if (activated) {
                MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                    FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_SUCCEED);
            } else {
                MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_FAILED);
                notifyFrontCameraFailed();
            }

            return activated;
        }

        /**
         * Registers the given callback
         * in the list of {@link FcaFrontCameraService#mFcaIFrontCameraFailCallback}.
         * If the {@link FcaFrontCameraService#mFcaIFrontCameraFailCallback} is empty,
         * then the Normal Camera listener will be registered.
         *
         * @param callBack callBack to be registered.
         * @return TRUE if callback was registered, FALSE otherwise.
         */
        @Override
        public boolean registerCameraChange(IFcaIFrontCameraFailCallback callBack) {
            MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                   FcaFrontCameraServiceLog.LOG_ID_REGISTER_CAMERA_CHANGE);

            checkPermission(FCA_PERMISSION_FRONTCAMERA_READ_LOW, "registerCameraChange()");

            boolean result = false;

            if (mCameraListenerRegistered) {
                result = mFcaIFrontCameraFailCallback.register(callBack);

                if (result) {
                    MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_REGISTERED);
                } else {
                    MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_NOT_REGISTERED);
                }
            }

            return result;
        }

        /**
         * Removes the given callback
         * from the list of {@link FcaFrontCameraService#mFcaIFrontCameraFailCallback}
         * If the list empties after removing,
         * then the Normal Camera listener will be unsubscribed also.
         *
         * @param callBack callBack to be removed.
         * @return TRUE if callback was unregistered, FALSE otherwise.
         */
        @Override
        public boolean unregisterCameraChange(IFcaIFrontCameraFailCallback callBack){
            MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                   FcaFrontCameraServiceLog.LOG_ID_UNREGISTER_CAMERA_CHANGE);

            checkPermission(FCA_PERMISSION_FRONTCAMERA_READ_LOW, "unregisterCameraChange()");

            if (mFcaIFrontCameraFailCallback.unregister(callBack)) {
                MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_UNREGISTERED);
                return true;
            } else {
                MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_NOT_UNREGISTERED);
                return false;
            }
        }

    };

    /**
     * Binds to the NormalCameraService
     * using {@link com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface}
     * The {@link #mNormalRvcConnectionCallback} is used as the service connection callback.
     */
    private void bindToCameraService() {
        mNormalRvcInterface = new NormalRvcServiceInterface(mContext);
        mNormalRvcInterface.setServiceConnectionCallback(mNormalRvcConnectionCallback);
        mNormalRvcInterface.bindRvcAppService();
    }

    /**
     * Unbinds from the NormalCameraService
     * using {@link com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface}
     */
    private void unbindFromCameraService() {
        mNormalRvcInterface.unbindRvcAppService();
    }

    /**
     * Performs the registration of the camera status listener in the NormaCameraService.
     *
     * @return The result of the registration.
     *         TRUE either in case of successful registration or if the listener was already registered.
     *         FALSE in case of RemoteException or absence of the {@link #mNormalFrontCameraManager}.
     */
    private boolean registerCameraListener() {
        if (mNormalFrontCameraManager != null) {
            if (!mCameraListenerRegistered) {
                try {
                    mCameraListenerRegistered =
                            mNormalFrontCameraManager.subscribeCameraStatus(mFrontCameraListener);
                } catch (RemoteException ex) {
                    MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_NC_REGISTER_LISTENER_REMOTE_EXCEPTION);
                }
            } else {
                MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_ALREADY_REGISTERED);
            }
        } else {
            MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                    FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_IS_NULL);
            mCameraListenerRegistered = false;
        }

        return mCameraListenerRegistered;
    }

    /**
     * Performs the unregistration of the camera status listener that was previously
     * given to the NormalCameraService.
     *
     * @return The result of the unregistration.
     *         TRUE either in case of successful unregistration or if the listener was not registered yet.
     *         FALSE in case of RemoteException or absence of the {@link #mNormalFrontCameraManager}.
     */
    private boolean unregisterCameraListener() {
        boolean unsubscribed = false;
        if (mNormalFrontCameraManager != null) {
            if (mCameraListenerRegistered) {
                try {
                    unsubscribed =
                            mNormalFrontCameraManager.unsubscribeCameraStatus(mFrontCameraListener);
                    if (unsubscribed) {
                        mCameraListenerRegistered = false;
                    }
                } catch (RemoteException ex) {
                    MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                            FcaFrontCameraServiceLog.LOG_ID_NC_UNREGISTER_LISTENER_REMOTE_EXCEPTION);
                }
            } else {
                MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_ALREADY_UNREGISTERED);
                unsubscribed = true;
            }
        } else {
            MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                    FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_IS_NULL);
        }

        return unsubscribed;
    }

    /**
     * Notifies all subscribers about the Front Camera activation failure.
     */
    private void notifyFrontCameraFailed() {
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NOTIFY_CAMERA_FAILED,
                mFcaIFrontCameraFailCallback.getRegisteredCallbackCount());
        for (int i = mFcaIFrontCameraFailCallback.beginBroadcast() - 1; i >= 0; --i) {
            try {
                mFcaIFrontCameraFailCallback.getBroadcastItem(i).onActivateFrontCameraFailed();
            } catch (RemoteException e) {
                MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                        FcaFrontCameraServiceLog.LOG_ID_NOTIFY_CAMERA_FAILED_REMOTE_EXCEPTION);
            }
        }
        mFcaIFrontCameraFailCallback.finishBroadcast();
    }

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
               FcaFrontCameraServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
               FcaFrontCameraServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.logMessageFormats);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
               FcaFrontCameraServiceLog.LOG_ID_ON_CREATE);

        mContext = this;
        registerIntentReceiver();
        bindToCameraService();
        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
               FcaFrontCameraServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaFrontCameraServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        unregisterCameraListener();
        unbindFromCameraService();
        super.onDestroy();
    }

}
