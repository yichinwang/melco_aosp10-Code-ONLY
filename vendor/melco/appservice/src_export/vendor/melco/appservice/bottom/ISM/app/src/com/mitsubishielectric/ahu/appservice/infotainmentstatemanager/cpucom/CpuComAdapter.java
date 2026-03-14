package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.CpuCommandToLogString.toLogString;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CCA_SEND_CPU_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CCA_SUBSCRIBE_ERROR_CALLBACK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CCA_UNSUBSCRIBE_ERROR_CALLBACK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;
import java.util.Objects;

/** This class is used to hide Cpu Communication logic from Units which need them */
public class CpuComAdapter implements ICpuComSubscription, ICpuComSender {
    CpuComManager mCpuComManager;
    private CpuComServiceErrorListener mCpuComServiceErrorListener;

    public CpuComAdapter(CpuComManager cpuComManager, CpuComServiceErrorListener errorListener) {
        mCpuComManager = cpuComManager;

        mCpuComServiceErrorListener =
                Objects.requireNonNull(errorListener, "CpuComServiceErrorListener is null");
    }

    @Override
    public void sendCommand(CpuCommand cpuCommand) {
        MLog.i(ISM_FUNCTION_ID, CCA_SEND_CPU_COMMAND, toLogString(cpuCommand));
        mCpuComManager.sendCmd(cpuCommand);
    }

    @Override
    public void subscribeListener(CpuCommand cpuCommand, ICpuComServiceListener listener) {
        mCpuComManager.subscribeCB(cpuCommand, listener);
    }

    @Override
    public void subscribeListenerCommandList(
            List<CpuCommand> cpuCommands, ICpuComServiceListener listener) {
        mCpuComManager.subscribeListCB(cpuCommands, listener);
    }

    @Override
    public void unsubscribeListener(CpuCommand cpuCommand, ICpuComServiceListener listener) {
        mCpuComManager.unsubscribeCB(cpuCommand, listener);
    }

    @Override
    public void subscribeErrorListener() {
        MLog.i(ISM_FUNCTION_ID, CCA_SUBSCRIBE_ERROR_CALLBACK);

        mCpuComManager.subscribeErrorCB(mCpuComServiceErrorListener);
    }

    @Override
    public void unsubscribeErrorListener() {
        MLog.i(ISM_FUNCTION_ID, CCA_UNSUBSCRIBE_ERROR_CALLBACK);

        mCpuComManager.unsubscribeErrorCB(mCpuComServiceErrorListener);
    }
}
