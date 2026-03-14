/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;

/** IStartStopTaskCreator an interface to create StartStop tasks */
public interface IStartStopTaskCreator {
    /**
     * Create task to handle StartStop request
     *
     * @param result result type
     * @return task
     */
    Runnable create(EStartStopStreamResult result);
}
