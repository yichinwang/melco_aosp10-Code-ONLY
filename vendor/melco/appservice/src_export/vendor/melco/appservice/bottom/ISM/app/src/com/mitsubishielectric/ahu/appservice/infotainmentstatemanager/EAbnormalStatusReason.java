/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

/**
 * EAbnormalStatusReason enum represent abnormal status notification. V-CPU message data converting
 * into this enum in: {@link
 * com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.AbnormalStatusNotificationReceiver},
 * {@link
 * com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.NormalStatusNotificationReceiver}
 */
public enum EAbnormalStatusReason {
    Unknown,
    UnderVoltage1,
    UnderVoltage2,
    OverVoltage1,
    OverVoltage2,
    HUTemperature,
    DisplayTemperature1,
    DisplayTemperature2,
    LoadShedMode,
}
