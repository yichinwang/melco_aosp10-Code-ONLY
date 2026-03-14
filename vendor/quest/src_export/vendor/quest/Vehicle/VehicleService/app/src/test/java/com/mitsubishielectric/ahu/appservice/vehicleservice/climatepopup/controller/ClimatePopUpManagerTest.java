/**
 * @file       ClimatePopUpManagerTest.java
 * @brief      ClimatePopUpManagerTest class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupFactory;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModePopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateAlternateRearBlowerPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.DriverNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PassengerNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PopupConfiguration;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatOffPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSyncedPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempAndSeatPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempAndSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavModeWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavSpeedWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavAutoWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavDefrostWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavOffOnWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavTempWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.hvacpopup.ScreenOffHvacPopupManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacDataBuilder;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateDataBuilder;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import javax.annotation.meta.When;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to manage the climate pop up, Handel the popup updater
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ClimatePopUpManager.class, PopupManager.class,ClimatePopupFactory.class,LogUtility.class,Util.class,
        HvacServiceManager.class,PopupManager.class,ClimatePopupFactory.Builder.class,ClimateNavOffOnPopupBuilder.class,
        HvacUpdateDataBuilder.class, StatusTempProgressHandler.class, ScreenOffHvacPopupManager.class,HvacDataBuilder.class})
public class ClimatePopUpManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of the class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the class.
     */
    @Mock
    PopupConfiguration mLastLaunchedPopUp;

    /**
     * Variable to store object of HvacServiceManager
     */
    @Mock
    HvacServiceManager mHvacServiceManager;

    /**
     * Instance of the class.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of the class.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of the class.
     */
    @Mock
    ExtPopupNotificationListener mListener;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnPopupBuilder.Builder mClimateNavBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnWlPopupBuilder.Builder mClimateNavWlBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavAutoPopupBuilder.Builder mClimateNavAutoBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavAutoWlPopupBuilder.Builder mClimateNavAutoWlBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavDefrostPopupBuilder.Builder mClimateNavDefBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavDefrostWlPopupBuilder.Builder mClimateNavWlDefBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavTempPopupBuilder.Builder mClimateNavTempBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavTempWlPopupBuilder.Builder mClimateNavTempWlBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavModePopUpBuilder.Builder mBlowerNavModeBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavModeWlPopUpBuilder.Builder mBlowerNavModeWlBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavSpeedPopUpBuilder.Builder mBlowerNavSpeedBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavSpeedWlPopUpBuilder.Builder mBlowerNavSpeedWlBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvTempAndSeatPopUpBuilder.Builder mStatusDrvTempAndSeatBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusPsgTempAndSeatPopUp.Builder mStatusPsgTempAndSeatBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSyncedPopUp.Builder mStatusDrvPsgTempSyncedBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSeatPopUp.Builder mStatusDrvPsgTempSeatBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSeatOffPopUp.Builder mStatusDrvPsgTempSeatOffBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvTempPopUpBuilder.Builder mStatusDrvTempBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusPsgTempPopUp.Builder mStatusPsgTempBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    DriverNavComfortPopUpBuilder.Builder mDriverNavComfortBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    DriverNavComfortPopUpBuilder mDriverNavComfortPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    PassengerNavComfortPopUpBuilder.Builder mPassengerNavComfortBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    PassengerNavComfortPopUpBuilder mPassengerNavComfortPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateAlternateRearBlowerPopupBuilder.Builder mClimateAlternateRearBlowerBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateAlternateRearBlowerPopupBuilder mClimateAlternateRearBlowerPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnPopupBuilder mClimateNavOffOnPopup;

    /**
     * Instance of ClimatePopUpManager class.
     */
    ClimatePopUpManager mClimatePopUpManager;

    /**
     * Instance of the StatusTempProgressHandler.
     */
    @Mock
    StatusTempProgressHandler mStatusTempProgressHandler;

    /**
     * Instance of the ScreenOffHvacPopupManager.
     */
    @Mock
    ScreenOffHvacPopupManager mScreenOffHvacPopupManager;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of PopupControlManager.
     */
    @Mock
    PopupControlManager mPopupControlManager;

    @Mock
    PopupManager mPopupManager;

    Point point=null;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnPopupBuilder mClimateNavOffOnPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavOffOnWlPopupBuilder mClimateNavOffOnWlPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavAutoPopupBuilder mClimateNavAutoPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavAutoWlPopupBuilder mClimateNavAutoWlPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavDefrostPopupBuilder mClimateNavDefrostPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavDefrostWlPopupBuilder mClimateNavDefrostWlPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavTempPopupBuilder mClimateNavTempPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    ClimateNavTempWlPopupBuilder mClimateNavTempWlPopupBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavModePopUpBuilder mBlowerNavModePopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavModeWlPopUpBuilder mBlowerNavModeWlPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavSpeedPopUpBuilder mBlowerNavSpeedPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    BlowerNavSpeedWlPopUpBuilder mBlowerNavSpeedWlPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvTempAndSeatPopUpBuilder mStatusDrvTempAndSeatPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusPsgTempAndSeatPopUp mStatusPsgTempAndSeatPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSyncedPopUp mStatusDrvPsgTempSyncedPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSeatPopUp mStatusDrvPsgTempSeatPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvPsgTempSeatOffPopUp mStatusDrvPsgTempSeatOffPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusDrvTempPopUpBuilder mStatusDrvTempPopUpBuilder;

    /**
     * Instance of the class.
     */
    @Mock
    StatusPsgTempPopUp mStatusPsgTempPopUpBuilder;

    /**
     * Instance of the class.
     */
    HvacDataBuilder hvacDataBuilder;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimatePopUpManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimatePopUpManager, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mClimatePopUpManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * setup of the class.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(HvacServiceManager.class);
        PowerMockito.when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Util.class);

        PowerMockito.whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        PowerMockito.mockStatic(StatusTempProgressHandler.class);
        PowerMockito.whenNew(StatusTempProgressHandler.class).withNoArguments()
                .thenReturn(mStatusTempProgressHandler);
        PowerMockito.mockStatic(ScreenOffHvacPopupManager.class);
        when(ScreenOffHvacPopupManager.getInstance()).thenReturn(mScreenOffHvacPopupManager);
        mClimatePopUpManager = ClimatePopUpManager.getInstance();

        Field util = ClimatePopUpManager.class.getDeclaredField("mLoggerInstance");
        util.setAccessible(true);
        util.set(mClimatePopUpManager, mLoggerInstance);
        Field context = ClimatePopUpManager.class.getDeclaredField("mContext");
        context.setAccessible(true);
        context.set(mClimatePopUpManager, mContext);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Object object= null;

        point=new Point();
        point.x=20;
        point.y=30;

        PowerMockito.mockStatic(ClimatePopupFactory.Builder.class);
        hvacDataBuilder=PowerMockito.mock(HvacDataBuilder.class);

        setPrivateField("mScreenOffHvacPopupManager",mScreenOffHvacPopupManager);
        Resources resources=PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getDimension(anyInt())).thenReturn((float)2.5);

        setPrivateField("mPopupControlManager",mPopupControlManager);

        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mLastLaunchedPopUp.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        when(mPopupControlManager.createIntent()).thenReturn(mIntent);



     setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);

        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

    }


    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNavBarClimatePowerPopUp() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateNavOff(mContext)).thenReturn(mClimateNavBuilder);
        when(mClimateNavBuilder.setPowerStatus(1)).thenReturn(mClimateNavBuilder);
        when(mClimateNavBuilder.build()).thenReturn(mClimateNavOffOnPopupBuilder);


        mLastLaunchedPopUp=mClimateNavOffOnPopupBuilder;

        when(mClimateNavOffOnPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavOffOnPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        mClimatePopUpManager.openNavBarClimatePowerPopUp(HvacServiceInterfaceConstants
                .PowerStatus.ON);



    }
    /**
     * @brief Method to test openNavBarClimatePowerWlPopUp() with context null.
     */
    @Test
    public void test_openNavBarClimatePowerWlPopUp_withContextNull() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateWlNavOff(mContext)).thenReturn(mClimateNavWlBuilder);
        when(mClimateNavWlBuilder.setPowerStatus(8)).thenReturn(mClimateNavWlBuilder);
        when(mClimateNavWlBuilder.build()).thenReturn(mClimateNavOffOnWlPopupBuilder);



        when(mClimateNavOffOnWlPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavOffOnWlPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavOffOnWlPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavOffOnWlPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavOffOnWlPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavOffOnWlPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
         when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        Method method = setPrivateMethod("openNavBarClimatePowerWlPopUp", int.class);
        method.invoke(mClimatePopUpManager, 8);


    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNavBarAutoPopUp() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateNavAuto(mContext)).thenReturn(mClimateNavAutoBuilder);
        when(mClimateNavAutoBuilder.setAutoStatus(8)).thenReturn(mClimateNavAutoBuilder);
        when(mClimateNavAutoBuilder.build()).thenReturn(mClimateNavAutoPopupBuilder);

        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavAutoPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavAutoPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavAutoPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavAutoPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavAutoPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavAutoPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight((int) mContext.getResources()
                .getDimension(R.dimen.climate_popup_navigation_height))).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth((int)mContext.getResources()
                .getDimension(R.dimen.climate_popup_navigation_width))).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);


        mClimatePopUpManager.openNavBarAutoPopUp(8);
    }

    /**
     * @brief Method to openNavBarAutoWlPopUp.
     * @throws Exception
     */
    @Test
    public void test_openNavBarAutoWlPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateWlNavAuto(mContext)).thenReturn(mClimateNavAutoWlBuilder);
        when(mClimateNavAutoWlBuilder.setAutoStatus(10)).thenReturn(mClimateNavAutoWlBuilder);
        when(mClimateNavAutoWlBuilder.setPowerStatus(10)).thenReturn(mClimateNavAutoWlBuilder);

        when(mClimateNavAutoWlBuilder.build()).thenReturn(mClimateNavAutoWlPopupBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavAutoWlPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavAutoWlPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavAutoWlPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavAutoWlPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavAutoWlPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavAutoWlPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);



        mClimatePopUpManager.openNavBarAutoWlPopUp(10,10);
    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
@Test
    public void test_updateProgressChange() throws Exception {

        mClimatePopUpManager.updateProgressChange(0,1);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNavBarDefPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateNavDefMode(mContext)).thenReturn(mClimateNavDefBuilder);
        when(mClimateNavDefBuilder.setDefType(0)).thenReturn(mClimateNavDefBuilder);

        when(mClimateNavDefBuilder.build()).thenReturn(mClimateNavDefrostPopupBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavDefrostPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavDefrostPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavDefrostPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavDefrostPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavDefrostPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavDefrostPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openNavBarDefPopUp(0);
    }

    /**
     * @brief Method to test openNavBarDefWlPopUp() without context null.
     */
    @Test
    public void test_openNavBarDefWlPopUp_withoutContextNull() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateWlNavDefMode(mContext)).thenReturn(mClimateNavWlDefBuilder);
        when(mClimateNavWlDefBuilder.setDefType(0)).thenReturn(mClimateNavWlDefBuilder);
        when(mClimateNavWlDefBuilder.setPowerStatus(0)).thenReturn(mClimateNavWlDefBuilder);

        when(mClimateNavWlDefBuilder.build()).thenReturn(mClimateNavDefrostWlPopupBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavDefrostWlPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavDefrostWlPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavDefrostWlPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavDefrostWlPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavDefrostWlPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavDefrostWlPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);


        mClimatePopUpManager.openNavBarDefWlPopUp(0,0);
    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNaveBarTempPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateNavTemp(mContext)).thenReturn(mClimateNavTempBuilder);
        when(mClimateNavTempBuilder.setTempStatus(0)).thenReturn(mClimateNavTempBuilder);
        when(mClimateNavTempBuilder.build()).thenReturn(mClimateNavTempPopupBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavTempPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavTempPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavTempPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavTempPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavTempPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavTempPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);



        mClimatePopUpManager.openNaveBarTempPopUp(0, 0);
    }

    /**
     * @brief Method to test openNaveBarTempWlPopUp() without context null.
     */
    @Test
    public void test_openNaveBarTempWlPopUp_withoutContextNull() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateWlNavTemp(mContext)).thenReturn(mClimateNavTempWlBuilder);
        when(mClimateNavTempWlBuilder.setTempStatus(0)).thenReturn(mClimateNavTempWlBuilder);
        when(mClimateNavTempWlBuilder.setPowerStatus(0)).thenReturn(mClimateNavTempWlBuilder);

        when(mClimateNavTempWlBuilder.build()).thenReturn(mClimateNavTempWlPopupBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mClimateNavTempWlPopupBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mClimateNavTempWlPopupBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mClimateNavTempWlPopupBuilder.getPopUpWidth()).thenReturn(2);
        when(mClimateNavTempWlPopupBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mClimateNavTempWlPopupBuilder.getButtonsInfo()).thenReturn(info);
        when(mClimateNavTempWlPopupBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);


        mClimatePopUpManager.openNaveBarTempWlPopUp(0, 0,0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNaveBarBlowerModePopUp() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateNavBlowerMode(mContext)).thenReturn(mBlowerNavModeBuilder);
        when(mBlowerNavModeBuilder.setBlowerMode(0)).thenReturn(mBlowerNavModeBuilder);
        when(mBlowerNavModeBuilder.setBlowerSpeed(0)).thenReturn(mBlowerNavModeBuilder);

        when(mBlowerNavModeBuilder.build()).thenReturn(mBlowerNavModePopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mBlowerNavModePopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mBlowerNavModePopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mBlowerNavModePopUpBuilder.getPopUpWidth()).thenReturn(2);
        when(mBlowerNavModePopUpBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mBlowerNavModePopUpBuilder.getButtonsInfo()).thenReturn(info);
        when(mBlowerNavModePopUpBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);


        mClimatePopUpManager.openNaveBarBlowerModePopUp(0, 0);
    }

    /**
     * @brief Method to test openNaveBarWlBlowerModePopUp() without context null.
     */
    @Test
    public void test_openNaveBarWlBlowerModePopUp_withoutContextNull() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateNavBlowerWlMode(mContext)).thenReturn(mBlowerNavModeWlBuilder);
        when(mBlowerNavModeWlBuilder.setBlowerMode(0)).thenReturn(mBlowerNavModeWlBuilder);
        when(mBlowerNavModeWlBuilder.setModeZone(0)).thenReturn(mBlowerNavModeWlBuilder);

        when(mBlowerNavModeWlBuilder.build()).thenReturn(mBlowerNavModeWlPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mBlowerNavModeWlPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mBlowerNavModeWlPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);
        when(mBlowerNavModeWlPopUpBuilder.getPopUpWidth()).thenReturn(2);
        when(mBlowerNavModeWlPopUpBuilder.getPopUpHeight()).thenReturn(2);
        int [] info=new int[5];
        when(mBlowerNavModeWlPopUpBuilder.getButtonsInfo()).thenReturn(info);
        when(mBlowerNavModeWlPopUpBuilder.getSeekbarInfo()).thenReturn(info);
        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        PowerMockito.whenNew(HvacDataBuilder.class).withNoArguments().thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setHeight(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setWidth(2)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionX(20)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setPositionY(30)).thenReturn(hvacDataBuilder);

        when(hvacDataBuilder.setmButtonsIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setSeekBarResourceIds(info)).thenReturn(hvacDataBuilder);
        when(hvacDataBuilder.setRemoteViews(remoteViews)).thenReturn(hvacDataBuilder);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);


        mClimatePopUpManager.openNaveBarWlBlowerModePopUp(0, 0);
    }


    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openNaveBlowerSpeedPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateNavBlowerSpeed(mContext)).thenReturn(mBlowerNavSpeedBuilder);
        when(mBlowerNavSpeedBuilder.setBlowerStatus(0)).thenReturn(mBlowerNavSpeedBuilder);
        when(mBlowerNavSpeedBuilder.setPowerStatus(0)).thenReturn(mBlowerNavSpeedBuilder);

        when(mBlowerNavSpeedBuilder.build()).thenReturn(mBlowerNavSpeedPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mBlowerNavSpeedPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mBlowerNavSpeedPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        mClimatePopUpManager.openNaveBlowerSpeedPopUp(0,0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */

    public void test_openNaveBlowerSpeedWlPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createClimateWlNavBlowerSpeed(mContext)).thenReturn(mBlowerNavSpeedWlBuilder);
        when(mBlowerNavSpeedWlBuilder.setBlowerStatus(10)).thenReturn(mBlowerNavSpeedWlBuilder);
        when(mBlowerNavSpeedWlBuilder.setPowerStatus(1)).thenReturn(mBlowerNavSpeedWlBuilder);

        when(mBlowerNavSpeedWlBuilder.build()).thenReturn(mBlowerNavSpeedWlPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mBlowerNavSpeedWlPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mBlowerNavSpeedWlPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        mClimatePopUpManager.openNaveBlowerSpeedWlPopUp(10, 1);
    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openStatusDriverDetailsPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createDriverTemSeat(mContext)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setSyncStatus(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setDriverPosition(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setDriverTemp(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setHeatedLevel(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setVentedLevel(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setHeatedWheelLevel(0)).thenReturn(mStatusDrvTempAndSeatBuilder);

        when(mStatusDrvTempAndSeatBuilder.setHeatedStatus(0)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setVentedStatus(1)).thenReturn(mStatusDrvTempAndSeatBuilder);
        when(mStatusDrvTempAndSeatBuilder.setStaringStatus(0)).thenReturn(mStatusDrvTempAndSeatBuilder);

        when(mStatusDrvTempAndSeatBuilder.build()).thenReturn(mStatusDrvTempAndSeatPopUpBuilder);



        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusDrvTempAndSeatPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusDrvTempAndSeatPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openStatusDriverDetailsPopUp(0, 0, 0, 0,
                0, 0, 0, 1, 0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openStatusPsgDetailsPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createPsgTemSeat(mContext)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setSyncStatus(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setDriverPosition(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setPassengerTemp(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setHeatedLevel(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setVentedLevel(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setHeatedWheelLevel(0)).thenReturn(mStatusPsgTempAndSeatBuilder);

        when(mStatusPsgTempAndSeatBuilder.setHeatedStatus(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setVentedStatus(0)).thenReturn(mStatusPsgTempAndSeatBuilder);
        when(mStatusPsgTempAndSeatBuilder.setHeatedWheelStatus(0)).thenReturn(mStatusPsgTempAndSeatBuilder);

        when(mStatusPsgTempAndSeatBuilder.build()).thenReturn(mStatusPsgTempAndSeatPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusPsgTempAndSeatPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusPsgTempAndSeatPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openStatusPsgDetailsPopUp(0, 0, 0,
                0, 0,0,0,0,0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openDrvPsgSyncedTempPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createDrvPsgSyncedTemp(mContext)).thenReturn(mStatusDrvPsgTempSyncedBuilder);
        when(mStatusDrvPsgTempSyncedBuilder.setSyncStatus(0)).thenReturn(mStatusDrvPsgTempSyncedBuilder);
        when(mStatusDrvPsgTempSyncedBuilder.setDriverPosition(0)).thenReturn(mStatusDrvPsgTempSyncedBuilder);
        when(mStatusDrvPsgTempSyncedBuilder.setPassengerTemp(0)).thenReturn(mStatusDrvPsgTempSyncedBuilder);
        when(mStatusDrvPsgTempSyncedBuilder.setDriverTemp(0)).thenReturn(mStatusDrvPsgTempSyncedBuilder);


        when(mStatusDrvPsgTempSyncedBuilder.build()).thenReturn(mStatusDrvPsgTempSyncedPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusDrvPsgTempSyncedPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusDrvPsgTempSyncedPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        mClimatePopUpManager.openDrvPsgSyncedTempPopUp(0, 0, 0, 0);
    }



    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void testOpenDrvPsgDetailsPopUp() throws Exception {
        when(ClimatePopupFactory.Builder.createDriverPassengerTempSeat(mContext)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setSyncStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setDriverPosition(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setPassengerTemp(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setDriverTemp(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);

        when(mStatusDrvPsgTempSeatBuilder.setHeatedLevel(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setVentedLevel(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setHeatedWheelLevel(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);

        when(mStatusDrvPsgTempSeatBuilder.setPsgHeatedStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setPsgVentedStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setHeatedWheelStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);

        when(mStatusDrvPsgTempSeatBuilder.setDrvVentedStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);
        when(mStatusDrvPsgTempSeatBuilder.setDrvHeatedStatus(0)).thenReturn(mStatusDrvPsgTempSeatBuilder);

        when(mStatusDrvPsgTempSeatBuilder.build()).thenReturn(mStatusDrvPsgTempSeatPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusDrvPsgTempSeatPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusDrvPsgTempSeatPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openDrvPsgDetailsPopUp(0, 0, 0,
                0, 0, 0, 0, 0, 0,0,0,0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openStatusClimateOffPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createDriverPassengerTempSeatOff(mContext)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverHeatedStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverPosition(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverVentedStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverHeatedLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setHeatedLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverVentedLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setHeatedSteeringWheelLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setHeatedSteeringWheelStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setPassengerHeatedLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setPassengerVentedLevel(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setPassengerVentedStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setDriverHeatedStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setPassengerHeatedStatus(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setSync(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.setZone(0)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);
        when(mStatusDrvPsgTempSeatOffBuilder.setPsgTempAvail(true)).thenReturn(mStatusDrvPsgTempSeatOffBuilder);

        when(mStatusDrvPsgTempSeatOffBuilder.build()).thenReturn(mStatusDrvPsgTempSeatOffPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusDrvPsgTempSeatOffPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusDrvPsgTempSeatOffPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openStatusClimateOffPopUp(0, 0, 0,
                0, 0, 0, 0, 0, 0,0,0,true);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_openDrvTempPopUp() throws Exception {

        when(ClimatePopupFactory.Builder.createDriverTemp(mContext)).thenReturn(mStatusDrvTempBuilder);
        when(mStatusDrvTempBuilder.setSyncStatus(0)).thenReturn(mStatusDrvTempBuilder);
        when(mStatusDrvTempBuilder.setDriverPosition(0)).thenReturn(mStatusDrvTempBuilder);

        when(mStatusDrvTempBuilder.setDriverTemp(0)).thenReturn(mStatusDrvTempBuilder);


        when(mStatusDrvTempBuilder.build()).thenReturn(mStatusDrvTempPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mStatusDrvTempPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mStatusDrvTempPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);
        mClimatePopUpManager.openDrvTempPopUp(0, 0, 0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
   @Test
    public void test_openPsgTempPopUp() throws Exception {
       when(ClimatePopupFactory.Builder.createPassengerTemp(mContext)).thenReturn(mStatusPsgTempBuilder);
       when(mStatusPsgTempBuilder.setSyncStatus(0)).thenReturn(mStatusPsgTempBuilder);
       when(mStatusPsgTempBuilder.setDriverPosition(0)).thenReturn(mStatusPsgTempBuilder);

       when(mStatusPsgTempBuilder.setPassengerTemp(0)).thenReturn(mStatusPsgTempBuilder);


       when(mStatusPsgTempBuilder.build()).thenReturn(mStatusPsgTempPopUpBuilder);


       point=new Point();
       point.x=20;
       point.y=30;
       when(mStatusPsgTempPopUpBuilder.getDisplayPosition()).thenReturn(point);
       ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
       when(mStatusPsgTempPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

       RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
       when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openPsgTempPopUp(0, 0, 0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
   @Test
    public void test_openDrvComfortPopUp() throws Exception {
        when(ClimatePopupFactory.Builder.createComfortDrvPopup(mContext)).thenReturn(mDriverNavComfortBuilder);
        when(mDriverNavComfortBuilder.setChangeType(10)).thenReturn(mDriverNavComfortBuilder);
        when(mDriverNavComfortBuilder.setDriverPosition(10)).thenReturn(mDriverNavComfortBuilder);

        when(mDriverNavComfortBuilder.setLevelStatus(10)).thenReturn(mDriverNavComfortBuilder);
        when(mDriverNavComfortBuilder.setAppState(true)).thenReturn(mDriverNavComfortBuilder);


        when(mDriverNavComfortBuilder.build()).thenReturn(mDriverNavComfortPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mDriverNavComfortPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mDriverNavComfortPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openDrvComfortPopUp(10,10,10,true);
    }

    /**
     * @brief Method to test openPsgComfortPopUp() without context null.
     */
    @Test
    public void test_openPsgComfortPopUp_withoutContextNull() throws Exception {
        when(ClimatePopupFactory.Builder.createComfortPsgPopup(mContext)).thenReturn(mPassengerNavComfortBuilder);
        when(mPassengerNavComfortBuilder.setChangeType(7)).thenReturn(mPassengerNavComfortBuilder);
        when(mPassengerNavComfortBuilder.setDriverPosition(2)).thenReturn(mPassengerNavComfortBuilder);

        when(mPassengerNavComfortBuilder.setLevelStatus(4)).thenReturn(mPassengerNavComfortBuilder);
        when(mPassengerNavComfortBuilder.setAppState(true)).thenReturn(mPassengerNavComfortBuilder);


        when(mPassengerNavComfortBuilder.build()).thenReturn(mPassengerNavComfortPopUpBuilder);


        point=new Point();
        point.x=20;
        point.y=30;
        when(mPassengerNavComfortPopUpBuilder.getDisplayPosition()).thenReturn(point);
        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mPassengerNavComfortPopUpBuilder.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        mClimatePopUpManager.openPsgComfortPopUp(2, 7, 4, true);
    }

    /**
     * @brief Method to test openRearClimateModePopup() without context null.
     */
    @Test
    public void test_openRearClimateModePopup_withoutContextNull() throws Exception {
        when(ClimatePopupFactory.Builder.createClimateAlternateRearWarningPopup(mContext)).thenReturn(mClimateAlternateRearBlowerBuilder);
        when(mClimateAlternateRearBlowerBuilder.build()).thenReturn(mClimateAlternateRearBlowerPopUpBuilder);

        mClimatePopUpManager.openRearClimateModePopup();
    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateTemperature() throws Exception {
        mClimatePopUpManager.updateTemperature(0, 0, true);

        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IClimateTempUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        HashMap<Integer, String> textMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IClimateTempUpdater)mLastLaunchedPopUp).updateClimateTempProgress(0,0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setTextMap(textMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.createHvacUpdateData()).thenReturn(hvacUpdateData);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateTemperature(0, 0, true);
        }catch (Exception ex){

        }

        when(mUtil.isPNetArchitecture()).thenReturn(false);
        mClimatePopUpManager.updateTemperature(0, 0, true);

    }


    /**
     * @brief Method to test openPsgComfortPopUp() with context null.
     */
    @Test
    public void test_openPsgComfortPopUp_withContextNull() throws Exception {
        setPrivateField("mContext", null);

        mClimatePopUpManager.openPsgComfortPopUp(2, 7, 4, true);
    }
    /**
     * @brief Method to check the method updateBlowerZoneAndMode.
     * @throws Exception
     */
    @Test
    public void test_UpdateBlowerZoneAndMode() throws Exception {

        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IPowerStatusUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IPowerStatusUpdater)mLastLaunchedPopUp).updateClimatePowerStatusText(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateBlowerZoneAndMode(0,4);
        }catch (Exception ex){

        }




    }

    /**
     * @brief Method to check the method updateBlowerModeAndSpeedBitmap.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerModeAndSpeedBitmap() throws Exception {

        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IClimateBlowerModeUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        ExtPopupReqInfo extPopupReqInfo = PowerMockito.mock(ExtPopupReqInfo.class);
        when(mLastLaunchedPopUp.getReqInfo()).thenReturn(extPopupReqInfo);

        RemoteViews remoteViews=PowerMockito.mock(RemoteViews.class);
        when(extPopupReqInfo.getContent()).thenReturn(remoteViews);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IClimateBlowerModeUpdater)mLastLaunchedPopUp).updateBlowerModeBitmap(0,0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateBlowerModeAndSpeedBitmap(0,0);
        }catch (Exception ex){

        }

        when(mUtil.isPNetArchitecture()).thenReturn(false);
        mClimatePopUpManager.updateBlowerModeAndSpeedBitmap(0,0);


    }
    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updatePowerStatus() throws Exception {

        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IPowerStatusUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IPowerStatusUpdater)mLastLaunchedPopUp).updateClimatePowerStatusText(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= PowerMockito.mock(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updatePowerStatus(0);
        }catch (Exception ex){

        }
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerMode() throws Exception {

        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IClimateBlowerModeUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IClimateBlowerModeUpdater)mLastLaunchedPopUp).updateBlowerModeBitmap(0,0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
                    HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateBlowerMode(0, 0);
        }catch (Exception ex){

        }

        when(mUtil.isPNetArchitecture()).thenReturn(false);
        mClimatePopUpManager.updateBlowerMode(0,0);




    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateBlowerSpeedBitmap() throws Exception {
        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IBlowerSpeedUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);

        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);

            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateBlowerMode(0, 0);
        }catch (Exception ex){

        }

    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void testUpdateDriverSeatVentedStatus() throws Exception {
        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IComfortDriverVentedUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IComfortDriverVentedUpdater)mLastLaunchedPopUp).updateDriverVentedSeat(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateDriverSeatVentedStatus(0);
        }catch (Exception ex){

        }


    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateDriverSeatHeatedStatus() throws Exception {
        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IComfortDriverHeatedUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IComfortDriverHeatedUpdater)mLastLaunchedPopUp).updateDriverHeatedSeat(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateDriverSeatHeatedStatus(0);
        }catch (Exception ex){

        }


    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void tes_uUpdatePsgSeatVentedStatus() throws Exception {
        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IComfortPsgVentedUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IComfortPsgVentedUpdater)mLastLaunchedPopUp).updatePassengerVentedSeat(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updatePsgSeatVentedStatus(0);
        }catch (Exception ex){

        }


    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updatePsgSeatHeatedStatus() throws Exception {
        mClimatePopUpManager.updatePsgSeatHeatedStatus(0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateHeatedSteeringStatus() throws Exception {
        mLastLaunchedPopUp=mock(PopupConfiguration.class,withSettings().extraInterfaces(IComfortDriverWheelUpdater.class));
        setPrivateField("mLastLaunchedPopUp",mLastLaunchedPopUp);
        when(mLastLaunchedPopUp.getDisplayPosition()).thenReturn(point);

        Bundle bundle=mock(Bundle.class);
        HashMap<Integer, Integer> visibiltyMap=new HashMap<>();
        when(bundle.getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP)).thenReturn(visibiltyMap);
        when(((IComfortDriverWheelUpdater)mLastLaunchedPopUp).updateHeatedWheal(0)).thenReturn(bundle);
        try {
            HvacUpdateData hvacUpdateData= Whitebox.newInstance(HvacUpdateData.class);
            HvacUpdateDataBuilder hvacUpdateDataBuilder=PowerMockito.mock(HvacUpdateDataBuilder.class);
            PowerMockito.whenNew(HvacUpdateDataBuilder.class).withNoArguments().thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setIsTimeoutUpdate(true)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionX(point.x)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setPositionY(point.y)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setHeight(mLastLaunchedPopUp.getPopUpHeight())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setWidth(mLastLaunchedPopUp.getPopUpWidth())).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setVisibilityMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(hvacUpdateDataBuilder.setImageMap(visibiltyMap)).thenReturn(hvacUpdateDataBuilder);
            when(mUtil.isPNetArchitecture()).thenReturn(true);
            mClimatePopUpManager.updateHeatedSteeringStatus(0);
        }catch (Exception ex){

        }


    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_updateSyncState() throws Exception {
        mClimatePopUpManager.updateSyncState(0);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
   @Test
    public void test_cancelPopUp() throws Exception {
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        mClimatePopUpManager.cancelPopUp();
    }








    /**
     * @brief Method to check the method isScreenOff.
     */
    @Test
    public void test_isScreenOff() {
        boolean result = mClimatePopUpManager.isScreenOff();
        Assert.assertFalse(result);
    }

    /**
     * @brief Method to check showBitmapUpdateOnScreenOff.
     */
    @Test
    public void test_showBitmapUpdateOnScreenOff() throws Exception {
        Method method = setPrivateMethod("showBitmapUpdateOnScreenOff",
                Bundle.class);
        method.invoke(mClimatePopUpManager, mBundle);
    }

    /**
     * @brief Method to check showBitmapUpdateOnScreenOff with parameter null.
     */
    @Test
    public void test_showBitmapUpdateOnScreenOff_parameterNull() throws Exception {
        Bundle bundle = null;
        Method method = setPrivateMethod("showBitmapUpdateOnScreenOff",
                Bundle.class);
        method.invoke(mClimatePopUpManager, bundle);
    }

    /**
     * @brief Method to check showTextUpdateOnScreenOff.
     */
    @Test
    public void test_showTextUpdateOnScreenOff() throws Exception {
        Method method = setPrivateMethod("showTextUpdateOnScreenOff",
                Bundle.class);
        method.invoke(mClimatePopUpManager, mBundle);
    }

    /**
     * @brief Method to check showTextUpdateOnScreenOff with parameter null.
     */
    @Test
    public void test_showTextUpdateOnScreenOff_parameterNull() throws Exception {
        Bundle bundle = null;
        Method method = setPrivateMethod("showTextUpdateOnScreenOff",
                Bundle.class);
        method.invoke(mClimatePopUpManager, bundle);
    }

    /**
     * @brief Method to test openRearClimateModePopup() with context null.
     */
    @Test
    public void test_openRearClimateModePopup_withContextNull() throws Exception {
        setPrivateField("mContext", null);
        mClimatePopUpManager.openRearClimateModePopup();
    }

    /**
     * @brief Method to test openRearComfortUnlockPopup().
     */
    @Test
    public void test_openRearComfortUnlockPopup() {
        Resources resources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(VehicleServiceConstants.PopupConstant
                .REAR_COMFORT_UNLOCK_POPUP_TITLE, CommonControlConstants.RESOURSE_TYPE_STRING,
                "hmi.common.resources")).thenReturn(12);
        mClimatePopUpManager.openRearComfortUnlockPopup();
    }

    /**
     * @brief Method to test updateZone().
     */
    @Test
    public void test_updateZone() throws Exception {
        Method method = setPrivateMethod("updateZone", int.class);
        method.invoke(mClimatePopUpManager, 2);
    }




    /**
     * @brief Method to check the method initializePopup.
     */
    @Test
    public void test_initializePopup() {
        mClimatePopUpManager.initializePopup();
    }

    /**
     * @brief Method to check the method resetLastPopup.
     */
    @Test
    public void test_resetLastPopup() {
        mClimatePopUpManager.resetLastPopup();
    }

    /**
     * @brief Method to check the method getLastLaunchedPopUp.
     */
    @Test
    public void test_getLastLaunchedPopUp() {
        mClimatePopUpManager.resetLastPopup();
        PopupConfiguration popupConfiguration = mClimatePopUpManager.getLastLaunchedPopUp();
        Assert.assertNull(popupConfiguration);
    }

    /**
     * @brief Method to test setContext().
     */
    @Test
    public void test_setContext() throws Exception {
        Method method = setPrivateMethod("setContext", Context.class);
        method.invoke(mClimatePopUpManager, mContext);
    }


    /**
     * @brief Method to test openRearComfortActivationPopup().
     */
    @Test
    public void test_openRearComfortActivationPopup() throws Exception {
        Resources resources = Mockito.mock(Resources.class);
        Intent intent = Mockito.mock(Intent.class);
        PowerMockito.when(mContext.getResources()).thenReturn(resources);
        PowerMockito.when(mPopupControlManager.createIntent()).thenReturn(intent);
        Method method = setPrivateMethod("openRearComfortActivationPopup");
        method.invoke(mClimatePopUpManager);
    }


    /**
     * @brief Method to test openNaveBarWlBlowerModePopUp() with context null.
     */
    @Test
    public void test_openNaveBarWlBlowerModePopUp_withContextNull() throws Exception {
        setPrivateField("mContext", null);
        mClimatePopUpManager.openNaveBarWlBlowerModePopUp(0, 0);
    }
    /**
     * @brief Method to test openNaveBarTempWlPopUp() with context null.
     */
    @Test
    public void test_openNaveBarTempWlPopUp_withContextNull() throws Exception {
        setPrivateField("mContext", null);

        mClimatePopUpManager.openNaveBarTempWlPopUp(0, 0,0);
    }
    /**
     * @brief Method to test openNavBarDefWlPopUp() with context null.
     */
    @Test
    public void test_openNavBarDefWlPopUp_withContextNull() throws Exception {
        setPrivateField("mContext", null);
        mClimatePopUpManager.openNavBarDefWlPopUp(0,0);
    }


}
