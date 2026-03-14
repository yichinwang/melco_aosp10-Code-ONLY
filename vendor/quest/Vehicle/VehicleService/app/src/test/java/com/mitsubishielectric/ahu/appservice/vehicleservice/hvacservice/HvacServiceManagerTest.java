/**
 * @file HvacServiceManager.java
 * @brief This file contains the Junit test cases for HvacServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.menubar.ComfortMenuBarSupport;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for HvacServiceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "android.*", "androidx.*", "org.powermock.*"})
@PrepareForTest({HvacFormatter.class, HvacService.class, HvacUtil.class, VehicleCpuComManager.class,
        VehiclePwrManager.class, Context.class, InfotainmentStateManager.class,
        ISystemStateListener.class, RemoteCallbackList.class, IipcMangerServiceListener.Stub.class,
        AbstractCommand.class, HvacServiceManager.class, HvacUtil.class,
        PersonalAccountSettingsManager.class, IClimatePopupUtil.class,
        ClimatePopupUtil.class, TelematicsClimateSettingRequest.class,ComfortSeatServiceManager.class,
        ClimatePopUpController.class})
@Config(manifest = Config.NONE)
public class HvacServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of HvacUtil
     */
    @Mock
    HvacUtil mHvacUtil;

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
    RemoteCallbackList<IHvacServiceListener> remoteCallbackList;

    /**
     * Variable to store object of HvacServiceManager
     */
    HvacServiceManager hvacServiceManager;

    /**
     * Instance of the class.
     */
    @Mock
    HvacFormatter hvacFormatter;

    /**
     * Instance of the class.
     */
    HashMap<Integer, RemoteCallbackList> mPropertyCallBackHashMap = new HashMap<Integer,
            RemoteCallbackList>();

    /**
     * Instance of the class.
     */
    @Mock
    ClimatePopUpController mClimatePopUpController;

    /**
     * Instance of the class.
     */
    @Mock
    IClimatePopupUtil climatePopupUtil;

    /**
     * Instance of the class.
     */
    @Mock
    TemperatureValue mTemperatureValue;

    /**
     * Instance of the class.
     */
    @Mock
    ComfortMenuBarSupport mComfortMenuBarSuppor;

    /**
     * Instance of the class.
     */
    IHvacServiceListener iHvacServiceListener;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = hvacServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(hvacServiceManager, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = hvacServiceManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        remoteCallbackList =PowerMockito.mock(RemoteCallbackList.class);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        when(remoteCallbackList.beginBroadcast()).thenReturn(2);

        iHvacServiceListener=PowerMockito.mock(IHvacServiceListener.class);
        when(remoteCallbackList.getBroadcastItem(anyInt())).thenReturn(iHvacServiceListener);

        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(PersonalAccountSettingsManager.class));
//        suppress(constructor(IipcMangerServiceListener.Stub.class));
//        suppress(constructor(RemoteCallbackList.class));
//        suppress(constructor(HvacCache.class));


        whenNew(HvacFormatter.class).withNoArguments().thenReturn(hvacFormatter);

//        PowerMockito.mockStatic(ClimatePopUpController.class);
//        ClimatePopUpController climatePopUpController= PowerMockito.mock(ClimatePopUpController.class);
        //when(ClimatePopUpController.getInstance()).thenReturn(climatePopUpController);
        suppress(constructor(ClimatePopUpController.class));
        hvacServiceManager = HvacServiceManager.getInstance();
        mPropertyCallBackHashMap.put(3, remoteCallbackList);
        mPropertyCallBackHashMap.put(5, remoteCallbackList);
        PowerMockito.mockStatic(ClimatePopupUtil.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(climatePopupUtil);
        setPrivateField("mClimatePopUpController", mClimatePopUpController);
        setPrivateField("mHvacUtil", mHvacUtil);
        setPrivateField("mPropertyCallBackHashMap", mPropertyCallBackHashMap);
        setPrivateField("mComfortMenuBarSupport", mComfortMenuBarSuppor);
        mTemperatureValue = mock(TemperatureValue.class);
        when(mHvacUtil.getIndicationValueOfCpuCom(anyByte())).thenReturn(mTemperatureValue);
    }

//    @After
//    public void tearDown() {
//        hvacServiceManager = null;
//    }

    /**
     * @brief Method to test GetInstance.
     * @throws Exception : exception
     */
    @Test
    public void testGetInstance() throws Exception {
        HvacServiceManager result = HvacServiceManager.getInstance();
        Assert.assertEquals(hvacServiceManager, result);
    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContextNull() throws Exception {
        hvacServiceManager.setContext(null);
    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        hvacServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test getRearLockStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetRearLockStatus() throws Exception {
        hvacServiceManager.getRearLockStatus(100);
    }

    /**
     * @brief Method to test setRearLockStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRearLockStatus() throws Exception {
        hvacServiceManager.setRearLockStatus(100, 0);
    }

    /**
     * @brief Method to test subscribe.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribe() throws Exception {
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        hvacServiceManager.subscribe(hvacServiceListener);
    }

    /**
     * @brief Method to test subscribe.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeNull() throws Exception {
        hvacServiceManager.subscribe(null);
    }

    /**
     * @brief Method to test unsubscribe.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribe() throws Exception {
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        hvacServiceManager.unsubscribe(hvacServiceListener);
    }

    /**
     * @brief Method to test unsubscribe.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeNull() throws Exception {
        hvacServiceManager.unsubscribe(null);
    }

    /**
     * @brief Method to test subscribeHvacServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeHvacServiceListenerContains() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .AIR_CONDITION, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }

        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        hvacServiceManager.subscribeHvacServiceListener(HvacServiceInterfaceConstants.FeatureKind
                .AIR_CONDITION, hvacServiceListener);
    }

    /**
     * @brief Method to test subscribeHvacServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeHvacServiceListenerContainsNotContains() throws Exception {
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        Whitebox.setInternalState(hvacServiceListener, "hvacServiceManager", hvacServiceManager);

        hvacServiceManager.subscribeHvacServiceListener(HvacServiceInterfaceConstants.FeatureKind
                .AIR_FLOW_MODE, hvacServiceListener);
    }

    /**
     * @brief Method to test subscribeHvacServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeHvacServiceListener() throws Exception {
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        hvacServiceManager.subscribeHvacServiceListener(1, hvacServiceListener);
    }

    /**
     * @brief Method to test unsubscribeHvacServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeHvacServiceListener() throws Exception {
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        hvacServiceManager.unsubscribeHvacServiceListener(1, hvacServiceListener);
    }

    /**
     * @brief Method to test getAirCondStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetAirCondStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
            //  FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = hvacServiceManager.getAirCondStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setAirCondPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirCondPressStatusPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
            // FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test setAirCondPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirCondPressStatusNotPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setAirCondPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirCondPressStatusNotPressedON() throws Exception {

        hvacServiceManager.setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test getAutoTempContStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetAutoTempContStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getAutoTempContStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setAutoTempContPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAutoTempContPressStatusPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

//    /**
//     * @brief Method to test setAutoTempContPressStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetAutoTempContPressStatusNotPressed() throws Exception {
//
//        hvacServiceManager.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
//    }
//
//    /**
//     * @brief Method to test setAutoTempContPressStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetAutoTempContPressStatusNotPressedOn() throws Exception {
//
//        hvacServiceManager.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
//    }

    /**
     * @brief Method to test getDefrostStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetDefrostStatusMax() throws Exception {

        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST, 1);
        int result =
                hvacServiceManager.getDefrostStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getDefrostStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetDefrostStatusFront() throws Exception {

        int result =
                hvacServiceManager.getDefrostStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST);
        Assert.assertEquals(15, result);
    }

    /**
     * @brief Method to test setComfortScreenAvailability.
     * @throws Exception : exception
     */
    @Test
    public void testSetComfortScreenAvailability() throws Exception {


        hvacServiceManager.setComfortScreenAvailability(true);
        setPrivateField("mIsClimateInForeGround", true);

    }

    /**
     * @brief Method to test getDefrostStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetDefrostStatusRear() throws Exception {

        int result =
                hvacServiceManager.getDefrostStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusPressed() throws Exception {

        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusNotPressed() throws Exception {

        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusNotPressedOn() throws Exception {

        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setDefrostPressStatus with  defrostType FRONT_DEFROST.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatus_defrostTypeFrontDefrost() throws Exception {
        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setDefrostPressStatus with  defrostType REAR_DEFROST.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatus_defrostTypeRearDefrost() throws Exception {
        hvacServiceManager.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test getSyncStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetSyncStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = hvacServiceManager.getSyncStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setSyncPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetSyncPressStatusPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test setSyncPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetSyncPressStatusNotPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setSyncPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetSyncPressStatusNotPressedOn() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
//            mHvacFeatureValueMap.put(HvacServiceInterfaceConstants.FeatureKind.SYNC,1);
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test getHvacPowerStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetHvacPowerStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
//            mHvacFeatureValueMap.put(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, 1);
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setHvacPowerPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHvacPowerPressStatusPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceInterfaceConstants.PressStatus.PRESSED);
        hvacServiceManager.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

//    /**
//     * @brief Method to test setHvacPowerPressStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetHvacPowerPressStatusNotPressed() throws Exception {
//
//        hvacServiceManager.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
//    }
//
//    /**
//     * @brief Method to test setHvacPowerPressStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetHvacPowerPressStatusNotPressedOn() throws Exception {
//
//        hvacServiceManager.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
//    }

    /**
     * @brief Method to test getRecirculationStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetRecirculationStatusNotPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }

        int result =
                hvacServiceManager.getRecirculationStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setRecirculationPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRecirculationPressStatusPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setRecirculationPressStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test setRecirculationPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRecirculationPressStatusNotPressed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setRecirculationPressStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test setRecirculationPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRecirculationPressStatusNotPressedOn() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
//            mHvacFeatureValueMap.put(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,1);
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setRecirculationPressStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
    }

    /**
     * @brief Method to test getTriModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetTriModeStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getTriModeStatus(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        Assert.assertEquals(15, result);
    }

    /**
     * @brief Method to test setTriModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetTriModePressStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.setTriModePressStatus(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE, HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test getAirflowModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetAirflowModeStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = hvacServiceManager.getAirflowModeStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
        Assert.assertEquals(15, result);
    }

    /**
     * @brief Method to test setAirflowModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirflowModePressStatus() throws Exception {
        hvacServiceManager.setAirflowModePressStatus(0, HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

    /**
     * @brief Method to test getBlowerFanSpeed.
     * @throws Exception : exception
     */
    @Test
    public void testGetBlowerFanSpeed() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setBlowerPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetBlowerPressStatus() throws Exception {
        hvacServiceManager.setBlowerPressStatus(0, 0, 0, 0);
    }

    /**
     * @brief Method to test getRearModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void test_GetRearModeStatus() throws Exception {
        try {
//            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
//                    .getFeatureValueConstantMap();
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getRearModeStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setRearModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRearModePressStatus() throws Exception {
        hvacServiceManager.setRearModePressStatus(0, HvacServiceInterfaceConstants.PressStatus.PRESSED);
    }

//    /**
//     * @brief Method to test setTemperature.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetTemperature() throws Exception {
//        hvacServiceManager.setTemperature(0, 0,
//                HvacServiceInterfaceConstants.PressStatus.PRESSED, new TemperatureValue(0f, 0));
//    }
//
//    /**
//     * @brief Method to test getTemperature.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testGetTemperature() throws Exception {
//        when(mHvacUtil.getIndicationValueOfCpuCom(anyByte())).thenReturn(new TemperatureValue(0f, 0));
//        try {
////            ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = HvacCache.getInstance()
////                    .getFeatureValueConstantMap();
//            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
////            FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
//        } catch (Exception e) {
//            TraceLog.log(Log.INFO, "Test", e.getMessage());
//        }
//        TemperatureValue result =
//                hvacServiceManager.getTemperature(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
//        Assert.assertEquals(result, result);
//    }

    /**
     * @brief Method to test getTempUnit.
     * @throws Exception : exception
     */
    @Test
    public void testGetTempUnit() throws Exception {


        int result = hvacServiceManager.getTempUnit();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test unsubscribeHvacDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testGetTempWorkingCondition() throws Exception {

        int result =
                hvacServiceManager.getTempWorkingCondition(HvacServiceInterfaceConstants.FeatureKind.TEMP_WORKING_CONDITION);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test notifyAirCondStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyAirCondStatus() throws Exception {

        hvacServiceManager.notifyAirCondStatus(HvacServiceInterfaceConstants.FeatureKind
                .AIR_CONDITION, 0);
    }

    /**
     * @brief Method to test notifyAutoTempContStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyAutoTempContStatus() throws Exception {

        hvacServiceManager.notifyAutoTempContStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_AUTO_TEMPERATURE, 0, true);
    }

    /**
     * @brief Method to test notifyRecirculationStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyRecirculationStatus() throws Exception {

        hvacServiceManager.notifyRecirculationStatus(HvacServiceInterfaceConstants.FeatureKind
                .RECIRCULATION, 0);
    }

    /**
     * @brief Method to test notifyTriModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyTriModeStatus() throws Exception {

        mPropertyCallBackHashMap.put(23, remoteCallbackList);
        hvacServiceManager.notifyTriModeStatus(HvacServiceInterfaceConstants.FeatureKind
                .TRI_MODE, 0);
    }

    /**
     * @brief Method to test notifyAirflowModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyAirflowModeStatus() throws Exception {
        mPropertyCallBackHashMap.put(24, remoteCallbackList);
        hvacServiceManager.notifyAirflowModeStatus(HvacServiceInterfaceConstants.FeatureKind
                .AIR_FLOW_MODE, 0);
    }

    /**
     * @brief Method to test notifyBlowerFanSpeed.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyBlowerFanSpeed() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_BLOWER_CONTROL, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        mPropertyCallBackHashMap.put(25, remoteCallbackList);
        hvacServiceManager.notifyBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_BLOWER_CONTROL, 0);
    }

    /**
     * @brief Method to test notifyRearModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyRearModeStatus() throws Exception {
        mPropertyCallBackHashMap.put(46, remoteCallbackList);
        hvacServiceManager.notifyRearModeStatus(HvacServiceInterfaceConstants.FeatureKind
                .REAR_MODE, 0);
    }

    /**
     * @brief Method to test notifyTemperature.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyTemperature() throws Exception {
//        try {
//            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
//                    RemoteCallbackList>();
//            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
//                    .PASS_TEMP_CTRL, new RemoteCallbackList());
//            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
//            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
//        } catch (Exception e) {
//            TraceLog.log(Log.INFO, "Test", e.getMessage());
//        }


        hvacServiceManager.notifyTemperature(HvacServiceInterfaceConstants.FeatureKind
                .PASS_TEMP_CTRL, mTemperatureValue);
    }

    /**
     * @brief Method to test notifyTempWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyTempWorkingCondition() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .TEMP_WORKING_CONDITION, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyTempWorkingCondition(HvacServiceInterfaceConstants.FeatureKind
                .TEMP_WORKING_CONDITION, 0);
    }

    /**
     * @brief Method to test notifyTempUnit.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyTempUnit() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .TEMP_UNIT, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyTempUnit(HvacServiceInterfaceConstants.FeatureKind
                .TEMP_UNIT);
    }

    /**
     * @brief Method to test notifyDefrostStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyDefrostStatus() throws Exception {

        hvacServiceManager.notifyDefrostStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_DEFROST, 0, true);
    }

    /**
     * @brief Method to test notifySyncStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifySyncStatus() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .SYNC, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifySyncStatus(HvacServiceInterfaceConstants.FeatureKind
                .SYNC, 1);
    }

    /**
     * @brief Method to test notifySyncStatus.
     * @throws Exception : exception
     */
    @Test
    public void test_notifySyncStatus() throws Exception {
        setPrivateField("mHandler", null);
        HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                RemoteCallbackList>();
        propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                .SYNC, new RemoteCallbackList());
        Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
        FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        hvacServiceManager.notifySyncStatus(HvacServiceInterfaceConstants.FeatureKind
                .SYNC, 1);
    }

    /**
     * @brief Method to test notifyHvacPowerStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyHvacPowerStatus() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        mPropertyCallBackHashMap.put(11, remoteCallbackList);
        hvacServiceManager.notifyHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_POWER, 0);
    }

    /**
     * @brief Method to test getHvacSubfunction.
     * @throws Exception : exception
     */
    @Test
    public void testGetHvacSubfunction() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.getHvacSubfunction();
    }

    /**
     * @brief Method to test notifyRearLockStatus.
     * @throws Exception : exception
     */
    @Test
    public void testnotifyRearLockStatus() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyRearLockStatus(0);
    }

    /**
     * @brief Method to test notifyRearHvacAutoStat.
     * @throws Exception : exception
     */
    @Test
    public void testnotifyRearHvacAutoStat() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyRearHvacAutoStat(0);
    }

    /**
     * @brief Method to test notifyHvacAvailabilityComplete.
     * @throws Exception : exception
     */
    @Test
    public void testnotifyHvacAvailabilityComplete() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyHvacAvailabilityComplete(0);
    }

    /**
     * @brief Method to test notifyHvacAvailabilityComplete.
     * @throws Exception : exception
     */
    @Test
    public void testnotifyWorkingCondition() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.notifyWorkingCondition(true);
    }

    /**
     * @brief Method to test notifyHvacAvailabilityComplete with handler null.
     * @throws Exception : exception
     */
    @Test
    public void testnotifyWorkingCondition_handlerNull() throws Exception {
        setPrivateField("mHandler", null);
        HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                RemoteCallbackList>();
        propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_POWER, new RemoteCallbackList());
        Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
        FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        hvacServiceManager.notifyWorkingCondition(true);
    }

    /**
     * @brief Method to test handleMessage.
     * @throws Exception : exception
     */
    @Test
    public void testhandleMessage() throws Exception {

        Message message = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        when(message.getData()).thenReturn(bundle);
        when(bundle.getInt("kind")).thenReturn(1);
        Class<?> innerclass = Class.forName("com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager$HvacNotificationHandler");
        Constructor<?> constructor = innerclass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        RemoteCallbackList<IHvacServiceListener> callBackMap =
                mock(RemoteCallbackList.class);
        when(callBackMap.beginBroadcast()).thenReturn(1);
        IHvacServiceListener hvacServiceListener = mock(IHvacServiceListener.class);
        when(callBackMap.getBroadcastItem(0)).thenReturn(hvacServiceListener);
        Method method1 = object.getClass().getDeclaredMethod("setCallbackListener", RemoteCallbackList.class);
        method1.setAccessible(true);
        method1.invoke(object, callBackMap);
        Method method = object.getClass().getDeclaredMethod("handleMessage", Message.class);
        //comfortSeatServiceManager.handleMessage(message);
        method.setAccessible(true);
        method.invoke(object, message);
        for (int i = 1; i < 120; i++) {
            when(bundle.getInt("kind")).thenReturn(i);
            method.invoke(object, message);
        }
    }

    /**
     * @brief Method to test getCanArchitecture.
     */
    @Test
    public void test_getCanArchitecture() {
        hvacServiceManager.getCanArchitecture();
    }

    /**
     * @brief Method to test isAltRearBlowerFeatureAvailable.
     */
    @Test
    public void test_isAltRearBlowerFeatureAvailable() throws Exception {
        setPrivateMethod("isAltRearBlowerFeatureAvailable")
                .invoke(hvacServiceManager);
    }

    /**
     * @brief Method to test getAlternateRearBlowerStatus.
     */
    @Test
    public void test_getAlternateRearBlowerStatus() throws RemoteException {
        hvacServiceManager.getAlternateRearBlowerStatus(2120);
    }

    /**
     * @brief Method to test getTempDriverSide.
     */
    @Test
    public void test_getTempDriverSide() {
        ComfortSeatServiceManager mComfortSeatServiceManager =PowerMockito.mock(ComfortSeatServiceManager.class);

        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        hvacServiceManager.getTempDriverSide();
    }

    /**
     * @brief Method to test getSeatFeatureAvailable.
     */
    @Test
    public void test_getSeatFeatureAvailable() {
        hvacServiceManager.getSeatFeatureAvailable();
    }

    /**
     * @brief Method to test notifyRearComfortPopup.
     */
    @Test
    public void test_notifyRearComfortPopup() {
        hvacServiceManager.notifyRearComfortPopup();
    }

    /**
     * @brief Method to test notifyAlternateRearBlowerAvailability.
     */
    @Test
    public void test_notifyAlternateRearBlowerAvailability() {
        hvacServiceManager.notifyAlternateRearBlowerAvailability(true);
    }


    /**
     * @brief Method to test notifyRearBlowerIncrementDecrement.
     */
    @Test
    public void test_notifyRearBlowerIncrementDecrement() {
        hvacServiceManager.notifyRearBlowerIncrementDecrement(12, 25,
                45, 45);
    }

    /**
     * @brief Method to test notifyRearBlowerIncrementDecrement exception case.
     */
    @Test
    public void test_notifyRearBlowerIncrementDecrement_exception() throws StatusUpdateException {
        doThrow(StatusUpdateException.class).when(mClimatePopUpController)
                .onRearComfortActivationStatusChanged();
        hvacServiceManager.notifyRearBlowerIncrementDecrement(12, 1,
                45, 45);
    }

    /**
     * @brief Method to test notifySystemStateStatus.
     */
    @Test
    public void test_notifySystemStateStatus() {
        hvacServiceManager.notifySystemStateStatus(true);
    }

    /**
     * @brief Method to test notifyStatusTemperature.
     */
    @Test
    public void test_notifyStatusTemperature() throws Exception {
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        hvacServiceManager.notifyStatusTemperature(12, 25,
                temperatureValue);
    }

    /**
     * @brief Method to test notifyWorkingStatus.
     */
    @Test
    public void test_notifyWorkingStatus() {
        hvacServiceManager.notifyWorkingStatus(true);
    }

    /**
     * @brief Method to test getWorkingCondition.
     */
    @Test
    public void test_getWorkingCondition() {
        hvacServiceManager.getWorkingCondition();
    }

    /**
     * @brief Method to test getHvacAvailabilityComplete.
     */
    @Test
    public void test_getHvacAvailabilityComplete() {
        hvacServiceManager.getHvacAvailabilityComplete();
    }

    /**
     * @brief Method to test setRearScreenVisibility.
     */
    @Test
    public void test_setRearScreenVisibility() {
        hvacServiceManager.setRearScreenVisibility(true);
    }

    /**
     * @brief Method to test getClimateWidgetVisibility.
     */
    @Test
    public void test_getClimateWidgetVisibility() {
        hvacServiceManager.getClimateWidgetVisibility();
    }

    /**
     * @brief Method to test updateClimateWidgetVisibility.
     */
    @Test
    public void test_updateClimateWidgetVisibility() {
        hvacServiceManager.updateClimateWidgetVisibility(true);
    }

    /**
     * @brief Method to test setRearDefrost.
     */
    @Test
    public void test_setRearDefrost() throws Exception {
        setPrivateMethod("setRearDefrost", int.class, int.class)
                .invoke(hvacServiceManager, 12, 13);
    }

    /**
     * @brief Method to test setFrontDefrost.
     */
    @Test
    public void test_setFrontDefrost() throws Exception {
        Method method = setPrivateMethod("setFrontDefrost", int.class, int.class);
        method.invoke(hvacServiceManager, 12, 13);
        method.invoke(hvacServiceManager, 1, 0);
    }

    /**
     * @brief Method to test setFrontDefrost with FrontDefrostStatus blink.
     */
    @Test
    public void test_setFrontDefrost_frontDefrostStatusBlink() throws Exception {
        setPrivateField("mFrontDefrostStatus", 2);
        Method method = setPrivateMethod("setFrontDefrost", int.class, int.class);
        method.invoke(hvacServiceManager, 1, 0);
    }

    /**
     * @brief Method to test updateTempFromLanguageChange.
     */
    @Test
    public void test_updateTempFromLanguageChange() {
        when(mHvacUtil.getIndicationValueOfCpuComPnet((byte) 0)).thenReturn(mTemperatureValue);
        hvacServiceManager
                .updateTempFromLanguageChange();
    }

    /**
     * @brief Method to test notifyRearComfortPopup exception case.
     */
    @Test
    public void test_notifyRearComfortPopup_exception() throws StatusUpdateException {
        doThrow(StatusUpdateException.class).when(mClimatePopUpController)
                .onRearClimateStatusChanged();
        hvacServiceManager.notifyRearComfortPopup();
    }

    /**
     * @brief Method to test notifyAlternateRearBlowerAvailability exception case.
     */
    @Test
    public void test_notifyAlternateRearBlowerAvailability_exception() throws StatusUpdateException {
        doThrow(StatusUpdateException.class).when(mClimatePopUpController)
                .notifyAlternateRearBlowerAvailability();
        hvacServiceManager.notifyAlternateRearBlowerAvailability(true);
    }

    /**
     * @brief Method to test setFrontDefrost with notifyAlternateRearBlowerAvailability blink.
     */
    @Test
    public void test_notifyAlternateRearBlowerAvailability_statusFalse() {
        hvacServiceManager.notifyAlternateRearBlowerAvailability(false);
    }
    /**
     * @brief Method to test  GetHvacPowerStatus.
     */
    @Test
    public void test_GetHvacPowerStatus() throws Exception {
        try {
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mHvacFeatureValueMap");
//           FieldSetter.setField(hvacServiceManager, stepExprField, mHvacFeatureValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result =
                hvacServiceManager.getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Method to test  NotifyRecirculationStatus.
     */

    @Test
    public void test_NotifyRecirculationStatus() throws Exception {

        hvacServiceManager.notifyRecirculationStatus(HvacServiceInterfaceConstants.FeatureKind
                .RECIRCULATION, 0);
    }
    /**
     * @brief Method to test  GetHvacSubfunction.
     */
    @Test
    public void test_GetHvacSubfunction() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, new RemoteCallbackList());
            Field stepExprField = hvacServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(hvacServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        hvacServiceManager.getHvacSubfunction();
    }
}
