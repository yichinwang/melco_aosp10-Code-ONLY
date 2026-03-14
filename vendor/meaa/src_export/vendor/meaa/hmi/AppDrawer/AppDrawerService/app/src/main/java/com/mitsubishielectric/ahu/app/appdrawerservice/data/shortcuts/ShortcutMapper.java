/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts;

import android.annotation.SuppressLint;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutMapper {
    private static final String TAG = ShortcutMapper.class.getSimpleName();
    private static final String KEY_SHORTCUT_ID = "shortcut_id";
    private static final String KEY_APPLICATION_NAME = "app_name";

    private ShortcutMapper() {
    }

    public static ShortcutMapper getInstance() {
        return ShortcutMapper.InstanceHolder.sInstance;
    }

    public final String toJson(Map<Integer, String> shortcuts) throws JSONException {
        GLog.d(TAG, "toJson(): shortcuts = " + shortcuts.toString());
        JSONArray jsonArray = new JSONArray();

        shortcuts.forEach((id, applicationName) -> {
            try {
                JSONObject jsonShortcut = toJson(id, applicationName);
                jsonArray.put(jsonShortcut);
            } catch (JSONException e) {
                GLog.d(TAG, "An error occurred while parsing shortcuts");
            }
        });
        return jsonArray.toString();
    }

    private JSONObject toJson(Integer id, String appName) throws JSONException {
        JSONObject result = new JSONObject();
        result.put(KEY_SHORTCUT_ID, id);
        result.put(KEY_APPLICATION_NAME, appName);
        return result;
    }

    public final Map<Integer, String> fromJson(String jsonString) throws JSONException {
        GLog.d(TAG, "fromJson(); jsonString = " + jsonString);
        JSONArray jsonArray = new JSONArray(jsonString);
        Map<Integer, String> map = new HashMap<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            int shortcutId = jsonObject.getInt(KEY_SHORTCUT_ID);
            String appName = jsonObject.getString(KEY_APPLICATION_NAME);
            map.put(shortcutId, appName);
        }
        return map;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutMapper sInstance = new ShortcutMapper();
    }
}
