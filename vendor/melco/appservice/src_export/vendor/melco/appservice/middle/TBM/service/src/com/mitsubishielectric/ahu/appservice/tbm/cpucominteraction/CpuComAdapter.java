/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_REGISTER_CALLBACKS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_SEND_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CCI_UNREGISTER_CALLBACKS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.TbmNotificationRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiSsidGettingRequest;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.List;
import java.util.Objects;

/**
 * CpuComAdapter class serve to subscribe given CpuCommandAbstractHandler to given
 * CpuComManager on CpuCommand that hold in itself CpuCommandAbstractHandler and unsubscribe them
 * . Also send given command to CpuComManager.
 */
public final class CpuComAdapter implements ICpuComSubscription, ICpuComSender,
        ICpuComAvailabilityReceiver {

    private CpuCommandAbstractHandler mCpuCommandAbstractHandler;
    private CpuComManager mCpuComManager;
    private boolean mCpuComAvailable;

    public CpuComAdapter(CpuCommandAbstractHandler cpuCommandAbstractHandler,
            CpuComManager cpuComManager) {
        mCpuCommandAbstractHandler = Objects.requireNonNull(cpuCommandAbstractHandler,
                "CpuCommandAbstractHandler is NULL.");
        mCpuComManager = Objects.requireNonNull(cpuComManager, "CpuComManager is NULL.");
    }

    /**
     * Send given command to CpuComManager.
     *
     * @param cpuCommand command to send
     */
    @Override
    public void sendCommand(CpuCommand cpuCommand) {
        if (mCpuComAvailable) {
            Objects.requireNonNull(cpuCommand, "CpuCommand is NULL.");
            MLog.i(TBM_FUNCTION_ID, CCI_SEND_COMMAND,
                    CpuCommandLogStringMaker.cpuCommandToLogString(cpuCommand));
            mCpuComManager.sendCmd(cpuCommand);
        }
    }

    /**
     * Register callbacks (CpuCommands) to CpuComManager tha contain CpuCommandAbstractHandler.
     */
    @Override
    public void registerCallbacks() {
        List<CpuCommand> subscriptionList = mCpuCommandAbstractHandler.getSubscriptionList();

        StringBuilder logString = new StringBuilder();
        for (CpuCommand cpuCommand : subscriptionList) {
            logString.append(cpuCommand.toString()).append("; ");
        }
        MLog.i(TBM_FUNCTION_ID, CCI_REGISTER_CALLBACKS, logString.toString());

        mCpuComManager.subscribeListCB(subscriptionList, mCpuCommandAbstractHandler);
    }

    /**
     * Unregister callbacks (CpuCommands) to CpuComManager tha contain CpuCommandAbstractHandler.
     */
    @Override
    public void unregisterCallbacks() {
        List<CpuCommand> subscriptionList = mCpuCommandAbstractHandler.getSubscriptionList();

        StringBuilder logString = new StringBuilder();
        for (CpuCommand cpuCommand : subscriptionList) {
            logString.append(cpuCommand.toString()).append("; ");
        }
        MLog.i(TBM_FUNCTION_ID, CCI_UNREGISTER_CALLBACKS, logString.toString());

        mCpuComManager.unsubscribeListCB(subscriptionList, mCpuCommandAbstractHandler);
    }

    @Override
    public void updateCpuComAvailability(boolean available) {
        mCpuComAvailable = available;
        if (mCpuComAvailable) {
            TbmNotificationRequestSender requestSender = new TbmNotificationRequestSender(this);
            requestSender.sendTbmNotificationRequest();
            sendCommand(WiFiSsidGettingRequest.getWiFiSSIDGetCommand());
        }
    }
}
