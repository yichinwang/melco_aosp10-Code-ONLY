/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

/**
 * This interface provide TbmNotificationRequest message sending mechanism to VPCU
 */
public interface ITbmNotificationRequestSender {

    /**
     * This method using for send CPU command to VCPU
     */
    void sendTbmNotificationRequest();
}
