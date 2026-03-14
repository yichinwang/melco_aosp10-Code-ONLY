/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut;

import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.ShortcutType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutMapper {
    private static final String TAG = ShortcutMapper.class.getSimpleName();
    private static final String SHORTCUT_ID_KEY = "id";
    private static final String POSITION_KEY = "position";
    private static final String SHORTCUT_TYPE = "type";
    private static final String SHORTCUT_ID_KEY_STRING = "android_shortcut_id";
    private static final String SHORTCUT_PACKAGE = "package";
    private static final String SHORTCUT_BUNDLE = "bundle";
    private static final String SHORTCUT_NEED_UPDATE = "need_update";

    public List<Shortcut> fromJSON(String shortcutsJson) throws JSONException {
        GLog.d(TAG, "fromJSON(); shortcuts = " + shortcutsJson);
        JSONArray jsonArray = new JSONArray(shortcutsJson);
        List<Shortcut> shortcuts = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject shortcutJsonObject = jsonArray.getJSONObject(i);
            int shortcutId = shortcutJsonObject.getInt(SHORTCUT_ID_KEY);
            int position = shortcutJsonObject.getInt(POSITION_KEY);
            int type = shortcutJsonObject.getInt(SHORTCUT_TYPE);
            String androidShortcutId = shortcutJsonObject.optString(SHORTCUT_ID_KEY_STRING);
            String androidShortcutPackage = shortcutJsonObject.optString(SHORTCUT_PACKAGE);
            Bundle bundle = bundleFromJSON(shortcutJsonObject.optJSONObject(SHORTCUT_BUNDLE));
            boolean isNeedToUpdateBundle = shortcutJsonObject.optBoolean(SHORTCUT_NEED_UPDATE);
            Shortcut shortcut;
            if (type == ShortcutType.ANDROID_SHORTCUT.mType){
                GLog.d(TAG, "create shortcut, androidShortcutId " + androidShortcutId +
                        " , package = " + androidShortcutPackage + " , position " + position +
                        " , bundle " + bundle);
                shortcut = new Shortcut(androidShortcutId, androidShortcutPackage, position);
                shortcut.setBundle(bundle);
            } else {
                GLog.d(TAG, "create shortcut, shortcutId " + shortcutId +
                        " position " + position + " bundle " + bundle);
                shortcut = new Shortcut(shortcutId, position, bundle);
            }
            shortcut.setNeedToUpdateBundle(isNeedToUpdateBundle);
            shortcuts.add(shortcut);
        }
        return shortcuts;
    }

    public String toJSON(List<Shortcut> shortcuts) throws JSONException {
        JSONArray jsonArray = new JSONArray();
        for (Shortcut shortcut : shortcuts) {
            try {
                JSONObject shortcutJsonObject = toJSON(shortcut);
                jsonArray.put(shortcutJsonObject);
            } catch (JSONException exception) {
                GLog.w(TAG, "Ignore broken shortcut, shortcut provider should check the " +
                        "provided data. shortcut id = " + shortcut.toString() +
                        ", exception " + exception.toString());
            }
        }
        String jsonString = jsonArray.toString();
        GLog.d(TAG, "toJSON(); shortcuts = " + jsonString);
        return jsonString;
    }

    private JSONObject toJSON(Shortcut shortcut) throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(SHORTCUT_ID_KEY, shortcut.getId());
        jsonObject.put(POSITION_KEY, shortcut.getPosition());
        jsonObject.put(SHORTCUT_TYPE, shortcut.getShortcutType());
        jsonObject.put(SHORTCUT_ID_KEY_STRING, shortcut.getAndroidShortcutId());
        jsonObject.put(SHORTCUT_PACKAGE, shortcut.getAndroidShortcutPackage());
        jsonObject.put(SHORTCUT_BUNDLE, bundleToJSON(shortcut.getBundle()));
        jsonObject.put(SHORTCUT_NEED_UPDATE, shortcut.isNeedToUpdateBundle());
        return jsonObject;
    }

    private JSONObject bundleToJSON(Bundle bundle) throws JSONException {
        GLog.d(TAG, "bundleToJSON(); bundle = " + bundle.toString());
        JSONObject jsonObject = new JSONObject();
        for (String key : bundle.keySet()) {
            jsonObject.put(key, JSONObject.wrap(bundle.get(key)));
        }
        return jsonObject;
    }

    private Bundle bundleFromJSON(JSONObject jsonObject) {
        GLog.d(TAG, "bundleFromJSON(); jsonObject = " + jsonObject);
        Bundle bundle = new Bundle();
        if (jsonObject != null) {
            Iterator<String> keys = jsonObject.keys();
            while(keys.hasNext()) {
                String key = keys.next();
                Object value = jsonObject.opt(key);
                if (value instanceof Boolean) {
                    bundle.putBoolean(key, (Boolean)value);
                } else if (value instanceof Double) {
                    bundle.putDouble(key, (Double)value);
                } else if (value instanceof Float) {
                    bundle.putFloat(key, (Float)value);
                } else if (value instanceof Long) {
                    bundle.putLong(key, (Long)value);
                } else if (value instanceof Integer) {
                    bundle.putInt(key, (Integer)value);
                } else if (value instanceof Byte) {
                    bundle.putByte(key, (Byte)value);
                } else if (value instanceof String) {
                    bundle.putString(key, (String)value);
                } else {
                    GLog.d(TAG, "bundleFromJSON(); key: " + key + ". Unable to transform json to bundle");
                }
            }
        }
        return bundle;
    }
}
