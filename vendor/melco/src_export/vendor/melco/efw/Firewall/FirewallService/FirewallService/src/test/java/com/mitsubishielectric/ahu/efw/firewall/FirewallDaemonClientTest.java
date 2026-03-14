/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.firewall;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.net.LocalSocket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FirewallLogMsg.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.FirewallLogMsg"})
public class FirewallDaemonClientTest {
    @Mock private LocalSocket mSocket;
    @Mock private final OutputStream mOutStreamMock = mock(OutputStream.class);

    private static final String EXEC_OK = "OK";
    private static final String EXEC_FAIL = "FAIL";
    private static final String EXEC_UNKNOWN = "EXEC_UNKNOWN";
    private static final int BUF_SIZE = 4096;
    private InputStreamStub mInStreamMock;
    FirewallDaemonClient firewallDaemonClient;

    @Before
    public void init() {
        suppress(everythingDeclaredIn(FirewallLogMsg.class));
        mInStreamMock = spy(new InputStreamStub());
        mSocket = mock(LocalSocket.class);
    }

    @Test
    public void cleanUpNormalFLow() throws Exception {
        String[] commands = new String[1];
        commands[0] = "test";

        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);

        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        mInStreamMock.setRetOk();
        assertTrue(firewallDaemonClient.execCommands(commands));
        firewallDaemonClient.cleanUp();
        verify(mInStreamMock, times(1)).close();
        verify(mOutStreamMock, times(1)).close();
        verify(mSocket, times(1)).close();
    }

    @Test
    public void cleanUpErrorFlow() throws Exception {
        String[] commands = new String[1];
        commands[0] = "";
        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);

        mInStreamMock.setRetNothing();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        assertFalse(firewallDaemonClient.execCommands(commands));
        firewallDaemonClient.cleanUp();
        verify(mInStreamMock, times(1)).close();
        verify(mOutStreamMock, times(1)).close();
        verify(mSocket, times(1)).close();
    }

    @Test
    public void execCommandsErrorFlowExecFail() throws Exception {
        String[] commands = new String[1];
        commands[0] = "test";

        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);

        mInStreamMock.setRetFail();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        assertFalse(firewallDaemonClient.execCommands(commands));
    }

    @Test
    public void execCommandsErrorFlowExecUnknown() throws Exception {
        String[] commands = new String[1];
        commands[0] = "test";

        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);
        byte[] buf = new byte[BUF_SIZE];
        int length = EXEC_UNKNOWN.length();
        when(mInStreamMock.read(buf, 0, BUF_SIZE)).thenReturn(length);

        mInStreamMock.setRetUnknown();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        assertFalse(firewallDaemonClient.execCommands(commands));
    }

    @Test
    public void execCommandsErrorFlowStringZero() throws Exception {
        String[] commands = new String[0];

        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);
        firewallDaemonClient = new FirewallDaemonClient(mSocket);

        assertTrue(firewallDaemonClient.execCommands(commands));
    }

    @Test
    public void daemonClientErrorFlowSocketCreateException() throws IOException {
        when(mSocket.getInputStream()).thenThrow(IOException.class);
        firewallDaemonClient = new FirewallDaemonClient(mSocket);

        verify(mSocket, times(1)).getInputStream();
        verify(mSocket, times(0)).getOutputStream();
    }

    @Test
    public void cleanUpErrorFlowClosingOutStreamException() throws Exception {
        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);
        doThrow(IOException.class).when(mOutStreamMock).close();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        firewallDaemonClient.cleanUp();

        verify(mOutStreamMock, times(1)).close();
    }

    @Test
    public void cleanUpErrorFlowClosingInStreamException() throws Exception {
        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);
        doThrow(IOException.class).when(mInStreamMock).close();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        firewallDaemonClient.cleanUp();

        verify(mInStreamMock, times(1)).close();
    }

    @Test
    public void cleanUpErrorFlowClosingSocketException() throws Exception {
        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);
        doThrow(IOException.class).when(mSocket).close();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        firewallDaemonClient.cleanUp();

        verify(mSocket, times(1)).close();
    }

    @Test
    public void cleanUpErrorFlowWriteSocketException() throws Exception {
        String[] commands = new String[1];
        commands[0] = "test";

        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(mOutStreamMock);

        mInStreamMock.setRetException();
        firewallDaemonClient = new FirewallDaemonClient(mSocket);

        assertFalse(firewallDaemonClient.execCommands(commands));
    }

    @Test
    public void outStreamNull() throws Exception {
        when(mSocket.getInputStream()).thenReturn(mInStreamMock);
        when(mSocket.getOutputStream()).thenReturn(null);

        firewallDaemonClient = new FirewallDaemonClient(mSocket);
        firewallDaemonClient.cleanUp();

        verify(mInStreamMock, times(0)).close();
        verify(mOutStreamMock, times(0)).close();
        verify(mSocket, times(0)).close();
    }

    static class InputStreamStub extends InputStream {

        static final int RET_OK = 0;
        static final int RET_FAIL = 1;
        static final int RET_UNKNOWN = 2;
        static final int RET_NOTHING = 3;
        static final int RET_EXCEPTION = 4;

        int mRetType = RET_FAIL;

        @Override
        public int read() throws IOException {
            return 0;
        }

        @Override
        public int read(byte b[], int off, int len) throws IOException {
            int result = 0;
            if (mRetType == RET_OK) {
                result = EXEC_OK.length();
                System.arraycopy(EXEC_OK.getBytes(), 0, b, 0, result);
            } else if (mRetType == RET_FAIL) {
                result = EXEC_FAIL.length();
                System.arraycopy(EXEC_FAIL.getBytes(), 0, b, 0, result);
            } else if (mRetType == RET_UNKNOWN) {
                result = EXEC_UNKNOWN.length();
                System.arraycopy(EXEC_UNKNOWN.getBytes(), 0, b, 0, result);
            } else if (mRetType == RET_EXCEPTION) {
                throw (new IOException());
            }

            return result;
        }

        public void setRetOk() {
            mRetType = RET_OK;
        }

        public void setRetFail() {
            mRetType = RET_FAIL;
        }

        public void setRetNothing() {
            mRetType = RET_NOTHING;
        }

        public void setRetUnknown() {
            mRetType = RET_UNKNOWN;
        }

        public void setRetException() {
            mRetType = RET_EXCEPTION;
        }
    }
}
