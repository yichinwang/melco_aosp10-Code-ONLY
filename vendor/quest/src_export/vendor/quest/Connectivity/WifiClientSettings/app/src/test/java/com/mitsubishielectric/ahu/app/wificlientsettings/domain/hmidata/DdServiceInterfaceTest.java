/**
 * @file        DdServiceInterfaceTest.java
 * @brief       test class for DdServiceInterfaceTest.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.spy;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.mockito.Mockito.doThrow;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * @brief test class for DdServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, WifiClientData.class,WifiClientSettingsUtilities.class,VehicleConfigManager.class, DdControlServiceManager.class, ExtSrvManager.class})
public class DdServiceInterfaceTest {


    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    VehicleConfigManager vehicleConfigManager;

    @Mock
    DdControlServiceManager ddControlServiceManager;
    /**
     * Instance of DdServiceInterface.
     */
    @Mock
    private DdServiceInterface mDdServiceInterface;

    /**
     * Instance of IDriverDistractionModel.
     */
    @Mock
    IDriverDistractionModel mIIDriverDistractionModel;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mcontext;

    /**
     * Instance of DdServiceEventListener.
     */
    @Mock
    DdServiceEventListener mDdServiceEventListener;

    @Mock
    ExtSrvManager extSrvManager;

    /**
     * Instance of IWiFiDetailsModel.
     */
    @Mock
    private IWiFiDetailsModel mIWiFiDetailsModel;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mDdServiceInterface.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mDdServiceInterface, value);
    }

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = DdServiceInterface.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mDdServiceInterface);
    }
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        PowerMockito.mockStatic(WifiClientData.class);
        PowerMockito.mockStatic(WifiClientSettingsUtilities.class);


        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(DdControlServiceManager.getInstance()).thenReturn(ddControlServiceManager);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        mDdServiceInterface = new DdServiceInterface(mIIDriverDistractionModel);

        mDdServiceInterface.bindExtendedService(mcontext);
    }

    /**
     * @brief method to test DdServiceInterface().
     */
    @Test
    public void test_DdServiceInterface() throws Exception {
        Field field = mDdServiceInterface.getClass()
                .getDeclaredField("mDdServiceEventListener");
        field.setAccessible(true);
        field.set(mDdServiceInterface, mDdServiceEventListener);
        mDdServiceInterface = new DdServiceInterface(mIIDriverDistractionModel);
    }

    /**
     * @brief method to test onServiceConnected().
     */
    @Test
    public void test_onServiceConnected() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        ComponentName componentName = Mockito.mock(ComponentName.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        Field field = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mDdServiceInterface);
        Method method = object.getClass()
                .getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object, componentName, iBinder);
    }


    /**
     * @brief method to test onServiceDisconnected().
     */
    @Test
    public void test_onServiceDisconnected() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        ComponentName componentName = Mockito.mock(ComponentName.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        Field field = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mDdServiceInterface);
        Method method = object.getClass()
                .getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object, componentName);
    }

    @Test
    public void test_onServiceDisconnected_exception() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, RemoteException {
        ComponentName componentName = Mockito.mock(ComponentName.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        Field field = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mDdServiceInterface);
        Method method = object.getClass()
                .getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        doThrow(RemoteException.class).when(ddControlServiceManager).unsubscribe(any(),any());
        method.invoke(object, componentName);
    }

    /**
     * @brief method to test bindExtendedService().
     */
    @Test
    public void test_bindExtendedService() {
        mDdServiceInterface.bindExtendedService(mcontext);
    }

    @Test
    public void testConnectToVehicleConfigManager_null() throws Exception{
        Method method = DdServiceInterface.class.getDeclaredMethod("connectToVehicleConfigManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mDdServiceInterface, (Object) null);
    }

    @Test
    public void testConnectToVehicleConfigManager_if() throws Exception{
        when(WifiClientSettingsUtilities.getCanArchitecture()).thenReturn(WifiClientSettingsHmiConstants.CanArchitecture.ATL_MI);
        Method method = DdServiceInterface.class.getDeclaredMethod("connectToVehicleConfigManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mDdServiceInterface, mock(IBinder.class));
    }

    @Test
    public void testConnectToVehicleConfigManager_elseIf() throws Exception{
        when(WifiClientSettingsUtilities.getCanArchitecture()).thenReturn(WifiClientSettingsHmiConstants.CanArchitecture.PNET);
        Method method = DdServiceInterface.class.getDeclaredMethod("connectToVehicleConfigManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mDdServiceInterface, mock(IBinder.class));
    }

    @Test
    public void testConnectToVehicleConfigManager_else() throws Exception{
        when(WifiClientSettingsUtilities.getCanArchitecture()).thenReturn(WifiClientSettingsHmiConstants.CanArchitecture.ATL_LOW);
        Method method = DdServiceInterface.class.getDeclaredMethod("connectToVehicleConfigManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mDdServiceInterface, mock(IBinder.class));
    }

    @Test
    public void testUnBindExtendedService() throws Exception{
        setPrivateField("mBindStatus",true);
        mDdServiceInterface.unbindExtendedService(mcontext);
    }

    @Test
    public void testUnBindExtendedService_exception() throws Exception{
        setPrivateField("mBindStatus",true);
        doThrow(SecurityException.class).when(mcontext).unbindService(any());
        mDdServiceInterface.unbindExtendedService(mcontext);
    }

    @Test
    public void testGetVehicleJudgementState_if() throws Exception{
        when(WifiClientData.getCountryCode()).thenReturn(WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE);
       ERestrictionState result =  mDdServiceInterface.getVehicleJudgmentState();
    }

    @Test
    public void testGetVehicleJudgementState_else(){
        when(WifiClientData.getCountryCode()).thenReturn(WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE);
        mDdServiceInterface.getVehicleJudgmentState();
    }

    @Test
    public void test_getVehicleJudgementState_exception() throws Exception{
        doThrow(RemoteException.class).when(ddControlServiceManager).getJudgmentState(any());
        mDdServiceInterface.getVehicleJudgmentState();
    }

    @Test
    public void testOnServiceConnected_VehicleMotionServiceConnection_ifIf() throws Exception{

        Field field_mServiceConnection = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field_mServiceConnection.setAccessible(true);
        Object object = field_mServiceConnection.get(mDdServiceInterface);
        Method method = object.getClass().getDeclaredMethod("onServiceConnected",ComponentName.class,IBinder.class);
        method.setAccessible(true);
        when(extSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(mock(IBinder.class));
        when(WifiClientData.getCountryCode()).thenReturn(WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE);
        method.invoke(object,mock(ComponentName.class),mock(IBinder.class));

    }


    @Test
    public void testOnServiceConnected_VehicleMotionServiceConnection_exception() throws Exception{

        Field field_mServiceConnection = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field_mServiceConnection.setAccessible(true);
        Object object = field_mServiceConnection.get(mDdServiceInterface);
        Method method = object.getClass().getDeclaredMethod("onServiceConnected",ComponentName.class,IBinder.class);
        method.setAccessible(true);
        when(extSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(mock(IBinder.class));
        when(WifiClientData.getCountryCode()).thenReturn(WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE);
        doThrow(RemoteException.class).when(ddControlServiceManager).subscribe(any(),any());
        method.invoke(object,mock(ComponentName.class),mock(IBinder.class));

    }


    @Test
    public void testOnServiceConnected_VehicleMotionServiceConnection_ifElse() throws Exception{

        Field field_mServiceConnection = mDdServiceInterface.getClass().getDeclaredField("mServiceConnection");
        field_mServiceConnection.setAccessible(true);
        Object object = field_mServiceConnection.get(mDdServiceInterface);
        Method method = object.getClass().getDeclaredMethod("onServiceConnected",ComponentName.class,IBinder.class);
        method.setAccessible(true);
        when(extSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(mock(IBinder.class));
        WifiClientData wifiClientData = mock(WifiClientData.class);
        WifiClientData.setCountryCode(WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE);
        method.invoke(object,mock(ComponentName.class),mock(IBinder.class));

    }

}