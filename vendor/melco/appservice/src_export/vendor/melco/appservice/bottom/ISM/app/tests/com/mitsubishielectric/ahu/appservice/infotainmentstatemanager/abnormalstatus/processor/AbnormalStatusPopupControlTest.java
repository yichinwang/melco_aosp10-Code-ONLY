/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor;

import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IAbnormalDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.IAbnormalStatusPopupProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AbnormalStatusPopupControlTest {

    @Mock private IAbnormalStatusPopupProcessor mPopupStatusProcessorMock;

    @Mock private IAbnormalDisplayStatusListener mHmiBlackScreenControllerMock;

    @InjectMocks private AbnormalStatusPopupControl mAbnormalStatusPopupControl;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void AbnormalStatusPopupServiceNotificatorNullArg() {
        try {
            new AbnormalStatusPopupControl(null, mPopupStatusProcessorMock);
            fail("IAbnormalDisplayStatusListener should be checked for nullity");
        } catch (Exception e) {
            assertTrue(e instanceof NullPointerException);
        }

        try {
            new AbnormalStatusPopupControl(mHmiBlackScreenControllerMock, null);
            fail("IAbnormalStatusPopupProcessorstatus should be checked for nullity");
        } catch (Exception e) {
            assertTrue(e instanceof NullPointerException);
        }
    }

    @Test
    public void onAbnormalStatusOnDisplayTemperature1Test() throws RemoteException {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                true, EAbnormalStatusReason.DisplayTemperature1);

        verify(mPopupStatusProcessorMock, times(1))
                .displayAbnormalTempPopupStatusChanged(EDisplayTempPopupStatus.SHOW);
        verifyZeroInteractions(mHmiBlackScreenControllerMock);
    }

    @Test
    public void onAbnormalStatusOnDisplayTemperature2Test() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                true, EAbnormalStatusReason.DisplayTemperature2);
        verify(mHmiBlackScreenControllerMock, times(1)).onAbnormalDisplayStatusChanged(true);
    }

    @Test
    public void onAbnormalStatusOnReasonUnknownTest() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(true, EAbnormalStatusReason.Unknown);
        verifyZeroInteractions(mHmiBlackScreenControllerMock);
        verifyZeroInteractions(mPopupStatusProcessorMock);
    }

    @Test
    public void onAbnormalStatusOffDisplayTemperature1Test() throws RemoteException {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                false, EAbnormalStatusReason.DisplayTemperature1);

        verify(mPopupStatusProcessorMock, times(1))
                .displayAbnormalTempPopupStatusChanged(EDisplayTempPopupStatus.HIDE);
        verifyZeroInteractions(mHmiBlackScreenControllerMock);
    }

    @Test
    public void onAbnormalStatusOffDisplayTemperature2Test() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                false, EAbnormalStatusReason.DisplayTemperature2);
        verifyZeroInteractions(mHmiBlackScreenControllerMock);
        verifyZeroInteractions(mPopupStatusProcessorMock);
    }

    @Test
    public void onAbnormalStatusOffReasonUnknownTest() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(false, EAbnormalStatusReason.Unknown);
        verifyZeroInteractions(mHmiBlackScreenControllerMock);
        verifyZeroInteractions(mPopupStatusProcessorMock);
    }

    @Test
    public void hideBlackScreenAfterRecoveryTemperature1Test() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                true, EAbnormalStatusReason.DisplayTemperature2);
        verify(mHmiBlackScreenControllerMock, times(1)).onAbnormalDisplayStatusChanged(true);

        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                false, EAbnormalStatusReason.DisplayTemperature1);
        verify(mHmiBlackScreenControllerMock, times(1)).onAbnormalDisplayStatusChanged(false);
    }

    @Test
    public void hideBlackScreenDisplayTemperatureDecreaseTest() {
        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                true, EAbnormalStatusReason.DisplayTemperature2);
        verify(mHmiBlackScreenControllerMock, times(1)).onAbnormalDisplayStatusChanged(true);

        mAbnormalStatusPopupControl.onAbnormalStatusChanged(
                true, EAbnormalStatusReason.DisplayTemperature1);
        verify(mHmiBlackScreenControllerMock, times(1)).onAbnormalDisplayStatusChanged(false);
    }
}
