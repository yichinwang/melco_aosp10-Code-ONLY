/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class is intended to convert V-CPU command parameter "Wi-Fi SSID" into TBM
 * Service's internal format. This class is for Atlantis Mid CAN architecture.
 */
public final class WiFiSSIDNotificationReceiver implements ICpuNotificationReceiver {

    private static final int INVALID_DATA_OFFSET = -1;
    private static final int ATL_HI_SSID_FRAME_DATA_OFFSET = 0;
    private static final int ATL_MI_SSID_FRAME_DATA_OFFSET = 1;
    private final IWiFiSsidNotificationProcessor mWiFiSsidNotificationProcessor;
    private final EArchitectureType mArchitectureType;

    public WiFiSSIDNotificationReceiver(IWiFiSsidNotificationProcessor wiFiSsidProcessor,
            EArchitectureType architectureType) {
        mWiFiSsidNotificationProcessor = Objects.requireNonNull(wiFiSsidProcessor, "TBM."
                + this.getClass().getSimpleName() + " "
                + IWiFiSsidNotificationProcessor.class.getSimpleName() + " argument is null");
        mArchitectureType = Objects.requireNonNull(architectureType, "TBM."
                + this.getClass().getSimpleName()+ " "
                + EArchitectureType.class.getSimpleName() + " argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        int dataOffset = INVALID_DATA_OFFSET;
        switch (mArchitectureType) {
            case ATL_HI:
                dataOffset = ATL_HI_SSID_FRAME_DATA_OFFSET;
                break;
            case ATL_MI:
            case PNET:
                dataOffset = ATL_MI_SSID_FRAME_DATA_OFFSET;
                break;
            default:
                break;
        }
        mWiFiSsidNotificationProcessor.onSsidReceive(extractSsidData(command, dataOffset));
    }

    private String extractSsidData(CpuCommand command, int dataOffset) {
        StringBuilder ssid = new StringBuilder();
        if (command != null && command.data != null && dataOffset != INVALID_DATA_OFFSET) {
            for (int i = dataOffset; i < command.data.length; i++) {
                char nextChar = (char) (command.data[i] & 0xFF);
                if (nextChar != '\u0000') {
                    ssid.append(nextChar);
                } else {
                    break;
                }
            }
        }
        return ssid.toString();
    }
}
