package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.tbm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.preferancemanager.SharedPreferenceManager;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the TbmServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TbmServiceManager.class})
public class TbmServiceManagerTest {

    /**
     * Member variable to hold the instance of TbmServiceManager
     */
    @InjectMocks
    TbmServiceManager tbmServiceManager;

    /**
     * Member variable to hold the instance of ITbmService
     */
    @Mock
    ITbmService mITbmService;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context context;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check TbmServiceManager instantiation.
     */
    @Test
    public void test_getInstance() {
        TbmServiceManager.getInstance();
    }

    /**
     * @brief Method to check OnserviceConnected.
     */
    @Test
    public void test_OnserviceConnected() throws Exception {
        Field mServiceConnection = tbmServiceManager.getClass().getDeclaredField("mSyncConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(tbmServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        onServiceConnected.setAccessible(true);
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName, iBinder);
    }

    /**
     * @brief Method to check bindService.
     */
    @Test
    public void test_bindService() {
        Whitebox.setInternalState(tbmServiceManager, "mITbmService", (Object[]) null);
        tbmServiceManager.bindService(context);
    }

    /**
     * @brief Method to check getWiFiStatus.
     */
    @Test
    public void test_getWiFiStatus() throws Exception {
        Whitebox.setInternalState(tbmServiceManager, "mITbmService", mITbmService);
        tbmServiceManager.getWiFiStatus();
        Whitebox.setInternalState(tbmServiceManager, "mITbmService", (Object[]) null);
        tbmServiceManager.getWiFiStatus();
    }
}