/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AvailabilityTypeProcessorTest {
    @Mock private IAvailabilityStateProcessorListener mListenerMock;

    @Spy private List<IAvailabilityStateProcessorListener> mListenerListSpy = new ArrayList<>();

    @InjectMocks private AvailabilityTypeProcessor mAvailabilityTypeProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListenerListSpy.add(mListenerMock);
    }

    @Test
    public void addListener() {
        mAvailabilityTypeProcessor.addListener(mListenerMock);
    }

    @Test
    public void onBtAndWifiNotificationSuccess() {
        mAvailabilityTypeProcessor.onBtAndWifiNotification(true);
        Whitebox.setInternalState(mAvailabilityTypeProcessor, "mVcpuType", EVcpuActivationType.PBL);
        mAvailabilityTypeProcessor.onBtAndWifiNotification(true);
        mAvailabilityTypeProcessor.onBtAndWifiNotification(false);
        Whitebox.setInternalState(
                mAvailabilityTypeProcessor, "mVcpuType", EVcpuActivationType.OFFICIAL_SW);
        mAvailabilityTypeProcessor.onBtAndWifiNotification(true);
        verify(mListenerMock).onStateChanged(EAvailabilityType.BtWifiOnOff, true);
    }

    @Test
    public void onBtAndWifiNotificationListenerIsNull() {
        Whitebox.setInternalState(
                mAvailabilityTypeProcessor,
                "mListenerList",
                (List<IAvailabilityStateProcessorListener>) null);
        mAvailabilityTypeProcessor.onBtAndWifiNotification(true);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onUserNotificationSuccess() {
        mAvailabilityTypeProcessor.onUserNotification(true);
        Whitebox.setInternalState(mAvailabilityTypeProcessor, "mVcpuType", EVcpuActivationType.PBL);
        mAvailabilityTypeProcessor.onUserNotification(true);
        mAvailabilityTypeProcessor.onUserNotification(false);
        Whitebox.setInternalState(
                mAvailabilityTypeProcessor, "mVcpuType", EVcpuActivationType.OFFICIAL_SW);
        mAvailabilityTypeProcessor.onUserNotification(true);
        verify(mListenerMock).onStateChanged(EAvailabilityType.UserOnOff, true);
    }

    @Test
    public void onUserNotificationListenerIsNull() {
        Whitebox.setInternalState(
                mAvailabilityTypeProcessor,
                "mListenerList",
                (List<IAvailabilityStateProcessorListener>) null);
        mAvailabilityTypeProcessor.onUserNotification(true);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onStateChangedStateIsScreenOff() {
        mAvailabilityTypeProcessor.onStateChanged(EISState.ScreenOff);
        mAvailabilityTypeProcessor.onStateChanged(EISState.ScreenOff);
        verify(mListenerMock).onStateChanged(EAvailabilityType.ScreenOnOff, false);
    }

    @Test
    public void onStateChangedIsNotScreenOff() {
        mAvailabilityTypeProcessor.onStateChanged(EISState.Splash);
        verify(mListenerMock).onStateChanged(EAvailabilityType.ScreenOnOff, true);
    }

    @Test
    public void onStateChangedStateWithLessPriority() {
        mAvailabilityTypeProcessor.onStateChanged(EISState.Emergency);
        mAvailabilityTypeProcessor.onStateChanged(EISState.Emergency);
        verify(mListenerMock, times(0)).onStateChanged(EAvailabilityType.ScreenOnOff, true);
    }

    @Test
    public void onStateChangedStateWithHigherPriority() {
        mAvailabilityTypeProcessor.onStateChanged(EISState.LoadShed);
        mAvailabilityTypeProcessor.onStateChanged(EISState.LoadShed);
        verify(mListenerMock).onStateChanged(EAvailabilityType.ScreenOnOff, true);
    }

    @Test
    public void onVcpuActivationTypeChangedVcpuActivationTypeIsPBL() {
        mAvailabilityTypeProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        verify(mListenerMock).onStateChanged(EAvailabilityType.UserOnOff, true);
        verify(mListenerMock).onStateChanged(EAvailabilityType.BtWifiOnOff, false);
    }

    @Test
    public void onVcpuActivationTypeChangedVcpuActivationTypeIsNotPBL() {
        mAvailabilityTypeProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void notifyScreenStateChangedListenerListIsNull() {
        Whitebox.setInternalState(
                mAvailabilityTypeProcessor,
                "mListenerList",
                (List<IAvailabilityStateProcessorListener>) null);
        mAvailabilityTypeProcessor.onStateChanged(EISState.ScreenOff);
        verifyZeroInteractions(mListenerMock);
    }
}
