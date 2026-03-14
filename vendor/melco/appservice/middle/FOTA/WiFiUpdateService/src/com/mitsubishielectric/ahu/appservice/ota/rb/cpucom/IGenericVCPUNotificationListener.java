/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

public interface IGenericVCPUNotificationListener {
    void onVCPUNotificationReceived(byte[] notificationData);
}
