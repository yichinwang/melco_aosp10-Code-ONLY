/**
 * @file SharedPreferenceManager.java
 * @brief SharedPreferenceManager is to manage the saving of Shortcut data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Map;

/**
 * @brief Class to manage SharedPreferences
 */
public class SharedPreferenceManager {

    /**
     * Instance of SharedPreferences
     */
    private SharedPreferences mSharedPreferences;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * @brief Constructor
     * @param context : Current context
     */
    public SharedPreferenceManager(Context context) {
        mSharedPreferences = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, MODE_PRIVATE);
    }

    /**
     * @brief Method to save map data
     * @param shortcutData : Shortcut Map Data
     */
    public void saveMap(Map<String, ShortcutControlListItem> shortcutData) {
        if (mSharedPreferences != null) {
            for (Map.Entry<String, ShortcutControlListItem> entry : shortcutData.entrySet()) {
                TraceLog.log(Log.INFO, "SharedPreferenceManager:",
                        "Key = " + entry.getKey() + ", Value = " + entry.getValue());
                ShortcutControlListItem shortcutControlListItem = entry.getValue();
                if (shortcutControlListItem != null) {
                    String shortcutOptionString = shortcutControlListItem.toString();
                    SharedPreferences.Editor editor = mSharedPreferences.edit();
                    editor.remove(entry.getKey()).apply();
                    editor.putString(entry.getKey(), shortcutOptionString);
                    editor.commit();
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHARED_PREFERENCE_MANAGER_SAVEMAP,
                            "saveMap() shortcutControlListItem is Null");
                }

            }
        }
    }

    /**
     * @brief Method to delete map data
     * @param widgetId : Shortcut widget Id
     */
    public void deleteSavedShortcut(int widgetId) {
        TraceLog.entryLog();
        if (mSharedPreferences != null) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_DELETE_SHORTCUT,
                    "Shared pref deleteSavedShortcut" + widgetId);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            editor.remove(String.valueOf(widgetId)).apply();
            editor.commit();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update map data
     * @param shortcutListItem : Control Shortcut list item
     */
    public void updateMap(ShortcutControlListItem shortcutListItem) {
        TraceLog.entryLog();
        Map<String, ShortcutControlListItem> map = getSavedMap();
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        for (Map.Entry<String, ShortcutControlListItem> entry : map.entrySet()) {
            if (entry.getValue().getControlId() == shortcutListItem.getControlId()) {
                editor.remove(String.valueOf(entry.getValue().getControlShortcutId())).apply();
                editor.putString(String.valueOf(shortcutListItem.getControlShortcutId()), shortcutListItem.toString());
            }
        }
        if (getSavedMap().isEmpty()) {
            editor.putString(String.valueOf(shortcutListItem.getControlShortcutId()), shortcutListItem.toString());
        }
        editor.commit();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset all shortcuts on clear personal data.
     */
    public void resetAllShortcuts() {
        TraceLog.entryLog();
        if (mSharedPreferences != null) {
            Map<String, ShortcutControlListItem> map = getSavedMap();
            for (Map.Entry<String, ShortcutControlListItem> entry : map.entrySet()) {
                ShortcutControlListItem shortcutControlListItem = entry.getValue();
                shortcutControlListItem.setControlShortcutId(VehicleHmiConstants.VALUE_INVALID);
                String shortcutOptionString = shortcutControlListItem.toString();
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                editor.remove(entry.getKey()).apply();
                editor.putString(entry.getKey(), shortcutOptionString);
                editor.commit();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether widget is already added
     * @param widgetId : Shortcut widget Id
     */
    public boolean containsWidgetId(String widgetId) {
        return mSharedPreferences.getAll().containsKey(widgetId);
    }


    /**
     * @brief Method to save map data
     * @return shortcutData : Shortcut Map Data
     */
    public Map<String, ShortcutControlListItem> getSavedMap() {
        Map<String, ShortcutControlListItem> map = new HashMap<>();
        if (mSharedPreferences != null) {
            Map<String, String> stringMap = (Map<String, String>) mSharedPreferences.getAll();
            if (!stringMap.isEmpty()) {
                for (Map.Entry<String, String> entry : stringMap.entrySet()) {
                    if (!entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER)
                            && !entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_TRAILER)
                            && !entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_EC_MIRROR)) {
                        ShortcutControlListItem controlListItem = Util.getFormattedShortcutListItem(entry.getValue());
                        if (null != controlListItem) {
                            map.put(entry.getKey(), controlListItem);
                        }
                    }
                }
            }
        }
        return map;
    }


    /**
     * @brief Method to save map data
     * @return shortcutData : Shortcut Map Data
     */
    public ShortcutControlListItem getSavedShortcutItemList(int controlId) {
        ShortcutControlListItem controlListItem = null;
        ShortcutControlListItem controlListItemDummy = null;
        if (mSharedPreferences != null) {
            Map<String, String> stringMap = (Map<String, String>) mSharedPreferences.getAll();
            if (!stringMap.isEmpty()) {
                for (Map.Entry<String, String> entry : stringMap.entrySet()) {
                    if (!entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER)
                            && !entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_TRAILER)
                            && !entry.getKey().equals(VehicleHmiConstants.PREFS_KEY_EC_MIRROR)) {
                        controlListItem = Util.getFormattedShortcutListItem(entry.getValue(), controlId);
                        if (null != controlListItem) {
                            controlListItemDummy = controlListItem;
                        }
                    }
                }
            }
        }
        return controlListItemDummy;
    }
}
