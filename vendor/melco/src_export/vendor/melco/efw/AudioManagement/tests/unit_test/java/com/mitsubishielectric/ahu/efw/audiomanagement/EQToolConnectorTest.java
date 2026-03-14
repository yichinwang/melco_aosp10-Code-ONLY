package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.os.RemoteException;
import android.os.SystemProperties;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.isA;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EQToolConnector.class, CpuComManager.class, ExtSrvManager.class,
        AudioModeService.class, VehiclePowerServiceManager.class, DLog.class,
        SystemProperties.class,
        ServerSocket.class, Socket.class, DataOutputStream.class, DataInputStream.class,
        InputStream.class, OutputStream.class})
public class EQToolConnectorTest {

    private ICpuComServiceListener.Stub mICpuComServiceListener = null;

    private AudioModeService service = null;

    @Mock
    private DLog mLogMock;

    @Mock
    private CpuComManager mCpuComManager = null;

    @Mock
    private VehiclePowerServiceManager mVehiclePowerServiceManager = null;

    ResponseSynchronousQueue<EqParameterResponse> queue = null;

    @Before
    public void before() throws RemoteException {
        mCpuComManager = mock(CpuComManager.class);
        mVehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        mLogMock = mock(DLog.class);
        mockStatic(CpuComManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        doAnswer((InvocationOnMock invocation) -> {
            mICpuComServiceListener = (ICpuComServiceListener.Stub) invocation.getArguments()[1];
            return null;
        }).when(mCpuComManager).subscribeListCB(anyObject(), notNull(ICpuComServiceListener.class));

        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);

        service = new AudioModeService();
        service.onCreate();
        Whitebox.setInternalState(service, TestConstants.CPU_COM_MANAGER, mCpuComManager);
        try {
            Whitebox.invokeMethod(service, TestConstants.SUBSCRIBE_TO_VCPU_RESPONSES);
        } catch (Exception e) {
            throw new RemoteException();
        }

        queue = new ResponseSynchronousQueue<>(true);
        Whitebox.setInternalState(service, TestConstants.EQ_PARAMETER_RESPONSE_QUEUE, queue);
    }

    /**
     * Inner class for emulation response from V-cpu. This class need for tests of methods, which
     * don't wait (invoke poll()) executing of all threads.
     * <p>
     * How to: Create new instance with argument - number of sendCommandToListener or receiveRequest
     * calls invoke sendCommandToListener or receiveRequest inside doAnswer() invoke waitingEnd
     * after method which calls sendCmd(...)
     */
    private class VcpuResponseEmulation {
        private ExecutorService executor;
        private AtomicInteger numberOfRequests;
        private int timeToWait = 15;

        /**
         * Number of Responses need for correctly shutdown When all response receive to executor
         * shutdown will be invoke
         *
         * @param numberOfRequests number of sendCmd calls
         */
        VcpuResponseEmulation(int numberOfRequests) {
            this.numberOfRequests = new AtomicInteger(numberOfRequests);
            executor = Executors.newSingleThreadExecutor();
        }

        /**
         * Emulation response from V-CPU
         *
         * @param command  Command from V-cpu to M-CPU (response or notification)
         * @param listener Listener which subscribe to V-CPU (3 type of listener for different
         *                 commands: AudioModeService, SourceChangeSequenceProcessor and
         *                 InformationSequenceProcessor listeners)
         */
        void sendCommandToListener(CpuCommand command,
                ICpuComServiceListener.Stub listener) {
            executor.submit(() -> {
                try {
                    Thread.sleep(TestConstants.TIME_TO_SLEEP);
                    listener.onReceiveCmd(command);
                } catch (Exception e) {
                    e.printStackTrace();
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
            });
            if (numberOfRequests.compareAndSet(0, numberOfRequests.decrementAndGet())) {
                executor.shutdown();
            }
        }

        /**
         * Set shutdown waiting time
         *
         * @param time time in seconds
         */
        void setTimeToWait(int time) {
            timeToWait = time;
        }

        /**
         * For processing requests which need no response. That need for pause before test ending
         * (pause in order to wait until all threads are finished)
         */
        void receiveRequest() {
            if (numberOfRequests.compareAndSet(0, numberOfRequests.decrementAndGet())) {
                executor.shutdown();
            }
        }

        /**
         * This is blocking method, waiting for shutdown, which will be called by the executor after
         * the execution of "numberOfResponses" tasks. If numberOfResponse is greater than sendCmd
         * calls - AssertionError is thrown
         */
        void waitingEnd() {
            try {
                if (!executor.awaitTermination(timeToWait, TimeUnit.SECONDS)) {
                    fail("Timeout waiting for Termination. Please check numberOfRequests");
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
                Thread.currentThread().interrupt();
            } finally {
                executor.shutdownNow();
            }
        }

    }

    @Test
    public void MRL_26818_UT_001_test_cleanupConnection() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));

        DataOutputStream os = mock(DataOutputStream.class);
        Socket socket = new Socket();
        DataInputStream is = mock(DataInputStream.class);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET_LOCK,
                new Object());
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET,
                (Object[]) null);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT, (Object[]) null);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_IN, (Object[]) null);

        Whitebox.invokeMethod(eqToolConnector, TestConstants.CLEANUP_CONNECTION);

        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET, socket);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT, os);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_IN, is);

        Whitebox.invokeMethod(eqToolConnector, TestConstants.CLEANUP_CONNECTION);

        assertTrue(socket.isClosed());

        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT));
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_IN));

        doThrow(new IOException()).when(os).close();
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT, os);

        Whitebox.invokeMethod(eqToolConnector, TestConstants.CLEANUP_CONNECTION);
    }

    @Test
    public void MRL_26818_UT_002_test_readFromEqTool() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        InputStream inputStreamMock = mock(InputStream.class);
        DataInputStream is = new DataInputStream(inputStreamMock);
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];

        int ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.READ_FROM_EQ_TOOL, is, data);

        assertEquals(0, ret);

        doThrow(new IOException()).when(inputStreamMock).read(data, 0,
                EQToolConnector.EQ_TOOL_DATA_SIZE);
        ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.READ_FROM_EQ_TOOL, is, data);

        assertEquals(-1, ret);
    }

    @Test(expected = SocketException.class)
    public void MRL_26818_UT_003_test_readFromEqToolSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        InputStream inputStreamMock = mock(InputStream.class);
        DataInputStream is = new DataInputStream(inputStreamMock);
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];

        doThrow(new SocketException()).when(inputStreamMock).read(data, 0,
                EQToolConnector.EQ_TOOL_DATA_SIZE);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.READ_FROM_EQ_TOOL, is, data);
    }

    @Test
    public void MRL_26818_UT_004_test_connectToEqTool() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);

        doReturn(mock(InputStream.class)).when(socketMock).getInputStream();
        doReturn(mock(OutputStream.class)).when(socketMock).getOutputStream();
        doReturn(socketMock).when(serverSocketMock).accept();

        boolean ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.CONNECT_TO_EQ_TOOL,
                serverSocketMock);
        assertEquals(true, ret);

        doThrow(new IOException()).when(serverSocketMock).accept();
        ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.CONNECT_TO_EQ_TOOL,
                serverSocketMock);
        assertEquals(false, ret);
    }

    @Test(expected = SocketException.class)
    public void MRL_26818_UT_005_test_connectToEqToolSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);

        doReturn(mock(InputStream.class)).when(socketMock).getInputStream();
        doReturn(mock(OutputStream.class)).when(socketMock).getOutputStream();
        doReturn(socketMock).when(serverSocketMock).accept();

        doThrow(new SocketException()).when(serverSocketMock).accept();
        Whitebox.invokeMethod(eqToolConnector, TestConstants.CONNECT_TO_EQ_TOOL, serverSocketMock);
    }

    @Test
    public void MRL_26818_UT_006_test_stopEqToolThread() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);

        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET_LOCK,
                new Object());
        Whitebox.invokeMethod(eqToolConnector, TestConstants.STOP_EQ_TOOL_THREAD);

        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET, socketMock);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.STOP_EQ_TOOL_THREAD);
        verify(socketMock, times(1)).close();

        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET, socketMock);
        doThrow(new IOException()).when(socketMock).close();
        Whitebox.invokeMethod(eqToolConnector, TestConstants.STOP_EQ_TOOL_THREAD);
    }


    @Test
    public void MRL_26818_UT_007_test_startEqToolThread() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        Thread threadMock = mock(Thread.class);

        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_THREAD, threadMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING, true);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.START_EQ_TOOL_THREAD);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING, false);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.START_EQ_TOOL_THREAD);
        assertTrue(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING));
        assertNotNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_THREAD));
    }

    @Test
    public void MRL_26818_UT_008_test_writeToEqTool() throws Exception {
        EQToolConnector eqToolConnector = spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];
        DataOutputStream os = mock(DataOutputStream.class);

        doNothing().when(os).write(data);
        boolean ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.WRITE_TO_EQ_TOOL, os,
                data);
        assertTrue(ret);

        doThrow(new IOException()).when(os).write(data);
        ret = Whitebox.invokeMethod(eqToolConnector, TestConstants.WRITE_TO_EQ_TOOL, os, data);
        assertFalse(ret);
    }

    @Test(expected = SocketException.class)
    public void MRL_26818_UT_009_test_writeToEqToolSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];
        DataOutputStream os = mock(DataOutputStream.class);

        doThrow(new SocketException()).when(os).write(data);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.WRITE_TO_EQ_TOOL, os, data);
    }

    @Test
    public void MRL_26818_UT_010_test_sendEqDataToVcpu() throws Exception {
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(1);
        EQToolConnector eqToolConnector = spy(new EQToolConnector(queue));
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];
        Whitebox.setInternalState(eqToolConnector, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.CPU_COM_MANAGER, mCpuComManager);

        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE;
            cpuCommand.data = data;
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(EqParameterRequest.class));
        EqParameterResponse response = Whitebox.invokeMethod(eqToolConnector,
                TestConstants.SEND_EQ_DATA_TO_VCPU, data);
        assertEquals(response.getEqData(), data);
    }

    @Test(expected = SocketException.class)
    public void MRL_26818_UT_011_test_tryConnectToEqToolSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);

        doReturn(mock(InputStream.class)).when(socketMock).getInputStream();
        doReturn(mock(OutputStream.class)).when(socketMock).getOutputStream();
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET_LOCK,
                new Object());

        when(serverSocketMock.accept()).thenThrow(new IOException()).thenReturn(socketMock)
                .thenThrow(new SocketException());
        Whitebox.invokeMethod(eqToolConnector, TestConstants.TRY_CONNECT_TO_EQ_TOOL,
                serverSocketMock);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.TRY_CONNECT_TO_EQ_TOOL,
                serverSocketMock);
    }

    @Test
    public void MRL_26818_UT_012_test_runEqToolThreadServerSocketIOException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));

        whenNew(ServerSocket.class).withArguments(Mockito.anyInt()).thenThrow(new IOException());
        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_SERVER_SOCKET));
    }

    @Test
    public void MRL_26818_UT_013_test_runEqToolThreadAcceptSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);

        whenNew(ServerSocket.class).withArguments(Mockito.anyInt()).thenReturn(serverSocketMock);
        doThrow(new SocketException()).when(serverSocketMock).accept();
        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET));
    }

    @Test
    public void MRL_26818_UT_014_test_runEqToolThreadSocketException() throws Exception {
        EQToolConnector eqToolConnector =
                spy(new EQToolConnector(mock(ResponseSynchronousQueue.class)));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);
        InputStream inputStreamMock = mock(InputStream.class);
        OutputStream outputStreamMock = mock(OutputStream.class);

        whenNew(ServerSocket.class).withArguments(Mockito.anyInt()).thenReturn(serverSocketMock);
        doReturn(socketMock).when(serverSocketMock).accept();
        doReturn(inputStreamMock).when(socketMock).getInputStream();
        doReturn(outputStreamMock).when(socketMock).getOutputStream();

        doThrow(new SocketException()).when(inputStreamMock)
                .read(new byte[EQToolConnector.EQ_TOOL_DATA_SIZE], 0,
                        EQToolConnector.EQ_TOOL_DATA_SIZE);

        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET));
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_IN));
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT));
    }

    @Test
    public void MRL_26818_UT_015_test_runEqToolThread() throws Exception {
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE;
        cpuCommand.data = data;
        ResponseSynchronousQueue<EqParameterResponse> queueMock =
                mock(ResponseSynchronousQueue.class);
        when(queueMock.poll(anyInt(), any(TimeUnit.class))).thenReturn(null)
                .thenReturn(new EqParameterResponse(cpuCommand));

        EQToolConnector eqToolConnector = spy(new EQToolConnector(queueMock));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);
        DataOutputStream dataOutputStreamMock = mock(DataOutputStream.class);
        DataInputStream dataInputStreamMock = mock(DataInputStream.class);

        Whitebox.setInternalState(eqToolConnector, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.CPU_COM_MANAGER, mCpuComManager);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_SERVER_SOCKET,
                serverSocketMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING, true);
        whenNew(DataInputStream.class).withArguments(anyObject()).thenReturn(
                dataInputStreamMock);
        whenNew(DataOutputStream.class).withArguments(anyObject()).thenReturn(
                dataOutputStreamMock);
        doReturn(socketMock).when(serverSocketMock).accept();
        when(dataInputStreamMock.read(data, 0, EQToolConnector.EQ_TOOL_DATA_SIZE))
                .thenThrow(new IOException())
                .thenReturn(EQToolConnector.EQ_TOOL_DATA_SIZE);
        doThrow(new IOException()).doThrow(new SocketException()).when(dataOutputStreamMock).write(data);

        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
    }

    @Test
    public void MRL_26818_UT_016_test_runEqToolThread() throws Exception {
        EQToolConnector eqToolConnector = spy(new EQToolConnector(queue));
        ServerSocket serverSocketMock = mock(ServerSocket.class);
        Socket socketMock = mock(Socket.class);
        DataOutputStream dataOutputStreamMock = mock(DataOutputStream.class);
        DataInputStream dataInputStreamMock = mock(DataInputStream.class);
        VcpuResponseEmulation vcpuResponse = new VcpuResponseEmulation(3);
        byte[] data = new byte[EQToolConnector.EQ_TOOL_DATA_SIZE];

        Whitebox.setInternalState(eqToolConnector, TestConstants.M_DLOG, mLogMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.CPU_COM_MANAGER, mCpuComManager);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_SERVER_SOCKET,
                serverSocketMock);
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING, true);
        whenNew(DataInputStream.class).withArguments(anyObject()).thenReturn(
                dataInputStreamMock);
        whenNew(DataOutputStream.class).withArguments(anyObject()).thenReturn(
                dataOutputStreamMock);
        doReturn(socketMock).when(serverSocketMock).accept();
        when(dataInputStreamMock.read(data, 0, EQToolConnector.EQ_TOOL_DATA_SIZE))
                .thenReturn(EQToolConnector.EQ_TOOL_DATA_SIZE - 1)
                .thenReturn(EQToolConnector.EQ_TOOL_DATA_SIZE);
        doNothing().doThrow(new SocketException()).when(dataOutputStreamMock).write(data);

        PowerMockito.doAnswer((InvocationOnMock invocation) -> {
            EqParameterRequest request = (EqParameterRequest) invocation.getArguments()[0];
            assertEquals(EQToolConnector.EQ_TOOL_DATA_SIZE, request.data.length);
            CpuCommand cpuCommand = new CpuCommand();
            cpuCommand.cmd = VCpuCommands.CMD_AUDIO;
            cpuCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE;
            cpuCommand.data = data;
            vcpuResponse.sendCommandToListener(cpuCommand, mICpuComServiceListener);
            return null;
        }).when(mCpuComManager).sendCmd(isA(EqParameterRequest.class));

        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_CLIENT_SOCKET));
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_OUT));
        assertNull(Whitebox.getInternalState(eqToolConnector, TestConstants.EQ_TOOL_DATA_IN));
        Whitebox.setInternalState(eqToolConnector, TestConstants.EQ_TOOL_IS_RUNNING, false);
        Whitebox.invokeMethod(eqToolConnector, TestConstants.RUN_EQ_TOOL_THREAD);
    }

    @Test
    public void MRL_26818_UT_016_test_canRun() throws Exception {
        EQToolConnector eqToolConnector = spy(new EQToolConnector(queue));

        mockStatic(SystemProperties.class);

        when(SystemProperties.get(TestConstants.EQTOOL_ENABLED_PROPERTY)).thenReturn("");
        when(SystemProperties.get(TestConstants.BUILD_TYPE_PROPERTY)).thenReturn("userdebug");
        assertFalse(Whitebox.invokeMethod(eqToolConnector, TestConstants.CAN_RUN));

        when(SystemProperties.get(TestConstants.EQTOOL_ENABLED_PROPERTY)).thenReturn("1");
        when(SystemProperties.get(TestConstants.BUILD_TYPE_PROPERTY)).thenReturn("userdebug");
        assertTrue(Whitebox.invokeMethod(eqToolConnector, TestConstants.CAN_RUN));
    }
}
