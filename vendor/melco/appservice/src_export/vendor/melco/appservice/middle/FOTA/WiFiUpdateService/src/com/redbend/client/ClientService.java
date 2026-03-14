/*
 *******************************************************************************
 *
 * ClientService.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Implements SmmService abstract class to handle events. Sends and receives
 * events, using intents to and from the BLL using BasicService. Registers
 * handlers for DIL events. In addition, has listeners for the device state that
 * generate BL events.
 *
 * Sends BL events:
 * D2B_PRODUCT_TYPE
 * D2B_AUTO_SELF_REG_INFO
 * D2B_STS_ROAMING
 * D2B_STS_VOICE_CALL_START
 * D2B_STS_VOICE_CALL_STOP
 */

package com.redbend.client;

import java.io.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.PowerManager;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.TelephonyManager;

import com.redbend.android.RbException.VdmError;
import com.redbend.app.*;
import com.redbend.client.ecu.EcuGetAttrRequestHandler;
import com.redbend.client.ecu.EcuGetNextCompRequestHandler;
import com.redbend.client.ecu.EcuInstallCompRequestHandler;
import com.redbend.client.ecu.EcuReadyToSyncHandler;
import com.redbend.client.ecu.SyncEcuHwRequestHandler;
import com.redbend.client.ecu.DilEcuScoutRequestHandler;
import com.redbend.client.self_repair.SelfRepairCampaignInitiatorHandler;
import com.redbend.client.self_repair.SelfRepairReportHandler;
import com.redbend.client.ui.*;
import com.redbend.client.uialerts.*;
import com.redbend.swm_common.uialerts.*;
import com.redbend.swm_common.permissions.PermissionHandler;
import com.redbend.swm_common.MultiUserUtils;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Implements SmmService abstract class to handle events. Sends and receives
 * events, using intents to and from the BLL using BasicService. Registers
 * handlers for DIL events. In addition, has listeners for the device state
 * that generate BL events.
 */
public class ClientService extends SmmService
{
    /* UI ALERT TYPES */

    private TreeSet<String> m_externalizeEventsList = new TreeSet<String>();

    private DataSaverBroadcastReceiver dataSaverReceiver;
    private DilPhoneStateListener listener;


    public final static int DMA_UI_ALERT_TYPE_INFO = 1;
    public final static int DMA_UI_ALERT_TYPE_CONFIRMATION = 2;
    public final static int DMA_UI_ALERT_TYPE_INPUT = 3;

    public final static String EVENT_NAME_FILTER = "event_name";
    public final static String SWMC_DIL_EVENT_ACTION  = "SwmcClient.SwmcDilEvent";
    public final static String COM_REDBEND_CLIENT_CATEGORY = "com.redbend.client";
    public static final String ANDROID_PERMISSION_ADMIN = "android.permission.BIND_DEVICE_ADMIN";

    public static enum PRODUCT_TYPE{
        SYSTEM,
        DOWNLOADABLE_TRUE,
        DOWNLOADABLE
    }

    protected TelephonyManager m_telephonyManager;
    private boolean m_killProc = false;

    private BroadcastReceiver m_rbAnalyticsManagerReceiver = null;
    private BroadcastReceiver m_uninstallReceiver = null;
    private BroadcastReceiver m_apkInstallReceiver = null;
    private BroadcastReceiver m_deviceUpdateReceiver = null;
    private BroadcastReceiver m_rbFcmReceiver = null;
    private static final String RB_ANALYTICS_INTENT_FILTER = "SwmClient.RB_ANALYTICS_STATE";
    private static final String RB_ANALYTICS_ENABLE_EXTRA_DATA = "enable_analytics";
    //Managed Space fix
    public static final String CLEAR_DATA_EVENT = "DMA_MSG_USER_CLEAR_DATA";
    private boolean m_duringManageSpace = false;
    private Context m_context;

    
    private void printClientVersion()
    {	
        String version;

        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            version = "unknown";
        }
        Log.d(LOG_TAG, " **** Red Bend Software Client Version: " + version + " ****");
    }

    private void sendProductTypeEvent(){
        PRODUCT_TYPE pType = getProductType(this);
        Log.d(LOG_TAG, "sendProductTypeEvent product type: " + pType.toString());
        Event product_type = new Event("D2B_PRODUCT_TYPE").addVar(new EventVar("DMA_VAR_PRODUCT_TYPE", pType.ordinal()));		
        sendEvent(product_type);
    }
    @Override
    public void onCreate() 
    {
        Log.i(LOG_TAG, "+onCreate");
        m_context = getApplicationContext();
        if(!BasicService.shouldCreateService(m_context))
        {
            Log.d(LOG_TAG, "onCreate: running under Jsystem and file " + m_context.getExternalFilesDir(null) + "/stop_smm exists - not creating the service!!!");
            return;
        }

        onCreateThreadFunc();
    }

    private int onCreateThreadFunc()
    {
    	Log.i(LOG_TAG, "+onCreateThreadFunc");
        super.onCreate();


        /* define the receiver by explicit name */
        defineIntentReceiver(COM_REDBEND_CLIENT_CATEGORY, "BasicService", getPackageName());		
        initExternalizeList();

        m_duringManageSpace = false; //Managed Space fix

        /* Get the telephony manager */
        m_telephonyManager = 
                (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);		
        printClientVersion();

        eventHandlersRegister();

        sendClientStartedNotification();
        initConnectivity();
        sendProductTypeEvent();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            createNotificationChannel();
        }

        setBackgroundNotification(1, R.drawable.ic_notify_rb, R.string.app_name, R.string.notify_text);

        // set auto self registration nodes
        String []autoSelfRegDomainInfo = new String[2];
        if (Ipl.iplGetAutoSelfRegDomainInfo(this, autoSelfRegDomainInfo) == 0){
            sendEvent(new Event("D2B_AUTO_SELF_REG_INFO").addVar(new
                    EventVar("DMA_VAR_AUTO_SELF_REG_DOMAIN_NAME", autoSelfRegDomainInfo[0])).addVar(new
                            EventVar("DMA_VAR_AUTO_SELF_REG_DOMAIN_PIN", autoSelfRegDomainInfo[1])));
        }
        
        // Register Receivers
        initBroadcastReceivers();

        //start RB Analytics Manager and set Analytics state in case this delivery includes Analytics
        if (RbAnalyticsHelper.isRbAnalyticsDelivery(getApplicationContext()))
        {
            //check and set RB Analytics
            boolean analyticsState = RbAnalyticsHelper.isRbAnalyticsRunning(getApplicationContext());
            RbAnalyticsHelper.setRbAnalyticsServiceState(getApplicationContext(),analyticsState);

            //init RB Analytics Manager
            initRbAnalyticsManagerReceiver();
        }

        // start MultiUserBroadcast Receiver
        MultiUserBroadcastReceiver multiUserReceiver = new MultiUserBroadcastReceiver();
        multiUserReceiver.setCSHandle(this);
        registerReceiver(multiUserReceiver,
        MultiUserBroadcastReceiver.getMultiUserBroadcastFilter(),
        MultiUserUtils.MULTI_USER_PERMISSION, null);

        if (!MultiUserUtils.isPrimaryUser(m_context)) {
            sendEvent(new Event("D2B_SCOMO_DEVINIT_POLLING_DISABLE"));
        }

        Log.d(LOG_TAG, "userSwitchReceiver register!");
        UserSwitchReceiver userSwitchReceiver = new UserSwitchReceiver();
        IntentFilter switchUserFilter = new IntentFilter();
        switchUserFilter.addAction(Intent.ACTION_USER_FOREGROUND);
        m_context.registerReceiver(userSwitchReceiver, switchUserFilter);

        if (!MultiUserUtils.isPrimaryUser(m_context)) {
            Intent newIntent = new Intent();
            newIntent.setAction(MultiUserUtils.MULTI_USER_CURRENT_USER_IS_NO_PRIMARY);
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                newIntent.setComponent(MultiUserUtils.getComponentName());
            }
            m_context.sendBroadcastAsUser(newIntent, MultiUserUtils.getMainUserHandle(),
                    MultiUserUtils.MULTI_USER_PERMISSION);
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);

        DataSaverUtils.setDataSaverShouldNotifyFlag(m_context, true);
                
        return 0;
    }

    /**
     * This event important to start the first communication between the DIL and SMM
     */
    private void sendClientStartedNotification() {
        Log.d(LOG_TAG, "sendClientStartedNotification");
        sendEvent(new Event("D2B_CLIENT_STARTED"));
    }

    /*
     * This method implements the API that allowing the OEM to start/stop 
     * RB Analytics service with broadcast intent, outside the SWMC application. 
     */
    private void initRbAnalyticsManagerReceiver(){
        m_rbAnalyticsManagerReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                Log.d(LOG_TAG, "RB Analytics receiver: action="+action);
                if (action.equals(RB_ANALYTICS_INTENT_FILTER)){
                    boolean enableAnalytics = intent.getBooleanExtra(RB_ANALYTICS_ENABLE_EXTRA_DATA, true);
                    RbAnalyticsHelper.setRbAnalyticsServiceState(getApplicationContext(), enableAnalytics);
                }
            }
        };
        registerReceiver(m_rbAnalyticsManagerReceiver, new IntentFilter(RB_ANALYTICS_INTENT_FILTER), 
                ANDROID_PERMISSION_ADMIN, null);
    }

    private void initBroadcastReceivers(){
        m_uninstallReceiver = new UninstallReceiver();
        m_apkInstallReceiver = new ApkInstallReceiver();
        m_deviceUpdateReceiver = new DeviceUpdateReceiver();
        m_rbFcmReceiver = new RBFcmReceiver();

        // UninstallReceiver
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.redbend.client.APK_REMOVED");
        registerReceiver(m_uninstallReceiver, intentFilter);

        // ApkInstallReceiver
        intentFilter = new IntentFilter();
        intentFilter.addAction("com.redbend.client.APK_INSTALLED");
        registerReceiver(m_apkInstallReceiver, intentFilter);

        // RBFcmReceiver
        intentFilter = new IntentFilter();
        intentFilter.addAction("com.google.android.c2dm.intent.RECEIVE");
        intentFilter.addAction("com.google.android.c2dm.intent.REGISTRATION");
        intentFilter.addCategory("com.redbend.client");
        registerReceiver(m_rbFcmReceiver, intentFilter, "com.google.android.c2dm.permission.SEND", null);

        // DeviceUpdateReceiver
        intentFilter = new IntentFilter();

        intentFilter.addAction("Emulation.InsertUsb");
        intentFilter.addAction("Emulation.UnplugUsb");
        intentFilter.addAction("Emulation.UsbInstall");
    
        intentFilter.addAction("Emulation.Schedule");
        intentFilter.addAction("Emulation.CancelSchedule");
        intentFilter.addAction("Emulation.GetERC");
        intentFilter.addAction("Emulation.SetERC");
        intentFilter.addAction("Emulation.GetDpERC");
        intentFilter.addAction("Emulation.SetDpERC");
        intentFilter.addAction("Emulation.RequestDST");
		intentFilter.addAction("Emulation.PostSettingsStatus");
        intentFilter.addAction("Emulation.ScomoAccept");
        intentFilter.addAction("EmulationScomoCancel");
        intentFilter.addAction("Emulation.StartSelfRepair");
        intentFilter.addAction("Emulation.CreateSnapshot");
		intentFilter.addAction("Emulation.Nia");
		intentFilter.addAction("Emulation.DataUploadCancel");

        intentFilter.addAction("SwmClient.ENABLE_PERIODIC_CHECK_FOR_UPDATES");
        intentFilter.addAction("SwmClient.DISABLE_PERIODIC_CHECK_FOR_UPDATES");
        intentFilter.addAction("SwmClient.CHANGE_PERIODIC_CHECK_FOR_UPDATES");
        intentFilter.addAction("SwmClient.CHECK_FOR_UPDATES_NOW");
        intentFilter.addAction("SwmClient.START_APPLICATION");
		intentFilter.addAction("SwmClient.START_DATA_UPLOAD_EXT_TOOL");
		registerReceiver(m_deviceUpdateReceiver, intentFilter, EventIntentService.PERMISSION, null);
    }

    public static boolean isSystemApplication(Context inContext){
        Log.i("ClientService", "+isSystemApplication");
        PackageManager pm = inContext.getPackageManager();
        ApplicationInfo appInfo;

        try {
            appInfo = pm.getApplicationInfo(inContext.getPackageName(), 0);
        } catch (NameNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            appInfo = null;
        }
        boolean isSystemApp = false;
        if(appInfo != null){
            Log.i("ClientService", "isSystemApplication::appInfo != null");
            isSystemApp = ((appInfo.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0);
        }
        Log.i("ClientService", "-isSystemApplication::isSystemApp = " + isSystemApp);
        return isSystemApp;		
    }

    public static PRODUCT_TYPE getProductType(Context context) {
        boolean isSystem = ClientService.isSystemApplication(context);
        if(isSystem) {
            return PRODUCT_TYPE.SYSTEM;
        }

        return  context.getResources().getBoolean(R.bool.isTRUEProduct) ? PRODUCT_TYPE.DOWNLOADABLE_TRUE: PRODUCT_TYPE.DOWNLOADABLE;
    }

    @Override
    /** method called on UI event receive */
    protected void recvEvent(Event ev) {
        Log.d(LOG_TAG, "Received event " + ev.getName());
        if (isEventFromExternalizeList(ev.getName()) == false) {
            super.recvEvent(ev);
        } else {
            sendIntentForOutsideEvent(ev);
        }
    }

    /** method called from JNI on UI event receive */
    protected void recvEvent(byte ev[])	{
        Event event = null;
        try {
            event = new Event(ev);
            if (isEventFromExternalizeList(event.getName()) == false) {
                super.recvEvent(event);
            } else {
                sendIntentForOutsideEvent(event);
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Override
    public void sendEvent(Event ev) {
        // using sendIntentEvent in super

        //Managed Space fix
        String eventName = ev.getName();
        if (CLEAR_DATA_EVENT.equals(eventName) )
        {
            if (m_duringManageSpace)
            {
                Log.e(LOG_TAG, "CLEAR_DATA_EVENT ignored! probably during duplicate Manage Space");
                return;
            }
            m_duringManageSpace = true;
        }

        sendIntentEvent(ev);
    }

    @Override
    public void onDestroy() {
        Log.d(LOG_TAG, "+onDestroy");
        super.onDestroy();
        // We need to kill the process to clean process memory
        if (m_killProc) {
            android.os.Process.killProcess(android.os.Process.myPid());
        }
        if (m_rbAnalyticsManagerReceiver != null) {
            unregisterReceiver(m_rbAnalyticsManagerReceiver);
        }
        if (dataSaverReceiver != null) {
            unregisterReceiver(dataSaverReceiver);
        }
        if (m_uninstallReceiver != null) {
            unregisterReceiver(m_uninstallReceiver);
        }
        if (m_apkInstallReceiver != null) {
            unregisterReceiver(m_apkInstallReceiver);
        }
        if (m_deviceUpdateReceiver != null) {
            unregisterReceiver(m_deviceUpdateReceiver);
        }
        if (m_rbFcmReceiver != null) {
            unregisterReceiver(m_rbFcmReceiver);
        }

        m_duringManageSpace = false; //Managed Space fix

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            deleteNotificationChannel();
        }
    }

    private void initExternalizeList() {
        Log.d(LOG_TAG, "+initExternalizeList()");
        Resources r = getResources();

        int id = r.getIdentifier("eventsForExternalize", "array", getPackageName());
        Log.d(LOG_TAG, "initExternalizeList()=>checkExistence of array = " + id);
        if (id != 0) {
            for (String event : r.getStringArray(id))
                m_externalizeEventsList.add(event);
        }
        Log.d(LOG_TAG, "-initExternalizeList()");
    }

    private boolean isEventFromExternalizeList(String inEventName){
        Log.i(LOG_TAG, "+isEventFromExternalizeList=>inEventName = " + inEventName);
        boolean result = m_externalizeEventsList.contains(inEventName);
        Log.i(LOG_TAG, "-isEventFromExternalizeList=>result = " + result);
        return result;
    }


    private void sendIntentForOutsideEvent(Event ev) {
        Log.d(LOG_TAG,
                "+sendIntentForOutsideEvent=>event name: " + ev.getName());
        Intent outsideEventIntent = new Intent(SWMC_DIL_EVENT_ACTION);
        outsideEventIntent.addCategory(COM_REDBEND_CLIENT_CATEGORY);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            outsideEventIntent.setComponent(Ipl.getExternalComponentName(outsideEventIntent.getAction()));
        }
        outsideEventIntent.putExtra(EVENT_NAME_FILTER, ev.getName());
        Collection<EventVar> vars = ev.getVars();
        for (EventVar var : vars) {
            var.addToIntent(outsideEventIntent);
        }
        sendBroadcast(outsideEventIntent);
        Log.d(LOG_TAG, "-sendIntentForOutsideEvent");
    }

    private void eventHandlersRegister()
    {
        Log.i(LOG_TAG, "+eventHandlersRegister");

        Resources res = getResources();
        boolean isAutomotive= res.getBoolean(R.bool.isAutomotive);
        Log.i(LOG_TAG, "isAutomotive:" + isAutomotive);

        EventHandler dlInterruptionNotifier = new InterruptionNotificationHandler(this);
        BatteryLowNotificationHandler requestChargeNotifyer = new BatteryLowNotificationHandler(this);
       
        registerHandler(1, new Event("B2D_SCOMO_INS_CHARGE_BATTERY_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
                UI_MODE_BACKGROUND, requestChargeNotifyer);

        registerHandler(1, new Event("B2D_DM_STARTED_UI"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_DM_ABORTED_UI"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_DM_COMPLETED_UI"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_DL_STARTED"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_ECU_GET_NEXT_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_ECU_GET_ATTR_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_ECU_READY_TO_SYNC"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_SYNC_ECU_HW_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_HW_SYNC_INV_DONE"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_ECU_INSTALL_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_FINAL_DP_RESULT_UI"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_TREE_NODE_GET_RESULT"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_NON_IDLE_MONITOR_RESET_NEEDED"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        registerHandler(1, new Event("B2D_HTTP_COMMAND_RESPONSE"),
                UI_MODE_BOTH_FG_AND_BG,
                null);

        //show scomo dl canceled as _notification_
        registerHandler(1, new Event("B2D_SCOMO_DL_CANCELED_UI"),
                UI_MODE_BACKGROUND, dlInterruptionNotifier);

        /* Stop client service requested, this is not a BL event, it rather comes from BasicService */
        registerHandler(1, new Event(BasicService.STOP_CLIENT_EVENT),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                finishAllFlows(true);
                m_killProc = true; // kill the process to clean memory
                stopSelf();
            }
        });

        // show scomo download notification
        DownloadConfirmNotificationHandler dlSCOMONotifHandler = 
                new DownloadConfirmNotificationHandler(this);
        registerHandler(1, new Event("B2D_SCOMO_NOTIFY_DL_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
                UI_MODE_BACKGROUND, dlSCOMONotifHandler);
        registerHandler(1, new Event("B2D_SCOMO_NOTIFY_DL_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 1)),
                UI_MODE_BACKGROUND,
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                Log.d(LOG_TAG, "sending D2B_SCOMO_NOTIFY_DL from silent");
                sendEvent(new Event("D2B_SCOMO_NOTIFY_DL"));
            }
        });

        // If application restarts in BG we will show notification.
        registerHandler(1, new Event("B2D_SCOMO_DL_CONFIRM_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
        		UI_MODE_BACKGROUND, 
        		dlSCOMONotifHandler);
        
        // handle Processing Update Notification 
        ProcessingUpdateNotificationHandler processingUpdateNotifyHandler = 
                new ProcessingUpdateNotificationHandler(this);
        registerHandler(1, new Event("B2D_DP_PROCESSING_UPDATE_UI"),
        		UI_MODE_BACKGROUND, 
        		processingUpdateNotifyHandler);
        
        // send broadcast event when DP is available and installation end
        IntentBroadcaster intentBroadcaster = new IntentBroadcaster(this);
        registerHandler(1, new Event("B2D_SCOMO_NOTIFY_DL_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
                UI_MODE_BACKGROUND,
                intentBroadcaster);

        // In case got B2D_SCOMO_NOTIFY_DL_UI and in foreground
        // send D2B_SCOMO_NOTIFY_DL back to the engine.
        // The flag UI_MODE_FOREGROUND in the registerHandler has no 
        // affect on event handlers, only on activities.
        final int flowId = 1;
        registerHandler(flowId, new Event("B2D_SCOMO_NOTIFY_DL_UI"),
                UI_MODE_FOREGROUND,//no real affect when using genericHandler
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                if (isFlowInForeground(flowId))
                	Log.d(LOG_TAG,
                			"sending D2B_SCOMO_NOTIFY_DL from foreground");
                    sendEvent(new Event("D2B_SCOMO_NOTIFY_DL"));
            }
        });

        registerHandler(1, new Event("B2D_SCOMO_FLOW_END_UI"),
                UI_MODE_BOTH_FG_AND_BG,
                intentBroadcaster);
        
        registerHandler(1, new Event("B2D_SCOMO_FLOW_END_UI"),
        		UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                Log.d(LOG_TAG, "Reset data saver notification flag");
                DataSaverUtils.setDataSaverShouldNotifyFlag(getApplicationContext(), true);
            }
        });

        registerHandler(1, new Event("B2D_DL_INST_ERROR_UI"),
                UI_MODE_BACKGROUND, dlInterruptionNotifier);

        // show scomo installation-progress as _notification_
        ProgressNotificationHandler installNotifHandler = 
                new ProgressNotificationHandler(this);

        registerHandler(1, new Event("B2D_SCOMO_INSTALL_PROGRESS_UI").
                        addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)).
                        addVar(new EventVar("DMA_VAR_IS_DUAL_PART_COMPONENT", 0)),
                UI_MODE_BACKGROUND, installNotifHandler);

        // show scomo installation-done as _notification_
        InstallDoneNotificationHandler installDoneNotifHandler = 
                new InstallDoneNotificationHandler(this);
        registerHandler(1, new Event("B2D_SCOMO_INSTALL_DONE"),
        		UI_MODE_BOTH_FG_AND_BG, installDoneNotifHandler);

        // show scomo dl progress as _screen_
        registerHandler(1, new Event("B2D_SCOMO_DL_INIT"),
                UI_MODE_FOREGROUND,
                new StartDownload(this));

        // show scomo dl progress as _notification_
        ProgressNotificationHandler dlProgressNotifier = new ProgressNotificationHandler(this);		
        registerHandler(1, new Event("B2D_SCOMO_DL_PROGRESS").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
                UI_MODE_BACKGROUND, dlProgressNotifier);

        ProgressNotificationHandler dlPausedNotifier = new ProgressNotificationHandler(this);
        registerHandler(1, new Event("B2D_SCOMO_DL_PAUSED_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
            UI_MODE_BACKGROUND, dlPausedNotifier);

        // show dl complete notification only if we are not in silent mode
        registerHandler(1, new Event("B2D_SET_DL_COMPLETED_ICON").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
                UI_MODE_BOTH_FG_AND_BG, new DownloadCompleteNotificationHandler(this));

        //SCOMO device-initiated
        registerHandler(1, new Event("B2D_SCOMO_SET_DL_TIMESLOT"),
                UI_MODE_BOTH_FG_AND_BG,
                new ScomoAlarmSetter(this));

        //LAWMO Wipe
        registerHandler(1, new Event("B2D_LAWMO_WIPE_AGENT_LAUNCH"),
                UI_MODE_BOTH_FG_AND_BG,
                new WipeAgentHandler(this));

        //LAWMO Lock
        registerHandler(1, new Event("B2D_LAWMO_LOCK_LAUNCH"),
                UI_MODE_BOTH_FG_AND_BG,
                new LockingHandler(this));
        //POST_UPDATE
        registerHandler(1, new Event("B2D_POST_UPDATE_STATUS_REQ"),
                UI_MODE_BOTH_FG_AND_BG,
                new PostUpdateStatusHandler(this));

        registerHandler(1, new Event("B2D_LISTEN_TO_LOGIN_EVENT"),
                UI_MODE_BOTH_FG_AND_BG,
                new UserLoginRegistration(this));

        LawmoLockResultNotification lockNotifier = new LawmoLockResultNotification(this);
        registerHandler(1, new Event("B2D_LAWMO_LOCK_RESULT_SUCCESS"),
                UI_MODE_FOREGROUND,lockNotifier);
        registerHandler(1, new Event("B2D_LAWMO_LOCK_RESULT_FAILURE"),
                UI_MODE_FOREGROUND, lockNotifier);

        //LAWMO UnLock    	
        registerHandler(1, new Event("B2D_LAWMO_UNLOCK_LAUNCH"),
                UI_MODE_BOTH_FG_AND_BG,
                new UnLockHandler(this));

        LawmoUnLockResultNotification unLockNotifier = new LawmoUnLockResultNotification(this);
        registerHandler(1, new Event("B2D_LAWMO_UNLOCK_RESULT_SUCCESS"),
                UI_MODE_FOREGROUND,unLockNotifier);
        registerHandler(1, new Event("B2D_LAWMO_UNLOCK_RESULT_FAILURE"),
                UI_MODE_FOREGROUND, unLockNotifier);

        registerHandler(1, new Event("B2D_SCOMO_REBOOT_CONFIRM_REQUEST").
                        addVar(new EventVar("DMA_VAR_IS_DUAL_PART_RECOVERY", 1)),
                UI_MODE_BACKGROUND,
                new RequestAbRebootNotificationHandler(this));

        registerHandler(1, new Event("B2D_SCOMO_REBOOT_REQUEST").
                        addVar(new EventVar("DMA_VAR_IS_DUAL_PART_RECOVERY", 1)),
                UI_MODE_BACKGROUND,
                new RequestAbRebootNotificationHandler(this));


        registerHandler(1, new Event("B2D_FCM_REGISTRATION_DATA"),
                UI_MODE_BOTH_FG_AND_BG, new RBFcmHandler(this));

        registerHandler(1, new Event("B2D_FCM_UN_REGISTRATION_DATA"),
                UI_MODE_BOTH_FG_AND_BG, new RBFcmHandler(this));

        registerHandler(1, new Event("B2D_BAIDU_REGISTRATION_DATA"),
                UI_MODE_BOTH_FG_AND_BG, new BaiduPushHandler(this));

        registerHandler(1, new Event("B2D_BAIDU_UN_REGISTRATION_DATA"),
                UI_MODE_BOTH_FG_AND_BG, new BaiduPushHandler(this));

        registerHandler(1, new Event("B2D_GET_BATTERY_LEVEL"),
                UI_MODE_BOTH_FG_AND_BG, new GetBatteryLevelHandler(this));

        EventHandler installComp;
        PackageManager pm = getPackageManager();
        boolean isInstallPermissionGranted = pm.checkPermission(
                Manifest.permission.INSTALL_PACKAGES, getPackageName()) == PackageManager.PERMISSION_GRANTED;
        if (isInstallPermissionGranted) {
            installComp = new InstallApk(this);
        } else {
            installComp = new EventHandlerIntent(this, InstallApkNonRoot.class);
        }

        registerHandler(3, new Event("B2D_SCOMO_INSTALL_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, installComp);

        registerHandler(3, new Event("B2D_SCOMO_REMOVE_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, installComp);

        registerHandler(3, new Event("B2D_SCOMO_CANCEL_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, installComp);

        registerHandler(3, new Event("B2D_SCOMO_INSTALL_DONE"),
                UI_MODE_BOTH_FG_AND_BG, installComp);

        // Generic installer handle events
        registerHandler(1, new Event("B2D_SCOMO_GENERIC_INSTALL_REQUEST"), 
                UI_MODE_BOTH_FG_AND_BG,
                new GenericInstallerHandler(this));

        registerHandler(1, new Event("B2D_SCOMO_DL_CONFIRM_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 1)),
                UI_MODE_BACKGROUND, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });

        registerHandler(1, new Event("B2D_SCOMO_GET_ERC_RESPONSE"), UI_MODE_BOTH_FG_AND_BG,
                new GenericInstallerHandler(this));

        registerHandler(1, new Event("B2D_SCOMO_SET_ERC_RESPONSE"), UI_MODE_BOTH_FG_AND_BG,
                new GenericInstallerHandler(this));

        registerHandler(1, new Event("B2D_SCOMO_GET_DP_ERC_RESPONSE"), UI_MODE_BOTH_FG_AND_BG,
                new GenericInstallerHandler(this));

        registerHandler(1, new Event("B2D_SCOMO_SET_DP_ERC_RESPONSE"), UI_MODE_BOTH_FG_AND_BG,
                new GenericInstallerHandler(this));

        //show scomo dl failure as _notification_
        registerHandler(1, new Event("B2D_DNLD_FAILURE")
        .addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 0)),
        UI_MODE_BACKGROUND, dlInterruptionNotifier);

        //send accept in case condition are met
        registerHandler(1, new Event("B2D_SCOMO_INS_UI_CONDITIONS").addVar(new EventVar("DMA_VAR_CONDITIONS_MET", 1)),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });

        // Register B2D_GET_CONDITIONS_VALUES only for reference code - this is a mock 
        registerHandler(1, new Event("B2D_GET_CONDITIONS_VALUES"),
                UI_MODE_BOTH_FG_AND_BG, 
                new RuleEngineHandler(this));

        registerHandler(1, new Event("B2D_BUFFER_READY"),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                File filesDir = MelcoPL.getFilesDir(ClientService.this);
                File dp = new File(filesDir.getAbsolutePath(), "RB_DP");
                Log.d(LOG_TAG, "dp length():" + dp.length());
                sendEvent(new Event("D2B_BUFFER_TRANSMITTED")
                .addVar(new EventVar("DMA_VAR_TX_BYTES", (int)dp.length())));

                byte[] dpContent = readFile(dp);
                File dpAppend = new File(filesDir.getAbsolutePath(), "RB_DP_APPEND");
                writeFile(dpContent, dpAppend);
                Log.d(LOG_TAG,"dpAppend length:" +dpAppend.length() );
            }
        });

        registerHandler(1, new Event("B2D_GET_INSTALL_TYPE"),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SET_INSTALL_TYPE")
                .addVar(new EventVar("DMA_VAR_INSTALLTYPE", 0)));
            }
        });

        registerHandler(1, new Event("B2D_GET_EXTERNAL_CONFIGURATION"),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                File filesDir = MelcoPL.getFilesDir(ClientService.this);
                File dpAppend = new File(filesDir.getAbsolutePath(), "RB_DP_APPEND");
                sendEvent(new Event("D2B_SET_EXTERNAL_CONFIGURATION")
                .addVar(new EventVar("DMA_VAR_BUFFER_SIZE", 300000))
                .addVar(new EventVar("DMA_VAR_MAXSIZE", 300000000))
                .addVar(new EventVar("DMA_VAR_FILESIZE", (int)dpAppend.length())));
            }
        });


        registerHandler(1, new Event("B2D_PROXY_CONFIGURATION_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_PROXY_CONFIGURATION_RESPONSE")
                .addVar(new EventVar("DMA_VAR_DM_PROXY", ""))
                .addVar(new EventVar("DMA_VAR_DL_PROXY", "")));
            }
        });	

        registerHandler(1, new Event("B2D_CONTINUE_UPDATE_AFTER_FOTA"), 
                UI_MODE_BOTH_FG_AND_BG,
                new AfterFotaUpdateHandler(this));

        // General behavior for Device and Automotive
        // Silent, background or foreground, initiated by server, user, device. 
        registerHandler(1, new Event("B2D_SCOMO_INS_CONFIRM_UI").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 1)),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });

        // Auto respond condition unmet event in silent campaign
        registerHandler(1, new Event("B2D_SCOMO_INS_UI_CONDITIONS").addVar(new EventVar("DMA_VAR_SCOMO_ISSILENT", 1)),
                UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });

        /* In case rollback confirm immediately */
        registerHandler(1, new Event("B2D_SCOMO_INS_CONFIRM_UI").addVar(new EventVar("DMA_VAR_INS_PHASE", 5)),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });
        
        registerHandler(1, new Event("B2D_SCOMO_INS_CONFIRM_UI").addVar(new EventVar("DMA_VAR_INS_PHASE", 6)),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });
        
        registerHandler(1, new Event("B2D_SCOMO_INS_CONFIRM_UI").addVar(new EventVar("DMA_VAR_INS_PHASE", 7)),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
                sendEvent(new Event("D2B_SCOMO_ACCEPT"));
            }
        });
    	
        registerHandler(1, new Event("B2D_GET_DEV_ID"),
                UI_MODE_BOTH_FG_AND_BG, 
                new EventHandler(this) {
            @Override
            protected void genericHandler(Event ev) {
            		String devid = Ipl.getDeviceId(ctx);
            		sendEvent(new Event("D2B_DEV_ID_RESPONSE")
            			.addVar(new EventVar("DMA_VAR_DEV_ID", devid)));
            }
        });
        
        registerHandler(1, new Event("B2D_CHECK_DEV_ID_PERMISSION_STATUS"),
        		UI_MODE_BOTH_FG_AND_BG, new EventHandlerIntent(this, DevIdPermissionHandler.class));

        PackageInfo info;
        String[] permissions = {};

        try {
            info = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_PERMISSIONS);
            if (info != null) {
                permissions = info.requestedPermissions;
            }

        } catch (PackageManager.NameNotFoundException e) {
            Log.e(LOG_TAG, "Cant read app permissions", e);
        }

        boolean isAppRequiresReceiveSmsPermission = Arrays.asList(permissions).contains(android.Manifest.permission.RECEIVE_SMS);
        boolean isAppRequiresReadPhoneStatePermission = Arrays.asList(permissions).contains(android.Manifest.permission.READ_PHONE_STATE);

        /**
         * Check whether READ_PHONE_STATE permission declared in manifest
         */
        if (isAppRequiresReadPhoneStatePermission) {
            registerHandler(1, new Event("B2D_ASK_DEV_ID_PERMISSIONS"),
                       UI_MODE_BACKGROUND, new DevIdPermissionNotificationHandler(this));

            registerHandler(1, new Event("B2D_ASK_DEV_ID_PERMISSIONS"),
                       UI_MODE_FOREGROUND, new EventHandlerIntent(this, DevIdPermissionHandler.class));
        }

        /**
         * Check whether RECEIVE_SMS permission declared in manifest
         */
        if (isAppRequiresReceiveSmsPermission) {
            registerHandler(1, new Event("B2D_GET_SMS_PERMISSION"),
                       UI_MODE_BOTH_FG_AND_BG, new EventHandlerIntent(this, SmsPermissionHandler.class));

            registerHandler(2, new Event("B2D_ASK_SMS_PERMISSIONS"),
                       UI_MODE_BACKGROUND, new SmsPermissionNotificationHandler(this));

            registerHandler(2, new Event("B2D_ASK_SMS_PERMISSIONS"),
                       UI_MODE_FOREGROUND, new EventHandlerIntent(this, SmsPermissionHandler.class));
        }

        // TODO: #migration_fixme
        //DUAL PARTITIONS devices handlers
//        EventHandler dualPartitionEventsHandler = new DualPartitionEventsHandler(this);
//        registerHandler(1, new Event(DualPartitionEventsHandler.B2D_DUAL_PART_CURRENT_PARTITION_REQ),
//                UI_MODE_BOTH_FG_AND_BG, dualPartitionEventsHandler);
//
//        registerHandler(1, new Event(DualPartitionEventsHandler.B2D_DUAL_PART_VALIDATE_PARTITION),
//                UI_MODE_BOTH_FG_AND_BG, dualPartitionEventsHandler);
//
//        registerHandler(1, new Event(DualPartitionEventsHandler.B2D_DUAL_PART_ABORT_INSTALLATION),
//                UI_MODE_BOTH_FG_AND_BG, dualPartitionEventsHandler);
        registerPushServerTypeChange();
        
        // scout handler
        EventHandler scoutHandler = new ScoutHandler(this);
        registerHandler(1, new Event(ScoutHandler.SCOUT_ANDROID_REQUEST),
                UI_MODE_BOTH_FG_AND_BG, scoutHandler);
        registerHandler(1, new Event(ScoutHandler.SCOUT_GENERIC_AND_ECU_REQUEST),
                UI_MODE_BOTH_FG_AND_BG, scoutHandler);

        // Handling oauth token requests
        TokenHandler tokenHandler = new TokenHandler(this);
        registerHandler(1, new Event(TokenHandler.B2D_ETP_TOKEN_REQUEST),
                UI_MODE_BOTH_FG_AND_BG, tokenHandler);
        registerHandler(1, new Event(TokenHandler.B2D_ETP_TOKEN_NOTIFICATION),
                UI_MODE_BOTH_FG_AND_BG, tokenHandler);

        registerHandler(1, new Event("B2D_DL_VALIDATE_DEVICE_SPECIFIC_FILE"),
                UI_MODE_BOTH_FG_AND_BG, new DspValidationEventHandler(this));

        // USB Security handler
        UsbSecurityHandler usbSecurityHandler = new UsbSecurityHandler(this);
        registerHandler(1, new Event(UsbSecurityHandler.B2D_USB_SECURITY_SECURE),
                UI_MODE_BOTH_FG_AND_BG, usbSecurityHandler);

        registerHandler(1, new Event(UsbSecurityHandler.B2D_USB_SECURITY_UNSECURE),
                UI_MODE_BOTH_FG_AND_BG, usbSecurityHandler);

        // Campaign additional attributes handler
        registerHandler(1, new Event("B2D_CAMPAIGN_AA_AVAILABLE"),
                UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
                    @Override
                    protected void genericHandler(Event ev) {
                        Log.d(LOG_TAG, "sending D2B_SCOMO_ACCEPT");
                        sendEvent(new Event("D2B_SCOMO_ACCEPT"));
                    }
                });

        registerHandler(1, new Event("B2D_SCOMO_FW_INSTALL_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG,
                new FwInstallRequestHandler(this));

        DetailedSessTrackingHandler detailedSessTrackingHandler = new DetailedSessTrackingHandler(this);
        registerHandler(1, new Event(DetailedSessTrackingHandler.B2D_MSG_STSTRK_RESULT),
                UI_MODE_BOTH_FG_AND_BG, detailedSessTrackingHandler);

        // Self repair
        registerHandler(1, new Event("B2D_SELF_REPAIR_HEALTH_CHECK_RECEIVED"),
                UI_MODE_BOTH_FG_AND_BG, new SelfRepairCampaignInitiatorHandler(this));

        registerHandler(1, new Event("B2D_SELF_REPAIR_PROCEDURE_COMPLETED"),
                UI_MODE_BOTH_FG_AND_BG, new SelfRepairReportHandler(this));

        if (isAutomotive) {
        	ecuEventsRegister();
        }
    }

    private void ecuEventsRegister(){
        registerHandler(1, new Event("B2D_ECU_READY_TO_SYNC"),
                UI_MODE_BOTH_FG_AND_BG, new EcuReadyToSyncHandler(this)
        );

        registerHandler(1, new Event("B2D_SYNC_ECU_HW_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, new SyncEcuHwRequestHandler(this)
        );

        registerHandler(1, new Event("B2D_ECU_GET_ATTR_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, new EcuGetAttrRequestHandler(this)
        );

        registerHandler(1, new Event("B2D_ECU_GET_NEXT_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, new EcuGetNextCompRequestHandler(this)
        );
        
        registerHandler(1, new Event("B2D_ECU_SCOUT_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, new DilEcuScoutRequestHandler(this)
        );

        registerHandler(1, new Event("B2D_ECU_INSTALL_COMP_REQUEST"),
                UI_MODE_BOTH_FG_AND_BG, new EcuInstallCompRequestHandler(this)
        );
    }

    private void registerPushServerTypeChange() {
        Log.d(LOG_TAG, "registerPushServerTypeChange");
        registerHandler(1, new Event("B2D_PUSHSERVER_CHANGED_SUCCESS"),
                UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
                    @Override
                    protected void genericHandler(Event ev) {
                        Log.d(LOG_TAG, "Restart swmc client.");
                        Ipl.reStartApplication();
                    }
                });
        registerHandler(1, new Event("B2D_PUSHSERVER_CHANGE_FAILED"),
                UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
                    @Override
                    protected void genericHandler(Event ev) {
                        Log.d(LOG_TAG, "Push server type changed failed.");
                    }
                });
        registerHandler(1, new Event("B2D_PUSHSERVER_CHANGE_NONEED"),
                UI_MODE_BOTH_FG_AND_BG,
                new EventHandler(this) {
                    @Override
                    protected void genericHandler(Event ev) {
                        Log.d(LOG_TAG, "Don't need change push server type.");
                    }
                });
    }

    void writeFile(byte[] aInput, File aOutputFile){
        try {
            try (OutputStream output = new BufferedOutputStream(new FileOutputStream(aOutputFile, true))) {
                output.write(aInput);
            }
        }
        catch(FileNotFoundException ex){
            Log.d(LOG_TAG,"File not found.");
        }
        catch(IOException ex){
            Log.e(LOG_TAG,ex.toString());
        }
    }

    public byte[] readFile(File file) {
        try (InputStream in = new FileInputStream(file)) {
            int size = (int) file.length();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream( );
            byte[] buffer = new byte[4096]; // Or whatever constant you feel like using
            int done = 0;
            while (done < size) {
                int read = in.read(buffer);
                if (read == -1) {
                    return null;
                }
                outputStream.write(buffer, 0, read);
                done += read;
            }
            return outputStream.toByteArray();
        }catch (IOException ex)	{
            Log.e(LOG_TAG, ex.toString());	
            return null;
        }
    }

    private class DilPhoneStateListener extends PhoneStateListener {
        private final static boolean ROAMING_INITIAL_VALUE = true;
        private final static boolean CALL_INITIAL_VALUE = false;

        private boolean inRoaming = ROAMING_INITIAL_VALUE;
        private boolean inCall = CALL_INITIAL_VALUE;

        private synchronized void sendRoamingUpdate(boolean roaming)
        {
            if (roaming == inRoaming) {
                return;
            }

            Event event = new Event("D2B_STS_ROAMING");
            event.addVar(new EventVar("DMA_VAR_STS_IS_ROAMING", roaming ? 1 : 0 ));
            sendEvent(event);
            inRoaming = roaming;
        }

        private synchronized void sendVoiceCallUpdate(boolean call)
        {
            if (call == inCall) {
                return;
            }

            String eventId = call ? "D2B_STS_VOICE_CALL_START" : "D2B_STS_VOICE_CALL_STOP";
            Log.d(LOG_TAG, "Sending voice call Update, new state: " + call);
            sendEvent(new Event(eventId));
            inCall = call;
        }

        @Override
        public void onCallStateChanged(int state,String incomingNumber) {

            switch(state)
            {               
            case TelephonyManager.CALL_STATE_OFFHOOK:
                Log.d(LOG_TAG, "Call state OFFHOOK, in call");
                sendVoiceCallUpdate(true);
                break;
            case TelephonyManager.CALL_STATE_RINGING:		            
            case TelephonyManager.CALL_STATE_IDLE:
            default:
                sendVoiceCallUpdate(false);
                Log.d(LOG_TAG, "Call state IDLE, no call");
                break;
            }
        }

        public void updateRoamingState(boolean isRoaming) {
            Log.d(LOG_TAG, "State Change,  Roaming: " + isRoaming); 
            sendRoamingUpdate(isRoaming);
        }

        @Override	
        public void onServiceStateChanged(ServiceState serviceState)
        {
            updateRoamingState(serviceState.getRoaming());

        }
    }

    private void sendInitialRoamingState(ConnectivityManager connManager, DilPhoneStateListener listener)
    {
        NetworkInfo info = connManager.getActiveNetworkInfo();

        Log.i(LOG_TAG, "Sending initial Roaming state");
        if (info == null || !info.isConnected()) {
            listener.updateRoamingState(false);
        } else {
            listener.updateRoamingState(info.isRoaming());
        }
    }

	private void initConnectivity() {
        ConnectivityManager connManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connManager == null) {
            Log.e(LOG_TAG, "No ConnectivityManager found!");
            return;
        }
        dataSaverReceiver = new DataSaverBroadcastReceiver();
        listener = new DilPhoneStateListener();

        /* register state change receiver */
        registerReceiver(dataSaverReceiver, 
        		new IntentFilter(ConnectivityManager.ACTION_RESTRICT_BACKGROUND_CHANGED));

        // register the listener with the telephony manager
        m_telephonyManager.listen(listener, 
                PhoneStateListener.LISTEN_SERVICE_STATE | PhoneStateListener.LISTEN_CALL_STATE);

        sendInitialRoamingState(connManager, listener);
    }

    /**
     * Simulate HOME key press EVENT.
     */
    public void simulateHomeKeyEvent() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.addCategory(Intent.CATEGORY_HOME);
        startActivity(i);
    }

    @TargetApi(26)
    private void createNotificationChannel() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String id = getString(R.string.notify_channel_id);
        CharSequence name = getString(R.string.app_name);
        int importance = NotificationManager.IMPORTANCE_LOW;
        NotificationChannel channel = new NotificationChannel(id, name, importance);
        notificationManager.createNotificationChannel(channel);
    }

    @TargetApi(26)
    private void deleteNotificationChannel() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String id = getString(R.string.notify_channel_id);
        notificationManager.deleteNotificationChannel(id);
    }
}
