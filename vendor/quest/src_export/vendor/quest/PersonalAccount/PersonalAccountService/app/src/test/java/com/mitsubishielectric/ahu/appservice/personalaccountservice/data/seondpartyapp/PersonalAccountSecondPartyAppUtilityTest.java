/**
 * @file PersonalAccountServiceTest.java
 * @brief test case for PersonalAccountServiceCallback.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountDatabase;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountModuleInfo;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountProviderManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.RADIO_SETTINGS_LIST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.AUTO_PLAY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.EQUALIZER_BASS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.EQUALIZER_MID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.SPEED_ADJUSTED_VOLUME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.SURROUND_SOUND;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_DRIVER;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PersonalAccountSecondPartyAppUtilityTest {

    /**
     * instance of PersonalAccountSecondPartyAppUtility
     */
    PersonalAccountSecondPartyAppUtility mpersonalAccountSecondPartyAppUtility;

    /**
     * instance of PersonalAccountModuleInfo
     */
    @Mock
    PersonalAccountModuleInfo personalAccountModuleInfo;

    /**
     * instance of PersonalAccountModuleInfo
     */
    @Mock
    PersonalAccountModuleInfo personalAccountModuleInfo1;

    /**
     * instance of PersonalAccountModuleInfo
     */
    List<PersonalAccountModuleInfo> moduleInfoList;

    /**
     * instance of PersonalAccountProviderManager
     */
    @Mock
    PersonalAccountProviderManager personalAccountProviderManager;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager personalAccountManager;

    /**
     * instance of PersonalAccountDatabase
     */
    @Mock
    PersonalAccountDatabase mPersonalAccountDatabase;

    /**
     * instance of Context
     */
    @Mock
    Context context;

    /**
     * instance of PersonalAccountData
     */
    @Mock
    PersonalAccountData mPersonalAccountData;

    /**
     * instance of JSONObject
     */
    @Mock
    JSONObject json;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {

        mpersonalAccountSecondPartyAppUtility = new PersonalAccountSecondPartyAppUtility();

        personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo1 = new PersonalAccountModuleInfo();

        moduleInfoList = new ArrayList<>();

        personalAccountProviderManager = new PersonalAccountProviderManager();
        personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
    }

    /**
     * @brief Test case for getMediaModuleSecondPartyAppDataKeyValueList method
     */
    @Test
    public void test_getMediaModuleSecondPartyAppDataKeyValueList() throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_BALANCE, DATA_VALUE_ONE);
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_BALANCE, DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE);
        mpersonalAccountSecondPartyAppUtility.getMediaModuleSecondPartyAppDataKeyValueList(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getAllMediaKeySet method
     */
    @Test
    public void test_getAllMediaKeySet() {
        mpersonalAccountSecondPartyAppUtility.getAllMediaKeySet();
    }

    /**
     * @brief Test case for isKeySet method
     */
    @Test
    public void test_isKeySet_media() {
        mpersonalAccountSecondPartyAppUtility.isKeySet(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for isKeySet method
     */
    @Test
    public void test_isKeySet_radio() {
        mpersonalAccountSecondPartyAppUtility.isKeySet(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE, 9);
    }

    /**
     * @brief Test case for isKeySet method
     */
    @Test
    public void test_isKeySet_other() {
        mpersonalAccountSecondPartyAppUtility.isKeySet(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE, DATA_VALUE_TWO);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey() {
        String s = "";
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_treble() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_TREBLE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_middle() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_MIDDLE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_bass() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_BASS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_adj_vol() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_SPEED_ADJ_VOL;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_surr() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_SURR_SOUND;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getSecondPartyAppCloudDataKey method
     */
    @Test
    public void test_getSecondPartyAppCloudDataKey_auto() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_AUTO_PLAY;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getSecondPartyAppCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for convertJsonStringToJsonObject method
     */
    @Test
    public void test_convertJsonStringToJsonObject() {
        mpersonalAccountSecondPartyAppUtility.convertJsonStringToJsonObject("");
    }

    /**
     * @brief Test case for getValueFromJsonObject method
     */
    @Test
    public void test_getValueFromJsonObject_null() {
        JSONObject jsonObject = new JSONObject();
        mpersonalAccountSecondPartyAppUtility.getValueFromJsonObject(jsonObject, "");
    }

    /**
     * @brief Test case for processProfileModuleDataValuesFromCloud method
     */
    @Test
    public void test_processProfileModuleDataValuesFromCloud() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME, "");
        mpersonalAccountSecondPartyAppUtility.processProfileModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processProfileModuleDataValuesFromCloud method
     */
    @Test
    public void test_processProfileModuleDataValuesFromCloud_popup() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, DATA_VALUE_ONE);
        mpersonalAccountSecondPartyAppUtility.processProfileModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processVehicleModuleDataValuesFromCloud method
     */
    @Test
    public void test_processVehicleModuleDataValuesFromCloud() throws JSONException {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = personalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(personalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(personalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            Field mSharedPreferences = personalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(personalAccountManager, mock(SharedPreferences.class));
            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
            Field mPersonalAccountDatabaseInstance1 = personalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstance1.setAccessible(true);
            mPersonalAccountDatabaseInstance1.set(personalAccountManager, dbInstance);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);


            JSONObject jsonObject = new JSONObject();
            jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE, "");
            mpersonalAccountSecondPartyAppUtility.processVehicleModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Test case for processMediaModuleCloudDataKeySet method
     */
    @Test
    public void test_processMediaModuleCloudDataKeySet() {
        mpersonalAccountSecondPartyAppUtility.processMediaModuleCloudDataKeySet(moduleInfoList);
    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_null() {
        String s = "";
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_language() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.LANGUAGE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_DISPLAY_MODE() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.DISPLAY_MODE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_DISPLAY_BRIGHTNESS_HEADLIGHTS_ON() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_UNIT_SPEED() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.UNIT_SPEED;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKeyUNIT_DISTANCE() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.UNIT_DISTANCE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_UNIT_FUEL_CONSUMPTION() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.UNIT_FUEL_CONSUMPTION;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_UNIT_PRESSURE() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.UNIT_PRESSURE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKeyUNIT_TEMPERATURE() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.UNIT_TEMPERATURE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_HP_UNITS() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.HP_UNITS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_TORQUE_UNIT() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.TORQUE_UNIT;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_TOUCH_SCREEN_BEEP() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.TOUCH_SCREEN_BEEP;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_FUEL_SAVER_DISPLAY_IN_CLUSTER() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.FUEL_SAVER_DISPLAY_IN_CLUSTER;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_PHONE_POPUP_DISPLAYED_CLUSTER() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.PHONE_POPUP_DISPLAYED_CLUSTER;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_TIME_FORMAT_12_24() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.TIME_FORMAT_12_24;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_AUTO_ON_DRIVER_COMFORT() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.AUTO_ON_DRIVER_COMFORT;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_RADIO_OFF_WITH_DOOR() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.RADIO_OFF_WITH_DOOR;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_AUTO_ON_RADIO() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.AUTO_ON_RADIO;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }
    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }
    /**
     * @brief Test case for getVehicleCloudDataKey method
     */
    @Test
    public void test_getVehicleCloudDataKey_NOTIFICATION_MISSED_CALLS_MESSAGE() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.NOTIFICATION_MISSED_CALLS_MESSAGE;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getVehicleCloudDataKey(personalAccountModuleInfo);

    }
    /**
     * @brief Test case for isVehicleCloudDataKey method
     */
    @Test
    public void test_isVehicleCloudDataKey() {
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicle.LANGUAGE);
        mpersonalAccountSecondPartyAppUtility.isVehicleCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getRadioModuleSecondPartyAppDataKeyValueList method
     */
    @Test
    public void test_getRadioModuleSecondPartyAppDataKeyValueList() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT, DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT);
        mpersonalAccountSecondPartyAppUtility.getRadioModuleSecondPartyAppDataKeyValueList(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getAllRadioKeySet method
     */
    @Test
    public void test_getAllRadioKeySet() {
        mpersonalAccountSecondPartyAppUtility.getAllRadioKeySet();
    }
    /**
     * @brief Test case for getRadioCloudDataKey method
     */
    @Test
    public void test_getRadioCloudDataKey() {
        String s = "";
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getRadioCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getRadioCloudDataKey method
     */
    @Test
    public void test_getRadioCloudDataKey_traffic() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getRadioCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getRadioCloudDataKey method
     */
    @Test
    public void test_getRadioCloudDataKey_dab() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.DAB_ANNOUNCEMENT;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getRadioCloudDataKey(personalAccountModuleInfo);
    }  /**
     * @brief Test case for getRadioCloudDataKey method
     */

    @Test
    public void test_getRadioCloudDataKey_regional() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.REGIONAL;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getRadioCloudDataKey(personalAccountModuleInfo);
    }  /**
     * @brief Test case for getRadioCloudDataKey method
     */

    @Test
    public void test_getRadioCloudDataKey_freq() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.ALTERNATIVE_FREQUENCY;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getRadioCloudDataKey(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for isPresetKeys method
     */
    @Test
    public void test_isPresetKeys_null() {
        mpersonalAccountSecondPartyAppUtility.isPresetKeys("");
    }

    /**
     * @brief Test case for isPresetKeys method
     */
    @Test
    public void test_isPresetKeys() {
        mpersonalAccountSecondPartyAppUtility.isPresetKeys(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioKey.PRESET_DATA);
    }

    /**
     * @brief Test case for getRadioModuleDabKeySetInfo method
     */
    @Test
    public void test_getRadioModuleDabKeySetInfo() {
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioDabKeySet.DAB_SPECIAL_EVENT);
        personalAccountModuleInfo.setSettingValue("");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        moduleInfoList.add(personalAccountModuleInfo);
        mpersonalAccountSecondPartyAppUtility.getRadioModuleDabKeySetInfo(moduleInfoList);
    }

    /**
     * @brief Test case for generateCloudAccountDataInfo method
     */
    @Test
    public void test_generateCloudAccountDataInfo() throws Exception {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.ALTERNATIVE_FREQUENCY;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_ONE);
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_TWO);
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        mpersonalAccountSecondPartyAppUtility.generateCloudAccountDataInfo(personalAccountModuleInfo);
    }

    /**
     * @brief Test case for updateRadioPresetKeySet method
     */
    @Test
    public void test_updateRadioPresetKeySet_null() throws Exception {
        personalAccountModuleInfo1.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo1.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo1.setSettingValue("");
        personalAccountModuleInfo1.setSettingKey("");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS, DATA_VALUE_ONE);
        PersonalAccountModuleInfo personalAccountModuleInfo2 = new PersonalAccountModuleInfo();
        personalAccountModuleInfo2.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo2.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo2.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo2.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);

        mpersonalAccountSecondPartyAppUtility.updateRadioPresetKeySet(personalAccountModuleInfo, personalAccountModuleInfo2);
    }

    /**
     * @brief Test case for updateRadioPresetKeySet method
     */
    @Test
    public void test_updateRadioPresetKeySet() throws Exception {
        personalAccountModuleInfo1.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo1.setAccountId(DATA_VALUE_ONE);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_ONE);
        jsonObject1.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_TWO);
        personalAccountModuleInfo1.setSettingValue(jsonObject1.toString());
        personalAccountModuleInfo1.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_ONE);
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, DATA_VALUE_TWO);
        PersonalAccountModuleInfo personalAccountModuleInfo2 = new PersonalAccountModuleInfo();
        personalAccountModuleInfo2.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo2.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo2.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo2.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);

        mpersonalAccountSecondPartyAppUtility.updateRadioPresetKeySet(personalAccountModuleInfo1, personalAccountModuleInfo2);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_processSetProfileDataFromCloud() {
        mpersonalAccountSecondPartyAppUtility.processSetProfileDataFromCloud("", DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_null() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey("");
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_language() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */

    @Test
    public void test_getVehicleLocalDataKey_mode() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.DISPLAY_MODE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_brightness_on() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_brightness_off() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_speed() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_SPEED);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_distance() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_DISTANCE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_FUEL_CONSUMPTION);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_pressure() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_PRESSURE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_temp() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_TEMPERATURE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_power() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_POWER);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_torque() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.UNIT_TORQUE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_touch() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.TOUCHSCREEN_BEEP);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_fuel() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.FUEL_SAVER_DISPLAY_CLUSTER);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_phone() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.PHONE_POPUP_DISPLAYED_CLUSTER);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_time() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.TIME_FORMAT);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_Auto_on() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.AUTO_ON_COMFORT_REMOTE);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_radiooff() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.RADIO_OFF_WITH_DOOR);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_radio() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.AUTO_ON_RADIO);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_fav() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.APP_DRAWER_FAVORITE_POPUP);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_unfav() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.APP_DRAWER_UNFAVORITE_POPUP);
    }

    /**
     * @brief Test case for getVehicleLocalDataKey method
     */
    @Test
    public void test_getVehicleLocalDataKey_missedcall() {
        mpersonalAccountSecondPartyAppUtility.getVehicleLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.MISSED_CALL_MESSAGE);
    }

    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_null() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey("");
    }
    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_treble() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(EQUALIZER_TREBLE);
    }
    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_mid() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(EQUALIZER_MID);
    }
    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_bass() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(EQUALIZER_BASS);
    }

    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_volume() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(SPEED_ADJUSTED_VOLUME);
    }
    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_sound() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(SURROUND_SOUND);
    }
    /**
     * @brief Test case for getMediaLocalDataKey method
     */
    @Test
    public void test_getMediaLocalDataKey_play() {
        mpersonalAccountSecondPartyAppUtility.getMediaLocalDataKey(AUTO_PLAY);
    }

    /**
     * @brief Test case forgetRadioLocalDataKey
     */
    @Test
    public void test_getRadioLocalDataKey() {
        mpersonalAccountSecondPartyAppUtility.getRadioLocalDataKey("");
    }

    /**
     * @brief Test case for getRadioLocalDataKey
     */
    @Test
    public void test_getRadioLocalDataKey_Traffic() {
        mpersonalAccountSecondPartyAppUtility.getRadioLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT);
    }

    /**
     * @brief Test case for getRadioLocalDataKey
     */
    @Test
    public void test_getRadioLocalDataKey_Dab() {
        mpersonalAccountSecondPartyAppUtility.getRadioLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS);
    }

    /**
     * @brief Test case for getRadioLocalDataKey
     */
    @Test
    public void test_getRadioLocalDataKey_Radio() {
        mpersonalAccountSecondPartyAppUtility.getRadioLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.RADIO_ALTERNATIVE_FREQUENCY);
    }
    /**
     * @brief Test case for getRadioLocalDataKey
     */
    @Test
    public void test_getRadioLocalDataKey_Radio_Regional() {
        mpersonalAccountSecondPartyAppUtility.getRadioLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.RADIO_REGIONAL);
    }
    /**
     * @brief Test case for isCommonCloudDataKey
     */
    @Test
    public void test_isCommonCloudDataKey() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.isCommonCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getCommonCloudDataKey
     */
    @Test
    public void test_getCommonCloudDataKey() {
        mpersonalAccountSecondPartyAppUtility.getCommonCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getCommonCloudDataKey
     */
    @Test
    public void test_getCommonCloudDataKey_value() {
        String s = PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS;
        personalAccountModuleInfo.setSettingKey(s);
        mpersonalAccountSecondPartyAppUtility.getCommonCloudDataKey(personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getCommonLocalDataKey
     */
    @Test
    public void test_getCommonLocalDataKey() {
        mpersonalAccountSecondPartyAppUtility.getCommonLocalDataKey("");
    }
    /**
     * @brief Test case for getCommonLocalDataKey
     */
    @Test
    public void test_getCommonLocalDataKey_value() {
        mpersonalAccountSecondPartyAppUtility.getCommonLocalDataKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonCloudKeys.FAVOURITE_APPLICATIONS);
    }

    /**
     * @brief Test case for checkEventValueExistingOrNot
     */
    @Test
    public void test_checkEventValueExistingOrNot_null() {
        mpersonalAccountSecondPartyAppUtility.checkEventValueExistingOrNot(DATA_VALUE_ONE, "", personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for checkEventValueExistingOrNot
     */
    @Test
    public void test_checkEventValueExistingOrNot() throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS, "1");
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, "1");
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, "1");
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, DATA_VALUE_ONE);

        mpersonalAccountSecondPartyAppUtility.checkEventValueExistingOrNot(DATA_VALUE_ONE, jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processProfileDataValuesFromCloud
     */
    @Test
    public void test_processCommonModuleDataValuesFromCloud() {
        mpersonalAccountSecondPartyAppUtility.processCommonModuleDataValuesFromCloud("", personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processProfileDataValuesFromCloud
     */
    @Test
    public void test_processCommonModuleDataValuesFromCloud_valuenull() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        mpersonalAccountSecondPartyAppUtility.processCommonModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processProfileDataValuesFromCloud
     */
    @Test
    public void test_processCommonModuleDataValuesFromCloud_value() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS, "");
        mpersonalAccountSecondPartyAppUtility.processCommonModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processProfileDataValuesFromCloud
     */
    @Test
    public void test_processProfileDataValuesFromCloud_exception() {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = personalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(personalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(personalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            Field mSharedPreferences = personalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(personalAccountManager, mock(SharedPreferences.class));
            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
            Field mPersonalAccountDatabaseInstance1 = personalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstance1.setAccessible(true);
            mPersonalAccountDatabaseInstance1.set(personalAccountManager, dbInstance);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);


            JSONObject jsonObject = new JSONObject();
            jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME, "Driver");
            jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, DATA_VALUE_ONE);
            mpersonalAccountSecondPartyAppUtility.processProfileDataValuesFromCloud(jsonObject.toString());
        } catch (Exception e) {

        }
    }

    /**
     * @brief Test case for processProfileDataValuesFromCloud
     */
    @Test
    public void test_processProfileDataValuesFromCloud() {
        try {
            LinkedList<Integer> mActiveHistory = new LinkedList<>();
            mActiveHistory.push(DATA_VALUE_ONE);
            mActiveHistory.push(DATA_VALUE_TWO);
            Field field = personalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
            field.setAccessible(true);
            field.set(personalAccountManager, mActiveHistory);
            Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(personalAccountManager, DATA_VALUE_ONE);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            Field mSharedPreferences = personalAccountManager.getClass().getDeclaredField("mSharedPreferences");
            mSharedPreferences.setAccessible(true);
            mSharedPreferences.set(personalAccountManager, mock(SharedPreferences.class));
            PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
            Field mPersonalAccountDatabaseInstance1 = personalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
            mPersonalAccountDatabaseInstance1.setAccessible(true);
            mPersonalAccountDatabaseInstance1.set(personalAccountManager, dbInstance);
            when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

            JSONObject jsonObject = new JSONObject();
            mpersonalAccountSecondPartyAppUtility.processProfileDataValuesFromCloud(jsonObject.toString());
        } catch (Exception e) {

        }
    }
    /**
     * @brief Test case for processSetAllProfileDataFromCloud
     */
    @Test
    public void test_processSetAllProfileDataFromCloud() {
        mpersonalAccountSecondPartyAppUtility.processSetAllProfileDataFromCloud("");
    }
    /**
     * @brief Test case for
     */
    @Test
    public void test_createEventDataJsonObject() throws Exception {
        json=mock(JSONObject.class);
        doThrow(JSONException.class).when(json).put(anyString(),anyString());
        mpersonalAccountSecondPartyAppUtility.createEventDataJsonObject("driver", "driverss");
    }
    /**
     * @brief Test case for processRadioModuleDataValuesFromCloud
     */
    @Test
    public void test_processRadioModuleDataValuesFromCloud() {
        mpersonalAccountSecondPartyAppUtility.processRadioModuleDataValuesFromCloud("", personalAccountProviderManager, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processRadioModuleDataValuesFromCloud
     */
    @Test
    public void test_processRadioModuleDataValuesFromCloud_value() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, "");
        mpersonalAccountSecondPartyAppUtility.processRadioModuleDataValuesFromCloud(jsonObject.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processMediaModuleDataValuesFromCloud
     */
    @Test
    public void test_processMediaModuleDataValuesFromCloud_1_null() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE);
        personalAccountModuleInfo.setSettingValue("");

        mpersonalAccountSecondPartyAppUtility.processMediaModuleDataValuesFromCloud(personalAccountModuleInfo.toString(), personalAccountProviderManager, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for getMediaModuleCloudDataFromJson
     */
    @Test
    public void test_getMediaModuleCloudDataFromJson() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_BALANCE, DATA_VALUE_ONE);

        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(SXM_KEY);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getMediaModuleCloudDataFromJson", String.class, PersonalAccountModuleInfo.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppMedia.SETTINGS_BALANCE, personalAccountModuleInfo);
    }
    /**
     * @brief Test case for updateProfileName
     */
    @Test
    public void test_updateProfileName() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("updateProfileName", int.class, String.class, PersonalAccountManager.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DEFAULT_DRIVER, personalAccountManager, "aBc");
    }
    /**
     * @brief Test case for updateProfilePopUp
     */
    @Test
    public void test_updateProfilePopUp() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("updateProfilePopUp", String.class, String.class, int.class, PersonalAccountManager.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, "two", "one", DATA_VALUE_ONE, personalAccountManager);
    }
    /**
     * @brief Test case for getMediaModuleBalanceFadeKeySetInfo
     */
    @Test
    public void test_getMediaModuleBalanceFadeKeySetInfo() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<PersonalAccountModuleInfo> moduleInfoList = new ArrayList<>();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("abc");
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        moduleInfoList.add(personalAccountModuleInfo);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getMediaModuleBalanceFadeKeySetInfo", List.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, moduleInfoList);
    }

    /**
     * @brief Test case for processVehicleCloudDataToLocal
     */
    @Test
    public void test_processVehicleCloudDataToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        personalAccountModuleInfo.setSettingValue(DEFAULT_DRIVER);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processVehicleCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, personalAccountModuleInfo, "abc", personalAccountProviderManager, "", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processVehicleCloudDataToLocal
     */
    @Test
    public void test_processVehicleCloudDataToLocal0() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        personalAccountModuleInfo.setSettingValue(DEFAULT_DRIVER);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ZERO);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processVehicleCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, personalAccountModuleInfo, "abc", personalAccountProviderManager, "", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processVehicleCloudDataToLocal
     */
    @Test
    public void test_processVehicleCloudDataToLocal_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processVehicleCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, null, "abc", personalAccountProviderManager, "", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processCloudVehicleValuesAndAddToInfoMap
     */
    @Test
    public void test_processCloudVehicleValuesAndAddToInfoMap() throws Exception {
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCloudVehicleValuesAndAddToInfoMap", String.class, String.class, PersonalAccountProviderManager.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE, "arabic", personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for generateModuleInfoAndAddToCloudMap
     */
    @Test
    public void test_generateModuleInfoAndAddToInfoMap() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("generateModuleInfoAndAddToInfoMap", int.class, int.class, String.class, String.class, PersonalAccountProviderManager.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DATA_VALUE_ONE, "", "", personalAccountProviderManager);
    }
    /**
     * @brief Test case for generateModuleInfoAndAddToCloudMap
     */
    @Test
    public void test_generateModuleInfoAndAddToCloudMap() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("generateModuleInfoAndAddToCloudMap", int.class, int.class, String.class, String.class, PersonalAccountProviderManager.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DATA_VALUE_ONE, "", "", personalAccountProviderManager);
    }
    /**
     * @brief Test case for processMediaCloudValuesToLocal
     */
    @Test
    public void test_processMediaCloudValuesToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = null;
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processMediaCloudValuesToLocal", String.class, JSONObject.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.EQUALIZER_TREBLE, json, json, "");
    }
    /**
     * @brief Test case for processMediaCloudValuesToLocal
     */
    @Test
    public void test_processMediaCloudValuesToLocals() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json1 = new JSONObject();
        JSONObject json2 = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processMediaCloudValuesToLocal", String.class, JSONObject.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE, json1, json2, "");
    }
    /**
     * @brief Test case for processMediaModuleCloudValuesExceptBalanceFadeToLocal
     */

    @Test
    public void test_processMediaModuleCloudValuesExceptBalanceFadeToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = null;
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processMediaModuleCloudValuesExceptBalanceFadeToLocal", String.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, "", json, "");
    }
    /**
     * @brief Test case for processBalanceFadeCloudValuesToLocal
     */
    @Test
    public void test_processBalanceFadeCloudValuesToLocal_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE, "1");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BASS, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_AUTO_PLAY, "6");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processBalanceFadeCloudValuesToLocal", JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, json);
    }
    /**
     * @brief Test case for processBalanceFadeCloudValuesToLocal
     */
    @Test
    public void test_processBalanceFadeCloudValuesToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE, "1");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaCloudKeys.BALANCE_FADE, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BALANCE, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_BASS, "6");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppMediaBalanceFadeKeySet.SETTINGS_AUTO_PLAY, "6");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processBalanceFadeCloudValuesToLocal", JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, json);
    }
    /**
     * @brief Test case for convertDataValueToJsonObject
     */
    @Test
    public void test_convertDataValueToJsonObject() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("convertDataValueToJsonObject", JSONObject.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, "", "");
    }
    /**
     * @brief Test case for ngetSecondPartyAppProfileCloudKeys
     */
    @Test
    public void test_getSecondPartyAppVehicleLocalKeys() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getSecondPartyAppVehicleLocalKeys");
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility);
    }
    /**
     * @brief Test case for getSecondPartyAppProfileCloudKeys
     */
    @Test
    public void test_getSecondPartyAppProfileCloudKeys() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getSecondPartyAppProfileCloudKeys");
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility);
    }
    /**
     * @brief Test case for getSecondPartyAppRadioPresetCloudKeys
     */
    @Test
    public void test_getSecondPartyAppRadioPresetCloudKeys() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getSecondPartyAppRadioPresetCloudKeys");
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility);
    }
    /**
     * @brief Test case for processCloudCommonValuesAndAddToInfoMap
     */
    @Test
    public void test_processCloudCommonValuesAndAddToInfoMap() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCloudCommonValuesAndAddToInfoMap", String.class, String.class, PersonalAccountProviderManager.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppCommonLocalKeys.FAVOURITE_APPLICATIONS, "", personalAccountProviderManager, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processCloudCommonValuesAndAddToInfoMap
     */
    @Test
    public void test_processCloudCommonValuesAndAddToInfoMap_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCloudCommonValuesAndAddToInfoMap", String.class, String.class, PersonalAccountProviderManager.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, null, "", personalAccountProviderManager, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processCommonCloudDataToLocal
     */
    @Test
    public void test_processCommonCloudDataToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingValue("abc");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCommonCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, personalAccountModuleInfo, "", personalAccountProviderManager, "", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processCommonCloudDataToLocal
     */
    @Test
    public void test_processCommonCloudDataToLocal0() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ZERO);
        personalAccountModuleInfo.setSettingValue("abc");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCommonCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, personalAccountModuleInfo, "", personalAccountProviderManager, "", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for processCommonCloudDataToLocal
     */
    @Test
    public void test_processCommonCloudDataToLocal_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processCommonCloudDataToLocal", PersonalAccountModuleInfo.class, String.class, PersonalAccountProviderManager.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, null, "", personalAccountProviderManager, "", DATA_VALUE_ONE);


    }
    /**
     * @brief Test case for processRadioModuleOtherCloudKeysToLocal
     */
    @Test
    public void test_processRadioModuleOtherCloudKeysToLocal() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {

        JSONObject radioSettingsListObject = new JSONObject();
        radioSettingsListObject.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadio.TRAFFIC_ANNOUNCEMENT, DATA_VALUE_ZERO);
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(radioSettingsListObject);
        JSONObject radioSettingsDataObject = new JSONObject();
        radioSettingsDataObject.put(RADIO_SETTINGS_LIST, jsonArray);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioModuleOtherCloudKeysToLocal", String.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, radioSettingsDataObject, "");
    }
    /**
     * @brief Test case for processRadioModuleOtherCloudKeysToLocal
     */
    @Test
    public void test_processRadioModuleOtherCloudKeysToLocal_nullzero() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        json.put(RADIO_SETTINGS_LIST, jsonArray);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioModuleOtherCloudKeysToLocal", String.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, json, "");
    }

    /**
     * @brief Test case for processRadioModuleOtherCloudKeysToLocal
     */
    @Test
    public void test_processRadioModuleOtherCloudKeysToLocal_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, jsonArray);

        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioModuleOtherCloudKeysToLocal", String.class, JSONObject.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.TRAFFIC_ANNOUNCEMENT, json, "");
    }
    /**
     * @brief Test case for processRadioPresetCloudKey
     */
    @Test
    public void test_processRadioPresetCloudKey() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        JSONObject json1 = new JSONObject();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey("");
        personalAccountModuleInfo.setSettingValue("");
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        json1.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, personalAccountModuleInfo);
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, json1.toString());
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioPresetCloudKey", JSONObject.class, PersonalAccountProviderManager.class, int.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, personalAccountProviderManager, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for processRadioDabAnnouncementCategoryCloudKey
     */
    @Test
    public void test_processRadioDabAnnouncementCategoryCloudKey() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        JSONObject jsondata = new JSONObject();
        jsondata.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioDabKeySet.DAB_SPECIAL_EVENT, "");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES, jsondata.toString());
        JSONObject json1 = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        json1.put(RADIO_SETTINGS_LIST, jsonArray);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioDabAnnouncementCategoryCloudKey", JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, json1);
    }
    /**
     * @brief Test case for processRadioDabAnnouncementCategoryCloudKey
     */
    @Test
    public void test_processRadioDabAnnouncementCategoryCloudKey_notnull() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject json = new JSONObject();
        JSONObject jsondata = new JSONObject();
        jsondata.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioDabKeySet.DAB_SPECIAL_EVENT, "");
        json.put(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES, jsondata.toString());
        JSONObject json1 = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        JSONObject jsonObject0 = new JSONObject();
        jsonArray.put(DATA_VALUE_ZERO, jsonObject0);
        json1.put(RADIO_SETTINGS_LIST, jsonArray);
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioDabAnnouncementCategoryCloudKey", JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, json1);
    }
    /**
     * @brief Test case for processInfoMapSettingsValueChangeOperation
     */
    @Test
    public void test_processInfoMapSettingsValueChangeOperation() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingValue("");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processInfoMapSettingsValueChangeOperation", JSONObject.class,
                        PersonalAccountProviderManager.class, PersonalAccountModuleInfo.class, int.class, int.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, personalAccountProviderManager, personalAccountModuleInfo, DATA_VALUE_ONE, DATA_VALUE_ONE, "");
    }
    /**
     * @brief Test case for processInfoMapSettingsValueChangeOperation
     */
    @Test
    public void test_processInfoMapSettingsValueChangeOperation_zero() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ZERO);
        personalAccountModuleInfo.setSettingValue("");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processInfoMapSettingsValueChangeOperation", JSONObject.class,
                        PersonalAccountProviderManager.class, PersonalAccountModuleInfo.class, int.class, int.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, personalAccountProviderManager, personalAccountModuleInfo, DATA_VALUE_ONE, DATA_VALUE_ONE, "");
    }
    /**
     * @brief Test case for processInfoMapSettingsValueChangeOperation
     */
    @Test
    public void test_processInfoMapSettingsValueChangeOperation_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processInfoMapSettingsValueChangeOperation", JSONObject.class,
                        PersonalAccountProviderManager.class, PersonalAccountModuleInfo.class, int.class, int.class, String.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, json, personalAccountProviderManager, null, DATA_VALUE_ONE, DATA_VALUE_ONE, "");
    }
    /**
     * @brief Test case for processRadioCloudKeys
     */
    @Test
    public void test_processRadioCloudKeys() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioCloudKeys", int.class, int.class, String.class, String.class,
                        PersonalAccountProviderManager.class, JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DATA_VALUE_TWO, "", "", personalAccountProviderManager, json, json);
    }
    /**
     * @brief Test case for processRadioCloudKeys
     */
    @Test
    public void test_processRadioCloudKeys1() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioCloudKeys", int.class, int.class, String.class, String.class,
                        PersonalAccountProviderManager.class, JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DATA_VALUE_TWO, PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50, "", personalAccountProviderManager, json, json);
    }
    /**
     * @brief Test case for processRadioCloudKeys
     */
    @Test
    public void test_processRadioCloudKeys2() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        JSONObject json = new JSONObject();
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("processRadioCloudKeys", int.class, int.class, String.class, String.class,
                        PersonalAccountProviderManager.class, JSONObject.class, JSONObject.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, DATA_VALUE_ONE, DATA_VALUE_TWO, PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.DAB_ANNOUNCEMENTS_CATEGORIES, "", personalAccountProviderManager, json, json);
    }
    /**
     * @brief Test case for getRadioModuleCloudDataFromJson
     */
    @Test
    public void test_getRadioModuleCloudDataFromJson() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject jsonObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        JSONObject jsonObject0 = new JSONObject();
        jsonArray.put(DATA_VALUE_ZERO, jsonObject0);
        jsonObject.put(RADIO_SETTINGS_LIST, jsonArray);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("a");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getRadioModuleCloudDataFromJson", String.class, PersonalAccountModuleInfo.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, "", personalAccountModuleInfo);
    }
    /**
     * @brief Test case for getRadioModuleCloudDataFromJson_null
     */
    @Test
    public void test_getRadioModuleCloudDataFromJson_null() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException, JSONException {
        JSONObject jsonObject = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.put(RADIO_SETTINGS_LIST);
        JSONObject jsonObject0 = new JSONObject();
        jsonArray.put(DATA_VALUE_ZERO, null);
        jsonObject.put(RADIO_SETTINGS_LIST, jsonArray);
        personalAccountModuleInfo.setSettingValue(jsonObject.toString());
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("a");
        Method method = mpersonalAccountSecondPartyAppUtility.getClass()
                .getDeclaredMethod("getRadioModuleCloudDataFromJson", String.class, PersonalAccountModuleInfo.class);
        method.setAccessible(true);
        method.invoke(mpersonalAccountSecondPartyAppUtility, "", personalAccountModuleInfo);
    }
}
