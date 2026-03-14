package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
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
public class CpuCommSubscriptionTest {

    private CpuCommSubscription mCpuComSubscription;

    @Mock private ICpuComSubscription mCpuComSubscriptionMock;
    @Mock private ICpuComSender mCpuComSenderMock;
    @Mock private CpuCommandAbstractHandler mCommandHandlerMock;
    @Mock private ICpuCommandFactory mCpuCommandFactoryMock;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mCpuComSubscription =
                new CpuCommSubscription(
                        mCommandHandlerMock,
                        mCpuComSubscriptionMock,
                        mCpuComSenderMock,
                        mCpuCommandFactoryMock);
    }

    @Test
    public void sendInteractionRequest() {
        mCpuComSubscription.sendInteractionRequest();
        verify(mCpuCommandFactoryMock, times(1)).createInteractionRequestCommand();
        verify(mCpuComSenderMock, times(1)).sendCommand(any());
    }

    @Test
    public void registerListeners() {
        List<CpuCommand> cpucs = new ArrayList<>();
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        when(mCommandHandlerMock.getSubscriptionList()).thenReturn(cpucs);
        mCpuComSubscription.registerListeners();
        verify(mCpuComSubscriptionMock, times(1))
                .subscribeListenerCommandList(
                        any(List.class), any(CpuCommandAbstractHandler.class));
    }

    @Test
    public void registerCommands() {
        List<CpuCommand> cpucs = new ArrayList<>();
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        when(mCommandHandlerMock.getRequestList()).thenReturn(cpucs);
        mCpuComSubscription.registerCommands();
        verify(mCpuComSenderMock, times(cpucs.size())).sendCommand(any(CpuCommand.class));
    }

    @Test
    public void unregisterCpuCommandCallbacks() {
        List<CpuCommand> cpucs = new ArrayList<>();
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        cpucs.add(new CpuCommand());
        when(mCommandHandlerMock.getSubscriptionList()).thenReturn(cpucs);
        mCpuComSubscription.unregisterCpuCommandCallbacks();
        verify(mCpuComSubscriptionMock, times(cpucs.size()))
                .unsubscribeListener(any(CpuCommand.class), any(CpuCommandAbstractHandler.class));
    }

    @Test
    public void registerErrorListener() {
        mCpuComSubscription.registerErrorListener();
        verify(mCpuComSubscriptionMock, times(1)).subscribeErrorListener();
    }

    @Test
    public void unregisterErrorListener() {
        mCpuComSubscription.unregisterErrorListener();
        verify(mCpuComSubscriptionMock, times(1)).unsubscribeErrorListener();
    }
}
