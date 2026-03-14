package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VcpuActivationTypeNotifierTest {
    @Mock private IVcpuActivationTypeListener mockVcpuActivationTypeListener1;
    @Mock private IVcpuActivationTypeListener mockVcpuActivationTypeListener2;
    private List<IVcpuActivationTypeListener> mMockListeners;

    private VcpuActivationTypeNotifier mVcpuActivationTypeNotifier;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mMockListeners = new ArrayList<>();
        mMockListeners.add(mockVcpuActivationTypeListener1);
        mMockListeners.add(mockVcpuActivationTypeListener2);

        mVcpuActivationTypeNotifier = new VcpuActivationTypeNotifier(mMockListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenerListIsNull() {
        mVcpuActivationTypeNotifier = new VcpuActivationTypeNotifier(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenerListContainsNull() {
        mMockListeners.add(null);
        mVcpuActivationTypeNotifier = new VcpuActivationTypeNotifier(mMockListeners);
    }

    @Test
    public void notifyVcpuActivationType() {
        for (EVcpuActivationType type : EVcpuActivationType.values()) {
            mVcpuActivationTypeNotifier.notifyVcpuActivationType(type);
            verify(mockVcpuActivationTypeListener1, times(1)).onVcpuActivationTypeChanged(type);
            verify(mockVcpuActivationTypeListener2, times(1)).onVcpuActivationTypeChanged(type);
        }
    }

    @Test
    public void notifyAllListenersVcpuActivationType() {
        EVcpuActivationType type = EVcpuActivationType.PBL;
        doThrow(new RuntimeException("Error!"))
                .when(mockVcpuActivationTypeListener1)
                .onVcpuActivationTypeChanged(any());
        mVcpuActivationTypeNotifier.notifyVcpuActivationType(type);
        verify(mockVcpuActivationTypeListener1, times(1)).onVcpuActivationTypeChanged(type);
        verify(mockVcpuActivationTypeListener2, times(1)).onVcpuActivationTypeChanged(type);
    }
}
