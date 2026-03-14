/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IBinder.DeathRecipient;
import android.os.RemoteException;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupService;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.List;

/**
 * Popup Service.
 */
public class PopupService extends Service {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupService";

    /**
     * Log object.
     */
    private final ServiceLog mLog = new ServiceLog(LogConstants.POPS_FID, getClass().toString());

    /**
     * Function of popup state management.
     */
    private PopupStateManager mPopupStateManager;
    /**
     * Function of popup displayable judgement.
     */
    private PopupDisplayJudge mPopupDisplayJudge;
    /**
     * Function of adding or deleting views for popups.
     */
    private PopupViewControl mPopupViewControl;
    /**
     * Function of popup information notification.
     */
    private PopupNotificator mPopupNotificator;

    /**
     * Receipt number counter.
     */
    private int mReceiptNumberCounter;

    /**
     * Death recipient list.
     */
    private final SparseArray<RequestorDeathRecipient> mDeathRecipients =
        new SparseArray<>();

    /**
     * Lock object.
     */
    private final Object mLock = new Object();

    private final BroadcastReceiver mLocaleChangeReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_LOCALECHANGE)
                    .put(Configuration.LOCALE_CHANGE_ENABLED)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            Logger.d(TAG, "BroadcastReceiver#onReceive");
            if (Configuration.LOCALE_CHANGE_ENABLED && (mPopupViewControl != null)) {
                mPopupViewControl.localeChangeView();
            }
        }
    };

    private final BroadcastReceiver mExtSrvMngReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ESM_REBOOT)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            if (esmBinder != null) {
                addService(esmBinder);
            }
        }
    };

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
        new IVehiclePowerServiceListener.Stub() {
            @Override
            public void onAppStart() {
                Logger.d(TAG, "onAppStart");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTART_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
                try {
                    VehiclePowerServiceManager.getInstance().startComplete(
                        PopupService.class.getCanonicalName());
                } catch (RemoteException e) {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTART_ERROR)
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end
                }
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTART_FINISH)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }

            @Override
            public void onAppRestart() {
                Logger.d(TAG, "onAppRestart");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESTART_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
                try {
                    VehiclePowerServiceManager.getInstance().restartCompleteEfw(
                        PopupService.class.getCanonicalName());
                } catch (RemoteException e) {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESTART_ERROR)
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end
                }
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESTART_FINISH)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }

            @Override
            public void onAppStop() {
                Logger.d(TAG, "onAppStop");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTOP_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
                try {
                    VehiclePowerServiceManager.getInstance().stopCompleteEfw(PopupService.class.getCanonicalName());
                } catch (RemoteException e) {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTOP_ERROR)
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end
                }
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPSTOP_FINISH)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }

            @Override
            public void onAppResume() {
                Logger.d(TAG, "onAppResume");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESUME_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
                try {
                    VehiclePowerServiceManager.getInstance().resumeCompleteEfw(
                        PopupService.class.getCanonicalName());
                } catch (RemoteException e) {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESUME_ERROR)
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end
                }
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONAPPRESUME_FINISH)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }
        };

    private void addService(IBinder esmBinder) {
        Logger.d(TAG, esmBinder + " addService:POPUP_SERVICE " + mBinder);
        ExtSrvManager.setBinder(esmBinder);
        ExtSrvManager.getInstance().addService(Const.POPUP_SERVICE, mBinder);
    }

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        LogdogCyclic.getInstance(LogConstants.POPS_FID).initialize();
        mLog.logOnCreate();
        Logger.d(TAG, "onCreate");
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONCREATE_START)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end

        registerReceiver(mExtSrvMngReceiver, new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT),
            Const.ACCESS_MELCO_SERVICES, null);
        registerReceiver(mLocaleChangeReceiver, new IntentFilter(Intent.ACTION_LOCALE_CHANGED));

        mPopupStateManager = new PopupStateManager(this);
        mPopupDisplayJudge = new PopupDisplayJudge(this);
        mPopupViewControl = new PopupViewControl(this);
        mPopupNotificator = new PopupNotificator();

        mPopupDisplayJudge.setUp(mPopupStateManager);
        mPopupViewControl.setUp(mPopupStateManager, mPopupNotificator);
        mPopupNotificator.setUp(mPopupStateManager);

        mPopupDisplayJudge.start();

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONCREATE_END)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
    }

    /**
     * Lifecycle onDestory.
     */
    @Override
    public void onDestroy() {
        mLog.logOnDestroy();
        Logger.d(TAG, "onDestroy");
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONDESTROY_START)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        mPopupDisplayJudge.stop();
        mPopupViewControl.tearDown();

        unregisterReceiver(mLocaleChangeReceiver);
        unregisterReceiver(mExtSrvMngReceiver);

        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONDESTROY_END)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        LogdogCyclic.getInstance(LogConstants.POPS_FID).terminate();
        super.onDestroy();
    }

    /**
     * Lifecycle onStartCommand.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mLog.logOnStartCommand();
        Logger.d(TAG, "onStartCommand " + intent + " " + flags + " " + startId);
        if (intent != null && intent.getExtras() != null) {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ONSTARTCOMMAND_START)
                    .put(true)
                    .put(flags)
                    .put(startId)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
            try {
                IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                if (esmBinder != null) {
                    addService(esmBinder);

                    // notifyStartComplete
                    connectVps();
                }
            } catch (IllegalArgumentException | RemoteException e) {
                e.printStackTrace();
            }
        } else {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ONSTARTCOMMAND_START)
                    .put(false)
                    .put(flags)
                    .put(startId)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
            connectEsm(getApplicationContext());
        }

        Logger.d(TAG, "onStartCommand end");
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTARTCOMMAND_END)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        return START_STICKY;
    }

    private void connectVps()
        throws RemoteException {
        IBinder vpsmBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        if (vpsmBinder != null) {
            VehiclePowerServiceManager.setBinder(vpsmBinder);
            VehiclePowerServiceManager.getInstance().subscribeFWService(mVehiclePowerServiceListener,PopupService.class.getCanonicalName());
        }
    }

    private void connectEsm(final Context context) {
        Logger.d(TAG, "connectEsm " + context);
        final ServiceConnection aServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                Logger.d(TAG, "connectEsm onServiceConnected " + service);
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONSERVICECONNECTED_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                try {
                    addService(service);
                    connectVps();
                    context.unbindService(this);
                } catch (IllegalArgumentException | RemoteException e) {
                    e.printStackTrace();
                }

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONSERVICECONNECTED_END)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                Logger.d(TAG, "connectEsm onServiceDisconnected ");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONSERVICEDISCONNECTED_START)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONSERVICEDISCONNECTED_END)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end
            }
        };

        Intent extSrvMngIntent = new Intent();
        extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        // binding to extsrvmngservice
        context.bindService(extSrvMngIntent, aServiceConnection, Context.BIND_AUTO_CREATE);
        Logger.d(TAG, "connectEsm end");
    }

    /**
     * Lifecycle onBind.
     */
    @Override
    public IBinder onBind(Intent intent) {
        Logger.d(TAG, "onBind");
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONBIND_START)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        if (Configuration.POPUP_ALLOW_BIND) {
            Logger.d(TAG, "POPUP_ALLOW_BIND");
            return mBinder;
        }
        // logdogCyclic start
        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
            new LogdogCyclicData(LogConstants.LOGID_PS_ONBIND_END)
                .make(), LogdogConstants.LOG_LEVEL_INFO);
        // logdogCyclic end
        return null;
    }

    /**
     * IPopupService receive Implementation.
     */
    private final IPopupService.Stub mBinder = new IPopupService.Stub() {
        @Override
        public int showExt(ExtPopupReqInfo popupReqInfo, IPopupNotificationListener listener)
            throws RemoteException {
            Logger.d(TAG, "aidl--> showExt callingUid:" + Binder.getCallingUid());
            if (popupReqInfo == null) {
                RemoteException re = new RemoteException("popupReqInfo is null");
                re.addSuppressed(new NullPointerException());
                throw re;
            }

            // logdogCyclic start
            LogdogCyclicData data = new LogdogCyclicData(LogConstants.LOGID_PS_SHOW)
                .put(Binder.getCallingUid()).put(Binder.getCallingPid());
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                popupReqInfo.log(data).make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            return showInternal(popupReqInfo, listener);
        }

        @Override
        public boolean cancel(int receiptNumber, boolean needReply) throws RemoteException {
            Logger.d(TAG, "aidl--> cancel callingUid:" + Binder.getCallingUid());

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_CANCEL)
                    .put(Binder.getCallingUid()).put(Binder.getCallingPid())
                    .put(receiptNumber)
                    .put(needReply)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            // Acceptance check.
            if (!checkRequestAccept(receiptNumber, Binder.getCallingUid())) {
                return false;
            }

            // Post cancel to display judgment.
            mPopupDisplayJudge.postCancel(receiptNumber, needReply);

            return true;
        }

        @Override
        public boolean update(int receiptNumber, boolean operationEnabled,
            Bundle displayStrings, Bundle displayImages) throws RemoteException {
            Logger.d(TAG, "aidl--> update callingUid:" + Binder.getCallingUid());

            // Acceptance check.
            if (!checkRequestAccept(receiptNumber, Binder.getCallingUid(), true, false)) {
                return false;
            }

            // Post update to display judgment.
            ExtPopupUpdateInfo popupUpdateInfo = new ExtPopupUpdateInfo();
            popupUpdateInfo.setDisplayStrings(displayStrings).setDisplayImages(displayImages)
                .setOperationEnabled(operationEnabled);
            mPopupDisplayJudge.postUpdate(receiptNumber, popupUpdateInfo);

            return true;
        }

        @Override
        public boolean updateExt(int receiptNumber, ExtPopupUpdateInfo popupUpdateInfo) throws RemoteException {
            Logger.d(TAG, "aidl--> updateExt callingUid:" + Binder.getCallingUid());
            if (popupUpdateInfo == null) {
                RemoteException re = new RemoteException("popupUpdateInfo is null");
                re.addSuppressed(new NullPointerException());
                throw re;
            }

            // logdogCyclic start
            LogdogCyclicData data = new LogdogCyclicData(LogConstants.LOGID_PS_UPDATE)
                .put(Binder.getCallingUid()).put(Binder.getCallingPid())
                .put(receiptNumber);
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                popupUpdateInfo.log(data).make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            // Acceptance check.
            if (!checkRequestAccept(receiptNumber, Binder.getCallingUid(), true, true)) {
                return false;
            }

            // Post update to display judgment.
            mPopupDisplayJudge.postUpdate(receiptNumber, popupUpdateInfo);

            return true;
        }

        @Override
        public boolean addObserver(IPopupObserver popupObserver) throws RemoteException {
            Logger.d(TAG, "aidl--> addObserver callingUid:" + Binder.getCallingUid());

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ADDOBSERVER)
                    .put(Binder.getCallingUid()).put(Binder.getCallingPid())
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            return mPopupNotificator.addObserver(popupObserver);
        }

        @Override
        public boolean removeObserver(IPopupObserver popupObserver) throws RemoteException {
            Logger.d(TAG, "aidl--> removeObserver callingUid:" + Binder.getCallingUid());

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_REMOVEOBSERVER)
                    .put(Binder.getCallingUid()).put(Binder.getCallingPid())
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            return mPopupNotificator.removeObserver(popupObserver);
        }

        @Override
        public PopupStatus[] getStackInfo() throws RemoteException {
            Logger.d(TAG, "aidl--> getStackInfo callingUid:" + Binder.getCallingUid());
            return mPopupNotificator.getStackInfo();
        }

        @Override
        public boolean isChecked(int resourceId) throws RemoteException {
            Logger.d(TAG, "aidl--> isChecked callingUid:" + Binder.getCallingUid());

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ISCHECKED)
                    .put(Binder.getCallingUid()).put(Binder.getCallingPid())
                    .put(resourceId)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            return mPopupViewControl.isChecked(resourceId);
        }
    };

    private int showInternal(BaseExtPopupReqInfo popupReqInfo, IPopupNotificationListener listener)
        throws RemoteException {
        Logger.d(TAG, "showInternal");
        int receiptNumber;

        synchronized (mLock) {
            // Issue a reception number
            if (mReceiptNumberCounter == Integer.MAX_VALUE) {
                mReceiptNumberCounter = 0;
            }
            receiptNumber = mReceiptNumberCounter;
            mReceiptNumberCounter++;
        }

        // Post show to display judgment.
        mPopupDisplayJudge.postShow(receiptNumber, popupReqInfo, listener, Binder.getCallingUid());

        // Registration to death recipient.
        registerDeathRecipient(listener, Binder.getCallingUid());

        return receiptNumber;
    }

    private boolean checkRequestAccept(int receiptNumber, int uid) {
        return checkRequestAccept(receiptNumber, uid, false, false);
    }

    /**
     * Acceptance check.
     *
     * @param receiptNumber Receipt number.
     * @param uid           Requestor uid.
     * @return True if accepted.
     */
    private boolean checkRequestAccept(int receiptNumber, int uid, boolean typeCheck, boolean isExtRequest) {
        Logger.d(TAG, "checkRequestAccept receiptNumber:" + receiptNumber);
        boolean accept = false;

        Logger.d(TAG, "checkRequestAccept getStackSize:" + mPopupStateManager.getStackSize());
        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            for (PopupInfo info : popupStack) {
                if ((info != null) && (info.getReceiptNumber() == receiptNumber) && (info.getRequestorUid() == uid)) {
                    if (typeCheck) {
                        boolean isExt = (info.getPopupReqInfo() instanceof ExtPopupReqInfo);
                        if (isExt == isExtRequest) {
                            accept = true;
                        }
                    } else {
                        accept = true;
                    }
                    break;
                }
            }
        }

        return accept;
    }

    /**
     * Register death recipient.
     *
     * @param listener   Listener.
     * @param callingUid Calling uid.
     */
    private void registerDeathRecipient(IPopupNotificationListener listener, int callingUid)
        throws RemoteException {
        synchronized (mDeathRecipients) {
            if (mDeathRecipients.get(callingUid) != null) {
                Logger.d(TAG, "registerDeathRecipient uid exist");
                return;
            }

            IBinder binder = listener.asBinder();
            if (binder == null) {
                return;
            }

            RequestorDeathRecipient data = new RequestorDeathRecipient(binder, callingUid);
            binder.linkToDeath(data, 0);

            mDeathRecipients.put(callingUid, data);
        }
    }

    /**
     * Death recipient implementation class.
     */
    private final class RequestorDeathRecipient implements DeathRecipient {
        private final int mUid;
        private final IBinder mBinder;

        RequestorDeathRecipient(IBinder binder, int uid) {
            mBinder = binder;
            mUid = uid;
        }

        @Override
        public void binderDied() {
            Logger.d(TAG, "binderDied uid:" + mUid + " run thread:" + Thread.currentThread().getName());
            if (mBinder != null) {
                mBinder.unlinkToDeath(this, 0);
            }

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_BINDERDIED)
                    .put(mUid)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end

            mPopupDisplayJudge.postCancel(mUid);
            synchronized (mDeathRecipients) {
                mDeathRecipients.remove(mUid);
            }
        }
    }
}
