/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import android.util.Pair;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SecuritySection extends Entities {
    private String TAG = getClass().getSimpleName();

    // List of security section file names
    public static String SIGNATURE       = "signature";
    public static String SIGNATURE_MAC   = "signature_MAC";
    public static String CERTIFICATE     = "certificate";
    public static String CERTIFICATE_MAC = "certificate_MAC";

    @Override
    public void parse(JSONArray members) throws JSONException {
        for (int i = 0; i < members.length(); i++) {
            JSONObject member = members.getJSONObject(i);
            mMembers.add(new Pair<String, Integer>(SIGNATURE_MAC, member.getInt(SIGNATURE_MAC)));
            mMembers.add(new Pair<String, Integer>(SIGNATURE, member.getInt(SIGNATURE)));
            mMembers.add(new Pair<String, Integer>(CERTIFICATE_MAC, member.getInt(CERTIFICATE_MAC)));
            mMembers.add(new Pair<String, Integer>(CERTIFICATE, member.getInt(CERTIFICATE)));
        }
    }
}
