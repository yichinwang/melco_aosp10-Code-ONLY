/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FullHmiDisplayStatusControllerTest {
    @Mock IFullHmiDisplayStatusMode mListenerMock;

    FullHmiDisplayStatusController mFullHmiDisplayStatusController;

    @Before
    public void SetUp() {
        mockStatic(MLog.class);

        mFullHmiDisplayStatusController = new FullHmiDisplayStatusController(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void IllegalArgumentInConstructor() {
        IFullHmiDisplayStatusMode listener = null;
        FullHmiDisplayStatusController testController =
                new FullHmiDisplayStatusController(listener);
    }

    @Test
    public void fullHmiDisplayedTest() {
        mFullHmiDisplayStatusController.fullHmiIsDisplayed();

        verify(mListenerMock, times(1)).fullHmiDisplayStatusChanged(true);
    }

    @Test
    public void receivedSecondNotificationFullHmiDisplayed() {
        mFullHmiDisplayStatusController.fullHmiIsDisplayed();
        mFullHmiDisplayStatusController.fullHmiIsDisplayed();

        verify(mListenerMock, times(1)).fullHmiDisplayStatusChanged(true);
        verifyNoMoreInteractions(mListenerMock);
    }

    @Test
    public void changedFullHmiStatusOnAppStop() {
        mFullHmiDisplayStatusController.fullHmiIsDisplayed();
        mFullHmiDisplayStatusController.onAppStop();

        verify(mListenerMock, times(1)).fullHmiDisplayStatusChanged(true);
        ;
        verify(mListenerMock, times(1)).fullHmiDisplayStatusChanged(false);
    }

    @Test
    public void onAppStart() {
        mFullHmiDisplayStatusController.onAppStart();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onAppRestart() {
        mFullHmiDisplayStatusController.onAppRestart();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onAppStop() {
        mFullHmiDisplayStatusController.onAppStop();
        verify(mListenerMock, times(0)).fullHmiDisplayStatusChanged(true);
        ;
        verify(mListenerMock, times(0)).fullHmiDisplayStatusChanged(false);
    }

    @Test
    public void onAppResume() {
        mFullHmiDisplayStatusController.onAppResume();
        verifyZeroInteractions(mListenerMock);
    }
}
