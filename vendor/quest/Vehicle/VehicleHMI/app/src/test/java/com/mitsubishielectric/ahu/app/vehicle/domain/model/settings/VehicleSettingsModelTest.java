/**
 * @file       VehicleSettingsModelTest.java
 * @brief      This file contains test implementation of VehicleSettingsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleSettingsModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({VehicleSettingsModel.class, VehicleTripServiceInterfaceManager.class,
        SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class, LogUtility.class})
public class VehicleSettingsModelTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * variable to store mock object of VehicleSettingsModel.
     */

    private VehicleSettingsModel mVehicleSettingsModel;

    /**
     * Vehicle property denoting Settings view.
     */
    @Mock
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of Vehicle Settings Model notify interface.
     */
    @Mock
    private IVehicleSettingsModelNotify mVehicleSettingsPresenter;

    /**
     * Instance of VsmServiceInterfaceManager
     */

    private VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    /**
     * Instance of SystemSettingsInterfaceManager
     */

    private SystemSettingsInterfaceManager mSystemServiceInterfaceManager;

    /**
     * Instance of Contetx.
     */
    @Mock
    private Context mContext;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_PROPERTY_VIEW_ID = -1;

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleSettingsModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleSettingsModel, value);
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(VsmServiceInterfaceManager.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(VehicleTripContainerModel.class));
        mVehicleSettingsModel = new VehicleSettingsModel();
        setPrivateField("mVehicleSettingsPresenter",mVehicleSettingsPresenter);
    }

    /**
     * @brief Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mSettingsView = null;
        mVehicleSettingsModel = null;
        mVehicleSettingsPresenter = null;
        mVehicleSettingsPresenter = null;
        mVsmServiceInterfaceManager= null;
        mSystemServiceInterfaceManager = null;
        mContext = null;
    }

    /**
     * @brief Method to test startObserving.
     */
    @Test
    public void test_startObserving() {
        mVehicleSettingsModel.startObserving();
    }

    /**
     * @brief Method to test startObserving.
     */
    @Test
    public void test_stopObserving() {
        mVehicleSettingsModel.stopObserving();
    }

    /**
     * @brief Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener(){
        try {
            mVehicleSettingsModel.addPresenterListener(mVehicleSettingsPresenter);
            Field mVehicleSettingsModelField = VehicleSettingsModel.class
                    .getDeclaredField("mVehicleSettingsPresenter");
            mVehicleSettingsModelField.setAccessible(true);
            IVehicleSettingsModelNotify mIVehicleSettingsModelNotify = (IVehicleSettingsModelNotify)
                    mVehicleSettingsModelField.get(mVehicleSettingsModel);
            Assert.assertEquals(mVehicleSettingsPresenter, mIVehicleSettingsModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }

    /**
     * @brief Method to test getActiveSettingsView list View.
     */
    @Test
    public void test_getActiveSettingsView() {
        assertThat(mVehicleSettingsModel.getActiveSettingsView(true), anyOf(is(VehicleHmiConstants
                .SettingsViewId
                .VEHICLE_SETTINGS_LIST_VIEW), is(VehicleHmiConstants.SettingsViewId
                .VEHICLE_DETAIL_LIST_VIEW)));
    }

    /**
     * @brief Method to test initializeSettings() method.
     */
    @Test
    public void test_initializeSettings() {
        mVehicleSettingsModel.initializeSettings(mContext);
    }

    /**
     * @brief Method to test onSystemSettingServiceConnected() method.
     */
    @Test
    public void test_onVsmServiceConnected() {
        mVehicleSettingsModel.onSystemSettingServiceConnected();
    }

    /**
     * @brief Method to test resetToMain() method.
     */
    @Test
    public void test_resetToMain() {
        mVehicleSettingsModel.resetToMain();
    }

    /**
     * @brief Method to test notifySettingsPropertyChange list view.
     */
    @Test
    public void test_notifySettingsPropertyChange_listView() {
        int propertyId = VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_VIEW;
        int data = VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange list view.
     */
    @Test
    public void test_notifySettingsPropertyChange_detailView() {
        int propertyId = VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_VIEW;
        int data = VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange.
     */
    @Test
    public void test_notifySettingsPropertyChange_invalidPropertyId_listView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
        verify(mVehicleSettingsPresenter, times(0)).onViewChanged(data);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange.
     */
    @Test
    public void test_notifySettingsPropertyChange_invalidPropertyId_detailView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
        verify(mVehicleSettingsPresenter, times(0)).onViewChanged(data);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange.
     */
    @Test
    public void test_notifySettingsPropertyChange_invalidPropertyId_invalidViewId() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = INVALID_PROPERTY_VIEW_ID;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
        verify(mVehicleSettingsPresenter, times(0)).onViewChanged(data);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange.
     */
    @Test
    public void test_notifySettingsPropertyChange_invalidSettingViewId() {
        int propertyId = VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_VIEW;
        int data = INVALID_PROPERTY_VIEW_ID;
        mVehicleSettingsModel.notifySettingsPropertyChange(propertyId, data);
        verify(mVehicleSettingsPresenter, times(0)).onViewChanged(data);
    }

    /**
     * @brief Method to test changeSettingDisplayStatus() method.
     */
    @Test
    public void test_changeSettingDisplayStatus() {
        mVehicleSettingsModel.changeSettingDisplayStatus(12);
    }

    /**
     * @brief Method to test stopInitializeSettingsService() method.
     */
    @Test
    public void test_stopInitializeSettingsService() {
        mVehicleSettingsModel.stopInitializeSettingsService(mContext);
    }
}