package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommandHandler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.InteractionStatusRequestCommand;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InteractionStatusSubscriberTest {
    private static final int INTERACTION_SUBSCRIPTION_COMMAND = 0x8580;
    private static final int INTERACTION_REQUEST_COMMAND = 0;
    private static final int INTERACTION_STATUS_COMMAND = 0x85;
    private static final int INTERACTION_STATUS_SUBCOMMAND = 0x80;

    @Mock private ICpuComSender mCpuComSenderMock;
    @Mock private ICpuCommandFactory mCpuComFactoryMock;
    @Mock private CpuCommandHandler mCommandHandlerMock;
    @Mock private ICpuNotificationReceiver mReceiverMock1;
    @Mock private ICpuNotificationReceiver mReceiverMock2;

    private List<ICpuNotificationReceiver> mReceivers;
    private InteractionStatusSubscriber mInteractionStatusSubscriber;

    @Before
    public void setUp() {
        mReceivers = new ArrayList<>();
        mReceivers.add(mReceiverMock1);
        mReceivers.add(mReceiverMock2);
        mInteractionStatusSubscriber =
                new InteractionStatusSubscriber(
                        mCpuComSenderMock, mCpuComFactoryMock, mCommandHandlerMock, mReceivers);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        mInteractionStatusSubscriber =
                new InteractionStatusSubscriber(
                        null, mCpuComFactoryMock, mCommandHandlerMock, mReceivers);
    }

    @Test(expected = NullPointerException.class)
    public void commandHandlerIsNull() {
        mInteractionStatusSubscriber =
                new InteractionStatusSubscriber(
                        mCpuComSenderMock, mCpuComFactoryMock, null, mReceivers);
    }

    @Test(expected = NullPointerException.class)
    public void listOfReceiversIsNull() {
        mInteractionStatusSubscriber =
                new InteractionStatusSubscriber(
                        mCpuComSenderMock, mCpuComFactoryMock, mCommandHandlerMock, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listOfReceiversContainsNull() {
        mReceivers.add(null);
        mInteractionStatusSubscriber =
                new InteractionStatusSubscriber(
                        mCpuComSenderMock, mCpuComFactoryMock, mCommandHandlerMock, mReceivers);
    }

    @Test
    public void subscribeInteractionStatusNotification() {
        when(mCpuComFactoryMock.createInteractionRequestCommand())
                .thenReturn(new InteractionStatusRequestCommand());
        mInteractionStatusSubscriber.subscribeInteractionStatusNotification();

        verify(mCommandHandlerMock, times(1))
                .registerReceiver(
                        INTERACTION_SUBSCRIPTION_COMMAND,
                        INTERACTION_REQUEST_COMMAND,
                        mReceiverMock1);
        verify(mCommandHandlerMock, times(1))
                .registerReceiver(
                        INTERACTION_SUBSCRIPTION_COMMAND,
                        INTERACTION_REQUEST_COMMAND,
                        mReceiverMock2);

        CpuCommand interactionStatusCommand = new CpuCommand();
        interactionStatusCommand.cmd = INTERACTION_STATUS_COMMAND;
        interactionStatusCommand.subCmd = INTERACTION_STATUS_SUBCOMMAND;

        verify(mCpuComFactoryMock, times(1)).createInteractionRequestCommand();
        verify(mCpuComSenderMock, times(1)).sendCommand(any(InteractionStatusRequestCommand.class));
    }

    @Test
    public void onAppStart() {
        when(mCpuComFactoryMock.createInteractionRequestCommand())
                .thenReturn(new InteractionStatusRequestCommand());

        mInteractionStatusSubscriber.onAppStart();

        verify(mCommandHandlerMock, times(1))
                .registerReceiver(
                        INTERACTION_SUBSCRIPTION_COMMAND,
                        INTERACTION_REQUEST_COMMAND,
                        mReceiverMock1);
        verify(mCommandHandlerMock, times(1))
                .registerReceiver(
                        INTERACTION_SUBSCRIPTION_COMMAND,
                        INTERACTION_REQUEST_COMMAND,
                        mReceiverMock2);

        CpuCommand interactionStatusCommand = new CpuCommand();
        interactionStatusCommand.cmd = INTERACTION_STATUS_COMMAND;
        interactionStatusCommand.subCmd = INTERACTION_STATUS_SUBCOMMAND;

        verify(mCpuComFactoryMock, times(1)).createInteractionRequestCommand();
        verify(mCpuComSenderMock, times(1)).sendCommand(any(InteractionStatusRequestCommand.class));
    }

    @Test
    public void onAppResume() {
        mInteractionStatusSubscriber.onAppResume();
        verifyZeroInteractions(mCpuComSenderMock);
        verifyZeroInteractions(mCommandHandlerMock);
    }

    @Test
    public void onAppRestart() {
        mInteractionStatusSubscriber.onAppRestart();
        verifyZeroInteractions(mCpuComSenderMock);
        verifyZeroInteractions(mCommandHandlerMock);
    }

    @Test
    public void onAppStop() {
        mInteractionStatusSubscriber.onAppStop();
        verifyZeroInteractions(mCpuComSenderMock);
        verifyZeroInteractions(mCommandHandlerMock);
    }
}
