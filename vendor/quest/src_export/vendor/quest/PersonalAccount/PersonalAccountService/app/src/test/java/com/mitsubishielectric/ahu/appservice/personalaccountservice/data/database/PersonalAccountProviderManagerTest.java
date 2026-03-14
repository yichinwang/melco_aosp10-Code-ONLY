/**
 * @file PersonalAccountModuleInfoTest.java
 * @brief test case for PersonalAccountModuleInfo.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudData.CLOUD_DOWNLOAD_SYNC_TYPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_COUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.LANGUAGE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_ANTI_THEFT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_APP_DRAWER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_CAMERA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_COMPASS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_DEAL_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_ENG_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_LAUNCHER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MENU_BAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_PHONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_SECOND_PARTY_APP;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_STATUS_BAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_SW_UPDATE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_VEHICLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.BULK_INSERT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FOR_DEALER_MODE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER_UPDATE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Junit Test class for PersonalAccountProviderManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountProviderManager.class, PersonalAccountManager.class, LogUtility.class})
public class PersonalAccountProviderManagerTest {
    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of SQLiteDatabase
     */
    @Mock
    SQLiteDatabase mDatabase;

    /**
     * Instance of PersonalAccountProviderManager
     */
    @InjectMocks
    PersonalAccountProviderManager personalAccountProviderManager;

    /**
     * Instance of PersonalAccountProviderManager
     */
    @Mock
    PersonalAccountProviderManager personalAccountProviderManagedr;

    /**
     * Instance of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager personalAccountManager;


    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(personalAccountManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

    }

    /**
     * @brief Method to test getInfoMap
     */
    @Test
    public void testgetInfoMap() throws Exception {
        personalAccountProviderManager.getInfoMap();
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testgetInstance() throws Exception {
        personalAccountProviderManager = PersonalAccountProviderManager.getInstance();
        Assert.assertNotNull(personalAccountProviderManager);
    }

    /**
     * @brief Method to test getModuleInfo
     */
    @Test
    public void testgetModuleInfo() throws Exception {
        personalAccountProviderManager = new PersonalAccountProviderManager();
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)};
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        when(personalAccountProviderManager.getInfoMap().get(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE)).
                thenReturn(personalAccountModuleInfo);
        personalAccountProviderManager.getModuleInfo(selectionArguments, 1, 1);
    }

    /**
     * @brief Method to test getModuleInfo null
     */
    @Test
    public void testgetModuleInfonull() throws Exception {
        String[] selectionArguments = new String[]{};
        personalAccountProviderManager.getModuleInfo(null, 1, 11);
    }

    /**
     * @brief Method to test getModuleInfo
     */
    @Test
    public void testgetModuleInfonull1() throws Exception {
        String[] selectionArguments = new String[]{};
        personalAccountProviderManager.getModuleInfo(null, 1, 1);
    }

    /**
     * @brief Method to test getCloudAccountDataInfo
     */
    @Test
    public void testgetCloudAccountDataInfo() throws Exception {
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)};
        personalAccountProviderManager.getCloudAccountDataInfo(selectionArguments, 1, 11);
    }

    /**
     * @brief Method to test getModuleInfoEventListSettings
     */
    @Test
    public void testgetModuleInfoEventListSettings() throws Exception {
        personalAccountProviderManager.getModuleInfoEventListSettings("", 1, 11);
    }

    /**
     * @brief Method to test updateModuleInfoMap
     */
    @Test
    public void testupdateModuleInfoMap() throws Exception {
        personalAccountProviderManager.updateModuleInfoMap(1);
    }

    /**
     * @brief Method to test updateCloudInfoMap
     */
    @Test
    public void testupdateCloudInfoMap() throws Exception {
        personalAccountProviderManager.updateCloudInfoMap(1);
    }

    /**
     * @brief Method to test getArrayMapSize
     */
    @Test
    public void testgetArrayMapSize() throws Exception {
        personalAccountProviderManager.getArrayMapSize();
    }

    /**
     * @brief Method to test setCloudAccountDataInfo
     */
    @Test
    public void testsetCloudAccountDataInfo() throws Exception {
        personalAccountProviderManager.setCloudAccountDataInfo(null, "");
    }

    /**
     * @brief Method to test setCanUpdate
     */
    @Test
    public void testsetCanUpdate() throws Exception {
        personalAccountProviderManager.setCanUpdate(true);
    }

    /**
     * @brief Method to test updateAllSecondPartyAppModuleSettingsUsingTransactions
     */
    @Test
    public void testupdateAllSecondPartyAppModuleSettingsUsingTransactionsnull() throws Exception {
        Field field = PersonalAccountProviderManager.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, null);
        personalAccountProviderManager.updateAllSecondPartyAppModuleSettingsUsingTransactions(DATA_VALUE_ONE, mContext);
    }

    /**
     * @brief Method to test updateAllSecondPartyAppModuleSettingsUsingTransactions
     */
    @Test
    public void testupdateAllSecondPartyAppModuleSettingsUsingTransactions() throws Exception {
        Field field = PersonalAccountProviderManager.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, mDatabase);

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_THREE);
        personalAccountData.setSelected(DATA_VALUE_ONE);

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        when(personalAccountManager.getActiveAccount())
                .thenReturn(personalAccountData);

        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("driver");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(SXM_KEY);
        cloudMap.put("1", personalAccountModuleInfo);
        when(personalAccountProviderManagedr.getCloudAccountDataInfoMap())
                .thenReturn(cloudMap);

        personalAccountProviderManager.updateAllSecondPartyAppModuleSettingsUsingTransactions(DATA_VALUE_ONE, mContext);
    }

    /**
     * @brief Method to test generatePersonalAccountModuleInfo
     */
    @Test
    public void testgeneratePersonalAccountModuleInfo() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("generatePersonalAccountModuleInfo",
                int.class, int.class, String.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, DATA_VALUE_ONE, DATA_VALUE_ONE, "", "");
    }

    /**
     * @brief Method to test updateCloudDataValues
     */
    @Test
    public void test_updateCloudDataValues() throws Exception {


        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("17");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);

        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = new ArrayMap<>();
        cloudMap.put("1", personalAccountModuleInfo);

        Field mSharedPreferences = personalAccountProviderManager.getClass().getDeclaredField("mCloudAccountDataInfoMap");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(personalAccountProviderManager, cloudMap);

        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("updateCloudDataValues",
                PersonalAccountModuleInfo.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, personalAccountModuleInfo, "");
    }

    /**
     * @brief Method to test setModuleInfo
     */
    @Test
    public void testsetModuleInfo() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        personalAccountProviderManager.setModuleInfo(personalAccountModuleInfo, "", true);
    }

    /**
     * @brief Method to test setModuleInfo else
     */
    @Test
    public void testsetModuleInfo_else() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(0);
        personalAccountModuleInfo.setModuleId(1);
        personalAccountProviderManager.setModuleInfo(personalAccountModuleInfo, "", true);
    }

    /**
     * @brief Method to test setModuleInfo null
     */
    @Test
    public void testsetModuleInfonull() throws Exception {
        personalAccountProviderManager.setModuleInfo(null, "", true);
    }

    /**
     * @brief Method to test canUpdate
     */
    @Test
    public void testcanUpdate() throws Exception {
        personalAccountProviderManager.canUpdate();
    }


    /**
     * @brief Method to test updateAllModuleSettings
     */
    @Test
    public void testuupdateAllModuleSettings() throws Exception {
        ContentResolver resolver = null;
        personalAccountProviderManager.updateAllModuleSettings(resolver, 1);
    }

    /**
     * @brief Method to test updateAllModuleSettingsUsingTransactions
     */
    @Test
    public void testupdateAllModuleSettingsUsingTransactionsnull() throws Exception {
        Field field = PersonalAccountProviderManager.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, null);

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_THREE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
//        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        when(personalAccountManager.getActiveAccount())
                .thenReturn(personalAccountData);

        when(personalAccountManager.getAccountData(anyInt())).thenReturn(personalAccountData);
        personalAccountProviderManager.updateAllModuleSettingsUsingTransactions(1, mContext);
    }

    /**
     * @brief Method to test updateAllModuleSettingsUsingTransactions
     */
    @Test
    public void testupdateAllModuleSettingsUsingTransactions() throws Exception {
        Field field = PersonalAccountProviderManager.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, mDatabase);

        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setPopUpSize(DATA_VALUE_ONE);
        personalAccountData.setName("driver");
        personalAccountData.setId(DATA_VALUE_ONE);
        personalAccountData.setMemorySeat(DATA_VALUE_THREE);
        personalAccountData.setSelected(DATA_VALUE_ONE);
//        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);

        when(personalAccountManager.getActiveAccount())
                .thenReturn(personalAccountData);


        when(personalAccountManager.getAccountData(anyInt())).thenReturn(personalAccountData);
        personalAccountProviderManager.updateAllModuleSettingsUsingTransactions(1, mContext);
    }


    /**
     * @brief Method to test processCommonModuleInfo
     */
    @Test
    public void testprocessCommonModuleInfo() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("processCommonModuleInfo",
                PersonalAccountModuleInfo.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, personalAccountModuleInfo, "");
    }

    /**
     * @brief Method to test processRadioModuleInfo
     */
    @Test
    public void testprocessRadioModuleInfo() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("processRadioModuleInfo",
                PersonalAccountModuleInfo.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, personalAccountModuleInfo, "");
    }

    /**
     * @brief Method to test processMediaModuleInfo
     */
    @Test
    public void testprocessMediaModuleInfo() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("processMediaModuleInfo",
                PersonalAccountModuleInfo.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, personalAccountModuleInfo, "");
    }

    /**
     * @brief Method to test processVehicleModuleInfo
     */
    @Test
    public void testprocessVehicleModuleInfo() throws Exception {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingKey(PersonalAccountSecondPartyAppUtility.SecondPartyAppVehicleCloudKeys.LANGUAGE);
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setAccountId(1);
        personalAccountModuleInfo.setModuleId(1);
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("processVehicleModuleInfo",
                PersonalAccountModuleInfo.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, personalAccountModuleInfo, "");
    }

    /**
     * @brief Method to test isCloudDataRelated
     */
    @Test
    public void testisCloudDataRelated() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("isCloudDataRelated", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, FROM_PROVIDER);
    }

    /**
     * @brief Method to test isCloudDataRelated
     */
    @Test
    public void testisCloudDataRelatedFROM_PROVIDER_UPDATE() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("isCloudDataRelated", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, FROM_PROVIDER_UPDATE);
    }

    /**
     * @brief Method to test isCloudDataRelated
     */
    @Test
    public void testisCloudDataRelatedBULK_INSERT() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("isCloudDataRelated", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, BULK_INSERT);
    }

    /**
     * @brief Method to test isCloudDataRelated FOR_DEALER_MODE
     */
    @Test
    public void testisCloudDataRelatedFOR_DEALER_MODE() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("isCloudDataRelated", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, FOR_DEALER_MODE);
    }

    /**
     * @brief Method to test getModulesSettingsValue
     */
    @Test
    public void testisCloudDataRelatedgetModulesSettingsValueelse() throws Exception {
        personalAccountProviderManager.getModulesSettingsValue(1, "");
    }

    /**
     * @brief Method to test getModulesSettingsValue
     */
    @Test
    public void testisCloudDataRelatedgetModulesSettingsValue() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(CLOUD_DOWNLOAD_SYNC_TYPE_KEY);

        cloudMap.put("1", personalAccountModuleInfo);
        cloudMap.entrySet();

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);
        personalAccountProviderManager.getModulesSettingsValue(1, CLOUD_DOWNLOAD_SYNC_TYPE_KEY);

    }

    /**
     * @brief Method to test saveEventSettingsModuleInfoLocally
     */
    @Test
    public void testissaveEventSettingsModuleInfoLocally() throws Exception {
        personalAccountProviderManager.saveEventSettingsModuleInfoLocally(1, "", "", 1, "");

    }

    /**
     * @brief Method to test convertStringToInt
     */
    @Test
    public void testconvertStringToInt() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("convertStringToInt", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, "", 1);
    }

    /**
     * @brief Method to test getLanguage
     */
    @Test
    public void testgetLanguage() throws Exception {
        personalAccountProviderManager.getLanguage();

    }

    /**
     * @brief Method to test getLanguage
     */
    @Test
    public void testgetLanguagenull() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);

        personalAccountProviderManager.getLanguage();

    }


    /**
     * @brief Method to test getSxmKey
     */
    @Test
    public void testgetSxmKeynull() throws Exception {
        personalAccountProviderManager.getSxmKey();

    }

    /**
     * @brief Method to test getSxmKey
     */
    @Test
    public void testgetSxmKey() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(SXM_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);

        personalAccountProviderManager.getSxmKey();

    }


    /**
     * @brief Method to test removeLastChar
     */
    @Test
    public void testremoveLastChar() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("removeLastChar", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, "");
    }

    /**
     * @brief Method to test clearEventKey
     */
    @Test
    public void testclearEventKeynull() throws Exception {
        personalAccountProviderManager.clearEventKey();
    }

    /**
     * @brief Method to test clearEventKey
     */
    @Test
    public void testclearEventKey() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);

        personalAccountProviderManager.clearEventKey();
    }


    /**
     * @brief Method to test clearSettingsForAllProfiles
     */
    @Test
    public void testclearSettingsForAllProfilesnull() throws Exception {
        personalAccountProviderManager.clearSettingsForAllProfiles("");
    }

    /**
     * @brief Method to test clearSettingsForAllProfiles
     */
    @Test
    public void testclearSettingsForAllProfiles() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);
        personalAccountProviderManager.clearSettingsForAllProfiles(LANGUAGE_KEY);
    }


    /**
     * @brief Method to test clearLanguageSettings
     */
    @Test
    public void testclearLanguageSettings() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = mock(ArrayMap.class);
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);
        personalAccountProviderManager.clearLanguageSettings();
    }

    /**
     * @brief Method to test clearLanguageSettings
     */
    @Test
    public void testclearLanguageSettingsnull() throws Exception {

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, null);
        personalAccountProviderManager.clearLanguageSettings();
    }

    /**
     * @brief Method to test clearCloudAccountData
     */
    @Test
    public void testclearCloudAccountData() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = new ArrayMap<>();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mCloudAccountDataInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);
        personalAccountProviderManager.clearCloudAccountData();
    }


    /**
     * @brief Method to test clearData
     */
    @Test
    public void testclearData() throws Exception {
        ArrayMap<String, PersonalAccountModuleInfo> cloudMap = new ArrayMap<>();
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setSettingValue("1");
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey(LANGUAGE_KEY);
        cloudMap.put("1", personalAccountModuleInfo);

        Field field = PersonalAccountProviderManager.class.getDeclaredField("mModuleInfoMap");
        field.setAccessible(true);
        field.set(personalAccountProviderManager, cloudMap);

        personalAccountProviderManager.clearData();
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathmedia() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_MEDIA);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathphone() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_PHONE);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathacc() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, ACCOUNT_DATA);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathanti() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_ANTI_THEFT);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathcam() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_CAMERA);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathcompass() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_COMPASS);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathdealer() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_DEAL_MODE);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePatheng() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_ENG_MODE);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathradio() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_RADIO);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathsw() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_SW_UPDATE);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathv() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_VEHICLE);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathlaunch() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_LAUNCHER);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathmenu() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_MENU_BAR);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathappdrawer() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_APP_DRAWER);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathstatusbar() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_STATUS_BAR);
    }

    /**
     * @brief Method to test getModulePath
     */
    @Test
    public void testgetModulePathsecond() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, MODULE_SECOND_PARTY_APP);
    }

    /**
     * @brief Method to test getModulePath invalid
     */
    @Test
    public void testgetModulePathnull() throws Exception {
        Method privateMethod = personalAccountProviderManager.getClass().getDeclaredMethod("getModulePath", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(personalAccountProviderManager, INVALID_COUNT);
    }
}
