package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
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
public class ACallStatusProcessorTest {
    @Mock private IACallStatusProcessorListener mMockListener1;

    @Mock private IACallStatusProcessorListener mMockListener2;

    private List<IACallStatusProcessorListener> mListeners;
    private ACallStatusProcessor mACallStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mACallStatusProcessor = new ACallStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mACallStatusProcessor = new ACallStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mACallStatusProcessor = new ACallStatusProcessor(null);
    }

    @Test
    public void onACallOnNotification() {
        EACallStatus state = EACallStatus.ON;
        doThrow(new RuntimeException("Error!")).when(mMockListener1).onACallStatusChanged(state);
        mACallStatusProcessor.onACallStatusNotification(state);
        verify(mMockListener1, times(1)).onACallStatusChanged(state);
        verify(mMockListener2, times(1)).onACallStatusChanged(state);
    }

    @Test
    public void onACallOffNotification() {
        EACallStatus state = EACallStatus.OFF;
        mACallStatusProcessor.onACallStatusNotification(state);
        verify(mMockListener1, times(0)).onACallStatusChanged(state);
        verify(mMockListener2, times(0)).onACallStatusChanged(state);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        mACallStatusProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        EACallStatus state = EACallStatus.ON;
        mACallStatusProcessor.onACallStatusNotification(state);
        verify(mMockListener1, times(0)).onACallStatusChanged(state);
        verify(mMockListener2, times(0)).onACallStatusChanged(state);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        mACallStatusProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        EACallStatus state = EACallStatus.ON;
        mACallStatusProcessor.onACallStatusNotification(state);
        verify(mMockListener1, times(1)).onACallStatusChanged(state);
        verify(mMockListener2, times(1)).onACallStatusChanged(state);
    }
}
