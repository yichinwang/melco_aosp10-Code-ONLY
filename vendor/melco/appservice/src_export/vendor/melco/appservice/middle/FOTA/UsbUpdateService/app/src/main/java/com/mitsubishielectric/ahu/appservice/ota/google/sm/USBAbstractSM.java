/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.IVpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

import java.util.HashMap;

/**
 * Abstract parent class for USB state machines
 */
public abstract class USBAbstractSM extends StateMachine {
    private static final String TAG = USBAbstractSM.class.getSimpleName();
    protected boolean mIsRevertBootOnError = false;

    public static final long AB_SYNC_FINISH_TIMEOUT_MSEC = 120_000L; // 2 min
    public static final long AB_SYNC_START_TIMEOUT_MSEC = 180_000L; // 3 min

    private OuterFacade mFacade;
    private String mFullPathToUSBUpdateFile;
    private VpsManagerListener mVpsManagerListener;
    private HashMap<String, AbstractState> mStatesByName = new HashMap<>();
    protected Context mContext;
    private boolean mIsABSyncInProgress;

    public USBAbstractSM(String machineName, Context context, VpsManagerListener vpsManagerListener,
                         IUpdateStatusSetter updateStatusSetter) {
        super(machineName);
        mContext = context;
        mFacade = new OuterFacade(mContext, this, updateStatusSetter);
        mVpsManagerListener = vpsManagerListener;
        mVpsManagerListener.setListener(new IVpsManagerListener() {
            @Override
            public void onAppStop() {
                if (UpdateSettings.isFactoryResetRequired()) {
                    Intent intent = new Intent(Intent.ACTION_FACTORY_RESET);

                    UsbOtaLog.d(OtaUsbUpdateLog.LogID.FactoryResetRequired);
                    intent.setPackage("android");
                    intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                    intent.putExtra(Intent.EXTRA_REASON, "Reboot_RecoveryMode");
                    mContext.sendBroadcast(intent);
                }
                mVpsManagerListener.stopProcessingComplete();
            }

            @Override
            public void onAppResume() {
                mVpsManagerListener.resumeProcessingComplete();
            }

            @Override
            public void onAppStart() {
                mVpsManagerListener.startProcessingComplete();
            }

            @Override
            public void onAppRestart() {
                mVpsManagerListener.restartProcessingComplete();
            }
        });
    }

    public void addState(final AbstractState state) {
        mStatesByName.putIfAbsent(state.getClass().getSimpleName(), state);
        super.addState(state);
    }

    public void addState(final AbstractState state, final AbstractState parent) {
        mStatesByName.putIfAbsent(state.getClass().getSimpleName(), state);
        super.addState(state, parent);
    }

    public <T extends AbstractState> AbstractState getState(Class<T> stateClass) {
        AbstractState state = getStateByName(stateClass.getSimpleName());
        if (state == null) {
            throw new IllegalArgumentException("No such state in the state machine: " + getName());
        }
        return state;
    }

    public <T extends AbstractState> void transitionTo(Class<T> stateClass) {
        transitionTo(getState(stateClass));
    }

    private AbstractState getStateByName(final String stateName) {
        return mStatesByName.get(stateName);
    }

    @Override
    public void start() {
        super.start();
        getFacade()
                .getInitializer()
                .initArbiterServiceController()
                .initLogdogAdapter()
                .initUsbLogdogFCAdapter()
                .initISMAdapter();
    }

    public void sendSMMessage(SMMessage what) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val));
    }

    public void sendSMMessage(SMMessage what, int arg1, int arg2) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, arg1, arg2));
    }

    public void sendSMMessage(SMMessage what, Object obj) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, obj));
    }

    public void sendSMMessage(SMMessage what, int arg1, int arg2, Object obj) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val, arg1, arg2, obj));
    }

    public void sendSMMessageDelayed(SMMessage what, long delayMillis) {
        Handler h = getHandler();
        h.sendMessageDelayed(h.obtainMessage(what.val), delayMillis);
    }

    public void removeSMMessage(SMMessage what) {
        Handler h = getHandler();
        h.removeMessages(what.val);
    }

    public boolean hasSMMessages(SMMessage what) {
        Handler h = getHandler();
        return h.hasMessages(what.val);
    }

    protected OuterFacade getFacade() {
        return mFacade;
    }

    protected void setPathToUSBUpdateFile(String pathToUSBUpdateFile) {
        mFullPathToUSBUpdateFile = pathToUSBUpdateFile;
    }

    protected String getPathToUSBUpdateFile() {
        return mFullPathToUSBUpdateFile;
    }

    public void setABSyncInProgress(boolean value) {
        mIsABSyncInProgress = value;
    }

    public boolean isABSyncInProgress() {
        return mIsABSyncInProgress;
    }

    protected void errorMessageToHMI(String message, int code) {
        MelcoPL.deleteTempSWDLArtifacts();
        getFacade().getHMINotifier().errorMessageToHMI(message, code);
        printAfterUpdateInfo();
        LogToFilesystem.deInit();
    }

    protected void errorMessageToHMI(int code) {
        errorMessageToHMI(String.valueOf(code), code);
    }

    protected void progressMessageToHMI(int progress, int phase) {
        int attempt = getFacade().getBrickCounter().getCount() + 1;
        getFacade().getHMINotifier().progressMessageToHMI(progress, phase, attempt);
    }

    protected void showWhatsNew(String text) {
        if (text != null) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.WhatsNewText, text);
            getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_COMPLETE).
                    putExtra(Const.EXTRA_OTA_UPDATE_DESCRIPTION, text));
            getFacade().getWhatsNew().remove();
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.WhatsNewText, "is null");
        }
    }

    public void printAfterUpdateInfo() {
        getFacade().getBootControl().printBootControlInfo();
        getFacade().getPackageInfoHelper().printDataVersion(PackageInfoHelper.PRINT_DATA_AFTER_UPDATE);
    }

    protected void completionRebootRequest(int msec, UpdateStatus updateStatus) {
        MelcoPL.deleteTempSWDLArtifacts();
        getFacade().getHMINotifier().updateRebootToHMI();
        selfReboot(msec);
    }

    protected void selfReboot(int msec) {
        if (!getFacade().getRearCameraStateTracker().isRebootAllowed()) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.WaitingForRVCStateChange);
            getFacade().getRearCameraStateTracker().subscribeRearCameraDisplayState(new RearCameraStateProxy(this));
            return;
        }

        // When self reboot needed immediately, remove delayed task
        if (msec == 0) {
            getHandler().removeCallbacksAndMessages(null);
        }
        if (MelcoPL.isAutoUpdateEnabled()) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.DisableAutoUpdate);
            MelcoPL.disableAutoUpdate();
        }

        getHandler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Arbiter change status to: 'Finished'
                getFacade().getArbitrationController().installationFinished();
                getFacade().getVCPUUpdater().finishUpdate();
            }
        }, msec);

        UsbOtaLog.d(OtaUsbUpdateLog.LogID.SelfReboot, msec);
    }
}
