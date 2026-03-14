/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate;

import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus.STATE_SOSCALL_NO_INDICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus.STATE_SOSCALL_STARTING_SOS_1_PHASE;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_AUTOMATIC_SOS_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_CALLBACK_SOS_CALL;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SosCallStateProcessorTest {

    @Mock
    private ISosCallStateProcessorListener mListenerMock1;

    @Mock
    private ISosCallStateProcessorListener mListenerMock2;

    @Test
    public void subscribeTest() {
        SosCallStateProcessor uut = new SosCallStateProcessor();
        uut.onSosCallState(TYPE_SOSCALL_AUTOMATIC_SOS_CALL, STATE_SOSCALL_NO_INDICATION);
        uut.onSosCallState(TYPE_SOSCALL_AUTOMATIC_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock1);

        uut.onSosCallState(TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_NO_INDICATION);
        uut.onSosCallState(TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_NO_INDICATION);
        uut.onSosCallState(TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
        uut.onSosCallState(TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
        uut.subscribe(mListenerMock2);

        verify(mListenerMock1, times(1)).onSosCallStateChanged(
                TYPE_SOSCALL_AUTOMATIC_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
        verify(mListenerMock1, times(1)).onSosCallStateChanged(
                TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_NO_INDICATION);
        verify(mListenerMock1, times(1)).onSosCallStateChanged(
                TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
        verify(mListenerMock2, times(1)).onSosCallStateChanged(
                TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_STARTING_SOS_1_PHASE);
    }
}
