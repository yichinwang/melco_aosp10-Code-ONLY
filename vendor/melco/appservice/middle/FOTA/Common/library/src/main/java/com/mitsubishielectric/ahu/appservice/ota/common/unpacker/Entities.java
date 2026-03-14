/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import android.util.Pair;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONException;
import org.json.JSONArray;

public abstract class Entities {
    List<Pair<String, Integer>> mMembers = new ArrayList<>();

    public abstract void parse(JSONArray array) throws JSONException;
}
