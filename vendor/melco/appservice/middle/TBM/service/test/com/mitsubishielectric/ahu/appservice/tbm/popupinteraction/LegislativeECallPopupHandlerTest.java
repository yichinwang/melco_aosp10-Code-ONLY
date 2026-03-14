/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_DIALING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus.STATE_SOSCALL_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_AUTOMATIC_SOS_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_CALLBACK_SOS_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_CALLBACK_WAIT;
import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START;

import android.telephony.TelephonyManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LegislativeECallPopupHandlerTest {

    @Mock
    private ITbmPopupManager mTbmPopupManager;

    private LegislativeECallPopupHandler mPopupHandler;

    @Before
    public void setUp() {
        mPopupHandler = new LegislativeECallPopupHandler(
                TelephonyManager.CALL_STATE_IDLE, mTbmPopupManager);
    }

    @Test
    public void testLegislativeECallPopupAssistNotActive() {
        mPopupHandler.onCallStateChanged(TelephonyManager.CALL_STATE_RINGING, "");
        mPopupHandler.onCallStateChanged(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_AUTOMATIC_SOS_CALL, STATE_SOSCALL_SNA);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_CALLBACK_SOS_CALL, STATE_SOSCALL_SNA);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_CALLBACK_WAIT, STATE_SOSCALL_SNA);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testLegislativeECallPopupAssistIsIdle() {
        mPopupHandler.onCallStateChanged(TYPE_CALL_ASSIST, STATE_CALL_IDLE);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        mPopupHandler.onCallStateChanged(TYPE_CALL_IVA, STATE_CALL_IDLE);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testLegislativeECallPopupAssistAfterDialing() {
        mPopupHandler.onCallStateChanged(TYPE_CALL_ASSIST, STATE_CALL_DIALING);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        Mockito.verify(mTbmPopupManager).show(ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START);
    }

    @Test
    public void testLegislativeECallPopupAssistLoadingHpfOngoing() {
        mPopupHandler.onCallStateChanged(TelephonyManager.CALL_STATE_OFFHOOK, "");
        mPopupHandler.onCallStateChanged(TYPE_CALL_ASSIST, STATE_CALL_LOADING);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testLegislativeECallPopupAssistLoadingHpfIdle() {
        mPopupHandler.onCallStateChanged(TelephonyManager.CALL_STATE_IDLE, "");
        mPopupHandler.onCallStateChanged(TYPE_CALL_ASSIST, STATE_CALL_LOADING);
        mPopupHandler.onSosCallStateChanged(TYPE_SOSCALL_MANUAL_SOS_CALL, STATE_SOSCALL_SNA);
        Mockito.verify(mTbmPopupManager).show(ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START);
    }
}
