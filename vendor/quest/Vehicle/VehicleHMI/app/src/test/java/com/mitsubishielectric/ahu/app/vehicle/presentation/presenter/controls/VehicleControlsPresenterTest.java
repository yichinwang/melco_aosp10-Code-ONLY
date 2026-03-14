/**
 * @file VehicleControlsPresenterTest.java
 * @brief This file contains test implementation of VehicleControlsPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.IVehicleControlsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Test for VehicleControlsPresenter class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlsPresenter.class, LogUtility.class,
        VsmServiceInterfaceManager.class})
public class VehicleControlsPresenterTest {

    /**
     * variable to store mock object of VehicleControlsView.
     */
    @Mock
    IVehicleControlsView mVehicleControlsView;

    /**
     * variable to store mock object of VehicleControlsModel.
     */
    @Mock
    VehicleControlsModel mVehicleControlsListModel;

    /**
     * Instance of Context.
     */
    @Mock
    public Context mContext;

    /**
     * variable to store mock object of VehicleControlsFragment.
     */
    @Mock
    VehicleControlsFragment.SettingsShortcutClickListener mSettingsShortcutClickListener;

    /**
     * variable to store mock object of ControlListItem.
     */
    private ArrayList<ControlListItem> mControlsListItems = new ArrayList<>();

    @Mock
    ControlListItem mControlListItem;


    VehicleControlsPresenter mVehicleControlsPresenter;

    /**
     * Instance of VehicleSettingsDetailModel class.
     */
    @Mock
    private VehicleControlsModel mVehicleControlsModel;

    /**
     * Instance of LogUtility class.
     */
    @Mock
    LogUtility mLoggerInstance;


    /**
     * @param name           ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     * @brief Method for reflection of private method with parameter
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsPresenter.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsPresenter, value);
    }

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        whenNew(VehicleControlsModel.class).withNoArguments().thenReturn(mVehicleControlsListModel);
        mVehicleControlsPresenter = new VehicleControlsPresenter(mVehicleControlsView);
        mControlsListItems.add(mControlListItem);

        setPrivateField("mControlsListItems", mControlsListItems);


    }

    /**
     * Method to test initialize() method.
     */
    @Test
    public void testInitialize() throws Exception {
        mVehicleControlsPresenter.initialize(mContext);
    }

    /**
     * Method to test getChangedItem() method.
     */
    @Test
    public void testgetChangedItem() throws Exception {
        setPrivateMethod("getChangedItem", int.class).invoke(mVehicleControlsPresenter, 0);
    }


    /**
     * Method to test deinitialize() method.
     */
    @Test
    public void testDeInitialize() throws Exception {
        mVehicleControlsPresenter.deInitialize(mContext);
    }

    /**
     * Method to test OnControlServiceConnected() method.
     */
    @Test
    public void testOnControlServiceConnected() throws Exception {
        when(mVehicleControlsListModel.getControlItemsList())
                .thenReturn(new ArrayList<ControlListItem>(Arrays
                        .asList(new ControlListItem(0, 0, "drawableId", "title",
                                true, 0, true))));

        mVehicleControlsPresenter.onControlServiceConnected();
    }

    /**
     * Method to test GetControlList() method.
     */
    @Test
    public void testGetControlList() throws Exception {
//        when(mVehicleControlsListModel.getControlItemsList()).thenReturn(new ArrayList<ControlListItem>(Arrays.asList(new ControlListItem(0, 0, "drawableId", "title", true, 0))));
        ArrayList<ControlListItem> result = mVehicleControlsPresenter.getControlList();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test UpdateControlsList()) method.
     */
    @Test
    public void testUpdateControlsList() throws Exception {
        when(mVehicleControlsListModel.getControlItemsList()).thenReturn(new ArrayList<ControlListItem>(Arrays
                .asList(new ControlListItem(0, 0, "drawableId", "title",
                        true, 0, true))));

        mVehicleControlsPresenter.updateControlsList(0);
    }

    /**
     * Method to test StopControlsService() method.
     */
    @Test
    public void testStopControlsService() throws Exception {
        mVehicleControlsPresenter.stopControlsService(mContext);

    }

    /**
     * Method to test LoadControlsItemList( method.
     */
    @Test
    public void testLoadControlsItemList() throws Exception {
        when(mVehicleControlsListModel.getControlItemsList())
                .thenReturn(new ArrayList<ControlListItem>(Arrays.asList(new ControlListItem(0,
                        0, "drawableId", "title", true, 0, true))));

        mVehicleControlsPresenter.loadControlsItemList();
    }

    /**
     * Method to test ShowScrollButton() method.
     */
    @Test
    public void testShowScrollButton() throws Exception {
        mVehicleControlsPresenter.showScrollButton(0);
    }

    /**
     * Method to test IsControlsListEmpty() method.
     */
    @Test
    public void testIsControlsListEmpty() throws Exception {
        when(mVehicleControlsView.isControlListEmpty()).thenReturn(true);

        boolean result = mVehicleControlsPresenter.isControlsListEmpty();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test StartObserver() method.
     */
    @Test
    public void testStartObserver() throws Exception {
        mVehicleControlsPresenter.startObserver();
    }

    /**
     * Method to test StopObserver() method.
     */
    @Test
    public void testStopObserver() throws Exception {
        mVehicleControlsPresenter.stopObserver();
    }

    /**
     * Method to test OnControlViewSelected() method.
     */
    @Test
    public void testOnControlViewSelected() throws Exception {
        mVehicleControlsPresenter.onControlViewSelected(new ControlListItem(0, 0,
                "drawableId", "title", true, 0, true));
    }

    /**
     * Method to test isControlsWorkingConditonChanged() method.
     */
    @Test
    public void testisControlsWorkingConditonChanged() throws Exception {
        mVehicleControlsPresenter.isControlsWorkingConditonChanged();
    }


    /**
     * @brief Method to test onExternalInputKeyObserved() method.
     */
    @Test
    public void test_onExternalInputKeyObserved() throws Exception {
        setPrivateField("mVehicleControlsModel", mVehicleControlsModel);
        mVehicleControlsPresenter.onExternalInputKeyObserved(12);
    }


    /**
     * @brief Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() {
        mVehicleControlsPresenter.getStatus(223);
    }

    /**
     * @brief Method to test setSettingsShortcutClickListener() method.
     */
    @Test
    public void test_setSettingsShortcutClickListener() {
        mVehicleControlsPresenter
                .setSettingsShortcutClickListener(mSettingsShortcutClickListener);
    }

    /**
     * @brief Method to test onControlViewSelectedForShortcut() method.
     */
    @Test
    public void test_onControlViewSelectedForShortcut() throws Exception {
        int controlItem[] = {VsmServiceInterfaceConstants.Kind.VEHICLE_SETTINGS,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA
        };
        setPrivateField("mSettingsShortcutClickListener", mSettingsShortcutClickListener);
        mControlListItem = new ControlListItem(1, 2, "drawableId",
                "title", true, 3, true);
        for (int i = 0; i < controlItem.length; i++) {
            mControlListItem.setControlId(controlItem[i]);
            setPrivateMethod("onControlViewSelectedForShortcut", ControlListItem.class)
                    .invoke(mVehicleControlsPresenter, mControlListItem);
        }
    }

    /**
     * @brief Method to test onControlViewChanged() method.
     */
    @Test
    public void test_onControlViewChanged() throws Exception {
        setPrivateMethod("onControlViewChanged", ControlListItem.class)
                .invoke(mVehicleControlsPresenter, mControlListItem);

    }

    /**
     * @brief Method to test onControlViewChanged() method.
     */
    @Test
    public void test_onControlViewChanged_withStatus() {
        mVehicleControlsPresenter.onControlViewChanged(mControlListItem, true);
    }

    /**
     * @brief Method to test onControlViewSelected() method.
     */
    @Test
    public void test_onControlViewSelected() {
        mVehicleControlsPresenter.onControlViewSelected(mControlListItem);
    }

    /**
     * @brief Method to test startObserver() method.
     */
    @Test
    public void test_startObserver() {
        mVehicleControlsPresenter.startObserver();
    }

    /**
     * @brief Method to test isControlsWorkingConditonChanged() method.
     */
    @Test
    public void test_isControlsWorkingConditonChanged() throws Exception {
        int controlItem[] = {VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST,
        };
        setPrivateField("mSettingsShortcutClickListener", mSettingsShortcutClickListener);
        mControlListItem = new ControlListItem(1, 2, "drawableId",
                "title", true, 3, true);
        for (int i = 0; i < controlItem.length; i++) {
            mControlListItem.setControlId(controlItem[i]);
            mControlsListItems.add(mControlListItem);
            setPrivateField("mControlsListItems", mControlsListItems);
            mVehicleControlsPresenter.isControlsWorkingConditonChanged();
        }
    }

    /**
     * @brief Method to test isControlsListEmpty() method.
     */
    @Test
    public void test_isControlsListEmpty() {
        mVehicleControlsPresenter.isControlsListEmpty();
    }

    /**
     * @brief Method to test showScrollButton() method.
     */
    @Test
    public void test_showScrollButton() {
        mVehicleControlsPresenter.showScrollButton(3);
    }

    /**
     * @brief Method to test loadControlsItemList() method.
     */
    @Test
    public void test_loadControlsItemList() {
        VsmServiceInterfaceManager vsmServiceInterfaceManager
                = Mockito.mock(VsmServiceInterfaceManager.class);
        PowerMockito.mockStatic(VsmServiceInterfaceManager.class);
        PowerMockito.when(VsmServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VsmServiceInterfaceManager>)
                        invocation -> vsmServiceInterfaceManager);
        mVehicleControlsPresenter.loadControlsItemList();
    }


    /**
     * @brief Method to test validateConnection() method.
     */
    @Test
    public void test_validateConnection() {
        mVehicleControlsPresenter.validateConnection();
    }

    /**
     * @brief Method to test isTrailerCameraSettings() method.
     */
    @Test
    public void test_isTrailerCameraSettings() {
        mVehicleControlsPresenter.isTrailerCameraSettings(3433);
    }
}