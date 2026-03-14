/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.usb.IUSBEventListener;

public class USBListenerProxy implements IUSBEventListener {
    private ArbiterAbstractSM mStateMachine;

    public USBListenerProxy(ArbiterAbstractSM stateMachine) {
        mStateMachine = stateMachine;
    }

    @Override
    public void onUSBAttach(String pathToUsb) {
        mStateMachine.sendSMMessage(ASMMessage.SM_USB_MEDIA_STORAGE_DEVICE_MOUNTED);
    }

    @Override
    public void onUSBDetach() {
        mStateMachine.sendSMMessage(ASMMessage.SM_USB_MEDIA_STORAGE_DEVICE_UNMOUNTED);
    }
}
