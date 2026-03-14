/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;

public class Entity {
    public String mIfName;

    public Entity(String ifName) {
        mIfName = ifName;
    }

    public String getExtraData(String typeKey) {
        if (mIfName != null && mIfName.equals(Constants.ExtraData.IFNAME)) {
            return mIfName;
        }
        return null;
    }
}
