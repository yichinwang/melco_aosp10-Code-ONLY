/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.cpucomsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        CpuComManager.class,
        CpuComSampleAppService.class,
        CpuComSampleServiceConnecter.class,
        LogdogCyclic.class,
        ServiceLog.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class CpuComSampleAppServiceTest {

    @Mock
    private CpuComManager mockCpuComManager;

    @Mock
    private CpuComSampleServiceConnecter mockCpuComSampleServiceConnecter;

    @Mock
    private Intent mockIntent;

    @Mock
    private ICpuComSampleAppServiceListener mockICpuComSampleAppServiceListener;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private ServiceLog mockServiceLog;

    private CpuComSampleAppService testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        PowerMockito.mockStatic(MLog.class);

        when(CpuComManager.getInstance()).thenReturn(mockCpuComManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        whenNew(CpuComSampleServiceConnecter.class).withAnyArguments().thenReturn(mockCpuComSampleServiceConnecter);
        whenNew(ServiceLog.class).withAnyArguments().thenReturn(mockServiceLog);

        testClass = new CpuComSampleAppService();
    }

    @Test
    public void onCreate() {
        // call tested API
        testClass.onCreate();

        // verify test result
        verify(mockServiceLog).logOnCreate();
        verify(mockCpuComSampleServiceConnecter).setICpuComServiceErrorListener((ICpuComServiceErrorListener) any());
        verify(mockCpuComSampleServiceConnecter).registerEsmBroadcastReceiver();
    }

    @Test
    public void onDestroy() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockCpuComSampleServiceConnecter);

        // call tested API
        testClass.onDestroy();

        // verify test result
        verify(mockServiceLog).logOnDestroy();
        verify(mockCpuComSampleServiceConnecter).disconnect();
    }

    @Test
    public void onStartCommand() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockCpuComSampleServiceConnecter);

        // call tested API
        int actual = testClass.onStartCommand(mockIntent, 0, 1);

        // verify test result
        verify(mockServiceLog).logOnStartCommand();
        verify(mockCpuComSampleServiceConnecter).connectToEsm(mockIntent);
        assertThat(actual).isEqualTo(Service.START_STICKY);
    }

    @Test
    public void onBind() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockCpuComSampleServiceConnecter);

        // call tested API
        ICpuComSampleAppService.Stub actual = (ICpuComSampleAppService.Stub) testClass.onBind(mockIntent);

        // verify test result
        verify(mockServiceLog).logOnBind();
        verify(mockCpuComSampleServiceConnecter).connectToEsm(null);
        assertThat(actual).isNotNull();
    }

    @Test
    public void getEchoCommand1() throws RemoteException {
        // buttonNumber == 0
        ICpuComSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getEchoCommand(0);

        // verify test result
        verify(mockCpuComManager).sendCmd((CpuCommand) any());
    }

    @Test
    public void getEchoCommand2() throws RemoteException {
        // buttonNumber == 1
        ICpuComSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getEchoCommand(1);

        // verify test result
        verify(mockCpuComManager).sendCmd((CpuCommand) any());
    }

    @Test
    public void subscribeCallback() throws RemoteException {
        ICpuComSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.subscribeCallback(mockICpuComSampleAppServiceListener);

        // verify test result
        ICpuComSampleAppServiceListener mListener = Whitebox.getInternalState(testClass, "mListener");
        assertThat(mListener).isEqualTo(mockICpuComSampleAppServiceListener);
    }

    @Test
    public void onError() throws RemoteException {
        ICpuComServiceErrorListener mCpuComServiceErrorListener = Whitebox.getInternalState(testClass, "mCpuComServiceErrorListener");

        // call tested API
        mCpuComServiceErrorListener.onError(0, new CpuCommand());

        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
    }

    @Test
    public void onReceiveCmd1() throws RemoteException {
        //mListener == null
        Whitebox.setInternalState(testClass, "mListener", (Object[]) null);
        ICpuComServiceListener mCpuComServiceListener = Whitebox.getInternalState(testClass, "mCpuComServiceListener");

        // For Echo command
        int ECHO_CMD            = 0xFD;
        int ECHO_REQUEST_SUBCMD = 0x00;
        int ECHO_DATA_TEST_SIZE = 5;
        CpuCommand sendCommand = new CpuCommand();
        sendCommand.cmd = ECHO_CMD;
        sendCommand.subCmd = ECHO_REQUEST_SUBCMD;
        sendCommand.data = new byte[ECHO_DATA_TEST_SIZE];

        // call tested API
        mCpuComServiceListener.onReceiveCmd(sendCommand);

        // verify test result
        verify(mockICpuComSampleAppServiceListener, never()).notifyEchoCommandData((byte[]) any());
    }

    @Test
    public void onReceiveCmd2() throws RemoteException {
        //mListener != null
        Whitebox.setInternalState(testClass, "mListener", mockICpuComSampleAppServiceListener);
        ICpuComServiceListener mCpuComServiceListener = Whitebox.getInternalState(testClass, "mCpuComServiceListener");

        // For Echo command
        int ECHO_CMD            = 0xFD;
        int ECHO_REQUEST_SUBCMD = 0x00;
        int ECHO_DATA_TEST_SIZE = 5;
        CpuCommand sendCommand = new CpuCommand();
        sendCommand.cmd = ECHO_CMD;
        sendCommand.subCmd = ECHO_REQUEST_SUBCMD;
        sendCommand.data = new byte[ECHO_DATA_TEST_SIZE];

        // call tested API
        mCpuComServiceListener.onReceiveCmd(sendCommand);

        // verify test result
        verify(mockICpuComSampleAppServiceListener).notifyEchoCommandData((byte[]) any());
    }
}
