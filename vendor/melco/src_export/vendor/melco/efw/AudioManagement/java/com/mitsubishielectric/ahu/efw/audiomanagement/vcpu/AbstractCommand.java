/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Abstract class for V-CPU commands
 */
public abstract class AbstractCommand extends CpuCommand {
    static private final Executor mCpuCommandExecutor = Executors.newFixedThreadPool(15,
            (@NonNull Runnable r) -> new Thread(r) {
                @Override
                public void run() {
                    android.os.Process.setThreadPriority(
                            android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
                    super.run();
                }
            });
    private boolean mIsInvalid = false;
    private String mErrorMsg;

    /**
     * Get error message for invalid command
     * @return error message
     */
    public String getErrorMsg() {
        return mErrorMsg;
    }

    /**
     * Set error message if object constructing failed
     * @param errorMsg
     */
    protected void setErrorMsg(String errorMsg) {
        mErrorMsg = errorMsg;
    }

    /**
     * Check if the command was constructed successfully
     * @return
     */
    public boolean isInvalidCommand() {
        return mIsInvalid;
    }

    /**
     * If the constructing fails due to invalid input,
     * call this method to flag this command as invalid.
     */
    protected void invalidate() {
        mIsInvalid = true;
    }
    /**
     * Sequence number range bottom: 01h - top: FFh
     */
    public static final int SEQUENCE_NUMBER_TOP_RANGE = 0xff;
    public static final int SEQUENCE_NUMBER_BOTTOM_RANGE = 0x01;

    /**
     * Sole constructor. For invocation by subclass constructors
     */
    public AbstractCommand() {
        cmd = VCpuCommands.CMD_AUDIO;
    }

    /**
     * Set SubCmd Value
     *
     * @param command one of {@link VCpuCommands}
     */
    protected final void setSubCmdValue(int command) {
        subCmd = command;
    }

    /**
     * Get SubCmd Value
     *
     * @return subCmd which classified contents of cmd
     */
    public final int getSubCmdValue() {
        return subCmd;
    }

    /**
     * Used to send V-Cpu command to CpuComService in separated thread.
     *
     * @param cpuComManager CpuComService manager that used to send command
     */
    public void sendCmd(CpuComManager cpuComManager) {
        mCpuCommandExecutor.execute(() -> cpuComManager.sendCmd(this));
    }
}
