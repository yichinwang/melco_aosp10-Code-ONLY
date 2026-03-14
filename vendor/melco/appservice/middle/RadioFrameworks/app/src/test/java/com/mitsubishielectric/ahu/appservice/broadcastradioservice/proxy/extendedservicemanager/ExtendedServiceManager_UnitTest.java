package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.IBinderStub;

import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({LogUtil.class, CyclicLog.class, Context.class, CyclicLogCommon.class, ExtSrvManager.class})

public class ExtendedServiceManager_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
        PowerMockito.spy(CyclicLogCommon.class);
        PowerMockito.spy(CyclicLog.class);
        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiEndCommunication", anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiResult", anyInt(), anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "d", anyInt(), any());
        PowerMockito.mockStatic(ExtSrvManager.class);
    }

    /*
     * UnitTest_getInstance_1
     */

    @Test
    public void UnitTest_getInstance_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLog.class, "getInstance");
        ExtendedServiceManager extendedServiceManager = ExtendedServiceManager.getInstance();

        assertEquals(true, extendedServiceManager instanceof ExtendedServiceManager);
    }

    /*
     * UnitTest_bindService_1
     */

    @Test
    public void UnitTest_bindService_1() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        Context context = PowerMockito.mock(Context.class);
        ExtendedServiceManager.IServiceConnectionCallBack callBack = Mockito.mock(ExtendedServiceManager.IServiceConnectionCallBack.class);
        PowerMockito.doNothing().when(CyclicLog.class, "bindService", any(), any());

        assertEquals(RadioCommon.STATUS_OK, extendedServiceManager.bindService(context, callBack));
    }

    /*
     * UnitTest_bindService_2
     */

    @Test
    public void UnitTest_bindService_2() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        ExtendedServiceManager.IServiceConnectionCallBack callBack = Mockito.mock(ExtendedServiceManager.IServiceConnectionCallBack.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiBadValue",  anyInt() ,anyInt(), anyInt());

        assertEquals(RadioCommon.STATUS_BAD_VALUE, extendedServiceManager.bindService(null, callBack));
    }

    /*
     * UnitTest_bindService_3
     */

    @Test
    public void UnitTest_bindService_3() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        Context context = Mockito.mock(Context.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiBadValue", anyInt() ,anyInt(), anyInt());

        assertEquals(RadioCommon.STATUS_BAD_VALUE, extendedServiceManager.bindService(context, null));
    }

    /*
     * UnitTest_onServiceConnected_1
     */

    @Test
    public void UnitTest_onServiceConnected_1() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "onServiceConnected", any(), any());
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        ExtendedServiceManager.IServiceConnectionCallBack callBack = PowerMockito.mock(ExtendedServiceManager.IServiceConnectionCallBack.class);

        Field field_callback = ExtendedServiceManager.class.getDeclaredField("mCallback");
        field_callback.setAccessible(true);
        field_callback.set(extendedServiceManager, callBack);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection)field.get(extendedServiceManager);
        serviceConnection.onServiceConnected(null, null);
    }

    /*
     * UnitTest_onServiceConnected_2
     */

    @Test
    public void UnitTest_onServiceConnected_2() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "onServiceConnected", any(), any());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(null);
        ExtendedServiceManager.IServiceConnectionCallBack callBack = PowerMockito.mock(ExtendedServiceManager.IServiceConnectionCallBack.class);

        Field field_callback = ExtendedServiceManager.class.getDeclaredField("mCallback");
        field_callback.setAccessible(true);
        field_callback.set(extendedServiceManager, callBack);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection)field.get(extendedServiceManager);
        serviceConnection.onServiceConnected(null, null);
    }

    /*
     * UnitTest_onServiceConnected_3
     */

    @Test
    public void UnitTest_onServiceConnected_3() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "onServiceConnected", any(), any());
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        Field field_callback = ExtendedServiceManager.class.getDeclaredField("mCallback");
        field_callback.setAccessible(true);
        field_callback.set(extendedServiceManager, null);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection)field.get(extendedServiceManager);
        serviceConnection.onServiceConnected(null, null);
    }

    /*
     * UnitTest_onServiceDisconnected_1
     */

    @Test
    public void UnitTest_onServiceDisconnected_1() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "onServiceDisconnected", any());
        ExtSrvManager testExtSrvManager = PowerMockito.mock(ExtSrvManager.class);

        Field field_ExtSrvManager = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field_ExtSrvManager.setAccessible(true);
        field_ExtSrvManager.set(extendedServiceManager, testExtSrvManager);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection)field.get(extendedServiceManager);
        serviceConnection.onServiceDisconnected(null);

        Field field_callback = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field_callback.setAccessible(true);
        ExtSrvManager extSrvManager = (ExtSrvManager)field_callback.get(extendedServiceManager);

        assertEquals(null, extSrvManager);
    }

    /*
     * UnitTest_onServiceDisconnected_2
     */

    @Test
    public void UnitTest_onServiceDisconnected_2() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "onServiceDisconnected", any());
        ExtSrvManager testExtSrvManager = PowerMockito.mock(ExtSrvManager.class);
        ExtendedServiceManager.IServiceConnectionCallBack callBack = PowerMockito.mock(ExtendedServiceManager.IServiceConnectionCallBack.class);

        Field field_ExtSrvManager = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field_ExtSrvManager.setAccessible(true);
        field_ExtSrvManager.set(extendedServiceManager, testExtSrvManager);

        Field field_connection = ExtendedServiceManager.class.getDeclaredField("mCallback");
        field_connection.setAccessible(true);
        field_connection.set(extendedServiceManager, callBack);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection)field.get(extendedServiceManager);
        serviceConnection.onServiceDisconnected(null);

        Field field_callback = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field_callback.setAccessible(true);
        ExtSrvManager extSrvManager = (ExtSrvManager)field_callback.get(extendedServiceManager);

        assertEquals(null, extSrvManager);
    }

    /*
     * UnitTest_getService_1
     */

    @Test
    public void UnitTest_getService_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "getService", anyString());
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(extSrvManager.getService(anyString())).thenReturn(iBinder);

        Field field = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field.setAccessible(true);
        field.set(extendedServiceManager, extSrvManager);
        IBinder testBinder = extendedServiceManager.getService("Test");

        assertEquals(true, testBinder != null);
    }


    /*
     * UnitTest_getService_2
     */

    @Test
    public void UnitTest_getService_2() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiBadValue", anyInt() ,anyInt(), anyInt());

        assertEquals(null, extendedServiceManager.getService(null));
    }

    /*
     * UnitTest_getService_3
     */

    @Test
    public void UnitTest_getService_3() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt() ,anyInt());

        Field field = ExtendedServiceManager.class.getDeclaredField("mExtSrvManager");
        field.setAccessible(true);
        field.set(extendedServiceManager, null);

        assertEquals(null, extendedServiceManager.getService("Test"));
    }

    /*
     * UnitTest_unbindService_1
     */

    @Test
    public void UnitTest_unbindService_1() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "unbindService", any());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "otherMoudleApiEndCommunication", anyInt());
        Context context = PowerMockito.mock(Context.class);

        assertEquals(RadioCommon.STATUS_OK, extendedServiceManager.unbindService(context));
    }

    /*
     * UnitTest_unbindService_2
     */

    @Test
    public void UnitTest_unbindService_2() throws Exception {

        ExtendedServiceManager extendedServiceManager = Prepare_extendedServiceManager();
        PowerMockito.doNothing().when(CyclicLog.class, "unbindService", any());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiBadValue", anyInt(), anyInt(), anyInt());
        Context context = null;

        assertEquals(RadioCommon.STATUS_BAD_VALUE, extendedServiceManager.unbindService(context));
    }

    public ExtendedServiceManager Prepare_extendedServiceManager() throws Exception {

        PowerMockito.doNothing().when(CyclicLog.class, "getInstance");
        return ExtendedServiceManager.getInstance();
    }
}