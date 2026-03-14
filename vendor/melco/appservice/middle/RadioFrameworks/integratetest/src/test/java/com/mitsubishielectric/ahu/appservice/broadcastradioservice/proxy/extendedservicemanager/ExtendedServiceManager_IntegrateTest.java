package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.content.Intent;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioServiceRunner;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.ShadowHalBroadcastRadioService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

@RunWith(BroadcastRadioServiceRunner.class)
@PrepareForTest({ExtSrvManager.class})
@Config(sdk = 27, shadows = {ShadowHalBroadcastRadioService.class})
public class ExtendedServiceManager_IntegrateTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);

    }
    /*
     * IntegrateTest_onServiceConnected_1
     * ExtendedServiceManagerへのサービス接続通知
     */

    @Test
    public void IntegrateTest_onServiceConnected_1() throws Exception {
        ExtendedServiceManager extendedServiceManager = ExtendedServiceManager.getInstance();

        ExtSrvManager MockManager = Mockito.mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(MockManager);

        Field field = ExtendedServiceManager.class.getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection) field.get(extendedServiceManager);
        serviceConnection.onServiceConnected(null, null);
    }
}
