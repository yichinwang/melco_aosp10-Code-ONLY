/**
 * @file       VehicleMainModelTest.java
 * @brief      This file contains test implementation of VehicleMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.VehicleMainPresenter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleMainModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleMainModel.class, VsmServiceInterfaceManager.class,
        SystemSettingsInterfaceManager.class, LogUtility.class,
        VehicleTripServiceInterfaceManager.class,ISystemSettingServiceListener.Stub .class})
public class VehicleMainModelTest {

    /**
     * variable to store mock object of VehicleMainModel.
     */
    @Mock
    private VehicleMainModel mVehicleMainModel;

    /**
     * Variable to store the tab list details.
     */
    private ArrayList<Integer> mTabList = new ArrayList<Integer>();

    /**
     * variable to store mock object of VehicleMainPresenter.
     */
    @Mock
    private VehicleMainPresenter mVehicleMainPresenter;

    /**
     * Instance of VsmServiceInterfaceManager
     */
    @Mock
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    /**
     * Instance of LogDog
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of WeakReference.
     */
    private WeakReference<Context> mWeakReference = new WeakReference<>(mContext);

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    @Mock
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager;

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleMainModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleMainModel, value);
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        suppress(constructor(VehicleMainModel.class));

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);

        mTabList.add(VsmServiceInterfaceConstants.TabId.SETTINGS_TAB_ID);
        mTabList.add(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID);
        mVehicleMainModel = new VehicleMainModel();

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);

        mVehicleTripServiceInterfaceManager = VehicleTripServiceInterfaceManager.getInstance();
        setPrivateField("mVehicleMainPresenter",mVehicleMainPresenter);
        setPrivateField("mVsmServiceInterfaceManager", mVsmServiceInterfaceManager);
        setPrivateField("mLoggerInstance", mLoggerInstance);
        setPrivateField("mExternalInputKeyServiceInterfaceManager",
                mExternalInputKeyServiceInterfaceManager);
        setPrivateField("mSystemSettingsInterfaceManager",mSystemSettingsInterfaceManager);
        setPrivateField("mVehicleTripServiceInterfaceManager",
                mVehicleTripServiceInterfaceManager);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleMainModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }


    /**
     * Method to test getLastModeStatus.
     */
    @Test
    public void test_getLastModeStatus() {
        mVehicleMainModel.getLastModeStatus();
    }

    /**
     * Method to test updateLastMode.
     */
    @Test
    public void test_updateLastMode() {
        mVehicleMainModel.updateLastMode(0);
    }

    /**
     * Method to test settingTabSelected.
     */
    @Test
    public void test_settingTabSelected() {
        mVehicleMainModel.settingTabSelected();
    }

    /**
     * Method to test getIgnStatus.
     */
    @Test
    public void test_getIgnStatus() {
        mVehicleMainModel.getIgnStatus();
    }

    /**
     * Method to test isVehicleHmiOpen.
     */
    @Test
    public void test_isVehicleHmiOpen() {
        mVehicleMainModel.isVehicleHmiOpen();
    }

    /**
     * Method to test updateSelectedPage.
     */
    @Test
    public void test_updateSelectedPage() {
        mVehicleMainModel.updateSelectedPage(0);
    }


    /**
     * Method to test hideIgnOffPopup.
     */
    @Test
    public void test_hideIgnOffPopup() {
        mVehicleMainModel.hideIgnOffPopup();
    }



    /**
     * Method to test tripEnableStatus.
     */
    @Test
    public void test_tripEnableStatus() {
        mVehicleMainModel.tripEnableStatus(true);    }

    /**
     * Method to test rearCameraOpened.
     */
    @Test
    public void test_rearCameraOpened() {
        mVehicleMainModel.rearCameraOpened(true);
    }

    /**
     * Method to test getAvailableTabList.
     */
    @Test
    public void test_getAvailableTabList() {
        mTabList.add(VsmServiceInterfaceConstants.TabId.SETTINGS_TAB_ID);
        mVehicleMainModel.getAvailableTabList();
    }

    /**
     * Method to test getAvailableTabList with cameraAvailability true.
     */
    @Test
    public void test_getAvailableTabList_cameraAvailabilityTrue() {
        Mockito.when(mVsmServiceInterfaceManager.getCameraTabAvailabilityStatus())
                .thenReturn(true);
        mVehicleMainModel.getAvailableTabList();
    }

    /**
     * Method to test getAvailableTabList with controlTabAvailability true.
     */
    @Test
    public void test_getAvailableTabList_controlTabAvailabilityTrue() {
        Mockito.when(mVsmServiceInterfaceManager.getControlTabAvailabilityStatus())
                .thenReturn(true);
        mVehicleMainModel.getAvailableTabList();
    }

    /**
     * Method to test onVsmServiceConnected.
     */
    @Test
    public void test_onVsmServiceConnected() {
        try {
            mVehicleMainModel.onVsmServiceConnected();
        } catch (Exception ex) {
        }

    }

    /**
     * Method to test onServiceConnectedStatus.
     */
    @Test
    public void test_onServiceConnectedStatus() {
        mVehicleMainModel.onServiceConnectedStatus(false);

    }


    /**
     * Method to test onServiceConnectedStatus with isConnected true.
     */
    @Test
    public void test_onServiceConnectedStatus_isConnectedTrue() throws Exception {
        setPrivateField("mContext", mWeakReference);
        mVehicleMainModel.onServiceConnectedStatus(true);
    }


    /**
     * Method to test unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress() {
        mVehicleMainModel.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to test closeIgnitionPopup.
     */
    @Test
    public void test_closeIgnitionPopup() {
        mVehicleMainModel.closeIgnitionPopup();
    }

    /**
     * @brief Method to test showModuleSwitchPopup.
     */
    @Test
    public void test_showModuleSwitchPopup() {
        mVehicleMainModel.showModuleSwitchPopup();
    }

    /**
     * @brief Method to test setLanguageChange.
     */
    @Test
    public void test_setLanguageChange() {
        mVehicleMainModel.setLanguageChange(true);
    }

    /**
     * @brief Method to test getTabNo.
     */
    @Test
    public void test_getTabNo() {
        mVehicleMainModel.getTabNo();
    }

    /**
     * @brief Method to test setTabNo.
     */
    @Test
    public void test_setTabNo() {
        mVehicleMainModel.setTabNo(2);
    }

    /**
     * @brief Method to test getFcaTabAvailability.
     */
    @Test
    public void test_getFcaTabAvailability() throws Exception {
        Data mData = Mockito.mock(Data.class);
        setPrivateField("mData", mData);
        mVehicleMainModel.getFcaTabAvailability();
    }

    /**
     * @brief Method to test getFcaTabAvailability with valid
     * working condition.
     */
    @Test
    public void test_getFcaTabAvailability_validWorkingCondition()
            throws Exception {
        Data mData = Mockito.mock(Data.class);
        setPrivateField("mData", mData);
        PowerMockito.when(mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants
                .Kind.WORKING_CONDITION)).thenReturn(1);
        mVehicleMainModel.getFcaTabAvailability();
    }

    /**
     * @brief Method to test tripEnableStatus with mVehicleMainPresenter null.
     */
    @Test
    public void test_tripEnableStatus_mVehicleMainPresenterNull()
            throws Exception {
        setPrivateField("mVehicleMainPresenter", null);
        mVehicleMainModel.tripEnableStatus(true);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange.
     */
    @Test
    public void test_notifySettingsPropertyChange() {
        for (int i=0; i< 5; i++) {
            mVehicleMainModel.notifySettingsPropertyChange(2, i);
        }
    }

    /**
     * @brief Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() throws Exception {
        VehicleSettingsProperty timeoutScreen = Mockito.mock(VehicleSettingsProperty.class);
        setPrivateField("mTimeoutScreen", timeoutScreen);
        mVehicleMainModel.stopObserving();
    }

    /**
     * @brief Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        VehicleSettingsProperty timeoutScreen = Mockito.mock(VehicleSettingsProperty.class);
        setPrivateField("mTimeoutScreen", timeoutScreen);
        mVehicleMainModel.startObserving();
    }

    /**
     * @brief Method to test stopInitializeService.
     */
    @Test
    public void test_stopInitializeService() throws Exception {
        setPrivateField("mContext", mWeakReference);
        mVehicleMainModel.stopInitializeService();
    }

    /**
     * @brief Method to test onSystemSettingServiceServiceConnected.
     */
    @Test
    public void test_onSystemSettingServiceServiceConnected() throws Exception {
        setPrivateField("mContext", mWeakReference);
        mVehicleMainModel.onSystemSettingServiceServiceConnected();
    }

    /**
     * @brief Method to test loadControlTab.
     */
    @Test
    public void test_loadControlTab() {
        mVehicleMainModel.loadControlTab();
    }

    /**
     * @brief Method to test loadTabs.
     */
    @Test
    public void test_loadTabs() throws Exception {
        setPrivateMethod("loadTabs").invoke(mVehicleMainModel);
    }

    /**
     * @brief Method to test loadTabs with anti theft status ON.
     */
    @Test
    public void test_loadTabs_antiTheftOn() throws Exception {
        PowerMockito.when(mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants
                        .Kind.ANTI_THEFT_STATUS)).thenReturn(VsmServiceInterfaceConstants
                .AntiTheftStatus.ON);
        setPrivateMethod("loadTabs").invoke(mVehicleMainModel);
    }

    /**
     * @brief Method to test addVehicleMainPresenter.
     */
    @Test
    public void test_addVehicleMainPresenter() {
        mVehicleMainModel.addVehicleMainPresenter(mVehicleMainPresenter);
    }

    /**
     * @brief Method to test initializeServiceTuneKnob.
     */
    @Test
    public void test_initializeServiceTuneKnob() throws Exception {
        mVehicleMainModel.initializeServiceTuneKnob(mContext);
    }

    /**
     * @brief Method to test initializeService.
     */
    @Test
    public void test_initializeService() throws Exception {
        mVehicleMainModel.initializeService(mContext);
    }

    /**
     * @brief Method to test loadVehicleTabs.
     */
    @Test
    public void test_loadVehicleTabs() throws Exception {
        mVehicleMainModel.loadVehicleTabs();
    }
}
