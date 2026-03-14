package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IScreenOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ScreenOffInfotainmentStateProcessorTest {
    @Mock private IInfotainmentStateControl mInfotainmentStateControlMock;
    @Mock private IScreenOffStateListener mScreenOffStateListenerMock;
    private ScreenOffInfotainmentStateProcessor uut;

    @Before
    public void init() {
        mockStatic(MLog.class);
        uut =
                new ScreenOffInfotainmentStateProcessor(
                        mInfotainmentStateControlMock, mScreenOffStateListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void infotainmentStateControlIsNull() {
        uut = new ScreenOffInfotainmentStateProcessor(null, mScreenOffStateListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void screenOffStateListenerIsNull() {
        uut = new ScreenOffInfotainmentStateProcessor(mInfotainmentStateControlMock, null);
    }

    @Test
    public void simpleScreenOffPressTest() {
        uut.onScreenOffKeyClicked();
        uut.onScreenOffKeyClicked();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void deviceMirroringAffectsScreenOffTest() {
        uut.onScreenOffKeyClicked();
        uut.onDeviceMirroringRunningStateChanged(true);
        uut.onDeviceMirroringRunningStateChanged(false);
        verify(mInfotainmentStateControlMock, times(2)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(2)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void deviceMirroringTurnsOffTheScreenUnconditionallyTest() {
        uut.onDeviceMirroringRunningStateChanged(false);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
    }

    @Test
    public void screenOffEnabledWhileDeviceMirroringActiveTest() {
        uut.onScreenOffKeyClicked();
        uut.onDeviceMirroringRunningStateChanged(true);
        uut.onScreenOffKeyClicked();
        verify(mInfotainmentStateControlMock, times(2)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(2)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void blackScreenScreenBasicFlowTest() {
        uut.onScreenOffKeyClicked();
        uut.onBlackScreenStateChanged(false);
        uut.onScreenOffKeyClicked();

        verify(mInfotainmentStateControlMock, times(2)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(2)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void phoneCallStateTest() {
        uut.onScreenOffKeyClicked();
        uut.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        uut.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void blackScreenByExternalApiCall() {
        uut.onBlackScreenStateChanged(true);
        uut.onBlackScreenStateChanged(false);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void resetScreenOffOnAppResume() {
        uut.onScreenOffKeyClicked();
        uut.onAppResume();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
    }

    @Test
    public void resetScreenOffOnAppStart() {
        uut.onScreenOffKeyClicked();
        uut.onAppStart();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void resetScreenOffOnAppRestart() {
        uut.onScreenOffKeyClicked();
        uut.onAppRestart();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void resetScreenOffOnAppStop() {
        uut.onScreenOffKeyClicked();
        uut.onAppStop();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void screenOffStatusNotChangedInAppStop() {
        uut.onAppStop();
        verifyZeroInteractions(mInfotainmentStateControlMock);
        verifyZeroInteractions(mScreenOffStateListenerMock);
    }

    @Test
    public void ignoreScreenOffWhenCameraIsActive() {
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        uut.onScreenOffKeyClicked();

        verifyZeroInteractions(mInfotainmentStateControlMock);
        verifyZeroInteractions(mScreenOffStateListenerMock);
    }

    @Test
    public void setScreenOffIfCameraIsNotActive() {
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        uut.onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        uut.onScreenOffKeyClicked();

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
    }

    @Test
    public void removeScreenOffOnUserOn() {
        uut.onScreenOffKeyClicked();
        uut.onStateChanged(EAvailabilityType.UserOnOff, true);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(true);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.ScreenOff);
        verify(mScreenOffStateListenerMock, times(1)).onScreenOffStateChanged(false);
    }

    @Test
    public void ignoreNotRelatedAvailabilityTypes() {
        for (EAvailabilityType type : EAvailabilityType.values()) {
            if (type != EAvailabilityType.UserOnOff) {
                uut.onStateChanged(type, true);
                uut.onStateChanged(type, false);
            }
        }

        verifyZeroInteractions(mInfotainmentStateControlMock);
        verifyZeroInteractions(mScreenOffStateListenerMock);
    }

    @Test
    public void ignoreUserOffStatus() {
        uut.onStateChanged(EAvailabilityType.UserOnOff, false);

        verifyZeroInteractions(mInfotainmentStateControlMock);
        verifyZeroInteractions(mScreenOffStateListenerMock);
    }
}
