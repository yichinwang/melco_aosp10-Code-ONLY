/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

public class EntityQuery {
    public String mName;

    public EntityQuery() {
    }

    public EntityQuery eqName(String name) {
        mName = name;

        return this;
    }
}
