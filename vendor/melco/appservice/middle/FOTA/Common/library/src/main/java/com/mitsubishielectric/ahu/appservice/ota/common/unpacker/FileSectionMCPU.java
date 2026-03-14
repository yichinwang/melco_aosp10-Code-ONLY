/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class FileSectionMCPU extends Entity {
    private String TAG = getClass().getSimpleName();

    public String formatVersion;
    public String packageVersion;
    public String software_PN_MCPU;
    public String software_PN_VCPU;
    public String whatsNewInformation;

    @Override
    public void parse(JSONObject object) throws JSONException {
        if (object.has("Format_Version")) {
            formatVersion = object.getString("Format_Version");
        }

        packageVersion = object.getString("Package_Version");
        software_PN_MCPU = object.getString("Software_PN_MCPU");
        software_PN_VCPU = object.getString("Software_PN_VCPU");
        packageMember = new PackageMember();
        packageMember.parse(object.getJSONArray("Package_member"));
        if (object.has("Whats_New_Information")) {
            whatsNewInformation = object.getString("Whats_New_Information");
        } else {
            whatsNewInformation = "Whats New Information";
        }
    }
}
