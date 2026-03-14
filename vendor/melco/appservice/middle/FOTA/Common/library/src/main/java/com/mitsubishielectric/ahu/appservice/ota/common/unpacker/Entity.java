/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONException;
import org.json.JSONObject;

public abstract class Entity {
    public PackageMember packageMember;

    public abstract void parse(JSONObject object) throws JSONException;
}
