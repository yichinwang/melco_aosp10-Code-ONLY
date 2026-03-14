/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;

/**
 * IAbnormalStatusNotificationProcessor serve to notify all listeners about abnormal status changing
 */
public interface IAbnormalStatusNotificationProcessor {
    /** @param status: true - abnormal, false - normal */
    void onAbnormalStatus(boolean status, EAbnormalStatusReason reason);
}
