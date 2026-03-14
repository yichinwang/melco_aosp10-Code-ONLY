/**
 * @file       HvacFormatter.java
 * @brief      This file contains the Junit test cases for HvacFormatter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import javassist.bytecode.ByteArray;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for HvacFormatter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({Context.class,PopupControlManager.class,VehicleCpuComManager.class,
        VehiclePwrManager.class,Climate1ResponseStructure.class,Climate3ResponseStructure.class,
        IVehiclePowerServiceListener.class, AbstractCommand.class,Timer.class,
        FeatureSetServiceManager.class,ClimatePopupUtil.class, Climate8ResponseStructure.class,
        InfotainmentStateManager.class,HvacFormatter.class,HvacCache.class})

public class HvacFormatterTest {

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
     * Variable to store object of HvacUtil
     */
    @Mock
    HvacUtil mHvacUtil;

    /**
     * Variable to store object of Climate1ResponseStructure
     */
    @Mock
    Climate1ResponseStructure mClimate1ResponseStructure;

    /**
     * Variable to store object of Climate2ResponseStructure
     */
    @Mock
    Climate2ResponseStructure mClimate2ResponseStructure;

    /**
     * Variable to store object of Climate3ResponseStructure
     */
    @Mock
    Climate3ResponseStructure mClimate3ResponseStructure;

    /**
     * Variable to store object of Climate8ResponseStructure
     */
    @Mock
    Climate8ResponseStructure mClimate8ResponseStructure;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mAckTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mRequestTimer;

    @Mock
    Timer mTempTimer;

    /**
     * Variable to store object of HvacFormatter
     */
    HvacFormatter hvacFormatter;
    /**
     * Variable to store object of featureSetServiceManager
     */
    FeatureSetServiceManager featureSetServiceManager;
    /**
     * Variable to store object of climatePopupUtil
     */
    ClimatePopupUtil climatePopupUtil;

    @Mock
    SharedPreferences sharedPreferences;

    @Mock
    SharedPreferences.Editor editor;

    @Mock
    HvacCache mHvacCache;

    @Mock
    InfotainmentStateManager mInfotainmentStateManager;
    TemperatureValue temperatureValue;

    @Mock
    Util mUtil;

    @Mock
    TelematicsClimateSettingRequest mTelematicsClimateSettingRequest;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = hvacFormatter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(hvacFormatter, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = hvacFormatter.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);

        PowerMockito.mockStatic(InfotainmentStateManager.class);
        when(InfotainmentStateManager.getInstance()).thenReturn(mInfotainmentStateManager);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(HvacCache.class));
        suppress(constructor(Timer.class));
        Timer timer = PowerMockito.mock(Timer.class);
//        PowerMockito.mockStatic(Timer.class);
//        PowerMockito.whenNew(Timer.class).withArguments(long.class).thenReturn(timer);
        //        PowerMockito.mockStatic(HvacCache.class);
//
//        HvacCache hvacCache=PowerMockito.mock(HvacCache.class);
//        when(HvacCache.getInstance()).thenReturn(hvacCache);

        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        featureSetServiceManager=PowerMockito.mock(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);
        PowerMockito.mockStatic(ClimatePopupUtil.class);
        climatePopupUtil=mock(ClimatePopupUtil.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(climatePopupUtil);
        PowerMockito.whenNew(TelematicsClimateSettingRequest.class).withNoArguments()
                .thenReturn(mTelematicsClimateSettingRequest);

        hvacFormatter = new HvacFormatter();
        setPrivateField("mHvacCache",mHvacCache);
        temperatureValue=mock(TemperatureValue.class);
        setPrivateField("mSharedPreferences",sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(editor);
    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        hvacFormatter.setContext(mContext);
    }

    /**
     * @brief Method to test subscribeHvacDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeHvacDataChangeListener() throws Exception {
        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
        hvacFormatter.subscribeHvacDataChangeListener(listener);
    }

    /**
     * @brief Method to test unsubscribeHvacDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeHvacDataChangeListener() throws Exception {
        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
        hvacFormatter.unsubscribeHvacDataChangeListener(listener);
    }

    /**
     * @brief Method to test subscribeVehiclePwrListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehiclePwrListener() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mVehiclePwrServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyAppStart");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppRestart");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppStop");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppResume");
        method.setAccessible(true);
        method.invoke(privateField);

        hvacFormatter.subscribeVehiclePwrListener();
    }

    /**
     * @brief Method to test subscribePopupControlListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribePopupControlListener() throws Exception {
        hvacFormatter.subscribePopupControlListener();
    }

    /**
     * @brief Method to test subscribeCpuComListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeCpuComListener() throws Exception {
        hvacFormatter.subscribeCpuComListener();
    }

    /**
     * @brief Method to test setAirCondPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirCondPressStatus() throws Exception {
        hvacFormatter.setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
        when(mUtil.isPNetArchitecture()).thenReturn(false);

        hvacFormatter.setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);


    }

    /**
     * @brief Method to test setAutoTempContPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAutoTempContPressStatusFront() throws Exception {
        hvacFormatter.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setAutoTempContPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAutoTempContPressStatusRear() throws Exception {
        hvacFormatter.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .REAR_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .REAR_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setRecirculationPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRecirculationPressStatus() throws Exception {

        setPrivateField("mUtil",mUtil);
        hvacFormatter.setRecirculationPressStatus(5, 0,true);
        when(mUtil.isPNetArchitecture()).thenReturn(false);

        hvacFormatter.setRecirculationPressStatus(5, 0,true);
    }

    /**
     * @brief Method to test setTriModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetTriModePressStatusDefrost() throws Exception {
        hvacFormatter.setTriModePressStatus(HvacServiceInterfaceConstants.FeatureKind
                .TRI_MODE_PANEL, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setTriModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetTriModePressStatusFace() throws Exception {
        hvacFormatter.setTriModePressStatus(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setAirflowModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetAirflowModePressStatus() throws Exception {
        for(int i=18;i<25;i++) {
            hvacFormatter.setAirflowModePressStatus(i, 0, true);
            hvacFormatter.setAirflowModePressStatus(i, 1, true);
        }

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        for(int i=18;i<25;i++) {
            hvacFormatter.setAirflowModePressStatus(i, 0, true);
            hvacFormatter.setAirflowModePressStatus(i, 1, true);
        }

    }

    /**
     * @brief Method to test setBlowerPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetBlowerPressStatus() throws Exception {

        for(int i=25;i<35;i++) {
            hvacFormatter.setBlowerPressStatus(i, 0, 1, 0);
        }


        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);

        for(int i=25;i<35;i++) {
            hvacFormatter.setBlowerPressStatus(i, 0, 1, 0);
        }

    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusFront() throws Exception {
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_DEFROST, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind
                .FRONT_DEFROST, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusRear() throws Exception {
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setDefrostPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetDefrostPressStatusMax() throws Exception {
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setRearModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRearModePressStatusPanel() throws Exception {

        hvacFormatter.setRearModePressStatus(HvacServiceInterfaceConstants.FeatureKind
                .REAR_MODE_PANEL, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);

        hvacFormatter.setRearModePressStatus(HvacServiceInterfaceConstants.FeatureKind
                .REAR_MODE_PANEL, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);


    }

    /**
     * @brief Method to test setRearModePressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetRearModePressStatusFloor() throws Exception {
        hvacFormatter.setRearModePressStatus(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_MODE_FLOOR,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);

        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        hvacFormatter.setRearModePressStatus(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_MODE_FLOOR,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setTemperature.
     * @throws Exception : exception
     */
    @Test
    public void testSetTemperatureIncrease() throws Exception {


        hvacFormatter.setTemperature(0, HvacServiceInterfaceConstants.FeatureKind
                .FRONT_TEMPERATURE_INCREASE, 0,temperatureValue );
    }

    /**
     * @brief Method to test setTemperature.
     * @throws Exception : exception
     */
    @Test
    public void testSetTemperatureSelect() throws Exception {

        hvacFormatter.setTemperature(0,
                HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT, 0,
                temperatureValue);
    }

    /**
     * @brief Method to test setHvacA1Command.
     * @throws Exception : exception
     */
    @Test
    public void testsetHvacA1Command() throws Exception {

        byte [] data = new byte[100];
        for (int i=0;i<5;i++){
            data[i]=5;
        }
        Method setHvacA1Command=hvacFormatter.getClass().getDeclaredMethod("setHvacA1Command",byte[].class);
        setHvacA1Command.setAccessible(true);
        HvacCache mHvacCache=mock(HvacCache.class);
        setPrivateField("mHvacCache",mHvacCache);
        setHvacA1Command.invoke(hvacFormatter,data);
    }
    /**
     * @brief Method to test setFtHvacIcsStatCommand.
     * @throws Exception : exception
     */
    @Test
    public void testSetFtHvacIcsStatCommand() throws Exception {

        byte [] data = new byte[100];
        for (int i=0;i<5;i++){
            data[i]=5;
        }
        Method setFtHvacIcsStatCommand=hvacFormatter.getClass().getDeclaredMethod("setFtHvacIcsStatCommand",byte[].class);
        setFtHvacIcsStatCommand.setAccessible(true);
        HvacCache mHvacCache=mock(HvacCache.class);
        setPrivateField("mHvacCache",mHvacCache);
        setFtHvacIcsStatCommand.invoke(hvacFormatter,data);

  
        when(featureSetServiceManager.isHvacFeatureAvailable(HvacServiceInterfaceConstants
                .FeatureKind.TRI_MODE)).thenReturn(true);
        setFtHvacIcsStatCommand.invoke(hvacFormatter,data);

        when(featureSetServiceManager.isHvacFeatureAvailable(24)).thenReturn(true);
        setFtHvacIcsStatCommand.invoke(hvacFormatter,data);

        when(featureSetServiceManager.isHvacFeatureAvailable(13)).thenReturn(true);
        setFtHvacIcsStatCommand.invoke(hvacFormatter,data);


    }


    /**
     * @brief Method to test sendNotPressedRequest.
     * @throws Exception : exception
     */
    @Test
    public void testsendNotPressedRequest() throws Exception {
        Method sendNotPressedRequest = hvacFormatter.getClass()
                .getDeclaredMethod("sendNotPressedRequest", int.class);
        sendNotPressedRequest.setAccessible(true);
        int [] lastRequestFeatureIds =  { HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceInterfaceConstants
                .FeatureKind.MAX_AIR_CONDITION, HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE, HvacServiceInterfaceConstants
                .FeatureKind.FRONT_DEFROST, HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST, HvacServiceInterfaceConstants
                .FeatureKind.MAX_DEFROST, HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION, HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER, HvacServiceInterfaceConstants
                .FeatureKind.SYNC, HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC, HvacServiceInterfaceConstants.FeatureKind
                .TRI_MODE, HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE, HvacServiceInterfaceConstants.FeatureKind
                .REAR_MODE, HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK, HvacServiceInterfaceConstants.FeatureKind
                .ALTERNATIVE_HVAC_POWER_STATUS};
        for (int lastRequestFeatureId : lastRequestFeatureIds) {
            sendNotPressedRequest.invoke(hvacFormatter, lastRequestFeatureId);
        }
    }

    /**
     * @brief Method to test sendTempRequest.
     * @throws Exception : exception
     */
    @Test
    public void testsendTempRequest() throws Exception {

        Method sendTempRequest=hvacFormatter.getClass().getDeclaredMethod("sendTempRequest");
        sendTempRequest.setAccessible(true);

        for(int i=39;i<55;i++) {

            setPrivateField("mTempButtonType",i);
            for(int j=35;j<38;j++) {

                setPrivateField("mTempZone",j);

                try {
                    sendTempRequest.invoke(hvacFormatter);
                }
                catch (Exception ex){

                }
            }
        }
    }

    /**
     * @brief Method to test setClimate1Command.
     * @throws Exception : exception
     */
//    @Test
//    public void testSetClimate1Command() throws Exception {
//        when(mClimate1ResponseStructure.getMaxDefrost()).thenReturn((byte) 0);
//        hvacFormatter.setClimate1Command(new byte[]{(byte) 0});
//    }

    /**
     * @brief Method to test subscribeHvacDataChangeListener.
     * @throws Exception : exception
     */
//    @Test
//    public void testSetClimate2Command() throws Exception {
//        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
//        hvacFormatter.subscribeHvacDataChangeListener(listener);
//
//        when(mClimate2ResponseStructure.getAirCondition()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getMaxAirCondition()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getFrontAutoTemperature()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getRecirculation()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getModeSts()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getSyncStatus()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getHvacPower()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getRearDefrost()).thenReturn((byte) 0);
//        when(mClimate2ResponseStructure.getFrontBlowerSpeed()).thenReturn((byte) 0);
//        when(mAckTimer.isRunning()).thenReturn(true);
//        when(mRequestTimer.isRunning()).thenReturn(true);
//
//        ConcurrentHashMap<Integer, Integer> mHvacFeatureValueMap = mock(ConcurrentHashMap.class);
//
//        Field stepExprField = hvacFormatter.getClass().getDeclaredField("mHvacFeatureValueMap");
//        FieldSetter.setField(hvacFormatter, stepExprField, mHvacFeatureValueMap);
//
//        Field field = hvacFormatter.getClass()
//                .getDeclaredField("mAckTimer");
//        field.setAccessible(true);
//        Object privateField = field.get(hvacFormatter);
//
//        Method method = privateField.getClass()
//                .getDeclaredMethod("onTimerStopped");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        byte[] data = new byte[HvacServiceConstants.CLIMATE2_STATUS_NOTIFICATION_SIZE];
//
//        Method method1=hvacFormatter.getClass().getDeclaredMethod("setClimate2Command",byte[].class);
//        method1.setAccessible(true);
//        method1.invoke(hvacFormatter,data);
//
//    }

//    /**
//     * @brief Method to test setClimate3Command.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetClimate3Command() throws Exception {
//        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
//        hvacFormatter.subscribeHvacDataChangeListener(listener);
//
//        when(mClimate3ResponseStructure.getDriverTemp()).thenReturn((byte) 0);
//        when(mClimate3ResponseStructure.getPassTemp()).thenReturn((byte) 0);
//        when(mHvacUtil.getIndicationValueOfCpuCom(anyByte())).thenReturn(
//                new TemperatureValue(0f, 0));
//
//        byte[] data = new byte[HvacServiceConstants.CLIMATE3_STATUS_NOTIFICATION_SIZE];
//        Method method1=hvacFormatter.getClass().getDeclaredMethod("setClimate2Command",byte[].class);
//        method1.setAccessible(true);
//        method1.invoke(hvacFormatter,data);
//    }
//
//    /**
//     * @brief Method to test setClimate8Command.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetClimate8Command() throws Exception {
//        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
//        hvacFormatter.subscribeHvacDataChangeListener(listener);
//
//        when(mClimate8ResponseStructure.getRearHvacCtrlStat()).thenReturn((byte) 0);
//        when(mClimate8ResponseStructure.getRearHvacMdStat()).thenReturn((byte) 0);
//        when(mClimate8ResponseStructure.getRearBlower()).thenReturn((byte) 0);
//        when(mClimate8ResponseStructure.getRearLeftTemp()).thenReturn((byte) 0);
//        when(mClimate8ResponseStructure.getRearRightTemp()).thenReturn((byte) 0);
//        when(mHvacUtil.getIndicationValueOfCpuCom(anyByte())).thenReturn(
//                new TemperatureValue(0f, 0));
//        when(mAckTimer.isRunning()).thenReturn(true);
//        when(mRequestTimer.isRunning()).thenReturn(true);
//
//        Field field = hvacFormatter.getClass()
//                .getDeclaredField("mRequestTimer");
//        field.setAccessible(true);
//        Object privateField = field.get(hvacFormatter);
//
//        Method method = privateField.getClass()
//                .getDeclaredMethod("onTimerStopped");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//
//        byte[] data = new byte[HvacServiceConstants.CLIMATE8_STATUS_NOTIFICATION_SIZE];
//        Method method1=hvacFormatter.getClass().getDeclaredMethod("setClimate2Command",byte[].class);
//        method1.setAccessible(true);
//        method1.invoke(hvacFormatter,data);
//    }

    /**
     * @brief Method to test setSyncPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetSyncPressStatus() throws Exception {
        hvacFormatter.setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                HvacServiceInterfaceConstants.PressStatus.PRESSED,true);
    }

    /**
     * @brief Method to test TempTimer.
     * @throws Exception : exception
     */
    @Test
    public void testTempTimer() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mTempTimer");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
       when(mUtil.isPNetArchitecture()).thenReturn(false);
       setPrivateField("mUtil",mUtil);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test mIpcInterfaceManagerListener.
     * @throws Exception : exception
     */
    @Test
    public void testIpcInterfaceManagerListener() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mIpcInterfaceManagerListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData",int.class,byte[].class);
        method.setAccessible(true);
        method.invoke(privateField,1,new byte[75]);
        method.invoke(privateField,3,new byte[75]);
        method.invoke(privateField,8,new byte[75]);
    }

    /**
     * @brief Method to test mIpcInterfaceManagerListener notifyData method with integer parameters.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyData_ipcInterfaceManagerListener() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mIpcInterfaceManagerListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);
        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData",int.class,int.class);
        method.setAccessible(true);
        method.invoke(privateField,1,3);
    }

    /**
     * @brief Method to test LongPressTimer.
     * @throws Exception : exception
     */
    @Test
    public void testLongPressTimer() throws Exception {
        TemperatureValue mTempValue=PowerMockito.mock(TemperatureValue.class);
        setPrivateField("mTempValue",mTempValue);
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mLongPressTimer");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        setPrivateField("mUtil",mUtil);
        for(int i=39;i<46;i++) {
            setPrivateField("mTempButtonType",i);
            method.invoke(privateField);
        }
    }

    /**
     * @brief Method to test VehicleCpuComServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testVehicleCpuComServiceListener() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, HvacServiceConstants.HvacCpuComKindConstants
                .WORKING_CONDITION, true);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 101, 0);
        method.invoke(privateField, 109, 0);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, String[].class);
        method.setAccessible(true);
        method.invoke(privateField, 0, new String[0]);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);

        for(int i=95;i<110;i++) {
            try {
                method.invoke(privateField, i, new byte[HvacServiceConstants.CLIMATE2_STATUS_NOTIFICATION_SIZE]);
            }catch (Exception ex){

            }
        }
        method.invoke(privateField, 52, new byte[HvacServiceConstants.CLIMATE2_STATUS_NOTIFICATION_SIZE]);

//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                HvacServiceConstants.HvacCpuComKindConstants.CLIMATE2_SETTING_STATUS,
//                new byte[HvacServiceConstants.CLIMATE2_STATUS_NOTIFICATION_SIZE]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                HvacServiceConstants.HvacCpuComKindConstants.CLIMATE3_SETTING_STATUS,
//                new byte[HvacServiceConstants.CLIMATE3_STATUS_NOTIFICATION_SIZE]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                HvacServiceConstants.HvacCpuComKindConstants.CLIMATE8_SETTING_STATUS,
//                new byte[HvacServiceConstants.CLIMATE8_STATUS_NOTIFICATION_SIZE]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0, new byte[0]);
    }

     /**
     * @brief Method to test setHvacPowerPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHvacPowerPressStatusFront() throws Exception {
        hvacFormatter.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

    /**
     * @brief Method to test setHvacPowerPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHvacPowerPressStatusRear() throws Exception {
        hvacFormatter.setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,true);
    }

//    /**
//     * @brief Method to test HandleAcknowledgeTimerNotify.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testHandleAcknowledgeTimerNotify() throws Exception {
//        IHvacDataChangeNotify listener = mock(IHvacDataChangeNotify.class);
//        hvacFormatter.subscribeHvacDataChangeListener(listener);
//
//        ArrayList<Integer> requestIds = new ArrayList<>();
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.SYNC);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR);
//        requestIds.add( HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL);
//
//        Field stepExprField = hvacFormatter.getClass().getDeclaredField("mRequestIds");
//        FieldSetter.setField(hvacFormatter, stepExprField, requestIds);
//
//
//        Method privateMethod = hvacFormatter.getClass().
//                getDeclaredMethod("handleAcknowledgeTimerNotify");
//        privateMethod.setAccessible(true);


   // }

    /**
     * @brief Method to test getValueFromSharedPreference.
     */
    @Test
    public void test_getValueFromSharedPreference() {
        hvacFormatter.getValueFromSharedPreference("Key");
    }

    /**
     * @brief Method to test getAltRearModeStatus.
     */
    @Test
    public void test_getAltRearModeStatus() {
        hvacFormatter.getAltRearModeStatus();
    }

    /**
     * @brief Method to test getPreviousPowerStatus.
     */
    @Test
    public void test_getPreviousPowerStatus() {
        hvacFormatter.getPreviousPowerStatus();
    }


    /**
     * @brief Method to test getSystemStateModeStatus.
     */
    @Test
    public void test_getSystemStateModeStatus() throws Exception {
        setPrivateMethod("getSystemStateModeStatus")
                .invoke(hvacFormatter);
    }


    /**
     * @brief Method to test resetRearComfortPopupFlag.
     */
    @Test
    public void test_resetRearComfortPopupFlag() throws Exception {
        setPrivateMethod("resetRearComfortPopupFlag")
                .invoke(hvacFormatter);
    }

    /**
     * @brief Method to test getOperationMode.
     */
    @Test
    public void test_getOperationMode() throws Exception {
        setPrivateMethod("getOperationMode")
                .invoke(hvacFormatter);
    }

    /**
     * @brief Method to test setRearComfortPopupFlag.
     */
    @Test
    public void test_setRearComfortPopupFlag() {
        hvacFormatter.setRearComfortPopupFlag(34);
    }

    /**
     * @brief Method to test getRearComfortPopupFlag.
     */
    @Test
    public void test_getRearComfortPopupFlag() {
        hvacFormatter.getRearComfortPopupFlag();
    }

    /**
     * @brief Method to test getLastHvacOnStatus.
     */
    @Test
    public void test_getLastHvacOnStatus() {
        hvacFormatter.getLastHvacOnStatus();
    }

    /**
     * @brief Method to test updateTimeOutAcknowledgeNotify.
     */
    @Test
    public void test_updateTimeOutAcknowledgeNotify() throws Exception {
        int [] fetureIds = { HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceInterfaceConstants
                .FeatureKind.MAX_AIR_CONDITION, HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE, HvacServiceInterfaceConstants
                .FeatureKind.FRONT_DEFROST, HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST, HvacServiceInterfaceConstants
                .FeatureKind.MAX_DEFROST, HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST, HvacServiceInterfaceConstants
                .FeatureKind.RECIRCULATION, HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceInterfaceConstants
                .FeatureKind.SYNC, HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER, HvacServiceInterfaceConstants.FeatureKind
                .ALTERNATIVE_HVAC_POWER_STATUS, HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC, HvacServiceInterfaceConstants.FeatureKind
                .AIR_FLOW_MODE, HvacServiceInterfaceConstants.FeatureKind.REAR_MODE, HvacServiceInterfaceConstants.FeatureKind
                .REAR_LOCK, HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT, HvacServiceInterfaceConstants.FeatureKind
                .REAR_BLOWER_INCREMENT};
        for (int feartureId : fetureIds) {
            setPrivateMethod("updateTimeOutAcknowledgeNotify", int.class, int.class)
                    .invoke(hvacFormatter, feartureId, 1);
        }
    }

    /**
     * @brief Method to test handleTimeoutAcknowledgeNotify.
     */
    @Test
    public void test_handleTimeoutAcknowledgeNotify() throws Exception {
        setPrivateMethod("handleTimeoutAcknowledgeNotify", int.class)
                .invoke(hvacFormatter, 12);
    }

    /**
     * @brief Method to test handleTimeoutAcknowledgeNotify exception case.
     */
    @Test
    public void test_handleTimeoutAcknowledgeNotify_exception() throws Exception {
        when(mHvacCache.get(12)).thenThrow(NullPointerException.class);
        setPrivateMethod("handleTimeoutAcknowledgeNotify", int.class)
                .invoke(hvacFormatter, 12);
    }

    /**
     * @brief Method to test setTemperatureUnitCommand.
     */
    @Test
    public void test_setTemperatureUnitCommand() throws Exception {
        setPrivateMethod("setTemperatureUnitCommand", byte[].class)
                .invoke(hvacFormatter, new byte[]{2,5,3,8,23});
    }

    /**
     * @brief Method to test getHvacAvailabilityComplete.
     */
    @Test
    public void test_getHvacAvailabilityComplete() {
        hvacFormatter.getHvacAvailabilityComplete();
    }

    /**
     * @brief Method to test onConfigValueReceived method of IVehicleCfgServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void test_onConfigValueReceived() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mVehicleCfgServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived",String.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,"configConstant", 2);
    }

    /**
     * @brief Method to test onConfigValueReceived method of IVehicleCfgServiceListener with both
     * Integer parameter.
     * @throws Exception : exception
     */
    @Test
    public void test_onConfigValueReceived_withBothParameterInteger() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mVehicleCfgServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived",int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,5, 2);
        method.invoke(privateField,3074, 2);
    }

    /**
     * @brief Method to test onConfigValueReceived method of IVehicleCfgServiceListener with both
     * String parameter.
     * @throws Exception : exception
     */
    @Test
    public void test_onConfigValueReceived_withBothParameterString() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mVehicleCfgServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived",String.class, String.class);
        method.setAccessible(true);
        method.invoke(privateField,"configConstant", "value");
    }

    /**
     * @brief Method to test onTick method of ITimerHandler.
     * @throws Exception : exception
     */
    @Test
    public void test_onTick() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mResponseTimerAck");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTick",long.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,34, 8);
    }

    /**
     * @brief Method to test onFinish method of ITimerHandler.
     * @throws Exception : exception
     */
    @Test
    public void test_onFinish() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mResponseTimerAck");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onFinish", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 8);
    }

    /**
     * @brief Method to test onTick method of ITimerHandler.
     * @throws Exception : exception
     */
    @Test
    public void test_onTick_iTimerHandler() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mRequestTimerAck");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTick",long.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,34, 8);
    }

    /**
     * @brief Method to test onFinish method of ITimerHandler.
     * @throws Exception : exception
     */
    @Test
    public void test_onFinish_iTimerHandler() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mRequestTimerAck");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onFinish", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 8);
    }

    /**
     * @brief Method to test notifyTlmStatus method of ITlmStatusNotify.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyTlmStatus() throws Exception {
        Field field = hvacFormatter.getClass()
                .getDeclaredField("mTlmStatusNotify");
        field.setAccessible(true);
        Object privateField = field.get(hvacFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyTlmStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, true);
    }
}
