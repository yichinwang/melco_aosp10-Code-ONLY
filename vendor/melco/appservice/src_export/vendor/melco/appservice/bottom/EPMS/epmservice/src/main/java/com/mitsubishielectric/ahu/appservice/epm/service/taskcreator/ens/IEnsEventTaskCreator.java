/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.EEnsEvent;

/** IEnsEventTaskCreator an interface to create task for ENS event handling */
public interface IEnsEventTaskCreator {
    /**
     * Create a task to handle a usb connection notification task
     *
     * @param event event type
     * @return task
     */
    Runnable createUsbConnectionNotificationTask(EEnsEvent event);

    /**
     * Create a task to handle a usb connection timeout notification task
     *
     * @return task
     */
    Runnable createUsbConnectionTimeoutNotificationTask();
}
