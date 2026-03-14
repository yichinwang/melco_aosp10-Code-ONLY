/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu;

import android.os.UpdateEngine;
import android.os.UpdateEngineCallback;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;

import java.io.File;

public class MCPUUpdaterRB implements IUpdater {
    //Variants of update files
    public static final String RAW_UPDATE_FILE_NAME = "delta.mld";

    // Corresponds FCA spec
    public static final int MCPU_UPDATE_REBOOT_TIMEOUT_MSEC = 10_000;
    public static final int MCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC = 30_000;

    private static final String RB_UPDATE_FILE = "rb_update.zip";

    private final IUpdateListener mUpdateListener;

    private final UpdateEngine mUpdateEngine = new UpdateEngine();

    private final UpdateEngineCallbackImpl
            mUpdateEngineCallback = new UpdateEngineCallbackImpl(this);

    private int mSimulatedProgress = 0;

    public MCPUUpdaterRB(IUpdateListener updateListener) {
        mUpdateListener = updateListener;
    }

    @Override
    public void startUpdate(AbstractVersion version) {
        CommonLog.i(LibOtaCommonLog.LogID.MUR_STARTING_UPDATE);
        populateProgress(mSimulatedProgress++, 0);
        if (UAHelper.removeAgentArtifacts()) {
            populateProgress(mSimulatedProgress++, 0);
            startUpdateEngine(UAHelper.getUpdateDir() + File.separator + RB_UPDATE_FILE);
        } else {
            agentFailure(Error.ERROR_INSTALL_MCPU_CLEANUP, "Artifacts deletion error");
        }
    }

    public void finishUpdate() {
        // Do nothing because of no need
    }

    private void populateCompletion() {
        mUpdateListener.onUpdateCompletion(EEcuType.MCPU, 0);
    }

    private void populateProgress(int percent, int phase) {
        int progress = Math.max(percent, mSimulatedProgress);
        mUpdateListener.onUpdateProgress(EEcuType.MCPU, progress, phase);
    }

    private void agentFailure(int code, String msg) {
        CommonLog.e(LibOtaCommonLog.LogID.MUR_AGENT_INTERRUPT_ERROR_IS, msg + ", Error: " + code);
        mUpdateListener.onUpdateError(EEcuType.MCPU, msg, code);
    }

    /**
     * Helper class to delegate {@code update_engine} callback invocations to UpdateManager.
     */
    static class UpdateEngineCallbackImpl extends UpdateEngineCallback {
        private final MCPUUpdaterRB mUpdater;

        public UpdateEngineCallbackImpl(MCPUUpdaterRB updater) {
            mUpdater = updater;
        }

        @Override
        public void onStatusUpdate(int status, float percent) {
            // TODO: Log progress
            // CommonLog.i(LibOtaCommonLog.LogID.MUR_ON_STATUS_UPDATE_IS, status, percent);
            if (status == 3) {
                mUpdater.populateProgress((int)(percent * 100d), 0);
            }
        }

        @Override
        public void onPayloadApplicationComplete(int errorCode) {
            if (errorCode == UpdateEngine.ErrorCodeConstants.SUCCESS
                    || errorCode == UpdateEngineErrorCodes.UPDATED_BUT_NOT_ACTIVE) {
                CommonLog.i(LibOtaCommonLog.LogID.MUR_UPDATE_COMPLETED);
                mUpdater.populateCompletion();
            } else {
                CommonLog.i(LibOtaCommonLog.LogID.MUR_ARGENT_REPORTED_ERROR, errorCode);
                mUpdater.agentFailure(Error.ERROR_INSTALL_MCPU_BASE + errorCode, "");
            }
            mUpdater.mUpdateEngine.unbind();
            CommonLog.i(LibOtaCommonLog.LogID.MUR_AGENT_STOPED);
        }
    }

    private void startUpdateEngine(String updateFile) {
        mUpdateEngine.bind(mUpdateEngineCallback);
        populateProgress(mSimulatedProgress++, 0);
        try {
            UAHelper.makeZipUpdateFromDelta(UAHelper.getUpdateDir() + File.separator + RAW_UPDATE_FILE_NAME, updateFile);
            populateProgress(mSimulatedProgress++, 0);
            mUpdateEngine.applyPayload("file://" + updateFile, 0, 0, new String[0]);
        } catch (Exception e) {
            CommonLog.e(LibOtaCommonLog.LogID.MUR_AGENT_INTERRUPT_ERROR_IS, e.toString());
            agentFailure(Error.ERROR_INSTALL_MCPU_PAYLOAD, "UpdateEngine failed to applyPayload");
        }

    }
}
