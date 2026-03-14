/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EAmmRequest;

/** IAmmTaskCreator an interface to create AMM tasks */
public interface IAmmTaskCreator {
    /**
     * Create task to handle AMM request
     *
     * @param request request type
     * @return task
     */
    Runnable create(EAmmRequest request);
}
