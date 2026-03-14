/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.cpucomsampleappservice.ICpuComSampleAppService;
import com.mitsubishielectric.ahu.appservice.cpucomsampleappservice.ICpuComSampleAppServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt")
public class CpuComSampleAppManagerTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private ICpuComSampleAppService mockICpuComSampleAppService;

    @Mock
    private ICpuComSampleAppCallback mockICpuComSampleAppCallback;

    @InjectMocks
    private CpuComSampleAppManager testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogSerialExt.class);
    }

    @Test
    public void getInstance1() {
        // sInstance == null
        ReflectionTestUtils.setField(testClass, "sInstance", null);

        // call tested API
        // verify test result
        assertThat(testClass.getInstance()).isNotNull();
    }

    @Test
    public void getInstance2() {
        // sInstance =! null
        ReflectionTestUtils.setField(testClass, "sInstance", new CpuComSampleAppManager());

        // call tested API
        // verify test result
        assertThat(testClass.getInstance()).isNotNull();
    }

    @Test
    public void setBinder1() {
        // iBinder == null
        try {
            // call tested API
            testClass.setBinder(null);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("binder is null.");
        }
    }

    @Test
    public void setBinder2() {
        // iBinder != null
        // call tested API
        testClass.setBinder(mockIBinder);

        // verify test result
        ICpuComSampleAppService sService = (ICpuComSampleAppService) ReflectionTestUtils.getField(testClass, "sService");
        assertThat(sService).isNotNull();
    }

    @Test
    public void getEchoCommand1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.getEchoCommand(10);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void getEchoCommand2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockICpuComSampleAppService);

        // call tested API
        testClass.getEchoCommand(10);

        // verify test result
        verify(mockICpuComSampleAppService).getEchoCommand(10);
    }

    @Test
    public void subscribeCallbackFunc1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.subscribeCallbackFunc(null);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void subscribeCallbackFunc2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockICpuComSampleAppService);

        // call tested API
        testClass.subscribeCallbackFunc(null);

        // verify test result
        verify(mockICpuComSampleAppService).subscribeCallback((ICpuComSampleAppServiceListener) any());
    }

    @Test
    public void notifyEchoCommandData1() throws RemoteException {
        // mCallback == null
        ReflectionTestUtils.setField(testClass, "mCallback", null);
        ICpuComSampleAppServiceListener mListener = (ICpuComSampleAppServiceListener) ReflectionTestUtils.getField(testClass, "mListener");
        byte[] data = new byte[10];

        // call tested API
        mListener.notifyEchoCommandData(data);

        // verify test result
        verify(mockICpuComSampleAppCallback, never()).onObtained(anyString());
    }

    @Test
    public void notifyEchoCommandData2() throws RemoteException {
        // mCallback != null
        ReflectionTestUtils.setField(testClass, "mCallback", mockICpuComSampleAppCallback);
        ICpuComSampleAppServiceListener mListener = (ICpuComSampleAppServiceListener) ReflectionTestUtils.getField(testClass, "mListener");
        byte[] data = new byte[10];

        // call tested API
        mListener.notifyEchoCommandData(data);

        // verify test result
        verify(mockICpuComSampleAppCallback).onObtained(anyString());
    }
}
