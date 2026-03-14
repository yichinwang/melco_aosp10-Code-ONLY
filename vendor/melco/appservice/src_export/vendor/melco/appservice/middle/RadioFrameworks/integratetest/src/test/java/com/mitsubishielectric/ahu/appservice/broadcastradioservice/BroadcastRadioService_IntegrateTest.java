package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

import java.lang.reflect.Field;

import javassist.*;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.ExtendedServiceManager;

import android.app.Application;
import android.app.Service;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.IBinder;

@RunWith(BroadcastRadioServiceRunner.class)
@Config(sdk = 27, shadows = {ShadowHalBroadcastRadioService.class})
public class BroadcastRadioService_IntegrateTest{

    /*
     * IntegrateTest_onCreate_1
     * broadcastRadioServiceのサービス初期化
     */

    @Test
    @Ignore
    public void IntegrateTest_onCreate_1() throws Exception{

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        ContextWrapper context = PowerMockito.mock(ContextWrapper.class);
        ExtendedServiceManager extendedServiceManager = Mockito.mock(ExtendedServiceManager.class);
        Service service = PowerMockito.mock(Service.class);

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        PowerMockito.when(service.getApplication()).thenReturn((Application) context);
        broadcastRadioService.onCreate();
        System.out.println("onCreate is completed!!");
    }

    /*
     * IntegrateTest_onServiceConncted_1
     * broadcastRadioServiceのサービス初期化
     */

    @Test
    public void IntegrateTest_onServiceConncted_1() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        ExtendedServiceManager extendedServiceManager = ExtendedServiceManager.getInstance();
        Field field = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, extendedServiceManager);

        broadcastRadioService.onServiceConnected();
        System.out.println("onServiceConnected is completed!!");
    }
    /*
     * IntegrateTest_onStartCommand_1
     * broadcastRadioServiceのサービス初期化
     */

    @Test
    public void IntegrateTest_onStartCommand_1() throws Exception {

        Intent intent = new Intent();

        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        int result = broadcastRadioService.onStartCommand(intent, 0, 0);
        assertEquals(Service.START_STICKY, result);
    }

    /*
     * IntegrateTest_onBind_1
     * Serviceのバインド
     */

    @Test
    public void IntegrateTest_onBind_1() throws Exception {

        Intent intent = new Intent();

        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        IBinder binder = broadcastRadioService.onBind(intent);
        assertEquals(true, binder instanceof IBinder);
    }
}