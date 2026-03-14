/**
 * @file      TbmFotaHmiUpdateService.java
 * @brief     Service class for tbm update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.FotaAudioModeManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateData;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;

import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaOngoingUpdatePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaUpdateCompletePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaUpdateErrorPopup;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief TbmFotaHmiUpdateService is a background service responsible for getting intents from TbmFotaService.
 */
public class TbmFotaHmiUpdateService extends Service {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Instance of TbmFotaHmiUpdateReceiver.
     */
    private TbmFotaHmiUpdateReceiver mTbmFotaHmiUpdateReceiver;

    /**
     * Instance of EsmServiceConnection.
     */
    private EsmServiceConnection mEsmServiceConnection;

    /**
     * Variable to hold the instance of TbmFotaUpdateServiceBinder.
     */
    private IBinder mTbmFotaUpdateServiceBinder = new TbmFotaUpdateServiceBinder();

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * Instance of Messenger.
     */
    private Messenger mMessenger;

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Bundle bundle;
            IBinder binder;
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ESM_REBOOT_RECEIVER_CALLED);
            if (intent != null && intent.hasExtra(ESM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle != null && bundle.getBinder(ESM_SERVICE) != null) {
                    binder = bundle.getBinder(ESM_SERVICE);
                    mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ESM_REBOOT_RECEIVER_BINDER);
                    registerToExtendedServiceManager(binder);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief This method used to register mTbmFotaHmiUpdateReceiver, mExtSrvMgnBroadcastReceiver and initialises popup
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ONCREATE_CALLED);
        mEsmServiceConnection = new EsmServiceConnection();
        TbmFotaUpdatePopupPresenter.getInstance().initialize(getApplicationContext());
        StatusBarManager.getInstance(getApplicationContext());
        IntentFilter extendedSrvIntent = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, extendedSrvIntent, ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_NOTIFICATION);
        intentFilter.addAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOTIFICATION);
        intentFilter.addAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_GREY_OUT_ICON_CLICK);
        intentFilter.addAction(TbmFotaHmiConstants.ACTION_TBM_USER_INTERACTION);
        mTbmFotaHmiUpdateReceiver = new TbmFotaHmiUpdateReceiver();
        registerReceiver(mTbmFotaHmiUpdateReceiver, intentFilter);
        TraceLog.exitLog();
    }

    /**
     * Called by the system to notify a Service that it is no longer used and is being removed.  The
     * service should clean up any resources it holds (threads, registered
     * receivers, etc) at this point.  Upon return, there will be no more calls
     * in to this Service object and it is effectively dead.  Do not call this method directly.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        if (mExtSrvMgnBroadcastReceiver != null) {
            unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        }
        if (mTbmFotaHmiUpdateReceiver != null) {
            unregisterReceiver(mTbmFotaHmiUpdateReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * Return the communication channel to the service.  May return null if clients can not bind to the service.
     * @param intent The Intent that was used to bind to this service.
     * @return Return an IBinder through which clients can call on to the service.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_UPDATE_SERVICE_ONBIND_CALLED);
        mMessenger = new Messenger(new IncomingMessageHandler());
        if (!mBindStatus) {
            initTbmFotaHmiServiceStartup(intent);
        }
        TraceLog.exitLog();
        return mMessenger.getBinder();
    }

    /**
     * This method is responsible for initialization of ESM Service.
     * @param intent Intent
     */
    private void initTbmFotaHmiServiceStartup(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ONBIND_CALLED_WITH_ESM_SERVICE_BINDER);
            initiateExtSrv(intent.getExtras().getBinder(ESM_SERVICE));
        } else {
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ONBIND_CALLED_WITHOUT_ESM_SERVICE_BINDER);
            bindEsmService(getApplicationContext());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to bind popup service.
     * @param context : Instance of Context.
     */
    private void bindEsmService(Context context) {
        TraceLog.entryLog();
        try {
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE);
            intentExtService.setClassName(ESM_PACKAGE, ESM_SERVICE);
            if (context.bindService(intentExtService, mEsmServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_SUCCESS,
                        TbmFotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_FAILED,
                        TbmFotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    TbmFotaHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to initiate all framework service.
     * @param service IBinder of ExtendedServiceManager service.
     */
    private void initiateExtSrv(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_SERVICE_INITIATE_EXT_SERVICE_WITH_ESM_SERVICE_BINDER);
            registerToExtendedServiceManager(service);
            TbmFotaUpdatePopupPresenter.getInstance().setPopUpBinder(service);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param esmBinder IBinder of ExtendedServiceManager service.
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_REGISTER_TO_EXTENDED_SERVICE_METHOD);
        if (esmBinder != null) {
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_REGISTER_TO_EXTENDED_SERVICE_BINDER_NOT_NULL);
            ExtSrvManager.setBinder(esmBinder);
            FotaAudioModeManager.getInstance().init();
        } else {
            mLogUtility.warn(TbmFotaHmiLogIds.TBM_FOTA_HMI_REGISTER_TO_EXTENDED_SERVICE_BINDER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief ESMServiceConnection class used to handle service connection events.
     */
    class EsmServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                mBindStatus = true;
                mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                registerToExtendedServiceManager(service);
                TbmFotaUpdatePopupPresenter.getInstance().setPopUpBinder(service);

            } catch (NullPointerException exception) {
                mLogUtility.warn(TbmFotaHmiLogIds.TBMPOPUPMODEL_SERVICECONNECTED_EXCEPTION,
                        TbmFotaHmiConstants.TAG + " Exception: " + exception.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mBindStatus = false;
            mLogUtility.info(TbmFotaHmiLogIds.TBMPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Binder class of TbmFotaHmiUpdateService.
     */
    private class TbmFotaUpdateServiceBinder extends Binder {
        TbmFotaHmiUpdateService getService() {
            return TbmFotaHmiUpdateService.this;
        }
    }

    /**
     * @brief Handler to get SytemState from TbmService and NotifyPowerButton.
     */
    private class IncomingMessageHandler extends Handler {

        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVED_INCOMING_MESSAGE_HANDLER);
            UserInteractionManager userInteractionManager
                        = UserInteractionManager.getInstance(getApplicationContext());
            switch (msg.what) {
                case TbmFotaHmiConstants.SYSTEM_STATE :
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVED_SYSTEM_STATE_IN_INCOMING_MESSAGE_HANDLER,
                            " System State " + msg.arg1);
                    userInteractionManager.setSystemStateStatus(msg.arg1);
                    Bundle mBundle = (Bundle) msg.obj;
                    if (msg.arg1 == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVED_SYSTEM_STATE_TIMED,
                                " System State " + TbmFotaHmiConstants.SYSTEM_STATE_TIMED);
                        userInteractionManager.timerNeedsToStart();
                        showTbmPopup(mBundle, true);
                    } else if (msg.arg1 == TbmFotaHmiConstants.SYSTEM_STATE_FULL) {
                        stopTimer(userInteractionManager);
                        showTbmPopup(mBundle, false);
                    } else {
                        stopTimer(userInteractionManager);
                    }
                    break;
                case TbmFotaHmiConstants.POWER_BUTTON_PRESSED :
                    mLogUtility.info(TbmFotaHmiLogIds
                            .TBMFOTAHMI_RECEIVED_POWER_BUTTON_PRESSED_IN_INCOMING_MESSAGE_HANDLER);
                    userInteractionManager.userPressedPowerButton();
                    break;
                case TbmFotaHmiConstants.USER_ON_OFF_CHANGED :
                    boolean isUserOnOff = (msg.arg1 == TbmFotaHmiConstants.USER_ON) ? true : false;
                    mLogUtility.info(TbmFotaHmiLogIds
                                    .TBMFOTAHMI_RECEIVED_USER_ON_OFF_STATUS_IN_INCOMING_MESSAGE_HANDLER,
                            " isUserOnOff: " + isUserOnOff);
                    userInteractionManager.setUserOnOffStaus(isUserOnOff);
                    if (userInteractionManager.getmTbmUpdateStatus() == TbmFotaHmiConstants.POPUP_TBM_UPDATE_END
                            && isUserOnOff) {
                        showTbmUpdateCompletePopup();
                    }
                    break;
                default:
                    super.handleMessage(msg);
                    break;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to show Tbm Popups.
     * @param mBundle : date related to popup.
     * @param isSystemStateTimed : SystemState TIMED or NOT
     */
    private void showTbmPopup(Bundle mBundle, boolean isSystemStateTimed) {
        TraceLog.exitLog();
        int tbmStatus = TbmFotaHmiConstants.DEFAULT_TBM_STATUS;
        int eCallValue = TbmFotaHmiConstants.DEFAULT_ECALL_VALUE;
        if (mBundle != null) {
            tbmStatus = mBundle.getInt(TbmFotaHmiConstants.TBM_STATUS);
            eCallValue = mBundle.getInt(TbmFotaHmiConstants.ECALL_VALUE);
        }
        boolean userOnOff = UserInteractionManager.getInstance(getApplicationContext()).getUserOnOffStatus();
        TbmFotaUpdatePopupPresenter mtTbmFotaUpdatePopupPresenter =
                (TbmFotaUpdatePopupPresenter) TbmFotaUpdatePopupPresenter
                .getInstance();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_NEEDS_TO_SHOW_POPUP, " Tbm Status Code: "
                + tbmStatus + ", isUserOnOff: " + userOnOff + ", EcallValue: " + eCallValue);
        switch (tbmStatus) {
            case TbmFotaHmiConstants.POPUP_TBM_UPDATE_START:
                if (!mtTbmFotaUpdatePopupPresenter.isShowing(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START)) {
                    TbmFotaOngoingUpdatePopup mTbmFotaOngoingUpdatePopup
                            = TbmFotaOngoingUpdatePopup.getInstance(getApplicationContext());
                    mTbmFotaOngoingUpdatePopup.setIsUserOnOff(userOnOff);
                    mTbmFotaOngoingUpdatePopup.setECallValue(eCallValue);
                    mTbmFotaOngoingUpdatePopup
                            .setCurrentTbmUpdateStat(TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL);
                    mTbmFotaOngoingUpdatePopup.show(new TbmFotaUpdateData());
                    if (isSystemStateTimed) {
                        UserInteractionManager.getInstance(getApplicationContext()).startTimer();
                    }
                } else {
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_SHOWING_ONGOING_POPUP);
                }
                break;
            case TbmFotaHmiConstants.POPUP_TBM_UPDATE_END:
                if (!mtTbmFotaUpdatePopupPresenter.isShowing(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END)) {
                    if (!userOnOff) {
                        mtTbmFotaUpdatePopupPresenter.dismissAllPopup();
                        StatusBarManager.getInstance(getApplicationContext()).hideTbmUpdateStatus();
                        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_RECEIVES_UPDATE_COMPLETE_IN_USER_OFF);
                    } else {
                        TbmFotaUpdateCompletePopup mTbmFotaUpdateCompletePopup
                                = new TbmFotaUpdateCompletePopup(getApplicationContext());
                        mTbmFotaUpdateCompletePopup.show(new TbmFotaUpdateData());
                        if (isSystemStateTimed) {
                            UserInteractionManager.getInstance(getApplicationContext()).startTimer();
                        }
                    }
                } else {
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_SHOWING_COMPLETE_POPUP);
                }
                break;
            case TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL:
                if (!mtTbmFotaUpdatePopupPresenter.isShowing(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL)) {
                    TbmFotaUpdateErrorPopup mTbmFotaUpdateErrorPopup = TbmFotaUpdateErrorPopup
                            .getInstance(getApplicationContext());
                    mTbmFotaUpdateErrorPopup.setIsUserOnOff(userOnOff);
                    mTbmFotaUpdateErrorPopup.show(new TbmFotaUpdateData());
                    if (isSystemStateTimed) {
                        UserInteractionManager.getInstance(getApplicationContext()).startTimer();
                    }
                } else {
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_SHOWING_ERROR_POPUP);
                }
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop one minute UserInteraction.
     * @param userInteractionManager : Instance of UserInteractionManager.
     */
    private void stopTimer(UserInteractionManager userInteractionManager) {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVED_SYSTEM_STATE_NOT_TIMED,
                " System State " + TbmFotaHmiConstants.SYSTEM_STATE_NOT_TIMED);
        userInteractionManager.stopTimer();
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to show TbmCompletePopup in UserOn.
     */
    private void showTbmUpdateCompletePopup() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SERVICE_SHOW_TBM_UPDATE_COMPLETE_POPUP_IN_USERON);
        TbmFotaUpdatePopupPresenter mtTbmFotaUpdatePopupPresenter = (TbmFotaUpdatePopupPresenter)
                TbmFotaUpdatePopupPresenter.getInstance();
        if (!mtTbmFotaUpdatePopupPresenter.isShowing(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END)) {
            TbmFotaUpdateCompletePopup mTbmFotaUpdateCompletePopup
                    = new TbmFotaUpdateCompletePopup(getApplicationContext());
            mTbmFotaUpdateCompletePopup.show(new TbmFotaUpdateData());
            UserInteractionManager userInteractionManager
                    = UserInteractionManager.getInstance(getApplicationContext());
            if (userInteractionManager.getSystemStateStatus() == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                userInteractionManager.startTimer();
            }
        }
        TraceLog.entryLog();
    }
}
