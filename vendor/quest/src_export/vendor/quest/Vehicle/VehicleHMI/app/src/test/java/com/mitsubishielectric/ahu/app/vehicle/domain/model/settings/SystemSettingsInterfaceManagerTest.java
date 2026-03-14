/**
 * @file       SystemSettingsInterfaceManagerTest.java
 * @brief      This file contains test implementation of SystemSettingsInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.SystemPropertyKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.UserProfileKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructors;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for SystemSettingsInterfaceManager class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsDetailModel.class,
        ServiceConnection.class, VehicleTripServiceInterfaceManager.class,
        SystemSettingsInterfaceManager.class, ISystemSettingServiceInterface.class,
        VsmServiceInterfaceManager.class, VehicleTripPropertyPool.class, LogUtility.class,
        VehicleControlsInterfaceManager.class, SettingsListItem.class})
public class SystemSettingsInterfaceManagerTest {

    /**
     * Variable to store mock object of ISystemSettingServiceInterface
     */
    @Mock
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Variable to store mock object of VehicleSettingsPropertyPool
     */
    @Mock
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Variable to store mock object of VehicleSettingsModel
     */
    @Mock
    private VehicleSettingsModel mVehicleSettingsModel;

    /**
     * Variable to store mock object of VehicleSettingsProperty
     */
    @Mock
    private VehicleSettingsProperty mChangedSettingsId;

    /**
     * Variable to store mock object of SystemPropertyKindType
     */
    @Mock
    private SystemPropertyKindType mSystemPropertyKindType;

    /**
     * Variable to store mock object of VehicleSettingsProperty
     */
    @Mock
    private VehicleSettingsProperty mVehicleSettingsProperty;

    /**
     * Variable to store mock object of UserProfileKindType
     */
    @Mock
    private UserProfileKindType mUserProfileKindType;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    private Context mContext;



    /**
     * ArrayList of SettingsListItem.
     */
    private ArrayList<SettingsListItem> mSettingsListItems = new ArrayList<>();

    /**
     * Variable to store object of SystemSettingsInterfaceManager
     */
    private SystemSettingsInterfaceManager systemSettingsInterfaceManager;


    ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager;

    /**
     * Member variable for keeping the instance of ComponentName.
     */

    @Mock
    private ComponentName mComponentName;

    /**

     * Member variable for keeping the instance of IBinder.

     */
    @Mock
    private IBinder mIBinder;


    @Mock
    LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = systemSettingsInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(systemSettingsInterfaceManager, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        systemSettingsInterfaceManager = SystemSettingsInterfaceManager.getInstance();
        setPrivateField("mLoggerInstance", mLoggerInstance);
        setPrivateField("mVehicleSettingsPropertyPool", mVehicleSettingsPropertyPool);
        setPrivateField("mChangedSettingsId", mVehicleSettingsProperty);
        setPrivateField("mSettingsId",mVehicleSettingsProperty);
        setPrivateField("mAudioSettingsId", mVehicleSettingsProperty);
        when(mVehicleSettingsPropertyPool.getObservable(anyInt())).thenReturn(mChangedSettingsId);
        when(mChangedSettingsId.getData()).thenReturn(195);
        ArrayList<Integer> arrayList=new ArrayList<>();
        arrayList.add(218);
        when(mVehicleSettingsPropertyPool.getViewChangeIdList()).thenReturn(arrayList);
        when(mSystemPropertyKindType.isSystemMainSettingKind(195)).thenReturn(true);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = systemSettingsInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case to initialize data
     */

    public void initialize() {
        int[] possibleValue = new int[]{10, 25, 65, 40};
        SettingsListItem settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUTO_PLAY,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LOUDNESS,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);

        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);

        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);

        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);

        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mSystemSettingServiceInterface = null;
        mVehicleSettingsModel = null;
        mContext = null;
        mSettingsListItems = null;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        SystemSettingsInterfaceManager result = SystemSettingsInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addVehicleSettingsModel() method.
     */
    @Test
    public void test_addVehicleSettingsModel() {
//        systemSettingsInterfaceManager.addVehicleSettingsModel(mVehicleSettingsModel);
        try {
            Field mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager.class
                    .getDeclaredField("mVehicleSettingsModel");
            mSystemSettingsInterfaceManager.setAccessible(true);

            VehicleSettingsModel vehicleSettingsModel =
                    (VehicleSettingsModel) mSystemSettingsInterfaceManager.get(systemSettingsInterfaceManager);

            Assert.assertSame(mVehicleSettingsModel, vehicleSettingsModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test bindSystemSettingsService() method.
     */
    @Test
    public void test_bindSystemSettingsService() {
        systemSettingsInterfaceManager.bindSystemSettingsService(mContext);
    }

    /**
     * @brief Method to test setStatus() method.
     */
    @Test
    public void test_setStatus() {
        systemSettingsInterfaceManager.setStatus(10, 10);

    }

    /**
     * @brief Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() {
        int result = systemSettingsInterfaceManager.getStatus(10);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getStatus() method exception case.
     */
    @Test
    public void test_getStatus_exception() throws RemoteException {
        when(mSystemSettingServiceInterface.getStatus(10))
                .thenThrow(new RemoteException());
        int result = systemSettingsInterfaceManager.getStatus(10);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getSettingList() method.
     */
    @Test
    public void test_getSettingList() {


        ArrayList<SettingsListItem> result = systemSettingsInterfaceManager.getSettingList(10);

    }


    /**
     * @brief Method to test onServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        systemSettingsInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Method to test onServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        systemSettingsInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }


    /**
     * @brief Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus() throws Exception {
        setPrivateField("mSettingScreen", mVehicleSettingsProperty);
        setPrivateField("mCurrentSelectedPropertyName", 100);
        setPrivateField("mUserProfileKindType", mUserProfileKindType);
        setPrivateField("mSystemPropertyKindType", mSystemPropertyKindType);
        setPrivateField("mSystemSettingServiceInterface",mSystemSettingServiceInterface);
        setPrivateField("mCurrentSelectedPropertyValue", 0);
        when(mVehicleSettingsProperty.getData()).thenReturn(1);
        int[] propertyName = {1432, 3055, 3129, 3710, 3711, 1441, 1205, 1431, 932,
                1500, 2500, 1442, 103, 400};
        for (int i=0; i< propertyName.length; i++) {
            systemSettingsInterfaceManager.notifyStatus(propertyName[i], 0);
        }
    }


    /**
     * Method to test handleDayNightStatus() method.
     */
    @Test
    public void test_handleDayNightStatus() throws Exception {
        when(mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_ID).getData())
                .thenReturn(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
        Method method = systemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("handleDayNightStatus", int.class);
        method.setAccessible(true);
        method.invoke(systemSettingsInterfaceManager, 101);
    }

    /**
     * Method to test getSystemDatePattern() method.
     */
    @Test
    public void test_getSystemDatePattern() throws Exception {
        systemSettingsInterfaceManager.getSystemDatePattern();
    }

    /**
     * Method to test getYear() method.
     */
    @Test
    public void test_getYear() throws Exception {
        int Year;
        Year = systemSettingsInterfaceManager.getYear();
        Assert.assertNotNull(Year);
    }

    /**
     * Method to test getMonth() method.
     */
    @Test
    public void test_getMonth() throws Exception {
        int Month;
        Month = systemSettingsInterfaceManager.getMonth();
        Assert.assertNotNull(Month);
    }

    /**
     * Method to test getMonth() method.
     */
    @Test
    public void test_getDay() throws Exception {
        int Day;
        Day =  systemSettingsInterfaceManager.getDay();
        Assert.assertNotNull(Day);
    }



    /**
     * Method to test radioSetupResponseConstant service.
     */
    @Test
    public void test_radioSetupResponseConstant() throws Exception{
        ArrayList<Integer> mRadioSetupList = new ArrayList<>();
        mRadioSetupList =  systemSettingsInterfaceManager.radioSetupResponseConstant();
        Assert.assertNotNull(mRadioSetupList);
    }

    /**
     * @brief Method to test radioSetupConstantMap service.
     */
    @Test
    public void test_radioSetupConstantMapetupResponseUpdateList() throws Exception{
        HashMap<Integer, Integer> radioSetupSettingsMap = new HashMap<>();
        radioSetupSettingsMap = systemSettingsInterfaceManager.radioSetupConstantMap();
        Assert.assertNotNull(radioSetupSettingsMap);
    }


    /**
     * @brief Method to test handleSettingsValue() method for language.
     */
    @Test
    public void test_handleSettingsValue_() throws Exception {
        when(mVehicleSettingsPropertyPool.getVehicleSettingDetailList()).thenReturn(mSettingsListItems);
//        when(mVehicleSettingsPropertyPool.getObservable(anyInt()))
//                .thenReturn(new VehicleSettingsProperty(0));
        when(mChangedSettingsId.getData()).thenReturn(VsmServiceInterfaceConstants.Kind.LANGUAGE);
        int propertyName[] = {234, 1332, 3717, 3711,3710, 3104, 191, 105, 1442, 202, 105, 3710,
                3713,102, 124 };
        for (int i = 0; i < propertyName.length; i++) {
            systemSettingsInterfaceManager.handleSettingsValue(propertyName[i], 100);
        }
    }

    /**
     * @brief Method to test checkAndUpdateValue() light is uncheck.
     */
    @Test
    public void test_checkAndUpdateValue_light_uncheck() {
        int propertyName[] = {10, 13, 26};
        for (int i = 0; i < propertyName.length; i++) {
            int result = systemSettingsInterfaceManager.checkAndUpdateValue(propertyName[i],
                    0, null);
            if (propertyName[i] == 26 ) {
                Assert.assertEquals(0, result);
            } else {
                Assert.assertEquals(1, result);
            }
        }
    }

    /**
     * Method to test checkAndUpdateValue() light is check.
     */
    @Test
    public void test_checkAndUpdateValue_light_check() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_CORNERING_LIGHTS, 1, null);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 0.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level0() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 3, null);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level1() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 2, null);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level2() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 1, null);
        Assert.assertEquals(2, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level3() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 0, null);
        Assert.assertEquals(3, result);
    }

    /**
     * Method to test checkAndUpdateValue() interior ambient light.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_interior() {
        int result = systemSettingsInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, 0, null);
        Assert.assertEquals(0, result);
    }


    /**
     * @bried Method to test stopPackageThread.
     */
    @Test
    public void test_stopPackageThread() throws Exception {
        setPrivateField("mPackageHandler", null);
        setPrivateMethod("stopPackageThread")
                .invoke(systemSettingsInterfaceManager);
    }

    /**
     * @bried Method to test checkFcaApplication.
     */
    @Test
    public void test_checkFcaApplication() throws Exception {
        setPrivateMethod("checkFcaApplication")
                .invoke(systemSettingsInterfaceManager);
    }

    /**
     * @bried Method to test changeDateSettings.
     */
    @Test
    public void test_changeDateSettings() throws Exception {
        ArrayList detailList = Mockito.mock(ArrayList.class);
        setPrivateField("mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        when(mSystemSettingServiceInterface
                .getAvailableSettings(VsmServiceInterfaceConstants.Kind.SET_DATE))
                .thenReturn(detailList);
        setPrivateMethod("changeDateSettings", int.class)
                .invoke(systemSettingsInterfaceManager, 131);
    }

    /**
     * @bried Method to test unbindService.
     */
    @Test
    public void test_unbindService() {
        systemSettingsInterfaceManager.unbindService(mContext);
    }

    /**
     * @bried Method to test handleDriverDistraction.
     */
    @Test
    public void test_handleDriverDistraction() throws Exception {
        Data data = Mockito.mock(Data.class);
        setPrivateField("mData", data);
        systemSettingsInterfaceManager.handleDriverDistraction(1, 3);
    }

    /**
     * @bried Method to test isLanguageSetOne.
     */
    @Test
    public void test_isLanguageSetOne() {
        systemSettingsInterfaceManager.isLanguageSetOne();
    }

    /**
     * @bried Method to test isThirdLevelSettingDetail.
     */
    @Test
    public void test_isThirdLevelSettingDetail() throws Exception {
        setPrivateMethod("isThirdLevelSettingDetail", int.class)
                .invoke(systemSettingsInterfaceManager, 211);
    }

    /**
     * @bried Method to test handleGpsFailStatus.
     */
    @Test
    public void test_handleGpsFailStatus() throws Exception {
        setPrivateMethod("handleGpsFailStatus", int.class, int.class)
                .invoke(systemSettingsInterfaceManager, 23, 56);
    }


    /**
     * @bried Method to test handleAuxAvailabilityStatus.
     */
    @Test
    public void test_handleAuxAvailabilityStatus() throws Exception {
        setPrivateMethod("handleAuxAvailabilityStatus", int.class, int.class)
                .invoke(systemSettingsInterfaceManager, 23, 56);
    }

    /**
     * @bried Method to test addActivity.
     */
    @Test
    public void test_addActivity() {
        VehicleMainActivity vehicleMainActivity = Mockito.mock(VehicleMainActivity.class);
        systemSettingsInterfaceManager.addActivity(vehicleMainActivity);
    }

    /**
     * @bried Method to test addMainModelNotifyListener.
     */
    @Test
    public void test_addMainModelNotifyListener() {
        VehicleMainModel vehicleMainModel = Mockito.mock(VehicleMainModel.class);
        systemSettingsInterfaceManager.addMainModelNotifyListener(vehicleMainModel);
    }


    /**
     * @bried Method to test handleRadioSetupResponseUpdateList.
     */
    @Test
    public void test_handleRadioSetupResponseUpdateList() throws Exception {
        setPrivateMethod("handleRadioSetupResponseUpdateList", ArrayList.class, int.class,
                int.class, int.class)
                .invoke(systemSettingsInterfaceManager, mSettingsListItems, 1, 2, 4);
    }
    @Test
    public void test_isSystemSettingServiceInterfaceAvailable() throws Exception {
        systemSettingsInterfaceManager.isSystemSettingServiceInterfaceAvailable();
    }

}
