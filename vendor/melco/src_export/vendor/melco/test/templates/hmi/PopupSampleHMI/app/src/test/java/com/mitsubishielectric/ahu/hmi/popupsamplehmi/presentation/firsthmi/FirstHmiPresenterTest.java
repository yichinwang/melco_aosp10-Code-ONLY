package com.mitsubishielectric.ahu.hmi.popupsamplehmi.presentation.firsthmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.popupsampleappmanager.PopupSampleAppManager;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        PopupSampleAppManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class FirstHmiPresenterTest {

    @Mock
    private FirstHmiContract.View mockView;

    @Mock
    private PopupSampleAppManager mockPopupSampleAppManager;

    private FirstHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(PopupSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(PopupSampleAppManager.getInstance()).thenReturn(mockPopupSampleAppManager);
        testClass = PowerMockito.spy(new FirstHmiPresenter(mockView));
    }

    @Test
    public void button1Task1() throws RemoteException {
        // call tested API
        testClass.button1Task("Test");
        // verify test result
        verify(mockPopupSampleAppManager).popup(eq("Test"),anyInt(),anyInt());
    }

    @Test
    public void button1Task2() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockPopupSampleAppManager).popup(eq("Test"),anyInt(),anyInt());
        // call tested API
        testClass.button1Task("Test");
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in button1Task()"));
    }
}