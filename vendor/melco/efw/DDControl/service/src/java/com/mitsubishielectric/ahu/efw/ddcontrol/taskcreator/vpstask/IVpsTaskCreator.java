/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask;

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
