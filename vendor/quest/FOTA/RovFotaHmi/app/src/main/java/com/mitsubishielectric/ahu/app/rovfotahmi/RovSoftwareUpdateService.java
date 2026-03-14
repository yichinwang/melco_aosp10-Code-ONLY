/**
 * @file RovSoftwareUpdateService.java
 * @brief Service class for software update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi;

import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.ACTION_FINISH;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.KEY_INSTALLATION_STATUS;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.KEY_SYSTEM_STATE;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_POWER_BUTTON_PRESSED;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_REGISTER_CLIENT;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_REGISTER_CLIENT_EV;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_REQUEST_INSTALLATION_FINISH;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_SYSTEM_STATE_CHANGE;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_USER_INTERACTION_TIMER_EXPIRED;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0970;
import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.ROV_FOTA_VEHICLE_LINE;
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
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.IRoVServiceCallback;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief RovSoftwareUpdateService is a background service responsible for getting intents from other apps.
 */
public class RovSoftwareUpdateService extends Service implements IRoVServiceCallback {

    /**
     * Instance of LogUtility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Bundle bundle;
            IBinder binder;
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ESM_REBOOT_RECEIVER_CALLED);
            if (intent != null && intent.hasExtra(ESM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle != null && bundle.getBinder(ESM_SERVICE) != null) {
                    binder = bundle.getBinder(ESM_SERVICE);
                    mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ESM_REBOOT_RECEIVER_BINDER);
                    registerToExtendedServiceManager(binder);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Instance of RovSoftwareUpdateReceiver.
     */
    private RovSoftwareUpdateReceiver mSoftwareUpdateReceiver;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;
    /**
     * Instance of PopupServiceConnection.
     */
    private EsmServiceConnection mEsmServiceConnection;

    /**
     * Messenger object to send messages from ROVFotaService to ROVFotaHMI via IncomingHandler.
     */
    private Messenger mRovFotaHmiMessenger;

    /**
     * Keeps track of all current registered clients.
     */
    private Messenger mRovFotaServiceMessenger;

    /**
     * @brief This method initialises ConnectionPolicyManager object
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " RovSoftwareUpdateService_ONCREATE_CALLED");
        mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ONCREATE_CALLED);
        mEsmServiceConnection = new EsmServiceConnection();
        SoftwareUpdatePopupPresenter.getInstance().initialize(getApplicationContext());
        DriverDistractionPresenter.getInstance().initialize(getApplicationContext());
        SoftwareUpdatePopupPresenter.getInstance().setServiceCallback(this);

        IntentFilter extendedSrvIntent = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, extendedSrvIntent, ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        intentFilter.addCategory(RovFotaHmiConstants.CATEGORY_CONFIRMATION_POPUP);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_NOTIFICATION);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_PROGRESS_MSG);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_COMPLETE);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_ERROR_MSG);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_REBOOT_REQUEST);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_CLOSE);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_CONNECTIVITY);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_ESTIMATED_TIME);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_ROV_UPDATE_VEHICLE_LINE_MSG);
        intentFilter.addAction(RovFotaHmiConstants.HU_ROV_DISABLED_ITEM_FOTA_ACTION);
        intentFilter.addAction(RovFotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP);

        mSoftwareUpdateReceiver = new RovSoftwareUpdateReceiver();
        registerReceiver(mSoftwareUpdateReceiver, intentFilter);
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
        mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ONDESTROY_CALLED);
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        if (mSoftwareUpdateReceiver != null) {
            unregisterReceiver(mSoftwareUpdateReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * Return the communication channel to the service.  May return null if
     * clients can not bind to the service.  The returned
     * {@link IBinder} is usually for a complex interface
     * that has been <a href="{@docRoot}guide/components/aidl.html">described using
     * aidl</a>.
     * <p><em>Note that unlike other application components, calls on to the
     * IBinder interface returned here may not happen on the main thread
     * of the process</em>.  More information about the main thread can be found in
     * <a href="{@docRoot}guide/topics/fundamentals/processes-and-threads.html">Processes and
     * Threads</a>.</p>
     *
     * @param intent The Intent that was used to bind to this service,
     *               as given to {@link Context#bindService
     *               Context.bindService}.  Note that any extras that were included with
     *               the Intent at that point will <em>not</em> be seen here.
     * @return Return an IBinder through which clients can call on to the service.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "RovFotaHmi onBind Called");
        if (!mBindStatus) {
            initFotaHmiServiceStartup(intent);
        }
        TraceLog.exitLog();
        mRovFotaHmiMessenger = new Messenger(new IncomingHandler());
        return mRovFotaHmiMessenger.getBinder();
    }

    /**
     * This method is responsible for initialization of ESM Service.
     *
     * @param intent Intent
     */
    private void initFotaHmiServiceStartup(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ONSTARTCOMMAND_CALLED_WITH_ESM_SERVICE_BINDER);
            initiateExtSrv(intent.getExtras().getBinder(ESM_SERVICE));
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Service not have IBinder of ESM_SERVICE");
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_ONSTARTCOMMAND_CALLED_WITHOUT_ESM_SERVICE_BINDER);
            bindEsmService(getApplicationContext());
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to bind popup service.
     */
    private void bindEsmService(Context context) {
        TraceLog.entryLog();
        try {
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE);
            intentExtService.setClassName(ESM_PACKAGE, ESM_SERVICE);
            if (context.bindService(intentExtService, mEsmServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        RovFotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        RovFotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.warn(RovFotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    RovFotaHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @param service IBinder of ExtendedServiceManager service.
     * @brief Method to initiate all framework service.
     */
    private void initiateExtSrv(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_WITH_ESM_SERVICE_BINDER);
            registerToExtendedServiceManager(service);
            SoftwareUpdatePopupPresenter.getInstance().setPopUpBinder(service);
            DriverDistractionPresenter.getInstance().setBinder(service);
        }
        TraceLog.exitLog();
    }

    /**
     * @param esmBinder IBinder of ExtendedServiceManager service.
     * @brief method to register extended service manager
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_REGISTER_TO_EXTENDED_SERVICE_METHOD);
        if (esmBinder != null) {
            mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_REGISTER_TO_EXTENDED_SERVICE_BINDER_NOT_NULL);
            ExtSrvManager.setBinder(esmBinder);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "esmBinder is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method for changing display status of activity or popup while Power button pressed.
     */
    private void changeDisplayStatusOfPopups() {
        TraceLog.entryLog();
        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(POPUP_ROV_SOFTWARE_UPDATE_FORCED)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION)
                || SoftwareUpdatePopupPresenter.getInstance().isShowing(POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0970)) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Current popup is AVAILABLE or FORCED or confirmation, so closing");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CURRENT_POPUP_IS_AVAILABLE_OR_FORCED_OR_CONFIRM);
            SoftwareUpdatePopupPresenter.getInstance().dismissAllPopup();
            sendFinishRequestToService();
        } else if (RovSoftwareUpdatePopupModel.sActivityDisplayStatus) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Current screen is timer picker, so closing");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CURRENT_SCREEN_IS_PICKER);
            Intent intent = new Intent(ACTION_FINISH);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            sendFinishRequestToService();
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Current screen is not desired");
        }
        TraceLog.exitLog();
    }

    /**
     * Sending finished status ROVFotaService
     */
    private void sendFinishRequestToService() {
        TraceLog.entryLog();
        try {
            if (mRovFotaServiceMessenger != null) {
                Message msg = Message.obtain(null, MSG_REQUEST_INSTALLATION_FINISH);
                mRovFotaServiceMessenger.send(msg);
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " sent request installation "
                        + "finish to service");
                mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SENDING_REQUEST_FINISH_TO_SERVICE);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " RemoteException " + e);
        }
        TraceLog.exitLog();
    }

    /**
     * System state change event received from ROVFotaService
     */
    private void systemStateChangeEventReceived(Message msg) {
        TraceLog.entryLog();
        if (msg == null) {
            return;
        }
        Bundle bundle = msg.getData();
        if (bundle != null) {
            boolean isTimed = bundle.getBoolean(KEY_SYSTEM_STATE);
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " system state received is "
                    + isTimed);
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SYSTEM_STATE_CHANGE_EVENT_RECEIVED_IN_BUNDLE);
            SoftwareUpdatePopupPresenter.getInstance().setSystemState(isTimed);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " system state received is ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SYSTEM_STATE_CHANGE_EVENT_RECEIVED_IN_BUNDLE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param msg : Instance of Message.
     * @brief Vehicle line variant change event received from ROVFotaService
     */
    private void evConfigEventReceived(Message msg) {
        TraceLog.entryLog();
        if (msg == null) {
            return;
        }
        Bundle bundle = msg.getData();
        if (bundle != null) {
            boolean isElectric = bundle.getBoolean(ROV_FOTA_VEHICLE_LINE);
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " EV state received is "
                    + isElectric);
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_VEHICLE_STATE_CHANGE_EVENT_RECEIVED_IN_BUNDLE,
                    " isElectric value: " + isElectric);
            SoftwareUpdatePopupPresenter.getInstance().setEvState(isElectric);
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, " EV received is ");
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_VEHICLE_STATE_CHANGE_EVENT_RECEIVED_IN_BUNDLE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method notified from model, that user interaction timer expired.
     */
    @Override
    public void onUserInteractionTimerExpired() {
        TraceLog.entryLog();
        try {
            if (mRovFotaServiceMessenger != null) {
                Message msg = Message.obtain(null, MSG_USER_INTERACTION_TIMER_EXPIRED);
                Bundle bundle = new Bundle();
                if (SoftwareUpdatePopupPresenter.getInstance()
                        .isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS)) {
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                            "Current popup is progress, so sending true value ");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CURRENT_POPUP_IS_UPDATE_PROGRESS);
                    bundle.putBoolean(KEY_INSTALLATION_STATUS, true);
                } else {
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                            "Current popup is not progress, so sending false value ");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CURRENT_POPUP_IS_NOT_UPDATE_PROGRESS);
                    bundle.putBoolean(KEY_INSTALLATION_STATUS, false);
                }
                msg.setData(bundle);
                mRovFotaServiceMessenger.send(msg);
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Message for user interaction timer expired sent");
                mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_EXPIRED_MSG_SENT);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Exception while sending"
                    + " user interaction timer expired message " + e);
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_TIMER_EXPIRED_MSG_SENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief ESMServiceConnection class used to handle service connection events.
     */
    class EsmServiceConnection implements ServiceConnection {

        /**
         * @param name    : Instance of Component name.
         * @param service : Instance of IBinder.
         * @brief Method used to handle when the service has been connected.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                mBindStatus = true;
                mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                registerToExtendedServiceManager(service);
                SoftwareUpdatePopupPresenter.getInstance().setPopUpBinder(service);
                DriverDistractionPresenter.getInstance().setBinder(service);
            } catch (SecurityException e) {
                mLogUtility.warn(RovFotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_EXCEPTION, e.getMessage(),
                        RovFotaHmiConstants.TAG + " Exception: " + e.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @param name : Instance of Component name.
         * @brief Method used to handle when the service has been disconnected.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mBindStatus = false;
            mLogUtility.info(RovFotaHmiLogIds.SWPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected",
                    RovFotaHmiConstants.TAG + " Extended service is disconnected");
            DriverDistractionPresenter.getInstance().onServiceDisconnected();

            TraceLog.exitLog();
        }
    }

    /**
     * Handler of incoming messages from ROVFotaService module.
     */
    private class IncomingHandler extends Handler {

        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            if (msg == null) {
                return;
            }
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "IncomingHandler onHandleMessage called"
                    + msg.what);
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_MESSAGE_RECEIVED_IN_INCOMING_HANDLER,
                    " handle message " + msg.what);
            switch (msg.what) {
                case MSG_REGISTER_CLIENT:
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Messenger instance received "
                            + "from ROVFotaService");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SERVICE_MESSENGER_RECEIVED);
                    mRovFotaServiceMessenger = msg.replyTo;
                    break;
                case MSG_POWER_BUTTON_PRESSED:
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Power button pressed event received ");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_POWER_BUTTON_PRESSED_EVENT_RECEIVED);
                    changeDisplayStatusOfPopups();
                    break;
                case MSG_SYSTEM_STATE_CHANGE:
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "System state changed");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SYSTEM_STATE_CHANGE_EVENT_RECEIVED);
                    systemStateChangeEventReceived(msg);
                    break;
                case MSG_REGISTER_CLIENT_EV:
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "EV Messenger instance received "
                            + "from ROVFotaService");
                    mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_SERVICE_EV_MESSENGER_RECEIVED);
                    evConfigEventReceived(msg);
                    break;
                default:
                    super.handleMessage(msg);
            }
            TraceLog.exitLog();
        }
    }
}
