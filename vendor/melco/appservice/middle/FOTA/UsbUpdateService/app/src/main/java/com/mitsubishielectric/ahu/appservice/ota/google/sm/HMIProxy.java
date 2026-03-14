/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIEvent;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMIListener;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;

/**
 * Proxy class to process HMI messages.
 */
public class HMIProxy implements IHMIListener {
    private USBAbstractSM mStateMachine;

    public HMIProxy(USBAbstractSM sm) {
        mStateMachine = sm;
    }

    @Override
    public void onHMIEvent(HMIEvent e) {
        switch (e) {
            case USB_EVENT_INSTALLATION_ACCEPTED:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED);
                break;
            case USB_EVENT_INSTALLATION_CANCELED:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED);
                break;
            case USB_EVENT_REBOOT_RESPONSE:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_REBOOT_RESPONSE);
                break;
            case USB_EVENT_UPDATE_NOW_ACCEPTED:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_UPDATE_NOW_ACCEPTED);
                break;
            case EVENT_UPDATE_COMPLETE_RESPONSE:
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE);
                break;
            default:
                UsbOtaLog.i(LibOtaCommonLog.LogID.HMIA_MISSED_PARAMETER, "HMI event skipped " + e);
                break;
        }
    }
}
