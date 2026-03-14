/**
 * @file       ComfortSeatFormatterTest.java
 * @brief      This file contains the Junit test cases for ComfortSeatFormatter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.IHvacDataChangeNotify;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.TelematicsClimateSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting3Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting3Request;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for ComfortSeatFormatter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({Context.class,PopupControlManager.class,VehicleCpuComManager.class,ScreenConfig.class, VehicleCfgManager.class,
        VehiclePwrManager.class,IVehiclePowerServiceListener.class,ComfortSeatServiceManager.class,
        AbstractCommand.class, TelematicsVehicleSetting3Request.class,ComfortSeatCache.class,
        TelematicsVehicleSetting3Request.class,IPersonalAccountListener.Stub.class,
        PersonalAccountSettingsManager.class, LogUtility.class, })
public class ComfortSeatFormatterTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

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
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of Context
     */
    @Mock
    Util mUtil;

    /**
     * Variable to store object of ComfortSeatFormatter
     */

    ComfortSeatFormatter comfortSeatFormatter;

    /**
     * Mock Variable to store object of Util
     */
    @Mock
    private  HashMap<Integer, Integer> mPropertyValueMap;

    @Mock
    private DdControlManager mDdControlManager;

    ComfortSeatCache mSeatCache;


    /**
     * Instance of LogUtility class.
     */
    @Mock
    LogUtility mLoggerInstance;


    /**
     * Variable to store object of TelematicsClimateSettingRequest
     */
    @Mock
    TelematicsClimateSettingRequest mTelematicsClimateSettingRequest;

    @Mock
    ScreenConfig screenConfig;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = comfortSeatFormatter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(comfortSeatFormatter, value);

    }

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(ScreenConfig.class);
        screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);


        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        PowerMockito.mockStatic(ComfortSeatCache.class);
        mSeatCache=PowerMockito.mock(ComfortSeatCache.class);
        when(ComfortSeatCache.getInstance()).thenReturn(mSeatCache);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        comfortSeatFormatter = new ComfortSeatFormatter();
        setPrivateField("mPropertyValueMap",mPropertyValueMap);
        setPrivateField("mDdControlManager",mDdControlManager);
        setPrivateField("mSeatCache",mSeatCache);
    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        comfortSeatFormatter.setContext(mContext);
    }

    /**
     * @brief Method to test subscribeComfortSeatDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeComfortSeatDataChangeListener() throws Exception {
        IComfortSeatDataChangeNotify listener = mock(IComfortSeatDataChangeNotify.class);
        comfortSeatFormatter.subscribeComfortSeatDataChangeListener(listener);
    }

    /**
     * @brief Method to test unsubscribeComfortSeatDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeComfortDataChangeListener() throws Exception {
        IComfortSeatDataChangeNotify listener = mock(IComfortSeatDataChangeNotify.class);
        comfortSeatFormatter.unsubscribeComfortSeatDataChangeListener(listener);
    }

    /**
     * @brief Method to test unsubscribeComfortSeatDataChangeListener with parameter null.
     */
    @Test
    public void test_unsubscribeComfortSeatDataChangeListener_parameterNull() {
        comfortSeatFormatter.unsubscribeComfortSeatDataChangeListener(null);
    }

    /**
     * @brief Method to test subscribeComfortSeatDataChangeListener with parameter null.
     */
    @Test
    public void test_subscribeComfortSeatDataChangeListener_parameterNull() {
        comfortSeatFormatter.subscribeComfortSeatDataChangeListener(null);
    }


    /**
     * @brief Method to test GetDriverDistractionStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetDriverDistractionStatus() throws Exception {
when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(91);
        comfortSeatFormatter.getDriverDistractionStatus();
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(90);
       // when(mDdControlManager.getJudgementState(EJudgmentType.Type4)).thenReturn(ERestrictionState.RESTRICTED);

        comfortSeatFormatter.getDriverDistractionStatus();
    }

    /**
     * @brief Method to test setHeatedPressedNotPressed.
     * @throws Exception : exception
     */
    @Test
    public void testSetHeatedPressedNotPressed() throws Exception {
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(91);
        comfortSeatFormatter.setHeatedPressedNotPressed(100,1);
        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
         comfortSeatFormatter.setHeatedPressedNotPressed(100,1);

    }

    /**
     * @brief Method to test setVentedPressedNotPressed.
     * @throws Exception : exception
     */
    @Test
    public void testSetVentedPressedNotPressed() throws Exception {
        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)).thenReturn(91);
        comfortSeatFormatter.setVentedPressedNotPressed(100,1);


    }

    /**
     * @brief Method to test subscribeVehiclePwrListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehiclePwrListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehiclePwrServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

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

        comfortSeatFormatter.subscribeVehiclePwrListener();
    }

    /**
     * @brief Method to test DdServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testDdServiceListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mDdServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = null;

            try {
                method = privateField.getClass()
                        .getDeclaredMethod("onJudgementValueReceived", int.class, int.class);
                method.setAccessible(true);
                method.invoke(privateField, 2006, 1);
            } catch (Exception ex) {
            }
    }

    /**
     * @brief Method to test PopupControlListener.
     * @throws Exception : exception
     */
    @Test
    public void testPopupControlListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mPopupControlListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = null;

        try {
            method = privateField.getClass()
                    .getDeclaredMethod("onPopupStateChanged", int.class, int.class,int.class);
            method.setAccessible(true);
            method.invoke(privateField, 2006, 1,0);
        } catch (Exception ex) {
        }
    }
    /**
     * @brief Method to test VehicleCpuComServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testVehicleCpuComServiceListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = null;

        byte [] a= new byte[6];
        for(int i=27;i<85;i++) {
            try {
                method = privateField.getClass()
                        .getDeclaredMethod("notifyData", int.class, byte[].class);
                method.setAccessible(true);
                method.invoke(privateField, i,a );
            }catch (Exception ex){}
        }
//        Method method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, boolean.class);
//        method.setAccessible(true);
//        method.invoke(privateField, ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.WORKING_CONDITION, true);
////
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, int.class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0, 0);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, String[].class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0, new String[0]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.STATUS_CSWM_NOTIFICATION,
//                new byte[HvacServiceConstants.CLIMATE2_STATUS_NOTIFICATION_SIZE]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.STATUS_CCAN3_NOTFICATION,
//                new byte[HvacServiceConstants.CLIMATE3_STATUS_NOTIFICATION_SIZE]);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("notifyData", int.class, byte[].class);
//        method.setAccessible(true);
//        method.invoke(privateField,
//                ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.HYBRID_POWER_TRAIN1_NOTIFICATION,
//                new byte[HvacServiceConstants.CLIMATE8_STATUS_NOTIFICATION_SIZE]);


    }

    /**
     * @brief Method to test subscribeVehicleCfgListener.
     * @throws Exception : exception
     */
    @Test
    public void testVehicleCfgServiceListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCfgServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, "", 0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, String.class);
        method.setAccessible(true);
        method.invoke(privateField, "", "");

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_HEATED_SEAT_LEVELS,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_HEATED_STEERING_LEVELS,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, 0);

        comfortSeatFormatter.subscribeVehicleCfgListener();
    }

    /**
     * @brief Method to test subscribePopupControlListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribePopupControlListener() throws Exception {
        comfortSeatFormatter.subscribePopupControlListener();
    }

    /**
     * @brief Method to test subscribeCpuComListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeCpuComListener() throws Exception {
        comfortSeatFormatter.subscribeCpuComListener();
    }

    /**
     * @brief Method to test subscribeVehicleCfgListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehicleCfgListener() throws Exception {
        comfortSeatFormatter.subscribeVehicleCfgListener();
    }

    /**
     * @brief Method to test setHeatedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHeatedSeatStatusGCherokee() throws Exception {

        TelematicsVehicleSetting3Request vehicleSetting3Request = mock(TelematicsVehicleSetting3Request.class);
        Field fieldReq = comfortSeatFormatter.getClass()
                    .getDeclaredField("mTelematicVehicleSetting3Request");
        FieldSetter.setField(comfortSeatFormatter, fieldReq, vehicleSetting3Request);

        int vehicleModel =  ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE;
        Field stepExprField = comfortSeatFormatter.getClass().getDeclaredField("mVehicleModel");

        for(int i=2;i<5;i++) {
            FieldSetter.setField(comfortSeatFormatter, stepExprField, i);

            comfortSeatFormatter.setHeatedSeatStatus(100, 0, true);
        }
    }

    /**
     * @brief Method to test setHeatedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHeatedSeatStatusBEV() throws Exception {

        TelematicsVehicleSetting3Request vehicleSetting3Request = mock(TelematicsVehicleSetting3Request.class);
        Field fieldReq = comfortSeatFormatter.getClass()
                    .getDeclaredField("mTelematicVehicleSetting3Request");
        FieldSetter.setField(comfortSeatFormatter, fieldReq, vehicleSetting3Request);

        int vehicleModel =  ComfortSeatInterfaceConstants.VehicleModel.BEV;
        Field stepExprField = comfortSeatFormatter.getClass().getDeclaredField("mVehicleModel");
        FieldSetter.setField(comfortSeatFormatter, stepExprField, vehicleModel);

        comfortSeatFormatter.setHeatedSeatStatus(100, 0,true);
    }

    /**
     * @brief Method to test setVentedSeatStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetVentedSeatStatus() throws Exception {
        TelematicsVehicleSetting3Request vehicleSetting3Request =
                mock(TelematicsVehicleSetting3Request.class);
        Field fieldReq = comfortSeatFormatter.getClass()
                .getDeclaredField("mTelematicVehicleSetting3Request");
        FieldSetter.setField(comfortSeatFormatter, fieldReq, vehicleSetting3Request);

        int vehicleModel =  ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE;
        Field stepExprField = comfortSeatFormatter.getClass().getDeclaredField("mVehicleModel");
        FieldSetter.setField(comfortSeatFormatter, stepExprField, vehicleModel);

        comfortSeatFormatter.setVentedSeatStatus( ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT, 0,true);
    }



    /**
     * @brief Method to test notifyShortcutWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyShortcutWorkingCondition() throws Exception {
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        ComfortSeatServiceManager comfortSeatServiceManager=PowerMockito.mock(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(comfortSeatServiceManager);
        when(comfortSeatServiceManager.isSeatsShortcutsEmpty()).thenReturn(false);
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("notifyShortcutWorkingCondition",boolean.class,boolean.class);
        privateMethod.setAccessible(true);

        ArrayList<IComfortSeatDataChangeNotify> mCallbacks = new ArrayList<>();
        IComfortSeatDataChangeNotify iComfortSeatDataChangeNotify=PowerMockito.mock(IComfortSeatDataChangeNotify.class);
        mCallbacks.add(iComfortSeatDataChangeNotify);
        setPrivateField("mCallbacks",mCallbacks);
        privateMethod.invoke(comfortSeatFormatter,true,true);
        privateMethod.invoke(comfortSeatFormatter,false,true);
    }

    /**
     * @brief Method to test notifyStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyStatus() throws Exception {

        ArrayList<IComfortSeatDataChangeNotify> mCallbacks = new ArrayList<>();
        IComfortSeatDataChangeNotify iComfortSeatDataChangeNotify = PowerMockito.mock(IComfortSeatDataChangeNotify.class);
        mCallbacks.add(iComfortSeatDataChangeNotify);
        setPrivateField("mCallbacks", mCallbacks);

        for (int i = 2000; i < 2010; i++) {
            comfortSeatFormatter.notifyStatus(i, 1);
        }
    }
        /**
         * @brief Method to test getTimerStatus.
         * @throws Exception : exception
         */
        @Test
        public void testgetTimerStatus() throws Exception {

            for(int i=100;i<109;i++) {
                comfortSeatFormatter.getTimerStatus(i);
            }

    }
    /**
     * @brief Method to test getWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testGetWorkingCondition() throws Exception {
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("getWorkingCondition");
        privateMethod.setAccessible(true);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mWorkingModeStatus",4);
        setPrivateField("mSpStPrsnt",1);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEngRunStat",3);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEssEngStat",15);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mSpStPrsnt",0);
        privateMethod.invoke(comfortSeatFormatter);
//        when(mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(true);
//        when(mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)).thenReturn(4);
        setPrivateField("mUtil",mUtil);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        //VehicleModel.G_CHEROKEE
        setPrivateField("mVehicleModel",3);

        privateMethod.invoke(comfortSeatFormatter);
        when(mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG)).thenReturn(1);
        setPrivateField("mEssEngSt",7);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEngineSts",2);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEssEngSt",15);
        setPrivateField("mEngineSts",1);
        privateMethod.invoke(comfortSeatFormatter);

        //VehicleModel.COMPASS
        setPrivateField("mVehicleModel",4);

        privateMethod.invoke(comfortSeatFormatter);
        when(mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG)).thenReturn(1);
        setPrivateField("mEssEngSt",7);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEngineSts",2);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEssEngSt",15);
        setPrivateField("mEngineSts",1);
        privateMethod.invoke(comfortSeatFormatter);

        //VehicleModel.COMPASS
        setPrivateField("mVehicleModel",2);

        privateMethod.invoke(comfortSeatFormatter);
        when(mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG)).thenReturn(1);
        setPrivateField("mEssEngSt",7);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEngineSts",2);
        privateMethod.invoke(comfortSeatFormatter);
        setPrivateField("mEssEngSt",15);
        setPrivateField("mEngineSts",1);
        privateMethod.invoke(comfortSeatFormatter);


    }

    /**
     * @brief Method to test setHeatedSteeringStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetHeatedSteeringStatus() throws Exception {

        TelematicsVehicleSetting3Request vehicleSetting3Request =
                mock(TelematicsVehicleSetting3Request.class);
        Field fieldReq = comfortSeatFormatter.getClass()
                .getDeclaredField("mTelematicVehicleSetting3Request");
        FieldSetter.setField(comfortSeatFormatter, fieldReq, vehicleSetting3Request);

        int vehicleModel =  ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE;
        Field stepExprField = comfortSeatFormatter.getClass().getDeclaredField("mVehicleModel");
        FieldSetter.setField(comfortSeatFormatter, stepExprField, vehicleModel);

        comfortSeatFormatter.setHeatedSteeringStatus(0,true);
    }

    /**
     * @brief Method to test handleAcknowledgeTimerNotify.
     * @throws Exception : exception
     */
    @Test
    public void testHandleAcknowledgeTimerNotify() throws Exception {
        IComfortSeatDataChangeNotify listener = mock(IComfortSeatDataChangeNotify.class);
        comfortSeatFormatter.subscribeComfortSeatDataChangeListener(listener);
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("handleAcknowledgeTimerNotify", int.class, int.class);
        privateMethod.setAccessible(true);
        for (int i = 100; i <= 110; i++) {
            privateMethod.invoke(comfortSeatFormatter, i, 0);
        }
    }

    /**
     * @brief Method to test handleReceivedStatusFromCpuCom.
     * @throws Exception : exception
     */
    @Test
    public void testHandleReceivedStatusFromCpuCom() throws Exception {

        boolean workingStatus = true;
        Field fieldReq = comfortSeatFormatter.getClass()
                .getDeclaredField("mFeatureWorkingStatus");
        FieldSetter.setField(comfortSeatFormatter, fieldReq, workingStatus);

        IComfortSeatDataChangeNotify listener = mock(IComfortSeatDataChangeNotify.class);
        comfortSeatFormatter.subscribeComfortSeatDataChangeListener(listener);
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("handleReceivedStatusFromCpuCom", byte[].class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(comfortSeatFormatter, new byte[10]);
    }

    /**
     * @brief Method to test notifyDriverDistractionStatus.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyDriverDistractionStatus() throws Exception {
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("notifyDriverDistractionStatus");
        privateMethod.setAccessible(true);
        privateMethod.invoke(comfortSeatFormatter);
    }

    /**
     * @brief Method to test deleteComfortShortCut.
     */
    @Test
    public void test_deleteComfortShortCut() {
        comfortSeatFormatter.deleteComfortShortCut(23);
    }


    /**
     * @brief Method to test saveComfortShortCut.
     */
    @Test
    public void test_saveComfortShortCut() {
        comfortSeatFormatter.saveComfortShortCut(12,3);
    }

    /**
     * @brief Method to test notifyComfortAvailabilityComplete.
     */
    @Test
    public void test_notifyComfortAvailabilityComplete() {
        comfortSeatFormatter.notifyComfortAvailabilityComplete();
    }

    /**
     * @brief Method to test showDriverDistractionPopup.
     * @throws Exception : exception
     */
    @Test
    public void test_showDriverDistractionPopup() throws Exception {
        PowerMockito.mockStatic(VehicleCfgManager.class);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));

        setPrivateField("mContext", mContext);
        Method privateMethod = comfortSeatFormatter.getClass().
                getDeclaredMethod("showDriverDistractionPopup");
        privateMethod.setAccessible(true);
        privateMethod.invoke(comfortSeatFormatter);
    }

    /**
     * @brief Method to test setShortcutScreenVisible.
     */
    @Test
    public void test_setShortcutScreenVisible() {
        comfortSeatFormatter.setShortcutScreenVisible(true);
    }

    /**
     * @brief Method to test subscribeIpcInterfaceListener.
     */
    @Test
    public void test_subscribeIpcInterfaceListener() {
        comfortSeatFormatter.subscribeIpcInterfaceListener();
    }

    /**
     * @brief Method to test notifyData of IVehicleCpuComServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyData_iVehicleCpuComServiceListener() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, 1, true);
    }

    /**
     * @brief Method to test notifyData of IVehicleCpuComServiceListener with both
     * integer parameters.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyData_iVehicleCpuComServiceListener_valueInteger() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 26, 1);
    }


    /**
     * @brief Method to test notifyData of IVehicleCpuComServiceListener with value string array.
     * @throws Exception : exception
     */
    @Test
    public void test_notifyData_iVehicleCpuComServiceListener_valueStringArray() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, String[].class);
        method.setAccessible(true);
        method.invoke(privateField, 1, new String[]{"value"});
    }

    /**
     * @brief Method to test notifyData of onTimerStopped method of SeatVentRightTimer.
     * @throws Exception : exception
     */
    @Test
    public void test_onTimerStopped_seatVentRightTimer() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mSeatVentRightTimer");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test notifyData of onTimerStopped method of SteeringTimer.
     * @throws Exception : exception
     */
    @Test
    public void test_onTimerStopped_mSteeringTimer() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mSteeringTimer");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test notifyData of onTimerStopped method of SeatVentLeftTimer.
     * @throws Exception : exception
     */
    @Test
    public void test_onTimerStopped_mSeatVentLeftTimer() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mSeatVentLeftTimer");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test notifyData of onTimerStopped method of SeatHeatRightTimer.
     * @throws Exception : exception
     */
    @Test
    public void test_onTimerStopped_mSeatHeatRightTimer() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mSeatHeatRightTimer");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test notifyData of onTimerStopped method of SeatHeatLeftTimer.
     * @throws Exception : exception
     */
    @Test
    public void test_onTimerStopped_mSeatHeatLeftTimer() throws Exception {
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mSeatHeatLeftTimer");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onTimerStopped");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    @Test
    public void test_notifyData_STATUS_CSWM_A1_NOTIFICATION() throws Exception{
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField, 80, new byte[]{1,2,3,4,5,6,7,8,9,0});
    }

    @Test
    public void test_notifyData_STATUS_CSWM_NOTIFICATION() throws Exception{
        Field field = comfortSeatFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(comfortSeatFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField, 80, new byte[]{1,2,3,4,5,6,7,8,9,0});
    }

    @Test
    public void test_handleReceivedStatusFromCpuComManager() throws Exception{
        when(screenConfig.isRuVehicle()).thenReturn(true);
        Whitebox.setInternalState(comfortSeatFormatter,"mFeatureWorkingStatus",true);
        Method method = comfortSeatFormatter.getClass().getDeclaredMethod("handleReceivedStatusFromCpuComManager", byte[].class);
        method.setAccessible(true);
        method.invoke(comfortSeatFormatter,new byte[]{1,2,3,4,5,6,7,8,9,0});
    }
}
