package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.hidlservicemanager;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.CyclicLog;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.hidlservicemanager.HidlServiceManager;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog.LogDogManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.hidl.manager.V1_0.IServiceManager;
import android.hidl.manager.V1_0.IServiceNotification;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.IBinderStub;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@RunWith(RobolectricTestRunner.class)
// @RunWith(PowerMockRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({android.os.Bundle.class, HidlServiceManager.class, IServiceManager.class})
public class HidlServiceManager_UnitTest {

    private com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
            new com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService();


    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
//        PowerMockito.mockStatic(HidlServiceManager.class);
    }

    /*
     * UnitTest_initialize_1
     */
    @Test
    public void UnitTest_subscribe_1() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        assertEquals(RadioCommon.STATUS_BAD_VALUE , hidlServiceManager.subscribe(null, broadcastRadioService));
    }

    /*
     * UnitTest_initialize_2
     */
    @Test
    public void UnitTest_subscribe_2() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        assertEquals(RadioCommon.STATUS_BAD_VALUE , hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), null));
    }

    /*
     * UnitTest_initialize_3
     */
    @Test
    public void UnitTest_subscribe_3() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        assertEquals(RadioCommon.STATUS_OK , hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), broadcastRadioService));
    }

    /*
     * UnitTest_initialize_4
     */
    @Test
    public void UnitTest_subscribe_4() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        PowerMockito.mockStatic(IServiceManager.class);
        PowerMockito.doReturn(null).when(IServiceManager.class);
        IServiceManager.getService();

        assertEquals(RadioCommon.STATUS_ERROR , hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), broadcastRadioService));
    }

    /*
     * UnitTest_initialize_5
     */
    @Test
    public void UnitTest_subscribe_5() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        IServiceManager.setException(IServiceManager.EXCEPTION_CODE_REMOTE_EXCEPTION);

        assertEquals(RadioCommon.STATUS_ERROR , hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), broadcastRadioService));
    }

    /*
     * UnitTest_getInstance_1
     */
    @Test
    public void UnitTest_getInstance_1() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();
        assertEquals(true, (hidlServiceManager != null));
    }

    /*
     * UnitTest_IServiceNotification_Stub_1
     */
    @Test
    public void UnitTest_IServiceNotification_Stub_1() throws RemoteException{
        IServiceManager iServiceManager = IServiceManager.getService();
        String hwServiceName = "hwServiceName";
        String param2 = "param2";

        HidlServiceManager.IServiceNotificationCallBack iServiceNotificationCallBack = new HidlServiceManager.IServiceNotificationCallBack() {
            @Override
            public void onRegistration(String fqName, String serviceName, boolean preexisting) {

            }
        };

        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), broadcastRadioService);

        boolean result = true;
        try {
            iServiceManager.sendIServiceNotifications();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);

    }

    /*
     * UnitTest_IServiceNotification_Stub_2
     */
    @Test
    public void UnitTest_IServiceNotification_Stub_2() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        IServiceManager iServiceManager = IServiceManager.getService();
        String hwServiceName = "hwServiceName";
        String param2 = "param2";

        HidlServiceManager.IServiceNotificationCallBack iServiceNotificationCallBack = null;

        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        hidlServiceManager.subscribe(mMelcoHal.getkInterfaceName(), broadcastRadioService);

        Field field = hidlServiceManager.getClass().getDeclaredField("mCallback");

        field.setAccessible(true);

        field.set(hidlServiceManager, iServiceNotificationCallBack);

        boolean result = true;
        try {
            iServiceManager.sendIServiceNotifications();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);

    }

    /*
     * UnitTest_IServiceNotificationCallBack_1
     */
    @Test
    public void UnitTest_IServiceNotificationCallBack_1() throws Exception {
        HidlServiceManager hidlServiceManager = HidlServiceManager.getInstance();
        HidlServiceManager.IServiceNotificationCallBack iServiceNotificationCallBack;
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        iServiceNotificationCallBack = broadcastRadioService;
        boolean result = true;
        try {
            iServiceNotificationCallBack.onRegistration("","",true);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

}
