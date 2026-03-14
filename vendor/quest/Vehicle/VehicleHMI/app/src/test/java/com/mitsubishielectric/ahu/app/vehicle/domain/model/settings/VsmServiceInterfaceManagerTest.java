/**
 * @file       VsmServiceInterfaceManagerTest.java
 * @brief      This file contains test implementation of VsmServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructors;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VsmServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VsmServiceInterfaceManager.class, IExternalInputKeyServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, LogUtility.class,ISystemSettingServiceListener.Stub.class,SystemSettingsInterfaceManager.class})
public class VsmServiceInterfaceManagerTest   {

    /**
     * Variable to store object of VsmServiceInterfaceManager
     */

    private VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    /**
     * Instance of VehicleMainModel.
     */
    @Mock
    public VehicleMainModel mVehicleMainModel;

    /**
     * Instance of VehicleSettingsModel.
     */

    private VehicleSettingsModel mVehicleSettingsModel;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    private Context mContext;


    SystemSettingsInterfaceManager systemSettingsInterfaceManager;

    /**
     * Instance of VehicleSettingsPropertyPool.
     */

    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * ArrayList of SettingsListItem.
     */
    private ArrayList<SettingsListItem> mSettingsListItems = new ArrayList<>();

    /**
     * Variable to hold invalid setting view id.
     */
    private static final int VALID_SETTING_VALUE = 1;

    /**
     * Variable to hold invalid setting value.
     */
    private static final int INVALID_SETTING_VALUE = -99;

    /**
     * Variable to hold invalid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int INVALID_PROPERTY_ID = -99;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int VALID_PROPERTY_ID = 10;


    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int LIGHT_CORNERING_LIGHTS = 10;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int LIGHT_DAYTIME_RUNNING_LIGHTS = 15;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int DOORS_PASSIVE_ENTRY = 35;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int DOORS_SOUND_HORN_WITH_REMOTE_START = 34;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int BRAKES_AUTO_PARK_BRAKE = 144;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int LIGHT_GREETING_LIGHTS = 13;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int SAFETY_LANE_SENSE_WARNING = 71;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int SAFETY_LANE_SENSE_STRENGTH = 70;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int LIGHT_INTERIOR_AMBIENT_LIGHTING = 16;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int EQUALIZER_BASS = 71;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int EQUALIZER_MIDDLE = 197;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int EQUALIZER_TERBLE = 198;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int BALANCE_FADE_BALANCE = 199;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int BALANCE_FADE_FADE = 200;

    /**
     * Variable to hold valid setting VsmServiceInterfaceConstants.VehicleSettings value.
     */
    private static final int VOLUME_ADJUSTMENT = 195;

    /**
     * Instance of SettingsListItem.
     */
    SettingsListItem settingsListItem;

    /**
     * Variable to store mock  IVsmServiceInterface class.
     */

    @Mock
    private IVsmServiceInterface mVsmServiceInterface;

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

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVsmServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVsmServiceInterfaceManager, value);

    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVsmServiceInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }



    /**
     * Method to be called before a test case
     */
    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(IVsmServiceListener.Stub.class));
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));


        mVsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();
        setPrivateField("mVsmServiceInterface",mVsmServiceInterface);
    }

    /**
     * Method to be called before a test case to initialize data
     */

    public void initialize() {
        int[] possibleValue = new int[]{10, 25, 65, 40};
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LANGUAGE,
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
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
        settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                100, 0, possibleValue, true);
        mSettingsListItems.add(settingsListItem);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mVsmServiceInterfaceManager = null;
        mVehicleMainModel = null;
        mContext = null;
        mSettingsListItems = null;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VsmServiceInterfaceManager result = VsmServiceInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test add VehicleSettingsModel model.
     */
    @Test
    public void test_addVehicleSettingsModel() {
        /*mVsmServiceInterfaceManager.addVehicleSettingsModel(mVehicleSettingsModel);
        try {
            Field mVsmServiceInterfaceManager1 = VsmServiceInterfaceManager.class
                    .getDeclaredField("mVehicleSettingsModel");
            mVsmServiceInterfaceManager1.setAccessible(true);

            VehicleSettingsModel vehicleSettingsModel =
                (VehicleSettingsModel) mVsmServiceInterfaceManager1.get(mVsmServiceInterfaceManager);

        Assert.assertSame(mVehicleSettingsModel, vehicleSettingsModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }*/
    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_bindService() throws Exception{
        WeakReference<VehicleMainModel> weakReferenceVehicleModel =
                new WeakReference<>(mVehicleMainModel);
        setPrivateField("mVehicleMainModel",weakReferenceVehicleModel);
        mVsmServiceInterfaceManager.bindService(mContext);
        setPrivateField("mVsmServiceInterface",null);
        mVsmServiceInterfaceManager.bindService(mContext);

    }

    /**
     * Method to test unbind service.
     */
    @Test
    public void test_unbindService() throws Exception{
        mVsmServiceInterfaceManager.unbindService();
    }

    /**
     * Method to test setStatus() in invalid case.
     * Valid case can not be tested as it is the interface to call aidl method implemented
     * in service.
     */
    @Test
    public void test_setStatus() {
        mVsmServiceInterfaceManager.setStatus(INVALID_PROPERTY_ID, INVALID_SETTING_VALUE);
    }

    /**
     * Method to test setStatus() in valid case.
     * Valid case can not be tested as it is the interface to call aidl method implemented
     * in service.
     */
    @Test
    public void test_setStatus_valid() {

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);


        mVsmServiceInterfaceManager.setStatus(LIGHT_CORNERING_LIGHTS, VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS);
        mVsmServiceInterfaceManager.setStatus(LIGHT_DAYTIME_RUNNING_LIGHTS, VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS);
        mVsmServiceInterfaceManager.setStatus(DOORS_PASSIVE_ENTRY, VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY);
        mVsmServiceInterfaceManager.setStatus(DOORS_SOUND_HORN_WITH_REMOTE_START, VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START);
        mVsmServiceInterfaceManager.setStatus(BRAKES_AUTO_PARK_BRAKE, VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE);
        mVsmServiceInterfaceManager.setStatus(LIGHT_GREETING_LIGHTS, VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS);
        mVsmServiceInterfaceManager.setStatus(SAFETY_LANE_SENSE_WARNING, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        mVsmServiceInterfaceManager.setStatus(SAFETY_LANE_SENSE_STRENGTH, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        mVsmServiceInterfaceManager.setStatus(LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING);
        mVsmServiceInterfaceManager.setStatus(EQUALIZER_BASS, VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS);
        mVsmServiceInterfaceManager.setStatus(EQUALIZER_MIDDLE, VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE);
        mVsmServiceInterfaceManager.setStatus(EQUALIZER_TERBLE, VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE);
        mVsmServiceInterfaceManager.setStatus(BALANCE_FADE_BALANCE, VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE);
        mVsmServiceInterfaceManager.setStatus(BALANCE_FADE_BALANCE, VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE);
        mVsmServiceInterfaceManager.setStatus(VOLUME_ADJUSTMENT, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT);

        for(int i=10;i<4000;i++) {
            mVsmServiceInterfaceManager.setStatus(i, VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT);
        }
        for(int i=10;i<4000;i++) {
            mVsmServiceInterfaceManager.setStatus(i, -1);
        }
    }

    /**
     * Method to test getPossibleValues() method.
     */
    @Test
    public void test_getPossibleValues() {
//        for (int i = 1;i<=200;i++){
        try {
            setPrivateField("getPossibleValues",int.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
//        }
    }

    /**
     * Method to test onServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {


        mVsmServiceInterfaceManager.onServiceDisconnected(mComponentName);

    }
    /**
     * Method to test getSortedSettingsDetailList() method.
     */
    @Test
    public void test_getSortedSettingsDetailList() throws Exception {
        setPrivateField("mVsmServiceInterface", mVsmServiceInterface);
        ArrayList<SettingsListItem> settingsListItems = new ArrayList<>();
        when(mVsmServiceInterface
                .getAvailableSettings(VALID_PROPERTY_ID)).thenReturn(settingsListItems);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);

        mVsmServiceInterfaceManager.getSortedSettingsDetailList(VALID_PROPERTY_ID);
    }

    /**
     * Method to test isThirdLevelSettingDetail() method.
     */
    @Test
    public void test_isThirdLevelSettingDetail() throws Exception {

        try {
            Method method = setPrivateMethod("isThirdLevelSettingDetail", int.class);
            method.invoke(mVsmServiceInterfaceManager, 30);

        }
        catch (Exception ex){

        }



    }




    /**
     * Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() {
        int result = mVsmServiceInterfaceManager.getStatus(VALID_PROPERTY_ID);
        Assert.assertEquals(VehicleHmiConstants.DEFAULT_INT_VALUE, result);
    }

    /**
     * Method to test getSettingList() method.
     */
    @Test
    public void test_getSettingList() throws Exception{
        when(mVsmServiceInterface.getAvailableSettings(anyInt())).thenReturn(mSettingsListItems);
        ArrayList<SettingsListItem> result = mVsmServiceInterfaceManager.getSettingList(VALID_PROPERTY_ID);
        Assert.assertEquals(mSettingsListItems, result);
    }

    /**
     * Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus() throws Exception {
//        SystemPropertyKindType mSystemPropertyKindType = new SystemPropertyKindType();
//        mVsmServiceInterfaceManager.notifyStatus(VALID_PROPERTY_ID, VALID_SETTING_VALUE);
//        when(mSystemPropertyKindType.isSystemSettingKind(any())).thenReturn(false);

        for(int i=100;i<300;i++) {
            try {
                mVsmServiceInterfaceManager.notifyStatus(i, VALID_SETTING_VALUE);
            }
            catch (Exception ex){

            }
        }
    }


    /**
     * @brief Method to test handleSettingsValue() method for property value LANGUAGE.
     */
    @Test
    public void test_handleSettingsValue_language() throws RemoteException {
        when(mVsmServiceInterface
                .getAvailableSettings(1)).thenReturn(mSettingsListItems);
        int index[] = {100, 189, 188, 191,190, 192, 193, 194,3070,1202, 1201, 3064,
                3075, 1015, 3008, 3014, 1207, 1010, 3298, 3600};
        for (int i = 0; i < index.length; i++) {
            mVsmServiceInterfaceManager.handleSettingsValue(index[i], 100);
        }

    }

    /**
     * Method to test handleDriverDistraction() for type 3 method.
     */
    @Test
    public void test_handleDriverDistraction_3() throws Exception {
        when(mVsmServiceInterface
                .getAvailableSettings(1)).thenReturn(mSettingsListItems);
        mVsmServiceInterfaceManager.handleDriverDistraction(2202, 0);
        mVsmServiceInterfaceManager.handleDriverDistraction(1201, 0);
    }

    /**
     * Method to test handleDriverDistraction() method for type 4.
     */
    @Test
    public void test_handleDriverDistraction_4() {
        mVsmServiceInterfaceManager.handleDriverDistraction(1202,
                0);
    }

    /**
     * Method to test checkAndUpdateValue() light is uncheck.
     */
    @Test
    public void test_checkAndUpdateValue_light_uncheck() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_CORNERING_LIGHTS, 0, possibleValues);
        Assert.assertEquals(1, result);
        mVsmServiceInterfaceManager.checkAndUpdateValue(13, 0, possibleValues);
        mVsmServiceInterfaceManager.checkAndUpdateValue(13, 1, possibleValues);
        mVsmServiceInterfaceManager.checkAndUpdateValue(71, 0, possibleValues);
        mVsmServiceInterfaceManager.checkAndUpdateValue(70, 0, possibleValues);
    }

    /**
     * Method to test checkAndUpdateValue() light is check.
     */
    @Test
    public void test_checkAndUpdateValue_light_check() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_CORNERING_LIGHTS, 1, possibleValues);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 0.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level0() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 3, possibleValues);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level1() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 2, possibleValues);
        Assert.assertEquals(1, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level2() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 1, possibleValues);
        Assert.assertEquals(2, result);
    }

    /**
     * Method to test checkAndUpdateValue() headlight sensitivity is 1.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_level3() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_SENSITIVITY, 0, possibleValues);
        Assert.assertEquals(3, result);
    }

    /**
     * Method to test checkAndUpdateValue() interior ambient light.
     */
    @Test
    public void test_checkAndUpdateValue_headlight_interior() {
        int[] possibleValues = null;
        int result = mVsmServiceInterfaceManager.checkAndUpdateValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, 0, possibleValues);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getJudgmentType() method.
     */
    @Test
    public void test_getJudgmentType() {
        mVsmServiceInterfaceManager.getJudgmentType();
    }

    /**
     * @brief Method to test comparePiN() method.
     */
    @Test
    public void test_comparePiN() {
        mVsmServiceInterfaceManager.comparePiN(12);
    }

    /**
     * @brief Method to test comparePiN() method.
     */
    @Test
    public void test_comparePiN_exceptionCase() throws RemoteException {
        when(mVsmServiceInterface.comparePIN(12))
                .thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.comparePiN(12);
    }

    /**
     * @brief Method to test getKeySenseTimerRemaining() method.
     */
    @Test
    public void test_getKeySenseTimerRemaining_exception() throws RemoteException {
        when(mVsmServiceInterface.getTimerRunningStatus())
                .thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.getKeySenseTimerRemaining();
    }

    /**
     * @brief Method to test getmKeySenseStatus() method.
     */
    @Test
    public void test_getmKeySenseStatus_exception() throws RemoteException {
        when(mVsmServiceInterface.getKeySenseStatus())
                .thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.getmKeySenseStatus();
    }

    /**
     * @brief Method to test getmKeysensePinNumber() method.
     */
    @Test
    public void test_getmKeysensePinNumber_exception() throws RemoteException {
        when(mVsmServiceInterface.getKeySensePinNumber())
                .thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.getmKeysensePinNumber();
    }

    /**
     * Method to test getSettingList() method remote exception case.
     */
    @Test
    public void test_getSettingList_exception() throws Exception {
        when(mVsmServiceInterface.getAvailableSettings(1441))
                .thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.getSettingList(1441);
    }

    /**
     * Method to test getStatus() method remote exception case.
     */
    @Test
    public void test_getStatus_exception() throws RemoteException {
        when(mVsmServiceInterface.getStatus(VALID_PROPERTY_ID))
                .thenThrow(new RemoteException());
        int result = mVsmServiceInterfaceManager.getStatus(VALID_PROPERTY_ID);
        Assert.assertEquals(VehicleHmiConstants.DEFAULT_INT_VALUE, result);
    }

    /**
     * @brief Method to test showKeysenseSettings() method.
     */
    @Test
    public void test_showKeysenseSettings() throws Exception {
        ArrayList<SettingsListItem> settingsListItems = new ArrayList<>();
        when(mVsmServiceInterface
                .getAvailableSettings(12)).thenReturn(settingsListItems);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);

        mVsmServiceInterfaceManager.showKeysenseSettings(12);
    }

    /**
     * @brief Method to test onServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        mVsmServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method to test handlePebStatus() method.
     */
    @Test
    public void test_handlePebStatus() throws Exception {
        setPrivateMethod("handlePebStatus", int.class)
                .invoke(mVsmServiceInterfaceManager, 12);
    }

    /**
     * @brief Method to test addMainModelNotifyListener() method.
     */
    @Test
    public void test_addMainModelNotifyListener() throws Exception {
        mVsmServiceInterfaceManager.addMainModelNotifyListener(mVehicleMainModel);
    }

    /**
     * @brief Method to test getVehicleLineConfigValue() method.
     */
    @Test
    public void test_getVehicleLineConfigValue() throws Exception {
        mVsmServiceInterfaceManager.getVehicleLineConfigValue();
    }

    /**
     * @brief Method to test updateVehicleLineConfigValue() method.
     */
    @Test
    public void test_updateVehicleLineConfigValue() throws Exception {
        WeakReference<VehicleMainModel> weakReferenceVehicleModel =
                new WeakReference<>(mVehicleMainModel);
        setPrivateField("mVehicleMainModel",weakReferenceVehicleModel);
        mVsmServiceInterfaceManager.updateVehicleLineConfigValue();
    }

    /**
     * @brief Method to test setSelectedPropertyStatus() method.
     */
    @Test
    public void test_setSelectedPropertyStatus() throws Exception {
        setPrivateMethod("setSelectedPropertyStatus",
                int.class, int.class, int.class)
                .invoke(mVsmServiceInterfaceManager,1,23,45);
    }

    /**
     * @brief Method to test setSettingValue() method.
     */
    @Test
    public void test_setSettingValue() throws Exception {
        setPrivateMethod("setSettingValue",
                int.class, int.class)
                .invoke(mVsmServiceInterfaceManager,1,23);
    }

    /**
     * @brief Method to test getCameraTabAvailabilityStatus() method.
     */
    @Test
    public void test_getCameraTabAvailabilityStatus() throws Exception {
        setPrivateField("mVsmServiceInterface", mVsmServiceInterface);
        mVsmServiceInterfaceManager.getCameraTabAvailabilityStatus();
    }

    /**
     * @brief Method to test getCameraTabAvailabilityStatus() method
     * exception case.
     */
    @Test
    public void test_getCameraTabAvailabilityStatus_exception() throws Exception {
        when(mVsmServiceInterface.getCameraTabAvailability())
                .thenThrow(new RemoteException());
        setPrivateField("mVsmServiceInterface", mVsmServiceInterface);
        mVsmServiceInterfaceManager.getCameraTabAvailabilityStatus();
    }

    /**
     * @brief Method to test getControlTabAvailabilityStatus() method.
     */
    @Test
    public void test_getControlTabAvailabilityStatus() throws Exception {
        setPrivateField("mVsmServiceInterface", mVsmServiceInterface);
        mVsmServiceInterfaceManager.getControlTabAvailabilityStatus();
    }

    /**
     * @brief Method to test getControlTabAvailabilityStatus() method
     * exception case.
     */
    @Test
    public void test_getControlTabAvailabilityStatus_exception() throws Exception {
        setPrivateField("mVsmServiceInterface", mVsmServiceInterface);
        when(mVsmServiceInterface.getStatus(VsmServiceInterfaceConstants
                .Kind.CONTROL_TAB_AVAILABILITY)).thenThrow(new RemoteException());
        mVsmServiceInterfaceManager.getControlTabAvailabilityStatus();
    }

    /**
     * @brief Method to test getJudgmentState() method.
     */
    @Test
    public void test_getJudgmentState() throws Exception {
        mVsmServiceInterfaceManager.getJudgmentState();
    }

    @Test
    public void test_getSpeedConstant() throws Exception {
        mVsmServiceInterfaceManager.getSpeedConstant();
    }
}