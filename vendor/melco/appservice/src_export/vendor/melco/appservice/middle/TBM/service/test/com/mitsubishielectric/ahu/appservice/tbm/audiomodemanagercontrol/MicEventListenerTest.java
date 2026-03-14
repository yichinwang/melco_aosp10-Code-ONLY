/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.MEL_MIC_EVENT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_GRANTED;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_NOT_GRANTED;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager.EVENT_RELEASE_NOTIFICATION;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MicEventListenerTest {
    private MicEventListener mMicEventListener;

    @Before
    public void setUp() {
        mMicEventListener = new MicEventListener();
    }

    @Test
    public void testEventNotGranted() {
        mMicEventListener.onMicEvent(EVENT_NOT_GRANTED);
        MLog.w(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone request not granted");
    }

    @Test
    public void testEventGranted() {
        mMicEventListener.onMicEvent(EVENT_GRANTED);
        MLog.i(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone request granted");
    }

    @Test
    public void testEventReleaseNotification() {
        mMicEventListener.onMicEvent(EVENT_RELEASE_NOTIFICATION);
        MLog.i(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone released");
    }

    @Test
    public void testEventError() {
        mMicEventListener.onMicEvent(EVENT_ERROR);
        MLog.w(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Microphone error");
    }

    @Test
    public void testUnknownEvent() {
        final int event = 123;
        mMicEventListener.onMicEvent(event);
        MLog.e(TBM_FUNCTION_ID, MEL_MIC_EVENT, "Unknown event: " + event);
    }
}
