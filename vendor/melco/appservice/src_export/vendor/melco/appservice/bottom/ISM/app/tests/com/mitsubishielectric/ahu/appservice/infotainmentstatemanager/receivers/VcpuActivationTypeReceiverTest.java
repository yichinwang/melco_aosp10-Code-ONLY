package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_COMMAND_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_OFFICIAL_SW;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_PBL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VcpuActivationTypeReceiverTest {
    private static final int VCPU_ACTIVATION_TYPE_DATA_LENGTH = 3;
    private static final int INVALID_DATA = -1;

    @Mock private IVcpuActivationTypeProcessor mMockProcessor;

    private VcpuActivationTypeReceiver uut;

    @Before
    public void setUp() {
        uut = new VcpuActivationTypeReceiver(mMockProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void processorIsNull() {
        uut = new VcpuActivationTypeReceiver(null);
    }

    @Test
    public void checkOfficialSw() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH];
        command.data[1] = VCPU_ACTIVATION_TYPE;
        command.data[2] = VCPU_ACTIVATION_TYPE_OFFICIAL_SW;
        uut.notify(command);
        verify(mMockProcessor, times(1))
                .onVcpuActivationTypeNotification(EVcpuActivationType.OFFICIAL_SW);
    }

    @Test
    public void checkPbl() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH];
        command.data[1] = VCPU_ACTIVATION_TYPE;
        command.data[2] = VCPU_ACTIVATION_TYPE_PBL;
        uut.notify(command);
        verify(mMockProcessor, times(1)).onVcpuActivationTypeNotification(EVcpuActivationType.PBL);
    }

    @Test(expected = InvalidObjectException.class)
    public void commandIsNull() throws InvalidObjectException {
        uut.notify(null);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void commandDataIsNull() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = null;
        uut.notify(command);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidCommandDataLength() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH + 1];
        command.data[1] = VCPU_ACTIVATION_TYPE;
        uut.notify(command);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test
    public void ignoreEngineeringModeId() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH + 1];
        uut.notify(command);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test
    public void invalidEngineeringModeId() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH];
        command.data[1] = INVALID_DATA;
        command.data[2] = VCPU_ACTIVATION_TYPE_OFFICIAL_SW;
        uut.notify(command);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidVcpuActivationType() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[VCPU_ACTIVATION_TYPE_DATA_LENGTH];
        command.data[1] = VCPU_ACTIVATION_TYPE;
        command.data[2] = INVALID_DATA;
        uut.notify(command);
        verify(mMockProcessor, times(0)).onVcpuActivationTypeNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void notify_nullData() throws InvalidObjectException {
        byte[] givenEmptyData = null;
        CpuCommand givenCommand = new CpuCommand();
        givenCommand.data = givenEmptyData;

        uut.notify(givenCommand);
    }

    @Test(expected = InvalidObjectException.class)
    public void notify_zeroData() throws InvalidObjectException {
        byte[] givenZeroData = new byte[0];
        CpuCommand givenCommand = new CpuCommand();
        givenCommand.data = givenZeroData;

        uut.notify(givenCommand);
    }

    @Test(expected = InvalidObjectException.class)
    public void notify_invalidSizeData() throws InvalidObjectException {
        byte[] givenInvalidSizeData = new byte[VCPU_ACTIVATION_TYPE_COMMAND_SIZE - 1];
        CpuCommand givenCommand = new CpuCommand();
        givenCommand.data = givenInvalidSizeData;

        uut.notify(givenCommand);
    }
}
