package com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager.VCSampleAppManager;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VCSampleAppManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class HmiPresenterTest {

     private static final String CONFIG_VALUE                = "Config_value";
     private static final int ERROR_OK                       = 0;
     private static final int ERROR_RET                      = -1;

    @Mock
    private VCSampleAppManager mockVCSampleAppManager;

    @Mock
    private HmiContract.View mockView;

    @Mock
    private Bundle mockBundle;

    private HmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(VCSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        when(VCSampleAppManager.getInstance()).thenReturn(mockVCSampleAppManager);

        testClass = PowerMockito.spy(new HmiPresenter(mockView));
    }

    @Test
    public void readConfig1() throws RemoteException {
        when(mockView.isActive()).thenReturn(true);
        when(mockBundle.get(CONFIG_VALUE)).thenReturn(null);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockVCSampleAppManager).getVehicleConfig("TEST", 0, mockBundle);
        verify(mockView).setConfigResultTextView(ERROR_RET);
    }

    @Test
    public void readConfig2() throws RemoteException {
        // call tested API
        when(mockView.isActive()).thenReturn(false);
        when(mockBundle.get(CONFIG_VALUE)).thenReturn(null);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockView, never()).setConfigResultTextView(ERROR_RET);
    }

    @Test
    public void readConfig3() throws RemoteException {
        byte[] data = {0x31,0x32};
        when(mockView.isActive()).thenReturn(true);
        when(mockBundle.get(CONFIG_VALUE)).thenReturn(data);
        when(mockVCSampleAppManager.getVehicleConfig(CONFIG_VALUE, 0, mockBundle)).thenReturn(ERROR_OK);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockView).setConfigValueEditText("12");
        verify(mockView).setConfigResultTextView(ERROR_OK);
    }

    @Test
    public void readConfig4() throws RemoteException {
        // call tested API
        when(mockView.isActive()).thenReturn(true);
        when(mockBundle.get(CONFIG_VALUE)).thenReturn("STRING");
        when(mockVCSampleAppManager.getVehicleConfig("TEST", 0, mockBundle)).thenReturn(ERROR_RET);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockView).setConfigResultTextView(ERROR_RET);
    }

    @Test
    public void readConfig5() throws RemoteException {
        // call tested API
        when(mockView.isActive()).thenReturn(false);
        when(mockBundle.get(CONFIG_VALUE)).thenReturn("STRING");
        when(mockVCSampleAppManager.getVehicleConfig("TEST", 0, mockBundle)).thenReturn(ERROR_RET);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockView, never()).setConfigResultTextView(ERROR_RET);
    }

    @Test
    public void readConfig6() throws RemoteException {
        // RemoteException
        doThrow(new RemoteException()).when(mockVCSampleAppManager).getVehicleConfig("TEST", 0, mockBundle);

        // call tested API
        testClass.readConfig("TEST", 0, mockBundle);

        // verify test result
        verify(mockView, never()).setConfigResultTextView(anyInt());
    }
}
