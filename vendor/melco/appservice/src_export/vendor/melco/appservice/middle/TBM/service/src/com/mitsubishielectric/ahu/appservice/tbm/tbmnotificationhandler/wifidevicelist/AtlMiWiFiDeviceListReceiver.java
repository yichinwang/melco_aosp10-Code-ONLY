/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ATLMWFDLR_ONCPUCMD_NOTVALID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ATLMWFDLR_ONCPUCMD_TOMUCHDEVIES;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;

/**
 * This class is intended to convert V-CPU command with name connected wifi device into
 * TBM Service's internal format. This class is for Atlantis Mid CAN architecture.
 */
public final class AtlMiWiFiDeviceListReceiver implements ICpuNotificationReceiver {

    private static final int MAX_DEVICE_NAMES = 8;
    private static final int END_OF_LIST_FLAG = 0x06;
    private static final int EMPTY_LIST_FLAG = 0x07;

    private final IWiFiDeviceListProcessor mWiFiDeviceListProcessor;
    private final ICpuCommandValidator mCpuCommandValidator;
    private final ArrayList<String> mDeviceNames = new ArrayList<>();

    public AtlMiWiFiDeviceListReceiver(IWiFiDeviceListProcessor wiFiDeviceListProcessor,
                                       ICpuCommandValidator cpuCommandValidator) {
        mWiFiDeviceListProcessor = Objects.requireNonNull(wiFiDeviceListProcessor,
                "TBM.AtlMiWiFiDeviceListReceiver: WiFiDeviceListProcessor should be not null");
        mCpuCommandValidator = Objects.requireNonNull(cpuCommandValidator,
                "TBM.AtlMiWiFiDeviceListReceiver: CpuCommandValidator should be not null");
    }

    @Override
    public synchronized void onCpuCommand(CpuCommand command) {
        if (mCpuCommandValidator.validate(command)) {
            if (isNullList(command)) {
                mWiFiDeviceListProcessor.onDeviceListNotification(new String[0]);
                mDeviceNames.clear();
            } else if (isEndOfList(command)) {
                if (!mDeviceNames.isEmpty()) {
                    if (mDeviceNames.size() > MAX_DEVICE_NAMES) {
                        MLog.w(TBM_FUNCTION_ID, ATLMWFDLR_ONCPUCMD_TOMUCHDEVIES, MAX_DEVICE_NAMES,
                                mDeviceNames.size());
                    }
                    mWiFiDeviceListProcessor.onDeviceListNotification(
                            mDeviceNames.toArray(new String[0]));
                    mDeviceNames.clear();
                }
            } else {
                final int dataSize = getDataSize(command);
                addNewNameFromByteArr(command.data, dataSize);
            }
        } else {
            MLog.i(TBM_FUNCTION_ID, ATLMWFDLR_ONCPUCMD_NOTVALID);
        }
    }

    private int getDataSize(CpuCommand cpuCommand) {
        int dataSize = cpuCommand.data.length - 1; // first byte is frames count
        // data slice [1...length()]
        for (int i = cpuCommand.data.length; i > 0; --i) {
            if (cpuCommand.data[i - 1] == 0) {
                --dataSize;
            } else {
                break;
            }
        }

        return dataSize;
    }

    private boolean isEndOfList(CpuCommand command) {
        return command.data[0] == END_OF_LIST_FLAG;
    }

    private boolean isNullList(CpuCommand command) {
        return command.data[0] == EMPTY_LIST_FLAG;
    }

    private void addNewNameFromByteArr(byte[] inData, int dataSize) {
        int targetStartPosition = 1;
        int destinationStartPosition = 0;

        byte[] data = new byte[dataSize];
        System.arraycopy(inData, targetStartPosition, data, destinationStartPosition, dataSize);

        mDeviceNames.add(new String(data, StandardCharsets.US_ASCII));
    }
}
