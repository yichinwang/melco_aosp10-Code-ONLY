/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import java.util.Objects;

public final class StartStopTaskCreator implements IStartStopTaskCreator {
    private final AudioModeManager mAudioModeManager;

    public StartStopTaskCreator(AudioModeManager audioModeManager) {
        mAudioModeManager =
                Objects.requireNonNull(
                        audioModeManager,
                        "StartStopNotificationTask constructor requires a non null AudioModeManager "
                                + "argument");
    }

    @Override
    public Runnable create(EStartStopStreamResult result) {
        return new StartStopNotificationTask(mAudioModeManager, result);
    }
}
