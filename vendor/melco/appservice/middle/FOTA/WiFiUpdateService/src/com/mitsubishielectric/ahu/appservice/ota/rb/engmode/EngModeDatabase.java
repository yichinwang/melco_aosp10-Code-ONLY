/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;

import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.CONDITION_CHECK_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.NETWORK_PATH_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.USE_DEV_SERVER_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.SHOW_TOASTS_DEFAULT_VALUE;

public class EngModeDatabase {
    private static final String AUTO_LOG_AFTER_UPDATE_SUCCESS = "AutoLogAfterUpdateSuccess";
    private static final String PKG_FORMAT_VERSION_CHECK = "PkgFormatVerCheck";
    private static final String CONDITION_CHECK = "ConditionCheck";
    private static final String USE_DEV_SERVER = "UseDevServer";
    private static final String VCPU_UPDATE_COMMUNICATION_METHOD = "VcpuUpdateCommunicationMethod";
    private static final String NETWORK_PATH = "NetworkPath";
    private static final String SHOW_TOASTS = "ShowToasts";
    private static final String CONNECTION_STATUS = "ConnectionStatus";
    private static final String DOWNLOAD_HISTORY = "DownloadHistory_";
    private static final String HISTORY_ITEM_COUNT = "HistoryItemCount";
    private static final String HISTORY_ITEM_ID = "HistoryItemId";
    private static final String POLLING_INTERVAL_IN_MINUTES = "PollingIntervalInMinutes";
    private PersistentStore mPersistentStore;
    private static int MAX_HISTORY_SIZE = 5;

    public EngModeDatabase(PersistentStore persistentStore) {
        mPersistentStore = persistentStore;
    }

    public void setAutoLogAfterUpdateSuccess(boolean value) {
        mPersistentStore.writeBoolean(AUTO_LOG_AFTER_UPDATE_SUCCESS, value);
    }

    public void setPkgFormatVerCheck(boolean value) {
        mPersistentStore.writeBoolean(PKG_FORMAT_VERSION_CHECK, value);
    }

    public void setConditionCheck(boolean value) {
        mPersistentStore.writeBoolean(CONDITION_CHECK, value);
    }

    public void setShowToasts(boolean value) {
        mPersistentStore.writeBoolean(SHOW_TOASTS, value);
    }

    public void setUseDevServer(boolean value) {
        mPersistentStore.writeBoolean(USE_DEV_SERVER, value);
    }

    public void setVcpuUpdateCommunicationMethod(EVCPUBus value) {
        mPersistentStore.writeInt(VCPU_UPDATE_COMMUNICATION_METHOD, value.getValue());
    }

    public void setNetworkPath(ENetPath value) {
        mPersistentStore.writeInt(NETWORK_PATH, value.getValue());
    }

    public void setFOTAServerConnectionStatus(boolean connected) {
        mPersistentStore.writeBoolean(CONNECTION_STATUS, connected);
    }

    public void updateDownloadHistory(String value) {
        int itemId = mPersistentStore.readInt(HISTORY_ITEM_ID, 0);

        mPersistentStore.writeString(DOWNLOAD_HISTORY + (itemId % MAX_HISTORY_SIZE),  itemId + "th " + value);
        mPersistentStore.writeInt(HISTORY_ITEM_ID, itemId + 1);
        if (mPersistentStore.readInt(HISTORY_ITEM_COUNT, 0) < MAX_HISTORY_SIZE) {
            mPersistentStore.writeInt(HISTORY_ITEM_COUNT, itemId + 1);
        }
    }

    public void setPollingIntervalInMinutes(int value) {
        mPersistentStore.writeInt(POLLING_INTERVAL_IN_MINUTES, value);
    }

    public boolean getAutoLogAfterUpdateSuccess() {
        return mPersistentStore.readBoolean(AUTO_LOG_AFTER_UPDATE_SUCCESS, AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE);
    }

    public boolean getPkgFormatVerCheck() {
        return mPersistentStore.readBoolean(PKG_FORMAT_VERSION_CHECK, PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE);
    }

    public boolean getConditionCheck() {
        return mPersistentStore.readBoolean(CONDITION_CHECK, CONDITION_CHECK_DEFAULT_VALUE);
    }

    public boolean getShowToasts() {
        return mPersistentStore.readBoolean(SHOW_TOASTS, SHOW_TOASTS_DEFAULT_VALUE);
    }

    public boolean getUseDevServer() {
        return mPersistentStore.readBoolean(USE_DEV_SERVER, USE_DEV_SERVER_DEFAULT_VALUE);
    }

    public EVCPUBus getVcpuUpdateCommunicationMethod() {
        int result = mPersistentStore.readInt(VCPU_UPDATE_COMMUNICATION_METHOD, VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE.getValue());

        if (result == EVCPUBus.SPI.getValue()) {
            return EVCPUBus.SPI;
        }

        return EVCPUBus.UART;
    }

    public ENetPath getNetworkPath() {
        int result = mPersistentStore.readInt(NETWORK_PATH, NETWORK_PATH_DEFAULT_VALUE.getValue());

        switch (result){
            case 1: return ENetPath.TBM;
            case 2: return ENetPath.WIFI;
            default: return ENetPath.NONE;
        }
    }

    public boolean getFOTAServerConnectionStatus() {
        return mPersistentStore.readBoolean(CONNECTION_STATUS, false);
    }

    public String getDownloadHistory() {
        String result = "";
        int last = mPersistentStore.readInt(HISTORY_ITEM_COUNT, 0) - 1;

        for (int i = 0; i < last; i++) {
            result += mPersistentStore.readString(DOWNLOAD_HISTORY + i, null) + "\n";
        }
        result += mPersistentStore.readString(DOWNLOAD_HISTORY + last, null);

        return result;
    }

    public int getPollingIntervalInMinutes(int defaultValue) {
        return mPersistentStore.readInt(POLLING_INTERVAL_IN_MINUTES, defaultValue);
    }
}
