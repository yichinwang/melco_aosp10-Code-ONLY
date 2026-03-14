/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikBrowseEnterListener;
import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikSampleAppService;
import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikTuneScrollListener;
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
import org.powermock.reflect.Whitebox;
import org.springframework.test.util.ReflectionTestUtils;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt")
public class EIKSampleAppManagerTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IeikSampleAppService mockIeikSampleAppService;

    @Mock
    private IeikBrowseEnterListener mockIeikBrowseEnterListener;

    @Mock
    private IeikTuneScrollListener mockIeikTuneScrollListener;

    @InjectMocks
    private EIKSampleAppManager testClass;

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
        ReflectionTestUtils.setField(testClass, "sInstance", new EIKSampleAppManager());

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
        ReflectionTestUtils.setField(testClass, "ieikBrowseEnterListener", null);
        ReflectionTestUtils.setField(testClass, "ieikTuneScrollListener", null);

        // iBinder != null
        // call tested API
        testClass.setBinder(mockIBinder);

        // verify test result
        IeikSampleAppService sService = (IeikSampleAppService) ReflectionTestUtils.getField(testClass, "sService");
        assertThat(sService).isNotNull();
    }

    @Test
    public void subscribeKeyListeners1() throws Exception {
        ReflectionTestUtils.setField(testClass, "sService", mockIeikSampleAppService);
        ReflectionTestUtils.setField(testClass, "ieikBrowseEnterListener", mockIeikBrowseEnterListener);
        ReflectionTestUtils.setField(testClass, "ieikTuneScrollListener", mockIeikTuneScrollListener);

        // call tested API
        Whitebox.invokeMethod(testClass, "subscribeKeyListeners");

        // verify test result
        verify(mockIeikSampleAppService).subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);
        verify(mockIeikSampleAppService).subscribeTuneScrollEvents(mockIeikTuneScrollListener);
    }

    @Test
    public void subscribeKeyListeners2() throws Exception {
        doThrow(new RemoteException()).when(mockIeikSampleAppService).subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);
        ReflectionTestUtils.setField(testClass, "sService", mockIeikSampleAppService);
        ReflectionTestUtils.setField(testClass, "ieikBrowseEnterListener", mockIeikBrowseEnterListener);
        ReflectionTestUtils.setField(testClass, "ieikTuneScrollListener", mockIeikTuneScrollListener);

        // call tested API
        Whitebox.invokeMethod(testClass, "subscribeKeyListeners");

        // verify test result
        verify(mockIeikSampleAppService).subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in subscribeKeyListeners()"));
    }

    @Test
    public void subscribeBrowseEnterEvents1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void subscribeBrowseEnterEvents2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIeikSampleAppService);

        // call tested API
        testClass.subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);

        // verify test result
        verify(mockIeikSampleAppService).subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);
    }

    @Test
    public void subscribeTuneScrollEvents1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);

        try {
            // call tested API
            testClass.subscribeTuneScrollEvents(mockIeikTuneScrollListener);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void subscribeTuneScrollEvents2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIeikSampleAppService);

        // call tested API
        testClass.subscribeTuneScrollEvents(mockIeikTuneScrollListener);

        // verify test result
        verify(mockIeikSampleAppService).subscribeTuneScrollEvents(mockIeikTuneScrollListener);
    }
}
