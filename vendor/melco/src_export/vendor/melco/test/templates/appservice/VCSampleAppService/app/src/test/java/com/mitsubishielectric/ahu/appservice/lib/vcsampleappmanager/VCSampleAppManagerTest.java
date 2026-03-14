/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vcsampleappservice.IVCSampleAppService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt")
public class VCSampleAppManagerTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IVCSampleAppService mockIVCSampleAppService;

    @InjectMocks
    private VCSampleAppManager testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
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
        ReflectionTestUtils.setField(testClass, "sInstance", new VCSampleAppManager());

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
        IVCSampleAppService sService = (IVCSampleAppService) ReflectionTestUtils.getField(testClass, "sService");
        assertThat(sService).isNotNull();
    }

    @Test
    public void getVehicleConfig1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.getVehicleConfig("TEST", /* BYTE */ 1, new Bundle() );
        } catch (RemoteException ex) {
            // verify test result
            assertThat(ex.getMessage()).isNull();
        }
    }

    @Test
    public void getVehicleConfig2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIVCSampleAppService);

        Bundle obj = new Bundle();
        // call tested API
        testClass.getVehicleConfig("TEST", /* BYTE */1, obj );

        // verify test result
        verify(mockIVCSampleAppService).getVehicleConfig("TEST", /* BYTE */ 1, obj );
    }
}
