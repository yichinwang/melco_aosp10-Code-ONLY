/**
 * @file PersonalAccountServiceTest.java
 * @brief Test case for PersonalAccountService class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountCpuCommManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountDatabase;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.PersonalAccountListenerInterface;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.PersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountService.class, PersonalAccountCpuCommManager.class, LogUtility.class, PersonalAccountDatabase.class, PersonalAccountManager.class, PackageManager.class, PackageInfo.class
        , DriverDistractionManager.class, ExtSrvManager.class, CpuComManager.class, Intent.class, VehiclePowerServiceManager.class})
public class PersonalAccountServiceTest {

    /**
     * instance of PersonalAccountService
     */
    @InjectMocks
    PersonalAccountService mPersonalAccountService;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility logUtility;

    /**
     * instance of PersonalAccountDatabase
     */
    @Mock
    PersonalAccountDatabase personalAccountDatabase;

    /**
     * instance of PersonalAccountListenerInterface
     */
    @Mock
    PersonalAccountListenerInterface mPersonalAccountListenerInterface;

    /**
     * instance of PersonalAccountServiceCallback
     */
    @Mock
    PersonalAccountServiceCallback mPersonalAccountServiceCallback;

    /**
     * instance of Intent
     */
    @Mock
    private Intent mIntent;
    /**
     * instance of SharedPreferences
     */
    @Mock
    private SharedPreferences mSharedPreferences;

    /**
     * instance of SharedPreferencesEditor
     */
    @Mock
    SharedPreferences.Editor editor;

    /**
     * instance of VehiclePowerServiceManager
     */
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * instance of PackageManager
     */
    @Mock
    PackageManager packageManager;

    /**
     * instance of PackageInfo
     */
    @Mock
    PackageInfo packageInfo;

    /**
     * instance of DriverDistractionManager
     */
    @Mock
    DriverDistractionManager dd;

    /**
     * instance of Bundle
     */
    @Mock
    Bundle mBundle;

    /**
     * instance of ExtSrvManager
     */
    ExtSrvManager extSrvManager;

    /**
     * instance of PersonalAccountCpuCommManager
     */
    @Mock
    PersonalAccountCpuCommManager personalAccountCpuCommManager;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of CpuComManager
     */
    @Mock
    CpuComManager cpuComManager;

    /**
     * @brief method to set private field
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mPersonalAccountService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPersonalAccountService, value);
    }

    /**
     * @brief method to set inner class
     */
    public Object getInnerClass(String fieldName) throws Exception {
        Field field = PersonalAccountService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mPersonalAccountService);
    }


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountDatabase.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(PackageInfo.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(PersonalAccountCpuCommManager.class);

        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> logUtility);
//        Field field = PersonalAccountService.class.getDeclaredField("mLogUtility");
//        field.setAccessible(true);
//        field.set(PersonalAccountService.class, logUtility);
        personalAccountCpuCommManager = PersonalAccountCpuCommManager.getInstance();
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(editor);
        extSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(Intent.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
        PowerMockito.when(PersonalAccountDatabase.getDatabaseInstance(mContext)).thenReturn(personalAccountDatabase);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID)).thenReturn(logUtility);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManager);
        PowerMockito.when(DriverDistractionManager.getInstance()).thenReturn(dd);
        mPersonalAccountService = new PersonalAccountService();
        setPrivateField("mLogUtility", mLogUtility);

        cpuComManager = new CpuComManager();
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
    }

    /**
     * @brief method to test onCreate().
     */
    @Test
    public void test_onCreate() throws IllegalAccessException, NoSuchFieldException {
        mPersonalAccountService.onCreate();
    }

    /**
     * @brief method to test onBind().
     */
    @Test
    public void test_onBind() {
        Bundle bundle = new Bundle();
        mIntent.putExtra("EXTRA_VALUE", "");
        when(mIntent.getExtras()).thenReturn(bundle);
        when(mIntent.getIntExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE)).thenReturn(2);
        mPersonalAccountService.onBind(mIntent);
    }

    /**
     * @brief method to test onBind() with null Intent.
     */
    @Test
    public void test_onBind_WithNullIntent() {
        Assert.assertNull(mPersonalAccountService.onBind(null));
    }

    /**
     * @brief method to test onStartCommand().
     */
    @Test
    public void test_onStartCommand() {
        mPersonalAccountService.onStartCommand(mIntent, 1, 1);

    }

    /**
     * @brief method to test onStartCommand() with null Intent.
     */
    @Test
    public void test_onStartCommand_WithNullIntent() {
        mPersonalAccountService.onStartCommand(null, 1, 1);
    }

    /**
     * @brief method to test connectToExtendedServiceManager
     */
    @Test
    public void test_connectToExtendedServiceManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.ESM_SERVICE)).thenReturn(iBinder);

        mBundle.putBinder(Const.ESM_SERVICE, iBinder);
        mIntent.putExtras(mBundle);
        Method method;
        method = mPersonalAccountService.getClass().getDeclaredMethod("connectToExtendedServiceManager", Intent.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountService, mIntent);
    }

    /**
     * @brief method to test connectToExtendedServiceManager null
     */
    @Test
    public void test_connectToExtendedServiceManagernull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        IBinder iBinder = null;
        Method method;
        method = mPersonalAccountService.getClass().getDeclaredMethod("connectToExtendedServiceManager", Intent.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountService, iBinder);
    }

    /**
     * @brief method to test onRegisteredToExtendedServiceManager
     */
    @Test
    public void test_onRegisteredToExtendedServiceManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("onRegisteredToExtendedServiceManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToVehiclePowerManager
     */
    @Test
    public void test_connectToVehiclePowerManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToVehiclePowerManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToAudioModeBinder
     */
    @Test
    public void test_connectToAudioModeBinder() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.AUDIO_MODE_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToAudioModeBinder");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToExternalInputKeyManager
     */
    @Test
    public void test_connectToExternalInputKeyManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToExternalInputKeyManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToDdControlServiceManager
     */
    @Test
    public void test_connectToDdControlServiceManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        doThrow(IllegalStateException.class).when(mPersonalAccountManager).initialiseDriverDistractionManager();
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToDdControlServiceManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToVehicleConfigManager
     */
    @Test
    public void test_connectToVehicleConfigManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        doThrow(IllegalStateException.class).when(mPersonalAccountManager).init(mContext);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToVehicleConfigManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToCpuComManager
     */
    @Test
    public void test_connectToCpuComManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.CPU_COM_SERVICE)).thenReturn(iBinder);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToCpuComManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test connectToVehicleSettingConfigManager
     */
    @Test
    public void test_connectToVehicleSettingConfigManager() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("connectToVehicleSettingConfigManager");
        method.setAccessible(true);
        method.invoke(mPersonalAccountService);

    }

    /**
     * @brief method to test onDestroy
     */

    @Test
    public void test_onDestroy() throws IllegalAccessException, NoSuchFieldException {
        mPersonalAccountService.onDestroy();
    }

    /**
     * @brief method to test initFwServiceRestartBroadcastReceiver
     */
    @Test
    public void test_initFwServiceRestartBroadcastReceiver() throws IllegalAccessException, NoSuchFieldException {
        mPersonalAccountService.initFwServiceRestartBroadcastReceiver();
    }

    /**
     * @brief method to test onServiceConnected
     */

    @Test
    public void test_esmServiceConnection() throws IllegalAccessException, NoSuchFieldException, ClassNotFoundException, NoSuchMethodException, InvocationTargetException {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.PersonalAccountService$EsmServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountService.class);
        constructor.setAccessible(true);
        Method method = innerClass.getClass()
                .getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(constructor, "", null);
    }

    /**
     * @brief method to test onAppRestart
     */
    @Test
    public void testonAppRestart_mVEhiclePowerServiceListener() throws Exception {
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief method to test onAppStop
     */

    @Test
    public void testonAppStop_mVEhiclePowerServiceListener() throws Exception {
        Field privateField = mPersonalAccountService.getClass().getDeclaredField("mOnAppStopStatus");
        privateField.setAccessible(true);
        privateField.set(mPersonalAccountService, false);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief method to test onAppStop
     */
    @Test
    public void testonAppStop_mVEhiclePowerServiceListenerelse() throws Exception {
        Field privateField = mPersonalAccountService.getClass().getDeclaredField("mOnAppStopStatus");
        privateField.setAccessible(true);
        privateField.set(mPersonalAccountService, true);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief method to test onAppResume
     */
    @Test
    public void testonAppResume_mVEhiclePowerServiceListener() throws Exception {
        doThrow(RemoteException.class).when(vehiclePowerServiceManager).resumeCompleteApp(
                PersonalAccountServiceConstants.CLASS_NAME);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief method to test onAppStart
     */
    @Test
    public void testOnAppStart_mVEhiclePowerServiceListener() throws Exception {
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief method to test mExtSrvMgnBroadcastReceiver
     */
    @Test
    public void testonReceive_mExtSrvMgnBroadcastReceiver() throws Exception {
        Intent intent = mock(Intent.class);
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, intent);
    }

    /**
     * @brief method to test mFwServicesRestartBroadcastReceiver
     */
    @Test
    public void testonReceive_mFwServicesRestartBroadcastReceiver() throws Exception {
        Intent intent = mock(Intent.class);
        Object object = getInnerClass("mFwServicesRestartBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, intent);
    }

    /**
     * @brief method to test rebindRestartedFwService
     */

    @Test
    public void test_rebindRestartedFwService() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Intent intent = mock(Intent.class);
        Bundle mBundle = mock(Bundle.class);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager
                .getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(iBinder);
        mBundle.putBinder(Const.VEHICLE_POWER_SERVICE, iBinder);

        intent.putExtras(mBundle);
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("rebindRestartedFwService", Intent.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountService, intent);
    }

    /**
     * @brief method to test rebindRestartedFwService null
     */
    @Test
    public void test_rebindRestartedFwServicebinder() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Intent intent = null;
        Method method = mPersonalAccountService.getClass()
                .getDeclaredMethod("rebindRestartedFwService", Intent.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountService, intent);
    }

}