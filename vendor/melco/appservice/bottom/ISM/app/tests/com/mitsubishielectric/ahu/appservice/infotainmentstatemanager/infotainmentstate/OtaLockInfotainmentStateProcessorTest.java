package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class OtaLockInfotainmentStateProcessorTest {
    @Mock private IInfotainmentStateControl mMockInfotainmentStateController;

    private OtaLockInfotainmentStateProcessor mOtaLockInfotainmentStateProcessor;

    @Before
    public void setUp() {
        mOtaLockInfotainmentStateProcessor =
                new OtaLockInfotainmentStateProcessor(mMockInfotainmentStateController);
    }

    @Test(expected = NullPointerException.class)
    public void controllerIsNull() {
        mOtaLockInfotainmentStateProcessor = new OtaLockInfotainmentStateProcessor(null);
    }

    @Test
    public void addOtaLockState() {
        mOtaLockInfotainmentStateProcessor.onOtaLockStateChanged(EOtaLockState.ON);
        verify(mMockInfotainmentStateController, times(1)).addState(EISState.OtaLock);
    }

    @Test
    public void removeOtaLockState() {
        mOtaLockInfotainmentStateProcessor.onOtaLockStateChanged(EOtaLockState.OFF);
        verify(mMockInfotainmentStateController, times(1)).removeState(EISState.OtaLock);
    }
}
