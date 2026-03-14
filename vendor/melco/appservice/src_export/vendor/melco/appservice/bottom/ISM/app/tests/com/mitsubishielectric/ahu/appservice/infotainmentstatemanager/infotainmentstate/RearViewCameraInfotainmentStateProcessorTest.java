package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RearViewCameraInfotainmentStateProcessorTest {
    @Mock IInfotainmentStateControl mInfotainmentStateControlMock;
    private RearViewCameraInfotainmentStateProcessor uut;

    @Before
    public void init() {
        uut = new RearViewCameraInfotainmentStateProcessor(mInfotainmentStateControlMock);
    }

    @Test
    public void onRearCameraDisplayStateChanged() {
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.UNKNOWN);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.CameraRear);
        verify(mInfotainmentStateControlMock, times(2)).removeState(EISState.CameraRear);
    }
}
