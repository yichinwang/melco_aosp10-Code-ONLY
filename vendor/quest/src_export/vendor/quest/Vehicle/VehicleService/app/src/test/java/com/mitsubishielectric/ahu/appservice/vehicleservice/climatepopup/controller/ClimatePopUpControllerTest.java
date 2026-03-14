/**
 * @file       ClimatePopUpControllerTest.java
 * @brief      ClimatePopUpControllerTest class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Context;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar.IStatusUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PopupConfiguration;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Method to update the details to the details.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ClimatePopUpController.class, ClimatePopUpManager.class,LogUtility.class,ComfortFeature.class,FeatureSetServiceManager.class,
        ComfortSeatServiceManager.class,HvacServiceManager.class, ClimatePopupUtil.class, Looper.class,
        StatusTempProgressHandler.class, VehiclePwrManager.class, IsmManager.class, ClimateCallProperty.class,
        Handler.class})
@Config(manifest = Config.NONE)
public class ClimatePopUpControllerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Instance of the class.
     */

    ClimatePopUpManager mClimatePopUpManager;

    /**
     * Instance of the class.
     */
    @Mock
    PopupConfiguration mLastLaunchedPopUp;

    /**
     * Instance of the class.
     */
    ClimatePopUpController mClimatePopUpController;

    /**
     * Instance of the class.
     */
    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Instance of the class.
     */
    @Mock
    HvacServiceManager mHvacServiceManager;

    /**
     * Instance of VehiclePwrManager.
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Instance of VehiclePwrManager.
     */
    @Mock
    IsmManager mIsmManager;

    /**
     * Instance of ClimateCallProperty.
     */
    @Mock
    ClimateCallProperty mClimateCallProperty;

    @Mock
    LogUtility mLogUtility;

    @Mock
    ClimatePopupUtil mClimatePopupUtil;

    @Mock
    IStatusUpdater mStatusUpdater;

    ComfortFeature comfortFeature;

    HvacSubfunction hvacSubfunction;

    List<HvacSubfunction> mHvacSubfunctionList=new ArrayList<>();

    List<ComfortFeature> mComfortFeatureList=new ArrayList<>();

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimatePopUpController.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimatePopUpController, value);

    }

    /**
     * @brief Initial setup.
     */
    @Before
    public void setUp() throws Exception {
//        mClimatePopUpController = Whitebox.newInstance(ClimatePopUpController.class);
//
//        mLogUtility = Whitebox.newInstance(LogUtility.class);
        suppress(constructor(ClimateCallProperty.class));
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.mockStatic(HvacServiceManager.class);
        when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        mClimatePopUpManager=PowerMockito.mock(ClimatePopUpManager.class);
        StatusTempProgressHandler statusTempProgressHandler=PowerMockito.mock(StatusTempProgressHandler.class);
        whenNew(StatusTempProgressHandler.class).withNoArguments().thenReturn(statusTempProgressHandler);
        PowerMockito.mockStatic(ClimatePopUpManager.class);
        whenNew(ClimatePopUpManager.class).withNoArguments().thenReturn(mClimatePopUpManager);
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        whenNew(ComfortSeatServiceManager.class).withNoArguments()
                .thenReturn(mComfortSeatServiceManager);
        mClimatePopUpController = ClimatePopUpController.getInstance();
        setPrivateField("mComfortSeatServiceManager", mComfortSeatServiceManager);
        setPrivateField("mClimatePopUpManager", mClimatePopUpManager);
        PowerMockito.mockStatic(ClimateCallProperty.class);
        when(ClimateCallProperty.getInstance()).thenReturn(mClimateCallProperty);
        setPrivateField("mClimatePopUpManager", mClimatePopUpManager);
//        hvacSubfunction=Whitebox.newInstance(HvacSubfunction.class);
//        PowerMockito.mockStatic(HvacSubfunction.class);
//       hvacSubfunction=PowerMockito.mock(HvacSubfunction.class);
//       mHvacSubfunctionList.add(hvacSubfunction);
//       when(mHvacServiceManager.getHvacSubfunction()).thenReturn(mHvacSubfunctionList);
//
//        when(hvacSubfunction.getFunctionType()).thenReturn(0);
//        when(hvacSubfunction.getAvailabilityStatus()).thenReturn(true);
//        setPrivateField("mClimatePopupUtil",mClimatePopupUtil);
//        setPrivateField("mComfortSeatServiceManager",mComfortSeatServiceManager);
//        setPrivateField("mStatusUpdater",mStatusUpdater);
//        setPrivateField("mContext",mContext);
//        when(mComfortSeatServiceManager.getHeatedSeatWorkingCondition()).thenReturn(true);
//        when(mComfortSeatServiceManager.getHeatedSeatErrorStatus(0)).thenReturn(0);
//
//


        when(mComfortSeatServiceManager.getComfortFeatureAvailability()).thenReturn(mComfortFeatureList);
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        when(mComfortSeatServiceManager.getSeatDriverSide()).thenReturn(2);
//        when(comfortFeature.getFeatureKind()).thenReturn(0);
//        when(comfortFeature.getAvailabilityStatus()).thenReturn(true);

        setPrivateField("mComfortSeatServiceManager",mComfortSeatServiceManager);
//
        PowerMockito.mockStatic(ClimatePopupUtil.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(mClimatePopupUtil);
//        when(mClimatePopupUtil.getDriverSeatPosition()).thenReturn(1);
//
//        Field f = ClimatePopUpController.class.getDeclaredField("mClimatePopUpManager");
//        f.setAccessible(true);
//        f.set(mClimatePopUpController, mClimatePopUpManager);
//
//        Field util = ClimatePopUpController.class.getDeclaredField("mLoggerInstance");
//        util.setAccessible(true);
//        util.set(mClimatePopUpController, mLogUtility);
//
//        setPrivateField("mScreenConfig",mScreenConfig);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mClimatePopUpController.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_setClimateVisibility() throws Exception {
        mClimatePopUpController.setClimateVisibility(true);
        Field f = ClimatePopUpController.class.getDeclaredField("mIsClimateInForGround");
        f.setAccessible(true);
        boolean value = (boolean) f.get(mClimatePopUpController);
        Assert.assertTrue(value);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_setContext() throws Exception {
        IStatusUpdater mStatusUpdater = mock(IStatusUpdater.class);
        doNothing().when(mStatusUpdater).setContext(any());
        Whitebox.setInternalState(mClimatePopUpController,"mStatusUpdater",mStatusUpdater);
        mClimatePopUpController.setContext(mContext);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_onClimatePowerStatusChanged() throws Exception {
        //when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(null);


//        when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(null);
//        setPrivateField("mClimatePopUpManager",mClimatePopUpManager);
        try {
            mClimatePopUpController
                    .onClimatePowerStatusChanged(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, 1, 1);

        } catch (Exception ex) {
        }
    }
//    /**
//     * @brief Method to check the method is setting the Climate boolean value.
//     * @throws Exception
//     */
    @Test
    public void test_onBlowerModeChanged() throws Exception {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);

        PowerMockito.mockStatic(VehiclePwrManager.class);
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        PowerMockito.mockStatic(IsmManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        when(IsmManager.getInstance()).thenReturn(mIsmManager);
        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isHvacFeatureAvailable(anyInt())).thenReturn(true);

        when(mVehiclePwrManager.onAppStopReceived()).thenReturn(false);
        when(mIsmManager.isSplashScreen()).thenReturn(false);
        when(mIsmManager.isValidSystemState()).thenReturn(true);

        int speed = new Random().nextInt(8);
        mClimatePopUpController.onBlowerModeChanged(HvacServiceInterfaceConstants.ModeStatus.DEFROST,0,
                speed);
    }
//
//    /**
//     * @brief Method to check the method is setting the Climate boolean value.
//     * @throws Exception
//     */
//    @Test
//    public void test_onBlowerModeSupportedChanged() throws Exception {
//        when(mLastLaunchedPopUp.isSupportedValueType(ClimatePopUpConstant
//                .ValueType.BLOWER_MODE_STATE_CHANGED)).thenReturn(true);
//        when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(mLastLaunchedPopUp);
//        int speed = new Random().nextInt(8);
//        mClimatePopUpController.onBlowerModeChanged(HvacServiceInterfaceConstants.ModeStatus.DEFROST,1,
//                speed);
//    }
//
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_onAutoStatusChanged() throws Exception {

//        when(mClimatePopupUtil.isWlScreen(mContext)).thenReturn(true);
//        when(hvacSubfunction.getFunctionType()).thenReturn(1);
//        mClimatePopUpController
//                .onAutoStatusChanged(HvacServiceInterfaceConstants.AutoTempStatus.ON, 0);
//
//        when(hvacSubfunction.getFunctionType()).thenReturn(0);
        mClimatePopUpController
                .onAutoStatusChanged(HvacServiceInterfaceConstants.AutoTempStatus.OFF, 0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_onMaxDefStatusChanged() throws Exception {
        when(mClimatePopupUtil.isWlScreen(mContext)).thenReturn(true);
        mClimatePopUpController.onMaxDefStatusChanged(HvacServiceInterfaceConstants.DefrostStatus.ON);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_onTempChanged() throws Exception {



        for(int i=35;i<50;i++) {
            try {
                mClimatePopUpController.onTempChanged(i, 0,true);
            }
            catch (Exception ex){

            }
        }
    }

    /**
     * @brief Method to test onUnitChanged.
     * @throws Exception
     */
    @Test
    public void test_ononUnitChanged() throws Exception {



        for(int i=35;i<50;i++) {
            try {
                mClimatePopUpController.onUnitChanged(i, 0);
            }
            catch (Exception ex){

            }
        }
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_onSyncStateChange() throws Exception {

        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);

        PowerMockito.mockStatic(FeatureSetServiceManager.class);

        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isHvacFeatureAvailable(anyInt())).thenReturn(true);


        PowerMockito.mockStatic(VehiclePwrManager.class);
        PowerMockito.mockStatic(IsmManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        when(IsmManager.getInstance()).thenReturn(mIsmManager);

        when(mVehiclePwrManager.onAppStopReceived()).thenReturn(false);
        when(mIsmManager.isSplashScreen()).thenReturn(false);
        when(mIsmManager.isValidSystemState()).thenReturn(true);

        mClimatePopUpController.onSyncStateChange(HvacServiceInterfaceConstants.SyncStatus.OFF);
        mClimatePopUpController.onSyncStateChange(HvacServiceInterfaceConstants.SyncStatus.ON);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_onBlowerSpeedChanged() throws Exception {

        int speed = new Random().nextInt(8);
        mClimatePopUpController.onBlowerSpeedChanged(speed, 0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_notifyHeatedSeatStatus() throws Exception {
        when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(null);
        mClimatePopUpController.notifyHeatedSeatStatus(ComfortSeatServiceConstants.DriverSide.LEFT_SIDE
                , 0, true);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_notifyVentedSeatStatus() throws Exception {
        mClimatePopUpController.notifyVentedSeatStatus(12, 45, true);

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test(expected = Exception.class)
    public void test_notifyHeatedSteeringStatus() throws Exception {
        mClimatePopUpController.notifyHeatedSteeringStatus(12,false);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_cancelClimatePopup() throws Exception {
        mClimatePopUpController.cancelClimatePopup();
    }

    /**
     * @brief Method to check the method openStatusClimateOffPopUp.
     * @throws Exception
     */
    @Test
    public void test_openStatusClimateOffPopUp() throws Exception {
        mClimatePopUpController.openStatusClimateOffPopUp(0);
    }

    /**
     * @brief Method to check the method openClimateTempView.
     * @throws Exception
     */
    @Test
    public void test_openClimateTempView() throws Exception {
        mClimatePopUpController.openClimateTempView(0,true);
    }

    /**
     * @brief Method to check the method openComfortDetailsPager.
     * @throws Exception
     */
    @Test
    public void test_openComfortDetailsPager() throws Exception {
        mClimatePopUpController.openComfortDetailsPager(0);
    }

    /**
     * @brief Method to check the method updateLeftHeatedSeat.
     * @throws Exception
     */
    @Test
    public void test_updateLeftHeatedSeat() throws Exception {
        Method method=mClimatePopUpController.getClass().getDeclaredMethod("updateLeftHeatedSeat",int.class,boolean.class,boolean.class,boolean.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpController,2,true,true,true);

    }

    /**
     * @brief Method to check the method updateVentedLeftSeat.
     * @throws Exception
     */
    @Test
    public void test_updateVentedLeftSeat() throws Exception {
        Method method=mClimatePopUpController.getClass().getDeclaredMethod("updateVentedLeftSeat",int.class,boolean.class,boolean.class,boolean.class);
        method.setAccessible(true);
        when(mClimatePopupUtil.getDriverSeatPosition()).thenReturn(0);
        method.invoke(mClimatePopUpController,2,true,true,true);

        when(mClimatePopupUtil.getDriverSeatPosition()).thenReturn(1);
        method.invoke(mClimatePopUpController,2,true,true,true);

    }

    /**
     * @brief Method to check the method updateVentedLeftSeat.
     * @throws Exception
     */
    @Test
    public void test_updateVentedRightSeat() throws Exception {
        Method method=mClimatePopUpController.getClass().getDeclaredMethod("updateVentedRightSeat",int.class,boolean.class,boolean.class,boolean.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpController,2,true,true,true);

    }

    /**
     * @brief Method to check the method updateTempStatusBar.
     * @throws Exception
     */
    @Test
    public void test_updateTempStatusBar() throws Exception {
        Method method=mClimatePopUpController.getClass().getDeclaredMethod("updateTempStatusBar",int.class,int.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpController,36,2);

    }

    /**
     * @brief Method to check the method updateRightHeatedSeat.
     * @throws Exception
     */
    @Test
    public void test_updateRightHeatedSeat() throws Exception {
        Method method=mClimatePopUpController.getClass().getDeclaredMethod("updateRightHeatedSeat",int.class,boolean.class,boolean.class,boolean.class);
        method.setAccessible(true);
        method.invoke(mClimatePopUpController,2,true,true,true);

    }

    /**
     * @brief Method to check the method onStatusTempChanged.
     * @throws Exception
     */
    @Test
    public void test_onStatusTempChanged() throws Exception {
        int[] zones = {36, 47, 48, 63, 70};
        for (int zone : zones) {
            try {
                mClimatePopUpController.onStatusTempChanged(zone, 2);
            } catch (StatusUpdateException statusUpdateException) {
                TraceLog.log(Log.INFO, "Test exception", statusUpdateException.getMessage());
            }
        }
    }

    /**
     * @brief Method to check the method notifyStatusBarHeatedSeatStatus.
     * @throws Exception
     */
    @Test (expected = StatusUpdateException.class)
    public void test_notifyStatusBarHeatedSeatStatus() throws Exception {
        mClimatePopUpController.notifyStatusBarHeatedSeatStatus(35,2);
    }

    /**
     * @brief Method to check the method notifyStatusBarVentedSeatStatus.
     * @throws Exception
     */
    @Test
    public void test_notifyStatusBarVentedSeatStatus() throws Exception {
        mClimatePopUpController.notifyStatusBarVentedSeatStatus(35,2);
    }

    /**
     * @brief Method to check the method notifyVentedSeatErrorStatus.
     * @throws Exception
     */
    @Test
    public void test_notifyVentedSeatErrorStatus() throws Exception {
        List<ComfortFeature> comfortFeatureList = new ArrayList<>();
        when(mComfortSeatServiceManager.getComfortFeatureAvailability()).thenReturn(comfortFeatureList);
        mClimatePopUpController.notifyVentedSeatErrorStatus(35,2);
    }

    /**
     * @brief Method to check the method notifyHeatedSteeringErrorStatus.
     * @throws Exception
     */
    @Test
    public void test_notifyHeatedSteeringErrorStatus() throws Exception {

//        PowerMockito.mockStatic(ComfortFeature.class);
//        ComfortFeature comfortFeature=PowerMockito.mock(ComfortFeature.class);
//       mComfortFeatureList.add(comfortFeature);
//        when(mComfortSeatServiceManager.getComfortFeatureAvailability()).thenReturn(mComfortFeatureList);
        mClimatePopUpController.notifyHeatedSteeringErrorStatus(2);
    }

    /**
     * @brief Method to check the method setRearScreenVisibility.
     * @throws Exception
     */
    @Test
    public void test_setRearScreenVisibility() throws Exception {
        setPrivateField("mClimatePopUpManager", mClimatePopUpManager);
        mClimatePopUpController.setRearScreenVisibility(true);
    }

    /**
     * @brief Method to check the method isAltRearBlowerFeatureAvailable.
     * @throws Exception
     */
    @Test
    public void test_isAltRearBlowerFeatureAvailable() throws Exception {
        setPrivateMethod("isAltRearBlowerFeatureAvailable").invoke(mClimatePopUpController);
    }

    /**
     * @brief Method to check the method onRearClimateStatusChanged.
     */
    @Test
    public void test_onRearClimateStatusChanged() throws StatusUpdateException {
        mClimatePopUpController.onRearClimateStatusChanged();
    }

    /**
     * @brief Method to check the method onRearComfortLockStatusChanged.
     */
    @Test
    public void test_onRearComfortLockStatusChanged() throws StatusUpdateException {
        mClimatePopUpController.onRearComfortLockStatusChanged();
    }

    /**
     * @brief Method to check the method onRearComfortActivationStatusChanged.
     */
    @Test
    public void test_onRearComfortActivationStatusChanged() throws StatusUpdateException {
        mClimatePopUpController.onRearComfortActivationStatusChanged();
    }

    /**
     * @brief Method to check the method manageStatusPopup.
     */
    @Test
    public void test_manageStatusPopup() throws Exception {
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);
        for (int actionId = 0; actionId < 6; actionId++) {
            setPrivateMethod("manageStatusPopup", int.class).invoke(mClimatePopUpController, actionId);
        }
    }

    /**
     * @brief Method to check the method isFeatureAvailable.
     * @throws Exception
     */
    @Test
    public void test_isFeatureAvailable() throws Exception {
        setPrivateMethod("isFeatureAvailable").invoke(mClimatePopUpController);
    }

    /**
     * @brief Method to check the method isPopupNotAllowed.
     * @throws Exception
     */
    @Test
    public void test_isPopupNotAllowed() throws Exception {
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        PowerMockito.mockStatic(IsmManager.class);
        when(IsmManager.getInstance()).thenReturn(mIsmManager);
        setPrivateMethod("isPopupNotAllowed").invoke(mClimatePopUpController);
    }

    /**
     * @brief Method to check the method isClimateControlAutoOn.
     * @throws Exception
     */
    @Test
    public void test_isClimateControlAutoOn() throws Exception {
        setPrivateMethod("isClimateControlAutoOn").invoke(mClimatePopUpController);
    }

    /**
     * @brief Test method for isClimateControlOn.
     */
    @Test
    public void test_isClimateControlOn() {
       boolean status = mClimatePopUpController.isClimateControlOn();
    }

    /**
     * @brief Test method for setStatusbarActionId().
     */
    @Test
    public void test_setStatusbarActionId() {
        mClimatePopUpController.setStatusbarActionId(1);
    }

    /**
     * @brief Test method for notifyCurrentSystemStateStatus().
     */
    @Test
    public void test_notifyCurrentSystemStateStatus() {
        mClimatePopUpController.notifyCurrentSystemStateStatus(false);
    }

    /**
     * @brief Test method for notifyCurrentSystemStateStatus() with parameter true.
     */
    @Test
    public void test_notifyCurrentSystemStateStatus_parameterTrue() {
        mClimatePopUpController.notifyCurrentSystemStateStatus(true);
    }

    /**
     * @brief Method to test notifyCurrentIgnitionStatus().
     */
    @Test
    public void test_notifyCurrentIgnitionStatus() {
        mClimatePopUpController.notifyCurrentIgnitionStatus(false);
    }


    /**
     * @brief Method to test isSeatStatusBarPopup().
     */
    @Test
    public void test_isSeatStatusBarPopup() {
        mClimatePopUpController.isSeatStatusBarPopup();
    }

    /**
     * @brief Method to test isSeatStatusBarPopup() with getLastLaunchedPopUp not null.
     */
    @Test
    public void test_isSeatStatusBarPopup_getLastLauncedPopupNotNull() {
        when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(mLastLaunchedPopUp);
        mClimatePopUpController.isSeatStatusBarPopup();
    }

    /**
     * @brief Method to test isOpenedStatusBarOffPopup().
     */
    @Test
    public void test_isOpenedStatusBarOffPopup() {
        when(mClimatePopUpManager.getLastLaunchedPopUp()).thenReturn(mLastLaunchedPopUp);
        mClimatePopUpController.isOpenedStatusBarOffPopup();
    }

    /**
     * @brief Method to test isControlPopupInScreen().
     */
    @Test
    public void test_isControlPopupInScreen() throws Exception {
        setPrivateMethod("isControlPopupInScreen").invoke(mClimatePopUpController);
    }

    /**
     * @brief Method to test getIsSupported().
     */
    @Test
    public void test_getIsSupported() throws Exception {
        setPrivateMethod("getIsSupported", int.class).invoke(mClimatePopUpController, 12);
    }


    /**
     * @brief Method to test notifyComfortAvailabilityComplete().
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyComfortAvailabilityComplete() {
        PowerMockito.mockStatic(Looper.class);
//        when(Looper.getMainLooper()).thenReturn(mock(Looper.class));
        mClimatePopUpController.notifyComfortAvailabilityComplete();
    }


    /**
     * @brief Method to test updateHeatedSteeringStatusBar().
     */
    @Test
    public void test_updateHeatedSteeringStatusBar() throws Exception {
        setPrivateMethod("updateHeatedSteeringStatusBar", int.class, boolean.class)
                .invoke(mClimatePopUpController, 12, true);
    }

    /**
     * @brief Method to test updateHeatedStatus().
     */
    @Test
    public void test_updateHeatedStatus() throws Exception {
        setPrivateMethod("updateHeatedStatus", int.class, int.class, boolean.class)
                .invoke(mClimatePopUpController, 12, 23, true);
    }

    /**
     * @brief Method to test updateHeatedStatus() with isEnable false.
     */
    @Test
    public void test_updateHeatedStatus_isEnableFalse() throws Exception {
        setPrivateMethod("updateHeatedStatus", int.class, int.class, boolean.class)
                .invoke(mClimatePopUpController, 12, 23, false);
    }

    /**
     * @brief Method to test updateVentedStatus().
     */
    @Test
    public void test_updateVentedStatus() throws Exception {
        setPrivateMethod("updateVentedStatus", int.class, int.class, boolean.class)
                .invoke(mClimatePopUpController, 12, 23, true);
    }

    /**
     * @brief Method to test updateVentedStatus() with isEnable false.
     */
    @Test
    public void test_updateVentedStatus_isEnableFalse() throws Exception {
        setPrivateMethod("updateVentedStatus", int.class, int.class, boolean.class)
                .invoke(mClimatePopUpController, 12, 23, false);
    }

    /**
     * @brief Method to test handleBothCase().
     */
    @Test
    public void test_handleBothCase() throws Exception {
        setPrivateMethod("handleBothCase", int.class, int.class,int.class, boolean.class,
                boolean.class)
                .invoke(mClimatePopUpController, 12, 23, 23, true, true);
    }

    /**
     * @brief Method to test updateSeatStatusBar().
     */
    @Test
    public void test_updateSeatStatusBar() throws Exception {
        setPrivateMethod("updateSeatStatusBar", int.class, boolean.class,
                boolean.class)
                .invoke(mClimatePopUpController, 12, true, true);
    }

    /**
     * @brief Method to test notifyHvacWorkingStatus().
     */
    @Test
    public void test_notifyHvacWorkingStatus() throws Exception {
        setPrivateMethod("notifyHvacWorkingStatus",  boolean.class)
                .invoke(mClimatePopUpController, true);
    }

    /**
     * @brief Method to test isPowerStatusChanged().
     */
    @Test
    public void test_isPowerStatusChanged() throws Exception {
        setPrivateMethod("isPowerStatusChanged", int.class, int.class)
                .invoke(mClimatePopUpController, 12, 15);
    }

    /**
     * @brief Method to test notifyHeatedSteeringWorkingStatus().
     */
    @Test
    public void test_notifyHeatedSteeringWorkingStatus() {
        mClimatePopUpController.notifyHeatedSteeringWorkingStatus(true);
    }

    /**
     * @brief Method to test notifyHeatedSteeringWorkingStatus() with parameter false.
     */
    @Test
    public void test_notifyHeatedSteeringWorkingStatus_parameterFalse() {
        mClimatePopUpController.notifyHeatedSteeringWorkingStatus(false);
    }

    /**
     * @brief Method to test notifyVentedSeatWorkingStatus().
     */
    @Test
    public void test_notifyVentedSeatWorkingStatus() {
        mClimatePopUpController.notifyVentedSeatWorkingStatus(true);
    }

    /**
     * @brief Method to test notifyHeatedSeatErrorStatus().
     */
    @Test(expected = Exception.class)
    public void test_notifyHeatedSeatErrorStatus() throws StatusUpdateException {
        mClimatePopUpController.notifyHeatedSeatErrorStatus(12, 77);
    }

    /**
     * @brief Method to test notifyHeatedSeatStatus().
     */
    @Test(expected = Exception.class)
    public void test_notifyHeatedSeatStatusw() throws StatusUpdateException {
        mClimatePopUpController.notifyHeatedSeatStatus(12, 77, true);
    }

}