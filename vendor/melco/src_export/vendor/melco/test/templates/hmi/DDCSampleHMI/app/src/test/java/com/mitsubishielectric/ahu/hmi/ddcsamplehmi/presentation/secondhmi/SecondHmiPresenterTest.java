package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi;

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
        SecondHmiPresenter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class SecondHmiPresenterTest {

    private static final String TYPE3_LISTENER="mType3Listener";
    private static final String TYPE4_LISTENER="mType4Listener";

    @Mock
    private DdControlServiceManager mockDdControlServiceManager;

    @Mock
    private IJudgmentListener mockIJudgmentListener;

    @Mock
    private SecondHmiContract.View mockView;

    private SecondHmiPresenter testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(DdControlServiceManager.getInstance()).thenReturn(mockDdControlServiceManager);
        //whenNew(IJudgmentListener.class).withNoArguments().thenReturn(mockIJudgmentListener);
        testClass = PowerMockito.spy(new SecondHmiPresenter(mockView));
    }

    @Test
    public void buttonType1Task1() {
        // call tested API
        testClass.buttonType3Task();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
    }

    @Test
    public void buttonType1Task2() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.buttonType3Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type3, ERestrictionState.RESTRICTED);
    }

    @Test
    public void buttonType1Task3() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType3Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type3,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void buttonType1Task4() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType3Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type4,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void button2Task1() throws RemoteException {
        // call tested API
        testClass.buttonType4Task();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  anyString());
    }

    @Test
    public void buttonType2Task2() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.buttonType4Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }

    @Test
    public void buttonType2Task3() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType4Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type4,ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void buttonType2Task4() throws RemoteException {
        ArgumentCaptor<IJudgmentListener> judgmentListenerArgumentCaptor = ArgumentCaptor.forClass(IJudgmentListener.class);
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.buttonType4Task();
        // verify test result
        verify(mockDdControlServiceManager).subscribe(any(EJudgmentType.class),judgmentListenerArgumentCaptor.capture());
        IJudgmentListener captured1 = judgmentListenerArgumentCaptor.getValue();
        captured1.onStateChanged(EJudgmentType.Type3,ERestrictionState.NOT_RESTRICTED);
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
        Whitebox.setInternalState(testClass, TYPE3_LISTENER, mockIJudgmentListener);
        Whitebox.setInternalState(testClass, TYPE4_LISTENER, mockIJudgmentListener);
        // call tested API
        testClass.unsubscribeTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  anyString());
    }

    @Test
    public void unsubscribeTask3() throws RemoteException {
        // RemoteException
        Whitebox.setInternalState(testClass, TYPE3_LISTENER, mockIJudgmentListener);
        doThrow(new RemoteException()).when(mockDdControlServiceManager).unsubscribe(EJudgmentType.Type3, mockIJudgmentListener);
        // call tested API
        testClass.unsubscribeTask();
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in unsubscribeTask()"));
    }
}