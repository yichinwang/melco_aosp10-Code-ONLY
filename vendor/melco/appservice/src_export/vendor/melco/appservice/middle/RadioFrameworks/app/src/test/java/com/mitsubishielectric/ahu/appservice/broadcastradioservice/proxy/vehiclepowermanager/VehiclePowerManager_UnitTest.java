package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.powermock.api.mockito.PowerMockito.mock;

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

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.CyclicLog;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
//import com.mitsubishielectric.ahu.fw.extendedservicemanager.LogdogCyclicWrapper;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.test.IBinderStub;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({LogUtil.class, CyclicLog.class, Context.class, CyclicLogCommon.class,
        ExtSrvManager.class, RadioCyclicLog.class, VehiclePowerServiceManager.class})
public class VehiclePowerManager_UnitTest {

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
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "w", anyInt(), any());
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.spy(RadioCyclicLog.class);
    }

    /*
     * UnitTest_setManager_1
     */

    @Test
    public void UnitTest_setManager_1() throws Exception {

        VehiclePowerManager vehiclePowerManager = Prepare_vehiclePowerManager();
        VehiclePowerServiceManager vehiclePowerServiceManager = PowerMockito.mock(VehiclePowerServiceManager.class);

        Method method = VehiclePowerManager.class.getDeclaredMethod("setManager", VehiclePowerServiceManager.class);
        method.setAccessible(true);
        method.invoke(vehiclePowerManager, vehiclePowerServiceManager);

        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        VehiclePowerServiceManager testVehiclePowerServiceManager = (VehiclePowerServiceManager)field.get(vehiclePowerManager);

        assertEquals(testVehiclePowerServiceManager, vehiclePowerServiceManager);
    }

    /*
     * UnitTest_notifyStartComplete_1
     */

    @Test
    public void UnitTest_notifyStartComplete_1() throws Exception {

        VehiclePowerManager vehiclePowerManager = Prepare_vehiclePowerManager();

        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.startComplete());
    }

    /*
     * UnitTest_notifyStartComplete_2
     */

    @Test
    public void UnitTest_notifyStartComplete_2() throws Exception {

        VehiclePowerManager vehiclePowerManager = Prepare_vehiclePowerManager();
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());

        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, vehiclePowerManager.startComplete());
    }


    /*
     * UnitTest_getInstance_1
     */

    @Test
    public void UnitTest_getInstance_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), anyString());
        PowerMockito.doNothing().when(RadioCyclicLog.class, "apiRoute", anyInt(), anyInt());
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        assertEquals(true, vehiclePowerManager != null);
    }

    /*
     * UnitTest_getInstance_2
     */

    @Test
    public void UnitTest_getInstance_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiBadValue", anyInt(), anyInt(), anyInt());
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(null);

        assertEquals(true, vehiclePowerManager == null);
    }

    /*
     * UnitTest_getInstance_3
     */

    @Test
    public void UnitTest_getInstance_3() throws Exception {

        IBinder iBinder = new IBinderStub();
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.when(VehiclePowerServiceManager.getInstance()).thenReturn(null);

        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        assertEquals(true, vehiclePowerManager == null);
    }

    /*
     * UnitTest_onAppStart_1
     */

    @Test(expected = RuntimeException.class)
    public void UnitTest_onAppStart_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);

        VehiclePowerManager.IVehiclePowerCallback mockVehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        Mockito.doThrow(new RuntimeException()).when(mockVehiclePowerCallback).onAppStart();
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, mockVehiclePowerCallback);

        vehiclePowerServiceListener.onAppStart();
    }

    /*
     * UnitTest_onAppStart_2
     */

    @Test
    public void UnitTest_onAppStart_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, null);

        vehiclePowerServiceListener.onAppStart();
    }

    /*
     * UnitTest_onAppReStart_1
     */

    @Test(expected = RuntimeException.class)
    public void UnitTest_onAppReStart_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);

        VehiclePowerManager.IVehiclePowerCallback mockVehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        Mockito.doThrow(new RuntimeException()).when(mockVehiclePowerCallback).onAppRestart();
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, mockVehiclePowerCallback);

        vehiclePowerServiceListener.onAppRestart();
    }

    /*
     * UnitTest_onAppReStart_2
     */

    @Test
    public void UnitTest_onAppReStart_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, null);

        vehiclePowerServiceListener.onAppRestart();
    }

    /*
     * UnitTest_onAppStop_1
     */

    @Test(expected = RuntimeException.class)
    public void UnitTest_onAppStop_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);

        VehiclePowerManager.IVehiclePowerCallback mockVehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        Mockito.doThrow(new RuntimeException()).when(mockVehiclePowerCallback).onAppStop();
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, mockVehiclePowerCallback);

        vehiclePowerServiceListener.onAppStop();
    }

    /*
     * UnitTest_onAppStop_2
     */

    @Test
    public void UnitTest_onAppStop_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, null);

        vehiclePowerServiceListener.onAppStop();
    }

    /*
     * UnitTest_onAppResume_1
     */

    @Test(expected = RuntimeException.class)
    public void UnitTest_onAppResume_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);

        VehiclePowerManager.IVehiclePowerCallback mockVehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        Mockito.doThrow(new RuntimeException()).when(mockVehiclePowerCallback).onAppResume();
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, mockVehiclePowerCallback);

        vehiclePowerServiceListener.onAppResume();
    }

    /*
     * UnitTest_onAppResume_2
     */

    @Test
    public void UnitTest_onAppResume_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field_get = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerServiceListener");
        field_get.setAccessible(true);
        IVehiclePowerServiceListener vehiclePowerServiceListener = (IVehiclePowerServiceListener) field_get.get(vehiclePowerManager);

        Field field_set = VehiclePowerManager.class.getDeclaredField("mCallback");
        field_set.setAccessible(true);
        field_set.set(vehiclePowerManager, null);

        vehiclePowerServiceListener.onAppResume();
    }

    /*
     * UnitTest_subscribe_1
     */

    @Test
    public void UnitTest_subscribe_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        VehiclePowerManager.IVehiclePowerCallback vehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        int result = vehiclePowerManager.subscribe(vehiclePowerCallback);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_subscribe_2
     */

    @Test
    public void UnitTest_subscribe_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        VehiclePowerManager.IVehiclePowerCallback vehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        int result = vehiclePowerManager.subscribe(vehiclePowerCallback);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, result);
    }

    /*
     * UnitTest_subscribe_3
     */

    @Test
    public void UnitTest_subscribe_3() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        int result = vehiclePowerManager.subscribe(null);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_subscribe_4
     */
    @Test
    public void UnitTest_subscribe_4() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);
        final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";
        VehiclePowerServiceManager serviceManager = Mockito.mock(VehiclePowerServiceManager.getInstance().getClass() );
        Mockito.doThrow(new RemoteException("Can't function:")).when(serviceManager).subscribeApp(mVehiclePowerServiceListener, CLASSNAME); ;

        Field field = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, serviceManager);




        VehiclePowerManager.IVehiclePowerCallback vehiclePowerCallback = Mockito.mock(VehiclePowerManager.IVehiclePowerCallback.class);
        int result = vehiclePowerManager.subscribe(vehiclePowerCallback);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_stopProcessingComplete_1
     */

    @Test
    public void UnitTest_stopProcessingComplete_1() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        int result = vehiclePowerManager.startComplete();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_stopProcessingComplete_2
     */

    @Test
    public void UnitTest_stopProcessingComplete_2() throws Exception {

        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        int result = vehiclePowerManager.startComplete();

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, result);
    }

    /*
     * UnitTest_stopProcessingComplete_3
     */

    @Test
    public void UnitTest_stopProcessingComplete_3() throws Exception {

        IBinder iBinder = new IBinderStub();
        final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        VehiclePowerServiceManager serviceManager = Mockito.mock(VehiclePowerServiceManager.getInstance().getClass() );
        Mockito.doThrow(new RemoteException("Can't function:")).when(serviceManager).startComplete(CLASSNAME); ;

        Field field = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, serviceManager);

        int result = vehiclePowerManager.startComplete();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_stopComplete_1
     */

    @Test
    public void UnitTest_stopComplete_1() {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);
        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.stopComplete());

    }

    /*
     * UnitTest_stopComplete_2
     */

    @Test
    public void UnitTest_stopComplete_2() throws Exception {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, vehiclePowerManager.stopComplete());

    }

    /*
     * UnitTest_stopComplete_3
     */

    @Test
    public void UnitTest_stopComplete_3() throws Exception {
        IBinder iBinder = new IBinderStub();
        final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        VehiclePowerServiceManager serviceManager = Mockito.mock(VehiclePowerServiceManager.getInstance().getClass() );
        Mockito.doThrow(new RemoteException("Can't function:")).when(serviceManager).stopCompleteApp(CLASSNAME); ;

        Field field = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, serviceManager);

        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.stopComplete());

    }

    /*
     * UnitTest_restartComplete_1
     */

    @Test
    public void UnitTest_restartComplete_1() {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);
        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.restartComplete());

    }

    /*
     * UnitTest_restartComplete_2
     */

    @Test
    public void UnitTest_restartComplete_2() throws Exception {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, vehiclePowerManager.restartComplete());

    }

    /*
     * UnitTest_restartComplete_3
     */

    @Test
    public void UnitTest_restartComplete_3() throws Exception {
        final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        VehiclePowerServiceManager serviceManager = Mockito.mock(VehiclePowerServiceManager.getInstance().getClass() );
        Mockito.doThrow(new RemoteException("Can't function:")).when(serviceManager).restartCompleteApp(CLASSNAME);

        Field field = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, serviceManager);

        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.restartComplete());

    }

    /*
     * UnitTest_resumeComplete_1
     */

    @Test
    public void UnitTest_resumeComplete_1() {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);
        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.resumeComplete());

    }

    /*
     * UnitTest_resumeComplete_2
     */

    @Test
    public void UnitTest_resumeComplete_2() throws Exception {
        IBinder iBinder = new IBinderStub();
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);


        Field field = VehiclePowerManager.class.getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, null);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, vehiclePowerManager.resumeComplete());

    }

    /*
     * UnitTest_resumeComplete_3
     */

    @Test
    public void UnitTest_resumeComplete_3() throws Exception {
        IBinder iBinder = new IBinderStub();
        final String CLASSNAME = "com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService";
        VehiclePowerManager vehiclePowerManager = VehiclePowerManager.getInstance(iBinder);

        VehiclePowerServiceManager serviceManager = Mockito.mock(VehiclePowerServiceManager.getInstance().getClass() );
        Mockito.doThrow(new RemoteException("Can't function:")).when(serviceManager).resumeCompleteApp(CLASSNAME);

        Field field = vehiclePowerManager.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(vehiclePowerManager, serviceManager);


        assertEquals(RadioCommon.STATUS_OK, vehiclePowerManager.resumeComplete());

    }

    public VehiclePowerManager Prepare_vehiclePowerManager() throws Exception {

        IBinder iBinder = new IBinderStub();
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), anyString());
        PowerMockito.doNothing().when(RadioCyclicLog.class, "apiRoute", anyInt(), anyInt());

        return VehiclePowerManager.getInstance(iBinder);
    }
    private VehiclePowerManager.IVehiclePowerCallback mCallback = null;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new
            IVehiclePowerServiceListener.Stub() {
                /**
                 * アプリの開始通知
                 */
                @Override
                public void onAppStart() {

                    com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.CyclicLog.onAppStart();

                    // Callback通知
                    if (mCallback != null) {
                        mCallback.onAppStart();
                    }
                }

                /**
                 * アプリの再開始通知
                 */
                @Override
                public void onAppRestart() {

                    com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.CyclicLog.onAppRestart();

                    // Callback通知
                    if (mCallback != null) {
                        mCallback.onAppRestart();
                    }

                }

                /**
                 * アプリの停止通知
                 */
                @Override
                public void onAppStop() {

                    com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.CyclicLog.onAppStop();

                    // Callback通知
                    if (mCallback != null) {
                        mCallback.onAppStop();
                    }
                }

                /**
                 * アプリの再開通知
                 */
                @Override
                public void onAppResume() {

                    com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.CyclicLog.onAppResume();

                    // Callback通知
                    if (mCallback != null) {
                        mCallback.onAppResume();
                    }
                }
            };

}
