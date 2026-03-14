/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WAITING_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WaitingStateEnum.HANDLE_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.FILE_CREATED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.STOP;

import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.FsmResponse;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IState;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class WaitingState implements IState {

    private static final LogdogCMSImpl mLog = new LogdogCMSImpl(WAITING_STATE);

    public static final String NCM_WATCHER_DELAY_PREFERENCE_KEY = "cms.usb.ncm_notify_delay_ms";
    public static final int NCM_WATCHER_DELAY_DEFAULT_VALUE = 150;

    private final Timer mTimer;

    public WaitingState(
            @NonNull IFsmContext fsmContext,
            @NonNull GenericFsmController fsmController,
            @NonNull Timer timer) {
        mLog.i(
                WAITING_STATE,
                "fsmCtx: " + fsmContext + " fsmCtrl: " + fsmController + " timer: " + timer);
        mTimer = Objects.requireNonNull(timer);
        FilesystemObserver observer =
                Objects.requireNonNull(fsmContext.getResource(FilesystemObserver.class));
        observer.start();
    }

    @NonNull
    @Override
    public FsmResponse handleEvent(
            int eventCode, @NonNull IFsmContext context, @NonNull GenericFsmController controller) {
        mLog.i(
                HANDLE_EVENT,
                "code: " + eventCode + " fsmCtx: " + context + " fsmCtrl: " + controller);
        IState state;
        boolean result = false;

        FilesystemObserver fsObserver =
                Objects.requireNonNull(context.getResource(FilesystemObserver.class));
        if (eventCode == STOP) {
            mLog.i(HANDLE_EVENT, "Error event handling");
            fsObserver.stop();
            state = new ReadyState();
            result = true;
        } else if (eventCode == FILE_CREATED) {
            mLog.i(HANDLE_EVENT, "File created event handling");
            fsObserver.stop();

            SharedPreferences preferences =
                    Objects.requireNonNull(context.getResource(SharedPreferences.class));
            int delay =
                    preferences.getInt(
                            NCM_WATCHER_DELAY_PREFERENCE_KEY, NCM_WATCHER_DELAY_DEFAULT_VALUE);
            mTimer.schedule(new DelayRunnable(context), delay);
            state = new ReadyState();
            result = true;
        } else {
            mLog.w(HANDLE_EVENT, "Unknown message");
            state = this;
        }
        return new FsmResponse(state, result);
    }

    public static class DelayRunnable extends TimerTask {

        private final IFsmContext mFsmContext;

        public DelayRunnable(IFsmContext context) {
            mFsmContext = context;
        }

        @Override
        public void run() {
            Map<String, String> attachEvt = new ArrayMap<>();
            attachEvt.put("USB_STATE", "CONFIGURED");
            attachEvt.put("ACTION", "change");
            attachEvt.put("DEVPATH", USB_STATE_MATCH);
            attachEvt.put("SUBSYSTEM", "android_usb");

            CmsUEventObserver observer =
                    Objects.requireNonNull(mFsmContext.getResource(CmsUEventObserver.class));

            observer.handleUEvent(attachEvt);
        }
    }
}
