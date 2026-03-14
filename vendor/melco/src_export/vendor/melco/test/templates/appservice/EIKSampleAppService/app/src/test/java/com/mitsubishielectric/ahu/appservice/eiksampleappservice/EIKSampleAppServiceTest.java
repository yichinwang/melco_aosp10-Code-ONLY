/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.eiksampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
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
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.BROWSE_ENTER;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.TUNE_SCROLL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        ExternalInputKeyManager.class,
        EIKSampleAppService.class,
        EIKSampleServiceConnecter.class,
        LogdogCyclic.class,
        ServiceLog.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class EIKSampleAppServiceTest {

    @Mock
    private EIKSampleServiceConnecter mockSampleServiceConnecter;

    @Mock
    private ExternalInputKeyManager mockExternalInputKeyManager;

    @Mock
    private IeikBrowseEnterListener mockIeikBrowseEnterListener;

    @Mock
    private IeikTuneScrollListener mockIeikTuneScrollListener;

    @Mock
    private Intent mockIntent;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private ServiceLog mockServiceLog;

    private EIKSampleAppService testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        PowerMockito.mockStatic(MLog.class);

        when(ExternalInputKeyManager.getInstance()).thenReturn(mockExternalInputKeyManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        whenNew(EIKSampleServiceConnecter.class).withAnyArguments().thenReturn(mockSampleServiceConnecter);
        whenNew(ServiceLog.class).withAnyArguments().thenReturn(mockServiceLog);

        testClass = new EIKSampleAppService();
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
        IeikSampleAppService.Stub actual = (IeikSampleAppService.Stub) testClass.onBind(mockIntent);

        // verify test result
        verify(mockServiceLog).logOnBind();
        verify(mockSampleServiceConnecter).connectToEsm(null);
        assertThat(actual).isNotNull();
    }

    @Test
    public void subscribeChannelUpEvents() throws RemoteException {
        IeikSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.subscribeBrowseEnterEvents(mockIeikBrowseEnterListener);

        // verify test result
        verify(mockExternalInputKeyManager).subscribeKeyPress(any(KeyPriorityPair.class), any(IExternalInputKeyServiceListener.class));
    }

    @Test
    public void subscribeSourceUpEvents() throws RemoteException {
        IeikSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.subscribeTuneScrollEvents(mockIeikTuneScrollListener);

        // verify test result
        verify(mockExternalInputKeyManager).subscribeKeyPress(any(KeyPriorityPair.class), any(IExternalInputKeyServiceListener.class));
    }

    @Test
    public void onKeyLongPressCB() throws RemoteException {
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyLongPressCB(1);

        // verify test result
        // do nothing
    }

    @Test
    public void onKeyShortPressCB() throws RemoteException {
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyShortPressCB(1);

        // verify test result
        // do nothing
    }

    @Test
    public void onKeyCB1() throws RemoteException {
        Whitebox.setInternalState(testClass, "mBrowseEnterListener", mockIeikBrowseEnterListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER, EKeyAction.LONG_PRESS,0);

        // verify test result
        verify(mockIeikBrowseEnterListener).onBrowseEnterPress(anyString());
    }

    @Test
    public void onKeyCB2() throws RemoteException {
        Whitebox.setInternalState(testClass, "mBrowseEnterListener", mockIeikBrowseEnterListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER, EKeyAction.PRESS,0);

        // verify test result
        verify(mockIeikBrowseEnterListener).onBrowseEnterPress(anyString());
    }

    @Test
    public void onKeyCB3() throws RemoteException {
        Whitebox.setInternalState(testClass, "mBrowseEnterListener", mockIeikBrowseEnterListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER, EKeyAction.RELEASE,0);

        // verify test result
        verify(mockIeikBrowseEnterListener).onBrowseEnterPress(anyString());
    }

    @Test
    public void onKeyCB4() throws RemoteException {
        Whitebox.setInternalState(testClass, "mBrowseEnterListener", mockIeikBrowseEnterListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER, EKeyAction.SHORT_PRESS,0);

        // verify test result
        verify(mockIeikBrowseEnterListener).onBrowseEnterPress(anyString());
    }

    @Test
    public void onKeyCB5() throws RemoteException {
        Whitebox.setInternalState(testClass, "mBrowseEnterListener", mockIeikBrowseEnterListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER,200,0);

        // verify test result
        verify(mockIeikBrowseEnterListener).onBrowseEnterPress(anyString());
    }

    @Test
    public void onKeyCB6() throws RemoteException {
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(BROWSE_ENTER,200,0);

        // verify test result
        // do nothing
    }

    @Test
    public void onKeyCB7() throws RemoteException {
        Whitebox.setInternalState(testClass, "mTuneScrollListener", mockIeikTuneScrollListener);
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(TUNE_SCROLL,200,0);

        // verify test result
        verify(mockIeikTuneScrollListener).onTuneScrollPress(anyInt());
    }

    @Test
    public void onKeyCB8() throws RemoteException {
        IExternalInputKeyServiceListener.Stub mObserver = Whitebox.getInternalState(testClass, "mExternalInputKeyServiceListener");

        // call tested API
        mObserver.onKeyCB(TUNE_SCROLL,200,0);

        // verify test result
        // do nothing
    }
}
