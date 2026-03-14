package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.VcpuActivationTypeCommand;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VcpuActivationTypeRequestSenderTest {
    @Mock private ICpuComSender mCpuComSenderMock;

    @Mock private ICpuCommandFactory mCpuComFactoryMock;

    @Mock private IVcpuActivationTypeProcessor mVcpuActivationTypeProcessorMock;

    private VcpuActivationTypeRequestSender mVcpuActivationTypeRequestSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mVcpuActivationTypeRequestSender =
                new VcpuActivationTypeRequestSender(
                        mCpuComSenderMock, mCpuComFactoryMock, mVcpuActivationTypeProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        mVcpuActivationTypeRequestSender =
                new VcpuActivationTypeRequestSender(
                        null, mCpuComFactoryMock, mVcpuActivationTypeProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComFactoryIsNull() {
        mVcpuActivationTypeRequestSender =
                new VcpuActivationTypeRequestSender(
                        mCpuComSenderMock, null, mVcpuActivationTypeProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void vcpuActivationTypeProcessorIsNull() {
        mVcpuActivationTypeRequestSender =
                new VcpuActivationTypeRequestSender(mCpuComSenderMock, mCpuComFactoryMock, null);
    }

    @Test
    public void bootDaemonFinishedInteractionStatusNotificationNotReceived() {
        when(mCpuComFactoryMock.createVcpuActivationTypeCommand())
                .thenReturn(new VcpuActivationTypeCommand());
        mVcpuActivationTypeRequestSender.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        verify(mVcpuActivationTypeProcessorMock).allowVcpuActivationTypeNotification();
        verify(mCpuComFactoryMock).createVcpuActivationTypeCommand();
        verify(mCpuComSenderMock).sendCommand(any(VcpuActivationTypeCommand.class));
    }

    @Test
    public void bootDaemonFinishedAfterInteractionStatusNotificationReceived() {
        mVcpuActivationTypeRequestSender.onInteractionStatusNotification();
        mVcpuActivationTypeRequestSender.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        verifyNoInteractions(mVcpuActivationTypeProcessorMock);
        verifyNoInteractions(mCpuComFactoryMock);
        verifyNoInteractions(mCpuComSenderMock);
    }
}
