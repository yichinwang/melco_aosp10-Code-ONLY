package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager;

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
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.test.IBinderStub;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

@RunWith(BroadcastRadioServiceRunner.class)
@Config(sdk = 27, shadows = {ShadowHalBroadcastRadioService.class})
public class VehiclePowerManager_IntegrateTest {

    /*
     * IntegrateTest_onAppStart_1
     * アプリの開始通知
     */

    @Test
    public void IntegrateTest_onAppStart_1() throws Exception {

        ShadowLog.stream = System.out;
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        IVehiclePowerServiceListener iVehiclePowerServiceListener;
        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        iVehiclePowerServiceListener = (IVehiclePowerServiceListener) field.get(vehiclePowerManager);
        iVehiclePowerServiceListener.onAppStart();
    }

    /*
     * IntegrateTest_onAppStop_1
     * アプリの停止通知
     */

    @Test
    public void IntegrateTest_onAppStop_1() throws Exception {

        ShadowLog.stream = System.out;
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        IVehiclePowerServiceListener iVehiclePowerServiceListener;
        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        iVehiclePowerServiceListener = (IVehiclePowerServiceListener) field.get(vehiclePowerManager);
        iVehiclePowerServiceListener.onAppStop();
    }

}

