package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff;

import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionBlockProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionBlockReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SystemStateTransitionBlockReceiverTest {
    @Mock private ISystemStateTransitionBlockProcessor mMockSystemStateTransitionBlockProcessor;

    private SystemStateTransitionBlockReceiver uut;

    @Before
    public void setup() {
        uut = new SystemStateTransitionBlockReceiver(mMockSystemStateTransitionBlockProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void processorNull() {
        // Act
        new SystemStateTransitionBlockReceiver(null);
    }

    @Test(expected = InvalidObjectException.class)
    public void cpuCommandNull() throws InvalidObjectException {
        // Act
        uut.notify(null);
    }

    @Test(expected = InvalidObjectException.class)
    public void cpuCommandDataNull() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = null;

        // Act
        uut.notify(cpuCommand);
    }

    @Test(expected = InvalidObjectException.class)
    public void cpuCommandDataZeroLength() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[0];

        // Act
        uut.notify(cpuCommand);
    }

    @Test(expected = InvalidObjectException.class)
    public void cpuCommandDataWrongLength() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[1];

        // Act
        uut.notify(cpuCommand);
    }

    @Test
    public void cpuCommandWrongCauseValue() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[2];
        cpuCommand.data[0] = 2;

        // Act
        uut.notify(cpuCommand);
    }

    @Test(expected = InvalidObjectException.class)
    public void cpuCommandWrongState() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[2];
        cpuCommand.data[0] = 1;
        final ESystemState lastState = ESystemState.values()[ESystemState.values().length - 1];
        final byte lastStateOrd =
                (byte) (lastState.ordinal() - 1); // -1 because VCPU doesn't have UNKNOWN
        cpuCommand.data[1] = (byte) (lastStateOrd + 1);

        // Act
        uut.notify(cpuCommand);
    }

    @Test
    public void correctCpuCommandTest() throws InvalidObjectException {
        // Arrange
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.data = new byte[2];
        cpuCommand.data[0] = 1;
        final ESystemState states[] = ESystemState.values();

        for (int i = 1; i < states.length; i++) { // start from 1 because VCPU doesn't have UNKNOWN
            // Arrange
            final ESystemState state = states[i];
            final byte stateOrd =
                    (byte) (state.ordinal() - 1); // -1 because VCPU doesn't have UNKNOWN
            cpuCommand.data[1] = stateOrd;

            // Act
            uut.notify(cpuCommand);

            // Assert
            verify(mMockSystemStateTransitionBlockProcessor, times(1))
                    .onSystemStateTransitionBlocked(state);
        }
    }
}
