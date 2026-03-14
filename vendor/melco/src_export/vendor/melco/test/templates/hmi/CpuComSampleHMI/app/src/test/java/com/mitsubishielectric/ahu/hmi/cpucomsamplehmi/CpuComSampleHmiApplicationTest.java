/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.CpuComSampleAppManager;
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
        CpuComSampleAppManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class CpuComSampleHmiApplicationTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private CpuComSampleAppManager mockCpuComSampleAppManager;

    private CpuComSampleHmiApplication testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(CpuComSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        when(CpuComSampleAppManager.getInstance()).thenReturn(mockCpuComSampleAppManager);

        testClass = PowerMockito.spy(new CpuComSampleHmiApplication());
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
        verifyStatic(CpuComSampleAppManager.class);
        CpuComSampleAppManager.setBinder(mockIBinder);

        // call internal tested API
        serviceConnection.onServiceDisconnected(ComponentName.unflattenFromString("Test"));

        // verify test result
        // do nothing
    }
}