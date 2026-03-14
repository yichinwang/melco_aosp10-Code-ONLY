package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.DatagramSocket;
import java.net.SocketException;


@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"java.lang.*", "java.library.*"})
@PrepareForTest({Context.class, AbstractCommand.class, LogUtility.class, RovUdpSocketConnectionThread.class })
public class RovUdpSocketConnectionThreadTest {

    RovUdpSocketConnectionThread mRovUdpSocketConnectionThread;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    IRovEthernet iRovEthernet;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mRovUdpSocketConnectionThread.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovUdpSocketConnectionThread, value);
    }


    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        MockitoAnnotations.initMocks(this);
        mRovUdpSocketConnectionThread = new RovUdpSocketConnectionThread(iRovEthernet);
    }

    @Test
    public void openSocket() {
        mRovUdpSocketConnectionThread.openSocket();
    }

    @Test
    public void closeSocket_if() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mUdpDatagramSocket", mock(DatagramSocket.class));
        mRovUdpSocketConnectionThread.closeSocket();
    }

    @Test
    public void closeSocket_else() throws Exception {
        mRovUdpSocketConnectionThread.closeSocket();
    }

//    @Test
//    public void run1() throws Exception {
//        DatagramSocket mUdpDatagramSocket = mock(DatagramSocket.class);
//        setPrivateField("mUdpDatagramSocket", mUdpDatagramSocket);
//        mRovUdpSocketConnectionThread.run();
//        doThrow(IOException.class).when(mUdpDatagramSocket).receive(any());
//        mRovUdpSocketConnectionThread.run();
//    }

}