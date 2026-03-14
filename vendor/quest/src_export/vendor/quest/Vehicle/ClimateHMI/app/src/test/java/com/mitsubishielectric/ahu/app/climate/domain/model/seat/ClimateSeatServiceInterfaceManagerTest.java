package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.shortcut.ComfortShortcutModel;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to do the unit testing of the class ClimateSeatServiceInterfaceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceListener.class,  ClimateSeatServiceInterfaceManager.class, IComfortSeatServiceInterface.class,
        IComfortSeatServiceInterface.Stub.class, ScreenConfig.class, Util.class, ComponentName.class, ClimatePropertyPool.class})
public class ClimateSeatServiceInterfaceManagerTest {

    /**
     * Instance of ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    @Mock
    IComfortSeatServiceInterface mIComfortSeatServiceInterface;

    /**
     * Instance of ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;
    
    /**
     * Instance of ComfortShortcutModel.
     */
    @Mock
    ComfortShortcutModel mComfortShortcutModel;

    /**
     * Instance of ServiceConnection.
     */
    @Mock
    ServiceConnection mServiceConnection;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IBinder.
     */
    @Mock
    IBinder mIBinder;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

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
     * Instance of ScreenConfig.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimatePropertySeatZone;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimatePropertyTempZone;

    /**
     * Instance of ClimatePropertyPool.
     */
    @Mock
    ClimatePropertyPool mClimatePropertyPool;
    
    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceListener.class));
        PowerMockito.mockStatic(ScreenConfig.class);
        PowerMockito.mockStatic(Util.class);
        PowerMockito.mockStatic(ClimatePropertyPool.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);
        when(Util.getInstance()).thenReturn(mUtil);
        when(ClimatePropertyPool.getInstance()).thenReturn(mClimatePropertyPool);
        mClimateSeatServiceInterfaceManager =  ClimateSeatServiceInterfaceManager.getInstance();

        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        PowerMockito.whenNew(Context.class).withNoArguments().thenReturn(mContext);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE)).thenReturn(mClimatePropertySeatZone);
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE)).thenReturn(mClimatePropertyTempZone);
        when(mClimatePropertyPool.getSeatObservable(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED)).thenReturn(mClimateProperty);

    }

    /**
     * @brief Method to check the setHeatedSeatStatus method.
     */
    @Test
    public void test_setHeatedSeatStatus_pressed() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).setHeatedSeatStatus(0,1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        when(Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getHeatedSeatCurrentLevel")).thenReturn(1);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(0, 0, 1);
    }

    /**
     * @brief Method to check the setHeatedSeatStatus method.
     */
    @Test
    public void test_setHeatedSeatStatus_wl() {
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(0, 0, 1);
    }

    /**
     * @brief Method to check the setHeatedSeatStatus method.
     */
    @Test
    public void test_setHeatedSeatStatus() {
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(0, 0, 1);
        mClimateSeatServiceInterfaceManager.setHeatedSeatStatus(0, 0, 0);

    }

    /**
     * @brief Method to check the setVentedSeatStatus method.
     */
    @Test
    public void test_setVentedSeatStatus() {
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(0, 0, 0);
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(0, 0, 1);
    }

    /**
     * @brief Method to check the setVentedSeatStatus method.
     */
    @Test
    public void test_setVentedSeatStatus_wl() {
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(0, 0, 0);
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(0, 0, 1);
    }

    /**
     * @brief Method to check the setVentedSeatStatus method.
     */
    @Test
    public void test_setVentedSeatStatus_vehicleSpecific() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).setVentedSeatStatus(0,1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        when(Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getVentedSeatCurrentLevel")).thenReturn(1);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setVentedSeatStatus(0, 0, 1);
    }

    /**
     * @brief Method to check the setHeatedStaringStatus method.
     */
    @Test
    public void test_setHeatedStaringStatus_bev() throws Exception{
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).setHeatedSteeringStatus(1);
        when(mScreenConfig.isBevVehicle()).thenReturn(true);
        when( Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getHeatedSteeringCurrentLevel")).thenReturn(1);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setHeatedStaringStatus(0, 1);
    }

    /**
     * @brief Method to check the setHeatedStaringStatus method.
     */
    @Test
    public void test_setHeatedStaringStatus_wl() {
        when(mScreenConfig.isGChreokeeVehicle()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.setHeatedStaringStatus(0, 1);
    }

    /**
     * @brief Method to check the setHeatedStaringStatus method.
     */
    @Test
    public void test_setHeatedStaringStatus() {
        mClimateSeatServiceInterfaceManager.setHeatedStaringStatus(0, 0);
        mClimateSeatServiceInterfaceManager.setHeatedStaringStatus(0, 1);
    }

    /**
     * @brief Method to check the updateCurrentStatus method.
     */
    @Test
    public void test_updateCurrentStatus() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);
        doThrow(RemoteException.class).when(mComfortServiceInitialState)
                .updateCurrentState(Arrays.asList(new ClimateProperty(0, 0)));
        mClimateSeatServiceInterfaceManager.updateCurrentStatus(Arrays
                .asList(new ClimateProperty(0, 0)));

    }

    /**
     * @brief Method to check the bindService method.
     */
    @Test
    public void test_bindService()  {
        mClimateSeatServiceInterfaceManager.bindService(mContext, true);
    }

    /**
     * @brief Method to check the bindService method.
     */
    @Test
    public void test_bindService_shortcut() {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mComfortShortcutModel", mComfortShortcutModel);
        mClimateSeatServiceInterfaceManager.bindService(mContext, true);
    }

    /**
     * @brief Method to check the bindService method.
     */
    @Test
    public void test_bindService_notShortcut() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mComfortShortcutModel", (Object[]) null);
        doThrow(RemoteException.class).when(mComfortServiceInitialState).updateAvailabilityState();
        mClimateSeatServiceInterfaceManager.bindService(mContext, true);
    }

    /**
     * @brief Method to check the bindSeatService method.
     */
    @Test
    public void test_bindSeatService() {
        when(mContext.getApplicationContext()).thenReturn(mContext);
        when(mContext.bindService(mIntent, mServiceConnection, mContext.BIND_AUTO_CREATE)).thenReturn(true);
        mClimateSeatServiceInterfaceManager.bindSeatService(mContext, true);
    }

    /**
     * @brief Method to check the bindSeatService method.
     */
    @Test
    public void test_bindSeatService_false() {
        when(mContext.getApplicationContext()).thenReturn(mContext);
        when(mContext.bindService(mIntent, mServiceConnection, mContext.BIND_AUTO_CREATE)).thenReturn(false);
        mClimateSeatServiceInterfaceManager.bindSeatService(mContext, true);
    }

    /**
     * @brief Method to check the unBindService method.
     */
    @Test
    public void test_unBindService_null() {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIsServiceBinded", true);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        mClimateSeatServiceInterfaceManager.unBindService(mContext);
    }

    /**
     * @brief Method to check the setBinder method.
     */
    @Test
    public void test_setBinder() throws Exception {
        when(IComfortSeatServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mIComfortSeatServiceInterface);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIsFromWidget", false);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mComfortShortcutModel", mComfortShortcutModel);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager, "setBinder", mIBinder);
    }

    /**
     * @brief Method to check the onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected_contextNull() {
        mClimateSeatServiceInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Method to check the onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() {
        when(IComfortSeatServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mIComfortSeatServiceInterface);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mComfortServiceInitialState", mComfortServiceInitialState );
        mClimateSeatServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }


    /**
     * @brief Method to check the onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mContext", mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        mClimateSeatServiceInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Method to check the updateCurrentHeatedSeatStatus method.
     */
    @Test
    public void test_updateCurrentHeatedSeatStatus() {
        when(mClimatePropertyPool.getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT)).thenReturn(mClimateProperty);
        when(mClimateProperty.getAvailability()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSeatStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);

        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSeatStatus(0);
    }

    /**
     * @brief Method to check the updateCurrentVentedSeatStatus method.
     */
    @Test
    public void test_updateCurrentVentedSeatStatus() {
        when(mClimatePropertyPool.getSeatObservable(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT)).thenReturn(mClimateProperty);
        when(mClimateProperty.getAvailability()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.updateCurrentVentedSeatStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
        mClimateSeatServiceInterfaceManager.updateCurrentVentedSeatStatus(0);
    }

    /**
     * @brief Method to check the updateCurrentHeatedSteeringStatus method.
     */
    @Test
    public void test_updateCurrentHeatedSteeringStatus()  {
        when(mClimatePropertyPool.getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL)).thenReturn(mClimateProperty);
        when(mClimateProperty.getAvailability()).thenReturn(true);
        mClimateSeatServiceInterfaceManager.updateCurrentHeatedSteeringStatus();
    }

    /**
     * @brief Method to check the getHeatedSteeringCurrentLevel method.
     */
    @Test
    public void test_getHeatedSteeringCurrentLevel() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface)
                .getHeatedSteeringWheelLevels();
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager, "getHeatedSteeringCurrentLevel");
    }

    /**
     * @brief Method to check the getHeatedSteeringCurrentLevel method.
     */
    @Test
    public void test_getHeatedSteeringCurrentLevel_null() throws Exception {
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager, "getHeatedSteeringCurrentLevel");
    }

    /**
     * @brief Method to check the getVentedSeatCurrentLevel method.
     */
    @Test
    public void test_getVentedSeatCurrentLevel() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface)
                .getVentedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager, "getVentedSeatCurrentLevel");
    }

    /**
     * @brief Method to check the getVentedSeatCurrentLevel method.
     */
    @Test
    public void test_getVentedSeatCurrentLevel_null() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getVentedSeatCurrentLevel");
    }

    /**
     * @brief Method to check the getHeatedSeatCurrentLevel method.
     */
    @Test
    public void test_getHeatedSeatCurrentLevel() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface)
                .getHeatedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getHeatedSeatCurrentLevel");
    }

    /**
     * @brief Method to check the getHeatedSeatCurrentLevel method.
     */
    @Test
    public void test_getHeatedSeatCurrentLevel_null() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"getHeatedSeatCurrentLevel");
    }

    /**
     * @brief Method to check the currentHeatedSteeringStatus method.
     */
    @Test
    public void test_currentHeatedSteeringStatus() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getHeatedSteeringStatus();
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"currentHeatedSteeringStatus");
    }

    /**
     * @brief Method to check the currentHeatedSteeringStatus method.
     */
    @Test
    public void test_currentHeatedSteeringStatus_null() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"currentHeatedSteeringStatus");
    }

    /**
     * @brief Method to check the currentVentedSeatStatus method.
     */
    @Test
    public void test_currentVentedSeatStatus() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getVentedSeatStatus(1);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"currentVentedSeatStatus", 1);
    }

    /**
     * @brief Method to check the currentHeatedSeatStatus method.
     */
    @Test
    public void test_currentHeatedSeatStatus() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getHeatedSeatStatus(1);
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"currentHeatedSeatStatus", 1);
    }

    /**
     * @brief Method to check the updateVehicleModel method.
     */
    @Test
    public void test_updateVehicleModel() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getVehicleModel();
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"updateVehicleModel");
    }

    /**
     * @brief Method to check the updateDriverSide method.
     */
    @Test
    public void test_updateDriverSide() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getDriverSide();
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getTempDriverSide();
        Whitebox.invokeMethod(mClimateSeatServiceInterfaceManager,"updateDriverSide");
    }

    /**
     * @brief Method to check the getCANArchitecture method.
     */
    @Test
    public void test_getCANArchitecture() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getCanArchitecture();
        mClimateSeatServiceInterfaceManager.getCanArchitecture();
    }

    /**
     * @brief Method to check the getCANArchitecture method.
     */
    @Test
    public void test_getCANArchitecture_null() {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", (Object[]) null);
        mClimateSeatServiceInterfaceManager.getCanArchitecture();
    }

    /**
     * @brief Method to check the getComfortShortcutList method.
     */
    @Test
    public void test_getComfortShortcutList() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getComfortShortcutList();
        mClimateSeatServiceInterfaceManager.getComfortShortcutList();

    }

    /**
     * @brief Method to check the saveComfortShortCut method.
     */
    @Test
    public void test_saveComfortShortCut() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).saveComfortShortCut(2, 2);
        mClimateSeatServiceInterfaceManager.saveComfortShortCut(2, 2);
    }

    /**
     * @brief Method to check the getDriverDistractionStatus method.
     */
    @Test
    public void test_getDriverDistractionStatus() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getDriverDistractionStatus();
        mClimateSeatServiceInterfaceManager.getDriverDistractionStatus();
    }

    /**
     * @brief Method to check the setComfortWidgetVisibility method.
     */
    @Test
    public void test_setComfortWidgetVisibility() throws Exception{
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).setWidgetVisibility(true);
        mClimateSeatServiceInterfaceManager.setComfortWidgetVisibility(true);
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", (Object[]) null);
        mClimateSeatServiceInterfaceManager.setComfortWidgetVisibility(true);
    }

    /**
     * @brief Method to check the setShortcutScreenVisible method.
     */
    @Test
    public void test_setShortcutScreenVisible() throws Exception {
        Whitebox.setInternalState(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).setShortcutScreenVisible(true);
        mClimateSeatServiceInterfaceManager.setShortcutScreenVisible(true);
    }

    /**
     * @brief Method to check the addShortcutComfortModelNotifyListener method.
     */
    @Test
    public void test_addShortcutComfortModelNotifyListener() {
        mClimateSeatServiceInterfaceManager.addShortcutComfortModelNotifyListener(mComfortShortcutModel);
    }

    /**
     * @brief Method to check the isServiceBinded method.
     */
    @Test
    public void test_isServiceBinded() throws Exception {
        doThrow(RemoteException.class).when(mIComfortSeatServiceInterface).getCanArchitecture();
        mClimateSeatServiceInterfaceManager.isServiceBinded();
    }

}

