package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi;

import android.os.RemoteException;


import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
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
import org.powermock.reflect.Whitebox;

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
        DdControlServiceManager.class,
        LogdogSerialExt.class,
        IJudgmentListener.Stub.class,
        FirstHmiPresenter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class FirstHmiPresenterTest {

    private static final String TYPE1_LISTENER="mType1Listener";
    private static final String TYPE2_LISTENER="mType2Listener";

    @Mock
    private DdControlServiceManager mockDdControlServiceManager;

    @Mock
    private FirstHmiContract.View mockView;

    @Mock
    private IJudgmentListener mockIJudgmentListener;

    private FirstHmiPresenter testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        //PowerMockito.suppress(everythingDeclaredIn(FirstHmiPresenter.class));
        when(DdControlServiceManager.getInstance()).thenReturn(mockDdControlServiceManager);
        //whenNew(IJudgmentListener.class).withNoArguments().thenReturn(mockIJudgmentListener);
        testClass = PowerMockito.spy(new FirstHmiPresenter(mockView));
    }

    @Test
    public void buttonType1Task1() throws RemoteException {
        // call tested API
        testClass.buttonType1Task();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
    }

    @Test
    public void buttonType1Task2() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.buttonType1Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type1,ERestrictionState.RESTRICTED);
    }

    @Test
    public void buttonType1Task3() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType1Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type1,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void buttonType1Task4() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType1Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type2,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void button2Task1() throws RemoteException {
        // call tested API
        testClass.buttonType2Task();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  anyString());
    }

    @Test
    public void button2Task3() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.buttonType2Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type2,ERestrictionState.RESTRICTED);
    }

    @Test
    public void button2Task4() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType2Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type2,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void button2Task5() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType2Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type1,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void unsubscribeTask1() {
        // call tested API
        testClass.unsubscribeTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  anyString());
    }

    @Test
    public void unsubscribeTask2() {
        Whitebox.setInternalState(testClass, TYPE1_LISTENER, mockIJudgmentListener);
        Whitebox.setInternalState(testClass, TYPE2_LISTENER, mockIJudgmentListener);
        // call tested API
        testClass.unsubscribeTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  anyString());
    }

    @Test
    public void unsubscribeTask3() throws RemoteException {
        // RemoteException
        Whitebox.setInternalState(testClass, TYPE1_LISTENER, mockIJudgmentListener);
        doThrow(new RemoteException()).when(mockDdControlServiceManager).unsubscribe(EJudgmentType.Type1, mockIJudgmentListener);
        // call tested API
        testClass.unsubscribeTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in unsubscribeTask()"));
    }
}