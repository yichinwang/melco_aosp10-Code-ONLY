/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIEvent;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMIListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

/**
 * Proxy class to process HMI messages.
 * Probably that implementation should be moved to HMIAdapter
 */
class HMIProxy implements IHMIListener {
    private FOTAStateMachine mFOTAStateMachine;

    public HMIProxy(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
    }

    @Override
    public void onHMIEvent(HMIEvent e) {
        switch (e) {
            case WIFI_EVENT_INSTALLATION_ACCEPTED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED);
                break;
            case WIFI_EVENT_INSTALLATION_CANCELED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED);
                break;
            case WIFI_EVENT_REBOOT_RESPONSE:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE);
                break;
            case WIFI_EVENT_UPDATE_CONFIG_CANCELED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED);
                break;
            case WIFI_EVENT_UPDATE_CONFIG_ENABLE:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_ENABLE);
                break;
            case WIFI_EVENT_UPDATE_CONFIG_DISABLE:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_DISABLE);
                break;
            case WIFI_EVENT_UPDATE_DO_NOT_SHOW_AGAIN:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_DO_NOT_SHOW_AGAIN);
                break;
            case WIFI_EVENT_UPDATE_WIFI_CONNECTION_ESTABLISHED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_CONNECTION_ESTABLISHED);
                break;
            case WIFI_EVENT_UPDATE_REMINDER_CANCELED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_CANCELLED);
                break;
            case WIFI_EVENT_UPDATE_REMINDER_DOWNLOAD_ACCEPTED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_DOWNLOAD_ACCEPTED);
                break;
            case EVENT_UPDATE_COMPLETE_RESPONSE:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE);
                break;
            case WIFI_EVENT_OPERATION_SUSPENDED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED);
                break;
            case WIFI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED);
                break;
            default:
                OtaLog.i(LibOtaCommonLog.LogID.HMIA_MISSED_PARAMETER, "Skipping processing HMI event " + e);
                break;
        }
    }

    @Override
    public void onHMIEvent(HMIEvent e, Bundle b) {
        switch (e) {
            case WIFI_EVENT_INSTALLATION_RESCHEDULED:
                Message message = Message.obtain();
                message.what = SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED.val;
                message.setData(b);
                mFOTAStateMachine.sendSMMessage(message);
                break;
            default:
                OtaLog.i(LibOtaCommonLog.LogID.HMIA_MISSED_PARAMETER, "Skipping processing HMI event " + e);
                break;
        }
    }
}
