/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.READY_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ReadyStateEnum.HANDLE_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ReadyStateEnum.SEND_UEVENT;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.START;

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

public class ReadyState implements IState {

    private static final LogdogCMSImpl mLog = new LogdogCMSImpl(READY_STATE);

    @NonNull
    @Override
    public FsmResponse handleEvent(
            int eventCode,
            @NonNull IFsmContext fsmContext,
            @NonNull GenericFsmController fsmController) {
        mLog.i(
                HANDLE_EVENT,
                "code: " + eventCode + " fsmCtx: " + fsmContext + " fsmCtrl: " + fsmController);
        IState state = this;
        boolean result = false;
        if (eventCode == START) {
            FilesystemObserver fsObserver =
                    Objects.requireNonNull(fsmContext.getResource(FilesystemObserver.class));
            if (fsObserver.filesExist()) {
                sendUevent(fsmContext);
            } else {
                state = new WaitingState(fsmContext, fsmController, new Timer());
            }
            result = true;
        }
        return new FsmResponse(state, result);
    }

    private void sendUevent(@NonNull IFsmContext fsmContext) {
        Objects.requireNonNull(fsmContext);
        mLog.i(SEND_UEVENT, "file already exist, send message to the uevent handler");
        Map<String, String> attachEvt = new ArrayMap<>();
        attachEvt.put("USB_STATE", "CONFIGURED");
        attachEvt.put("ACTION", "change");
        attachEvt.put("DEVPATH", USB_STATE_MATCH);
        attachEvt.put("SUBSYSTEM", "android_usb");

        CmsUEventObserver observer =
                Objects.requireNonNull(fsmContext.getResource(CmsUEventObserver.class));
        observer.handleUEvent(attachEvt);
    }
}
