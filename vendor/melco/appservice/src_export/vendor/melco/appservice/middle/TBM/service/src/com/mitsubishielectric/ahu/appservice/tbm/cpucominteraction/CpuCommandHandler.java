/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_NULL_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_RECEIVE_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_WRONG_CPUCOMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * CpuCommandHandler class serve to be a callback for CpuComManager (onReceiveCmd method),
 * containing (and register) multiply CpuCommand on witch subscribed multiply
 * ICpuNotificationReceiver (one CpuCommand for many ICpuNotificationReceivers).
 */
final class CpuCommandHandler extends CpuCommandAbstractHandler {
    private final HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> mReceivers;

    private static final int ATL_HI_TBM_FD2_NOTIFICATION = 0x83;

    private static final int ATL_MI_SSID_NOTIFICATION = 0x84;
    private static final int ATL_HI_SSID_NOTIFICATION = 0x91;

    private static final int ATL_MI_DEVICE_LIST_NOTIFICATION = 0x86;
    private static final int ATL_HI_DEVICE_LIST_NOTIFICATION = 0x93;

    private byte mLastNotifiedAudioRequest = -1;
    private CpuCommand mLastNotifiedSsid;

    CpuCommandHandler(HashMap<CpuCommand,
            LinkedHashSet<ICpuNotificationReceiver>> receivers) {
        Objects.requireNonNull(receivers, "HashMap<CpuCommand, " +
                "LinkedHashSet<ICpuNotificationReceiver>> is NULL.");
        if (receivers.containsKey(null)) {
            throw new IllegalArgumentException("Map<CpuCommand, Set<ICpuNotificationReceiver>> " +
                    "containsKey NULL.");
        }
        if (receivers.containsValue(null)) {
            throw new IllegalArgumentException("Map<CpuCommand, Set<ICpuNotificationReceiver>> " +
                    "containsValue NULL.");
        }

        mReceivers = receivers;
    }

    /**
     * @return contained registered CpuCommands.
     */
    @Override
    List<CpuCommand> getSubscriptionList() {
        return new ArrayList<>(mReceivers.keySet());
    }

    /**
     * Callback method for CpuComManager. Call ICpuNotificationReceiver.onCpuCommand in case if
     * relate CpuCommand registered with it.
     *
     * @param cpuCommand a CpuCommand
     */
    @Override
    public void onReceiveCmd(CpuCommand cpuCommand) {
        if (null == cpuCommand) {
            MLog.w(TBM_FUNCTION_ID, CCI_NULL_CMD);
        } else {
            logReceivedCommand(cpuCommand);
            try {
                for (ICpuNotificationReceiver receiver : mReceivers.get(cpuCommand)) {
                    receiver.onCpuCommand(cpuCommand);
                }
            } catch (IllegalArgumentException e) {
                logException(CCI_WRONG_CPUCOMMAND, e);
            }
        }
    }

    private void logReceivedCommand(CpuCommand cpuCommand) {
        if (!isDeviceListNotification(cpuCommand)) {
            if (isSsidNotification(cpuCommand)) {
                filterSsidCommandOutput(cpuCommand);
            } else if (isAtlHighFdNotification(cpuCommand)) {
                filterAudioRequestCommandOutput(cpuCommand);
            } else {
                logCpuCommandData(cpuCommand);
            }
        }
    }

    private boolean isDeviceListNotification(CpuCommand cpuCommand) {
        int subCmd = cpuCommand.subCmd;
        return subCmd == ATL_MI_DEVICE_LIST_NOTIFICATION
                || subCmd == ATL_HI_DEVICE_LIST_NOTIFICATION;
    }

    private boolean isSsidNotification(CpuCommand cpuCommand) {
        int subCmd = cpuCommand.subCmd;
        return subCmd == ATL_MI_SSID_NOTIFICATION || subCmd == ATL_HI_SSID_NOTIFICATION;
    }

    private boolean isAtlHighFdNotification(CpuCommand cpuCommand) {
        return cpuCommand.subCmd == ATL_HI_TBM_FD2_NOTIFICATION;
    }

    private void filterSsidCommandOutput(CpuCommand cpuCommand) {
        if (mLastNotifiedSsid == null || !Arrays.equals(mLastNotifiedSsid.data, cpuCommand.data)) {
            mLastNotifiedSsid = cpuCommand;
            logCpuCommandData(cpuCommand);
        }
    }

    private void filterAudioRequestCommandOutput(CpuCommand cpuCommand) {
        int audioRequestOffset = 26;
        byte audioRequestData = cpuCommand.data[audioRequestOffset];
        if (mLastNotifiedAudioRequest != audioRequestData) {
            mLastNotifiedAudioRequest = audioRequestData;
            logCpuCommandData(cpuCommand);
        }
    }

    private void logCpuCommandData(CpuCommand cpuCommand) {
        MLog.i(TBM_FUNCTION_ID, CCI_RECEIVE_CMD,
                CpuCommandLogStringMaker.cpuCommandToLogString(cpuCommand));
    }
}
