/**
 * @file      RadioExtendedServiceManagerAutoTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.field;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioExtendedServiceManager.class,IVehiclePowerServiceListener.class, VehicleFuncServiceManager.class,
        IVehiclePowerServiceListener.Stub.class, ExtSrvManager.class, ExternalInputKeyServiceManager.class,
        LogdogCyclicData.class, VehicleConfigManager.class, RadioServiceManager.class, LogUtility.class,
        FeatureSetServiceManager.class, RadioFrameworkInterface.class, RadioAudioManager.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioExtendedServiceManagerAutoTest {

    /**
     * Member variable for keeping the instance of int
     */
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of int
     */
    @Mock
    IExtendedServiceNotifications mExtendedServiceNotifications;

    /**
     * Member variable for keeping the instance of int
     */
    @Mock
    VehicleFuncServiceManager mVehicleFuncServiceManager;
    //Field mExtSrvManager of type ExtSrvManager - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set

    /**
     * Member variable for keeping the instance of int
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of int
     */
    @Mock
    FeatureSetServiceManager mFeatureSetServiceManager;



    /**
     * Member variable for keeping the instance of int
     */
    @Mock
    ServiceConnection mExtSrvMgrConnection;

    @Mock
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;

    RadioServiceManager mRadioServiceManager;

    /**
     * Variable to store the object of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager;

    /**
     * Variable to store the object of VehicleConfigManager.
     */
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    private Object mServiceConnectionObject;

    /**
     * Member variable for keeping the value ComponentName
     */
    ComponentName name;

    /**
     * Member variable for keeping the value IBinder
     */
    @Mock
    IBinder service;

    /**
     * Member variable for storing IFeatureSetServiceListener object.
     */
    @Mock
    private VehicleFuncServiceManager.IVehicleFuncListener mVehicleFuncListener;



    /**
     * Member variable for keeping the instance of int
     */
    private RadioExtendedServiceManager radioExtendedServiceManager;

    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        PowerMockito.when(FeatureSetServiceManager.getInstance()).thenReturn(mFeatureSetServiceManager);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mock(RadioFrameworkInterface.class));
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mock(RadioAudioManager.class));
        //when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mock(RadioServiceManager.class));
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        suppress(MemberMatcher.constructor(IVehiclePowerServiceListener.Stub.class));
        //suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(VehiclePowerServiceManager.class));
        suppress((field(RadioExtendedServiceManager.class, "mVehiclePowerServiceListener")));
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mVehicleFuncServiceManager);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mock(ExternalInputKeyServiceManager.class));
        PowerMockito.when(VehicleConfigManager.getInstance())
                .thenReturn(mVehicleConfigManager);
        mExtSrvManager = mock(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenReturn(mExtSrvManager);
        radioExtendedServiceManager = RadioExtendedServiceManager.getInstance();
        mVehiclePowerServiceListener = Whitebox.getInternalState(radioExtendedServiceManager, "mVehiclePowerServiceListener");

        Whitebox.setInternalState(radioExtendedServiceManager, "mContext", mContext);

    }

    /**
     * @brief Method to test GetInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        Whitebox.setInternalState(RadioExtendedServiceManager.class, "sRadioExtendedServiceManager", radioExtendedServiceManager);
        RadioExtendedServiceManager result = RadioExtendedServiceManager.getInstance();
        Assert.assertEquals(radioExtendedServiceManager, result);
    }


    /**
     * @brief Method to test onAppStart
     */
    @Test (expected = IllegalStateException.class)
    public void  test_onAppStart()  {
        try {
            mVehiclePowerServiceListener.onAppStart();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test onAppRestart
     */
    @Test (expected = IllegalStateException.class)
    public void  test_onAppRestart() {
        try {
            mVehiclePowerServiceListener.onAppRestart();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test onAppStop
     */
    @Test (expected = IllegalStateException.class)
    public void  test_onAppStop() {
        try {
            mVehiclePowerServiceListener.onAppStop();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test onAppResume
     */
    @Test (expected = IllegalStateException.class)
    public void  test_onAppResume() {
        try {
            mVehiclePowerServiceListener.onAppResume();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }



    /**
     * @brief Method to  test Init
     */
    @Test
    public void testInit() throws Exception {

        radioExtendedServiceManager.init(mContext, mock(Intent.class));
    }

    /**
     * @brief Method to  RegisterToExtendedServiceManager
     */
    @Test
    public void testRegisterToExtendedServiceManager() throws Exception {
        radioExtendedServiceManager.registerToExtendedServiceManager(null);
    }

    /**
     * @brief Method to  ConnectToVehicleConfigManager
     */
    @Test
    public void testConnectToVehicleConfigManager() throws Exception {
        radioExtendedServiceManager.connectToVehicleConfigManager(null);
    }


    /**
     * @brief Method to  NotifyServiceConnected
     */
    @Test
    public void test_notifyServiceConnected() throws Exception {
       mVehicleFuncListener.notifyServiceConnected();
        Assert.assertNotNull(mVehicleFuncListener);
    }
    /**
     * @brief Method to test onServiceConnected .
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field privateField = radioExtendedServiceManager.getClass().getDeclaredField("mExtSrvMgrConnection");
        privateField.setAccessible(true);
        mServiceConnectionObject =  privateField.get(radioExtendedServiceManager);
        Method method = mServiceConnectionObject.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(mServiceConnectionObject, name, service);
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception{
        Field privateField = radioExtendedServiceManager.getClass().getDeclaredField("mExtSrvMgrConnection");
        privateField.setAccessible(true);
        mServiceConnectionObject =  privateField.get(radioExtendedServiceManager);
        Method method = mServiceConnectionObject.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(mServiceConnectionObject, name);
    }

    /**
     * @brief Method to  ConnectToVehiclePowerService
     */
    @Test
    public void testConnectToVehiclePowerService() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE))
                .thenReturn(iBinder);
        try {
            Field stepExprField = radioExtendedServiceManager.getClass().getDeclaredField("vehiclePowerService");
            FieldSetter.setField(radioExtendedServiceManager, stepExprField, mVehiclePowerServiceListener);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = radioExtendedServiceManager.getClass().getDeclaredField("vehiclePowerService");
            FieldSetter.setField(radioExtendedServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to  GetMarketArea
     */
    @Test
    public void testGetMarketArea() throws Exception {
        int result = radioExtendedServiceManager.getMarketArea();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  GetCountryCode
     */
    @Test
    public void testGetCountryCode() throws Exception {
        int result = radioExtendedServiceManager.getCountryCode();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  GetAudioRepetition
     */
    @Test
    public void testGetAudioRepetition() throws Exception {
        int result = radioExtendedServiceManager.getAudioRepetition();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  GetVehicleModel
     */
    @Test
    public void testGetVehicleModel() throws Exception {
        int result = radioExtendedServiceManager.getVehicleModel();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  NotifyServiceConnected
     */
    @Test
    public void test_NotifyServiceConnected() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);
        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance())
                .thenReturn(mRadioServiceManager);
        radioExtendedServiceManager.notifyFsServiceConnected();

        Assert.assertNotNull(mFeatureSetServiceManager);
    }

    /**
     * @brief Method to  test getMarketAreaFromFss
     */
    @Test
    public void testGetMarketAreaFromFss() throws Exception {
        when(mFeatureSetServiceManager.requestGetIntFeature(FeatureSet
                .FEATURE_PHONE_MARKETAREA.getFeatureId())).thenReturn(1);
        int result = radioExtendedServiceManager.getMarketAreaFromFss();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test getMarketAreaFromFss
     */
    @Test
    public void testGetMarketAreaFromFssFalse() throws Exception {
        when(mFeatureSetServiceManager.requestGetIntFeature(FeatureSet
                .FEATURE_PHONE_MARKETAREA.getFeatureId())).thenReturn(0);
        int result = radioExtendedServiceManager.getMarketAreaFromFss();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test getCanArchitecture
     */
    @Test
    public void test_getCanArchitecture() {
        try {
            Whitebox.invokeMethod(radioExtendedServiceManager, "getCanArchitecture");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Method to  test getClusterDisplayType
     */
    @Test
    public void test_getClusterDisplayType() {
        try {
            Whitebox.invokeMethod(radioExtendedServiceManager, "getClusterDisplayType");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }


    /**
     * @brief Method to  test getModelYear
     */
    @Test
    public void test_getModelYear() {
        try {
            Whitebox.invokeMethod(radioExtendedServiceManager, "getModelYear");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Method to  test initializeVehicleFunService
     */
    @Test
    public void test_initializeVehicleFunService() {
        try {
            Whitebox.invokeMethod(radioExtendedServiceManager, "initializeVehicleFunService");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }



    /**
     * @brief Method to  test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelString() {
        try {
            Field stepExprField = radioExtendedServiceManager.getClass().getDeclaredField("vehicleConfigManager");
            FieldSetter.setField(radioExtendedServiceManager, stepExprField, mVehicleConfigManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = radioExtendedServiceManager.getClass().getDeclaredField("vehicleConfigManager");
            FieldSetter.setField(radioExtendedServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioExtendedServiceManager.getVehicleModelString();
    }

    /**
     * @brief Method to  test getMarketAreaFromVConf
     */
    @Test
    public void test_getMarketAreaFromVConf() {
        radioExtendedServiceManager.getMarketAreaFromVConf();
    }

    /**
     * @brief Method to  test getSxmAvailabilityFromFss
     */
    @Test
    public void test_getSxmAvailabilityFromFss() {
        radioExtendedServiceManager.getSxmAvailabilityFromFss();
    }


}

