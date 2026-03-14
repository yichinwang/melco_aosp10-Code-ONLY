package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HmiBlackScreenDecoratorTest {
    @Mock private IAvailabilityStateProcessorListener mBlackScreenControllerMock;

    private HmiBlackScreenDecorator mHmiBlackScreenDecorator;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mHmiBlackScreenDecorator = new HmiBlackScreenDecorator(mBlackScreenControllerMock);
    }

    @Test(expected = NullPointerException.class)
    public void blackScreenControllerIsNull() {
        mHmiBlackScreenDecorator = new HmiBlackScreenDecorator(null);
    }

    @Test
    public void doNotProcessUserStatusBeforeLkFinished() {
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.UserOnOff, true);
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.UserOnOff, false);
        verifyZeroInteractions(mBlackScreenControllerMock);
    }

    @Test
    public void processUserStatusAfterLkFinished() {
        mHmiBlackScreenDecorator.onLkFinished();
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.UserOnOff, true);
        verify(mBlackScreenControllerMock).onStateChanged(EAvailabilityType.UserOnOff, true);
    }

    @Test
    public void processCurrentUserOnStatusAfterLkFinished() {
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.UserOnOff, true);
        mHmiBlackScreenDecorator.onLkFinished();
        verify(mBlackScreenControllerMock).onStateChanged(EAvailabilityType.UserOnOff, true);
    }

    @Test
    public void processCurrentUserOffStatusAfterLkFinished() {
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHmiBlackScreenDecorator.onLkFinished();
        verify(mBlackScreenControllerMock).onStateChanged(EAvailabilityType.UserOnOff, false);
    }

    @Test
    public void currentUserStatusIsUndefinedAfterLkFinished() {
        mHmiBlackScreenDecorator.onLkFinished();
        verifyZeroInteractions(mBlackScreenControllerMock);
    }

    @Test
    public void doNotProcessNotRelatedStatus() {
        mHmiBlackScreenDecorator.onStateChanged(EAvailabilityType.ScreenOnOff, true);
        mHmiBlackScreenDecorator.onLkFinished();
        verifyZeroInteractions(mBlackScreenControllerMock);
    }
}
