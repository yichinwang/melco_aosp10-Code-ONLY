package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class RearCameraDisplayStateTest {

    @Mock IRearCameraDisplayStateProcessorListener stateProcessorListener1;

    @Mock IRearCameraDisplayStateProcessorListener stateProcessorListener2;

    ArrayList<ERearCameraDisplayState> eRearCameraDisplayStates;

    RearCameraDisplayState uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        eRearCameraDisplayStates = new ArrayList<>();
        eRearCameraDisplayStates.add(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        eRearCameraDisplayStates.add(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        eRearCameraDisplayStates.add(ERearCameraDisplayState.UNKNOWN);
        uut = new RearCameraDisplayState();
        uut.addListener(stateProcessorListener1);
        uut.addListener(stateProcessorListener2);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void onRearCameraDisplayStateChanged() {
        for (ERearCameraDisplayState state : eRearCameraDisplayStates) {
            uut.onRearCameraDisplayStateChanged(state);
            verify(stateProcessorListener1, times(1)).onRearCameraDisplayStateChanged(state);
            verify(stateProcessorListener2, times(1)).onRearCameraDisplayStateChanged(state);
        }
    }

    @Test
    public void onRearCameraDisplayStateChangedFail() {
        for (ERearCameraDisplayState state : eRearCameraDisplayStates) {
            doThrow(new RuntimeException("Error!"))
                    .when(stateProcessorListener1)
                    .onRearCameraDisplayStateChanged(state);
            uut.onRearCameraDisplayStateChanged(state);
            verify(stateProcessorListener2, times(1)).onRearCameraDisplayStateChanged(state);
        }
    }

    @Test
    public void onRearCameraStateChanged() {
        for (ERearCameraDisplayState state : eRearCameraDisplayStates) {
            uut.onRearCameraStateChanged(state);
            verify(stateProcessorListener1, times(1)).onRearCameraDisplayStateChanged(state);
            verify(stateProcessorListener2, times(1)).onRearCameraDisplayStateChanged(state);
        }
    }

    @Test
    public void onRearCameraStateChangedFail() {
        for (ERearCameraDisplayState state : eRearCameraDisplayStates) {
            uut.onRearCameraDisplayStateChanged(state);

            uut.onRearCameraStateChanged(state);
            verify(stateProcessorListener1, times(1)).onRearCameraDisplayStateChanged(state);
            verify(stateProcessorListener2, times(1)).onRearCameraDisplayStateChanged(state);
        }
    }

    @Test
    public void onVcpuActivationTypePblAfterRearCameraStateChanged() {
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);

        verify(stateProcessorListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(stateProcessorListener2, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(stateProcessorListener1, times(0))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(stateProcessorListener2, times(0))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test
    public void rearCameraStateChangedInPbl() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        verify(stateProcessorListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(stateProcessorListener2, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(stateProcessorListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(stateProcessorListener2, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        verify(stateProcessorListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(stateProcessorListener2, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }

    @Test
    public void onAppStop() {
        uut.onAppStop();

        verify(stateProcessorListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        verify(stateProcessorListener2, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test
    public void onAppStart() {
        uut.onAppStart();

        verifyNoInteractions(stateProcessorListener1);
        verifyNoInteractions(stateProcessorListener2);
    }

    @Test
    public void onAppResume() {
        uut.onAppResume();

        verifyNoInteractions(stateProcessorListener1);
        verifyNoInteractions(stateProcessorListener2);
    }

    @Test
    public void onAppRestart() {
        uut.onAppRestart();

        verifyNoInteractions(stateProcessorListener1);
        verifyNoInteractions(stateProcessorListener2);
    }
}
