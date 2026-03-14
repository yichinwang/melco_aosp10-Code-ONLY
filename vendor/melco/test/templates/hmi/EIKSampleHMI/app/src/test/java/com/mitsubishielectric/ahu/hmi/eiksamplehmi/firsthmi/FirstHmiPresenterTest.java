package com.mitsubishielectric.ahu.hmi.eiksamplehmi.firsthmi;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikBrowseEnterListener;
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
        FirstHmiPresenter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class FirstHmiPresenterTest {

    @Mock
    private EIKSampleAppManager mockEikSampleAppManager;

    @Mock
    private FirstHmiContract.View mockView;

    private FirstHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(EIKSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(EIKSampleAppManager.getInstance()).thenReturn(mockEikSampleAppManager);
        testClass = PowerMockito.spy(new FirstHmiPresenter(mockView));
    }

    @Test
    public void registerBrowseEnterTask1() {
        // call tested API
        testClass.registerBrowseEnterTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
    }

    @Test
    public void registerBrowseEnterTask2() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockEikSampleAppManager).subscribeBrowseEnterEvents(any(IeikBrowseEnterListener.class));
        // call tested API
        testClass.registerBrowseEnterTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), eq("RemoteException in registerBrowseEnterTask()"));
    }

    @Test
    public void registerBrowseEnterTask3() throws RemoteException {
        ArgumentCaptor<IeikBrowseEnterListener> onChannelUpListenerArgumentCaptor = ArgumentCaptor.forClass(IeikBrowseEnterListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API7
        testClass.registerBrowseEnterTask();
        // verify test result
        verify(mockEikSampleAppManager).subscribeBrowseEnterEvents(onChannelUpListenerArgumentCaptor.capture());
        IeikBrowseEnterListener captured1 = onChannelUpListenerArgumentCaptor.getValue();
        captured1.onBrowseEnterPress("Test1");
        verify(mockView).setBrowseEnterAction("Test1");
    }

    @Test
    public void registerBrowseEnterTask4() throws RemoteException {
        ArgumentCaptor<IeikBrowseEnterListener> onChannelUpListenerArgumentCaptor = ArgumentCaptor.forClass(IeikBrowseEnterListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API7
        testClass.registerBrowseEnterTask();
        // verify test result
        verify(mockEikSampleAppManager).subscribeBrowseEnterEvents(onChannelUpListenerArgumentCaptor.capture());
        IeikBrowseEnterListener captured1 = onChannelUpListenerArgumentCaptor.getValue();
        captured1.onBrowseEnterPress("Test1");
        // do nothing
    }

}