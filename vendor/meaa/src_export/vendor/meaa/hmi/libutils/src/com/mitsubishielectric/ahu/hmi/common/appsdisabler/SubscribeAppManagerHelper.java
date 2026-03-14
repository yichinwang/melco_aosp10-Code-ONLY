/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.appsdisabler;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.SystemClock;
import androidx.annotation.NonNull;

import com.fca.uconnectservice.ISecondAppStsCallback;
import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.SecondAppSts;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.model.DisabledAppModel;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager.ServiceStateChangedCallback;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class SubscribeAppManagerHelper {
    private static final String TAG = SubscribeAppManagerHelper.class.getSimpleName();
    private static final String APP_MANAGER_SERVICE_PACKAGE = "com.fca.uconnectservice";
    private static final String APP_MANAGER_SERVICE_SERVICE
            = "com.fca.uconnectservice.AppManagerService";
    private static final String CHECK_AVAILABILITY_ACTION
            = "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY";

    private Context mContext;

    private static final String EXTRA_REQUEST_CODE = "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE";
    private static final String EXTRA_CALLBACK = "com.fca.Uconnect.CommonApp.extra.CALLBACK";
    private static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";

    private static final int HANDLER_QUEUE_DELAY = 500;
    private static final String UPDATE_APP_STATUS_TOKEN = "update_app_status";

    private final Map<Integer,String> mIdToPackageName = new HashMap<>();
    private final Set<String> mAppsAvailableByAppManager = Collections.synchronizedSet(new HashSet<>());
    private final Map<String, DisabledAppModel> mActualAppsStatusByPackage =
            Collections.synchronizedMap(new HashMap<>());

    private final Handler mHandler = new Handler();
    private final Messenger mMessenger = new Messenger(new IncomingHandler(this));

    private ISecondAppStsManager mISecondAppStsManager;
    private SecondAppStsCallback mISecondAppStsCallback = new SecondAppStsCallback(this);

    private IInfotainmentStateManagerService mIsmService;
    private PlatformServicesManager mPlatformServicesManager;
    private ServiceStateChangedCallback mISMCallback;

    private final Set<DisabledByAppManagerListener> mDisabledByAppManagerSubscribers
            = Collections.synchronizedSet(new HashSet<>());

    private SubscribeAppManagerHelper() {
    }

    public static SubscribeAppManagerHelper getInstance() {
        return LazyHolder.INSTANCE;
    }

    public void init(Context context) {
        GLog.d(TAG, "init()");
        mContext = context;
        subscribeISMService();
    }

    public DisabledAppModel getActualAppsStatusByPackageName(@NonNull String packageName) {
        return mActualAppsStatusByPackage.get(packageName);
    }

    public void subscribeOnDisabledByAppManagerListener(DisabledByAppManagerListener
                                                                disabledByAppManagerListener) {
        mDisabledByAppManagerSubscribers.add(disabledByAppManagerListener);
        disabledByAppManagerListener.onAvailableAppsChanged(mAppsAvailableByAppManager);
    }

    public void unsubscribeOnDisabledByAppManagerListener(DisabledByAppManagerListener
                                                                  disabledByAppManagerListener) {
        mDisabledByAppManagerSubscribers.remove(disabledByAppManagerListener);
    }

    public void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        mDisabledByAppManagerSubscribers.clear();
        unsubscribeISMService();

        mIdToPackageName.clear();
        mActualAppsStatusByPackage.clear();
        mPlatformServicesManager = null;
        mContext = null;
    }

    private void notifyAppStatusChanged(DisabledAppModel app) {
        mDisabledByAppManagerSubscribers.forEach(
                subscriber -> subscriber.onSecondPartyAppStatusChanged(app, app.isShouldChangeAvailable())
        );
    }

    private void notifyAvailableAppsChanged() {
        synchronized (mActualAppsStatusByPackage) {
            mDisabledByAppManagerSubscribers.forEach(
                    subscriber -> subscriber.onAvailableAppsChanged(mActualAppsStatusByPackage.keySet())
            );
        }
    }

    private void subscribeISMService() {
        mPlatformServicesManager = new PlatformServicesManager(mContext);
        mPlatformServicesManager.subscribeISMService(mISMCallback = binder -> {
            GLog.d(TAG, "subscribeISMService binder = " + binder);
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                subscribeLastMode();
            }
        });
    }

    private void unsubscribeISMService() {
        unsubscribeAppManager();
        mIsmService = null;
        if (mISMCallback != null && mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mISMCallback);
            mISMCallback = null;
        }
    }

    private void subscribeLastMode() {
        if (mIsmService != null) {
            try {
                mIsmService.subscribeHmiLastModeReady(new IHmiLastModeReadyListener.Stub() {
                    @Override
                    public void notifyLastModeReady() {
                        GLog.d(TAG, "notifyLastModeReady()");
                        mHandler.post(() -> subscribeAppManager());
                    }
                });
            } catch (RemoteException e) {
                GLog.d(TAG, "Request to ISM failed");
            }
        } else {
            GLog.d(TAG, "mIsmService == null");
        }
    }

    private void updateAppsStatus(final SecondAppSts[] updateStatus) {
        if (updateStatus == null) {
            return;
        }

        mHandler.removeCallbacksAndMessages(UPDATE_APP_STATUS_TOKEN);
        mHandler.postAtTime(() -> {
            final Set<String> newPackageNames = new HashSet<>();

            for (SecondAppSts appSts : updateStatus) {
                final String appPackageName = appSts.getPackageName();
                newPackageNames.add(appPackageName);

                mIdToPackageName.put(appPackageName.hashCode(), appPackageName);
                boolean isDisabled = !appSts.getAvailability();
                GLog.d(TAG, appPackageName
                        + " isDisabledByAppManager=" + isDisabled);

                DisabledAppModel app = new DisabledAppModel(
                        isDisabled ? DisabledAppsPopupManager.AppCode.INITIALIZING.mAppCode : 0,
                        isDisabled, appPackageName);

                boolean wasAvailable = mActualAppsStatusByPackage.keySet().contains(appPackageName);
                app.setShouldChangeAvailable(!wasAvailable);

                mActualAppsStatusByPackage.remove(appPackageName);
                mActualAppsStatusByPackage.put(appPackageName, app);

            }
            synchronized (mActualAppsStatusByPackage) {
                mActualAppsStatusByPackage.keySet().removeIf(a -> !newPackageNames.contains(a));
            }
            notifyAvailableAppsChanged();

            for (String appPackageName: newPackageNames) {
                DisabledAppModel app = mActualAppsStatusByPackage.get(appPackageName);
                if (app != null) {
                    notifyAppStatusChanged(app);
                    sendCheckIntentErrorCodes(
                            appPackageName.hashCode(),
                            appPackageName);
                } else {
                    GLog.d(TAG, "updateAppsStatus: " + appPackageName + " wasn't found");
                }
            }

        }, UPDATE_APP_STATUS_TOKEN, SystemClock.uptimeMillis()
                + HANDLER_QUEUE_DELAY);
    }

    private void sendCheckIntentErrorCodes(int code, String packageName) {
        GLog.d(TAG, "sendCheckIntentErrorCodes: code:"
                + code + " packageName:" + packageName);
        Intent sendIntent = new Intent();
        sendIntent.setAction(CHECK_AVAILABILITY_ACTION);
        sendIntent.putExtra(EXTRA_REQUEST_CODE, code);
        sendIntent.putExtra(EXTRA_CALLBACK, mMessenger);
        sendIntent.putExtra(EXTRA_PACKAGE_NAME, packageName);
        mContext.sendBroadcast(sendIntent);
    }


    private ServiceConnection mAppStsManagerConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {
            GLog.d(TAG, "Service has successfully connected ");
            mISecondAppStsManager = ISecondAppStsManager.Stub.asInterface(service);
            try {
                mISecondAppStsManager.registerSecondAppStsListener(mISecondAppStsCallback);
            } catch (RemoteException e) {
                GLog.d(TAG, "RemoteException");
            }
        }

        public void onServiceDisconnected(ComponentName className) {
            GLog.d(TAG, "Service has unexpectedly disconnected");
            mISecondAppStsManager = null;
        }


        @Override
        public void onBindingDied(ComponentName name) {
            GLog.d(TAG, "Service binding died.");
            subscribeAppManager();
        }
    };

    private void subscribeAppManager() {
        GLog.d(TAG, "Subscribing AppManager service. mContext: " + mContext);
        if (mContext != null) {
            Intent ismBindIntent = new Intent();
            ismBindIntent.setClassName(APP_MANAGER_SERVICE_PACKAGE, APP_MANAGER_SERVICE_SERVICE);
            boolean serviceStatus = mContext.bindService(ismBindIntent, mAppStsManagerConnection,
                    Context.BIND_AUTO_CREATE);
            if (!serviceStatus) {
                GLog.d(TAG, "subscribeAppManager service status: " + serviceStatus);
            }
        }
    }

    private void unsubscribeAppManager() {
        GLog.d(TAG, "unsubscribeAppManager()");
        if (mContext != null) {
            try {
                mContext.unbindService(mAppStsManagerConnection);
            } catch (Exception e) {
                GLog.w(TAG, "unsubscribeAppManager() failed with: " + e.getMessage());
            }
        }
    }

    private void changeAppErrorCode(int id, int errorCode, boolean isDisabledByAppManager) {
        String appPackage = mIdToPackageName.get(id);
        GLog.d(TAG, "changeAppErrorCode: errorCode:"
                + errorCode + " id:" + id + " appPackage:" + appPackage +
                " isDisabledByAppManager:" + isDisabledByAppManager);
        DisabledAppModel appModel = getActualAppsStatusByPackageName(appPackage);
        if ((appModel != null) && (appModel.isDisabledByAppManager() != isDisabledByAppManager
                || appModel.getErrorCode() != errorCode || !appModel.isShouldChangeAvailable())) {
            appModel.setDisabledByAppManager(isDisabledByAppManager);
            appModel.setErrorCode(errorCode);
            appModel.setShouldChangeAvailable(true);
            notifyAppStatusChanged(appModel);
        }
    }

    private static class IncomingHandler extends Handler {
        private WeakReference<SubscribeAppManagerHelper> mWeakSubscribeAppManagerHelper;

        IncomingHandler(SubscribeAppManagerHelper subscribeAppManagerHelper) {
            super();
            mWeakSubscribeAppManagerHelper = new WeakReference<>(subscribeAppManagerHelper);
        }

        @Override
        public void handleMessage(Message msg) {
            GLog.d(TAG, "subscribeAppManager handleMessage: " + msg.toString());
            if (mWeakSubscribeAppManagerHelper.get() != null) {
                mWeakSubscribeAppManagerHelper.get()
                        .changeAppErrorCode(msg.what, msg.arg2, msg.arg2 != 0);
            } else {
                GLog.d(TAG, "mWeakSubscribeAppManageHelper.get() == null");
            }
        }
    }

    /**
     * SecondAppStsCallback
     */
    private static class SecondAppStsCallback extends ISecondAppStsCallback.Stub {

        private WeakReference<SubscribeAppManagerHelper> mWeakSubscribeAppManageHelper;

        SecondAppStsCallback(SubscribeAppManagerHelper subscribeAppManagerHelper) {
            super();
            mWeakSubscribeAppManageHelper = new WeakReference<>(subscribeAppManagerHelper);
        }

        @Override
        public void onSecondAppStsChange(SecondAppSts[] updateStatus) {
            GLog.d(TAG, "New updateStatus arrived");
            if (updateStatus == null) {
                GLog.d(TAG, "updateStatus is null," +
                        " assuming all second party apps are unavailable");
            } else {
                GLog.d(TAG, "updateStatus size " + updateStatus.length);
                for (SecondAppSts sas : updateStatus) {
                    GLog.d(TAG, "updateAppsStatus: " + sas.getPackageName()
                            + " available = " + sas.getAvailability());
                }
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (mWeakSubscribeAppManageHelper.get() != null) {
                    mWeakSubscribeAppManageHelper.get().updateAppsStatus(updateStatus);
                } else {
                    GLog.d(TAG, "mWeakSubscribeAppManageHelper.get() == null");
                }
            });
        }
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final SubscribeAppManagerHelper INSTANCE = new SubscribeAppManagerHelper();
    }

    public interface DisabledByAppManagerListener {
       default void onSecondPartyAppStatusChanged(DisabledAppModel disabledAppModel,
                                           boolean shouldChangeAvailability) {}
       default void onAvailableAppsChanged(Set<String> appsAvailableByAppManager) {}
    }
}

