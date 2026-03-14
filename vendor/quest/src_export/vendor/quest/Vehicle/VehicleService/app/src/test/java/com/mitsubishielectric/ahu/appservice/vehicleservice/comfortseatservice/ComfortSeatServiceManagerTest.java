/**
 * @file       ComfortSeatServiceManagerTest.java
 * @brief      This file contains the Junit test cases for ComfortSeatServiceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.util.Log;

//import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.TelematicsClimateSettingRequest;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for comfortSeatServiceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ComfortSeatFormatter.class,ComfortSeatCache.class, FeatureSetServiceManager.class,ScreenConfig.class,
        VehicleCpuComManager.class, VehiclePwrManager.class,Context.class, ISystemStateListener.class,ComfortShortcutOption.class,
        AbstractCommand.class,PersonalAccountSettingsManager.class,ClimatePopUpController.class})
@Config(manifest= Config.NONE)
public class ComfortSeatServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of VehicleCpuComManager
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Variable to store object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store object of RemoteCallbackList
     */
    @Mock
    RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList;

    /**
     * Variable to store object of RemoteCallbackList
     */
    HashMap<Integer, RemoteCallbackList> mPropertyRemoteCallbackMap = new HashMap<Integer,
            RemoteCallbackList>();

    /**
     * Variable to store object of FeatureSetServiceManager
     */
    @Mock
    FeatureSetServiceManager featureSetServiceManager;

    /**
     * Variable to store object of ComfortSeatServiceManager
     */
    ComfortSeatServiceManager comfortSeatServiceManager;

    /**
     * Instance of class
     */
    @Mock
    ClimatePopUpController mClimatePopUpController;

    /**
     * Instance of class
     */
    @Mock
    Util mUtil;

    /**
     * Instance of class
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Instance of class
     */
    ComfortSeatFormatter mComfortSeatFormatter;

    /**
     * Variable to store mock object of TelematicsClimateSettingRequest
     */
    @Mock
    TelematicsClimateSettingRequest mTelematicsClimateSettingRequest;

    @Mock
    IComfortSeatServiceListener iComfortSeatServiceListener;

    ConcurrentHashMap<Integer, Object> featureAvailableMap;
    ArrayList<ComfortShortcutOption> mComfortShortcutList;
    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = comfortSeatServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(comfortSeatServiceManager, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = comfortSeatServiceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        when(remoteCallbackList.beginBroadcast()).thenReturn(2);

        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);

        featureAvailableMap=new ConcurrentHashMap<>();
        featureAvailableMap.put(102,true);
        featureAvailableMap.put(106,true);
        when(featureSetServiceManager.getComfortFeatureMap()).thenReturn(featureAvailableMap);

        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);

        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(PersonalAccountSettingsManager.class));

          mComfortSeatFormatter = PowerMockito.mock(ComfortSeatFormatter.class);

        whenNew(ComfortSeatFormatter.class).withNoArguments().thenReturn(mComfortSeatFormatter);

        comfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        PowerMockito.mockStatic(ClimatePopUpController.class);
        when(ClimatePopUpController.getInstance()).thenReturn(mClimatePopUpController);

      setPrivateField("mComfortSeatFormatter",mComfortSeatFormatter);

      setPrivateField("mContext",mContext);
      setPrivateField("mUtil",mUtil);


        mPropertyRemoteCallbackMap.put(100,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(108,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(111,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(102,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(105,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(109,remoteCallbackList);
        mPropertyRemoteCallbackMap.put(112,remoteCallbackList);
        setPrivateField("mPropertyRemoteCallbackMap",mPropertyRemoteCallbackMap);
        when(remoteCallbackList.getBroadcastItem(anyInt())).thenReturn(iComfortSeatServiceListener);

        PackageManager pm= mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);

         mComfortShortcutList =PowerMockito.mock(ArrayList.class);
        setPrivateField("mComfortShortcutList",mComfortShortcutList);



    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        ComfortSeatServiceManager result = ComfortSeatServiceManager.getInstance();
        Assert.assertEquals(comfortSeatServiceManager, result);
    }

    /**
     * @brief Method to test notifyScreenOff
     */
    @Test
    public void testnotifyScreenOff() throws Exception {
         comfortSeatServiceManager.notifyScreenOff(1);

    }

    /**
     * @brief Method to test notifyDriverDistractionStatus
     */
    @Test
    public void testNotifyDriverDistractionStatus() throws Exception {
        comfortSeatServiceManager.notifyDriverDistractionStatus(102,0);

    }

    /**
     * @brief Method to test setContext
     */
    @Test
    public void testSetContext() throws Exception {
        comfortSeatServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test getDrvAvailability
     */
    @Test
    public void testGetDrvAvailability() throws Exception {
        comfortSeatServiceManager.getDrvAvailability();
    }

    /**
     * @brief Method to test getPsgAvailability
     */
    @Test
    public void testGetPsgAvailability() throws Exception {

        when(featureSetServiceManager.getComfortFeatureMap()).thenReturn(featureAvailableMap);
        comfortSeatServiceManager.getPsgAvailability();
    }

    /**
     * @brief Method to test getDrvHeatedSeatConstant
     */
    @Test
    public void testGetDrvHeatedSeatConstant() throws Exception {
        comfortSeatServiceManager.getDrvHeatedSeatConstant();
    }

    /**
     * @brief Method to test getDrvVentedSeatConstant
     */
    @Test
    public void testGetDrvVentedSeatConstant() throws Exception {
        comfortSeatServiceManager.getDrvVentedSeatConstant();
    }

    /**
     * @brief Method to test getPsgHeatedSeatConstant
     */
    @Test
    public void testGetPsgHeatedSeatConstant() throws Exception {
        comfortSeatServiceManager.getPsgHeatedSeatConstant();
    }

    /**
     * @brief Method to test getPsgVentedSeatConstant
     */
    @Test
    public void testGetPsgVentedSeatConstant() throws Exception {
        comfortSeatServiceManager.getPsgVentedSeatConstant();
    }

    /**
     * @brief Method to test subscribeComfortSeatListener
     */
    @Test
    public void testSubscribeComfortSeatListener() throws Exception {
        IComfortSeatServiceListener comfortSeatServiceListener = mock(IComfortSeatServiceListener.class);

        RemoteCallbackList<IComfortSeatServiceListener> callBackMap =PowerMockito.mock(RemoteCallbackList.class);


         setPrivateField("mCallBackMap",callBackMap);
        comfortSeatServiceManager.subscribeComfortSeatListener(comfortSeatServiceListener);
    }

    /**
     * @brief Method to test unsubscribeComfortSeatListener
     */
    @Test
    public void testUnsubscribeComfortSeatListener() throws Exception {
        IComfortSeatServiceListener comfortSeatServiceListener = mock(IComfortSeatServiceListener.class);
        comfortSeatServiceManager.unsubscribeComfortSeatListener(comfortSeatServiceListener);
    }

    /**
     * @brief Method to test subscribeComfortSeatPropertyListener
     */
    @Test
    public void testSubscribeComfortSeatPropertyListener() throws Exception {


        IComfortSeatServiceListener comfortSeatServiceListener = mock(IComfortSeatServiceListener.class);

        comfortSeatServiceManager.subscribeComfortSeatPropertyListener(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                comfortSeatServiceListener);

    }

    /**
     * @brief Method to test unsubscribeComfortSeatPropertyListener
     */
    @Test
    public void testUnsubscribeComfortSeatPropertyListener() throws Exception {
        IComfortSeatServiceListener comfortSeatServiceListener = mock(IComfortSeatServiceListener.class);
        comfortSeatServiceManager.unsubscribeComfortSeatPropertyListener(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                comfortSeatServiceListener);
    }

    /**
     * @brief Method to test getHeatedSeatStatus
     */
    @Test
    public void testGetHeatedSeatStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setHeatedSeatStatus
     */
    @Test
    public void testSetHeatedSeatStatus() throws Exception {
        comfortSeatServiceManager.setHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

        when(mUtil.isPNetArchitecture()).thenReturn(false);


        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);

        comfortSeatServiceManager.setHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

        when(featureSetServiceManager.getComfortIntFeature(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .PASS_VENTED_SEAT_LEVELS)).thenReturn(1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        comfortSeatServiceManager.setHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setHeatedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);
    }

    /**
     * @brief Method to test getHeatedSeatErrorStatus
     */
    @Test
    public void testGetHeatedSeatErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getHeatedSeatErrorStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getHeatedSeatWorkingCondition
     */
    @Test
    public void testGetHeatedSeatWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        boolean result =
                comfortSeatServiceManager.getHeatedSeatWorkingCondition();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getVentedSeatStatus
     */
    @Test
    public void testGetVentedSeatStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test updateSeatShortcutStatus
     */
    @Test
    public void testUpdateSeatShortcutStatus() throws Exception {
        setPrivateField("mComfortShortcutList",mComfortShortcutList);
        comfortSeatServiceManager.updateSeatShortcutStatus(100,0,true);
    }

    /**
     * @brief Method to test setVentedSeatStatus
     */
    @Test
    public void testSetVentedSeatStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }

        comfortSeatServiceManager.setVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

        when(mUtil.isPNetArchitecture()).thenReturn(false);


        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);

        comfortSeatServiceManager.setVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

        when(featureSetServiceManager.getComfortIntFeature(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .PASS_VENTED_SEAT_LEVELS)).thenReturn(1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        comfortSeatServiceManager.setVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setVentedSeatStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);
    }

    /**
     * @brief Method to test getVentedSeatErrorStatus
     */
    @Test
    public void testGetVentedSeatErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getVentedSeatErrorStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getHeatedSeatFlStatus
     */
    @Test
    public void testGetVentedSeatWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        boolean result =
                comfortSeatServiceManager.getVentedSeatWorkingCondition();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getHeatedSteeringStatus
     */
    @Test
    public void testGetHeatedSteeringStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getHeatedSteeringStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setHeatedSteeringStatus
     */
    @Test
    public void testSetHeatedSteeringStatus() throws Exception {

        comfortSeatServiceManager.setHeatedSteeringStatus(ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

        when(mUtil.isPNetArchitecture()).thenReturn(false);


        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);

        comfortSeatServiceManager.setHeatedSteeringStatus(ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setHeatedSteeringStatus(ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);
         when(featureSetServiceManager.getComfortIntFeature(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                .PASS_VENTED_SEAT_LEVELS)).thenReturn(1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        comfortSeatServiceManager.setHeatedSteeringStatus(ComfortSeatInterfaceConstants.VentedSeatStatus.OFF,true);

        comfortSeatServiceManager.setHeatedSteeringStatus(ComfortSeatInterfaceConstants.VentedSeatStatus.LEVEL_ONE,true);

    }

    /**
     * @brief Method to test getHeatedSteeringErrorStatus
     */
    @Test
    public void testGetHeatedSteeringErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getHeatedSteeringErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getHeatedSteeringWorkingCondition
     */
    @Test
    public void testGetHeatedSteeringWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        boolean result =
                comfortSeatServiceManager.getHeatedSteeringWorkingCondition();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getDriverSide
     */
    @Test
    public void testGetDriverSide() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatFeatureValueMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getSeatDriverSide();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getHeatedSeatLevel
     */
    @Test
    public void testGetHeatedSeatLevel() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance().getComfortSeatCacheMap();
            comfortSeatFeatureValueMap.put(14, 2);
            Field stepExprField = featureSetServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(featureSetServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        when(featureSetServiceManager.getComfortIntFeature(anyInt())).thenReturn(2);
        int result = comfortSeatServiceManager.getHeatedSeatLevel(0);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test getVentedSeatLevel
     */
    @Test
    public void testGetVentedSeatLevel() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            comfortSeatFeatureValueMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS, 2);
            Field stepExprField = featureSetServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(featureSetServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        when(featureSetServiceManager.getComfortIntFeature(anyInt())).thenReturn(2);
        int result = comfortSeatServiceManager.getVentedSeatLevel(0);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test getHeatedSteeringWheelLevel
     */
    @Test
    public void testGetHeatedSteeringWheelLevel() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            comfortSeatFeatureValueMap.put(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS, 2);
            Field stepExprField = featureSetServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(featureSetServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        when(featureSetServiceManager.getComfortIntFeature(anyInt())).thenReturn(2);
        int result = comfortSeatServiceManager.getHeatedSteeringWheelLevel();
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void testGetVehicleModel() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = comfortSeatServiceManager.getVehicleModel();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test notifyHeatedSeatStatus
     */
    @Test
    public void testNotifyHeatedSeatStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
    }

    /**
     * @brief Method to test notifyHeatedSeatErrorStatus
     */
    @Test
    public void testNotifyHeatedSeatErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyHeatedSeatErrorStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                0);

    }

    /**
     * @brief Method to test notifyHeatedSeatWorkingCondition
     */
    @Test
    public void testNotifyHeatedSeatWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyHeatedSeatWorkingCondition(true);

    }

    /**
     * @brief Method to test notifyVentedSeatStatus
     */
    @Test
    public void testNotifyVentedSeatStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
    }

    /**
     * @brief Method to test isSeatFailedStatus
     */
    @Test
    public void testIsSeatFailedStatus() throws Exception {
        for (int i=100;i<109;i++) {
            comfortSeatServiceManager.isSeatFailedStatus(i);
        }
    }

    /**
     * @brief Method to test updateShortcutWidgetId
     */
    @Test
    public void testUpdateShortcutWidgetId() throws Exception {
        ArrayList<ComfortShortcutOption> mComfortShortcutList=new ArrayList<>();
        setPrivateField("mComfortShortcutList",mComfortShortcutList);
            comfortSeatServiceManager.updateShortcutWidgetId(102,2);

    }

    /**
     * @brief Method to test notifyVentedSeatErrorStatus
     */
    @Test
    public void testNotifyVentedSeatErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyVentedSeatErrorStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                0);

    }

    /**
     * @brief Method to test notifyVentedSeatWorkingCondition
     */
    @Test
    public void testNotifyVentedSeatWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyVentedSeatWorkingCondition(true);

    }

    /**
     * @brief Method to test notifyHeatedSteeringStatus
     */
    @Test
    public void testNotifyHeatedSteeringStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
    }

    /**
     * @brief Method to test notifyHeatedSteeringErrorStatus
     */
    @Test
    public void testNotifyHeatedSteeringErrorStatus() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyHeatedSteeringErrorStatus(0);

    }

    /**
     * @brief Method to test notifyHeatedSteeringWorkingCondition
     */
    @Test
    public void testNotifyHeatedSteeringWorkingCondition() throws Exception {
        try {
            ConcurrentMap comfortSeatFeatureValueMap = ComfortSeatCache.getInstance()
                    .getComfortSeatCacheMap();
            Field stepExprField = comfortSeatServiceManager.getClass().getDeclaredField("mComfortFeatureMap");
            FieldSetter.setField(comfortSeatServiceManager, stepExprField, comfortSeatFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        comfortSeatServiceManager.notifyHeatedSteeringWorkingCondition(true);

    }

    /**
     * @brief Method to test getComfortShortcutFeatureId.
     * @throws Exception : exception
     */
    @Test
    public void testGetComfortShortcutFeatureId() throws Exception {

        for(int i=100;i<110;i++) {
            comfortSeatServiceManager.getComfortShortcutFeatureId(i);
        }

    }

    /**
     * @brief Method to test getComfortSeatMaxLevel.
     * @throws Exception : exception
     */
    @Test
    public void testGetComfortSeatMaxLevel() throws Exception {

        for(int i=2000;i<2010;i++) {
            comfortSeatServiceManager.getComfortSeatMaxLevel(i);
        }

    }

    /**
     * @brief Method to test getComfortSeatMaxLevel.
     * @throws Exception : exception
     */
    @Test
    public void testGetComfortSeatStatus() throws Exception {
        for (int i = 2000; i < 2010; i++) {
            comfortSeatServiceManager.getComfortSeatStatus(i);
        }
    }

    /**
     * @brief Method to test handleMessage.
     * @throws Exception : exception
     */
    @Test
    public void testhandleMessage() throws Exception {



        Message message=mock(Message.class);
        Bundle bundle=mock(Bundle.class);
        when(message.getData()).thenReturn(bundle);

        when(bundle.getInt("kind")).thenReturn(100);

        Class<?> innerclass= Class.forName("com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager$ComfortSeatNotificationHandler");
        Constructor<?> constructor=innerclass.getDeclaredConstructor();

        constructor.setAccessible(true);

        Object object=constructor.newInstance();



            RemoteCallbackList<IComfortSeatServiceListener> callBackMap =
                   mock(RemoteCallbackList.class);

          when(callBackMap.beginBroadcast()).thenReturn(1);

        IComfortSeatServiceListener comfortSeatServiceListener = mock(IComfortSeatServiceListener.class);
        when(callBackMap.getBroadcastItem(0)).thenReturn(comfortSeatServiceListener);



        Method method1=object.getClass().getDeclaredMethod("setCallbackListener",RemoteCallbackList.class);

        method1.setAccessible(true);

        method1.invoke(object,callBackMap);
        Method method=object.getClass().getDeclaredMethod("handleMessage",Message.class);
            //comfortSeatServiceManager.handleMessage(message);
        method.setAccessible(true);
        method.invoke(object,message);
        for(int i = 101; i <2010; i++) {
            when(bundle.getInt("kind")).thenReturn(i);
            method.invoke(object, message);
            if (i == 112) {
                i = 2004;
            }
        }
    }

    /**
     * @brief Method to test getNextLevel.
     * @throws Exception : exception
     */
    @Test
    public void testgetNextLevel() throws Exception {
        Method method=comfortSeatServiceManager.getClass().getDeclaredMethod("getNextLevel",int.class,int.class);

        method.setAccessible(true);
        method.invoke(comfortSeatServiceManager,0,0);
        method.invoke(comfortSeatServiceManager,1,1);


    }

    /**
     * @brief Method to test getLevelTwoNextMode.
     * @throws Exception : exception
     */
    @Test
    public void testgetLevelTwoNextMode() throws Exception {
        Method method=comfortSeatServiceManager.getClass().getDeclaredMethod("getLevelTwoNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortSeatServiceManager,0);
    }

    /**
     * @brief Method to test getLevelTwoNextMode with current mode three and default case.
     * @throws Exception : exception
     */
    @Test
    public void test_getLevelTwoNextMode_currentModeThree() throws Exception {
        Method method = setPrivateMethod("getLevelTwoNextMode", int.class);
        method.invoke(comfortSeatServiceManager, 3);
        method.invoke(comfortSeatServiceManager, 12);
    }


    /**
     * @brief Method to test setShortcutDriverHeatedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testsetShortcutDriverHeatedSeatStatus() throws Exception {
       //comfortSeatServiceManager.setShortcutDriverHeatedSeatStatus(0,1,0);


    }

    /**
     * @brief Method to test setShortcutDriverVentedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testsetShortcutDriverVentedSeatStatus() throws Exception {
        //comfortSeatServiceManager.setShortcutDriverVentedSeatStatus(0,1,0);


    }

    /**
     * @brief Method to test setShortcutPassengerHeatedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testsetShortcutPassengerHeatedSeatStatus() throws Exception {
        //comfortSeatServiceManager.setShortcutPassengerHeatedSeatStatus(0,1,0);


    }

    /**
     * @brief Method to test setShortcutPassengerVentedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testsetShortcutPassengerVentedSeatStatus() throws Exception {
        //comfortSeatServiceManager.setShortcutPassengerVentedSeatStatus(0,1,0);


    }

    /**
     * @brief Method to test getLevelOneNextMode.
     * @throws Exception : exception
     */
    @Test
    public void test_getLevelOneNextMode() throws Exception {
        int nextMode = (int) setPrivateMethod("getLevelOneNextMode", int.class)
                .invoke(comfortSeatServiceManager,12);
        Assert.assertEquals(0, nextMode);
    }

    /**
     * @brief Method to test getLevelOneNextMode with current mode less than or equal to zero.
     * @throws Exception : exception
     */
    @Test
    public void test_getLevelOneNextMode_currentModeZero() throws Exception {
        int nextMode = (int) setPrivateMethod("getLevelOneNextMode", int.class)
                .invoke(comfortSeatServiceManager,0);
        Assert.assertEquals(3, nextMode);
    }

    /**
     * @brief Method to test getNextMode.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextMode() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextMode", int.class, int.class)
                .invoke(comfortSeatServiceManager,3, 1);
        Assert.assertEquals(2, nextMode);
    }

    /**
     * @brief Method to test getLevelOneNextMode with current mode less than or equal to zero.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextMode_currentModeZero() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextMode", int.class, int.class)
                .invoke(comfortSeatServiceManager,0, 1);
        Assert.assertEquals(1, nextMode);
    }


    /**
     * @brief Method to test getNextSteeringLevel.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextSteeringLevel() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextSteeringLevel", int.class, int.class)
                .invoke(comfortSeatServiceManager,0, 1);
        Assert.assertEquals(1, nextMode);
    }

    /**
     * @brief Method to test getNextSteeringLevel with maxLevel two.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextSteeringLevel_maxLevelTwo() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextSteeringLevel", int.class, int.class)
                .invoke(comfortSeatServiceManager,0, 2);
        Assert.assertEquals(3, nextMode);
    }

    /**
     * @brief Method to test getNextSeatLevel.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextSeatLevel() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextSeatLevel", int.class, int.class)
                .invoke(comfortSeatServiceManager,0, 2);
        Assert.assertEquals(3, nextMode);
    }

    /**
     * @brief Method to test getNextSeatLevel with maxLevel one.
     * @throws Exception : exception
     */
    @Test
    public void test_getNextSeatLevel_maxLevelOne() throws Exception {
        int nextMode = (int) setPrivateMethod("getNextSeatLevel", int.class, int.class)
                .invoke(comfortSeatServiceManager,0, 1);
        Assert.assertEquals(3, nextMode);
    }

    /**
     * @brief Method to test getComfortSeatWorkingCondition.
     */
    @Test
    public void test_getComfortSeatWorkingCondition() {
        boolean workingStatus = comfortSeatServiceManager.getComfortSeatWorkingCondition();
        Assert.assertFalse(workingStatus);
    }

    /**
     * @brief Method to test getNextLevelSeatValue.
     */
    @Test
    public void test_getNextLevelSeatValue() {
        for (int i =100; i < 109; i++) {
            int nextLevelValue = comfortSeatServiceManager.getNextLevelSeatValue(i);
           // Assert.assertEquals(-1, nextLevelValue);
        }
    }


    /**
     * @brief Method to test setNextLevelSeatValue.
     */
    @Test
    public void test_setNextLevelSeatValue() {
        for (int i =100; i < 107; i++) {
            comfortSeatServiceManager.setNextLevelSeatValue(i, 1);
        }
    }

    /**
     * @brief Method to test handleSeatChangeOnPopup.
     */
    @Test
    public void test_handleSeatChangeOnPopup() throws Exception {
        for (int i =100; i <+ 107; i++) {
            setPrivateMethod("handleSeatChangeOnPopup", int.class, int.class, int.class,
                    boolean.class).invoke(comfortSeatServiceManager,i, 2, 1, true);
        }
    }

    /**
     * @brief Method to test handleSeatChangeOnPopup with vented heat status greater than heated.
     */
    @Test
    public void test_handleSeatChangeOnPopup_ventedGreaterThanHeated() throws Exception {
       Method method = setPrivateMethod("handleSeatChangeOnPopup", int.class, int.class, int.class,
                    boolean.class);
       method.invoke(comfortSeatServiceManager,104, 2, 3, true);
       method.invoke(comfortSeatServiceManager,106, 2, 3, true);
    }

    /**
     * @brief Method to test getComfortSeatFeatureValues.
     */
    @Test
    public void test_getComfortSeatFeatureValues() {
        comfortSeatServiceManager.getComfortSeatFeatureValues();
    }

    /**
     * @brief Method to test notifyComfortAvailabilityComplete.
     */
    @Test
    public void test_notifyComfortAvailabilityComplete() {
        comfortSeatServiceManager.notifyComfortAvailabilityComplete();
    }

    /**
     * @brief Method to test setShortcutScreenVisible.
     */
    @Test
    public void test_setShortcutScreenVisiblee() {
        comfortSeatServiceManager.setShortcutScreenVisible(true);
    }

    /**
     * @brief Method to test getDriverDistractionStatus.
     */
    @Test
    public void test_getDriverDistractionStatus() {
        boolean driverDistractionStatusStatus = comfortSeatServiceManager.getDriverDistractionStatus();
        Assert.assertFalse(driverDistractionStatusStatus);
    }


    /**
     * @brief Method to test getComfortFeatureAvailability.
     */
    @Test
    public void test_getComfortFeatureAvailability() {
        comfortSeatServiceManager.getComfortFeatureAvailability();
    }

    /**
     * @brief Method to test notifyStatusBarHeatedSeatStatus.
     */
    @Test
    public void test_notifyStatusBarHeatedSeatStatus() {
        comfortSeatServiceManager.notifyStatusBarHeatedSeatStatus(12, 1);
    }

    /**
     * @brief Method to test notifyStatusBarVentedSeatStatus.
     */
    @Test
    public void test_notifyStatusBarVentedSeatStatus() {
        comfortSeatServiceManager.notifyStatusBarVentedSeatStatus(12, 1);
    }

    /**
     * @brief Method to test notifyShortcutSteeringWheelStatus.
     */
    @Test
    public void test_notifyShortcutSteeringWheelStatus() {
        comfortSeatServiceManager.notifyShortcutSteeringWheelStatus(12, 1, true);
    }

    /**
     * @brief Method to test notifyShortcutHeatedSeatStatus.
     */
    @Test
    public void test_notifyShortcutHeatedSeatStatus() {
        comfortSeatServiceManager.notifyShortcutHeatedSeatStatus(12, 1, true);
    }

    /**
     * @brief Method to test updateInitialListToHmi with context null.
     */
    @Test
    public void test_updateInitialListToHmi_contextNull() throws Exception {
        setPrivateField("mContext", null);
        comfortSeatServiceManager.updateInitialListToHmi();
    }

    /**
     * @brief Method to test updateAppWidgetIds.
     */
    @Test
    public void test_updateAppWidgetIds() {
        comfortSeatServiceManager.updateAppWidgetIds(new int[] {1,8});
    }

    /**
     * @brief Method to test getCanArchitecture.
     */
    @Test
    public void test_getCanArchitecture() throws Exception {
        comfortSeatServiceManager.getCanArchitecture();
    }

    /**
     * @brief Method to test isComfortSeatShortcutKind.
     * @throws Exception : exception
     */
    @Test
    public void test_isComfortSeatShortcutKinde() throws Exception {
        boolean nextMode = (boolean) setPrivateMethod("isComfortSeatShortcutKind", int.class)
                .invoke(comfortSeatServiceManager,2000);
        Assert.assertTrue(nextMode);
    }

    /**
     * @brief Method to test deleteComfortShortCut.
     */
    @Test
    public void test_deleteComfortShortCut() {
        comfortSeatServiceManager.deleteComfortShortCut(new int[] {1,8});
    }

    /**
     * @brief Method to test getUpdatedShortcutListItem.
     * @throws Exception : exception
     */
    @Test
    public void test_getUpdatedShortcutListItem() throws Exception {
        ComfortShortcutOption comfortShortcutOption = (ComfortShortcutOption) setPrivateMethod(
                "getUpdatedShortcutListItem", int.class, int.class)
                .invoke(comfortSeatServiceManager,12, 1);
        Assert.assertNull(comfortShortcutOption);
    }

    /**
     * @brief Method to test getTempDriverSide.
     */
    @Test
    public void test_getTempDriverSide() {
        comfortSeatServiceManager.getTempDriverSide();
    }

    /**
     * @brief Method to test getSeatWidgetVisibility.
     * @throws Exception : exception
     */
    @Test
    public void test_getSeatWidgetVisibility() throws Exception {
        comfortSeatServiceManager.updateWidgetVisibility(true);
        boolean nextMode = (boolean) setPrivateMethod("getSeatWidgetVisibility")
                .invoke(comfortSeatServiceManager);
        Assert.assertTrue(nextMode);
    }
}
