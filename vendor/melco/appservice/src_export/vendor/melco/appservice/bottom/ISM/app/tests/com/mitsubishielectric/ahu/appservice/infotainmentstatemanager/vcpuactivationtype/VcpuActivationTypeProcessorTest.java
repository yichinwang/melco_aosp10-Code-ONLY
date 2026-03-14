/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VcpuActivationTypeProcessorTest {

    private final IVcpuActivationTypeUpdateListener mListenerMock1 =
            mock(IVcpuActivationTypeUpdateListener.class);
    private final IVcpuActivationTypeUpdateListener mListenerMock2 =
            mock(IVcpuActivationTypeUpdateListener.class);

    private final VcpuActivationTypeProcessor mVcpuActivationTypeProcessor;

    private final EVcpuActivationType mActivateionTypeOfficialSw = EVcpuActivationType.OFFICIAL_SW;
    private final EVcpuActivationType mActivateionTypePbl = EVcpuActivationType.PBL;

    public VcpuActivationTypeProcessorTest() {
        mockStatic(MLog.class);
        mVcpuActivationTypeProcessor =
                new VcpuActivationTypeProcessor(Arrays.asList(mListenerMock1, mListenerMock2));
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListeners() {
        new VcpuActivationTypeProcessor(null);
    }

    private void initStartProcessNotifications() {
        mVcpuActivationTypeProcessor.allowVcpuActivationTypeNotification();
    }

    @Test
    public void VcpuActivationOfficialSw() {
        initStartProcessNotifications();

        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypeOfficialSw);

        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void VcpuActivationOfficialSwSeveralTimes() {
        initStartProcessNotifications();

        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypeOfficialSw);
        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypeOfficialSw);
        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypeOfficialSw);

        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void VcpuActivationPbl() {
        initStartProcessNotifications();

        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypePbl);

        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void VcpuActivationPblSeveralTimes() {
        initStartProcessNotifications();

        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypePbl);
        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypePbl);
        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypePbl);

        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void VcpuActivationTypeChangeFromOfficialSwToPbl() {
        initStartProcessNotifications();

        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypeOfficialSw);
        mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(mActivateionTypePbl);

        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        verify(mListenerMock1, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);
        verify(mListenerMock2, times(1)).vcpuActivationTypeChange(mActivateionTypePbl);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void ignoreVcpuActivationTypenotification() {
        // allowVcpuActivationTypeNotification() was not called
        for (EVcpuActivationType type : EVcpuActivationType.values()) {
            mVcpuActivationTypeProcessor.onVcpuActivationTypeNotification(type);
        }
        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }
}
