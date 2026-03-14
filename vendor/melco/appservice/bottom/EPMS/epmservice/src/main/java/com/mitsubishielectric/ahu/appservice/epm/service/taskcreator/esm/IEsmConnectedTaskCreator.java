/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.esm;

/** IEsmConnectedTaskCreator creates a task to handle ESM service connected event */
public interface IEsmConnectedTaskCreator {
    /**
     * Create a task to handle ESM connected event
     *
     * @return task
     */
    Runnable create();
}
