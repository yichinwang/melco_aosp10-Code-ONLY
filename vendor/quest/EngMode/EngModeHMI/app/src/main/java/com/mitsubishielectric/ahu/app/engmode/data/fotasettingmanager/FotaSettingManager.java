/**
 * @file      FotaSettingManager.java
 * @brief     FotaSettingManager class collect and manage
 *            data of FotaSetting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.engmode.data.fotasettingmanager;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.IEngModeService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief FotaSettingManager class collect and manage
 *        data of FotaSetting.
 */
public class FotaSettingManager implements ServiceConnection {

    /**
     * Member variable for keeping the instance of FotaSettingManager
     */
    private static FotaSettingManager sFotaSettingManager;

    /**
     * instance of Cyclic Log
     */
    private final LogUtility mLogUtility;

    /**
     * Variable to store object of IEngModeService.
     */
    private IEngModeService mIEngModeService;

    /**
     * @brief Default constructor
     */
    private FotaSettingManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static FotaSettingManager getInstance() {
        synchronized (FotaSettingManager.class) {
            if (sFotaSettingManager == null) {
                sFotaSettingManager = new FotaSettingManager();
            }
        }
        return sFotaSettingManager;
    }

    /**
     * Method to Bind with fota Settings service through intent.
     * @param context : Context type.
     */
    public void bindFotaSettingService(Context context) {
        TraceLog.entryLog();
        if (context != null) {

            Intent fotaSettingsServiceIntent = new Intent();
            fotaSettingsServiceIntent.setClassName(Const.WIFI_PACKAGE, Const.FOTA_ENG_MODE_SERVICE);

            if (context.bindService(fotaSettingsServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.debug(EngModeLogIds.ENG_MODE_FOTASERVICE_INTERFACE_MANAGER_SERVICE_BINDING_SUCCESSFUL,
                        "Service binding successful");
            } else {
                mLogUtility.debug(EngModeLogIds.ENG_MODE_FOTASERVICE_INTERFACE_MANAGER_SERVICE_BINDING_FAILED,
                        "Service binding failed");
            }
        }

        TraceLog.exitLog();
    }

    /**
     * Method to Bind with fota Settings service through intent.
     * @param context : Context type.
     */
    public void unbindFotaSettingService(Context context) {
        context.unbindService(this);
    }

    /**
     * Method will be called when service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        mIEngModeService = IEngModeService.Stub.asInterface(service);
        exitLog();
    }

    /**
     * Method will be called when service is disconnected.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        exitLog();
    }

    /**
     * Method to set auto log update success status.
     * @param autoLog : Current auto log after update success status.
     */
    public void setAutoLog(boolean autoLog) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                mIEngModeService.setAutoLogAfterUpdateSuccess(autoLog);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }

    /**
     * Method to get fota client version.
     * @return status.
     */
    public String getFotaClient() {
        entryLog();

        String value = "";
        if (mIEngModeService != null) {
            try {
                value = mIEngModeService.getFOTAClientVersion();
                if (value.equals("null")) {
                    value = "";
                }
                mLogUtility.debug(EngModeLogIds.FOTA_CLIENT_VERSION,
                        value);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to get fota server status.
     * @return status.
     */
    public boolean getFotaServerStatus() {
        entryLog();

        boolean value = false;
        if (mIEngModeService != null) {
            try {
                value = mIEngModeService.getFOTAServerConnectionStatus();
                mLogUtility.debug(EngModeLogIds.FOTA_SERVER_CONNECTION_STATUS,
                        value);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to get download history.
     * @return status.
     */

    public String getHistory() {
        entryLog();

        String value = "";
        if (mIEngModeService != null) {
            try {
                value = mIEngModeService.getDownloadHistory();
                mLogUtility.debug(EngModeLogIds.DOWNLOAD_HISTORY,
                        "Recieved History " + value);
                if (value.equals("null") || value.isEmpty()) {
                    value = "";
                } else {
                    String[] recievedStringArray = value.split("\n");
                    String temp = "";
                    StringBuilder stringbuffer = new StringBuilder();
                    for (int i = 0; i < recievedStringArray.length; i++) {
                        for (int k = i + 1; k < recievedStringArray.length; k++) {
                            String firstString = recievedStringArray[i];
                            String secondString = recievedStringArray[k];

                            StringBuilder stringBuilderFirstString = new StringBuilder();
                            for (int j = 0; j < firstString.length(); j++) {
                                char ch = firstString.charAt(j);
                                if (Character.isDigit(ch)) {
                                    stringBuilderFirstString.append(ch);
                                } else {
                                    break;
                                }
                            }

                            StringBuilder stringBuilderSecondString = new StringBuilder();
                            for (int l = 0; l < secondString.length(); l++) {
                                char ch1 = secondString.charAt(l);
                                if (Character.isDigit(ch1)) {
                                    stringBuilderSecondString.append(ch1);
                                } else {
                                    break;
                                }
                            }
                            String firstSingleString = stringBuilderFirstString.toString();
                            String secondSingleString = stringBuilderSecondString.toString();
                            try {
                                long firstIndex = Long.parseLong(firstSingleString);
                                long secondIndex = Long.parseLong(secondSingleString);
                                if (firstIndex > secondIndex) {
                                    temp = recievedStringArray[i];
                                    recievedStringArray[i] = recievedStringArray[k];
                                    recievedStringArray[k] = temp;
                                }
                            } catch (NumberFormatException e) {
                                TraceLog.log(Log.INFO, EngModeHmiConstants.TAG,
                                        "numberFormatException" + e);
                            }
                        }
                    }
                    for (int i = 0; i < recievedStringArray.length; i++) {
                        stringbuffer.append(recievedStringArray[i] + "\n");
                    }
                    value = stringbuffer.toString();
                }
                mLogUtility.debug(EngModeLogIds.DOWNLOAD_HISTORY,
                        "Sorted history " + value);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to get auto log update success status.
     * @return status.
     */

    public String getAutoLog() {
        entryLog();

        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                boolean autoLog = mIEngModeService.getAutoLogAfterUpdateSuccess();
                value = getString(autoLog);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to set VCPU update communication method.
     * @param checkedStatus : Current VCPU update communication method.
     */
    public void setVcpuUpdate(boolean checkedStatus) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                if (checkedStatus) {
                    mIEngModeService.setVcpuUpdateCommunicationMethod(EVCPUBus.SPI);
                } else {
                    mIEngModeService.setVcpuUpdateCommunicationMethod(EVCPUBus.UART);
                }

            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }

    /**
     * Method to get auto log update success status.
     * @return status.
     */
    public String getVcpuUpdate() {
        entryLog();
        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                EVCPUBus autoLog = mIEngModeService.getVcpuUpdateCommunicationMethod();
                value = getVcpuUpdateValue(autoLog);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to set Package format version check.
     * @param checkedStatus : Current Package format version check status.
     */
    public void setPkgFormatVerCheck(boolean checkedStatus) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                mIEngModeService.setPkgFormatVerCheck(checkedStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }

    /**
     * Method to get Pkg format ver check.
     * @return status.
     */
    public String getPkgFormatVerCheck() {
        entryLog();

        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                boolean autoLog = mIEngModeService.getPkgFormatVerCheck();
                value = getString(autoLog);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to set Network path.
     * @param eNetPath : Selected ENetPath status value.
     */
    public void setNetworkPath(ENetPath eNetPath) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                mIEngModeService.setNetworkPath(eNetPath);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }

    /**
     * Method to get network path.
     * @return status.
     */
    public String getNetworkPath(ENetPath currentStatus) {
        entryLog();
        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                ENetPath networkPath = mIEngModeService.getNetworkPath();
                value = getNetworkPathValue(networkPath, currentStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }


    /**
     * Method to set Use Dev Server.
     * @param checkedStatus : Current Use Dev Server status.
     */
    public void setUseDevServer(boolean checkedStatus) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                mIEngModeService.setUseDevServer(checkedStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }


    /**
     * Method to get Use Dev Server.
     * @return status.
     */
    public String getUseDevServer() {
        entryLog();
        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                boolean useDevServer = mIEngModeService.getUseDevServer();
                value = getString(useDevServer);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }

    /**
     * Method to set condition check.
     * @param checkedStatus : Current condition check status.
     */
    public void setConditionCheck(boolean checkedStatus) {
        entryLog();
        if (mIEngModeService != null) {
            try {
                mIEngModeService.setConditionCheck(checkedStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
    }

    /**
     * Method to get condition check.
     * @return status.
     */
    public String getConditionCheck() {
        entryLog();
        String value = EngModeHmiConstants.DEFAULT_DISABLE;
        if (mIEngModeService != null) {
            try {
                boolean conditionCheck = mIEngModeService.getConditionCheck();
                value = getString(conditionCheck);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
            }
        }
        exitLog();
        return value;
    }


    /**
     * Method to get String value of status.
     * @param status : boolean status value
     * @return String value of status.
     */
    private String getString(boolean status) {
        entryLog();
        String value;
        if (status) {
            value = EngModeHmiConstants.DEFAULT_ENABLE;
        } else {
            value = EngModeHmiConstants.DEFAULT_DISABLE;
        }
        exitLog();
        return value;
    }

    /**
     * Method to get String value of Vcpu Update.
     * @param status : EVCPUBus status value.
     * @return String value of status.
     */
    private String getVcpuUpdateValue(EVCPUBus status) {
        entryLog();
        String value;
        switch (status) {
            case SPI:
                value = EngModeHmiConstants.DEFAULT_ENABLE;
                break;

            case UART:
                value = EngModeHmiConstants.DEFAULT_DISABLE;
                break;

            default:
                value = EngModeHmiConstants.DEFAULT_DISABLE;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * Method to get String value of Network path.
     * @param status : ENetPath status value.
     * @param currentStatus : Current ENetPath status value.
     * @return String value of status.
     */
    private String getNetworkPathValue(ENetPath status, ENetPath currentStatus) {
        entryLog();
        String value;
        if (status == currentStatus) {
            value = EngModeHmiConstants.DEFAULT_ENABLE;
        } else {
            value = EngModeHmiConstants.DEFAULT_DISABLE;
        }
        exitLog();
        return value;
    }

}
