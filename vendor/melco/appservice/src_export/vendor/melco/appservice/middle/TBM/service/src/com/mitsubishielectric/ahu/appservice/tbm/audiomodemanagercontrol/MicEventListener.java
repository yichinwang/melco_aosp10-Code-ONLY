/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.MEL_MIC_EVENT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_GRANTED;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_NOT_GRANTED;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_RELEASE_NOTIFICATION;

/**
 * Implementation of microphone events listener from AudioMicManager
 */
public final class MicEventListener implements AudioMicManager.OnMicEventListener {

    @Override
    public void onMicEvent(int i) {
        switch (i) {
            case EVENT_NOT_GRANTED:
                MLog.w(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone request not granted");
                break;
            case EVENT_GRANTED:
                MLog.i(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone request granted");
                break;
            case EVENT_RELEASE_NOTIFICATION:
                MLog.i(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone released");
                break;
            case EVENT_ERROR:
                MLog.w(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone error");
                break;
            default:
                MLog.e(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Unknown event: " + i);
        }
    }
}
