/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_AUTO_BCALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_MENU;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST_3;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_CALLBACK;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_CONCIERGE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ECALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetIsmNotificatorTest {

    @Mock
    private IIsmCallNotification mIsmCallNotification;

    @Mock
    private NoCallHandler mNoCallHandler;

    private PNetIsmNotificator mIsmNotificator;

    @Before
    public void setUp() {
        mIsmNotificator = new PNetIsmNotificator(mIsmCallNotification, mNoCallHandler);
    }

    @Test
    public void testNoCallNotification() {
        mIsmNotificator.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_MENU);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .aCallStateChanged(EACallStatus.ON);
        Mockito.verifyNoMoreInteractions(mIsmCallNotification);

        mIsmNotificator.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .eCallStateChanged(EECallStatus.OFF);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .aCallStateChanged(EACallStatus.OFF);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_LOADING);
        Mockito.verifyNoMoreInteractions(mIsmCallNotification);
    }

    @Test
    public void testECallNotification() {
        mIsmNotificator.onCallStateChanged(TYPE_CALL_ECALL, STATE_CALL_IDLE);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .eCallStateChanged(EECallStatus.OFF);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_ECALL, STATE_CALL_LOADING);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .eCallStateChanged(EECallStatus.PRIVATE_ON);
        Mockito.verifyNoMoreInteractions(mIsmCallNotification);
    }

    @Test
    public void testUnsupportedCallStatesNotification() {
        mIsmNotificator.onCallStateChanged(TYPE_CALL_CONCIERGE, STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_CALLBACK, STATE_CALL_LOADING);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_ECALL, STATE_CALL_AUTO_BCALL_LOADING);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_IVA, STATE_CALL_AUTO_BCALL_LOADING);
        Mockito.verifyZeroInteractions(mIsmCallNotification);
    }

    @Test
    public void testACallNotification() {
        mIsmNotificator.onCallStateChanged(TYPE_CALL_ASSIST_3, STATE_CALL_IDLE);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .aCallStateChanged(EACallStatus.OFF);
        mIsmNotificator.onCallStateChanged(TYPE_CALL_ASSIST_3, STATE_CALL_LOADING);
        Mockito.verify(mIsmCallNotification, Mockito.times(1))
                .aCallStateChanged(EACallStatus.ON);
        Mockito.verifyNoMoreInteractions(mIsmCallNotification);
    }

    @Test
    public void testActualECallEnd() {
        mIsmNotificator.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mNoCallHandler, times(1)).resetCallRequest();
        verifyNoMoreInteractions(mNoCallHandler);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        verifyNoMoreInteractions(mNoCallHandler);
    }

    @Test
    public void testActualACallEnd() {
        mIsmNotificator.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        verify(mNoCallHandler, times(1)).resetCallRequest();
        verifyNoMoreInteractions(mNoCallHandler);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        verifyNoMoreInteractions(mNoCallHandler);
    }

    @Test
    public void testIvaCallCollisionResolution() {
        mIsmNotificator.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        mIsmNotificator.onCallStateChanged(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        verify(mIsmCallNotification).eCallStateChanged(EECallStatus.PRIVATE_ON);
        verify(mIsmCallNotification).aCallStateChanged(EACallStatus.OFF);
        verifyNoMoreInteractions(mIsmCallNotification);

        mIsmNotificator.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        verify(mIsmCallNotification, times(2)).aCallStateChanged(EACallStatus.OFF);
        verify(mIsmCallNotification).eCallStateChanged(EECallStatus.OFF);
        verifyNoMoreInteractions(mIsmCallNotification);
    }
}
