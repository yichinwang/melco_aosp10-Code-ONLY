/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.popupsampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.popupsampleappservice.IPopupSampleAppService;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt")
public class PopupSampleAppManagerTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IPopupSampleAppService mockIPopupSampleAppService;

    @InjectMocks
    private PopupSampleAppManager testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogSerialExt.class);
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
        ReflectionTestUtils.setField(testClass, "sInstance", new PopupSampleAppManager());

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
        IPopupSampleAppService sService = (IPopupSampleAppService) ReflectionTestUtils.getField(testClass, "sService");
        assertThat(sService).isNotNull();
    }

    @Test
    public void popup1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.popup("Test",3,3);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void popup2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIPopupSampleAppService);

        // call tested API
        testClass.popup("Test",3,3);

        // verify test result
        verify(mockIPopupSampleAppService).popup(eq("Test"),eq(3),eq(3));
    }
}
