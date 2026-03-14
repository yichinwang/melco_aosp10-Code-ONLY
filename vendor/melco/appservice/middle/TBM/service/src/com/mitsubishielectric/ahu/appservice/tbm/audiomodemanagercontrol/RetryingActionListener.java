/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IAL_ACTION_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_DENY;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_START;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

final class RetryingActionListener implements AudioModeManager.OnInformationActionListener {

    private final AudioModeManager mAudioModeManager;
    private final AudioModeManagerAdapter mAmmAdapter;
    private int mSourceId;
    private boolean mStartInterruptRequest;

    RetryingActionListener(AudioModeManager audioModeManager,
            AudioModeManagerAdapter audioModeManagerAdapter) {
        mAudioModeManager = audioModeManager;
        mAmmAdapter = audioModeManagerAdapter;
    }

    void setStartInterruptRequest(boolean isStartRequest) {
        mStartInterruptRequest = isStartRequest;
    }

    void setAudioSource(int sourceId) {
        mSourceId = sourceId;
    }

    @Override
    public void onRequestInformationAction(int audioSourceId, int action,
            AudioModeManager.ReasonInfo reasonInfo) {
        if (action == ACTION_START && mStartInterruptRequest) {
            mAmmAdapter.startVoiceCallProcessing();
        }
        if (action == ACTION_DENY) {
            if (mStartInterruptRequest) {
                MLog.w(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION,
                        "Deny. Retrying to request AMM..");
                mAudioModeManager.startInterrupt(mSourceId, this);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Action=" + action);
        }
    }
}
