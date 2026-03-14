/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONException;
import org.json.JSONObject;

public class PackageHeader extends Entity {
    private String TAG = getClass().getSimpleName();

    public String packageVersion;
    public String formatVersion;
    private int headerSize;

    public PackageHeader(int headerSize) {
        this.headerSize = headerSize;
    }

    @Override
    public void parse(JSONObject object) throws JSONException {
        packageVersion = object.getString("Package_Version");
        formatVersion = object.getString("Format_Version");
        packageMember = new PackageMember();
        packageMember.setHeaderSize(headerSize);
        packageMember.parse(object.getJSONArray("Package_member"));
    }
}
