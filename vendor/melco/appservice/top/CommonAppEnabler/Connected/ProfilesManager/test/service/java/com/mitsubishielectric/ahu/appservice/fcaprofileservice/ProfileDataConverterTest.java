/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {
        MLog.class, FeatureSetAdapter.class},
        fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfileDataConverter*",
        })
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ProfileDataConverterTest {

    private final String CONVERSION_TABLES_CLASS = "ConversionTables";
    private final String FROM_LOGICAL_TO_PHYSICAL_MAP = "fromLogicalToPhysicalMap";
    private final String FROM_PHYSICAL_TO_LOGICAL_MAP = "fromPhysicalToLogicalMap";

    private final String TEST_PACKAGE_NAME_UNKNOWN = "com.fca.uconnect.someClass";
    private final String TEST_KEY_NAME_UNKNOWN = "someKey";
    private final String TEST_VALUE_NAME_UNKNOWN = "someValue";

    // simple mapping
    private final String SIMPLE_MAPPING_LOGICAL_TEST_KEY = "App_Drawer_Favorite_Popup";
    private final String SIMPLE_MAPPING_LOGICAL_TEST_VALUE = "On";
    private final String SIMPLE_MAPPING_PHYSICAL_TEST_KEY = "164";
    private final String SIMPLE_MAPPING_PHYSICAL_TEST_VALUE = "1";

    // special case mapping
    private final String PROFILE_USERNAME = "Profile_Username";

    // auto on comfort mapping (AOS)
    private final String AUTO_ON_COMFORT_TEST_KEY_NO_REMOTE = "Auto_On_Comfort_No_Remote";
    private final String AUTO_ON_COMFORT_TEST_KEY_REMOTE = "Auto_On_Comfort_Remote";
    private final String AUTO_ON_COMFORT_LOGICAL_TEST_VALUE = "Off";
    private final String AUTO_ON_COMFORT_PHYSICAL_TEST_VALUE = "0";

    // gen5
    private final String gen5_LOGICAL_TEST_KEY = "Radio_Off_With_Door";
    private final String gen5_PHYSICAL_TEST_KEY = "194";

    private final Map<String, String> EMPTY_TEST_MAP = new HashMap<>();

    @Mock private FeatureSetAdapter mFeatureSetAdapterMock;
    @Mock private JSONObject mJSONObjectMock;

    private ProfileDataConverter mProfileDataConverter;

    @Before
    public void setup() throws Exception {
        mockStatic(FeatureSetAdapter.class);
        mockStatic(MLog.class);

        when(FeatureSetAdapter.getInstance()).thenReturn(mFeatureSetAdapterMock);

        mProfileDataConverter = new ProfileDataConverter();
    }

    private String convertAppDrawerLogicalMapToPhysicalValue(Map<String, String> logicalMap) {
        JSONObject appDrawerSettingsJsonObj = new JSONObject();
        JSONArray appDrawerSettingsJsonArr = new JSONArray();
        try {
            for (Map.Entry<String, String> entry : logicalMap.entrySet()) {
                String key = entry.getKey().substring(
                        ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX.length());
                String value = ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE.
                        equals(entry.getValue()) ?
                                ProfileDataConverter.APP_DRAWER_PHYSICAL_VAL_IS_FAVORITE :
                                ProfileDataConverter.APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE;

                JSONObject appEntry = new JSONObject();
                appEntry.put(ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_PACKAGE, key);
                appEntry.put(ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_FAVORITE, value);
                appDrawerSettingsJsonArr.put(appEntry);
            }
            appDrawerSettingsJsonObj.put(
                    ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_PACKAGE_ID_ARRAY,
                    appDrawerSettingsJsonArr).toString();
        } catch (JSONException e) {
            fail("Can't convert logical data to physical");
        }
        return appDrawerSettingsJsonObj.toString();
    }

    private String createAppDrawerPhysicalValue(String packages, String value) {
        JSONObject appDrawerSettingsJsonObj = new JSONObject();
        JSONObject appEntry = new JSONObject();
        try {
            appEntry.put(ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_PACKAGE, packages);
            appEntry.put(ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_FAVORITE, value);

            JSONArray appDrawerSettingsJsonArr = new JSONArray();
            appDrawerSettingsJsonArr.put(appEntry);

            appDrawerSettingsJsonObj.put(
                    ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY_PACKAGE_ID_ARRAY,
                    appDrawerSettingsJsonArr).toString();
        } catch (JSONException e) {
            fail("Can't create physical value for AppDrawerSettings");
        }
        return appDrawerSettingsJsonObj.toString();
    }

    private String expandBalanceFadeSettings(Map<String, String> audioTestLogicalMap)
            throws Exception {
        JSONObject balanceFadeJsonObj = new JSONObject(audioTestLogicalMap.get(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE));
        Map<String, String> balanceFadeMap = new HashMap<>();
        if (balanceFadeJsonObj.has(ProfileDataConverter.LOGICAL_KEY_BALANCE)) {
            balanceFadeMap.put(ProfileDataConverter.PHYSICAL_KEY_BALANCE,
                    balanceFadeJsonObj.getString(ProfileDataConverter.LOGICAL_KEY_BALANCE));
        }

        if (balanceFadeJsonObj.has(ProfileDataConverter.LOGICAL_KEY_FADE)) {
            balanceFadeMap.put(ProfileDataConverter.PHYSICAL_KEY_FADE,
                     balanceFadeJsonObj.getString(ProfileDataConverter.LOGICAL_KEY_FADE));
        }
        JSONObject outBalanceFadeJsonObj = new JSONObject(balanceFadeMap);

        return outBalanceFadeJsonObj.toString();
    }

    private String createAudioSettings(String balance, String fade)
            throws Exception {
        Map<String, String> balanceFadeMap = new HashMap<>();
        if (balance != null) {
            balanceFadeMap.put(balance, SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);
        }

        if (fade != null) {
            balanceFadeMap.put(fade, SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);
        }
        JSONObject balanceFadeMapJsonObj = new JSONObject(balanceFadeMap);

        return balanceFadeMapJsonObj.toString();
    }

    private Map<String, String> createProfileDataMap(String key, String value) {
        Map<String, String> outMap = new HashMap<>();
        outMap.put(key, value);
        return outMap;
    }

    /**************************************************************************************
     * testing the conversion of logical values to physical values
     */
    /*****************************
     * Simple mapping
     */
    @Test
    public void REF_29591_UT_001_convertLogicalDataToPhysicalTest_validKeyValue() {
        Map<String, String> logicalMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                SIMPLE_MAPPING_PHYSICAL_TEST_KEY, SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_002_convertLogicalDataToPhysicalTest_invalidKey() {
        Map<String, String> logicalMap = createProfileDataMap(TEST_KEY_NAME_UNKNOWN,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_003_convertLogicalDataToPhysicalTest_invalidValue() {
        Map<String, String> logicalMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_004_convertLogicalDataToPhysicalTest_invalidKeyValue() {
        Map<String, String> logicalMap = createProfileDataMap(TEST_KEY_NAME_UNKNOWN,
                TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_005_convertLogicalDataToPhysicalTest_invalidPhysicalKey()
            throws Exception {
        Class conversionTables = Whitebox.getInnerClassType(ProfileDataConverter.class,
                CONVERSION_TABLES_CLASS);
        Map<String,Map<String,String>> originalMap = Whitebox.getInternalState(conversionTables,
                FROM_LOGICAL_TO_PHYSICAL_MAP);

        Map<String, String> logicalMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);

        Map<String,Map<String,String>> customFromLogicalToPhysicalMap = new HashMap<>();
        customFromLogicalToPhysicalMap.put(SIMPLE_MAPPING_LOGICAL_TEST_KEY,new TreeMap<>(
                new TreeMap<>()));

        Whitebox.setInternalState(conversionTables, FROM_LOGICAL_TO_PHYSICAL_MAP,
                customFromLogicalToPhysicalMap);

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));

        // reset fromLogicalToPhysicalMap
        Whitebox.setInternalState(conversionTables, FROM_LOGICAL_TO_PHYSICAL_MAP,
                originalMap);
    }

    @Test
    public void REF_29591_UT_006_convertLogicalDataToPhysicalTest_specialCase() {
        Map<String, String> logicalMap = createProfileDataMap(PROFILE_USERNAME,
                TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(PROFILE_USERNAME,
                TEST_VALUE_NAME_UNKNOWN);

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    /*****************************
     * Preset mapping
     */
    @Test
    public void REF_29591_UT_007_convertLogicalDataToPhysicalTest_specialCase_presetMapping() {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.PRESET_KEY, TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.PRESET_KEY, TEST_VALUE_NAME_UNKNOWN);

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    /*****************************
     * AppDrawerSettings mapping (ADS)
     */
    @Test
    public void REF_29591_UT_008_convertLogicalDataToPhysicalTest_ADS_isFavorite() {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                convertAppDrawerLogicalMapToPhysicalValue(logicalMap));

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_009_convertLogicalDataToPhysicalTest_ADS_isNotFavorite() {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_NOT_FAVORITE);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                convertAppDrawerLogicalMapToPhysicalValue(logicalMap));

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_010_convertLogicalDataToPhysicalTest_ADS_simpleKey() {
        // In this case, the simple mapping has keys similar in prefix to the
        // AppDriverSetting mapping, if the key does not belong to the AppDriverSetting mapping,
        // then it is treated as a simple mapping
        Map<String, String> logicalMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE);
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                SIMPLE_MAPPING_PHYSICAL_TEST_KEY, SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_011_convertLogicalDataToPhysicalTest_invalidKey() {
        Map<String, String> logicalMap = createProfileDataMap(TEST_VALUE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_012_convertLogicalDataToPhysicalTest_invalidValue() {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_013_convertLogicalDataToPhysicalTest_throwJSONException()
            throws Exception {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE);
        whenNew(JSONObject.class).withAnyArguments().thenReturn(mJSONObjectMock);
        doThrow(JSONException.class).when(mJSONObjectMock).put(anyString(), anyString());

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    /*****************************
     * AudioSettings mapping (AS)
     */
    @Test
    public void REF_29591_UT_014_convertLogicalDataToPhysicalTest_AS_balanceAndFade()
            throws Exception {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(ProfileDataConverter.LOGICAL_KEY_BALANCE,
                        ProfileDataConverter.LOGICAL_KEY_FADE));
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS,
                expandBalanceFadeSettings(logicalMap));

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_015_convertLogicalDataToPhysicalTest_AS_invalidBalance()
            throws Exception {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(TEST_VALUE_NAME_UNKNOWN,
                        ProfileDataConverter.LOGICAL_KEY_FADE));
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS,
                expandBalanceFadeSettings(logicalMap));

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_016_convertLogicalDataToPhysicalTest_AS_invalidFade()
            throws Exception {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(ProfileDataConverter.LOGICAL_KEY_BALANCE,
                        TEST_VALUE_NAME_UNKNOWN));
        Map<String, String> expectedPhysicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS,
                expandBalanceFadeSettings(logicalMap));

        assertEquals(expectedPhysicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    @Test
    public void REF_29591_UT_017_convertLogicalDataToPhysicalTest_AS_throwJSONException() {
        Map<String, String> logicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE, TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
    }

    /**************************************************************************************
     * testing the conversion of physical values to logical values
     */
    /*****************************
     * Simple mapping
     */
    @Test
    public void REF_29591_UT_018_convertPhysicalDataToLogicalTest_validKeyValue() {
        Map<String, String> physicalMap = createProfileDataMap(SIMPLE_MAPPING_PHYSICAL_TEST_KEY,
                SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                SIMPLE_MAPPING_LOGICAL_TEST_KEY, SIMPLE_MAPPING_LOGICAL_TEST_VALUE);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_019_convertPhysicalDataToLogicalTest_invalidKey() {
        Map<String, String> physicalMap = createProfileDataMap(TEST_KEY_NAME_UNKNOWN,
                SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_020_convertPhysicalDataToLogicalTest_invalidValue() {
        Map<String, String> physicalMap = createProfileDataMap(SIMPLE_MAPPING_PHYSICAL_TEST_KEY,
                TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_021_convertPhysicalDataToLogicalTest_invalidKeyValue() {
        Map<String, String> physicalMap = createProfileDataMap(TEST_KEY_NAME_UNKNOWN,
                TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_022_convertPhysicalDataToLogicalTest_invalidLogicalKey()
            throws Exception {
        Class conversionTables = Whitebox.getInnerClassType(ProfileDataConverter.class,
                CONVERSION_TABLES_CLASS);
        Map<String,Map<String,String>> originalMap = Whitebox.getInternalState(conversionTables,
                FROM_PHYSICAL_TO_LOGICAL_MAP);

        Map<String, String> physicalMap = createProfileDataMap(SIMPLE_MAPPING_PHYSICAL_TEST_KEY,
                SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);

        Map<String,Map<String,String>> customFromPhysicalToLogicalMap = new HashMap<>();
        customFromPhysicalToLogicalMap.put(SIMPLE_MAPPING_PHYSICAL_TEST_KEY, new TreeMap<>(
                new TreeMap<>()));
        Whitebox.setInternalState(conversionTables, FROM_PHYSICAL_TO_LOGICAL_MAP,
                customFromPhysicalToLogicalMap);

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));

        // reset fromPhysicalToLogicalMap
        Whitebox.setInternalState(conversionTables, FROM_PHYSICAL_TO_LOGICAL_MAP,
                originalMap);
    }

    @Test
    public void REF_29591_UT_023_convertPhysicalDataToLogicalTest_specialCase() {
        Map<String, String> physicalMap = createProfileDataMap(PROFILE_USERNAME,
                TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> expectedLogicalMap = createProfileDataMap(PROFILE_USERNAME,
                TEST_VALUE_NAME_UNKNOWN);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    /*****************************
     * Preset mapping
     */
    @Test
    public void REF_29591_UT_024_convertPhysicalDataToLogicalTest_specialCase_presetMapping() {
        Map<String, String> physicalMap = createProfileDataMap(ProfileDataConverter.PRESET_KEY,
                TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.PRESET_KEY, TEST_VALUE_NAME_UNKNOWN);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    /*****************************
     * AppDrawerSettings mapping (ADS)
     */
    @Test
    public void REF_29591_UT_025_convertPhysicalDataToLogicalTest_ADS_isFavorite() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                createAppDrawerPhysicalValue(TEST_PACKAGE_NAME_UNKNOWN,
                        ProfileDataConverter.APP_DRAWER_PHYSICAL_VAL_IS_FAVORITE));
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_FAVORITE);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_026_convertPhysicalDataToLogicalTest_ADS_isNotFavorite() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                createAppDrawerPhysicalValue(TEST_PACKAGE_NAME_UNKNOWN,
                        ProfileDataConverter.APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE));
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_KEY_LOGICAL_PREFIX + TEST_PACKAGE_NAME_UNKNOWN,
                ProfileDataConverter.APP_DRAWER_LOGICAL_VAL_IS_NOT_FAVORITE);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_027_convertPhysicalDataToLogicalTest_ADS_invalidKey() {
        Map<String, String> physicalMap = createProfileDataMap(TEST_KEY_NAME_UNKNOWN,
                createAppDrawerPhysicalValue(TEST_PACKAGE_NAME_UNKNOWN,
                        ProfileDataConverter.APP_DRAWER_PHYSICAL_VAL_IS_NOT_FAVORITE));
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_028_convertPhysicalDataToLogicalTest_invalidValue() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                createAppDrawerPhysicalValue(TEST_PACKAGE_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN));
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_029_convertPhysicalDataToLogicalTest_throwJSONException() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.APP_DRAWER_PHYSICAL_KEY,
                createAppDrawerPhysicalValue(TEST_PACKAGE_NAME_UNKNOWN, null));
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    /*****************************
     * AudioSettings mapping (AS)
     */
    @Test
    public void REF_29591_UT_030_convertPhysicalDataToLogicalTest_AS_balanceAndFade()
            throws Exception {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS,
                createAudioSettings(ProfileDataConverter.PHYSICAL_KEY_BALANCE,
                        ProfileDataConverter.PHYSICAL_KEY_FADE));
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(ProfileDataConverter.LOGICAL_KEY_BALANCE,
                        ProfileDataConverter.LOGICAL_KEY_FADE));

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_031_convertPhysicalDataToLogicalTest_AS_invalidBalance()
            throws Exception {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS, createAudioSettings(
                        TEST_VALUE_NAME_UNKNOWN, ProfileDataConverter.PHYSICAL_KEY_FADE));
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(null, ProfileDataConverter.LOGICAL_KEY_FADE));

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_032_convertPhysicalDataToLogicalTest_AS_invalidFade()
            throws Exception {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS,createAudioSettings(
                        ProfileDataConverter.PHYSICAL_KEY_BALANCE, TEST_VALUE_NAME_UNKNOWN));
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                ProfileDataConverter.LOGICAL_KEY_BALANCE_FADE,
                createAudioSettings(ProfileDataConverter.LOGICAL_KEY_BALANCE, null));

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_033_convertPhysicalDataToLogicalTest_AS_throwJSONException() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.PHYSICAL_KEY_AUDIO_SETTINGS, TEST_VALUE_NAME_UNKNOWN);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    /*****************************
     * auto on comfort mapping (AOS)
     */
    @Test
    public void REF_29591_UT_034_convertPhysicalDataToLogicalTest_AOS_secondOption() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY,
                AUTO_ON_COMFORT_PHYSICAL_TEST_VALUE);
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                AUTO_ON_COMFORT_TEST_KEY_NO_REMOTE, AUTO_ON_COMFORT_LOGICAL_TEST_VALUE);
        when(mFeatureSetAdapterMock.getAutoOnDriverComfortStatus()).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_SECOND_OPTION);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_035_convertPhysicalDataToLogicalTest_AOS_secondOption_invalidValue() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY,
                TEST_VALUE_NAME_UNKNOWN);
        when(mFeatureSetAdapterMock.getAutoOnDriverComfortStatus()).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_SECOND_OPTION);

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_036_convertPhysicalDataToLogicalTest_AOS_thirdOption() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY,
                AUTO_ON_COMFORT_PHYSICAL_TEST_VALUE);
        Map<String, String> expectedLogicalMap = createProfileDataMap(
                AUTO_ON_COMFORT_TEST_KEY_REMOTE, AUTO_ON_COMFORT_LOGICAL_TEST_VALUE);
        when(mFeatureSetAdapterMock.getAutoOnDriverComfortStatus()).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_THIRD_OPTION);

        assertEquals(expectedLogicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_037_convertPhysicalDataToLogicalTest_AOS_thirdOption_invalidValue() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY,
                TEST_VALUE_NAME_UNKNOWN);
        when(mFeatureSetAdapterMock.getAutoOnDriverComfortStatus()).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_THIRD_OPTION);

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_038_convertPhysicalDataToLogicalTest_AOS_invalidOption() {
        Map<String, String> physicalMap = createProfileDataMap(
                ProfileDataConverter.AUTO_ON_DRIVER_COMFORT_PHYSICAL_KEY,
                AUTO_ON_COMFORT_PHYSICAL_TEST_VALUE);
        when(mFeatureSetAdapterMock.getAutoOnDriverComfortStatus()).thenReturn(
                FeatureSetAdapter.AUTO_ON_DRIVER_COMFORT_INVALID);

        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_039_resolveGenDependentKeysTest_gen4() {
        Map<String, String> logicalMap = createProfileDataMap(gen5_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        Map<String, String> physicalMap = createProfileDataMap(gen5_PHYSICAL_TEST_KEY,
                SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);

        mProfileDataConverter.resolveGenDependentKeys(EGeneration.GEN4);
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
        assertEquals(EMPTY_TEST_MAP,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_040_resolveGenDependentKeysTest_gen5() {
        Map<String, String> logicalMap = createProfileDataMap(gen5_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        Map<String, String> physicalMap = createProfileDataMap(gen5_PHYSICAL_TEST_KEY,
                SIMPLE_MAPPING_PHYSICAL_TEST_VALUE);

        mProfileDataConverter.resolveGenDependentKeys(EGeneration.GEN5);
        assertEquals(physicalMap,
                mProfileDataConverter.convertLogicalDataToPhysical(logicalMap));
        assertEquals(logicalMap,
                mProfileDataConverter.convertPhysicalDataToLogical(physicalMap));
    }

    @Test
    public void REF_29591_UT_041_convertStringMapToTypedMapTest() {
        Map<String, String> stringMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);

        Map<String,CpaPropertyValue<?>> typedMap =
                mProfileDataConverter.convertStringMapToTypedMap(stringMap);
        Map<String, String> resMap = typedMap.entrySet().stream().collect(
                Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getValue().toString()));

        assertEquals(resMap, stringMap);
    }

    @Test
    public void REF_29591_UT_042_convertTypedMapToStringMapTest() {
        Map<String, String> stringMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);

        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE, ProfileDataConverter.DEFAULT_KEY_TYPE);
        Map<String,CpaPropertyValue<?>> typedMap = new HashMap<>();
        typedMap.put(SIMPLE_MAPPING_LOGICAL_TEST_KEY, cpaPropertyValue);

        assertEquals(stringMap, mProfileDataConverter.convertTypedMapToStringMap(typedMap));
    }

    @Test
    public void REF_29591_UT_043_convertTypedMapToJsonObjectTest() {
        Map<String, String> stringMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        JSONObject jsonObjestOfStringMap = new JSONObject(stringMap);

        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE, ProfileDataConverter.DEFAULT_KEY_TYPE);
        Map<String,CpaPropertyValue<?>> typedMap = new HashMap<>();
        typedMap.put(SIMPLE_MAPPING_LOGICAL_TEST_KEY, cpaPropertyValue);

        assertEquals(jsonObjestOfStringMap.toString(),
                mProfileDataConverter.convertTypedMapToJsonObject(typedMap).toString());
    }

    @Test
    public void REF_29591_UT_044_convertTypedMapToJsonObjectTest_throwJSONException()
            throws Exception {
        CpaPropertyValue<String> cpaPropertyValue = new CpaPropertyValue<>(
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE, ProfileDataConverter.DEFAULT_KEY_TYPE);
        Map<String,CpaPropertyValue<?>> typedMap = new HashMap<>();
        typedMap.put(SIMPLE_MAPPING_LOGICAL_TEST_KEY, cpaPropertyValue);

        whenNew(JSONObject.class).withAnyArguments().thenReturn(mJSONObjectMock);
        doThrow(JSONException.class).when(mJSONObjectMock).put(anyString(), anyString());

        assertEquals(mJSONObjectMock, mProfileDataConverter.convertTypedMapToJsonObject(typedMap));
    }

    @Test
    public void REF_29591_UT_045_convertStringMapToJsonObjectTest() {
        Map<String, String> stringMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        JSONObject jsonObjestOfStringMap = new JSONObject(stringMap);

        assertEquals(jsonObjestOfStringMap.toString(),
                mProfileDataConverter.convertStringMapToJsonObject(stringMap).toString());
    }

    @Test
    public void REF_29591_UT_046_convertJsonObjectToStringMapTest() {
        Map<String, String> stringMap = createProfileDataMap(SIMPLE_MAPPING_LOGICAL_TEST_KEY,
                SIMPLE_MAPPING_LOGICAL_TEST_VALUE);
        JSONObject obj = new JSONObject(stringMap);

        assertEquals(stringMap, mProfileDataConverter.convertJsonObjectToStringMap(obj));
    }
}
