package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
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
public class OtaLockStateProcessorTest {

    @Mock private IOtaLockStateProcessorListener mMockListener1;

    @Mock private IOtaLockStateProcessorListener mMockListener2;

    private List<IOtaLockStateProcessorListener> mListeners;
    private OtaLockStateProcessor mOtaLockStateProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mOtaLockStateProcessor = new OtaLockStateProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mOtaLockStateProcessor = new OtaLockStateProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mOtaLockStateProcessor = new OtaLockStateProcessor(null);
    }

    @Test
    public void onOtaLockConfigProviderNotification() {
        for (EOtaLockState state : EOtaLockState.values()) {
            doThrow(new RuntimeException("Error!"))
                    .when(mMockListener1)
                    .onOtaLockStateChanged(state);
            mOtaLockStateProcessor.onOtaLockConfigProviderNotification(state);
            verify(mMockListener1, times(1)).onOtaLockStateChanged(state);
            verify(mMockListener2, times(1)).onOtaLockStateChanged(state);
        }
    }

    @Test
    public void onOtaLockConfigProviderNotificationFail() {
        mOtaLockStateProcessor.onOtaLockStateNotification(EOtaLockState.OFF);
        for (EOtaLockState state : EOtaLockState.values()) {
            mOtaLockStateProcessor.onOtaLockConfigProviderNotification(state);
            verify(mMockListener1, times(0)).onOtaLockStateChanged(state);
            verify(mMockListener2, times(0)).onOtaLockStateChanged(state);
        }
    }

    @Test
    public void onOtaLockOnNotification() {
        EOtaLockState state = EOtaLockState.ON;
        mOtaLockStateProcessor.onOtaLockStateNotification(state);
        verify(mMockListener1, times(1)).onOtaLockStateChanged(state);
        verify(mMockListener2, times(1)).onOtaLockStateChanged(state);
    }

    @Test
    public void onOtaLockOffNotification() {
        EOtaLockState state = EOtaLockState.OFF;
        mOtaLockStateProcessor.onOtaLockStateNotification(state);
        verify(mMockListener1, times(0)).onOtaLockStateChanged(state);
        verify(mMockListener2, times(0)).onOtaLockStateChanged(state);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        mOtaLockStateProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        mOtaLockStateProcessor.onOtaLockStateNotification(EOtaLockState.ON);

        verify(mMockListener1, times(0)).onOtaLockStateChanged(EOtaLockState.ON);
        verify(mMockListener2, times(0)).onOtaLockStateChanged(EOtaLockState.ON);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        mOtaLockStateProcessor.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        mOtaLockStateProcessor.onOtaLockStateNotification(EOtaLockState.ON);

        verify(mMockListener1, times(1)).onOtaLockStateChanged(EOtaLockState.ON);
        verify(mMockListener2, times(1)).onOtaLockStateChanged(EOtaLockState.ON);
    }
}
