/**
 * @file       VehicleControlsShortcutModelTest.java
 * @brief      This file contains test implementation of VehicleControlsShortcutModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import android.content.Context;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut.IVehicleControlsShortcutPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut.VehicleControlsShortcutPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.IVehicleControlsShortcutView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.VehicleControlsShortcutFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
import java.util.List;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleControlsShortcutModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlsShortcutModel.class ,VehicleControlsInterfaceManager.class,
        IVehicleControlsServiceListener.Stub.class,LogUtility.class,Util.class,SystemSettingsInterfaceManager.class,ISystemSettingServiceListener.Stub.class,
        VsmServiceInterfaceManager.class })
public class VehicleControlsShortcutModelTest {

    /**
     * variable to store mock object of VehicleControlsPropertyPool.
     */
    @Mock
    VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance of context.
     */
    @Mock
    Context mContext;

    /**
     * variable to store mock object of VehicleControlsInterfaceManager.
     */

    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    /**
     * variable to store mock object of IVehicleControlsShortcutPresenter.
     */
    @Mock
    IVehicleControlsShortcutPresenter mIVehicleControlsShortcutPresenter = null;

    /**
     * variable to store mock object of IVehicleControlsShortcutView.
     */
    @Mock
    IVehicleControlsShortcutView mVehicleControlsShortcutView;

    /**
     * variable to store mock object of VehicleControlsShortcutModel.
     */

    VehicleControlsShortcutModel mVehicleControlsShortcutModel;

    /**
     * variable to store mock object of VehicleControlsShortcutPresenter.
     */
    @Mock
    VehicleControlsShortcutPresenter mVehicleControlsShortcutPresenter;

    /**
     * variable to store mock object of Util.
     */
    @Mock
    Util mUtil;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */

    @Mock
    LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     *
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Util.class);
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);

        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
            .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);



        mVehicleControlsInterfaceManager = mock(VehicleControlsInterfaceManager.class);
        mVehicleControlsShortcutModel = new VehicleControlsShortcutModel();

        mVehicleControlsShortcutPresenter = new VehicleControlsShortcutPresenter(mVehicleControlsShortcutView);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsShortcutModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Private Method used to initialize the data members in VehicleControlsShortcutModel class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsShortcutModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsShortcutModel, value);
    }

    /**
     * Method to test AddControlsShortcutPresenter() method.
     */
    @Test
    public void testAddControlsShortcutPresenter() throws Exception {
        try {
//            mVehicleControlsShortcutModel.addControlsShortcutPresenter(mIVehicleControlsShortcutPresenter);
            Field mVehicleControlShortCutModelField = VehicleControlsShortcutModel.class
                    .getDeclaredField("mVehicleSettingsDetailPresenter");
            mVehicleControlShortCutModelField.setAccessible(true);

            IVehicleControlsShortcutPresenter mVehicleControlsShortcutPresenter =
                    (IVehicleControlsShortcutPresenter) mVehicleControlShortCutModelField
                            .get(mVehicleControlsShortcutModel);

            Assert.assertSame(mIVehicleControlsShortcutPresenter, mVehicleControlsShortcutPresenter);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        }
//        mVehicleControlsShortcutModel.addControlsShortcutPresenter(new VehicleControlsShortcutPresenter(new VehicleControlsShortcutFragment()));
    }

    /**
     * Method to test GetShortcutControlItemsList() method.
     */
    @Test
    public void testGetShortcutControlItemsList() throws Exception {
        when(mVehicleControlsInterfaceManager.getStatus(anyInt())).thenReturn(0);
        when(mVehicleControlsInterfaceManager.getAvailableShortcutControls())
                .thenReturn(Arrays.<VehicleControlShortcutOption>asList(new VehicleControlShortcutOption(0, true, 0, 0)));

        ArrayList<ShortcutControlListItem> result = mVehicleControlsShortcutModel
                .getShortcutControlItemsList(mContext);
        Assert.assertEquals(new ArrayList<ShortcutControlListItem>(0), result);
    }

    /**
     * Method to test GetStatus() method.
     */
    @Test
    public void testGetStatus() throws Exception {
        when(mVehicleControlsInterfaceManager.getStatus(anyInt())).thenReturn(1);
        int result = mVehicleControlsShortcutModel.getStatus(0);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test SaveShortCuts() method.
     */
    @Test
    public void testSaveShortCuts() throws Exception {
        mVehicleControlsShortcutModel.saveShortCuts(0, 0);
        mVehicleControlsInterfaceManager.saveShortCut(0,0);
    }

    /**
     * Method to test DeleteShortCuts() method.
     */
    @Test
    public void testDeleteShortCuts() throws Exception {
        mVehicleControlsShortcutModel.deleteShortCuts(0, 0);
        mVehicleControlsInterfaceManager.deleteShortCut(0,0);
    }

    /**
     * Method to test InitializeService() method.
     */
    @Test
    public void testInitializeService() throws Exception {
        mVehicleControlsShortcutModel.initializeService(mContext);
        mVehicleControlsInterfaceManager.bindService(mContext, 1);
    }

    /**
     * Method to test UnbindService() method.
     */
    @Test
    public void testUnbindService() throws Exception {
        mVehicleControlsShortcutModel.unbindService();
        mVehicleControlsInterfaceManager.unbindService(mContext);
    }

    /**
     * Method to test OnControlServiceConnected() method.
     */
    @Test
    public void testOnControlServiceConnected() throws Exception {
        setPrivateField("mVehicleControlsShortcutPresenter",
                mVehicleControlsShortcutPresenter);
        mVehicleControlsShortcutModel.onControlServiceConnected();
    }

    /**
     * Method to test OnControlServiceConnected() method with context parameter.
     */
    @Test
    public void test_onControlServiceConnected_withParameterContext() throws Exception {
        setPrivateField("mVehicleControlsShortcutPresenter", mVehicleControlsShortcutPresenter);
        mVehicleControlsShortcutModel.onControlServiceConnected(mContext);
    }

    /**
     * Method to test notifyControlsPropertyChange() method.
     */
    @Test
    public void test_notifyControlsPropertyChange() throws Exception {
        setPrivateField("mVehicleControlsShortcutPresenter", mVehicleControlsShortcutPresenter);
        int [] data = {3390, 3391, 45, 40};
        for (int i=0; i< data.length; i++) {
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(1, data[i]);
        }
    }

    /**
     * Method to test onBackButtonPressed() method.
     */
    @Test
    public void test_onBackButtonPressed() throws Exception {
        mVehicleControlsShortcutModel.onBackButtonPressed();
    }

    /**
     * Method to test stopObserver() method.
     */
    @Test
    public void test_stopObserver() throws Exception {
        mVehicleControlsShortcutModel.stopObserver();
    }

    /**
     * Method to test startObserver() method.
     */
    @Test
    public void test_startObserver() throws Exception {
        mVehicleControlsShortcutModel.startObserver();
    }

    /**
     * Method to test unSubscribeBackKeyPress() method.
     */
    @Test
    public void test_unSubscribeBackKeyPress() throws Exception {

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);
        setPrivateField("mContext", mContext);
        ScreenResolution screenResolution=Mockito.mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        mVehicleControlsShortcutModel.unSubscribeBackKeyPress();
    }

    /**
     * Method to test subscribeBackKeyPress() method.
     */
    @Test
    public void test_subscribeBackKeyPress() throws Exception {

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);

        setPrivateField("mContext", mContext);
        WindowManager windowManager=PowerMockito.mock(WindowManager.class);
        PowerMockito.when((WindowManager) mContext.getSystemService(Context
            .WINDOW_SERVICE)).thenReturn(windowManager);
        ScreenResolution screenResolution=PowerMockito.mock(ScreenResolution.class);
        PowerMockito.when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        mVehicleControlsShortcutModel.subscribeBackKeyPress();
    }

    /**
     * Method to test onExternalKeyServiceConnected() method.
     */
    @Test
    public void test_onExternalKeyServiceConnected() throws Exception {
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        mVehicleControlsShortcutModel.onExternalKeyServiceConnected();
    }

    /**
     * Method to test onControlServiceConnected method.
     */
    @Test
    public void test_onControlServiceConnected() throws Exception {
        setPrivateField("mVehicleControlsShortcutPresenter", mVehicleControlsShortcutPresenter);
        mVehicleControlsShortcutModel.onControlServiceConnected();
    }

    /**
     * Method to test unbindService method.
     */
    @Test
    public void test_unbindService() throws Exception {
        setPrivateField("mContext", mContext);
        mVehicleControlsShortcutModel.unbindService();
    }


    /**
     * Method to test initializeService method.
     */
    @Test
    public void test_initializeService() throws Exception {
        setPrivateField("mVehicleControlsInterfaceManager",mVehicleControlsInterfaceManager);
        mVehicleControlsShortcutModel.initializeService(mContext);
    }

    /**
     * Method to test saveShortCuts method.
     */
    @Test
    public void test_saveShortCuts() throws Exception {
        mVehicleControlsShortcutModel.saveShortCuts(1,5);
    }

    /**
     * Method to test showDdPopupInshortcut method.
     */
    @Test
    public void test_showDdPopupInshortcut() throws Exception {
        mVehicleControlsShortcutModel.showDdPopupInshortcut(1,5);
    }

    /**
     * Method to test getShortcutControlItemsList method.
     */
    @Test
    public void test_getShortcutControlItemsList() throws Exception {
        mVehicleControlsShortcutModel.getShortcutControlItemsList(mContext);
    }

    /**
     * Method to test getVehiclemodel method.
     */
    @Test
    public void test_getVehiclemodel() throws Exception {
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
      setPrivateMethod("getVehiclemodel").invoke(mVehicleControlsShortcutModel);
    }

    /**
     * Method to test getShortcutControlItems method.
     */
    @Test
    public void test_getShortcutControlItems() throws Exception {
        List<VehicleControlShortcutOption> availableControls = new ArrayList<>();
        int [] controlIds = {
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VsmServiceInterfaceConstants .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT
        };
        for (int controlId : controlIds) {
            availableControls
                    .add(new VehicleControlShortcutOption(controlId,true, 3, 1));
            setPrivateMethod("getShortcutControlItems", List.class)
                    .invoke(mVehicleControlsShortcutModel, availableControls);
        }
    }

    /**
     * Method to test getShortcutControlItems method.
     */
    @Test
    public void test_getShortcutControlItems_() throws Exception {
        when(mVehicleControlsInterfaceManager
                .getCameraTabAvailabilityStatus()).thenReturn(false);
        List<VehicleControlShortcutOption> availableControls = new ArrayList<>();
        int [] controlIds = {
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VsmServiceInterfaceConstants .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT
        };
        for (int controlId : controlIds) {
            availableControls
                    .add(new VehicleControlShortcutOption(controlId,true, 3, 1));
            setPrivateMethod("getShortcutControlItems", List.class)
                    .invoke(mVehicleControlsShortcutModel, availableControls);
        }
    }


}
