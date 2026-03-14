package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.io.BufferedReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Socket;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"java.lang.*", "java.library.*"})
@PrepareForTest({
        Context.class, AbstractCommand.class, LogUtility.class, RovTcpSocketConnectionThread.class })
public class RovTcpSocketConnectionThreadTest {

    RovTcpSocketConnectionThread mRovTcpSocketConnectionThread;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    IRovEthernet iRovEthernet;

    RovTcpSocketConnectionThread.SocketReadingThread socketReadingThread;


    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mRovTcpSocketConnectionThread.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovTcpSocketConnectionThread, value);
    }


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mRovTcpSocketConnectionThread = new RovTcpSocketConnectionThread(iRovEthernet);
        socketReadingThread = mRovTcpSocketConnectionThread.new SocketReadingThread();
    }

    @Test
    public void openSocket() {
        mRovTcpSocketConnectionThread.openSocket();
    }

/*    @Test
    public void run() {
        mRovTcpSocketConnectionThread.run();
    }*/

    @Test
    public void closeSocket() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mSocket", mock(Socket.class));
//        setPrivateField("mBufferedReader", mock(BufferedReader.class));
        mRovTcpSocketConnectionThread.closeSocket();
    }

    @Test
    public void testRun_SocketReadingThread() throws Exception{
        BufferedReader bufferedReader = mock(BufferedReader.class);
//        setPrivateField("mSocket", bufferedReader);
        socketReadingThread.run();
    }

    @Test
    public void test_saveWhatsNewMessage_if() throws Exception{
        Method method = socketReadingThread.getClass().getDeclaredMethod("saveWhatsNewMessage",String.class, boolean.class);
        method.setAccessible(true);
        method.invoke(socketReadingThread,"",true);
    }


    @Test
    public void test_saveWhatsNewMessage_else() throws Exception{
        setPrivateField("mIRovEthernet", null);

        Method method = socketReadingThread.getClass().getDeclaredMethod("saveWhatsNewMessage",String.class, boolean.class);
        method.setAccessible(true);
        method.invoke(socketReadingThread,"",true);
    }
}