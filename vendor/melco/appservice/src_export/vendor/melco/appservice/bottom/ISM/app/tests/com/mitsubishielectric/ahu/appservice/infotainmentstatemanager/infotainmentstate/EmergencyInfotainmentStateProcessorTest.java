package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IEmergencyStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class EmergencyInfotainmentStateProcessorTest {
    @Mock private IInfotainmentStateControl mMockInfotainmentStateController;

    @Mock private IEmergencyStateListener mMockEmergencyStateListener;

    private EmergencyInfotainmentStateProcessor mEmergencyInfotainmentStateProcessor;

    @Before
    public void setUp() {
        mEmergencyInfotainmentStateProcessor =
                new EmergencyInfotainmentStateProcessor(
                        mMockInfotainmentStateController, mMockEmergencyStateListener);
    }

    @Test(expected = NullPointerException.class)
    public void controllerIsNull() {
        mEmergencyInfotainmentStateProcessor =
                new EmergencyInfotainmentStateProcessor(null, mMockEmergencyStateListener);
    }

    @Test(expected = NullPointerException.class)
    public void emergencyStateListenerIsNull() {
        mEmergencyInfotainmentStateProcessor =
                new EmergencyInfotainmentStateProcessor(mMockInfotainmentStateController, null);
    }

    @Test
    public void onACallStatusChanged() {
        for (EACallStatus status : EACallStatus.values()) {
            mEmergencyInfotainmentStateProcessor.onACallStatusChanged(status);
        }
        verify(mMockInfotainmentStateController, times(1)).addState(EISState.Emergency);
        verify(mMockInfotainmentStateController, times(1)).removeState(EISState.Emergency);
    }

    @Test
    public void onECallStatusChanged() {
        for (EECallStatus status : EECallStatus.values()) {
            mEmergencyInfotainmentStateProcessor.onECallStatusChanged(status);
        }
        verify(mMockInfotainmentStateController, times(1)).addState(EISState.Emergency);
        verify(mMockInfotainmentStateController, times(2)).removeState(EISState.Emergency);
    }

    @Test
    public void checkACallOffAndECallPrivateOn() {
        mEmergencyInfotainmentStateProcessor.onACallStatusChanged(EACallStatus.ON);
        mEmergencyInfotainmentStateProcessor.onECallStatusChanged(EECallStatus.PRIVATE_ON);
        mEmergencyInfotainmentStateProcessor.onACallStatusChanged(EACallStatus.OFF);

        verify(mMockInfotainmentStateController, times(2)).addState(EISState.Emergency);
        verify(mMockInfotainmentStateController, times(0)).removeState(EISState.Emergency);
    }

    @Test
    public void checkACallOffAndECallLegislativeOn() {
        mEmergencyInfotainmentStateProcessor.onACallStatusChanged(EACallStatus.ON);
        mEmergencyInfotainmentStateProcessor.onECallStatusChanged(EECallStatus.LEGISLATIVE_ON);
        mEmergencyInfotainmentStateProcessor.onACallStatusChanged(EACallStatus.OFF);

        verify(mMockInfotainmentStateController, times(1)).addState(EISState.Emergency);
        verify(mMockInfotainmentStateController, times(1)).removeState(EISState.Emergency);
    }

    @Test
    public void checkECallOffAndACallOn() {
        mEmergencyInfotainmentStateProcessor.onACallStatusChanged(EACallStatus.ON);
        mEmergencyInfotainmentStateProcessor.onECallStatusChanged(EECallStatus.PRIVATE_ON);
        mEmergencyInfotainmentStateProcessor.onECallStatusChanged(EECallStatus.OFF);

        verify(mMockInfotainmentStateController, times(2)).addState(EISState.Emergency);
        verify(mMockInfotainmentStateController, times(0)).removeState(EISState.Emergency);
    }
}
