/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONException;
import org.json.JSONObject;

public class HeaderSection extends Entity {
    private String TAG = getClass().getSimpleName();

    @Override
    public void parse(JSONObject object) throws JSONException {
        packageMember = new PackageMember();
        packageMember.parse(object.getJSONArray("Package_member"));
    }
}
