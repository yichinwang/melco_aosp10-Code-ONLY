package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.presentation.firsthmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.CpuComSampleAppManager;
import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.ICpuComSampleAppCallback;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        CpuComSampleAppManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class FirstHmiPresenterTest {

    @Mock
    private CpuComSampleAppManager mockCpuComSampleAppManager;

    @Mock
    private FirstHmiContract.View mockView;

    private FirstHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(CpuComSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        when(CpuComSampleAppManager.getInstance()).thenReturn(mockCpuComSampleAppManager);

        testClass = PowerMockito.spy(new FirstHmiPresenter(mockView));
    }

    @Test
    public void button1Task1() throws RemoteException {
        // call tested API
        testClass.button1Task();

        // verify test result
        verify(mockCpuComSampleAppManager).getEchoCommand(1);
    }

    @Test
    public void button1Task2() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockCpuComSampleAppManager).getEchoCommand(anyInt());

        // call tested API
        testClass.button1Task();

        // verify test result
        verify(mockCpuComSampleAppManager).getEchoCommand(1);
    }

    @Test
    public void button2Task1() throws RemoteException {
        // call tested API
        testClass.button2Task();

        // verify test result
        verify(mockCpuComSampleAppManager).getEchoCommand(2);
    }

    @Test
    public void button2Task2() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockCpuComSampleAppManager).getEchoCommand(anyInt());

        // call tested API
        testClass.button2Task();

        // verify test result
        verify(mockCpuComSampleAppManager).getEchoCommand(2);
    }

    @Test
    public void onObtained1() {
        // isActive() returns true
        doReturn(true).when(mockView).isActive();
        ICpuComSampleAppCallback mCallback = Whitebox.getInternalState(testClass, "mCallback");

        // call tested API
        mCallback.onObtained("Test");

        // verify test result
        verify(mockView).showTextView1(anyString());
    }

    @Test
    public void onObtained2() {
        // isActive() returns false
        doReturn(false).when(mockView).isActive();
        ICpuComSampleAppCallback mCallback = Whitebox.getInternalState(testClass, "mCallback");

        // call tested API
        mCallback.onObtained("Test");

        // verify test result
        verify(mockView, never()).showTextView1(anyString());
    }
}