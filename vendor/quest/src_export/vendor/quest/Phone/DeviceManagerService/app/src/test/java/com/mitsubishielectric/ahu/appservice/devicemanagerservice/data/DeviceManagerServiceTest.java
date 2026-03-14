/**
 * @file        DeviceManagerServiceTest.java
 * @brief       This file is for JUNIT testcases of DeviceManagerService
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfoDbHandler;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DevicePowerManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HeadUnitTopActivityListener;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceListManagerListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ServiceController;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService.ON_START_COMMAND;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of device service which connects HMI to service and vice versa.
 *
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({DevicePowerManager.class, DeviceInfoDbHandler.class, DeviceManagerServiceImpl.class,
        ExtSrvManager.class,IVehiclePowerServiceListener.Stub.class, ProjectionProxy.class, HeadUnitTopActivityListener.class, ActivityManager.class})
public class DeviceManagerServiceTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance for ServiceController
     */
    private ServiceController mServiceController;

    /**
     * Instance of {@link DeviceData}
     */
    private DeviceData mDeviceData;

    /**
     * Instance for DeviceManagerService
     */
    private DeviceManagerService mDeviceManagerService;

    /**
     * Instance for ConnectionPolicyManager
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sInstance";

    /**
     *  Instance  for DeviceManagerServiceImpl
     */
    @InjectMocks
    DeviceManagerServiceImpl dmsInterfaceImpl;

    /**
     * Instance for ServiceLog
     */
    @Mock
    private ServiceLog mServiceLog;

    /**
     * Instance for SQLiteDatabase
     */
    @Mock
    SQLiteDatabase mSQLiteDatabase;

    /**
     * Instance for Context
     */
    @Mock
    Context mContext;

    /**
     * Instance for IDeviceListManagerListener
     */
    @Mock
    IDeviceListManagerListener mIDeviceListManagerListener;

    /**
     * @brief This method will run to
     * initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        mServiceController =
                Robolectric.buildService(DeviceManagerService.class);
        suppress(constructor(DeviceInfoDbHandler.class));
        suppress(constructor(DeviceManagerServiceImpl.class));
        PowerMockito.mockStatic(ActivityManager.class);
        PowerMockito.mockStatic(DevicePowerManager.class);
        PowerMockito.mockStatic(HeadUnitTopActivityListener.class);
        PowerMockito.when(HeadUnitTopActivityListener.getsInstance()).thenReturn(mock(HeadUnitTopActivityListener.class));
        suppress(constructor(DeviceManagerServiceImpl.class));
        MockitoAnnotations.initMocks(this);
        mDeviceManagerService = new DeviceManagerService();

    }

    /**
     * @brief Test case  to  initializeOnExtServiceConnection .
     */
    @Test
    public void test_initializeOnExtServiceConnection() throws Exception {
        mConnectionPolicyManager = mock(ConnectionPolicyManager.class);
        setPrivateFieldDmsInterface("mConnectionPolicyManager",mConnectionPolicyManager);
        dmsInterfaceImpl.initializeOnExtServiceConnection();

    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() throws Exception {
        resetSingleton(DeviceInfoDbHandler.class,
                CONST_SINGLETON_INSTANCE_NAME);
    }

    /**
     * @brief Test case for onDestroy
     */
    @Test
    public void test_onDestroy() throws Exception {
        setPrivateField("mServiceLog", mServiceLog);
        setPrivateField("mContext", mContext);
        mDeviceManagerService.onDestroy();
    }

    /**
     * @brief Method to reset Singleton instance
     * @param className:  The SingleTon class name
     * @param fieldName: SingleTon field name
     */
    private void resetSingleton(Class className, String fieldName) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Test case to start last mode timer
     * @param delay:  timer delay
     */
    private void test_startLastModeTimer(long delay) {
        mDeviceManagerService.startLastModeTimer(delay);
    }

    /**
     * @brief Test case for connectToVehicleConfigManager method.
     */
    @Test
    public void test_connectToVehicleConfigManager() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        ExtSrvManager extSrvManager = Mockito.mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("connectToVehicleConfigManager");
        method.setAccessible(true);
        method.invoke(mDeviceManagerService);
    }

    /**
     * @brief Test case for initialiseDevicePowerManager method.
     */
    @Test
    public void test_initialiseDevicePowerManager() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        ExtSrvManager extSrvManager = Mockito.mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("initialiseDevicePowerManager");
        DevicePowerManager devicePowerManager = mock(DevicePowerManager.class);
        when(DevicePowerManager.getInstance()).thenReturn(devicePowerManager);
        method.setAccessible(true);
        method.invoke(mDeviceManagerService);
    }

    /**
     * @brief Test case for connectToVehicleConfigManager method.
     */
    @Test
    public void test_connectToVehicleConfigManager_nullCase() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        PowerMockito.mockStatic(ExtSrvManager.class);
        ExtSrvManager extSrvManager = Mockito.mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        PowerMockito.when(extSrvManager.getService(
                Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mock(IBinder.class));
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("connectToVehicleConfigManager");
        method.setAccessible(true);
        method.invoke(mDeviceManagerService);
    }

    /**
     * @brief Test case for connectToVehicleConfigManager method.
     */
    @Test
    public void test_fwServiceCrashReceiver() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Intent intent = Mockito.mock(Intent.class);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("fwServiceCrashReceiver", Intent.class);
        method.setAccessible(true);
        method.invoke(mDeviceManagerService, intent);
    }

    /**
     * @brief Test case for startLastModeTimer method.
     */
    @Test
    public void test_startLastModeTimer() throws Exception {
        setPrivateField("mLastModeTimer",mock(LastModeTimer.class));
        mDeviceManagerService.startLastModeTimer(1);
    }

    /**
     * @brief Test case for startLastModeTimer method.
     */
    @Test
    public void test_startLastModeTimer_nullLastModeTimer() throws Exception {
        mDeviceManagerService.startLastModeTimer(1);
    }
    /**
     * @brief Test case for startLastModeTimer method.
     */
    @Test
    public void test_startLastModeTimer_handlerNotNull() throws Exception {
        LastModeTimer lastModeTimer = mock(LastModeTimer.class);
        setPrivateField("mLastModeTimer",lastModeTimer);
        when(lastModeTimer.getLastModeTimerHandler()).thenReturn(mock(Handler.class));
        mDeviceManagerService.startLastModeTimer(1);
    }

    /**
     * @brief Test case for handleOnStartCommandHandler method.
     */
    @Test
    public void test_handleOnStartCommandHandler_nPE() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        //HashMap hashMap = Mockito.mock(HashMap.class);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("handleOnStartCommandHandler", HashMap.class);
        method.setAccessible(true);
        HashMap<String, DeviceManagerData> dataHashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        dataHashMap.put("KEY_CODE_START_COMMAND",deviceManagerData);
        method.invoke(mDeviceManagerService, dataHashMap);
    }

    /**
     * @brief Test case for handleOnStartCommandHandler method.
     */
    @Test
    public void test_handleOnStartCommandHandler_nullIntent() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        //HashMap hashMap = Mockito.mock(HashMap.class);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("handleOnStartCommandHandler", HashMap.class);
        method.setAccessible(true);
        HashMap<String, DeviceManagerData> dataHashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setStartCommandValues(mock(Intent.class),0,0);
        dataHashMap.put("KEY_CODE_START_COMMAND", deviceManagerData);
        //doNothing().when(mDeviceManagerService).registerToExtendedServiceManager(null);
        method.invoke(mDeviceManagerService, dataHashMap);
    }

    /**
     * @brief Test case for unRegisterEsmFwReceiver method.
     */
    @Test
    public void test_unRegisterEsmFwReceiver() throws Exception {
        setPrivateField("mContext", mContext);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("unRegisterEsmFwReceiver");
        method.setAccessible(true);
        method.invoke(mDeviceManagerService);
    }

    /**
     * @brief Test case for registerEsmFwReceiver method.
     */
    @Test
    public void test_registerEsmFwReceiver() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Field field =  mDeviceManagerService.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mDeviceManagerService, mContext);
        Method method = mDeviceManagerService.getClass()
                .getDeclaredMethod("registerEsmFwReceiver");
        method.setAccessible(true);
        method.invoke(mDeviceManagerService);
    }

    /**
     * @brief Test case to check onReceive() method in LastModeTimerRunnable inner class
     */
    @Test
    public void test_lastModeTimerRunnable_nullDmsInterfaceImpl() throws Exception {
        Object lastModeTimerRunnable = innerClassCreation_lastModeTimerRunnable();
        Method mMethod = lastModeTimerRunnable.getClass().getDeclaredMethod("run");
        setPrivateField("mLastModeTimer", mock(LastModeTimer.class));
        mMethod.setAccessible(true);
        mMethod.invoke(lastModeTimerRunnable);
    }

    /**
     * @brief Test case to check onReceive() method in LastModeTimerRunnable inner class
     */
    @Test
    public void test_lastModeTimerRunnable_falseSystemSleep() throws Exception {
        Object lastModeTimerRunnable = innerClassCreation_lastModeTimerRunnable();
        Method mMethod = lastModeTimerRunnable.getClass().getDeclaredMethod("run");
        setPrivateField("mLastModeTimer", mock(LastModeTimer.class));
        DeviceManagerServiceImpl mDmsInterfaceImpl = mock(DeviceManagerServiceImpl.class);
        setPrivateField("mDmsInterfaceImpl", mDmsInterfaceImpl);
        when(mDmsInterfaceImpl.isSystemSleepOrStandby()).thenReturn(true);
        mMethod.setAccessible(true);
        mMethod.invoke(lastModeTimerRunnable);
    }

    /**
     * @brief Test case to check onReceive() method in LastModeTimerRunnable inner class
     */
    @Test
    public void test_lastModeTimerRunnable() throws Exception {
        Object lastModeTimerRunnable = innerClassCreation_lastModeTimerRunnable();
        Method mMethod = lastModeTimerRunnable.getClass().getDeclaredMethod("run");
        setPrivateField("mLastModeTimer", mock(LastModeTimer.class));
        setPrivateField("mDmsInterfaceImpl", mock(DeviceManagerServiceImpl.class));
        mMethod.setAccessible(true);
        mMethod.invoke(lastModeTimerRunnable);
    }

    /**
     * @brief   inner class creation for avrcpEventReceiver
     */
    private Object innerClassCreation_lastModeTimerRunnable() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService$LastModeTimerRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceManagerService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceManagerService);
    }


    /**
     * @brief Test case to check test_onAppStart() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppStart() throws Exception {
        Object onAppStartObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppStartObj.getClass().getDeclaredMethod("onAppStart");
        mMethod.setAccessible(true);
        DeviceManagerServiceImpl mDmsInterfaceImpl = mock(DeviceManagerServiceImpl.class);
        setPrivateField("mDmsInterfaceImpl", mDmsInterfaceImpl);
        mMethod.invoke(onAppStartObj);
    }

    /**
     * @brief Test case to check onAppRestart() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppRestart() throws Exception {
        Object onAppRestartObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppRestartObj.getClass().getDeclaredMethod("onAppRestart");
        mMethod.setAccessible(true);
        DeviceManagerServiceImpl mDmsInterfaceImpl = mock(DeviceManagerServiceImpl.class);
        setPrivateField("mDmsInterfaceImpl", mDmsInterfaceImpl);
        DevicePowerManager mDevicePowerManager = mock(DevicePowerManager.class);
        setPrivateField("mDevicePowerManager", mDevicePowerManager);
        mMethod.invoke(onAppRestartObj);
    }

    /**
     * @brief Test case to check onAppRestart() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppRestart_nullDms() throws Exception {
        Object onAppRestartObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppRestartObj.getClass().getDeclaredMethod("onAppRestart");
        mMethod.setAccessible(true);
        setPrivateField("mDmsInterfaceImpl", null);
        mMethod.invoke(onAppRestartObj);
    }

    /**
     * @brief Test case to check onAppStop() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppStop() throws Exception {
        setPrivateField("mDevicePowerManager", mock(DevicePowerManager.class));
        Object onAppStopObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppStopObj.getClass().getDeclaredMethod("onAppStop");
        mMethod.setAccessible(true);
        DeviceManagerServiceImpl mDmsInterfaceImpl = mock(DeviceManagerServiceImpl.class);
        setPrivateField("mDmsInterfaceImpl", mDmsInterfaceImpl);
        mMethod.invoke(onAppStopObj);
    }

    /**
     * @brief Test case to check onAppResume() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppResume() throws Exception {
        Object onAppResumeObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppResumeObj.getClass().getDeclaredMethod("onAppResume");
        mMethod.setAccessible(true);
        DeviceManagerServiceImpl mDmsInterfaceImpl = mock(DeviceManagerServiceImpl.class);
        setPrivateField("mDmsInterfaceImpl", mDmsInterfaceImpl);
        DevicePowerManager mDevicePowerManager = mock(DevicePowerManager.class);
        setPrivateField("mDevicePowerManager", mDevicePowerManager);
        mMethod.invoke(onAppResumeObj);
    }
    /**
     * @brief Test case to check onAppResume() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_onAppResume_nullDms() throws Exception {
        Object onAppResumeObj = innerClassCreation_devicePowerServiceManager();
        Method mMethod = onAppResumeObj.getClass().getDeclaredMethod("onAppResume");
        mMethod.setAccessible(true);
        setPrivateField("mDmsInterfaceImpl", null);
        mMethod.invoke(onAppResumeObj);
    }

    /**
     * @brief   inner class creation for DevicePowerServiceManager
     */
    private Object innerClassCreation_devicePowerServiceManager() throws Exception {

        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService$DevicePowerServiceManager");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceManagerService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceManagerService);
    }

    /**
     * @brief Test case to check onAppResume() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_handleMessage() throws Exception {
        Object handleMessageObj = innerClassCreation_onStartCommandHandler();
        Method mMethod = handleMessageObj.getClass().getDeclaredMethod("handleMessage", Message.class);
        Message mMessage = new Message();
        mMessage.obj = null;
        mMessage.what = ON_START_COMMAND;
        mMethod.setAccessible(true);
        mMethod.invoke(handleMessageObj, mMessage);
    }

    /**
     * @brief Test case to check onAppResume() method in DevicePowerServiceManager inner class
     */
    @Test
    public void test_handleMessage_elseCase() throws Exception {
        Object handleMessageObj = innerClassCreation_onStartCommandHandler();
        Method mMethod = handleMessageObj.getClass().getDeclaredMethod("handleMessage", Message.class);
        Message mMessage = new Message();
        mMessage.obj = null;
        mMessage.what = 1;
        mMethod.setAccessible(true);
        mMethod.invoke(handleMessageObj, mMessage);
    }

    /**
     * @brief inner class creation for OnStartCommandHandler
     */
    private Object innerClassCreation_onStartCommandHandler() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService$OnStartCommandHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceManagerService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceManagerService);
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mDeviceManagerService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDeviceManagerService, value);


    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DeviceManagerServiceImpl class
     */

    private void setPrivateFieldDmsInterface(String fieldName, Object value) throws Exception {
        Field privateField = dmsInterfaceImpl.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(dmsInterfaceImpl, value);


    }
}