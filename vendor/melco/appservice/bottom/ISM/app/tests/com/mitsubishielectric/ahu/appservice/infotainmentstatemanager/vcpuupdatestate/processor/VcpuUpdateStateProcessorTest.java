package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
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
public class VcpuUpdateStateProcessorTest {
    @Mock IVcpuUpdateStateProcessorListener mockVcpuUpdateStateProcessorListener1;
    @Mock IVcpuUpdateStateProcessorListener mockVcpuUpdateStateProcessorListener2;
    @Mock List<IVcpuUpdateStateProcessorListener> mVcpuUpdateStateProcessorListeners;

    private VcpuUpdateStateProcessor mVcpuUpdateStateProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mVcpuUpdateStateProcessorListeners = new ArrayList<>();
        mVcpuUpdateStateProcessorListeners.add(mockVcpuUpdateStateProcessorListener1);
        mVcpuUpdateStateProcessorListeners.add(mockVcpuUpdateStateProcessorListener2);

        mVcpuUpdateStateProcessor =
                new VcpuUpdateStateProcessor(mVcpuUpdateStateProcessorListeners);
    }

    @Test
    public void onVcpuUpdateStateNotification() {
        for (EVcpuUpdateState state : EVcpuUpdateState.class.getEnumConstants()) {
            doThrow(new RuntimeException("Error!"))
                    .when(mockVcpuUpdateStateProcessorListener1)
                    .onVcpuUpdateStateChanged(state);
            mVcpuUpdateStateProcessor.onVcpuUpdateStateNotification(state);
        }
        verify(mockVcpuUpdateStateProcessorListener1, times(0))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        verify(mockVcpuUpdateStateProcessorListener2, times(0))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        verify(mockVcpuUpdateStateProcessorListener1, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        verify(mockVcpuUpdateStateProcessorListener2, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
    }

    @Test(expected = NullPointerException.class)
    public void nullPtrArrayList() {
        mVcpuUpdateStateProcessor = new VcpuUpdateStateProcessor(null);
    }

    @Test(expected = NullPointerException.class)
    public void nullPtrListener() {
        mVcpuUpdateStateProcessorListeners.add(null);
        mVcpuUpdateStateProcessor =
                new VcpuUpdateStateProcessor(mVcpuUpdateStateProcessorListeners);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        mVcpuUpdateStateProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mVcpuUpdateStateProcessor.onVcpuUpdateStateNotification(EVcpuUpdateState.OFF);

        verify(mockVcpuUpdateStateProcessorListener1, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        verify(mockVcpuUpdateStateProcessorListener2, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        verify(mockVcpuUpdateStateProcessorListener1, times(0))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        verify(mockVcpuUpdateStateProcessorListener2, times(0))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        mVcpuUpdateStateProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        mVcpuUpdateStateProcessor.onVcpuUpdateStateNotification(EVcpuUpdateState.ON);
        mVcpuUpdateStateProcessor.onVcpuUpdateStateNotification(EVcpuUpdateState.OFF);

        verify(mockVcpuUpdateStateProcessorListener1, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        verify(mockVcpuUpdateStateProcessorListener2, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        verify(mockVcpuUpdateStateProcessorListener1, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        verify(mockVcpuUpdateStateProcessorListener2, times(1))
                .onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);
    }
}
