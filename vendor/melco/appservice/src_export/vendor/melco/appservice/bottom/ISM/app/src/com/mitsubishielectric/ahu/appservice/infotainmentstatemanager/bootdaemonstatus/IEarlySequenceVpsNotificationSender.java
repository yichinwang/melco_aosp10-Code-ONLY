/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

/** The interface for sending startup related notifications to VPS */
public interface IEarlySequenceVpsNotificationSender {
    /** Method to be called when 'Early Services forced completion request' should be sent */
    void sendEarlyServicesForcedCompletionRequest();

    /** Method to be called to send 'ISM ready' */
    void notifyIsmReady();
}
