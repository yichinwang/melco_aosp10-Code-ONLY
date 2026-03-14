package com.mitsubishielectric.ahu.appservice.ota.rb.usb;

import com.mitsubishielectric.ahu.appservice.ota.common.usb.IUSBEventListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;

import java.io.File;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

public class USBReceiverProxy implements IUSBEventListener {
    private static final String TEST_MODE_CONFIG_JSON_FILE = "testFOTAModeConfig.json";
    private static final String TEST_MODE_CONFIG_JSON_FILE_TITLE = "FOTA test mode config file ";
    private final EngModeDatabase mEngModeDatabase;

    private static final int BUFFER_SIZE = 1024;

    // NetworkPath
    private static final String FOTA_MODE_CONFIG_NETWORK_PATH = "NetworkPath";
    private static final Map<String, ENetPath> mFotaNetworkPathValues = new HashMap<>();
    static
    {
        initValue("WiFi", ENetPath.WIFI);
        initValue("TBM",  ENetPath.TBM);
        initValue("NONE", ENetPath.NONE);
    }
    private static void initValue(String val, ENetPath mval) {
        mFotaNetworkPathValues.put(val, mval);
    }

    // ConditionCheck
    public static final String FOTA_MODE_CONFIG_CONDITION_CHECK = "ConditionCheck";
    private static final Map<String, Boolean> mConditionCheckValues = new HashMap<>();
    static
    {
        initValueConditionCheck("enable",  true);
        initValueConditionCheck("disable", false);
    }
    private static void initValueConditionCheck(String val, boolean mval) {
        mConditionCheckValues.put(val, mval);
    }

    // PollingIntervalInMinutes
    public static final String FOTA_MODE_CONFIG_POLLING_INTERVAL = "PollingIntervalInMinutes";
    private static final int FOTA_MODE_CONFIG_POLLING_INTERVAL_INVALID_VALUE = -1;

    public USBReceiverProxy(EngModeDatabase engModeDatabase) {
        mEngModeDatabase = engModeDatabase;
    }

    // ShowToasts
    public static final String FOTA_MODE_CONFIG_SHOW_TOASTS = "ShowToasts";
    private static final Map<String, Boolean> mShowToastsValues = new HashMap<>();
    static
    {
        initValueShowToasts("enable",  true);
        initValueShowToasts("disable", false);
    }
    private static void initValueShowToasts(String val, boolean mval) {
        mShowToastsValues.put(val, mval);
    }

    private <T> String loadValue(String pathToUsb, JSONObject jsonObj, Map<String, T> values, String paramName) {
        String strValue = jsonObj.optString(paramName);
        if (!values.containsKey(strValue)) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, getLogMessageTitle(pathToUsb) +
                    " : " + paramName + " parameter value is incorrect: " + strValue);
            return null;
        }
        return strValue;
    }

    private int loadValue(String pathToUsb, JSONObject jsonObj, int minVal, int maxVal, String paramName) {
        int value = jsonObj.optInt(paramName, minVal - 1);
        if (value < minVal || value > maxVal) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, getLogMessageTitle(pathToUsb) +
                    " : " + paramName + " parameter value is incorrect: " + value);
            return FOTA_MODE_CONFIG_POLLING_INTERVAL_INVALID_VALUE;
        }
        return value;
    }

    private String getLogMessageTitle(String pathToUsb) {
        return TEST_MODE_CONFIG_JSON_FILE_TITLE + pathToUsb + "/"+ TEST_MODE_CONFIG_JSON_FILE;
    }

    @Override
    public void onUSBAttach(String pathToUsb) {
        File configJsonFile = new File(pathToUsb, TEST_MODE_CONFIG_JSON_FILE);
        try {
            boolean configJsonFileExists = configJsonFile.exists();
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,getLogMessageTitle(pathToUsb) + ": " +
                            (configJsonFileExists ? "present" : "not present"));

            if (configJsonFileExists) {
                JSONObject jsonObj = new JSONObject(loadJsonData(configJsonFile.getPath()));

                // Values applying
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                        getLogMessageTitle(pathToUsb) + " appling ...");
                String networkPath = loadValue(pathToUsb, jsonObj, mFotaNetworkPathValues, FOTA_MODE_CONFIG_NETWORK_PATH) ;
                if (networkPath != null) {
                    mEngModeDatabase.setNetworkPath(mFotaNetworkPathValues.get(networkPath));
                }
                String conditionCheck = loadValue(pathToUsb, jsonObj, mConditionCheckValues, FOTA_MODE_CONFIG_CONDITION_CHECK);
                if (conditionCheck != null) {
                    mEngModeDatabase.setConditionCheck(mConditionCheckValues.get(conditionCheck));
                }
                int pollingInterval = loadValue(pathToUsb, jsonObj, 0, Integer.MAX_VALUE, FOTA_MODE_CONFIG_POLLING_INTERVAL);
                if (pollingInterval != FOTA_MODE_CONFIG_POLLING_INTERVAL_INVALID_VALUE) {
                    mEngModeDatabase.setPollingIntervalInMinutes(pollingInterval);
                }
                String showToasts = loadValue(pathToUsb, jsonObj, mShowToastsValues, FOTA_MODE_CONFIG_SHOW_TOASTS);
                if (showToasts != null) {
                    mEngModeDatabase.setShowToasts(mShowToastsValues.get(showToasts));
                }

                OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                        getLogMessageTitle(pathToUsb) + " applied");
            }
        } catch (JSONException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, getLogMessageTitle(pathToUsb) +
                    " parsing error, exception: " + e);
        }
    }

    @Override
    public void onUSBDetach() {
    }

    /**
     * Load update config.
     *
     * @param fileName name of package file and path
     * @throws IOException if failed open package file
     */
    private String loadJsonData(String fileName) {
        String jsonData = "";
        byte[] buffer = new byte[BUFFER_SIZE];
        try (InputStream inputStream = new FileInputStream(fileName)) {
            if (inputStream.available() > 0) {
                int available = inputStream.read(buffer, 0, BUFFER_SIZE);
                jsonData = new String(Arrays.copyOfRange(buffer, 0, available));
            }
        } catch (FileNotFoundException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                    TEST_MODE_CONFIG_JSON_FILE_TITLE + fileName + " was not found!");
        } catch (IOException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                    TEST_MODE_CONFIG_JSON_FILE_TITLE + fileName + " cannot read!");
        }
        return jsonData;
    }
}
