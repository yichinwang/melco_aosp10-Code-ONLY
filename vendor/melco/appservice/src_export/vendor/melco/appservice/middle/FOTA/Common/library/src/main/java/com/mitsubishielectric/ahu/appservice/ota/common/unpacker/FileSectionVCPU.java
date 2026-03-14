/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import org.json.JSONException;
import org.json.JSONObject;

public class FileSectionVCPU extends Entity {
    private String TAG = getClass().getSimpleName();

    public SecuritySection securitySection;
    public String software_PN_VCPU;

    @Override
    public void parse(JSONObject object) throws JSONException {
        packageMember = new PackageMember();
        packageMember.parse(object.getJSONArray("Package_member"));
        if (object.has("Security_Section")) {
            securitySection = new SecuritySection();
            securitySection.parse(object.getJSONArray("Security_Section"));
        }
        software_PN_VCPU = object.getString("Software_PN_VCPU");
    }
}
