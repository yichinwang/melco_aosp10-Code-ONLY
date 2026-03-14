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
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VcpuActivationTypeUpdateListenerTest {
    private IVcpuActivationTypeNotifier mVcpuActivationTypeNotifier =
            mock(IVcpuActivationTypeNotifier.class);

    private final VcpuActivationTypeUpdateListener mVcpuActivationTypeUpdateListener;

    private final EVcpuActivationType mActivateionTypeOfficialSw = EVcpuActivationType.OFFICIAL_SW;
    private final EVcpuActivationType mActivateionTypePbl = EVcpuActivationType.PBL;

    public VcpuActivationTypeUpdateListenerTest() {
        mockStatic(MLog.class);

        mVcpuActivationTypeUpdateListener =
                new VcpuActivationTypeUpdateListener(mVcpuActivationTypeNotifier);
    }

    @Test(expected = NullPointerException.class)
    public void createVcpuActivationTypeUpdateListenerWithNullIVcpuActivationTypeNotifier() {
        new VcpuActivationTypeUpdateListener(null);
    }

    @Test
    public void vcpuActivationTypeChangeOfficialSw() {
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypeOfficialSw);

        verifyZeroInteractions(mVcpuActivationTypeNotifier);
    }

    @Test
    public void vcpuActivationTypeChangeOfficialSwSeveralTimes() {
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypeOfficialSw);
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypeOfficialSw);

        verifyZeroInteractions(mVcpuActivationTypeNotifier);
    }

    @Test
    public void vcpuActivationTypeChangePbl() {
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypePbl);

        verify(mVcpuActivationTypeNotifier, times(1)).notifyVcpuActivationType(mActivateionTypePbl);

        verifyNoMoreInteractions(mVcpuActivationTypeNotifier);
    }

    @Test
    public void vcpuActivationTypeChangePblSeveralTimes() {
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypePbl);
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypePbl);
        mVcpuActivationTypeUpdateListener.vcpuActivationTypeChange(mActivateionTypePbl);

        verify(mVcpuActivationTypeNotifier, times(3)).notifyVcpuActivationType(mActivateionTypePbl);

        verifyNoMoreInteractions(mVcpuActivationTypeNotifier);
    }
}
