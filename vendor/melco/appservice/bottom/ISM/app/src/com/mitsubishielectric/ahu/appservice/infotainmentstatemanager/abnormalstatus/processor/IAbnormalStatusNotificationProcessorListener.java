/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;

/**
 * IAbnormalStatusNotificationProcessorListener used to give to class possibility to be notified
 * about changing AbnormalStatus in state processors class.
 *
 * @see AbnormalStatusNotificationProcessor
 */
public interface IAbnormalStatusNotificationProcessorListener {
    /** @param status: true - abnormal, false - normal */
    void onAbnormalStatusChanged(boolean status, EAbnormalStatusReason reason);
}
