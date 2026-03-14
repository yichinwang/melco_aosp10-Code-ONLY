/**
 * @file       VehicleControlsModelTest.java
 * @brief      This file contains test implementation of VehicleControlsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Dhanya T
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleControlsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleControlsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.IVehicleControlsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runner.Runner;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Handler;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleControlsModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlsInterfaceManager.class, IVehicleControlsServiceListener.Stub.class,
        LogUtility.class, SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        VehicleControlsPropertyPool.class})
public class VehicleControlsModelTest {

    /**
     * variable to store mock object of VehicleControlsModel.
     */
    @Mock
    private VehicleControlsModel mVehicleControlsModel;

    /**
     * variable to store mock object of VehicleControlsPropertyPool.
     */
    @Mock
    VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * variable to store mock object of VehicleControlsPresenter.
     */
    @Mock
    IVehicleControlsPresenter mIVehicleControlsPresenter;

    @Mock
    List<VehicleControlOption> availableControlsresenter;

    /**
     * variable to store mock object of VehicleControlsProperty.
     */
    @Mock
    VehicleControlsProperty mChangedControlsId;

    /**
     * Instance of Context.
     */
    @Mock
    public Context mContext;

    /**
     * variable to store mock object of VehicleControlsInterfaceManager.
     */
    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;


    @Mock
    VehicleControlsPresenter mVehicleControlsPresenter;
    /**
     * Variable to store mock object of IVehicleControlsView
     */
    @Mock
    IVehicleControlsView mIVehicleControlsView ;

    /**
     * Instance to store mock object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of SystemSettingsInterfaceManager.
     */
    SystemSettingsInterfaceManager mSystemSettingInterfaceManager;

    /**
     * Instance of VsmServiceInterfaceManager.
     */
    VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsModel, value);
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        mVehicleControlsInterfaceManager = VehicleControlsInterfaceManager.getInstance();
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mVehicleControlsModel = new VehicleControlsModel();
        mSystemSettingInterfaceManager = SystemSettingsInterfaceManager.getInstance();
        mVsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();
        mVehicleControlsPresenter = new VehicleControlsPresenter(mIVehicleControlsView);
        setPrivateField("mVehicleControlsPresenter",mVehicleControlsPresenter);
    }

    /**
     * Method to test initializeControl() method.
     */
    @Test
    public void testInitializeControl() throws Exception {
        setPrivateField("mVehicleControlsInterfaceManager",
                mVehicleControlsInterfaceManager);

        mVehicleControlsModel.initializeControl(mContext);
    }

    /**
     * Method to test deinitializeControl() method.
     */
    @Test
    public void testDeInitializeControl() throws Exception {
        mVehicleControlsModel.deInitializeControl(mContext );
    }

    /**
     * Method to test OnControlServiceConnected() method.
     */
    @Test
    public void testOnControlServiceConnected() throws Exception {
        mVehicleControlsModel.onControlServiceConnected();
    }

    /**
     * @brief Method to test GetControlItemsList() method.
     */
    @Test
    public void testGetControlItemsList() throws Exception {
        ArrayList<ControlListItem> result = mVehicleControlsModel.getControlItemsList();
        Assert.assertEquals(new ArrayList<ControlListItem>(0), result);
    }

    /**
     * @brief Method to test getControlItemsList() method.
     */
    @Test
    public void test_getControlItemsList_vehicleControlsInterfaceManagerNull() throws Exception {
        setPrivateField("mVehicleControlsInterfaceManager", null);
        ArrayList<ControlListItem> result = mVehicleControlsModel.getControlItemsList();
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test StopControlsService() method.
     */
    @Test
    public void testStopControlsService() throws Exception {
        mVehicleControlsModel.stopControlsService(mContext);
    }

    /**
     * Method to test isEnabled() method.
     */
    @Test
    public void testisEnabled() throws Exception, NoSuchMethodException {
        setPrivateMethod("isEnabled", int.class);
    }

    /**
     * Method to test SetControlsListItem() method.
     */
    @Test
    public void testSetControlsListItem() throws Exception {
        mVehicleControlsModel.setControlsListItem(0, 0);
    }

    /**
     * Method to test AddControlsPresenter() method.
     */
    @Test
    public void testAddControlsPresenter() throws Exception {
        mVehicleControlsModel.addControlsPresenter(new VehicleControlsPresenter(new VehicleControlsFragment()), new VehicleControlsPresenter(new VehicleControlsFragment()));
    }

    /**
     * Method to test StartObserving() method.
     */
    @Test
    public void testStartObserving() throws Exception {
        mVehicleControlsModel.startObserving();
    }

    /**
     * Method to test StopObserving() method.
     */
    @Test
    public void testStopObserving() throws Exception {
        mVehicleControlsModel.stopObserving();
    }

    /**
     * Method to test GetStatus() method.
     */
    @Test
    public void testGetStatus() throws Exception {

        int result = mVehicleControlsModel.getStatus(0);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test setStatus() method.
     */
    @Test
    public void testsetStatus() throws Exception, NoSuchMethodException {
        setPrivateMethod("setStatus", int.class, int.class);
    }

    /**
     * Method to test GetAvailabilityStatus() method.
     */
    @Test
    public void testGetAvailabilityStatus() throws Exception {
        int result = mVehicleControlsModel.getAvailabilityStatus(0);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test NotifyControlsPropertyChange() method.
     */
    @Test
    public void testNotifyControlsPropertyChange() throws Exception {
        when(mChangedControlsId.getData()).thenReturn(0);
        when(mChangedControlsId.getPropertyType()).thenReturn(0);
        mVehicleControlsModel.addControlsPresenter(new VehicleControlsPresenter(
                new VehicleControlsFragment()), new VehicleControlsPresenter(new VehicleControlsFragment()));
        mVehicleControlsModel.notifyControlsPropertyChange(0, 0);
    }

    /**
     * Method to test NotifyControlsPropertyChange() method with handler null.
     */
    @Test
    public void testNotifyControlsPropertyChange_handlerNull() throws Exception {
        mVehicleControlsModel.notifyControlsPropertyChange(0, 0);
    }


    /**
     * @brief Method to test getAvailabilityStatus() method.
     */
    @Test
    public void test_getAvailabilityStatus() {
        mVehicleControlsModel.getAvailabilityStatus(1);
    }

    /**
     * @brief Method to test showTrailerNotConnectedPopup() method.
     */
    @Test
    public void test_showTrailerNotConnectedPopup() throws Exception, NoSuchMethodException {
        Field privateField = mSystemSettingInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        privateField.setAccessible(true);
        privateField.set(mSystemSettingInterfaceManager, mLoggerInstance);
        Field vsmPrivateField = mVsmServiceInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        vsmPrivateField.setAccessible(true);
        vsmPrivateField.set(mVsmServiceInterfaceManager, mLoggerInstance);
        setPrivateField("mSystemSettingInterfaceManager", mSystemSettingInterfaceManager);
        setPrivateMethod("showTrailerNotConnectedPopup", int.class, int.class)
                .invoke(mVehicleControlsModel,1, 3);
    }

    /**
     * @brief Method to test setCameraFavoriteStatusChanged() method.
     */
    @Test
    public void test_setCameraFavoriteStatusChanged() {
        mVehicleControlsModel.setCameraFavoriteStatusChanged(1, true);
    }

    /**
     * @brief Method to test setTrailerNotConnectedPopup() method.
     */
    @Test
    public void test_setTrailerNotConnectedPopup() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mSystemSettingInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        privateField.setAccessible(true);
        privateField.set(mSystemSettingInterfaceManager, mLoggerInstance);
        Field vsmPrivateField = mVsmServiceInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        vsmPrivateField.setAccessible(true);
        vsmPrivateField.set(mVsmServiceInterfaceManager, mLoggerInstance);
        mVehicleControlsModel.setTrailerNotConnectedPopup(1, 2);
    }

    /**
     * @brief Method to test isEnabled() method.
     */
    @Test
    public void test_isEnabledp() throws Exception, NoSuchMethodException {
        setPrivateMethod("isEnabled", int.class)
                .invoke(mVehicleControlsModel,1);
    }

    /**
     * @brief Method to test isEnabled() method with invalid
     * working condition.
     */
    @Test
    public void test_isEnabled_invalidWorkingCondition()
            throws Exception, NoSuchMethodException {
        setPrivateMethod("isEnabled", int.class)
                .invoke(mVehicleControlsModel,-1);
    }

    /**
     * @brief Method to test getCameraControlList() method.
     */
    @Test
    public void test_getCameraControlList(){
        mVehicleControlsModel.getCameraControlList(2);
    }

    /**
     * @brief Method to test getActiveViewId() method.
     */
    @Test
    public void test_getActiveViewId(){
        mVehicleControlsModel.getActiveViewId();
    }

    /**
     * @brief Method to test onExternalInputKeyObserved() method.
     */
    @Test
    public void test_onExternalInputKeyObserved(){
        mVehicleControlsModel.onExternalInputKeyObserved(2);
    }

    /**
     * @brief Method to test getControlItems() method.
     */
    @Test
    public void test_getControlItems() throws Exception {
        List<VehicleControlOption> availableControls = new ArrayList<>();
        availableControls.add(new VehicleControlOption(1390, true,
                1,false));
        setPrivateMethod("getControlItems", List.class)
                .invoke(mVehicleControlsModel,availableControls);
    }

    /**
     * @brief Method to test getCameraItemsList() method.
     */
    @Test
    public void test_getCameraItemsList(){
        mVehicleControlsModel.getCameraItemsList();
    }

    /**
     * @brief Method to test getCameraMainItems() method.
     */
    @Test
    public void test_getCameraMainItems() throws Exception {
        List<VehicleControlOption> availableControls = new ArrayList<>();
        int [] optionTypes = { 3133, 3134, 3099, 3105, 200};
        for (int optionType : optionTypes) {
            availableControls.add(new VehicleControlOption(optionType, true,
                    1, false));
            setPrivateMethod("getCameraMainItems", List.class)
                    .invoke(mVehicleControlsModel, availableControls);
        }
    }

    /**
     * @brief Method to test getCameraItems() method.
     */
    @Test
    public void test_getCameraItems() throws Exception {
        List<VehicleControlOption> availableControls = new ArrayList<>();
        int [] controlOptionTypes = {
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VsmServiceInterfaceConstants .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VOLUME_PHONE,
        };

        Field field = VsmServiceInterfaceManager.class
                .getDeclaredField("mLoggerInstance");
        field.setAccessible(true);
        field.set(mVsmServiceInterfaceManager, mLoggerInstance);
        for (int controlOptionType : controlOptionTypes) {
            availableControls
                    .add(new VehicleControlOption(controlOptionType, true,
                            1, false));
            setPrivateMethod("getCameraItems", List.class)
                    .invoke(mVehicleControlsModel, availableControls);
        }
    }


    /**
     * @brief Method to test getCameraItems() method.
     */
    @Test
    public void test_getCameraItems_getStatusNotOne() throws Exception {
        List<VehicleControlOption> availableControls = new ArrayList<>();
        int [] controlOptionTypes = {
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VsmServiceInterfaceConstants .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VOLUME_PHONE,
        };

        Field field = VsmServiceInterfaceManager.class
                .getDeclaredField("mLoggerInstance");
        field.setAccessible(true);
        field.set(mVsmServiceInterfaceManager, mLoggerInstance);
        for (int controlOptionType : controlOptionTypes) {
            availableControls
                    .add(new VehicleControlOption(controlOptionType, true,
                            1, false));
            when(mVehicleControlsModel.getStatus(controlOptionType))
                    .thenReturn(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
        }
        setPrivateMethod("getCameraItems", List.class)
                .invoke(mVehicleControlsModel, availableControls);
    }

}

