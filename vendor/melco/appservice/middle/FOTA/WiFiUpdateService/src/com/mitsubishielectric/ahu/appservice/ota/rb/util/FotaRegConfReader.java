/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.util;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FotaRegConfReader {

    public static final String DEFAULT_REG_CONG_FILE_NAME = "/data/vendor/ota/wifiupdateservice/reg.conf";
    public static final String SCOMO_DEVINIT_WIAT_TIMEOUT = "SMM\\TIMEOUTS/SCOMO_SWM_DEVINIT/SCOMO_DEVINIT_waitTimeOut/__timeout__";

    private String mFileName;
    private final Map<String,String> mEntries = new HashMap<>();

    public FotaRegConfReader() {
        this(DEFAULT_REG_CONG_FILE_NAME);
    }

    public FotaRegConfReader(String fname) {
        init(fname);
    }

    private void init(String fname) {
        mFileName = fname;
        if (mFileName == null) {
            mFileName = DEFAULT_REG_CONG_FILE_NAME;
        }

        try ( BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(mFileName), StandardCharsets.US_ASCII)) ) {
            String entry = null;
            while ((entry = reader.readLine()) != null) {
                String[] parts = entry.split("=");
                if (parts.length == 2) { // expected format is xxx=yyy
                    mEntries.put(parts[0], parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "File not found: " + mFileName +
                    ", error: " + e.getMessage());
        } catch (IOException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "File read error: " + mFileName +
                    ", error: " + e.getMessage());
        }
    }

    public String getStrValue(String key) {
        String ret = null;
        if (mEntries.containsKey(key)) {
            ret = mEntries.get(key);
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Key value '" + key +
                    "' is absent in the file: " + mFileName);
        }
        return ret;
    }

    public long getLongValue(String key) {
        long ret = 0;
        String stringValue = getStrValue(key);
        if (stringValue != null) {
            try {
                ret = Long.parseLong(stringValue);
            } catch (NumberFormatException e) {
                OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Value '" + stringValue +
                        "' conversion error: " + e.getMessage() + ", file: " + mFileName);
            }
        }
        return ret;
    }
}
