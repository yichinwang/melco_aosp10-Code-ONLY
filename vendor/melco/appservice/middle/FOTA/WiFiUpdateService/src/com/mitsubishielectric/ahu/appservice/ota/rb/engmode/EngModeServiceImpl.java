/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

import java.util.GregorianCalendar;

public class EngModeServiceImpl {

    private EngModeDatabase mEngModeDatabase;
    private EngModeSmmAdapter mEngModeSmmAdapter;

    public EngModeServiceImpl(EngModeDatabase engModeDatabase, EngModeSmmAdapter engModeSmmAdapter) {
        mEngModeDatabase = engModeDatabase;
        mEngModeSmmAdapter = engModeSmmAdapter;
    }

    public void setAutoLogAfterUpdateSuccess(boolean value) {
        mEngModeDatabase.setAutoLogAfterUpdateSuccess(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.AutoLogAfterUpdateSuccess, "write: " + value);
    }

    public void setPkgFormatVerCheck(boolean value) {
        mEngModeDatabase.setPkgFormatVerCheck(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.PkgFormatVerCheck, "write: " + value);
    }

    public void setConditionCheck(boolean value) {
        mEngModeDatabase.setConditionCheck(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.ConditionCheck, "write: " + value);
    }

    public void setUseDevServer(boolean value) {
        mEngModeDatabase.setUseDevServer(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.UseDevServer, "write: " + value);
    }

    public void setVcpuUpdateCommunicationMethod(EVCPUBus value) {
        mEngModeDatabase.setVcpuUpdateCommunicationMethod(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.VcpuUpdateCommunicationMethod, value.toString());
    }

    public void setNetworkPath(ENetPath value) {
        mEngModeDatabase.setNetworkPath(value);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkPath, value.toString());
    }


    public void setFOTAServerConnectionStatus(boolean connected) {
        mEngModeDatabase.setFOTAServerConnectionStatus(connected);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.EngModeMessage, String.valueOf(connected));
    }

    public void updateDownloadHistory(String value) {
        String historyItem = MelcoPL.convertToString((GregorianCalendar) GregorianCalendar.getInstance())
                + " download: " + value;
        mEngModeDatabase.updateDownloadHistory(historyItem);
    }

    public boolean getAutoLogAfterUpdateSuccess() {
        boolean result = mEngModeDatabase.getAutoLogAfterUpdateSuccess();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.AutoLogAfterUpdateSuccess, "read: " + result);

        return result;
    }

    public boolean getPkgFormatVerCheck() {
        boolean result = mEngModeDatabase.getPkgFormatVerCheck();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.PkgFormatVerCheck, "read: " + result);

        return result;
    }

    public boolean getConditionCheck() {
        boolean result = mEngModeDatabase.getConditionCheck();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.ConditionCheck, "read: " + result);

        return result;
    }

    public boolean getUseDevServer() {
        boolean result = mEngModeDatabase.getUseDevServer();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.UseDevServer, "read: " + result);

        return result;
    }

    public EVCPUBus getVcpuUpdateCommunicationMethod() {
        EVCPUBus result = mEngModeDatabase.getVcpuUpdateCommunicationMethod();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.VcpuUpdateCommunicationMethod, result.toString());

        return result;
    }

    public ENetPath getNetworkPath() {
        ENetPath result = mEngModeDatabase.getNetworkPath();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.NetworkPath, result.toString());

        return result;
    }

    public String getFOTAClientVersion() {
        String result = RbClientVersion.getClientVersion();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.EngModeMessage,  "getFOTAClientVersion: " + result);

        return result;
    }

    public boolean getFOTAServerConnectionStatus() {
        boolean result = mEngModeDatabase.getFOTAServerConnectionStatus();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.EngModeMessage,  "getFOTAServerConnectionStatus: " + String.valueOf(result));

        return result;
    }

    public String getDownloadHistory() {
        String result = mEngModeDatabase.getDownloadHistory();

        OtaLog.d(OtaWifiRBUpdateLog.LogID.EngModeMessage,  "getDownloadHistory: " + result.toString());

        return result;
    }
}
