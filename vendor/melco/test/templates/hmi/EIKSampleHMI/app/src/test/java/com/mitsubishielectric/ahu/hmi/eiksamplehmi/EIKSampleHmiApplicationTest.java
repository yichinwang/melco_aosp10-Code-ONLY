/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        EIKSampleAppManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class EIKSampleHmiApplicationTest {

    @Mock
    private EIKSampleAppManager mockEikSampleAppManager;

    @Mock
    private IBinder mockIBinder;

    private EikSampleHmiApplication testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(EIKSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        when(EIKSampleAppManager.getInstance()).thenReturn(mockEikSampleAppManager);

        testClass = PowerMockito.spy(new EikSampleHmiApplication());
    }

    @Test
    public void onCreate() {
        ArgumentCaptor<ServiceConnection> serviceConnectionCaptor = ArgumentCaptor.forClass(ServiceConnection.class);

        // call tested API
        testClass.onCreate();

        // verify test result
        verify(testClass).bindService((Intent) any(), serviceConnectionCaptor.capture(), anyInt());

        // obtain internal class
        ServiceConnection serviceConnection = serviceConnectionCaptor.getValue();

        // call internal tested API
        serviceConnection.onServiceConnected(ComponentName.unflattenFromString("Test"), mockIBinder);

        // verify test result
        verifyStatic(EIKSampleAppManager.class);
        EIKSampleAppManager.setBinder(mockIBinder);

        // call internal tested API
        serviceConnection.onServiceDisconnected(ComponentName.unflattenFromString("Test"));

        // verify test result
        // do nothing
    }
}