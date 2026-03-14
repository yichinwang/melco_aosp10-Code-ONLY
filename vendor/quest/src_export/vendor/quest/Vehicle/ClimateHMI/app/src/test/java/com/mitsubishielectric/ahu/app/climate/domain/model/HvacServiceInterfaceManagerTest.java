package com.mitsubishielectric.ahu.app.climate.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for HvacServiceInterfaceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ IHvacServiceListener.Stub.class, IHvacServiceInterface.Stub.class, ComponentName.class, ClimatePropertyPool.class, HvacServiceListener.class, HvacServiceInterfaceManager.class,})
public class HvacServiceInterfaceManagerTest {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
     HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of IHvacServiceInterface.
     */
    @Mock
    IHvacServiceInterface mHvacServiceInterface;

    /**
     * Instance of IHvacServiceInterface.
     */
    @Mock
    IHvacServiceListener mIHvacServiceListener;

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of IBinder.
     */
    @Mock
    IBinder mIBinder;

    /**
     * Instance of Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of ServiceConnection.
     */
    @Mock
    ServiceConnection mServiceConnection;
    /**
     * Instance of ComponentName.
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Instance of ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Instance of ClimatePropertyPool.
     */
    @Mock
    ClimatePropertyPool mClimatePropertyPool;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimatePropertyTemp;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.mockStatic(ClimatePropertyPool.class);
        when(ClimatePropertyPool.getInstance()).thenReturn(mClimatePropertyPool);

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        when(mHvacServiceListener.isIgnitionOn()).thenReturn(true);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntent);

        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mHvacServiceInterface", mHvacServiceInterface);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mHvacServiceListener, "mLogUtility", mLogUtility);

    }

    /**
     * @brief test case to run bindService method.
     */
    @Test
    public void test_bindService() {
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_AVAILABILITY_COMPLETE)).thenReturn(mClimateProperty);
        mHvacServiceInterfaceManager.bindService(mContext, true);
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mHvacServiceInterface", (Object[]) null);
        mHvacServiceInterfaceManager.bindService(mContext, true);
    }

    /**
     * @brief test case to run setClimateWidgetVisibility method.
     */
    @Test
    public void test_setClimateWidgetVisibility() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setClimateWidgetAvailability(true);
        mHvacServiceInterfaceManager.setClimateWidgetVisibility(true);
    }

    /**
     * @brief test case to run setClimateWidgetVisibility method.
     */
    @Test
    public void test_setClimateWidgetVisibility_null() throws Exception {
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mHvacServiceInterface", (Object[]) null);
        mHvacServiceInterfaceManager.setClimateWidgetVisibility(true);
    }

    /**
     * @brief test case to run setClimateVisibility method.
     */
    @Test
    public void test_setClimateVisibility() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setComfortScreenAvailability(true);
        mHvacServiceInterfaceManager.setClimateVisibility(true);
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mHvacServiceInterface", (Object[]) null);
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mIsVisibilityUpdateRequired", true);
        mHvacServiceInterfaceManager.setClimateVisibility(true);
    }

    /**
     * @brief test case to run setRearScreenVisibility method.
     */
    @Test
    public void test_setRearScreenVisibility() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setRearScreenVisibility(true);
        mHvacServiceInterfaceManager.setRearScreenVisibility(true);
    }

    /**
     * @brief test case to run unBindServiceFromWidget method.
     */
    @Test
    public void test_unBindServiceFromWidget() {
        doThrow(IllegalArgumentException.class).when(mContext).unbindService(mServiceConnection);
        mHvacServiceInterfaceManager.unBindServiceFromWidget(mContext);
    }

    /**
     * @brief test case to run unBindServiceFromHmi method.
     */
    @Test
    public void test_unBindServiceFromHmi() {
        doThrow(IllegalArgumentException.class).when(mContext).unbindService(mServiceConnection);
        mHvacServiceInterfaceManager.unBindServiceFromHmi(mContext);
    }

    /**
     * @brief test case to run updatePageIndexChange method.
     */
    @Test
    public void test_updatePageIndexChange() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setUserCurrentPageIndex(1,
                true, true);
        mHvacServiceInterfaceManager.updatePageIndexChange(1, true, true);
    }

    /**
     * @brief test case to run setAirCondPressStatus method.
     */
    @Test
    public void test_setAirCondPressStatus() throws Exception{
        doThrow(RemoteException.class).when(mHvacServiceInterface).setAirCondPressStatus(1,1);
        mHvacServiceInterfaceManager.setAirCondPressStatus(0, 0);
    }

    /**
     * @brief test case to run setRecirculationPressStatus method.
     */
    @Test
    public void test_setRecirculationPressStatus() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setRecirculationPressStatus(1);
        mHvacServiceInterfaceManager.setRecirculationPressStatus(0, 0);
    }

    /**
     * @brief test case to run updateSyncStatus method.
     */
    @Test
    public void test_updateSyncStatus() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC, 1);
        mHvacServiceInterfaceManager.updateSyncStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC, 0);
    }

    /**
     * @brief test case to run updateDeforest method.
     */
    @Test
    public void test_updateDeforest() {
        mHvacServiceInterfaceManager.updateDeforest(0, 0);
    }

    /**
     * @brief test case to run updateAuto method.
     */
    @Test
    public void test_updateAuto() {
        mHvacServiceInterfaceManager.updateAuto(0, 0);
    }

    /**
     * @brief test case to run toggleClimatePower method.
     */
    @Test
    public void test_toggleClimatePower() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).setHvacPowerPressStatus(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, 1);
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mHvacServiceInterface", mHvacServiceInterface);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mHandler", mHandler );
        mHvacServiceInterfaceManager.toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, 1);
    }

    /**
     * @brief test case to run toggleClimatePower method.
     */
    @Test
    public void test_toggleClimatePower_null() {
        Whitebox.setInternalState(mHvacServiceInterfaceManager,"mHvacServiceInterface", (Object[]) null);
        mHvacServiceInterfaceManager.toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, 1);
    }


    /**
     * @brief test case to run updateAirFlowMode method.
     */
    @Test
    public void test_updateAirFlowMode() {
        int[] properties = {6, 7, 8, 18, 19, 20,  21, 22, 23};
        for (int j: properties) {
            mHvacServiceInterfaceManager.updateAirFlowMode(j, 0);
        }
    }

    /**
     * @brief test case to run setBlowerSpeed method.
     */
    @Test
    public void test_setBlowerSpeed() throws Exception {
        doThrow(RemoteException.class). when(mHvacServiceInterface).setBlowerPressStatus(HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_BLOWER_SELECT, HvacServiceInterfaceConstants
                        .BlowerButtonType.SELECT,
                1, 4);
        mHvacServiceInterfaceManager.setBlowerSpeed(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_BLOWER_SELECT, HvacServiceInterfaceConstants
                .BlowerButtonType.SELECT, 4, 1);
    }

    /**
     * @brief test case to run setTemperature method.
     */
    @Test
    public void test_setTemperature() throws Exception {
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);

        doThrow(RemoteException.class).when(mHvacServiceInterface).setTemperature(HvacServiceInterfaceConstants
                .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                .FeatureKind.FRONT_TEMPERATURE_INCREASE, 1, temperatureValue);
        mHvacServiceInterfaceManager.setTemperature(HvacServiceInterfaceConstants
                        .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_TEMPERATURE_INCREASE, 1,
                temperatureValue);
    }

    /**
     * @brief test case to run setRearLock method.
     */
    @Test
    public void test_setRearLock() {
        mHvacServiceInterfaceManager.setRearLock(0);
    }

    /**
     * @brief test case to run setRearModePressStatus method.
     */
    @Test
    public void test_setRearModePressStatus() {
        mHvacServiceInterfaceManager.setRearModePressStatus(0, 0);
    }

    /**
     * @brief test case to run updatePropertyDetails method.
     */
    @Test
    public void test_updatePropertyDetails() throws Exception {
        mHvacServiceInterfaceManager.updatePropertyDetails(Collections.singletonList(new ClimateProperty(
                0, 0)));
    }

    /**
     * @brief test case to run onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() throws Exception{
        when(IHvacServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mHvacServiceInterface);
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind
                        .HVAC_AVAILABILITY_COMPLETE)).thenReturn(mClimateProperty);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mIsVisibilityUpdateRequired", true);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mIsFromWidget", true);
        mHvacServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief test case to run onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() {
        mHvacServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief test case to run setBinder method.
     */
    @Test
    public void test_setBinder() throws Exception {
        when(IHvacServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mHvacServiceInterface);
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_AVAILABILITY_COMPLETE)).thenReturn(mClimateProperty);
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mIsFromWidget", false);
        Whitebox.invokeMethod(mHvacServiceInterfaceManager, "setBinder", mIBinder);
    }

    /**
     * @brief test case to run collectFeatureAvailability method.
     */
    @Test
    public void test_collectFeatureAvailability() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getWorkingCondition();
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE)).thenReturn(mClimateProperty);
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE)).thenReturn(mClimatePropertyTemp);
        Whitebox.setInternalState(ClimatePropertyPool.getInstance(), "mLoggerInstance", mLogUtility);
        when(mHvacServiceInterface.getDriverSide()).thenReturn(0);
        mHvacServiceInterfaceManager.collectFeatureAvailability();
    }

    /**
     * @brief test case to run getFrontBlowerSpeed method.
     */
    @Test
    public void test_getFrontBlowerSpeed() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getBlowerFanSpeed(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_BLOWER_CONTROL);
        int result = mHvacServiceInterfaceManager.getFrontBlowerSpeed();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief test case to run getRearBlowerSpeed method.
     */
    @Test
    public void test_getRearBlowerSpeed() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getBlowerFanSpeed(HvacServiceInterfaceConstants
                .FeatureKind.REAR_BLOWER_CONTROL);
        int result = mHvacServiceInterfaceManager.getRearBlowerSpeed();
        Assert.assertEquals( -1, result);
    }

    /**
     * @brief test case to run getFrontClimatePowerStatus method.
     */
    @Test
    public void test_getFrontClimatePowerStatus() throws Exception {
        doThrow(RemoteException.class).when( mHvacServiceInterface)
                .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        mHvacServiceInterfaceManager.getFrontClimatePowerStatus();
    }

    /**
     * @brief test case to run getRearClimatePowerStatus method.
     */
    @Test
    public void test_getRearClimatePowerStatus() throws Exception{
        doThrow(RemoteException.class).when(mHvacServiceInterface).getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
        mHvacServiceInterfaceManager.getRearClimatePowerStatus();
    }

    /**
     * @brief test case to run getWorkingCondition method.
     */
    @Test
    public void test_getWorkingCondition() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getWorkingCondition();
        mHvacServiceInterfaceManager.getWorkingCondition();
    }

    /**
     * @brief test case to run updateAirflowAuto method.
     */
    @Test
    public void test_updateAirflowAuto() {
        mHvacServiceInterfaceManager.updateAirflowAuto();
    }

    /**
     * @brief test case to run updateRearAirflowAuto method.
     */
    @Test
    public void test_updateRearAirflowAuto() {
        mHvacServiceInterfaceManager.updateRearAirflowAuto();
    }

    /**
     * @brief test case to run disableAirflowAutoMode method.
     */
    @Test
    public void test_disableAirflowAutoMode() throws Exception {
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE))
                .thenReturn(mClimateProperty);
        when(mClimateProperty.getAvailability()).thenReturn(true);
        when(mHvacServiceInterface.getTriModeStatus()).thenReturn(0);
        when(mHvacServiceInterface.getAirflowModeStatus()).thenReturn(0);
        mHvacServiceInterfaceManager.disableAirflowAutoMode();
    }

    /**
     * @brief test case to run disableRearAirFlowAutoMode method.
     */
    @Test
    public void test_disableRearAirFlowAutoMode() throws Exception {
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE))
                .thenReturn(mClimateProperty);
        when(mClimateProperty.getAvailability()).thenReturn(true);
        when(mHvacServiceInterface.getRearModeStatus()).thenReturn(0);
        mHvacServiceInterfaceManager.disableRearAirFlowAutoMode();
    }

    /**
     * @brief test case to run getTriModeStatus method.
     */
    @Test
    public void test_getTriModeStatus() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getTriModeStatus();
        Whitebox.invokeMethod(mHvacServiceInterfaceManager,"getTriModeStatus");
    }

    /**
     * @brief test case to run getAirflowModeStatus method.
     */
    @Test
    public void test_getAirflowModeStatus() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getAirflowModeStatus();
        Whitebox.invokeMethod(mHvacServiceInterfaceManager,"getAirFlowModeStatus");
    }

    /**
     * @brief test case to run getAirflowModeStatus method.
     */
    @Test
    public void test_isServiceConnected() throws Exception {
        mHvacServiceInterfaceManager.isServiceConnected();
    }

    /**
     * @brief test case to run getRearModeStatus method.
     */
    @Test
    public void test_getRearModeStatus() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getRearModeStatus();
        Whitebox.invokeMethod(mHvacServiceInterfaceManager,"getRearModeStatus");
    }

    /**
     * @brief test case to run updateDriverSide method.
     */
    @Test
    public void test_updateDriverSide() throws Exception {
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE)).thenReturn(mClimateProperty);
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE)).thenReturn(mClimatePropertyTemp);
        doThrow(RemoteException.class).when(mHvacServiceInterface).getDriverSide();
        Whitebox.invokeMethod(mHvacServiceInterfaceManager, "updateDriverSide");
    }

    /**
     * @brief test case to run updateVehicleModel method.
     */
    @Test
    public void test_updateVehicleModel() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getVehicleModel();
        Whitebox.invokeMethod(mHvacServiceInterfaceManager, "updateVehicleModel");
    }

    /**
     * @brief test case to run updateHvacAvailabilityComplete method.
     */
    @Test
    public void test_updateHvacAvailabilityComplete() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getHvacAvailabilityComplete();
        when(mClimatePropertyPool.getObservable(HvacServiceInterfaceConstants.FeatureKind
                .HVAC_AVAILABILITY_COMPLETE)).thenReturn(mClimateProperty);
        mHvacServiceInterfaceManager.updateHvacAvailabilityComplete();
    }

    /**
     * @brief test case to run getIsSeatFeatureAvailable method.
     */
    @Test
    public void test_getIsSeatFeatureAvailable() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getSeatAvailibilityStatus();
        boolean result = mHvacServiceInterfaceManager.getIsSeatFeatureAvailable();
        Assert.assertFalse(result);
    }

    @Test
    public void test_getCanArchitecture() throws Exception {
        doThrow(RemoteException.class).when(mHvacServiceInterface).getCanArchitecture();
        when(mScreenConfig.getCanArchitectureId()).thenReturn(3);
        mHvacServiceInterfaceManager.getCanArchitecture();
    }

    @Test
    public void test_getCanArchitecture_null() {
        Whitebox.setInternalState(mHvacServiceInterfaceManager, "mHvacServiceInterface", (Object[]) null);
        Whitebox.setInternalState(mScreenConfig, "mLogUtility", mLogUtility);
        mHvacServiceInterfaceManager.getCanArchitecture();
    }
}
