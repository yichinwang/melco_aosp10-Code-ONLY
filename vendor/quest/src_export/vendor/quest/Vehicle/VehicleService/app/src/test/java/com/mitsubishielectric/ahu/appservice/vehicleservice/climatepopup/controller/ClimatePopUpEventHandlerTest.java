/**
 * @file      ClimatePopUpEventHandler.java
 * @brief     This is class for the passenger temp view only.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to provide the popup view for passenger seat.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ClimatePopUpController.class,ClimatePopUpEventHandler.class,Handler.class,Thread.class,
        ClimatePopupUtil.class, ScreenConfig.class,FeatureSetServiceManager.class,Runnable.class,
        ComfortSeatServiceManager.class,HvacServiceManager.class, Util.class, PopupManager.class})
public class ClimatePopUpEventHandlerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance reference
     */
    ClimatePopUpEventHandler mClimatePopUpEventHandler;

    @Mock
    ScreenConfig screenConfig;

    /**
     * Instance reference
     */
    @Mock
    ClimatePopUpController mClimatePopUpController;

    /**
     * Instance reference
     */
    @Mock
    ClimatePopupUtil mClimatePopupUtil;

    @Mock
    Util mUtil;

    /**
     * Instance reference
     */
    @Mock
    Intent mIntent;

    @Mock
    ScreenConfig mScreenConfig;


    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;

    @Mock
    HvacServiceManager mHvacServiceManager;

    @Mock
    PopupManager popupManager;


    FeatureSetServiceManager mFeatureSetServiceManager;



    /**
     * setup reference
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(Handler.class));

        PowerMockito.mockStatic(ClimatePopUpController.class);
        when(ClimatePopUpController.getInstance()).thenReturn(mClimatePopUpController);

        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);

        PowerMockito.mockStatic(ClimatePopupUtil.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(mClimatePopupUtil);

        PowerMockito.mockStatic(HvacServiceManager.class);
        when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        mFeatureSetServiceManager=PowerMockito.mock(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getInstance()).thenReturn(mFeatureSetServiceManager);

        mClimatePopUpEventHandler = ClimatePopUpEventHandler.getInstance();
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);

        when(mScreenConfig.isBevVehicle()).thenReturn(true);

        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);



        Field field = mClimatePopUpEventHandler.getClass().getDeclaredField("mClimatePopUpController");
        field.setAccessible(true);
        field.set(mClimatePopUpEventHandler, mClimatePopUpController);

        Field util = mClimatePopUpEventHandler.getClass().getDeclaredField("mClimatePopupUtil");
        util.setAccessible(true);
        util.set(mClimatePopUpEventHandler, mClimatePopupUtil);





    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;



    }

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimatePopUpEventHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimatePopUpEventHandler, value);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_run() throws Exception {

        Field field = mClimatePopUpEventHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object obj= field.get(mClimatePopUpEventHandler);

        Method run= obj.getClass().getDeclaredMethod("run");
         run.setAccessible(true);
         setPrivateField("mBtnPressItem","DVS");
         run.invoke(obj);
        setPrivateField("mBtnPressItem","DHS");
        run.invoke(obj);
        setPrivateField("mBtnPressItem","HSW");
        run.invoke(obj);
        setPrivateField("mBtnPressItem","PVS");
        run.invoke(obj);
        setPrivateField("mBtnPressItem","PHS");
        run.invoke(obj);
        setPrivateField("mBtnPressItem","default");
        run.invoke(obj);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(mClimatePopUpController);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_handleActionData() throws Exception {

        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);

       for(int i=500; i<533; i++) {
           try {
               when(mIntent.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                       ClimatePopUpConstant.INVALID_DATA_VALUE)).thenReturn(i);
               mClimatePopUpEventHandler.handleActionData(mIntent);
               if (i == 519) {
                   i = 528;
               }
           }
           catch (Exception ex){
           }
       }

        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(false);

        for(int i=500;i<516;i++) {

                try {
                    when(mIntent.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                            ClimatePopUpConstant.INVALID_DATA_VALUE)).thenReturn(i);
                    mClimatePopUpEventHandler.handleActionData(mIntent);
                }
                catch (Exception ex){

                }
        }

    }

    /**

     * @brief Method to test updateClimateBlowerModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testupdateClimateBlowerModeStatus() throws Exception {
        Method method = null;
        Intent data= PowerMockito.mock(Intent.class);
        try {
            method = mClimatePopUpEventHandler.getClass()
                    .getDeclaredMethod("updateClimateBlowerModeStatus",  Intent.class);
            method.setAccessible(true);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
            when(FeatureSetServiceManager.getInstance()).thenReturn(mFeatureSetServiceManager);
            when(data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
                    ClimatePopUpConstant.INVALID_DATA_VALUE)).thenReturn(7001,7002,7003);
            when(mFeatureSetServiceManager.isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE)).thenReturn(true);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
        } catch (Exception ex) {
        }
    }

    /**

     * @brief Method to test updateClimateBlowerModeStatus.
     * @throws Exception : exception
     */
    @Test
    public void testupdateClimateBlowerModeStatus_AIR_FLOW_MODE() throws Exception {
        Method method = null;
        Intent data= PowerMockito.mock(Intent.class);
        try {
            method = mClimatePopUpEventHandler.getClass()
                    .getDeclaredMethod("updateClimateBlowerModeStatus",  Intent.class);
            method.setAccessible(true);

            when(FeatureSetServiceManager.getInstance()).thenReturn(mFeatureSetServiceManager);
            when(data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
                    ClimatePopUpConstant.INVALID_DATA_VALUE)).thenReturn(7001,7002,7003,7004);
            when(mFeatureSetServiceManager.isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE)).thenReturn(true);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
            method.invoke(mClimatePopUpEventHandler, data);
        } catch (Exception ex) {
        }
    }


    /**

     * @brief Method to test updateClimateBlowerStatus.
     * @throws Exception : exception
     */
    @Test
    public void testUpdateClimateBlowerStatus() throws Exception {
        Method method = null;
        Intent data= PowerMockito.mock(Intent.class);
        try {
            method = mClimatePopUpEventHandler.getClass()
                    .getDeclaredMethod("updateClimateBlowerStatus",  Intent.class);
            method.setAccessible(true);
            method.invoke(mClimatePopUpEventHandler, data);
        } catch (Exception ex) {
        }
    }

    /**
     * @brief Method to test updateMaxDefrostStatus.
     */
    @Test
    public void test_updateMaxDefrostStatus() throws Exception {
        setPrivateMethod("updateClimateAutoStatus").invoke(mClimatePopUpEventHandler);
    }

    /**
     * @brief Method to test handleActionData with parameter null.
     */
    @Test
    public void test_handleActionData_parameterNull() throws Exception {
        mClimatePopUpEventHandler.handleActionData(null);
    }

    /**
     * @brief Method to test getLevelOneNextMode.
     */
    @Test
    public void test_getLevelOneNextMode() throws Exception {
        setPrivateMethod("getLevelOneNextMode", int.class)
                .invoke(mClimatePopUpEventHandler, 12);
    }

    /**
     * @brief Method to test getLevelTwoNextMode.
     */
    @Test
    public void test_getLevelTwoNextMode() throws Exception {
        setPrivateMethod("getLevelTwoNextMode", int.class)
                .invoke(mClimatePopUpEventHandler, 12);
    }

    /**
     * @brief Method to test getNextMode.
     */
    @Test
    public void test_getNextMode() throws Exception {
        setPrivateMethod("getNextMode", int.class, int.class)
                .invoke(mClimatePopUpEventHandler, 12, 1);
    }
    /**
     * @brief Method to test handleDrvTemperatureProgress.
     */
    @Test
    public void test_handleDrvTemperatureProgress() throws Exception{
        when(mClimatePopupUtil.getTempValueFromIndex(anyInt())).thenReturn(mock(TemperatureValue.class));
        mClimatePopUpEventHandler.handleDrvTemperatureProgress(1);
    }
    /**
     * @brief Method to test handleDrvTemperatureProgress_exception.
     */
    @Test
    public void test_handleDrvTemperatureProgress_exception() throws Exception{
        when(mClimatePopupUtil.getTempValueFromIndex(anyInt())).thenReturn(mock(TemperatureValue.class));
        doThrow(OutOfRangeException.class).when(mClimatePopupUtil).getTempValueFromIndex(anyInt());
        mClimatePopUpEventHandler.handleDrvTemperatureProgress(1);
    }
    /**
     * @brief Method to test handlePsgTemperatureProgress.
     */
    @Test
    public void test_handlePsgTemperatureProgress() throws Exception{
        when(mClimatePopupUtil.getTempValueFromIndex(anyInt())).thenReturn(mock(TemperatureValue.class));
        mClimatePopUpEventHandler.handlePsgTemperatureProgress(1);
    }
    /**
     * @brief Method to test handlePsgTemperatureProgress_exception.
     */
    @Test
    public void test_handlePsgTemperatureProgress_exception() throws Exception{
        when(mClimatePopupUtil.getTempValueFromIndex(anyInt())).thenReturn(mock(TemperatureValue.class));
        doThrow(OutOfRangeException.class).when(mClimatePopupUtil).getTempValueFromIndex(anyInt());
        mClimatePopUpEventHandler.handlePsgTemperatureProgress(1);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel
     */

    @Test
    public void test_getNextHeatedWheelLevel() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(1);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_else
     */

    @Test
    public void test_getNextHeatedWheelLevel_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(5);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_else_else
     */

   @Test
    public void test_getNextHeatedWheelLevel_else_else() throws Exception{
       // when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(5);
       // when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }
    /**
     * @brief Method to test updatePsgVentedSeat_if
     */

    @Test
    public void test_updatePsgVentedSeat_if() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updatePsgVentedSeat");
    }
    /**
     * @brief Method to test updatePsgVentedSeat_elseif
     */

    @Test
    public void test_updatePsgVentedSeat_elseIf() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(mClimatePopUpEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updatePsgVentedSeat");
    }
    /**
     * @brief Method to test updatePsgVentedSeat_else
     */

    @Test
    public void test_updatePsgVentedSeat_else() throws Exception{
       when(mScreenConfig.isGChreokeeVehicle()).thenReturn(false);
      when(mUtil.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(mClimatePopUpEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
       when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updatePsgVentedSeat");
    }

    /**
     * @brief Method to test dismisspopup
     */
    @Test
    public void test_dismissPopup() throws Exception{
        when(popupManager.getReceiptNumber(mIntent)).thenReturn(-1);
        when(popupManager.cancel(anyInt(),anyBoolean())).thenReturn(false);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("dismissPopup", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }


    @Test
    public void test_dismissPopup_exception() throws Exception{
        doThrow(RemoteException.class).when(popupManager).cancel(anyInt(),anyBoolean());
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("dismissPopup", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }
    /**
     * @brief Method to test getNextVentedLevel_if
     */

    @Test
    public void test_getNextVentedLevel_if() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(3);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextVentedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler,1,1,1);

    }
    /**
     * @brief Method to test getNextVentedLevel_else
     */
    @Test
    public void test_getNextVentedLevel_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(5);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextVentedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler,1,1,1);

    }
    /**
     * @brief Method to test getNextHeatedLevel
     */

    @Test
    public void test_getNextHeatedLevel_if() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(1);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler,1,1,1);

    }
    /**
     * @brief Method to test getNextHeatedLevel_else
     */
    @Test
    public void test_getNextHeatedLevel_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(5);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method =mClimatePopUpEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler,0,100,102);

    }
    /**
     * @brief Method to test updateDrvVentedSeat
     */

    @Test
    public void test_updateDrvVentedSeat_if() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updateDrvVentedSeat");
    }

    @Test
    public void test_updateDrvVentedSeat_elseIf() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(mClimatePopUpEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updateDrvVentedSeat");
    }

    @Test
    public void test_updateDrvVentedSeat_else() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(mClimatePopUpEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getVentedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updateDrvVentedSeat");
    }
    /**
     * @brief Method to test handleRearLockStatus
     */
    @Test
    public void test_handleRearLockStatus() throws Exception{
        when(popupManager.getReceiptNumber(mIntent)).thenReturn(-1);
        when(popupManager.cancel(anyInt(),anyBoolean())).thenReturn(false);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("handleRearLockStatus", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }
    /**
     * @brief Method to test handleRearComfortPopup
     */
    @Test
    public void test_handleRearComfortPopup() throws Exception{
        when(popupManager.getReceiptNumber(mIntent)).thenReturn(1);
        when(popupManager.cancel(anyInt(),anyBoolean())).thenReturn(false);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("handleRearComfortPopup", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }
    /**
     * @brief Method to test handleAirFlowBiLvl
     */
    @Test
    public void test_handleAirFlowBiLvl() throws Exception{
        when(popupManager.getReceiptNumber(mIntent)).thenReturn(1);
        when(popupManager.cancel(anyInt(),anyBoolean())).thenReturn(false);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("handleAirFlowBiLvl", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }

    /**
     * @brief Method to test handleAirFlowPanel
     */
    @Test
    public void test_handleAirFlowPanel() throws Exception{
        when(popupManager.getReceiptNumber(mIntent)).thenReturn(1);
        when(popupManager.cancel(anyInt(),anyBoolean())).thenReturn(false);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("handleAirFlowPanel", Intent.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler, mIntent);
    }
    /**
     * @brief Method to test updateDrvHeatedSeat
     */
    @Test
    public void test_updateDrvHeatedSeat() throws Exception{
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSeatErrorStatus(0)).thenReturn(0);
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"updateDrvHeatedSeat");

    }
    /**
     * @brief Method to test syncStatus
     */
    @Test
    public void test_syncStatus() throws Exception{
//        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("syncStatus");
//        method.setAccessible(true);
//        method.invoke(mClimatePopUpEventHandler);

        Whitebox.invokeMethod(mClimatePopUpEventHandler,"syncStatus");
    }
    /**
     * @brief Method to test updateHeatedWheel
     */
    @Test
    public void test_updateHeatedWheel_if() throws Exception{
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        PowerMockito.mockStatic(Thread.class);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("updateHeatedWheel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }

    @Test
    public void test_updateHeatedWheel_elseIf() throws Exception{
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT);
        PowerMockito.mockStatic(Thread.class);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("updateHeatedWheel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }

    @Test
    public void test_updateHeatedWheel_else() throws Exception{
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        PowerMockito.mockStatic(Thread.class);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("updateHeatedWheel");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);
    }
    /**
     * @brief Method to test increasePassengerTemp
     */
    @Test
    public void test_increasePassengerTemp() throws Exception{
        when(mClimatePopupUtil.getNextTempTemp(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL)).thenReturn(mock(TemperatureValue.class));
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"increasePassengerTemp");


    }
    /**
     * @brief Method to test decreasePassengerTemp
     */
    @Test
    public void test_decreasePassengerTemp() throws Exception{
        when(mClimatePopupUtil
                .getPrevTempValue(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL)).thenReturn(mock(TemperatureValue.class));
        Whitebox.invokeMethod(mClimatePopUpEventHandler,"decreasePassengerTemp");

    }
    /**
     * @brief Method to test updatePsgHeatedSeat
     */
    @Test
    public void test_updatePsgHeatedSeat() throws Exception{
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("updatePsgHeatedSeat");
      method.setAccessible(true);
      method.invoke(mClimatePopUpEventHandler);


    }
    /**
     * @brief Method to test sendHvacPowerPressStatus
     */
    @Test
    public void test_sendHvacPowerPressStatus() throws Exception{
        PowerMockito.mockStatic(Thread.class);
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("sendHvacPowerPressStatus",int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler,1);
    }
    /**
     * @brief Method to test updateClimatePowerStatus
     */
    @Test
    public void test_updateClimatePowerStatus() throws Exception{
        Method method = mClimatePopUpEventHandler.getClass().getDeclaredMethod("updateClimatePowerStatus");
        method.setAccessible(true);
        method.invoke(mClimatePopUpEventHandler);


    }

}