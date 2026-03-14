/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import java.util.Objects;

public final class StartStopNotificationTask implements Runnable {
    private final AudioModeManager mAudioModeManager;
    private final EStartStopStreamResult mStartStopStreamResult;

    public StartStopNotificationTask(
            AudioModeManager audioModeManager, EStartStopStreamResult startStopStreamResult) {
        mAudioModeManager =
                Objects.requireNonNull(
                        audioModeManager,
                        "StartStopNotificationTask constructor requires a non null AudioModeManager "
                                + "argument");
        mStartStopStreamResult =
                Objects.requireNonNull(
                        startStopStreamResult,
                        "StartStopNotificationTask constructor requires a non null "
                                + "EStartStopStreamResult argument");
    }

    @Override
    public void run() {
        mAudioModeManager.setEndPointStreamChangeResult(mStartStopStreamResult.ordinal());
    }
}
