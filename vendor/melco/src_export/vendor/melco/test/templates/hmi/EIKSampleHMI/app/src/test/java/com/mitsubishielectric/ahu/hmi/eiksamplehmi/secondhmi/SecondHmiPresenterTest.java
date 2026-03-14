package com.mitsubishielectric.ahu.hmi.eiksamplehmi.secondhmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikTuneScrollListener;
import com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager.EIKSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        EIKSampleAppManager.class,
        LogdogSerialExt.class,
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class SecondHmiPresenterTest {

    @Mock
    private EIKSampleAppManager mockEikSampleAppManager;

    @Mock
    private SecondHmiContract.View mockView;

    private SecondHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(EIKSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(EIKSampleAppManager.getInstance()).thenReturn(mockEikSampleAppManager);
        testClass = PowerMockito.spy(new SecondHmiPresenter(mockView));
    }

    @Test
    public void registerTuneScrollTask1() {
        // call tested API
        testClass.registerTuneScrollTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
    }

    @Test
    public void registerTuneScrollTask2() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockEikSampleAppManager).subscribeTuneScrollEvents(any(IeikTuneScrollListener.class));
        // call tested API
        testClass.registerTuneScrollTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in registerTuneScrollTask()"));
    }

    @Test
    public void registerTuneScrollTask3() throws RemoteException {
        ArgumentCaptor<IeikTuneScrollListener> onIeikTuneScrollListenerArgumentCaptor = ArgumentCaptor.forClass(IeikTuneScrollListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API7
        testClass.registerTuneScrollTask();
        // verify test result
        verify(mockEikSampleAppManager).subscribeTuneScrollEvents(onIeikTuneScrollListenerArgumentCaptor.capture());
        IeikTuneScrollListener captured1 = onIeikTuneScrollListenerArgumentCaptor.getValue();
        captured1.onTuneScrollPress(10);
        verify(mockView).setTuneScrollValue(10);
    }

    @Test
    public void registerTuneScrollTask4() throws RemoteException {
        ArgumentCaptor<IeikTuneScrollListener> onIeikTuneScrollListenerArgumentCaptor = ArgumentCaptor.forClass(IeikTuneScrollListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API7
        testClass.registerTuneScrollTask();
        // verify test result
        verify(mockEikSampleAppManager).subscribeTuneScrollEvents(onIeikTuneScrollListenerArgumentCaptor.capture());
        IeikTuneScrollListener captured1 = onIeikTuneScrollListenerArgumentCaptor.getValue();
        captured1.onTuneScrollPress(10);
    }
}