/**
 * @file       VehicleCameraPresenterTest.java
 * @brief      This file contains test implementation of VehicleCameraPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.camera;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleCameraFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.camera.IVehicleCameraView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.checkerframework.checker.units.qual.A;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;

/**
 * @brief Test for VehicleCameraPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleControlsInterfaceManager.class,
        SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class, ISystemSettingServiceListener.Stub.class})
public class VehicleCameraPresenterTest {

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store mock object of IVehicleCameraView.
     */
    @Mock
    IVehicleCameraView mVehicleCameraView;

    /**
     * variable to store mock object of VehicleControlsModel.
     */
    @Mock
    VehicleControlsModel mVehicleControlsListModel;

    /**
     * variable to store mock object of VehicleCameraFragment.SettingsShortcutClickListener.
     */
    @Mock
    VehicleCameraFragment.SettingsShortcutClickListener mSettingsShortcutClickListener;

    /**
     * variable to store list of ControlListItem.
     */
    ArrayList<ControlListItem> mCameraListItems  = new ArrayList<>();;

    /**
     * variable to store object of VehicleCameraPresenter.
     */
    VehicleCameraPresenter mVehicleCameraPresenter;

    /**
     * variable to store object of VsmServiceInterfaceManager.
     */
    @Mock
    VsmServiceInterfaceManager mVsmServiceInterfaceManager;


//    @InjectMocks
//    SystemSettingsInterfaceManager systemSettingsInterfaceManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);

        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);

        PowerMockito.mockStatic(VsmServiceInterfaceManager.class);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);

        SystemSettingsInterfaceManager systemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
                PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> systemSettingsInterfaceManager);
        mVehicleCameraPresenter = new VehicleCameraPresenter(mVehicleCameraView);

    }

    /**
     * @brief Private Method used to initialize the data members in VehicleCameraPresenter class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleCameraPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleCameraPresenter, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleCameraPresenter.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test initialize().
     */
    @Test
    public void test_initialize() throws Exception {
        Context context = Mockito.mock(Context.class);
        when(context.getApplicationContext()).thenReturn(context);
        mVehicleCameraPresenter.initialize(context);
    }

    /**
     * @brief Method to test loadCameraSettingsListItem().
     */
    @Test
    public void test_loadCameraSettingsListItem() throws Exception {
        when(mVehicleControlsListModel.getCameraControlList(anyInt()))
                .thenReturn(new ArrayList<ControlListItem>(Arrays.asList
                        (new ControlListItem(0, 0, "drawableId",
                                "title", true, 0, 0, true))));
        mVehicleCameraPresenter.loadCameraSettingsListItem(0);
    }

    /**
     * @brief Method to test loadCameraSettingsListItem() with setting id as camera main list.
     */
    @Test
    public void test_loadCameraSettingsListItem_settingIdCameraMainList() throws Exception {
        when(mVehicleControlsListModel.getCameraControlList(anyInt()))
                .thenReturn(new ArrayList<ControlListItem>(Arrays.asList
                        (new ControlListItem(0, 0, "drawableId",
                                "title", true, 0, 0,
                                true))));
        mVehicleCameraPresenter.loadCameraSettingsListItem(3106);
    }

    /**
     * @brief Method to test loadCameraSettingsListItem() with VehicleCameraView null.
     */
    @Test
    public void test_loadCameraSettingsListItem_vehicleCameraViewNull() throws Exception {
        when(mVehicleControlsListModel.getCameraControlList(anyInt()))
                .thenReturn(new ArrayList<ControlListItem>(Arrays.asList
                        (new ControlListItem(0, 0, "drawableId",
                                "title", true, 0, 0,
                                true))));
        setPrivateField("mVehicleCameraView", null);
        mVehicleCameraPresenter.loadCameraSettingsListItem(3106);
    }

    /**
     * @brief Method to test updateChangedListAfterWorkingConditionChange().
     */
    @Test
    public void test_updateChangedListAfterWorkingConditionChange() throws Exception {
        when(mVehicleControlsListModel.getCameraControlList(anyInt()))
                .thenReturn(new ArrayList<ControlListItem>(Arrays.asList(new
                        ControlListItem(0, 0, "drawableId", "title",
                        true, 0, 0, true))));
        mVehicleCameraPresenter.updateChangedListAfterWorkingConditionChange(0);
    }

    /**
     * @brief Method to test deInitialize().
     */
    @Test
    public void test_deInitialize() throws Exception {
        mVehicleCameraPresenter.deInitialize(null);
    }

    /**
     * @brief Method to test onControlServiceConnected().
     */
    @Test
    public void test_onControlServiceConnected() {
        PowerMockito.when(VsmServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VsmServiceInterfaceManager>) invocation
                        -> mVsmServiceInterfaceManager);
        mVehicleCameraPresenter.onControlServiceConnected();
    }

    /**
     * @brief Method to test getControlList().
     */
    @Test
    public void test_getControlList() throws Exception {
        when(mVehicleControlsListModel.getCameraItemsList()).thenReturn(new ArrayList<ControlListItem>(Arrays
                .asList(new ControlListItem(0, 0, "drawableId", "title",
                        true, 0, 0, true))));
        ArrayList<ControlListItem> result = mVehicleCameraPresenter.getControlList();
    }

    /**
     * @brief Method to test updateControlsList().
     */
    @Test
    public void test_updateControlsList() throws Exception {
        mVehicleCameraPresenter.updateControlsList(0);
    }

    /**
     * @brief Method to test onExternalInputKeyObserved().
     */
    @Test
    public void test_onExternalInputKeyObserved() throws Exception {
        mVehicleCameraPresenter.onExternalInputKeyObserved(0);
    }

    /**
     * @brief Method to test stopControlsService().
     */
    @Test
    public void test_stopControlsService() throws Exception {
        mVehicleCameraPresenter.stopControlsService(null);
    }

    /**
     * @brief Method to test loadControlsItemList().
     */
    @Test
    public void test_loadControlsItemList() throws Exception {
        mVehicleCameraPresenter.loadControlsItemList();
    }

    /**
     * @brief Method to test showScrollButton().
     */
    @Test
    public void test_showScrollButton() throws Exception {
        mVehicleCameraPresenter.showScrollButton(0);
    }


    /**
     * @brief Method to test isControlsListEmpty().
     */
    @Test
    public void test_isControlsListEmpty() throws Exception {
        when(mVehicleCameraView.isCameraListEmpty()).thenReturn(true);

        boolean result = mVehicleCameraPresenter.isControlsListEmpty();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test isControlsWorkingConditonChanged().
     */
    @Test
    public void test_isControlsWorkingConditonChanged() throws Exception {
        when(mVehicleControlsListModel.getStatus(anyInt())).thenReturn(0);
        ControlListItem controlItem = Mockito.mock(ControlListItem.class);
        ArrayList<ControlListItem> controlListItems = new ArrayList() ;
        int[] controlsId = {1394, 1393, 1428,
                1402, 1403, 3107, 3108, 3053, 1391, 3054, 3150, 3151, 3152, 3153, 3135,
                3136, 3137, 3138, 4000};
        for (int i = 0; i < controlsId.length; i++) {
            ControlListItem tempControlItem = new ControlListItem(controlsId[i], 2,
                    "drawableId", "title", true,
                    1, false );
            ArrayList<ControlListItem> tempControlListItems = new ArrayList() ;
            tempControlListItems.add(tempControlItem);
            setPrivateField("mCameraListItems", tempControlListItems);
            controlListItems.add(controlItem);
            when(controlListItems.get(i).getControlId()).thenReturn(controlsId[i]);
            boolean result = mVehicleCameraPresenter.isControlsWorkingConditonChanged();
            Assert.assertEquals(false, result);
        }
    }

    /**
     * @brief Method to test startObserver().
     */
    @Test
    public void test_startObserver() throws Exception {
        mVehicleCameraPresenter.startObserver();
    }

    /**
     * @brief Method to test stopObserver().
     */
    @Test
    public void test_stopObserver() throws Exception {
        mVehicleCameraPresenter.stopObserver();
    }

    /**
     * @brief Method to test onControlViewSelected().
     */
    @Test
    public void test_onControlViewSelected() throws Exception {
        int[] controlType = {0, 1, 2 };
        for (int i = 0; i < controlType.length; i++) {
            mVehicleCameraPresenter.onControlViewSelected(new ControlListItem(0,
                    controlType[i], "drawableId", "title", true,
                    0, 0, true));
        }
    }

    /**
     * @brief Method to test onCameraFavoriteStatusChanged().
     */
    @Test
    public void test_onCameraFavoriteStatusChanged() throws Exception {
        mVehicleCameraPresenter.onCameraFavoriteStatusChanged(0, true);
    }


    /**
     * @brief Method to test onCameraFavoriteStatusChanged() with VehicleControlsListModel null.
     */
    @Test
    public void test_onCameraFavoriteStatusChanged_vehicleControlsListModelNull() throws Exception {
        setPrivateField("mVehicleControlsListModel", null);
        mVehicleCameraPresenter.onCameraFavoriteStatusChanged(0, true);
    }

    /**
     * @brief Method to test setSettingsShortcutClickListener().
     */
    @Test
    public void test_setSettingsShortcutClickListener() throws Exception {
        mVehicleCameraPresenter.setSettingsShortcutClickListener(mSettingsShortcutClickListener);
    }

    /**
     * @brief Method to test onCameraViewSelectedForShortcut().
     */
    @Test
    public void test_onCameraViewSelectedForShortcut() throws Exception {
        ControlListItem controlItem = Mockito.mock(ControlListItem.class);
        int[] controlsId = {1394, 1393, 1428,
                1402, 1403, 3107, 3108, 3053, 1391, 3054, 3150, 3151, 3152, 3153, 3135,
                3136, 3137, 3138};
        for (int i = 0; i < controlsId.length; i++) {
            when(controlItem.getControlId()).thenReturn(controlsId[i]);
            setPrivateMethod("onCameraViewSelectedForShortcut", ControlListItem.class)
                    .invoke(mVehicleCameraPresenter, controlItem);
        }
    }

    /**
     * @brief Method to test onCameraViewChanged().
     */
    @Test
    public void test_onCameraViewChanged() throws Exception {
        ControlListItem controlItem = Mockito.mock(ControlListItem.class);
        setPrivateMethod("onCameraViewChanged", ControlListItem.class)
                .invoke(mVehicleCameraPresenter, controlItem);
    }


    /**
     * @brief Method to test isCameraAvailable().
     */
    @Test
    public void test_isCameraAvailable() throws Exception {
        ControlListItem controlListItem = new ControlListItem(0, 0,
                "drawableId", "title", true, 0,
                0, true);
        mCameraListItems.add(controlListItem);
        setPrivateField("mCameraListItems", mCameraListItems);
        setPrivateMethod("isCameraAvailable", int.class, int.class)
                .invoke(mVehicleCameraPresenter, 1, 0);
    }

    /**
     * @brief Method to test isCameraAvailable() with value false.
     */
    @Test
    public void test_isCameraAvailable_valueFalse() throws Exception {
        ControlListItem controlListItem = new ControlListItem(0, 0,
                "drawableId", "title", true, 0,
                0, true);
        mCameraListItems.add(controlListItem);
        setPrivateField("mCameraListItems", mCameraListItems);
        setPrivateMethod("isCameraAvailable", int.class, int.class)
                .invoke(mVehicleCameraPresenter, 5, 0);
    }


    /**
     * @brief Method to test getChangedItem().
     */
    @Test
    public void test_getChangedItem() throws Exception {
        ControlListItem controlListItem = new ControlListItem(0, 0,
                "drawableId", "title", true, 0,
                0, true);
        mCameraListItems.add(controlListItem);
        setPrivateField("mCameraListItems", mCameraListItems);
        setPrivateMethod("getChangedItem", int.class)
                .invoke(mVehicleCameraPresenter, 0);
    }

}