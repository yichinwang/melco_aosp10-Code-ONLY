/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeTableEventListenerEnum.RESTART_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.COUNTRY_CODE_TABLE_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_ENABLED;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.FileObserver;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.utils.RecursiveFileObserver;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import java.io.File;

public class CountryCodeTableEventListener implements RecursiveFileObserver.EventListener {
    public static final String COUNTRY_CODE_TABLE_NAME = "files/country-code-table";
    private final LogdogCMS mLog = new LogdogCMSImpl(COUNTRY_CODE_TABLE_EVENT_LISTENER);
    private final ConnectionManagementServiceImpl mServiceImpl;
    private final ConnectionManagementService mContext;

    public CountryCodeTableEventListener(
            @NonNull ConnectionManagementService context,
            @NonNull ConnectionManagementServiceImpl service) {
        mContext = context;
        mServiceImpl = service;
    }

    @Override
    public void onEvent(int event, @NonNull File file) {
        if (FileObserver.CLOSE_WRITE == event
                && file.getAbsolutePath().endsWith(COUNTRY_CODE_TABLE_NAME)) {
            restartWifiAp();
        }
    }

    private void restartWifiAp() {
        mLog.m(RESTART_WIFI_AP);
        WifiManager wifiManager = (WifiManager) mContext.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null && wifiManager.getWifiApState() == WIFI_AP_STATE_ENABLED) {
            IWifiManager localWifiManager = mContext.getLocalService(IWifiManager.class);

            localWifiManager.resetCountryCodeRecord();

            int apBand = localWifiManager.getWifiApConfig().apBand;
            int cmsBand = Constants.WIFI_5HGZ_BAND;
            if (apBand == WifiManager.WIFI_FREQUENCY_BAND_2GHZ) {
                cmsBand = Constants.WIFI_2HGZ_BAND;
            }
            localWifiManager.stopWirelessLocalHotspot();

            mLog.i(RESTART_WIFI_AP, "try to start with last used band");
            if (mServiceImpl.setupWifiApWithMode(cmsBand, null) != SUCCESS_STATUS) {
                mLog.i(RESTART_WIFI_AP, "try to start with opposite band");
                if (cmsBand == Constants.WIFI_5HGZ_BAND) {
                    cmsBand = Constants.WIFI_2HGZ_BAND;
                } else {
                    cmsBand = Constants.WIFI_5HGZ_BAND;
                }
                mServiceImpl.setupWifiApWithMode(cmsBand, null);
            }
        }
    }
}
