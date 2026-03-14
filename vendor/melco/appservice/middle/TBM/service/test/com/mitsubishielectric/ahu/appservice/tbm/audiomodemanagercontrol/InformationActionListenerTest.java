/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IAL_ACTION_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_DENY;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_PAUSE;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_RESUME;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_START;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.ACTION_WAIT;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InformationActionListenerTest {
    private static final int AUDIO_SOURCE_ID = 0;
    private AudioModeManager.ReasonInfo mReasonInfo;
    private InformationActionListener mInformationActionListener;

    @Before
    public void setUp() {
        mReasonInfo = new AudioModeManager.ReasonInfo();
        mInformationActionListener = new InformationActionListener();
    }

    @Test
    public void testActionStart() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_START,
                                                              mReasonInfo);
        MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Start, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionStop() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_STOP,
                                                              mReasonInfo);
        MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Stop, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionPause() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_PAUSE,
                                                              mReasonInfo);
        MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Pause, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionResume() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_RESUME,
                                                              mReasonInfo);
        MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Resume, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionWait() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_WAIT,
                                                              mReasonInfo);
        MLog.i(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Wait, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionDeny() {
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, ACTION_DENY,
                                                              mReasonInfo);
        MLog.w(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Deny, reason info: "
               + mReasonInfo.toString());
    }

    @Test
    public void testActionUnknown() {
        final int action = 1234;
        mInformationActionListener.onRequestInformationAction(AUDIO_SOURCE_ID, action,
                                                              mReasonInfo);
        MLog.e(TBM_FUNCTION_ID, IAL_ACTION_NOTIFICATION, "Unknown action:"
                + action + ", reason info: " + mReasonInfo.toString());
    }
}
