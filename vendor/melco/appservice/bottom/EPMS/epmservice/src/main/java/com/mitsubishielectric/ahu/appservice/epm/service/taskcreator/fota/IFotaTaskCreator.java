/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota;

/** Creates a task to handle FOTA/SWDL update request */
public interface IFotaTaskCreator {
    /**
     * Creates a task to handle update request
     *
     * @param path path to update files
     * @return task
     */
    Runnable create(String path);
}
