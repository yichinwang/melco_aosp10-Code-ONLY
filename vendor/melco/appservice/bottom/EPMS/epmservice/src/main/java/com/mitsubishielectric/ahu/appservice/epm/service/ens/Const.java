/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;

/** Const class that hold constants for ENS usage */
public final class Const {
    private Const() {}

    private static final String AVB_LINK_NAME = "eth_link";
    private static final String EXTERNAL_AVB_LINK_NAME = "epms_eth_pathnode";
    public static final EntityQuery AVB_LINK_QUERY = new EntityQuery().eqName(AVB_LINK_NAME);
    public static final EntityQuery EXTERNAL_AVB_LINK_QUERY =
            new EntityQuery().eqName(EXTERNAL_AVB_LINK_NAME);
}
