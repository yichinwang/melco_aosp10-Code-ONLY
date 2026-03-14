/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.startuppopuprestriction;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({PopupRestrictionControlProcessorTest.class, MLog.class})
public class PopupRestrictionControlProcessorTest {
    @Mock private IPopupRestrictionControlListener mListenerMock;

    private PopupRestrictionControlProcessor mPopupRestrictionControlProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mPopupRestrictionControlProcessor = new PopupRestrictionControlProcessor(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void popupRestrictionControlListenerIsNull() {
        mPopupRestrictionControlProcessor = new PopupRestrictionControlProcessor(null);
    }

    @Test
    public void setPopupRestrictionOnAppStart() {
        mPopupRestrictionControlProcessor.onAppStart();
        verify(mListenerMock).onPopupRestrictionStatusChanged(true);
    }

    @Test
    public void doNotSetPopupRestrictionOnAppStop() {
        mPopupRestrictionControlProcessor.onAppStop();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void doNotSetPopupRestrictionOnAppResume() {
        mPopupRestrictionControlProcessor.onAppResume();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void doNotSetPopupRestrictionOnAppRestart() {
        mPopupRestrictionControlProcessor.onAppRestart();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void cancelPopupRestrictionWhenFullHmiDisplayed() {
        mPopupRestrictionControlProcessor.onAppStart();
        mPopupRestrictionControlProcessor.fullHmiIsDisplayed();
        verify(mListenerMock).onPopupRestrictionStatusChanged(true);
        verify(mListenerMock).onPopupRestrictionStatusChanged(false);
    }

    @Test
    public void cancelPopupRestrictionWhenBlackScreenDisplayed() {
        mPopupRestrictionControlProcessor.onAppStart();
        mPopupRestrictionControlProcessor.blackScreenIsDisplayed();
        verify(mListenerMock).onPopupRestrictionStatusChanged(true);
        verify(mListenerMock).onPopupRestrictionStatusChanged(false);
    }

    @Test
    public void cancelPopupRestrictionWhenBlackScreenWithDateAndTimeDisplayed() {
        mPopupRestrictionControlProcessor.onAppStart();
        mPopupRestrictionControlProcessor.blackScreenDateAndTimeDisplayed();
        verify(mListenerMock).onPopupRestrictionStatusChanged(true);
        verify(mListenerMock).onPopupRestrictionStatusChanged(false);
    }

    @Test
    public void popupRestrictionNotSetFullHmiDisplayed() {
        mPopupRestrictionControlProcessor.fullHmiIsDisplayed();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void popupRestrictionNotSetBlackScreenIsDisplayed() {
        mPopupRestrictionControlProcessor.blackScreenIsDisplayed();
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void popupRestrictionNotSetBlackScreenDateAndTimeIsDisplayed() {
        mPopupRestrictionControlProcessor.blackScreenDateAndTimeDisplayed();
        verifyZeroInteractions(mListenerMock);
    }
}
