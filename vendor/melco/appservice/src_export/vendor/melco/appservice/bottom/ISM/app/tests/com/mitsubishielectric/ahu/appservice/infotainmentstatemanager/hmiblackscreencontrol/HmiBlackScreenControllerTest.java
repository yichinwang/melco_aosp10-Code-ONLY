package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IBlackScreenControl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HmiBlackScreenControllerTest {

    @Mock private IBlackScreenHideCondition mUserOffHidingConditionMock;

    @Mock private IBlackScreenHideCondition mScreenOffHidingConditionMock;

    @Mock private IBlackScreenHideCondition mAbnormalHidingConditionMock;

    @Mock private IBlackScreenControl mBlackScreenRequestListenerMock;

    private HmiBlackScreenController mHmiBlackScreenController;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mHmiBlackScreenController = new HmiBlackScreenController();
    }

    @Test
    public void userOffOnState() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, true);
        verify(mBlackScreenRequestListenerMock, times(1)).removeBlackScreen(false);
    }

    @Test
    public void ignoreNotRelatedAvailabilityTypes() {
        for (EAvailabilityType type : EAvailabilityType.values()) {
            if (type != EAvailabilityType.UserOnOff) {
                mHmiBlackScreenController.onStateChanged(type, true);
                mHmiBlackScreenController.onStateChanged(type, false);
            }
        }
    }

    @Test
    public void screenOffOnState() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onScreenOffStateChanged(true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(true);
        mHmiBlackScreenController.onScreenOffStateChanged(false);
        verify(mBlackScreenRequestListenerMock, times(1)).removeBlackScreen(false);
    }

    @Test
    public void userOffScreenOff() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHmiBlackScreenController.onScreenOffStateChanged(true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(true);
    }

    @Test
    public void screenOffUserOff() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onScreenOffStateChanged(true);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHmiBlackScreenController.onScreenOffStateChanged(false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
    }

    @Test
    public void abnormalDisplayTemperatureOnOff() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onAbnormalDisplayStatusChanged(true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
        mHmiBlackScreenController.onAbnormalDisplayStatusChanged(false);
        verify(mBlackScreenRequestListenerMock, times(1)).removeBlackScreen(false);
    }

    @Test
    public void abnormalDisplayTemperatureOnUserOff() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.onAbnormalDisplayStatusChanged(true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
    }

    @Test
    public void userOffHidingConditionActiveUserOffActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);

        when(mUserOffHidingConditionMock.isBlackScreenDisabled(true, false, false))
                .thenReturn(true);

        mHmiBlackScreenController.addBlackScreenHideCondition(mUserOffHidingConditionMock);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);

        verify(mUserOffHidingConditionMock, times(1)).isBlackScreenDisabled(true, false, false);
        verify(mBlackScreenRequestListenerMock, times(1)).hideBlackScreen(false);
    }

    @Test
    public void userOffHidingConditionNotActiveUserOffActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        when(mUserOffHidingConditionMock.isBlackScreenDisabled(true, false, false))
                .thenReturn(false);

        mHmiBlackScreenController.addBlackScreenHideCondition(mUserOffHidingConditionMock);
        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);

        verify(mUserOffHidingConditionMock, times(1)).isBlackScreenDisabled(true, false, false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
    }

    @Test
    public void screenOffHidingConditionActiveScreenOffActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        when(mScreenOffHidingConditionMock.isBlackScreenDisabled(false, true, false))
                .thenReturn(true);

        mHmiBlackScreenController.addBlackScreenHideCondition(mScreenOffHidingConditionMock);
        mHmiBlackScreenController.onScreenOffStateChanged(true);

        verify(mScreenOffHidingConditionMock, times(1)).isBlackScreenDisabled(false, true, false);
        verify(mBlackScreenRequestListenerMock, times(1)).hideBlackScreen(true);
    }

    @Test
    public void screenOffHidingConditionNotActiveScreenOffActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        when(mScreenOffHidingConditionMock.isBlackScreenDisabled(false, true, false))
                .thenReturn(false);

        mHmiBlackScreenController.addBlackScreenHideCondition(mScreenOffHidingConditionMock);
        mHmiBlackScreenController.onScreenOffStateChanged(true);

        verify(mScreenOffHidingConditionMock, times(1)).isBlackScreenDisabled(false, true, false);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(true);
    }

    @Test
    public void abnormalHidingConditionActiveAbnormalActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        when(mAbnormalHidingConditionMock.isBlackScreenDisabled(false, false, true))
                .thenReturn(true);

        mHmiBlackScreenController.addBlackScreenHideCondition(mAbnormalHidingConditionMock);
        mHmiBlackScreenController.onAbnormalDisplayStatusChanged(true);

        verify(mAbnormalHidingConditionMock, times(1)).isBlackScreenDisabled(false, false, true);
        verify(mBlackScreenRequestListenerMock, times(1)).hideBlackScreen(false);
    }

    @Test
    public void abnormalHidingConditionNotActiveAbnormalActive() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        when(mAbnormalHidingConditionMock.isBlackScreenDisabled(false, false, true))
                .thenReturn(false);

        mHmiBlackScreenController.addBlackScreenHideCondition(mAbnormalHidingConditionMock);
        mHmiBlackScreenController.onAbnormalDisplayStatusChanged(true);

        verify(mAbnormalHidingConditionMock, times(1)).isBlackScreenDisabled(false, false, true);
        verify(mBlackScreenRequestListenerMock, times(1)).showBlackScreen(false);
    }

    @Test
    public void hidingConditionAlreadyAdded() {
        mHmiBlackScreenController.addBlackScreenRequestListener(mBlackScreenRequestListenerMock);
        mHmiBlackScreenController.addBlackScreenHideCondition(mUserOffHidingConditionMock);
        mHmiBlackScreenController.addBlackScreenHideCondition(mUserOffHidingConditionMock);

        mHmiBlackScreenController.onStateChanged(EAvailabilityType.UserOnOff, false);
        verify(mUserOffHidingConditionMock, times(1))
                .isBlackScreenDisabled(anyBoolean(), anyBoolean(), anyBoolean());
    }

    @Test
    public void hidingConditionChanged() {
        mHmiBlackScreenController.addBlackScreenHideCondition(mUserOffHidingConditionMock);
        mHmiBlackScreenController.addBlackScreenHideCondition(mScreenOffHidingConditionMock);
        mHmiBlackScreenController.addBlackScreenHideCondition(mAbnormalHidingConditionMock);

        mHmiBlackScreenController.onBlackScreenHidingConditionChanged();

        verify(mUserOffHidingConditionMock, times(1)).isBlackScreenDisabled(false, false, false);
        verify(mScreenOffHidingConditionMock, times(1)).isBlackScreenDisabled(false, false, false);
        verify(mAbnormalHidingConditionMock, times(1)).isBlackScreenDisabled(false, false, false);
    }
}
