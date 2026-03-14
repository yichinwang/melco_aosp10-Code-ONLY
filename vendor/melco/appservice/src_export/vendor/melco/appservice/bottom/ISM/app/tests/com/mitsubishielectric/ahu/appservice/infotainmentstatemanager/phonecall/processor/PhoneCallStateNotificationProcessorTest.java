package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PhoneCallStateNotificationProcessorTest {
    private final IPhoneCallStateProcessorListener mockPhoneCallStateProcessorListener =
            mock(IPhoneCallStateProcessorListener.class);

    private PhoneCallStateNotificationProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new PhoneCallStateNotificationProcessor();
        uut.addListener(mockPhoneCallStateProcessorListener);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void onPhoneCallStateNotification() {
        for (EPhoneCallState state : EPhoneCallState.class.getEnumConstants()) {
            uut.onPhoneCallStateNotification(state);

            verify(mockPhoneCallStateProcessorListener, times(1)).onPhoneCallStateChanged(state);
        }
    }

    @Test
    public void onVcpuActivationTypePBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onPhoneCallStateNotification(EPhoneCallState.ACTIVE);

        verify(mockPhoneCallStateProcessorListener, times(1))
                .onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);
        verify(mockPhoneCallStateProcessorListener, times(0))
                .onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.onPhoneCallStateNotification(EPhoneCallState.ACTIVE);

        verify(mockPhoneCallStateProcessorListener, times(1))
                .onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
    }
}
