/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.CpuCommandToLogString.toLogString;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CPUH_INV_CMD_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CPUH_SYS_STATE_SUBSCR_NOT_INIT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CpuCommandHandler extends CpuCommandAbstractHandler {

    private final Map<SubscriptionKey, List<ICpuNotificationReceiver>> mReceivers = new HashMap<>();

    public void registerReceiver(int notifyCmd, int requestCmd, ICpuNotificationReceiver receiver) {
        SubscriptionKey key = new SubscriptionKey(notifyCmd, requestCmd);
        if (!mReceivers.containsKey(key)) {
            mReceivers.put(key, new ArrayList<>());
        }

        List<ICpuNotificationReceiver> receivers = mReceivers.get(key);
        receivers.add(receiver);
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
    List<CpuCommand> getRequestList() {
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
        MLog.i(ISM_FUNCTION_ID, CPUH_SYS_STATE_SUBSCR_NOT_INIT, toLogString(command));

        SubscriptionKey key = SubscriptionKey.fromNotification(command);
        List<ICpuNotificationReceiver> receivers = mReceivers.get(key);
        for (ICpuNotificationReceiver receiver : receivers) {
            try {
                receiver.notify(command);
            } catch (InvalidObjectException e) {
                logException(CPUH_INV_CMD_RECV, e);
            }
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
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            SubscriptionKey that = (SubscriptionKey) o;
            return Objects.equals(mNotificationCmd, that.mNotificationCmd);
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
