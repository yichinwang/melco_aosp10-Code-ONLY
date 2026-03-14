/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ATL_HI_WF_DEV_INVALID_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ATL_HI_WF_DEV_TOO_MANY_DEVICES;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command with name connected wifi device into
 * TBM Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiWiFiDeviceListReceiver implements ICpuNotificationReceiver {

    private static final int NULL_LIST_IDENTIFIER_VALUE = 1;
    private static final int MAX_DEVICES_LIST_LENGTH = 8;
    private static final int MAX_DEVICE_NAME_LENGTH = 32;
    private static final int MAX_CMD_DATA_LENGTH = 54;
    private static final byte[] END_OF_LIST = new byte[MAX_CMD_DATA_LENGTH];
    private static final String NULL_SUBSTRING = "\u0000";
    private final IWiFiDeviceListProcessor mWiFiDeviceListProcessor;
    private final ICpuCommandValidator mCpuCommandValidator;
    private final List<String> mConnectedDevices = new ArrayList<>();

    public AtlHiWiFiDeviceListReceiver(IWiFiDeviceListProcessor wiFiDeviceListProcessor,
                                       ICpuCommandValidator cpuCommandValidator) {
        mWiFiDeviceListProcessor = Objects.requireNonNull(wiFiDeviceListProcessor,
                "TBM.AtlHiWiFiDeviceListReceiver: WiFiDeviceListProcessor should be not null");
        mCpuCommandValidator = Objects.requireNonNull(cpuCommandValidator,
                "TBM.AtlHiWiFiDeviceListReceiver: CpuCommandValidator should be not null");
    }

    @Override
    public synchronized void onCpuCommand(CpuCommand command) {
        if (mCpuCommandValidator.validate(command)) {
            if (isNullList(command)) {
                mWiFiDeviceListProcessor.onDeviceListNotification(new String[0]);
                mConnectedDevices.clear();
            } else if (isEndOfList(command)) {
                if (!mConnectedDevices.isEmpty()) {
                    String[] deviceList = new String[mConnectedDevices.size()];
                    deviceList = mConnectedDevices.toArray(deviceList);
                    mWiFiDeviceListProcessor.onDeviceListNotification(deviceList);
                    mConnectedDevices.clear();
                }
            } else {
                if (mConnectedDevices.size() < MAX_DEVICES_LIST_LENGTH) {
                    mConnectedDevices.add(getConnectedDeviceName(command));
                } else {
                    MLog.i(TBM_FUNCTION_ID, ATL_HI_WF_DEV_TOO_MANY_DEVICES);
                }
            }
        } else {
            MLog.i(TBM_FUNCTION_ID, ATL_HI_WF_DEV_INVALID_CMD);
        }
    }

    private String getConnectedDeviceName(CpuCommand command) {
        String result = new String(command.data, StandardCharsets.US_ASCII);
        return result.substring(0, result.indexOf(NULL_SUBSTRING));
    }

    private boolean isNullList(CpuCommand command) {
        boolean result = true;
        for (int i = 0; i < MAX_DEVICE_NAME_LENGTH; i++) {
            if (command.data[i] != NULL_LIST_IDENTIFIER_VALUE) {
                result = false;
                break;
            }
        }
        return result;
    }

    private boolean isEndOfList(CpuCommand command) {
        return Arrays.equals(END_OF_LIST, command.data);
    }
}
