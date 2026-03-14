/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.fcaprofileservice.FcaProfileServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class ProfileDataConverter {

    // this key name corresponds to the same name in ProfileDataParser
    // that is used for storing either physcial key (that is converted from logical key)
    // or logical key (that is converted from physical key)
    public static final String ADDITIONAL_KEY_DEFAULT_VALUE = "";

    public static final String CONVERTED_KEY_NAME = "converted_key";
    public static final String LOGICAL_KEY_BALANCE_FADE = "Balance_Fade";
    public static final String LOGICAL_KEY_BALANCE = "balance";
    public static final String LOGICAL_KEY_FADE = "fade";

    public static final String PHYSICAL_KEY_AUDIO_SETTINGS = "settings_values";
    public static final String PHYSICAL_KEY_AUTO_PLAY = "settings_auto_play";
    public static final String PHYSICAL_KEY_BALANCE = "settings_balance";
    public static final String PHYSICAL_KEY_BASS = "settings_bass";
    public static final String PHYSICAL_KEY_FADE = "settings_fade";
    public static final String PHYSICAL_KEY_MIDDLE = "settings_middle";
    public static final String PHYSICAL_KEY_SPEED_ADJ_VOL = "settings_speed_adj_vol";
    public static final String PHYSICAL_KEY_SURR_SOUND = "settings_surr_sound";
    public static final String PHYSICAL_KEY_TREBLE = "settings_treble";

    public static final String APP_DRAWER_KEY_LOGICAL_PREFIX = "App_";
    public static final String APP_DRAWER_LOGICAL_VAL_IS_FAVORITE = "On";
    public static final String APP_DRAWER_LOGICAL_VAL_IS_NOT_FAVORITE = "Off";
    public static final String APP_DRAWER_PHYSICAL_KEY = "favourite_applications";
    public static final String APP_DRAWER_PHYSICAL_KEY_FAVORITE = "isFavorited";
    public static final String APP_DRAWER_PHYSICAL_KEY_PACKAGE_ID_ARRAY = "idsArray";
    public static final String APP_DRAWER_PHYSICAL_KEY_PACKAGE = "package";
    public static final String APP_DRAWER_PHYSICAL_VAL_IS_FAVORITE = "true";
    public static final String APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE = "false";

    public static final String AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY = "290";
    public static final String AUTO_ON_DRIVER_COMFORT_SECOND_OPTION_PHYSICAL_KEY = "290_no_remote";
    public static final String AUTO_ON_DRIVER_COMFORT_THIRD_OPTION_PHYSICAL_KEY = "290_remote";

    public static final String PRESET_KEY = "Preset_01_to_Preset_50";
    // array stores physical keys that refer to audio settings
    private static final ArrayList<String> audioSettingPhysicalKeys = new ArrayList<String>(
        Arrays.asList(
                PHYSICAL_KEY_BALANCE,
                PHYSICAL_KEY_FADE,
                PHYSICAL_KEY_TREBLE,
                PHYSICAL_KEY_MIDDLE,
                PHYSICAL_KEY_BASS,
                PHYSICAL_KEY_SPEED_ADJ_VOL,
                PHYSICAL_KEY_SURR_SOUND,
                PHYSICAL_KEY_AUTO_PLAY));

    // stores physical and logical keys that have type that differs from DEFAULT_KEY_TYPE
    private static final Map<String,Class<?>> sKeyTypesMap = new HashMap<>();
    // represents a default type for cpa properties
    public static final Class<String> DEFAULT_KEY_TYPE = String.class;

    static {
        // Preset (both physical and logical)
        sKeyTypesMap.put(PRESET_KEY, JSONObject.class);
        // AppDrawerSettings (physical)
        sKeyTypesMap.put(APP_DRAWER_PHYSICAL_KEY, JSONObject.class);
        // AudioSettings (physical)
        sKeyTypesMap.put(PHYSICAL_KEY_AUDIO_SETTINGS, JSONObject.class);
        // AudioSettings:BalanceFade (logical)
        sKeyTypesMap.put(LOGICAL_KEY_BALANCE_FADE, JSONObject.class);
    }

    /**********************************************************************************************
     * Gen resolver
     */
    static void resolveGenDependentKeys(@NonNull EGeneration gen) {
        switch (gen) {
            case GEN5:
                ConversionTables.fromLogicalToPhysicalMap.putAll(
                    ConversionTables.sLogicalKeysMapGen5);
                ConversionTables.fromPhysicalToLogicalMap.putAll(
                    ConversionTables.sPhysicalKeysMapGen5);
                break;
            case GEN4:
                ConversionTables.fromLogicalToPhysicalMap.keySet().removeAll(
                    ConversionTables.sLogicalKeysMapGen5.keySet());
                ConversionTables.fromPhysicalToLogicalMap.keySet().removeAll(
                    ConversionTables.sPhysicalKeysMapGen5.keySet());
                break;
            default:
                break;
        }
    }

    /**********************************************************************************************
     * Methods that implement profile data conversion
     */
    public static Map<String,String> convertPhysicalDataToLogical(Map<String,String> physicalMap) {

        /* physicalMap is checked for the presence of the APP_DRAWER_PHYSICAL_KEY key.
         * This key contains the set APP_DRAWER_PHYSICAL_KEY_PACKAGE with the designation
         * APP_DRAWER_PHYSICAL_KEY_FAVORITE which do not participate further in physicalMap
         * processing and have their own separate mapping.
         * Additional separation of parameters contained in APP_DRAWER_PHYSICAL_KEY.
         * required before submitting them to 2ndPartyApp.
        */
        String appDrawerPhysicalJsonStr = "";
        if (physicalMap.containsKey(APP_DRAWER_PHYSICAL_KEY)) {
            appDrawerPhysicalJsonStr = physicalMap.get(APP_DRAWER_PHYSICAL_KEY);
            physicalMap.remove(APP_DRAWER_PHYSICAL_KEY);
        }

        /* physicalMap is checked for the presence of the PHYSICAL_KEY_AUDIO_SETTINGS key.
         * This audio setting contains many audio parameters that contain many individual values.
         * Additional separation of the parameters contained in the PHYSICAL_KEY_AUDIO_SETTINGS is
         * required before sending them to 2ndPartyApp
         */
        if (physicalMap.containsKey(PHYSICAL_KEY_AUDIO_SETTINGS)) {
            expandAudioSettings(physicalMap);
        }

        // Apply special logic when converting Auto_On_Driver_Comfort (physical to logical)
        if (physicalMap.containsKey(AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY)) {
            resolvePhysicalAutoOnDriverComfort(physicalMap);
        }

        Map<String,String> convertedMap = new HashMap<>();
        if (!physicalMap.isEmpty()) {
            convertedMap = convertProfileDataByMappingTable(physicalMap,
                ConversionTables.fromPhysicalToLogicalMap);

            // get settings LOGICAL_KEY_BALANCE and LOGICAL_KEY_FADE to create a value in the JSON
            // string for LOGICAL_KEY_BALANCE_FADE key
            Map<String, String> balanceFadeMap = convertedMap.entrySet().stream()
                    .filter(e -> LOGICAL_KEY_BALANCE.equals(e.getKey()) ||
                            LOGICAL_KEY_FADE.equals(e.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            // wrap separated balance and fade properties into a single property
            // (LOGICAL_KEY_BALANCE_FADE) to get them properly processed by a 2ndPartyApp
            if (!balanceFadeMap.isEmpty()) {
                convertedMap.keySet().removeAll(balanceFadeMap.keySet());
                convertedMap.put(LOGICAL_KEY_BALANCE_FADE,
                        new JSONObject(balanceFadeMap).toString());
            }
        }

        // add AppDraweSettings values to send them to 2ndPartyApp
        if (!appDrawerPhysicalJsonStr.isEmpty()) {
            convertedMap.putAll(convertAppDrawerSettingsToLogical(appDrawerPhysicalJsonStr));
        }

        return convertedMap;
    }

    public static Map<String,String> convertLogicalDataToPhysical(Map<String,String> logicalMap) {

        // select all AppDrawerSettings and move them into a separate Map
        Map<String, String> appDrawerSettings = logicalMap.entrySet().stream()
                .filter(e -> e.getKey().startsWith(APP_DRAWER_KEY_LOGICAL_PREFIX) &&
                    !ConversionTables.fromLogicalToPhysicalMap.containsKey(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        logicalMap.keySet().removeAll(appDrawerSettings.keySet());


        /* logicalMap is checked for the presence of the LOGICAL_KEY_BALANCE_FADE key.
         * This audio setting contains two audio parameters that LOGICAL_KEY_BALANCE and
         * LOGICAL_KEY_FADE. Additional separation of the parameters contained in
         * the LOGICAL_KEY_BALANCE_FADE is required before sending them to PAS.
         */
        if (logicalMap.containsKey(LOGICAL_KEY_BALANCE_FADE)) {
            expandBalanceFade(logicalMap);
        }

        Map<String, String> convertedMap = new HashMap<>();
        if (!logicalMap.isEmpty()) {
            convertedMap = convertProfileDataByMappingTable(logicalMap,
                    ConversionTables.fromLogicalToPhysicalMap);

            // get all audio settings to create a value in the JSON string
            // for PHYSICAL_KEY_AUDIO_SETTINGS key
            Map<String, String> audioSettingsMap = convertedMap.entrySet().stream()
                    .filter(e -> audioSettingPhysicalKeys.contains(e.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            // wrap separated audio settings properties into a single property
            // (PHYSICAL_KEY_AUDIO_SETTINGS) to get them properly processed by PAS
            if (!audioSettingsMap.isEmpty()) {
                convertedMap.keySet().removeAll(audioSettingsMap.keySet());
                convertedMap.put(PHYSICAL_KEY_AUDIO_SETTINGS,
                        new JSONObject(audioSettingsMap).toString());
            }
        }

        if (!appDrawerSettings.isEmpty()) {
            convertedMap.putAll(convertAppDrawerSettingsToPhysical(appDrawerSettings));
        }

        return convertedMap;
    }

    private static Map<String,String> convertAppDrawerSettingsToLogical(String appDrawerSettings) {
        Map<String, String> outMap = new HashMap<>();
        try {
            JSONObject appDrawerSettingsJson = new JSONObject(appDrawerSettings);
            JSONArray appDrawerSettingsArr =
                    appDrawerSettingsJson.getJSONArray(APP_DRAWER_PHYSICAL_KEY_PACKAGE_ID_ARRAY);

            for (int i = 0; i < appDrawerSettingsArr.length(); i++) {
                JSONObject appDrawerEntry = appDrawerSettingsArr.getJSONObject(i);

                String convertedKey = appDrawerEntry.getString(APP_DRAWER_PHYSICAL_KEY_PACKAGE);
                String convertedValue = appDrawerEntry.getString(APP_DRAWER_PHYSICAL_KEY_FAVORITE);

                switch(convertedValue) {
                    case APP_DRAWER_PHYSICAL_VAL_IS_FAVORITE:
                        convertedValue = APP_DRAWER_LOGICAL_VAL_IS_FAVORITE;
                        break;
                    case APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE:
                        convertedValue = APP_DRAWER_LOGICAL_VAL_IS_NOT_FAVORITE;
                        break;
                    default:
                        MLog.w(FcaProfileServiceLog.FUNC_ID,
                                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_VALUE_NOT_SUPPORTED,
                                convertedValue);
                        continue;
                }

                outMap.put(APP_DRAWER_KEY_LOGICAL_PREFIX + convertedKey, convertedValue);
            }
        } catch (JSONException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }

        return outMap;
    }

    private static Map<String,String> convertAppDrawerSettingsToPhysical(
            Map<String,String> appDrawerSettings) {
        Map<String,String> convertedMapOut = new HashMap<>();
        JSONObject appDrawerSettingsJson = new JSONObject();
        JSONArray appDrawerSettingsArr = new JSONArray();

        try {
            for (Map.Entry<String, String> entry : appDrawerSettings.entrySet()) {
                String convertedKey = entry.getKey()
                        .substring(APP_DRAWER_KEY_LOGICAL_PREFIX.length());

                String convertedValue = entry.getValue();
                switch(convertedValue) {
                    case APP_DRAWER_LOGICAL_VAL_IS_FAVORITE:
                        convertedValue = APP_DRAWER_PHYSICAL_VAL_IS_FAVORITE;
                        break;
                    case APP_DRAWER_LOGICAL_VAL_IS_NOT_FAVORITE:
                        convertedValue = APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE;
                        break;
                    default:
                        MLog.w(FcaProfileServiceLog.FUNC_ID,
                                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_VALUE_NOT_SUPPORTED,
                                convertedValue);
                        continue;
                }

                JSONObject appEntry = new JSONObject();
                appEntry.put(APP_DRAWER_PHYSICAL_KEY_PACKAGE, convertedKey);
                appEntry.put(APP_DRAWER_PHYSICAL_KEY_FAVORITE, convertedValue);
                appDrawerSettingsArr.put(appEntry);
            }

            if (appDrawerSettingsArr.length() != 0) {
                appDrawerSettingsJson.put(APP_DRAWER_PHYSICAL_KEY_PACKAGE_ID_ARRAY,
                        appDrawerSettingsArr);
            }
        } catch (JSONException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }

        if (appDrawerSettingsJson.length() != 0) {
            convertedMapOut.put(APP_DRAWER_PHYSICAL_KEY, appDrawerSettingsJson.toString());
        }

        return convertedMapOut;
    }

    private static void resolvePhysicalAutoOnDriverComfort(Map<String,String> physicalMap) {
        switch (FeatureSetAdapter.getInstance().getAutoOnDriverComfortStatus()) {
            case FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_SECOND_OPTION:
                physicalMap.put(AUTO_ON_DRIVER_COMFORT_SECOND_OPTION_PHYSICAL_KEY,
                        physicalMap.remove(AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY));
                break;
            case FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_THIRD_OPTION:
                physicalMap.put(AUTO_ON_DRIVER_COMFORT_THIRD_OPTION_PHYSICAL_KEY,
                        physicalMap.remove(AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY));
                break;
            default:
                // Skip this key if the corresponding feature is invalid
                physicalMap.remove(AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY);
        }
    }

    /*
     * The "Profile_Username" key cannot have a predefined value, since the
     * profile name is defined by the user when creating, or if the user wants
     * to change an existing name to a new one.
     */
    private static boolean processSpecialCase(Map.Entry<String, String> inputEntry,
            Map<String,String> outMap) {
        boolean isSpecialCase = false;

        if ("Profile_Username".equals(inputEntry.getKey()) ||
                PRESET_KEY.equals(inputEntry.getKey())) {
            outMap.put(inputEntry.getKey(), inputEntry.getValue());
            isSpecialCase = true;
        }

        return isSpecialCase;
    }

    private static Map<String,String> convertProfileDataByMappingTable(Map<String,String> inMap,
            Map<String,Map<String,String>> conversionMap) {

        Map<String,String> outMap = new HashMap<>();

        for (Map.Entry<String, String> dataEntry : inMap.entrySet()) {
            if (processSpecialCase(dataEntry, outMap)) {
                continue;
            }

            if (!conversionMap.containsKey(dataEntry.getKey())) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_KEY_NOT_SUPPORTED,
                        dataEntry.getKey());
                continue;
            }

            if (!conversionMap.get(dataEntry.getKey()).containsKey(CONVERTED_KEY_NAME)) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_CONVERTED_KEY_NOT_FOUND);
                continue;
            }

            String convertedKey = conversionMap.get(dataEntry.getKey())
                    .get(CONVERTED_KEY_NAME);

            if (!conversionMap.get(dataEntry.getKey()).containsKey(dataEntry.getValue())) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_VALUE_NOT_SUPPORTED,
                        dataEntry.getValue());
                continue;
            }

            String convertedValue = conversionMap.get(dataEntry.getKey())
                    .get(dataEntry.getValue());

            outMap.put(convertedKey, convertedValue);
        }

        if (outMap.isEmpty()){
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_PROFILE_DATA_MAP_ALL_ENTRIES_NOT_SUPPORTED);
        }

        return outMap;
    }

    private static void expandBalanceFade(Map<String,String> logicalMap) {
        try {
            JSONObject balanceFadeJson = new JSONObject(logicalMap.get(LOGICAL_KEY_BALANCE_FADE));

            if (balanceFadeJson.has(LOGICAL_KEY_BALANCE)) {
                logicalMap.put(LOGICAL_KEY_BALANCE, balanceFadeJson.getString(LOGICAL_KEY_BALANCE));
            }

            if (balanceFadeJson.has(LOGICAL_KEY_FADE)) {
                logicalMap.put(LOGICAL_KEY_FADE, balanceFadeJson.getString(LOGICAL_KEY_FADE));
            }

            logicalMap.remove(LOGICAL_KEY_BALANCE_FADE);
        } catch (JSONException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    private static void expandAudioSettings(Map<String,String> physicalMap) {
        try {
            JSONObject audioSettingsJson = new JSONObject(
                    physicalMap.get(PHYSICAL_KEY_AUDIO_SETTINGS));

            for (String key : audioSettingPhysicalKeys) {
                if (audioSettingsJson.has(key)) {
                    physicalMap.put(key, audioSettingsJson.getString(key));
                }
            }

            physicalMap.remove(PHYSICAL_KEY_AUDIO_SETTINGS);
        } catch (JSONException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    public static Map<String,CpaPropertyValue<?>> convertStringMapToTypedMap(
            Map<String,String> stringMap) {
        // include types of CPA properties to properly convert them to JSONObject later
        return stringMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> new CpaPropertyValue<>(
                            entry.getValue(),
                            sKeyTypesMap.getOrDefault(entry.getKey(), DEFAULT_KEY_TYPE))));
    }

    public static Map<String,String> convertTypedMapToStringMap(
            Map<String,CpaPropertyValue<?>> typedMap) {
        return typedMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().getValue().toString()));
    }

    public static JSONObject convertTypedMapToJsonObject(
            Map<String,CpaPropertyValue<?>> typedMap) {
        JSONObject jsonRes = new JSONObject();
        typedMap.entrySet().forEach(entry -> {
            try {
                jsonRes.put(entry.getKey(), entry.getValue().getValue());
            } catch (JSONException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        });

        return jsonRes;
    }

    public static JSONObject convertStringMapToJsonObject(Map<String,String> stringMap) {
        return convertTypedMapToJsonObject(convertStringMapToTypedMap(stringMap));
    }

    public static Map<String,String> convertJsonObjectToStringMap(@NonNull JSONObject json) {
        Map<String,String> resMap = new HashMap<>();

        for (Iterator<String> i = json.keys(); i.hasNext();) {
            String item = i.next();
            // JSONObject.getString() can be used for all types: JSONArray, JSONObject,
            // and literals (string, number, boolean) because regardless of a type,
            // they can be correctly coerced to a string (JSONObject.toString, e.g.)
            String value = json.optString(item);
            resMap.put(item, value);
        }

        return resMap;
    }

    /**********************************************************************************************
     * Nested class for profile data mapping
     */
    private final static class ConversionTables {

        public static final Map<String,Map<String,String>> fromLogicalToPhysicalMap =
                new ConcurrentHashMap();
        public static final Map<String,Map<String,String>> fromPhysicalToLogicalMap =
               new ConcurrentHashMap();

        public static final Map<String,Map<String,String>> sLogicalKeysMapGen5 =
                new TreeMap<>();
        public static final Map<String,Map<String,String>> sPhysicalKeysMapGen5 =
                new TreeMap<>();

        static {
            initializeConversionTables();
            initializeConversionTablesSpecGen5();
        }

        private static void initializeConversionTables() {
            final Map<String,String> entryMap = new TreeMap<>();

            /**************************************************************************************
             * Simple mapping
             */

            // Logical-Physical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "100");
            entryMap.put("ar_SA", "1517");
            entryMap.put("cs_CZ", "1518");
            entryMap.put("de_DE", "1501");
            entryMap.put("en_CA", "1512");
            entryMap.put("en_GB", "1502");
            entryMap.put("en_US", "1511");
            entryMap.put("es_ES", "1503");
            entryMap.put("es_MX", "1510");
            entryMap.put("fr_FR", "1504");
            entryMap.put("hu_HU", "1520");
            entryMap.put("it_IT", "1500");
            entryMap.put("ja_JP", "1515");
            entryMap.put("ko_KR", "1516");
            entryMap.put("nl_NL", "1507");
            entryMap.put("pl_PL", "1506");
            entryMap.put("pt_BR", "1508");
            entryMap.put("pt_PT", "1505");
            entryMap.put("ru_RU", "1513");
            entryMap.put("sk_SK", "1519");
            entryMap.put("tr_TR", "1509");
            entryMap.put("zh_CN", "1514");
            fromLogicalToPhysicalMap.put("Language", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "102");
            entryMap.put("Auto", "0");
            entryMap.put("Manual", "1");
            fromLogicalToPhysicalMap.put("Display_Mode", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "103");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            fromLogicalToPhysicalMap.put("Display_Brightness_Headlights_On", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "104");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            fromLogicalToPhysicalMap.put("Display_Brightness_Headlights_Off", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "4");
            entryMap.put("MPH", "1");
            entryMap.put("km/h", "0");
            fromLogicalToPhysicalMap.put("Unit_Speed", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "2");
            entryMap.put("mi", "1");
            entryMap.put("km", "0");
            fromLogicalToPhysicalMap.put("Unit_Distance", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "7");
            entryMap.put("MPG_US", "0");
            entryMap.put("MPG_UK", "1");
            entryMap.put("L/100 km", "2");
            entryMap.put("km/L", "3");
            fromLogicalToPhysicalMap.put("Unit_Fuel_Consumption", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "5");
            entryMap.put("psi", "0");
            entryMap.put("kPa", "1");
            entryMap.put("bar", "2");
            fromLogicalToPhysicalMap.put("Unit_Pressure", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "3");
            entryMap.put("C", "0");
            entryMap.put("F", "1");
            fromLogicalToPhysicalMap.put("Unit_Temperature", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "1333");
            entryMap.put("HP US", "0");
            entryMap.put("HP UK", "1");
            entryMap.put("kW", "2");
            fromLogicalToPhysicalMap.put("Unit_Power", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "1355");
            entryMap.put("lb-ft", "0");
            entryMap.put("Nm", "1");
            fromLogicalToPhysicalMap.put("Unit_Torque", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "107");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Touchscreen_Beep", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "110");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Fuel_Saver_Display_Cluster", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "111");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Phone_Popup_Displayed_Cluster", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "160");
            entryMap.put("12 hrs", "0");
            entryMap.put("24 hrs", "1");
            fromLogicalToPhysicalMap.put("Time_Format", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "290");
            entryMap.put("Off", "0");
            entryMap.put("Remote Start", "1");
            entryMap.put("All Starts", "2");
            fromLogicalToPhysicalMap.put("Auto_On_Comfort_Remote", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "290");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Auto_On_Comfort_No_Remote", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "164");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("App_Drawer_Favorite_Popup", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "165");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("App_Drawer_Unfavorite_Popup", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "167");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Missed_Call_Message", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Profile_Username");
            fromLogicalToPhysicalMap.put("Profile_Username", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Welcome_Popup_Size");
            entryMap.put("Off", "0");
            entryMap.put("Small", "1");
            entryMap.put("Large", "2");
            fromLogicalToPhysicalMap.put("Welcome_Popup_Size", new TreeMap<>(entryMap));


            // Physical-Logical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Language");
            entryMap.put("1517", "ar_SA");
            entryMap.put("1518", "cs_CZ");
            entryMap.put("1501", "de_DE");
            entryMap.put("1512", "en_CA");
            entryMap.put("1502", "en_GB");
            entryMap.put("1511", "en_US");
            entryMap.put("1503", "es_ES");
            entryMap.put("1510", "es_MX");
            entryMap.put("1504", "fr_FR");
            entryMap.put("1520", "hu_HU");
            entryMap.put("1500", "it_IT");
            entryMap.put("1515", "ja_JP");
            entryMap.put("1516", "ko_KR");
            entryMap.put("1507", "nl_NL");
            entryMap.put("1506", "pl_PL");
            entryMap.put("1508", "pt_BR");
            entryMap.put("1505", "pt_PT");
            entryMap.put("1513", "ru_RU");
            entryMap.put("1519", "sk_SK");
            entryMap.put("1509", "tr_TR");
            entryMap.put("1514", "zh_CN");
            fromPhysicalToLogicalMap.put("100", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Display_Mode");
            entryMap.put("0", "Auto");
            entryMap.put("1", "Manual");
            fromPhysicalToLogicalMap.put("102", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Display_Brightness_Headlights_On");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            fromPhysicalToLogicalMap.put("103", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Display_Brightness_Headlights_Off");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            fromPhysicalToLogicalMap.put("104", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Speed");
            entryMap.put("1", "MPH");
            entryMap.put("0", "km/h");
            fromPhysicalToLogicalMap.put("4", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Distance");
            entryMap.put("1", "mi");
            entryMap.put("0", "km");
            fromPhysicalToLogicalMap.put("2", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Fuel_Consumption");
            entryMap.put("0", "MPG_US");
            entryMap.put("1", "MPG_UK");
            entryMap.put("2", "L/100 km");
            entryMap.put("3", "km/L");
            fromPhysicalToLogicalMap.put("7", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Pressure");
            entryMap.put("0", "psi");
            entryMap.put("1", "kPa");
            entryMap.put("2", "bar");
            fromPhysicalToLogicalMap.put("5", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Temperature");
            entryMap.put("0", "C");
            entryMap.put("1", "F");
            fromPhysicalToLogicalMap.put("3", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Power");
            entryMap.put("0", "HP US");
            entryMap.put("1", "HP UK");
            entryMap.put("2", "kW");
            fromPhysicalToLogicalMap.put("1333", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Unit_Torque");
            entryMap.put("0", "lb-ft");
            entryMap.put("1", "Nm");
            fromPhysicalToLogicalMap.put("1355", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Touchscreen_Beep");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("107", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Fuel_Saver_Display_Cluster");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("110", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Phone_Popup_Displayed_Cluster");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("111", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Time_Format");
            entryMap.put("0", "12 hrs");
            entryMap.put("1", "24 hrs");
            fromPhysicalToLogicalMap.put("160", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Auto_On_Comfort_Remote");
            entryMap.put("0", "Off");
            entryMap.put("1", "Remote Start");
            entryMap.put("2", "All Starts");
            fromPhysicalToLogicalMap.put("290_remote", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Auto_On_Comfort_No_Remote");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("290_no_remote", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "App_Drawer_Favorite_Popup");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("164", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "App_Drawer_Unfavorite_Popup");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("165", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Missed_Call_Message");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("167", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Profile_Username");
            fromPhysicalToLogicalMap.put("Profile_Username", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Welcome_Popup_Size");
            entryMap.put("0", "Off");
            entryMap.put("1", "Small");
            entryMap.put("2", "Large");
            fromPhysicalToLogicalMap.put("Welcome_Popup_Size", new TreeMap<>(entryMap));

            /**************************************************************************************
             * AudioSettings mapping
             */

            // Logical-Physical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_balance");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromLogicalToPhysicalMap.put("balance", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_fade");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromLogicalToPhysicalMap.put("fade", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_treble");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromLogicalToPhysicalMap.put("Equalizer_Treble", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_middle");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromLogicalToPhysicalMap.put("Equalizer_Mid", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_bass");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromLogicalToPhysicalMap.put("Equalizer_Bass", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_speed_adj_vol");
            entryMap.put("Off", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            fromLogicalToPhysicalMap.put("Speed_Adjusted_Volume", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_surr_sound");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Surround_Sound", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "settings_auto_play");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            fromLogicalToPhysicalMap.put("Auto_Play", new TreeMap<>(entryMap));

            // Physical-Logical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "balance");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromPhysicalToLogicalMap.put("settings_balance", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "fade");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromPhysicalToLogicalMap.put("settings_fade", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Equalizer_Treble");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromPhysicalToLogicalMap.put("settings_treble", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Equalizer_Mid");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromPhysicalToLogicalMap.put("settings_middle", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Equalizer_Bass");
            entryMap.put("-9", "-9");
            entryMap.put("-8", "-8");
            entryMap.put("-7", "-7");
            entryMap.put("-6", "-6");
            entryMap.put("-5", "-5");
            entryMap.put("-4", "-4");
            entryMap.put("-3", "-3");
            entryMap.put("-2", "-2");
            entryMap.put("-1", "-1");
            entryMap.put("0", "0");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            entryMap.put("4", "4");
            entryMap.put("5", "5");
            entryMap.put("6", "6");
            entryMap.put("7", "7");
            entryMap.put("8", "8");
            entryMap.put("9", "9");
            fromPhysicalToLogicalMap.put("settings_bass", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Speed_Adjusted_Volume");
            entryMap.put("0", "Off");
            entryMap.put("1", "1");
            entryMap.put("2", "2");
            entryMap.put("3", "3");
            fromPhysicalToLogicalMap.put("settings_speed_adj_vol", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Surround_Sound");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("settings_surr_sound", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Auto_Play");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            fromPhysicalToLogicalMap.put("settings_auto_play", new TreeMap<>(entryMap));
        };

        private static void initializeConversionTablesSpecGen5() {
            final Map<String,String> entryMap = new TreeMap<>();

            // Logical-Physical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "193");
            entryMap.put("On", "2");
            entryMap.put("Off", "1");
            entryMap.put("Recall Last", "0");
            sLogicalKeysMapGen5.put("Auto_On_Radio", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "194");
            entryMap.put("On", "1");
            entryMap.put("Off", "0");
            sLogicalKeysMapGen5.put("Radio_Off_With_Door", new TreeMap<>(entryMap));

            // Physical-Logical sets mapping
            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Auto_On_Radio");
            entryMap.put("2", "On");
            entryMap.put("1", "Off");
            entryMap.put("0", "Recall Last");
            sPhysicalKeysMapGen5.put("193", new TreeMap<>(entryMap));

            entryMap.clear();
            entryMap.put(CONVERTED_KEY_NAME, "Radio_Off_With_Door");
            entryMap.put("1", "On");
            entryMap.put("0", "Off");
            sPhysicalKeysMapGen5.put("194", new TreeMap<>(entryMap));
        };
    }
}
