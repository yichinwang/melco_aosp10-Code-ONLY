/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class CpuCommandHandler extends CpuCommandAbstractHandler {
    private final Map<SubscriptionKey, CpuNotificationReceiver> mReceivers = new HashMap<>();

    public void registerReceiver(int notifyCmd, int requestCmd, CpuNotificationReceiver receiver) {
        mReceivers.put(new SubscriptionKey(notifyCmd, requestCmd), receiver);
    }

    @Override
    public List<CpuCommand> getSubscriptionList() {
        List<CpuCommand> result = new ArrayList<>();
        for (SubscriptionKey key : mReceivers.keySet()) {
            result.add(createSubscriptionCommand(key));
        }
        return result;
    }

    @Override
    public List<CpuCommand> getRequestList() {
        List<CpuCommand> result = new ArrayList<>();
        for (SubscriptionKey key : mReceivers.keySet()) {
            if (key.mRequestCmd != 0) {
                result.add(createRequestCommand(key));
            }
        }
        return result;
    }

    private CpuCommand createSubscriptionCommand(SubscriptionKey key) {
        return createCpuCommand(key.getNotificationCmd(), key.getNotificationSubCmd());
    }

    private CpuCommand createRequestCommand(SubscriptionKey key) {
        return createCpuCommand(key.getRequestCmd(), key.getRequestSubCmd());
    }

    private CpuCommand createCpuCommand(int cmd, int subCmd) {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = cmd;
        cpuCommand.subCmd = subCmd;
        return cpuCommand;
    }

    @Override
    public void onReceiveCmd(CpuCommand command) throws RemoteException, IllegalArgumentException {
        SubscriptionKey key = SubscriptionKey.fromNotification(command);
        CpuNotificationReceiver receiver = mReceivers.get(key);
        if (receiver != null) {
            receiver.notify(command);
        } else {
            // This case is needed, because CpuCommand does not check .data for nullptr
            if (null == command.data) {
                command.data = new byte[1];
            }
            throw new IllegalArgumentException(
                    "CpuCommandHandler.onReceiveCommand("
                            + command
                            + "): Can't handle CPU notification, absent registered receiver");
        }
    }

    static class SubscriptionKey {
        private final int mNotificationCmd;
        private final int mRequestCmd;

        private SubscriptionKey(int notificationCmd, int requestCmd) {
            mNotificationCmd = notificationCmd;
            mRequestCmd = requestCmd;
        }

        static SubscriptionKey fromNotification(CpuCommand command) {
            int keyVal = command.cmd & 0xFF;
            keyVal = (keyVal << 8) | command.subCmd;
            return new SubscriptionKey(keyVal, 0);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if ((object == null) || (getClass() != object.getClass())) {
                return false;
            }

            final SubscriptionKey receivedObject = (SubscriptionKey) object;
            return Objects.equals(mNotificationCmd, receivedObject.mNotificationCmd);
        }

        @Override
        public int hashCode() {
            return Objects.hash(mNotificationCmd);
        }

        public int getNotificationCmd() {
            return (mNotificationCmd & 0xFF00) >> 8;
        }

        public int getNotificationSubCmd() {
            return mNotificationCmd & 0xFF;
        }

        public int getRequestCmd() {
            return (mRequestCmd & 0xFF00) >> 8;
        }

        public int getRequestSubCmd() {
            return mRequestCmd & 0xFF;
        }
    }
}
