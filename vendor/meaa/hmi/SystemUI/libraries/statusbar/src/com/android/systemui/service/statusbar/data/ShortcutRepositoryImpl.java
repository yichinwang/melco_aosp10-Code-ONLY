/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.data;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import androidx.annotation.NonNull;
import android.preference.PreferenceManager;
import android.text.TextUtils;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.OverloadedShortcutIcon;
import com.android.systemui.service.statusbar.model.ShortcutsRepository;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public final class ShortcutRepositoryImpl implements ShortcutsRepository {
    private static final String TAG = ShortcutRepositoryImpl.class.getSimpleName();
    private static final String KEY_FAVORITE_SHORTCUTS = "key_favorite_shortcut_names";
    private static final String KEY_OVERLOADED_SHORTCUT_ICON = "key_overloaded_shortcut_icons";
    private static final String KEY_SHORTCUTS = "key_shortcuts";
    private static final String KEY_CARLINE = "key_carline";
    private static final String KEY_ENABLED_DISABLED = "key_enabled_disabled";
    private static final String KEY_CLICKABLE_NON_CLICKABLE = "key_clickable_non_clickable";
    private static final Uri STATUS_BAR_URI = Uri.parse("content://" +
            PersonalAccountListenerConstants.PA_PROVIDER_NAME + "/" +
            PersonalAccountListenerConstants.PATH_STATUS_BAR);
    private final Context mContext;
    private final String mCompassShortcutId;
    private OverloadedShortcutIcon mTmpShortcutIcon;

    public ShortcutRepositoryImpl(Context context) {
        mContext = context;
        mCompassShortcutId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_compass);
    }

    @Override
    public String[] getFavoriteShortcutNames() {
        GLog.d(TAG, "getFavoriteShortcutNames()");

        String[] result = null;
        Cursor cursor = null;

        while (cursor == null) {
            try {
                cursor = mContext.getContentResolver().query(STATUS_BAR_URI, null,
                        null, new String[]{KEY_FAVORITE_SHORTCUTS}, null);

                if (cursor != null && cursor.moveToFirst()) {
                    String shortcutTitlesJsonString = cursor.getString(cursor.getColumnIndex
                            (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                    GLog.d(TAG, "Shortcut titles " + shortcutTitlesJsonString);
                    try {
                        JSONArray jsonArray = new JSONArray(shortcutTitlesJsonString);
                        result = new String[jsonArray.length()];
                        for (int i = 0; i < jsonArray.length(); i++) {
                            String shortcutTitle = null;
                            try {
                                shortcutTitle = jsonArray.getString(i);
                            } catch (JSONException e) {
                                GLog.d(TAG, "Error while parsing the " +
                                        "shortcut title from JSON");
                            }
                            if (shortcutTitle != null && !shortcutTitle.equals("null")) {
                                result[i] = shortcutTitle;
                            }
                        }
                    } catch (JSONException e) {
                        GLog.d(TAG, "Error while parsing shortcut titles from JSON");
                    }
                } else {
                    GLog.w(TAG, "getFavoriteShortcutNames cursor null or empty");
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return result;
    }

    @Override
    public void saveFavoriteShortcutNames(String[] shortcutsTitle) {
        GLog.d(TAG, "saveFavoriteShortcutNames()");

        final JSONArray jsonArray = new JSONArray();
        for (String s : shortcutsTitle) {
            if (s == null) {
                jsonArray.put("null");
            } else {
                jsonArray.put(s);
            }
        }
        final ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_FAVORITE_SHORTCUTS);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, jsonArray.toString());
        GLog.d(TAG, jsonArray.toString());
        final int saveOperationStatus = mContext.getContentResolver()
                .update(STATUS_BAR_URI, contentValues, null, null);
        GLog.d(TAG, "saveFavoriteShortcutNames operation status: " + saveOperationStatus);
    }

    @Override
    public List<OverloadedShortcutIcon> getOverloadedShortcutIcons() {
        final List<OverloadedShortcutIcon> overloadedShortcutIcons = new ArrayList<>();
        Cursor cursor = null;

        while (cursor == null) {
            try {
                cursor = mContext.getContentResolver().query(STATUS_BAR_URI, null,
                        null, new String[]{KEY_OVERLOADED_SHORTCUT_ICON}, null);

                if (cursor != null && cursor.moveToFirst()) {
                    try {
                        final String overloadedIconsJsonString = cursor.getString(cursor.getColumnIndex
                                (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        final JSONArray overloadedIconsArray = new JSONArray(overloadedIconsJsonString);

                        for (int i = 0; i < overloadedIconsArray.length(); i++) {
                            final String overloadedIconJSONString = overloadedIconsArray.getString(i);
                            final OverloadedShortcutIcon overloadedShortcutIcon = OverloadedShortcutIcon
                                    .createFromJSONString(mContext, overloadedIconJSONString);
                            if (overloadedShortcutIcon != null) {
                                overloadedShortcutIcons.add(overloadedShortcutIcon);
                                if (mCompassShortcutId.equals(overloadedShortcutIcon.getShortcutTargetId())
                                        && mTmpShortcutIcon != null) {
                                    overloadedShortcutIcons.add(mTmpShortcutIcon);
                                }
                            }
                        }
                    } catch (Exception e) {
                        GLog.w(TAG, "Error while parsing shortcut icons" +
                                "from JSON", e);
                    }

                    GLog.d(TAG, "getOverloadedShortcutIcons loaded data: " + overloadedShortcutIcons);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return overloadedShortcutIcons;
    }

    @Override
    public void saveOverloadedShortcutIcons(Collection<OverloadedShortcutIcon> overloadedShortcutIcons) {
        final JSONArray jsonArray = new JSONArray();
        for (OverloadedShortcutIcon overloadedShortcutIcon : overloadedShortcutIcons) {
            jsonArray.put(overloadedShortcutIcon.toJSONString());
            if (mCompassShortcutId.equals(overloadedShortcutIcon.getShortcutTargetId())) {
                mTmpShortcutIcon = overloadedShortcutIcon;
            }
        }

        final ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_OVERLOADED_SHORTCUT_ICON);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, jsonArray.toString());
        final int saveOperationStatus = mContext.getContentResolver()
                .update(STATUS_BAR_URI, contentValues, null, null);
        GLog.d(TAG, " saveOverloadedShortcutIcons operation status: " + saveOperationStatus);
    }

    @Override
    @NonNull
    public List<StatusBarShortcut> getShortcuts() {
        GLog.d(TAG, "getShortcuts()");
        final List<StatusBarShortcut> result = new ArrayList<>();
        Cursor cursor = null;

        while (cursor == null) {
            try {
                cursor = mContext.getContentResolver().query(STATUS_BAR_URI,
                        null,
                        null,
                        new String[]{KEY_SHORTCUTS}, null);
                if (cursor != null && cursor.moveToFirst()) {
                    String shortcutsString = cursor.getString(cursor.getColumnIndex
                            (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));

                    JSONArray shortcutsJsonArray;
                    try {
                        shortcutsJsonArray = new JSONArray(shortcutsString);
                        for (int i = 0; i < shortcutsJsonArray.length(); i++) {
                            JSONObject serializedShortcut = shortcutsJsonArray.getJSONObject(i);
                            StatusBarShortcut s =
                                    StatusBarShortcut.deserialize(serializedShortcut);
                            if (s != null) {
                                result.add(s);
                            }
                        }
                    } catch (JSONException e) {
                        GLog.d(TAG, "Error while parsing shortcuts from JSON");
                    }
                } else {
                    GLog.w(TAG, "getShortcuts cursor null or empty");
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }

        loadEnabledDisabledShortcuts(result);
        loadClickableNonClickable(result);

        return result;
    }

    @Override
    public void loadEnabledDisabledShortcuts(Collection<StatusBarShortcut> shortcuts) {
        Map<String, String> enabledDisabledMap = getStringMapByKeyFromSP(KEY_ENABLED_DISABLED);
        for (StatusBarShortcut shortcut: shortcuts) {
            if (enabledDisabledMap.containsKey(shortcut.getUniqueId())) {
                boolean enabled = Boolean.parseBoolean(enabledDisabledMap.get(shortcut.getUniqueId()));
                shortcut.setEnabled(enabled);
            }
        }
    }

    @Override
    public void loadClickableNonClickable(Collection<StatusBarShortcut> shortcuts) {
        Map<String, String> clickabilityMap = getStringMapByKeyFromSP(KEY_CLICKABLE_NON_CLICKABLE);
        for (StatusBarShortcut shortcut: shortcuts) {
            if (clickabilityMap.containsKey(shortcut.getUniqueId())) {
                boolean enabled = Boolean.parseBoolean(clickabilityMap.get(shortcut.getUniqueId()));
                shortcut.setClickable(enabled);
            }
        }
    }

    @Override
    public void saveShortcuts(LinkedHashSet<StatusBarShortcut> l) {
        GLog.d(TAG, "saveShortcuts() " + l.size());
        final JSONArray jsonArray = new JSONArray();
        final Map<String, String> enabledDisabledMap = new HashMap<>();
        final Map<String, String> clickabilityMap = new HashMap<>();

        for (StatusBarShortcut s : l) {
            jsonArray.put(StatusBarShortcut.serialize(s));
            enabledDisabledMap.put(s.getUniqueId(), String.valueOf(s.isEnabled()));
            clickabilityMap.put(s.getUniqueId(), String.valueOf(s.isClickable()));
        }
        final ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_SHORTCUTS);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, jsonArray.toString());
        int saveOperationStatus = mContext.getContentResolver()
                .update(STATUS_BAR_URI, contentValues, null, null);
        saveStringMapByKeyToSP(KEY_ENABLED_DISABLED, enabledDisabledMap);
        saveStringMapByKeyToSP(KEY_CLICKABLE_NON_CLICKABLE, clickabilityMap);

        GLog.d(TAG, "Save shortcuts operation status: " + saveOperationStatus);
    }

    @Override
    public void saveShortcutEnabledDisabledState(String shortcutId, boolean state) {
        GLog.d(TAG, "saveShortcutEnabledDisabledState(), shortcutId=" + shortcutId
                + ",state=" + state);
        Map<String, String> enabledDisabledMap = getStringMapByKeyFromSP(KEY_ENABLED_DISABLED);
        enabledDisabledMap.put(shortcutId, String.valueOf(state));
        saveStringMapByKeyToSP(KEY_ENABLED_DISABLED, enabledDisabledMap);
    }

    @Override
    public byte getCarline() {
        Cursor cursor = null;
        while (cursor == null) {
            try {
                cursor = mContext.getContentResolver().query(STATUS_BAR_URI, null,
                        null, new String[]{KEY_CARLINE}, null);
                if (cursor != null && cursor.moveToFirst()) {
                    try {
                        String result = cursor.getString(cursor.getColumnIndex
                                (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        GLog.d(TAG, "getCarline loaded data: " + result);
                        return Byte.parseByte(result);
                    } catch (Exception e) {
                        GLog.w(TAG, "getCarline error", e);
                    }
                } else {
                    GLog.w(TAG, "getCarline cursor null or empty");
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return -1;
    }

    @Override
    public void saveCarline(byte vcByteValue) {
        final ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_CARLINE);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, String.valueOf(vcByteValue));
        final int saveOperationStatus = mContext.getContentResolver()
                .update(STATUS_BAR_URI, contentValues, null, null);
        GLog.d(TAG, " saveCarline operation status: " + saveOperationStatus);
    }

    private Map<String, String> getStringMapByKeyFromSP(String key) {
        GLog.d(TAG, "getStringMapByKeyFromSP: " + key);
        final Map<String, String> resultMap = new HashMap<>();

        String jsonString = PreferenceManager.getDefaultSharedPreferences(mContext)
                .getString(key, "");
        GLog.d(TAG, "jsonString: " + jsonString);
        if (TextUtils.isEmpty(jsonString)) {
            return resultMap;
        }
        try {
            JSONObject enabledDisabledJson = new JSONObject(jsonString);
            Iterator<String> iterator = enabledDisabledJson.keys();
            while (iterator.hasNext()) {
                String jsonKey = iterator.next();
                resultMap.put(jsonKey, enabledDisabledJson.getString(jsonKey));
            }
        } catch (JSONException e) {
            GLog.w(TAG, "Error while parsing JSON " + e.getLocalizedMessage());
        }
        GLog.d(TAG, "resultMap: " + resultMap);
        return resultMap;
    }

    @SuppressLint("ApplySharedPref")
    private void saveStringMapByKeyToSP(String key, Map<String, String> map) {
        GLog.d(TAG, "saveStringMapByKeyToSP: " + "key " + key + " map " + map.toString());
        PreferenceManager.getDefaultSharedPreferences(mContext).edit()
                .putString(key, new JSONObject(map).toString())
                .commit();
    }
}
