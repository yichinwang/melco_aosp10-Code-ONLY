/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcahardkeyservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIHardKeyCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIScrollKnobCallback;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;

import com.fca.uconnect.managers.IHardKeyManager;
import com.fca.uconnectservice.AppManagerConstants;

/**
 * Created by Dmytro Shevchenko on 14-AUG-2019
 */
public final class FcaHardKeyService extends Service implements IServiceConnectionHandler {

    private static boolean mScrollNotSupported = false;

    private final RemoteCallbackList<IFCAIHardKeyCallback> mFCAIHardKeyCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IFCAIScrollKnobCallback> mFCAIScrollKnobCallbackList =
            new RemoteCallbackList<>();

    private final ESMServiceConnector mEsmConnectorEIK = new ESMServiceConnector(this,
            FcaHardKeyService.class.getSimpleName(), this,
            new ComponentName("", Const.EXTERNAL_INPUT_KEY_SERVICE));
    private final ESMServiceConnector mEsmConnectorVCR = new ESMServiceConnector(this,
            FcaHardKeyService.class.getSimpleName(), this,
            new ComponentName("", Const.VEHICLE_CONFIG_READER_SERVICE));

    private IExternalInputKeyServiceListener mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener.Stub() {

        // Recieve Command Callback Listener
        @Override
        public void onKeyCB(int key, int value, int priority) {
            synchronized(FcaHardKeyService.class) {
                switch(key) {
                    case EKey.BROWSE_ENTER:
                        for (int i = mFCAIHardKeyCallbackList.beginBroadcast() - 1; i >= 0; i--) {
                            try {
                                if (value == EKeyAction.PRESS) {
                                    mFCAIHardKeyCallbackList.getBroadcastItem(i).onKeyPress(
                                        IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
                                }
                                else if (value == EKeyAction.RELEASE) {
                                    mFCAIHardKeyCallbackList.getBroadcastItem(i).onKeyUp(
                                        IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
                                }
                            } catch (RemoteException e) {
                            }
                        }
                        mFCAIHardKeyCallbackList.finishBroadcast();
                        break;

                    case EKey.TUNE_SCROLL:
                        for (int i = mFCAIScrollKnobCallbackList.beginBroadcast() - 1; i >= 0; i--) {
                            try {
                                mFCAIScrollKnobCallbackList.getBroadcastItem(i).onSteps(
                                        IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, value);
                            } catch (RemoteException e) {
                            }
                        }
                        mFCAIScrollKnobCallbackList.finishBroadcast();
                        break;
                }
            }
        }

        @Override
        public void onKeyLongPressCB(int key) {
            //NOTE: not used for this implementation
        }

	@Override
        public void onKeyShortPressCB(int key) {
            //NOTE: not used for this implementation
        }
    };

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                    FcaHardKeyServiceLog.LOG_ID_SAM_ONRECEIVE);

            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;

                    MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                        mSamStatus ? FcaHardKeyServiceLog.LOG_ID_SAM_ENABLED
                        : FcaHardKeyServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                            new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                            AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                FcaHardKeyServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);

        if (!mSamStatusReceived) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
            this.sendBroadcast(intent);

            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                    FcaHardKeyServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }

    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                    FcaHardKeyServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);

            enforceCallingPermission(permission, message);
        }
    }

    private final IFcaHardKeyService.Stub mBinder = new IFcaHardKeyService.Stub() {

        /**
         * Registers listening to changes to hard keys.
         *
         * @param KeyCode identifying the hard key.
         * @param callBack for the hard key.
         * @return boolean value to determine success
         */
        @Override
        public boolean registerKeyChange(int KeyCode, IFCAIHardKeyCallback callBack) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                   FcaHardKeyServiceLog.LOG_ID_ON_REGISTER_KEY_CHANGE);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW",
                "registerKeyChange()");

            if (mEsmConnectorEIK.isConnectionValid() == false)
                return false;

            KeyCode = EKey.BROWSE_ENTER;
            KeyPriorityPair pair = new KeyPriorityPair(KeyCode,
                    EKeyPriority.PRIORITY_FOREGROUND);
            ExternalInputKeyManager.getInstance().subscribeKeyPress(pair,
                    mExternalInputKeyServiceListener);

            return mFCAIHardKeyCallbackList.register(callBack);
        }

        /**
         * Unregisters listening to changes to hard keys.
         *
         * @param KeyCode identifying the hard key.
         * @param callBack for the hard key.
         * @return boolean value to determine success
         */
        @Override
        public boolean unregisterKeyChange(int KeyCode, IFCAIHardKeyCallback callBack) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                   FcaHardKeyServiceLog.LOG_ID_ON_UNREGISTER_KEY_CHANGE);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW",
                "unregisterKeyChange()");

            if (mEsmConnectorEIK.isConnectionValid() == false)
                return false;

            KeyCode = EKey.BROWSE_ENTER;
            ExternalInputKeyManager.getInstance().unsubscribeKeyPress(KeyCode,
                    mExternalInputKeyServiceListener);

            return mFCAIHardKeyCallbackList.unregister(callBack);
        }

        /**
         * Registers listening to changes to the scroll knob.
         *
         * @param KeyCode identifying the scroll knob.
         * @param callBack for the scroll knob.
         * @return boolean value to determine success
         */
        @Override
        public boolean registerScrollKnobChange(int KeyCode, IFCAIScrollKnobCallback callBack) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                   FcaHardKeyServiceLog.LOG_ID_ON_REGISTER_SCROLL_KNOB_CHANGE);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW",
                "registerScrollKnobChange()");

            if (mScrollNotSupported || mEsmConnectorEIK.isConnectionValid() == false) {
                return false;
            }

            KeyCode = EKey.TUNE_SCROLL;
            KeyPriorityPair pair = new KeyPriorityPair(KeyCode,
                    EKeyPriority.PRIORITY_FOREGROUND);
            ExternalInputKeyManager.getInstance().subscribeKeyPress(pair,
                    mExternalInputKeyServiceListener);

            return mFCAIScrollKnobCallbackList.register(callBack);
        }

        /**
         * Unregisters listening to changes to the scroll knob.
         *
         * @param KeyCode identifying the scroll knob.
         * @param callBack for the scroll knob.
         * @return boolean value to determine success
         */
        @Override
        public boolean unregisterScrollKnobChange(int KeyCode, IFCAIScrollKnobCallback callBack) {
            MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                   FcaHardKeyServiceLog.LOG_ID_ON_UNREGISTER_SCROLL_KNOB_CHANGE);

            checkPermission(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW",
                "unregisterScrollKnobChange()");

            if (mScrollNotSupported || mEsmConnectorEIK.isConnectionValid() == false) {
                return false;
            }

            KeyCode = EKey.TUNE_SCROLL;
            ExternalInputKeyManager.getInstance().unsubscribeKeyPress(KeyCode,
                    mExternalInputKeyServiceListener);

            return mFCAIScrollKnobCallbackList.unregister(callBack);
        }
    };

    private boolean isScrollNotSupported() {
        String vehModel = VehicleConfigManagerAdapter.getInstance().getVehicleModel().getNow();

        return vehModel != null && vehModel.equals("500BEV");
    }

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = true;
        if (Const.EXTERNAL_INPUT_KEY_SERVICE.equals(className)) {
            if (binder != null) {
                ExternalInputKeyManager.setBinder(binder);
            }
        } else if (Const.VEHICLE_CONFIG_READER_SERVICE.equals(className)) {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                VehicleConfigManagerAdapter.getInstance()
                        .initializeConnection(VehicleConfigManager.getInstance());
                mScrollNotSupported = isScrollNotSupported();
            } else {
                VehicleConfigManagerAdapter.getInstance().terminateConnection();
            }
        } else {
            MLog.w(FcaHardKeyServiceLog.FUNC_ID,
                    FcaHardKeyServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                    className);
            result = false;
        }
        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                FcaHardKeyServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                FcaHardKeyServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
               FcaHardKeyServiceLog.LOG_ID_ON_BIND);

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
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
               FcaHardKeyServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.logMessageFormats);
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
               FcaHardKeyServiceLog.LOG_ID_ON_CREATE);

        mEsmConnectorEIK.connectToService();
        mEsmConnectorVCR.connectToService();
        registerIntentReceiver();

        mContext = this;
        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
               FcaHardKeyServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaHardKeyServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        mEsmConnectorVCR.disconnectFromService();
        mEsmConnectorEIK.disconnectFromService();
        super.onDestroy();
    }
}
