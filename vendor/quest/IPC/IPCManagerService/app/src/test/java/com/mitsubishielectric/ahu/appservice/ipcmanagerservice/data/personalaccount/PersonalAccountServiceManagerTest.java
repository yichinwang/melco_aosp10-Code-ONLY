package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ PersonalAccountServiceManager.class, ComponentName.class, Intent.class})
public class PersonalAccountServiceManagerTest {


    @InjectMocks
    PersonalAccountServiceManager mPersonalAccountServiceManager;

    @Mock
    ComponentName mComponentName;

    @Mock
    IBinder mIBinder;

    @Mock
    Context mContext;

    @Mock
    Intent mIntent;

    @Mock
    LogUtility mLogUtility;

    @Mock
    IPersonalAccountListenerService mIPersonalAccountListenerService;

    @Mock
    IPersonalAccountUtilInterface mPersonalAccUtilServiceInterface;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mContext", mContext);
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mPersonalAccUtilServiceInterface", mPersonalAccUtilServiceInterface);
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mIPersonalAccountListenerService", mIPersonalAccountListenerService);
        PowerMockito.when(mContext.getApplicationContext()).thenReturn(mContext);
    }

    @Test
    public  void test_getInstance(){
        mPersonalAccountServiceManager.getInstance();
    }

    @Test
    public void test_bindService(){
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mIPersonalAccountListenerService", (Object[]) null);
        mPersonalAccountServiceManager.bindService(mContext);
    }

    @Test
    public void test_bindService_personalService(){
        mPersonalAccountServiceManager.bindService(mContext);
    }

    @Test
    public void test_getPersonalAccData() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mPersonalAccUtilServiceInterface).getPersonalAccountDataValues();
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mLoggerInstance", mLogUtility);
        mPersonalAccountServiceManager.getPersonalAccData();
    }

    @Test
    public void test_getPersonalAccData_null()  {
        Whitebox.setInternalState(mPersonalAccountServiceManager, "mPersonalAccUtilServiceInterface", (Object[]) null);
        mPersonalAccountServiceManager.getPersonalAccData();
    }

    @Test
    public void test_onServiceConnected() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mIPersonalAccountListenerService).registerUtilInterfaces();
        PowerMockito.when(IPersonalAccountListenerService.Stub.asInterface(mIBinder)).thenReturn(mIPersonalAccountListenerService);
        mPersonalAccountServiceManager.onServiceConnected(mComponentName, mIBinder);
    }

    @Test
    public void test_onServiceDisConnected() {
        mPersonalAccountServiceManager.onServiceDisconnected(mComponentName);
    }
}