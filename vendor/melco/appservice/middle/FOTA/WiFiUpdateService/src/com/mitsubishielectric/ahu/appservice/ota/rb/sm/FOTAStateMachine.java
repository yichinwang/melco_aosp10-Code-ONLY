/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiConfiguration;
import android.os.Handler;
import android.os.Message;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.IRearCameraStateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.treexml.TreeXmlReplaceEvent;
import com.redbend.app.Event;
import com.redbend.app.EventVar;

import java.util.List;
import java.util.Locale;

/**
 * Abstract parent class for all kinds of FOTA state machines
 */
public abstract class FOTAStateMachine extends StateMachine {
    // Install result values
    // should be the same as in events.xml
    public static final int DMA_VAR_SCOMO_INSTALL_COMP_RESULT_SUCCESS  = 0x0000;
    public static final int DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL     = 0x0001;

    public static final long DOWNLOAD_TIME_PASSED_DELAY_MSEC        = 1800000L;
    public static final long DATA_RECEIVING_TIME_PASSED_DELAY_MSEC  = 300000L;

    public static final long UNPACK_STATE_STUCK_TIMEOUT_MSEC  = 1_800_000L;   // 30 min
    public static final long INSTALL_STATE_STUCK_TIMEOUT_MSEC  = 1_800_000L;  // 30 min
    public static final long ROLLBACK_STATE_STUCK_TIMEOUT_MSEC  = 1_200_000L; // 20 min
    public static final long WIFI_CONNECTION_TIMEOUT_MSEC = 180_000L; // 3 min
    public static final long WIFI_CONNECTION_BY_USER_TIMEOUT_MSEC = 300_000L; // 5 min

    public static final long INSTALLATION_RESUME_TIME_PASSED_DELAY_MSEC  = 600_000L; // 10 min

    public static final long TIMED_AVAILABLE_USER_OFF_FAILSAFE_TIMEOUT_MSEC = 40*60_000L; // 40 min

    public static String DP_DESCRIPTION_START_REG_EXPR = "^.*,";

    private static final int EV_TYPE_NAME         = 0;
    private static final int EV_TYPE_DESCRIPTION  = 1;
    private static final int EV_TYPE_VERSION      = 2;
    private static final int EV_TYPE_INST_TYPE    = 3;
    private static final int EV_TYPE_SN_NUMBER    = 4;
    private static final int EV_TYPE_PART_NUMBER  = 5;
    private static final int EV_TYPE_ADDRESS      = 6;
    private static final int EV_TYPE_TOOL_VERSION = 7;

    private Context mContext;
    private OuterFacade mFacade;

    public FOTAStateMachine(String machineName, UpdateType machineType, Context c) {
        super(machineName);
        mContext = c;
        mFacade = new OuterFacade(mContext, this, machineType);
    }

    public void sendSMMessage(SMMessage what) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val));
    }

    public void sendSMMessage(SMMessage what, int arg1, int arg2) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, arg1, arg2));
    }

    public void sendSMMessage(SMMessage what, int arg1, int arg2, Object obj) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, arg1, arg2, obj));
    }

    public void sendSMMessage(SMMessage what, Object obj) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, obj));
    }

    public void sendSMMessage(Message msg) {
        Handler h = getHandler();
        h.sendMessage(msg);
    }

    public void sendSMMessageDelayed(SMMessage what, long delayMillis) {
        Handler h = getHandler();
        h.sendMessageDelayed(h.obtainMessage(what.val), delayMillis);
    }

    public void removeSMMessages(SMMessage what) {
        Handler h = getHandler();
        h.removeMessages(what.val);
    }

    public void deferCurrentSMMessage(SMMessage what) {
        Handler h = getHandler();
        deferMessage(h.obtainMessage(what.val));
    }

    public boolean hasSMMessages(SMMessage what) {
        return hasMessages(what.val);
    }

    public <T extends AbstractState> AbstractState getState(Class<T> stateClass) {
        AbstractState state = getFacade().getPrefsPersister().getStateByName(stateClass.getSimpleName());
        if (state == null) {
            throw new IllegalArgumentException("No such state in the state machine: " + getName());
        }
        return state;
    }

    public <T extends AbstractState> void transitionTo(Class<T> stateClass) {
        transitionTo(getState(stateClass));
    }

    public <T extends AbstractState> void transitionToPersistable(Class<T> stateClass) {
        transitionToPersistable(getState(stateClass));
    }

    protected void addPersistableState(final AbstractState state) {
        getFacade().getPrefsPersister().addState(state);
        addState(state);
    }

    protected void transitionToPersistable(final AbstractState state) {
        // TODO: replace 'transisionTo' with this method, where saving state needed!
        getFacade().getPrefsPersister().persist(state);
        transitionTo(state);
    }

    protected OuterFacade getFacade() {
        return mFacade;
    }

    public Context getContext() {
        return mContext;
    }

    public void setIsmFotaUpdateState(EFotaUpdateState updateState) {
        getFacade().getIsmAdapter().fotaUpdateStateChanged(updateState);
    }

    public void setIsmOtaLockState(EOtaLockState lockState) {
        getFacade().getIsmAdapter().otaLockStateChanged(lockState);
    }

    public void errorMessageToHMI(String message, int code) {
        getFacade().getHMINotifier().errorMessageToHMI(message, code);
        printAfterUpdateInfo();
    }

    protected void whatsNewToHMI(String text) {
        getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_COMPLETE).
                putExtra(Const.EXTRA_OTA_UPDATE_DESCRIPTION, text));
    }

    public void progressMessageToHMI(int progress, int phase) {
        int attempt = getFacade().getInstallRetryCounter().getCount() + 1;
        getFacade().getHMINotifier().progressMessageToHMI(progress, phase, attempt);
    }

    /*
     * Send periodical rollback progress messages to HMI during 10 seconds
     * in order to simulate rollback progress.
     * Send resultMessage to state machine on process completion
     */
    public void fakeRollbackProgressToHmiWithResult(SMMessage resultMessage) {
        final long INTERVAL = 1000; // ms
        final int STEPS = 10;
        final int errorCode = getFacade().getFOTAErrorStore().get();
        for (int i = 0; i <= STEPS; i++) {
            final int progress = i * 10;
            getHandler().postDelayed(
                    () -> getFacade().getHMINotifier().rollBackProgressToHMI(progress, errorCode),
                    SMMessage.SM_MESSAGE_ROLL_BACK_PROGRESS,
                    i * INTERVAL);
        }
        if (resultMessage != null) {
            getHandler().postDelayed(() -> sendSMMessage(resultMessage), INTERVAL * STEPS);
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Sending fake Rollback result is skipped, because resultMessage is null!");
        }
    }

    public void setInstallationTime(int time) {
        getFacade().getHMINotifier().setInstallationTime(time);
    }

    public void printAfterUpdateInfo() {
        getFacade().getBootControl().printBootControlInfo();
        getFacade().getPackageInfoHelper().printDataVersion(PackageInfoHelper.PRINT_DATA_AFTER_UPDATE);
    }

    public void selfReboot(int msec) {
       if (!getFacade().getRearCameraStateTracker().isRebootAllowed()) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WaitingForRVCStateChange);
            getFacade().getRearCameraStateTracker().subscribeRearCameraDisplayState(new IRearCameraStateListener() {
                    @Override
                    public void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState) {
                        switch (callState){
                        case REAR_CAMERA_NOT_DISPLAYED:
                            OtaLog.d(OtaWifiRBUpdateLog.LogID.RVCNotDisplayed);
                            getFacade().getRearCameraStateTracker().unsubscribeRearCameraDisplayState();
                            selfReboot(0);
                            break;
                        default:
                            OtaLog.i(OtaWifiRBUpdateLog.LogID.SmLog, "default case onRearCameraDisplayStateChanged");
                            break;
                        }
                    }
                });
            return;
        }

        // When self reboot needed immediately, remove delayed task
        if (msec == 0) {
            getHandler().removeCallbacksAndMessages(null);
        }

        getHandler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // ISM change status to: 'Finished'
                    setIsmFotaUpdateState(EFotaUpdateState.FINISHED);
                    getFacade().getVCPUUpdater().finishUpdate();
                }
            }, msec);

        OtaLog.d(OtaWifiRBUpdateLog.LogID.SelfReboot, msec);
    }

    public void sendUpdateResultToSMM(int result) {
        Event event = new Event("D2B_SCOMO_INSTALL_RESULT");
        event.addVar(new EventVar("DMA_VAR_SCOMO_INSTALL_COMP_RESULT", result));
        getFacade().getSmmAdapter().sendEventToSmm(event);
    }

    public void completionRebootRequest(int msec) {
        MelcoPL.deleteTempFOTAArtifacts(UpdateStatus.SUCCESSFUL);
        getFacade().getHMINotifier().updateRebootToHMI();
        selfReboot(msec);
    }

    @Override
    public void start() {
        super.start();
        getFacade()
                .getInitializer()
                .initTCClientManagerIfNeeded()
                .initServerUrlResolver()
                .initSmmAdapterIfNeeded()
                .initIsmAdapterIfNeeded()
                .initHMIAdapterIfNeeded()
                .initTBMFreeUpdateTriggerIfNeeded()
                .initTbmUpdateAvailableHandlerIfNeeded()
                .initDoorStateHandlerIfNeeded()
                .initConditionCheckerIfNeeded()
                .initUpdateArbiterIfNeeded()
                .initArbiterServiceControllerIfNeeded()
                .initLogdogAdapterIfNeeded()
                .initUSBReceiverIfNeeded()
                .initLogdogFCAdapterIfNeeded()
                .initTreeXmlHelperIfNeeded();
    }

    public void showWhatsNew(String text) {
        if (text != null) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WhatsNewAvailable);
            whatsNewToHMI(text);
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WhatsNewTextIsNull);
        }
    }

    private String getComponentId() {
        String COMP_ID = "RB_AUTO" + ";;"
                + MelcoPL.getECUNodeAddress() + ";;"
                + MelcoPL.getScomoID();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.COMP_ID, "COMP_ID: " + COMP_ID);
        return COMP_ID;
    }

    public Event configureECUHasNextEvent() {
        Event event = new Event("D2B_GET_NEXT_COMP_RESPONSE")
                .addVar(new EventVar("DMA_VAR_SCOMO_DC_ID", getComponentId()))
                .addVar(new EventVar("DMA_VAR_DIL_HAS_NEXT", 0));
        return event;
    }

    public Event configureECUEvent(int type) {
        // Attr check before sending report
        Event event = new Event("D2B_GET_ATTR_RESPONSE")
                .addVar(new EventVar("DMA_VAR_SCOMO_DC_ID", getComponentId()))
                .addVar(new EventVar("DMA_VAR_INSTALLER_TYPE", 310))
                .addVar(new EventVar("DMA_VAR_IS_COMP_MISSING", 0))
                .addVar(new EventVar("DMA_VAR_ATTR_TYPE", type));
        if (type == EV_TYPE_NAME) {
            event.addVar(new EventVar("DMA_VAR_ATTR_DATA", MelcoPL.getFwId()));
        } else if (type == EV_TYPE_VERSION) {
            event.addVar(new EventVar("DMA_VAR_ATTR_DATA", MelcoPL.getFwVersionForInventory()));
        } else if (type == EV_TYPE_TOOL_VERSION) {
            event.addVar(new EventVar("DMA_VAR_ATTR_DATA", ""));
        } else {
            OtaLog.i(OtaWifiRBUpdateLog.LogID.SmLog, "Skipping type" + type + "attribute for the D2B_GET_ATTR_RESPONSE event generation");
        }
        return event;
    }

    public Event configureECUHW() {
        Event event = new Event("D2B_SYNC_ECU_HW_RESPONSE")
                .addVar(new EventVar("DMA_VAR_ECU_HW_ID", MelcoPL.getECUNodeAddress()))
                .addVar(new EventVar("DMA_VAR_ECU_HW_SERIAL", MelcoPL.getECUSN()))
                .addVar(new EventVar("DMA_VAR_ECU_HW_PART", MelcoPL.getHWNumber()))
                .addVar(new EventVar("DMA_VAR_ECU_HW_ADDR", MelcoPL.getECUNodeAddress()))
                .addVar(new EventVar("DMA_VAR_ECU_HW_IS_UNIT", "true"))
                .addVar(new EventVar("DMA_VAR_ECU_HAS_NEXT_HW", "0"));

        return event;
    }

    public Event createD2bHttpCommandReq(String url) {
        Event event = new Event("D2B_HTTP_COMMAND_REQ")
                .addVar(new EventVar("HTTP_CMD", "GET"))
                .addVar(new EventVar("URL", url + "&Type=xml&Locale=" + Locale.getDefault()))
                .addVar(new EventVar("MSG", ""))
                .addVar(new EventVar("HEADER_NAME_1", "NO_NAME"))
                .addVar(new EventVar("HEADER_VALUE_1", "NO_VAL"))
                .addVar(new EventVar("HEADER_NAME_2", "NO_NAME"))
                .addVar(new EventVar("HEADER_VALUE_2", "NO_VAL"))
                .addVar(new EventVar("HEADER_NAME_3", "NO_NAME"))
                .addVar(new EventVar("HEADER_VALUE_3", "NO_VAL"))
                .addVar(new EventVar("INITIATOR_ID", "NO_NAME"))
                .addVar(new EventVar("HEADERS_COUNT", 0))
                .addVar(new EventVar("IS_DIL", 1));

        return event;
    }

    public void initDmSessionForcibly() {
        TreeXmlReplaceEvent event = new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/PollingIntervalInMinutes")
                .setNodeFormat("chr")
                .setNodeValue("3");
        getFacade().getTreeXmlHelper().replaceTreeXmlNode(event);
        getContext().sendBroadcast(new Intent("SwmClient.DISABLE_PERIODIC_CHECK_FOR_UPDATES"));
        getContext().sendBroadcast(new Intent("SwmClient.ENABLE_PERIODIC_CHECK_FOR_UPDATES"));
    }

    public void deInitDmSessionForcibly() {
        int defaultPollingIntervalInMinutes = 3;
        if (MelcoPL.isUserBuild()) {
            OtaLog.i(OtaWifiRBUpdateLog.LogID.SmLog, "Build type is user set PollingIntervalInMinutes = 0");
            defaultPollingIntervalInMinutes = 0;
        }
        String pollingInterval = String.valueOf(getFacade()
                .getEngModeDatabase()
                .getPollingIntervalInMinutes(defaultPollingIntervalInMinutes));
        TreeXmlReplaceEvent event = new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/PollingIntervalInMinutes")
                .setNodeFormat("chr")
                .setNodeValue(pollingInterval);
        getFacade().getTreeXmlHelper().replaceTreeXmlNode(event);
    }
}
