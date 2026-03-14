/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps;

import com.mitsubishielectric.ahu.appservice.epm.service.vps.EVpsEvent;

/** IVpsTaskCreator an interface to create tasks to handle VPS events */
public interface IVpsTaskCreator {
    /**
     * Create a task to handle VPS event
     *
     * @param event event type
     * @return task
     */
    Runnable create(EVpsEvent event);
}
