/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PopupNotificatorTest {

    private final ITbmPopupManager mMockTbmPopupManager = mock(ITbmPopupManager.class);

    private PopupNotificator mPopupNotificator;

    public PopupNotificatorTest() {
        mPopupNotificator = new PopupNotificator(mMockTbmPopupManager, EArchitectureType.ATL_MI);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNull0Arg() {
        new PopupNotificator(null, null);
    }

    @Test
    public void onBubFailChangeDownFail() {
        mPopupNotificator.onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
        mPopupNotificator.onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL);

        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onBubFailChangeMaintenanceFail() {
        mPopupNotificator.onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
        verifyZeroInteractions(mMockTbmPopupManager);

        mPopupNotificator.onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL);
        verify(mMockTbmPopupManager, times(1)).cancelQueuedPopup(
                InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP);
        verify(mMockTbmPopupManager, times(1)).cancelQueuedPopup(
                InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);

        mPopupNotificator.onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL);
        verify(mMockTbmPopupManager, times(1)).schedule(
                InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onSystemFailChanged() {
        mPopupNotificator.onSystemFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .cancelQueuedPopup(InternalPopupNames.SYSTEM_FAIL_STS_POPUP);

        mPopupNotificator.onSystemFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.SYSTEM_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onSosFailChanged() {
        mPopupNotificator.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mPopupNotificator.onSosFailChanged(EFailStatus.FAIL_STATUS_PRESENT);

        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.SOS_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onSosFailChangedAtlHighByTimer() {
        mPopupNotificator = new PopupNotificator(mMockTbmPopupManager, EArchitectureType.ATL_HI);
        mPopupNotificator.onSosFailChanged(EFailStatus.DEFAULT);
        mPopupNotificator.onSosFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        mPopupNotificator.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);

        verify(mMockTbmPopupManager, times(0))
                .schedule(InternalPopupNames.SOS_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);

        mPopupNotificator.onSosFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.SOS_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onGpsFailChanged() {
        mPopupNotificator.onGpsFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .cancelQueuedPopup(InternalPopupNames.GPS_FAIL_STS_POPUP);

        mPopupNotificator.onGpsFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.GPS_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void onWiFiFailChanged() {
        mPopupNotificator.onWiFiFailChanged(EFailStatus.DEFAULT);
        verifyZeroInteractions(mMockTbmPopupManager);

        mPopupNotificator.onWiFiFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .cancelQueuedPopup(InternalPopupNames.WIFI_FAIL_STS_POPUP);

        mPopupNotificator.onWiFiFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mMockTbmPopupManager, times(1))
                .schedule(InternalPopupNames.WIFI_FAIL_STS_POPUP);
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }

    @Test
    public void testOnAppStop() {
        mPopupNotificator.onAppStop();
        verify(mMockTbmPopupManager, times(1)).clear();
        verifyNoMoreInteractions(mMockTbmPopupManager);
    }
}
