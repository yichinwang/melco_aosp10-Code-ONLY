/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IAL_ACTION_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_DENY;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_PAUSE;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_RESUME;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_START;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_WAIT;

/**
 * Implementation of OnInformationActionListener from AudioModeManager
 */
public final class InformationActionListener implements AudioModeManager.OnInformationActionListener {
    @Override
    public void onRequestInformationAction(int i, int i1, AudioModeManager.ReasonInfo reasonInfo) {
        switch (i1) {
            case ACTION_START:
                MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Start, reason info: "
                       + reasonInfo.toString());
                break;
            case ACTION_STOP:
                MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Stop, reason info: "
                        + reasonInfo.toString());
                break;
            case ACTION_PAUSE:
                MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Pause, reason info: "
                        + reasonInfo.toString());
                break;
            case ACTION_RESUME:
                MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Resume, reason info: "
                        + reasonInfo.toString());
                break;
            case ACTION_WAIT:
                MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Wait, reason info: "
                        + reasonInfo.toString());
                break;
            case ACTION_DENY:
                MLog.w(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Deny, reason info: "
                        + reasonInfo.toString());
                break;
            default:
                MLog.e(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Unknown action:"
                       + i1 + ", reason info: " + reasonInfo.toString());
        }
    }
}
