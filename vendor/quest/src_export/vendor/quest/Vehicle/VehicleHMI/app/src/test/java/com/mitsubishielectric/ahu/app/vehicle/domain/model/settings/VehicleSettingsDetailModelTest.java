/**
 * @file       VehicleSettingsDetailModelTest.java
 * @brief      This file contains test implementation of VehicleSettingsDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.IVehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.res.XmlContext;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleSettingsDetailModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsDetailModel.class, VehicleTripServiceInterfaceManager.class,
        VehicleSettingsDetailModel.class, SystemSettingsInterfaceManager.class,
        VsmServiceInterfaceManager.class, ExternalInputKeyServiceInterfaceManager.class,
        LogUtility.class})

public class VehicleSettingsDetailModelTest {

    /**
     * variable to store mock object of VehicleSettingsDetailModel.
     */
    private VehicleSettingsDetailModel mVehicleSettingsDetailModel;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    @Mock
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of Vehicle Settings property pool.
     */
    @Mock
    private VehicleSettingsPropertyPool  mVehicleSettingsPropertyPool;

    /**
     * Instance of SystemSettingsInterfaceManager.
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    @Mock
    private VehicleSettingsProperty mSettingsId;

    /**
     * Instance of VehicleSettingsProperty denoting Changed Settings data ID.
     */
    @Mock
    private VehicleSettingsProperty mChangedSettingsdataId;

    /**
     * Instance of Vehicle Settings Container Model notify interface.
     */
    @Mock
    private IVehicleSettingsDetailModelNotify mVehicleSettingsDetailPresenter ;

    @Mock
    IVehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter1;
    /**
     * Variable to hold invalid setting Id.
     */
    private static final int INVALID_SETTING_ID = -1;

    /**
     * Variable to hold invalid setting Id.
     */
    private static final int INVALID_SETTING_VALUE = -1;

    /**
     * Variable to hold invalid setting view id.
     */
    private static final int INVALID_SETTING_VIEW_ID = -2;

    /**
     * Variable to hold valid setting view id 1.
     */
    private static final int VALID_SETTING_VIEW_ID1 = 100;

    /**
     * Variable to hold valid setting value 1.
     */
    private static final int VALID_SETTING_VIEW_VALUE = 100;

    /**
     * Variable to hold valid setting view id 2.
     */
    private static final int VALID_SETTING_VIEW_ID2 = 196;

    /**
     * Variable to hold valid setting view id 2.
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleSettingsDetailModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleSettingsDetailModel, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleSettingsDetailModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(SystemSettingsInterfaceManager.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();
        Field privateField = mVsmServiceInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        privateField.setAccessible(true);
        privateField.set(mVsmServiceInterfaceManager, mLoggerInstance);
        mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager.getInstance();
        Field systemSettingsManagerprivateField
                = mSystemSettingsInterfaceManager.getClass().getDeclaredField("mLoggerInstance");
        systemSettingsManagerprivateField.setAccessible(true);
        systemSettingsManagerprivateField.set(mSystemSettingsInterfaceManager, mLoggerInstance);
        setPrivateField("mVehicleSettingsPresenter",mVehicleSettingsDetailPresenter1);
        setPrivateField("mVehicleSettingsPropertyPool", mVehicleSettingsPropertyPool);
        Field propertyPoolprivateField = mVsmServiceInterfaceManager.getClass()
                .getDeclaredField("mVehicleSettingsPropertyPool");
        propertyPoolprivateField.setAccessible(true);
        propertyPoolprivateField.set(mVsmServiceInterfaceManager, mVehicleSettingsPropertyPool);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mSettingsView = null;
        mVehicleSettingsDetailModel = null;
        mSettingsId = null;
        mChangedSettingsdataId = null;
        mVehicleSettingsDetailPresenter = null;
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() {
        mVehicleSettingsDetailModel.startObserving();
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mVehicleSettingsDetailModel.stopObserving();
    }


    /**
     * Method to test getDevOptionStatus.
     */
    @Test
    public void test_getDevOptionStatus() throws Exception {
        setPrivateMethod("getDevOptionStatus").invoke(mVehicleSettingsDetailModel);
    }

    /**
     * Method to test addSettingIdToViewChangeList.
     */
    @Test
    public void test_addSettingIdToViewChangeList() throws Exception {
        mVehicleSettingsDetailModel.addSettingIdToViewChangeList(12);
    }


    /**
     * Method to test getFadeStatusValue.
     */
    @Test
    public void test_getFadeStatusValue() throws Exception {
        mVehicleSettingsDetailModel.getFadeStatusValue();
    }
    /**
     * Method to test add presenter listener for vehicle setting detail model.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mVehicleSettingsDetailModel.addPresenterListener(mVehicleSettingsDetailPresenter,null);

            Field mVehicleSettingsDetailModelField = VehicleSettingsDetailModel.class
                    .getDeclaredField("mVehicleSettingsDetailPresenter");
            mVehicleSettingsDetailModelField.setAccessible(true);

            IVehicleSettingsDetailModelNotify mIVehicleSettingsDetailModelNotify =
                    (IVehicleSettingsDetailModelNotify) mVehicleSettingsDetailModelField
                    .get(mVehicleSettingsDetailModel);

            Assert.assertSame(mVehicleSettingsDetailPresenter, mIVehicleSettingsDetailModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }

    /**
     * Method to test getSettingsDetailList() method.
     */
    @Test
    public void test_getSettingsDetailList() {
        int [] propertyType = {218, 320, 249, 3046, 3047, 215};
        for (int i=0; i<propertyType.length; i++) {
            ArrayList<SettingsListItem> result = mVehicleSettingsDetailModel
                    .getSettingsDetailList(propertyType[i]);
            Assert.assertNotNull(result);
        }
    }

    /**
     * Method to test getViewChangeList() method.
     */
    @Test
    public void test_getViewChangeList() {
        ArrayList<Integer> result = mVehicleSettingsDetailModel.getViewChangeList();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test getSortedSettingsDetailList() method.
     */
    @Test
    public void test_getSortedSettingsDetailList() {
        int propertyType = 23;
        mVehicleSettingsDetailModel.getSortedSettingsDetailList(propertyType);
    }

    /**
     * Method to test update Setting detail view.
     */
    @Test
    public void test_updateSettingsView_detailView() {
        int settingViewId = VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW;
        mVehicleSettingsDetailModel.updateSettingsView(settingViewId);
    }

    /**
     * Method to test  update Setting list view.
     */
    @Test
    public void test_updateSettingsView_listView() {
        int settingViewId = VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW;
        mVehicleSettingsDetailModel.updateSettingsView(settingViewId);
    }

    /**
     * Method to test update Setting list view.
     */
    @Test
    public void test_updateSettingsView() {
        int settingViewId = INVALID_SETTING_VIEW_ID;
        mVehicleSettingsDetailModel.updateSettingsView(settingViewId);
    }

    /**
     * Method to test getActiveSettingsDetailId.
     */
    @Test
    public void test_getActiveSettingsDetailId() {
        Assert.assertNotNull(mVehicleSettingsDetailModel.getActiveSettingsDetailId());
    }

    /**
     * Method to test setSettingsListItem with invalid settingId.
     */
    @Test
    public void test_setSettingsListItem_invalidSettingId() {
        mVehicleSettingsDetailModel.setSettingsListItem(INVALID_SETTING_ID, INVALID_SETTING_VALUE);
    }

    /**
     * Method to test setSettingsListItem with invalid settingValue.
     */
    @Test
    public void test_setSettingsListItem_invalidSettingValue() {
        mVehicleSettingsDetailModel.setSettingsListItem(VALID_SETTING_VIEW_ID1, INVALID_SETTING_VALUE);
    }

    /**
     * Method to test setSettingsListItem with valid settingId & settingValue.
     */
    @Test
    public void test_setSettingsListItem() {
        mVehicleSettingsDetailModel.setSettingsListItem(VALID_SETTING_VIEW_ID1, VALID_SETTING_VIEW_VALUE);
    }

    /**
     * Method to test setSettingsListItem with valid settingId & invalid settingValue.
     */
    @Test
    public void test_setSettingsListItem_invalidSettingValue_validSettingId() {
        mVehicleSettingsDetailModel.setSettingsListItem(VALID_SETTING_VIEW_ID2,
                INVALID_SETTING_VALUE);
    }

    /**
     * Method to test getSettingValue() method.
     */
    @Test
    public void test_getSettingValue() {
        mVehicleSettingsDetailModel.getSettingValue(VALID_SETTING_VIEW_ID2);
    }

    /**
     * Method to test getSettingValue() method with invalid data.
     */
    @Test
    public void test_getSettingValue_invalid() {
        mVehicleSettingsDetailModel.getSettingValue(0);
    }

    /**
     * Method to test notifySettingsPropertyChange() method.
     */
    @Test
    public void test_notifySettingsPropertyChange() {
        mVehicleSettingsDetailModel.notifySettingsPropertyChange(VALID_SETTING_VIEW_ID2, VALID_SETTING_VIEW_VALUE);
    }

    /**
     * Method to test setSettingData() method.
     */
    @Test
    public void test_setSettingData() {
        mVehicleSettingsDetailModel.setSettingData(VALID_SETTING_VIEW_ID2);
    }

    /**
     * Method to test setting value to setting id.
     */
    @Test
    public void test_setSettingData_invalid() {
        mVehicleSettingsDetailModel.setSettingData(INVALID_SETTING_ID);
        verify(mSettingsId, times(0)).setData(INVALID_SETTING_ID);
    }

    /**
     * Method to test active view id.
     */
    @Test
    public void test_getActiveViewId() {
        Assert.assertNotNull(mVehicleSettingsDetailModel.getActiveViewId());
    }

    /**
     * Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() {
        mVehicleSettingsDetailModel.getStatus(VALID_SETTING_VIEW_ID1);
    }

    /**
     * Method to test getStatus() method with ivalid id.
     */
    @Test
    public void test_getStatus_invalid() {
        mVehicleSettingsDetailModel.getStatus(INVALID_SETTING_ID);
    }

    /**
     * Method to test updateDriverDistractionStatus() method.
     */
    @Test
    public void test_updateDriverDistractionStatus() {
        mVehicleSettingsDetailModel.updateDriverDistractionStatus();
    }

    /**
     * Method to test handelTimeoutScreen() method.
     */
    @Test
    public void test_handelTimeoutScreen() {
        mVehicleSettingsDetailModel.handelTimeoutScreen(2);
    }

    /**
     * Method to test showDdcPopup() method.
     */
    @Test
    public void test_showDdcPopup() {
        mVehicleSettingsDetailModel.showDdcPopup(2, 1);
    }

    /**
     * @brief Method to test getJudgmentType() method.
     */
    @Test
    public void test_getJudgmentType() {
        mVehicleSettingsDetailModel.getJudgmentType();
    }

    /**
     * @brief Method to test startTimer() method.
     */
    @Test
    public void test_startTimer() {
        mVehicleSettingsDetailModel.startTimer();
    }

    /**
     * @brief Method to test showKeysensePinEntryBlocked() method.
     */
    @Test
    public void test_showKeysensePinEntryBlocked() {
        mVehicleSettingsDetailModel.showKeysensePinEntryBlocked(12);
    }

    /**
     * @brief Method to test showKeysensePinSetUpPopup() method.
     */
    @Test
    public void test_showKeysensePinSetUpPopupd() {
        mVehicleSettingsDetailModel.showKeysensePinSetUpPopup(12, 1);
    }

    /**
     * @brief Method to test getKeySenseTimerStatus() method.
     */
    @Test
    public void test_getKeySenseTimerStatus() {
        mVehicleSettingsDetailModel.getKeySenseTimerStatus();
    }

    /**
     * @brief Method to test getKeySenseStatus() method.
     */
    @Test
    public void test_getKeySenseStatus() {
        mVehicleSettingsDetailModel.getKeySenseStatus();
    }

    /**
     * @brief Method to test showDriverDistractionPopup() method.
     */
    @Test
    public void test_showDriverDistractionPopup() {
        mVehicleSettingsDetailModel.showDriverDistractionPopup();
    }

    /**
     * @brief Method to test getWorkingConditionsfromService() method.
     */
    @Test
    public void test_getWorkingConditionsfromServiceup()  {
        mVehicleSettingsDetailModel.getWorkingConditionsfromService();
    }

    /**
     * @brief Method to test enableDevSettings() method.
     */
    @Test
    public void test_enableDevSettingsp() {
        mVehicleSettingsDetailModel.enableDevSettings();
    }

    /**
     * @brief Method to test loadLicenseResult() method.
     */
    @Test
    public void test_loadLicenseResult() {
        mVehicleSettingsDetailModel.loadLicenseResult("result");
    }

    /**
     * @brief Method to test loadLicenseResult() method with parameter null.
     */
    @Test
    public void test_loadLicenseResult_parameterNull() {
        mVehicleSettingsDetailModel.loadLicenseResult(null);
    }

    /**
     * @brief Method to test loadLicenseData() method.
     */
    @Test
    public void test_loadLicenseData() {
        Context context = Mockito.mock(Context.class);
        mVehicleSettingsDetailModel.loadLicenseData(context);
    }

    /**
     * @brief Method to test showTrailerNotConnectedPopup() method.
     */
    @Test
    public void test_showTrailerNotConnectedPopup() throws Exception {
       setPrivateMethod("showTrailerNotConnectedPopup", int.class, int.class)
               .invoke(mVehicleSettingsDetailModel, 23, 3);
    }

    /**
     * @brief Method to test setTrailerNotConnectedPopup() method.
     */
    @Test
    public void test_setTrailerNotConnectedPopup() {
        mVehicleSettingsDetailModel.setTrailerNotConnectedPopup(12, 1);
    }

    /**
     * @brief Method to test handleRadioSetupBack() method.
     */
    @Test
    public void test_handleRadioSetupBack() {
        mVehicleSettingsDetailModel.handleRadioSetupBack();
    }

    /**
     * @brief Method to test handleRadioCategoriesBack() method.
     */
    @Test
    public void test_handleRadioCategoriesBack() {
        mVehicleSettingsDetailModel.handleRadioCategoriesBack();
    }

    /**
     * @brief Method to test handelResetTimeoutScreen() method.
     */
    @Test
    public void test_handelResetTimeoutScreen() {
        mVehicleSettingsDetailModel.handelResetTimeoutScreen(12);
    }

    /**
     * @brief Method to test updateSettingsDetialSettingId() method.
     */
    @Test
    public void test_updateSettingsDetialSettingId() {
        mVehicleSettingsDetailModel.updateSettingsDetialSettingId(12);
    }

    /**
     * @brief Method to test resetSettingsView() method.
     */
    @Test
    public void test_resetSettingsView() {
        mVehicleSettingsDetailModel.resetSettingsView();
    }

    /**
     * @brief Method to test updateSettingsDetialViewId() method.
     */
    @Test
    public void test_updateSettingsDetialViewId() {
        mVehicleSettingsDetailModel.updateSettingsDetialViewId();
    }

    /**
     * @brief Method to test getAutoOnDriverComfort() method.
     */
    @Test
    public void test_getAutoOnDriverComfort() {
        mVehicleSettingsDetailModel.getAutoOnDriverComfort();
    }

    /**
     * @brief Method to test getTrailerTypeValue() method.
     */
    @Test
    public void test_getTrailerTypeValue() {
        mVehicleSettingsDetailModel.getTrailerTypeValue();
    }

    /**
     * @brief Method to test getTrailerCameraHeightValue() method.
     */
    @Test
    public void test_getTrailerCameraHeightValue() {
        mVehicleSettingsDetailModel.getTrailerCameraHeightValue();
    }

    /**
     * @brief Method to test getTrailerWidthValue() method.
     */
    @Test
    public void test_getTrailerWidthValue() {
        mVehicleSettingsDetailModel.getTrailerWidthValue();
    }

    /**
     * @brief Method to test getTrailerLengthValue() method.
     */
    @Test
    public void test_getTrailerLengthValue() {
        mVehicleSettingsDetailModel.getTrailerLengthValue();
    }

    /**
     * @brief Method to test getVehicleModel() method.
     */
    @Test
    public void test_getVehicleModel() {
        mVehicleSettingsDetailModel.getVehicleModel();
    }

    /**
     * @brief Method to test showInfoPopup() method.
     */
    @Test
    public void test_showInfoPopup() {
        mVehicleSettingsDetailModel.showInfoPopup(2334, 0);
    }

    /**
     * @brief Method to test getSettingsInfoDetailList() method.
     */
    @Test
    public void test_getSettingsInfoDetailList() {
        mVehicleSettingsDetailModel.getSettingsInfoDetailList(101);
    }

    /**
     * @brief Method to test getSettingsInfoDetailList() method with property type camera.
     */
    @Test
    public void test_getSettingsInfoDetailList_propertyTypeCamera() {
        mVehicleSettingsDetailModel.getSettingsInfoDetailList(215);
    }
}