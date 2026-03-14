package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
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
public class ECallStatusProcessorTest {
    @Mock private IECallStatusProcessorListener mMockListener1;

    @Mock private IECallStatusProcessorListener mMockListener2;

    private List<IECallStatusProcessorListener> mListeners;
    private ECallStatusProcessor mECallStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mECallStatusProcessor = new ECallStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mECallStatusProcessor = new ECallStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mECallStatusProcessor = new ECallStatusProcessor(null);
    }

    @Test
    public void onECallLegislativeOnNotification() {
        EECallStatus state = EECallStatus.LEGISLATIVE_ON;
        doThrow(new RuntimeException("Error!")).when(mMockListener1).onECallStatusChanged(state);
        mECallStatusProcessor.onECallStatusNotification(state);
        verify(mMockListener1, times(1)).onECallStatusChanged(state);
        verify(mMockListener2, times(1)).onECallStatusChanged(state);
    }

    @Test
    public void onECallPrivateOnNotification() {
        EECallStatus state = EECallStatus.PRIVATE_ON;
        mECallStatusProcessor.onECallStatusNotification(state);
        verify(mMockListener1, times(1)).onECallStatusChanged(state);
        verify(mMockListener2, times(1)).onECallStatusChanged(state);
    }

    @Test
    public void onECallOffNotification() {
        EECallStatus state = EECallStatus.OFF;
        mECallStatusProcessor.onECallStatusNotification(state);
        verify(mMockListener1, times(0)).onECallStatusChanged(state);
        verify(mMockListener2, times(0)).onECallStatusChanged(state);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        mECallStatusProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        EECallStatus state = EECallStatus.LEGISLATIVE_ON;
        mECallStatusProcessor.onECallStatusNotification(state);
        verify(mMockListener1, times(0)).onECallStatusChanged(state);
        verify(mMockListener2, times(0)).onECallStatusChanged(state);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        mECallStatusProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        EECallStatus state = EECallStatus.LEGISLATIVE_ON;
        mECallStatusProcessor.onECallStatusNotification(state);
        verify(mMockListener1, times(1)).onECallStatusChanged(state);
        verify(mMockListener2, times(1)).onECallStatusChanged(state);
    }
}
