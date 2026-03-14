/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

public class CpuNotificationTask implements Future<Boolean> {
    private static final String TAG = CpuNotificationTask.class.getSimpleName();

    private final int mReplaysNum;
    private final CountDownLatch mCountDownLatch;
    private final CpuCommand mSendCommand;
    private final List<CpuCommand> mRecvCommands;
    // Functional object aimed to add user-defined validation of response CpuCommand
    private final Function<CpuCommand, Boolean> mResponseChecker;

    private volatile boolean mResult = false;
    private volatile boolean mCancelled = false;
    private CpuCommand mResponseCommand;

    private final ICpuComServiceListener mListener = new ICpuComServiceListener.Stub() {

        @Override
        public void onReceiveCmd(CpuCommand respCommand) {
            logReceivedCommand(respCommand);
            if (mResponseChecker.apply(respCommand)) {
                mResult = true;
                mResponseCommand = respCommand;
                mCountDownLatch.countDown();
            } else {
                CommonLog.i(LibOtaCommonLog.LogID.CNT_USER_CHECK_FAIL_RESP_IGNORED, respCommand.cmd, respCommand.subCmd, Arrays.toString(respCommand.data));
            }
        }
    };

    private final ICpuComServiceErrorListener mErrorListener = new ICpuComServiceErrorListener.Stub() {

        @Override
        public void onError(int i, CpuCommand cpuCommand) {
            CommonLog.w(LibOtaCommonLog.LogID.CNT_REPLY_RECEIVED, i, cpuCommand.cmd, cpuCommand.subCmd);

            mResult = false;
            resetLock();
        }
    };

    public CpuNotificationTask(CpuNotificationTask task) {
        this(task.mSendCommand, task.mRecvCommands, task.mReplaysNum, task.mResponseChecker);
    }

    public CpuNotificationTask(CpuCommand sendCommand, CpuCommand recvCommand) {
        this(sendCommand, Arrays.asList(recvCommand));
    }

    public CpuNotificationTask(CpuCommand sendCommand, List<CpuCommand> recvCommands) {
        this(sendCommand, recvCommands, 1);
    }

    public CpuNotificationTask(CpuCommand sendCommand, List<CpuCommand> recvCommands, int replies) {
        this(sendCommand, recvCommands, replies, cpuCommand -> true);
    }

    public CpuNotificationTask(CpuCommand sendCommand, CpuCommand recvCommand, Function <CpuCommand, Boolean> responseChecker) {
        this(sendCommand, Arrays.asList(recvCommand), 1, responseChecker);
    }

    /**
     * @param sendCommand command to send to the VCPU. May be null.
     *                    That means we need wait for replay without sending any command
     * @param recvCommands list of allowed response commands to subscribe. Usually they are:
     *                     a) OK reply command
     *                     b) failure reply command
     * @param replies number of the reply commands to wait.
     *                Some commands require more then one reply command. E.g., 'secure check' command
     * @param responseChecker is an optional function aimed to introduce additional checks of
     *                       VCPU response CpuCommand, returns true by default. Should return false
     *                       if response command check failed, response command will be ignore, thread
     *                       will wait for one more response from VCPU.
     */
    public CpuNotificationTask(CpuCommand sendCommand, List<CpuCommand> recvCommands, int replies, Function <CpuCommand, Boolean> responseChecker) {
        mReplaysNum = replies;
        mCountDownLatch = new CountDownLatch(replies);
        mRecvCommands = recvCommands;
        mSendCommand = sendCommand;
        mResponseChecker = responseChecker;
    }

    @Override
    public boolean cancel(boolean b) {
        if (isDone()) {
            return false;
        }

        resetLock();

        mCancelled = true;
        return true;
    }

    @Override
    public boolean isCancelled() {
        return mCancelled;
    }

    @Override
    public boolean isDone() {
        return mCountDownLatch.getCount() == 0;
    }

    @Override
    public Boolean get() throws InterruptedException {
        subscribe();

        sendCommand();

        try {
            mCountDownLatch.await();
        } finally {
            unsubscribe();
        }

        return mResult;
    }

    @Override
    public Boolean get(long l, TimeUnit timeUnit) throws InterruptedException,
        TimeoutException {
        subscribe();

        sendCommand();

        try {
            if (!mCountDownLatch.await(l, timeUnit)) {
                throw new TimeoutException();
            }
        } finally {
            unsubscribe();
        }

        return mResult;
    }

    public CpuCommand getResponseCommand() {
        return mResponseCommand;
    }

    private void subscribe() {
        CpuComManager.getInstance().subscribeErrorCB(mErrorListener);
        CpuComManager.getInstance().subscribeListCB(mRecvCommands, mListener);
    }

    private void unsubscribe() {
        for (CpuCommand cpuCommand : mRecvCommands) {
            CpuComManager.getInstance().unsubscribeCB(cpuCommand, mListener);
        }

        resetLock();
    }

    private void sendCommand() {
        if (mSendCommand != null) {
            logSentCommand(mSendCommand);
            CpuComManager.getInstance().sendCmd(mSendCommand);
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.CNT_IGNORING_SEND_COMMAND);
        }
    }

    private void resetLock() {
        long lockCount = mCountDownLatch.getCount();
        for (int j = 0; j < lockCount; j++) {
            mCountDownLatch.countDown();
        }
    }

    private void logReceivedCommand(CpuCommand respCommand) {
        if (respCommand.cmd != VCpuRecvCodes.WRITE_SW_DATA_CMD && respCommand.subCmd != VCpuRecvCodes.WRITE_SW_DATA_SUB_CMD) {
            CommonLog.i(LibOtaCommonLog.LogID.CNT_REPLY_RECEIVED, respCommand.cmd, respCommand.subCmd);
        }
    }

    private void logSentCommand(CpuCommand sentCommand) {
        if (sentCommand.cmd != VCpuSendCodes.WRITE_SW_DATA_CMD && sentCommand.subCmd != VCpuSendCodes.WRITE_SW_DATA_SUB_CMD) {
            CommonLog.i(LibOtaCommonLog.LogID.CNT_SEND_COMMAND_IS, sentCommand.cmd, sentCommand.subCmd);
        }
    }
}
