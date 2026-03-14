/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.popupsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        PopupManager.class,
        PopupSampleAppService.class,
        SampleServiceConnecter.class,
        LogdogCyclic.class,
        ServiceLog.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class PopupSampleAppServiceTest {

    @Mock
    private Intent mockIntent;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private PopupManager mockPopupManager;

    @Mock
    private SampleServiceConnecter mockSampleServiceConnecter;

    @Mock
    private ServiceLog mockServiceLog;

    private PopupSampleAppService testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        PowerMockito.mockStatic(MLog.class);

        when(PopupManager.getInstance()).thenReturn(mockPopupManager);
        when(PopupManager.getInstance().createIntent()).thenReturn(mockIntent);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        whenNew(SampleServiceConnecter.class).withAnyArguments().thenReturn(mockSampleServiceConnecter);
        whenNew(ServiceLog.class).withAnyArguments().thenReturn(mockServiceLog);

        testClass = new PopupSampleAppService();
    }

    @Test
    public void onCreate() {
        // call tested API
        testClass.onCreate();

        // verify test result
        verify(mockServiceLog).logOnCreate();
        verify(mockSampleServiceConnecter).registerEsmBroadcastReceiver();
    }

    @Test
    public void onDestroy() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockSampleServiceConnecter);

        // call tested API
        testClass.onDestroy();

        // verify test result
        verify(mockServiceLog).logOnDestroy();
        verify(mockSampleServiceConnecter).disconnect();
    }

    @Test
    public void onStartCommand() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockSampleServiceConnecter);

        // call tested API
        int actual = testClass.onStartCommand(mockIntent, 0, 1);

        // verify test result
        verify(mockServiceLog).logOnStartCommand();
        verify(mockSampleServiceConnecter).connectToEsm(mockIntent);
        assertThat(actual).isEqualTo(Service.START_STICKY);
    }

    @Test
    public void onBind() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockSampleServiceConnecter);

        // call tested API
        IPopupSampleAppService.Stub actual = (IPopupSampleAppService.Stub) testClass.onBind(mockIntent);

        // verify test result
        verify(mockServiceLog).logOnBind();
        verify(mockSampleServiceConnecter).connectToEsm(null);
        assertThat(actual).isNotNull();
    }

    @Test
    public void popup() throws RemoteException {
        // buttonNumber == 0
        IPopupSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.popup("Test",3,3);

        // verify test result
        verify(mockPopupManager).show(any(ExtPopupReqInfo.class),any(ExtPopupNotificationListener.class));
    }

    @Test
    public void onChange() throws RemoteException {
        IPopupObserver.Stub mObserver = Whitebox.getInternalState(testClass, "mObserver");

        // call tested API
        mObserver.onChange(null);

        // verify test result
        // do nothing
    }

    @Test
    public void onStateChanged() {
        ExtPopupNotificationListener mListener = Whitebox.getInternalState(testClass, "mListener");

        // call tested API
        mListener.onStateChanged(0,3,3);

        // verify test result
        // do nothing
    }
}
