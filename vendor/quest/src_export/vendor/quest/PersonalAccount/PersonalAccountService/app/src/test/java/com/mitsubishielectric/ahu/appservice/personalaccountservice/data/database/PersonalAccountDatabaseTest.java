/**
 * @file PersonalAccountDatabaseTest.java
 * @brief Test class for PersonalAccountDatabase.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.CursorIndexOutOfBoundsException;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountVehicleConfigManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_CPA_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MODULE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_TUTORIAL_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIFTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_NINE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_EVENT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_LANG_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_CLOUD_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.TUTORIAL_COMPLETED;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_AVATAR_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_AVATAR_TYPE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MEMORY_SEAT_POSITION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DB_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DETAILS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_AVATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TEXT_ICONS;

/**
 * @brief Class used to test PersonalAccountDatabase.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PersonalAccountDatabaseTest {

    /**
     * Instance of PersonalAccountDatabase
     */
    private PersonalAccountDatabase mPersonalAccountDatabaseObj;

    /**
     * Instance of PersonalAccountManager
     */
    @InjectMocks
    PersonalAccountManager personalAccountManager;

    /**
     * Instance of Cursor
     */
    @Mock
    Cursor mcursor;

    /**
     * Instance of SQLiteDatabase
     */
    @Mock
    private SQLiteDatabase mPersonalAccountDatabase;

    /**
     * Instance of PersonalAccountData
     */
    @Mock
    private PersonalAccountData mPersonalAccountData;

    /**
     * Mock object for SQLiteDatabase
     */
    @InjectMocks
    private SQLiteDatabase mDatabase;

    /**
     * Instance of PersonalAccountVehicleConfigManager
     */
    @Mock
    private PersonalAccountVehicleConfigManager mPersonalAccountVehicleConfigManager;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        Application application = RuntimeEnvironment.application;
        mPersonalAccountDatabaseObj
                = PersonalAccountDatabase.getDatabaseInstance(application.getApplicationContext());
        mDatabase = SQLiteDatabase.create(null);
        mDatabase.setForeignKeyConstraintsEnabled(true);
        mPersonalAccountVehicleConfigManager = PersonalAccountVehicleConfigManager.getInstance();
    }

    /**
     * @brief Method to test sSqLiteDatabase()
     */
    public void cursor_null() throws Exception {
        Cursor cursor = mock(Cursor.class);
        String s[] = {"sas"};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        when(sqLiteDatabase.rawQuery("", s)).thenReturn(null);

    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() {
        resetSingleton(PersonalAccountDatabase.class, "sPersonalAccountDatabase");
    }


    /**
     * @param className: The SingleTon class name
     * @param fieldName: SingleTon field name
     * @brief Method to reset Singleton instance
     */
    private void resetSingleton(Class className, String fieldName) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Method to test onCreate() when Database is null.
     */
    @Test(expected = NullPointerException.class)
    public void test_onCreate_Null() {
        mPersonalAccountDatabaseObj.onCreate(null);
    }

    /**
     * @brief Method to test initAccountDetailsTable().
     */
    @Test(expected = InvocationTargetException.class)
    public void test_initAccountDetailsTable() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("initAccountDetailsTable", SQLiteDatabase.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
    }

    /**
     * @brief Method to test onUpgrade().
     */
    @Test(expected = NullPointerException.class)
    public void test_onUpgrade() {
        int oldVer = DATA_VALUE_ONE;
        int newVer = DATA_VALUE_TWO;
        mPersonalAccountDatabaseObj.onUpgrade(mPersonalAccountDatabase, oldVer, newVer);
    }

    /**
     * @brief Method to test addAccount().
     */
    @Test
    public void test_addAccount() {
        PersonalAccountData mPersonalAccountData = new PersonalAccountData();
        mPersonalAccountData.setId(DATA_VALUE_ONE);
        mPersonalAccountData.setName("Name");
        mPersonalAccountData.setPopUpSize(DATA_VALUE_FIFTEEN);

        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAvatarData.setSecondResourceId("");

        mPersonalAccountData.setAvatarData(personalAvatarData);
        mPersonalAccountData.setMemorySeat(DATA_VALUE_ZERO);
        mPersonalAccountData.setSelected(DATA_VALUE_ONE);
        mPersonalAccountDatabaseObj.addAccount(mPersonalAccountData);
    }

    /**
     * @brief Method to test add account with null
     */
    @Test
    public void test_addAccount_null() {
        mPersonalAccountDatabaseObj.addAccount(null);
    }

    /**
     * @brief Method to test createAccountForVehicleModel().
     */
    @Test
    public void test_createAccountForVehicleModel() {

        try {
            mPersonalAccountDatabaseObj.createAccountForVehicleModel(DATA_VALUE_TWO, new ArrayList<>());
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Method to test createAccountForVehicleModel().
     */
    @Test
    public void test_createAccountForVehicleModel_Success() throws Exception {
        try {
            List<String> mAccountOrder = new ArrayList<>();
            when(PersonalAccountVehicleConfigManager.getInstance()).thenReturn(mPersonalAccountVehicleConfigManager);
            when(PersonalAccountManager.getAccountManagerInstance()
                    .getMemorySeatAvailability(DATA_VALUE_THREE)).thenReturn(true);
            mPersonalAccountDatabaseObj.createAccountForVehicleModel(DATA_VALUE_THREE, mAccountOrder);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Method to test getAvailableMemorySeatCount().
     */
    @Test
    public void test_getAvailableMemorySeatCount() {
        mPersonalAccountDatabaseObj.getAvailableMemorySeatCount();
    }

    /**
     * @brief Method to test accountCount().
     */
    @Test
    public void test_accountCount_fail() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        int status = DB_FAILURE;
        mPersonalAccountDatabaseObj.accountCount();
    }

    /**
     * @brief Method to test getAccountData() success.
     */
    @Test
    public void test_getAccountData_Success() throws NoSuchFieldException,
            IllegalAccessException {
        try {
            Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
            field.setAccessible(true);
            field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
            mPersonalAccountDatabaseObj.getAccountData(DATA_VALUE_ONE);
        } catch (Exception e) {
            throw new RuntimeException();
        }

    }

    /**
     * @brief Method to test getAccountData() failure.
     */
    @Test
    public void test_getAccountData_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAccountData(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test processPersonalAccountModuleInfo
     */
    @Test
    public void test_processPersonalAccountModuleInfo() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true).thenReturn(false);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("processPersonalAccountModuleInfo", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
        mCursor = null;
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }

    @Test
    public void test_addAllCategoryData() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true).thenReturn(false);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("addAllCategoryData", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
        mCursor = null;
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }


    /**
     * @brief Method to test processPersonalAccountModuleInfo fail
     */
    @Test
    public void test_processPersonalAccountModuleInfo_fail() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = null;
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("processPersonalAccountModuleInfo", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }

    /**
     * @brief Method to test setAccountDataForPersonalAccountModuleInfo
     */
    @Test
    public void test_setAccountDataForPersonalAccountModuleInfo() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("favorite_order");
        personalAccountModuleInfo.setSettingValue("{\"favorite0\":2,\"favorite1\":-1,\"favorite2\":-1}");
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAccountDataForPersonalAccountModuleInfo",
                        Cursor.class, PersonalAccountModuleInfo.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, personalAccountModuleInfo);
    }

    /**
     * @brief Method to test setAccountDataForPersonalAccountModuleInfo null
     */
    @Test
    public void test_setAccountDataForPersonalAccountModuleInfo_null() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setModuleId(DATA_VALUE_ONE);
        personalAccountModuleInfo.setSettingKey("favorite_order");
        personalAccountModuleInfo.setSettingValue("{\"favorite0\":2,\"favorite1\":-1,\"favorite2\":-1}");
        Cursor mCursor = null;
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAccountDataForPersonalAccountModuleInfo",
                        Cursor.class, PersonalAccountModuleInfo.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, personalAccountModuleInfo);
    }


    /**
     * @brief Method to test getAccountData() failure.
     */
    @Test
    public void test_getAccountDataByMemorySeat() throws NoSuchFieldException,
            IllegalAccessException {
        Cursor cursor = mock(Cursor.class);
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        mPersonalAccountDatabaseObj.getAccountDataByMemorySeat(DATA_VALUE_ONE);
        String QUERY_GET_MEMORY_SEAT = "SELECT * FROM "
                + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_MEMORY_SEAT_POSITION + " = ?";
        when(sqLiteDatabase.rawQuery(QUERY_GET_MEMORY_SEAT, selectionArguments)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
        Field fields = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        fields.setAccessible(true);
        fields.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAccountDataByMemorySeat(DATA_VALUE_ONE);
    }


    /**
     * @brief Method to test deleteAccount() success.
     */
    @Test
    public void test_deleteAccount_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.deleteAccount(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test copyCurrentAccountDataToNewAccount
     */
    @Test
    public void test_copyCurrentAccountDataToNewAccount() {
        mPersonalAccountDatabaseObj.copyCurrentAccountDataToNewAccount(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }


    /**
     * @brief Method to test getAccountLanguage
     */
    @Test
    public void test_getAccountLanguage() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("getAccountLanguage", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, DATA_VALUE_ONE);
    }


    /**
     * @brief Method to test deleteLangSettings
     */
    @Test
    public void test_deleteLangSettings() {
        mPersonalAccountDatabaseObj.deleteLangSettings();
    }

    /**
     * @brief Method to test deleteAvatarTable
     */
    @Test
    public void test_deleteAvatarTable() {
        mPersonalAccountDatabaseObj.deleteAvatarTable();
    }

    /**
     * @brief Method to test isPersonalAccountDatabaseOpen
     */
    @Test
    public void test_isOpenDatabase() {
        mPersonalAccountDatabaseObj.isPersonalAccountDatabaseOpen();
    }

    /**
     * @brief Method to test closeDatabase
     */
    @Test
    public void test_closeDatabase() {
        mPersonalAccountDatabaseObj.closeDatabase();
    }

    /**
     * @brief Method to test getSqLiteDatabase
     */
    @Test
    public void test_getSqLiteDatabase() {
        mPersonalAccountDatabaseObj.getSqLiteDatabase();
    }

    /**
     * @brief Method to test getAvatarTableSize
     */
    @Test
    public void test_getAvatarTableSize() {
        mPersonalAccountDatabaseObj.getAvatarTableSize();
    }

    /**
     * @brief Method to test getCurrentMaxAccountId
     */
    @Test
    public void test_getCurrentAccountMax() {
        mPersonalAccountDatabaseObj.getCurrentMaxAccountId();
    }

    /**
     * @brief Method to test getAccountDataValueForEngineeringMode
     */
    @Test
    public void test_getAccountDataValueForEngineeringMode() {
        mPersonalAccountDatabaseObj.getAccountDataValueForEngineeringMode("12", "23");
    }

    /**
     * @brief Method to test deleteAccount() failure.
     */
    @Test
    public void test_deleteAccount_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.deleteAccount(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test setAccountName() success.
     */
    @Test
    public void test_setAccountName_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountName(DATA_VALUE_TWO, "Driver2");
    }

    /**
     * @brief Method to test setAccountName() failure with same account name.
     */
    @Test
    public void test_setAccountName_FailureWithSameAccount() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountName(DATA_VALUE_TWO, "Driver1");
    }

    /**
     * @brief Method to test setAccountName() failure.
     */
    @Test
    public void test_setAccountName_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountName(DATA_VALUE_TWO, "Driver2");
    }

    /**
     * @brief Method to test deleteProfileIcon
     */
    @Test
    public void test_deleteProfileIcon() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("deleteProfileIcon", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setAccountMemorySeat() success.
     */
    @Test
    public void test_setAccountMemorySeat_Success() throws NoSuchFieldException,
            IllegalAccessException {

        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test setAccountMemorySeat() failure with invalid seat.
     */
    @Test
    public void test_setAccountMemorySeat_FailureWithInvalidSeat() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test setAccountMemorySeat() failure with invalid account.
     */
    @Test
    public void test_setAccountMemorySeat_FailureInvalidAccount() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test deleteSiriusXmKey
     */
    @Test
    public void test_deleteSiriusXmKey() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("deleteSiriusXmKey", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, DATA_VALUE_ONE);
    }


    /**
     * @brief Method to test setPopupSize() success.
     */
    @Test
    public void test_setPopupSize_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setPopupSize(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test setPopupSize() failure.
     */
    @Test
    public void test_setPopupSize_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setPopupSize(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test setAccountAvatar() success.
     */
    @Test
    public void test_setAccountAvatar_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountAvatar(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test setAccountAvatar() failure.
     */
    @Test
    public void test_setAccountAvatar_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountAvatar(DATA_VALUE_ONE, DATA_VALUE_TWO);
    }

    /**
     * @brief Method to test getAccountAvatarData_fail.
     */
    @Test
    public void test_getAccountAvatarData_fail() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAccountAvatarData(DATA_VALUE_ZERO);
    }


    /**
     * @brief Method to test getAccountAvatar() success.
     */
    @Test
    public void test_getAccountAvatar_Success() throws Exception {
        Cursor cursor = mock(Cursor.class);
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_TWO)};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        mPersonalAccountDatabase = null;
        Field field1 = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field1.setAccessible(true);
        mPersonalAccountDatabaseObj.getAvailableAvatar();
        field1.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        String QUERY_TO_GET_AVAILABLE_AVATAR = "SELECT * FROM " + TABLE_NAME_AVATAR
                + " WHERE " + COLUMN_AVATAR_ID + " NOT IN (SELECT " + COLUMN_AVATAR_ID + " FROM "
                + TABLE_NAME_ACCOUNT_DETAILS + ") OR " + COLUMN_AVATAR_TYPE + " = ?";
        when(sqLiteDatabase.rawQuery(QUERY_TO_GET_AVAILABLE_AVATAR, selectionArguments)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
       mPersonalAccountDatabaseObj.getAvailableAvatar();
    }

    /**
     * @brief Method to test getAccountAvatar() failure.
     */
    @Test
    public void test_getAccountAvatar_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAvailableAvatar();
    }

    /**
     * @brief Method to test getAvailableAvatar() success.
     */
    @Test
    public void test_getAvailableAvatar_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAvailableAvatar();
    }

    /**
     * @brief Method to test getAvailableAvatar() failure.
     */
    @Test
    public void test_getAvailableAvatar_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAvailableAvatar();
    }

    /**
     * @brief Method to test getMemorySeat() success.
     */
    @Test(expected = CursorIndexOutOfBoundsException.class)
    public void test_getMemorySeat_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getMemorySeat(DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test getMemorySeat() failure.
     */
    @Test(expected = CursorIndexOutOfBoundsException.class)
    public void test_getMemorySeat_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getMemorySeat(DATA_VALUE_THREE);
    }

    /**
     * @brief Method to test getAllAccounts() success.
     */
    @Test
    public void test_getAllAccounts_Success() throws NoSuchFieldException,
            IllegalAccessException {
        try {
            Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
            field.setAccessible(true);
            field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
            mPersonalAccountDatabaseObj.getAllAccounts();
        } catch (Exception e) {
            throw new RuntimeException();
        }

    }

    /**
     * @brief Method to test getAllAvatarCategory() success.
     */
    @Test
    public void test_getAllAvatarCategory() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAllAvatarCategory(false, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAllAvatarCategory() success.
     */
    @Test
    public void test_getAllAvatarsByCategory() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAllAvatarsByCategory("Sports");
    }

    /**
     * @brief Method to test getAllAvatarsByCategoryByTextIcons()
     */
    @Test
    public void test_getAllAvatarsByCategoryByTextIcons() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAllAvatarsByCategory(TEXT_ICONS);
    }

    /**
     * @brief Method to test getAllAccounts() success.
     */
    @Test
    public void test_getAllAccountsByAccountStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAllAccountsByAccountStatus(DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test getAllAccounts() failure.
     */
    @Test
    public void test_getAllAccounts_Failure() throws NoSuchFieldException,
            IllegalAccessException {
        try {
            Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
            field.setAccessible(true);
            field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
            mPersonalAccountDatabaseObj.getAllAccounts();
        } catch (Exception e) {
            throw new RuntimeException();
        }

    }

    /**
     * @brief Method to test getSettingsDataValuesForEngineeringMode
     */
    @Test
    public void test_getSettingsDataValuesForEngineeringMode() throws NoSuchFieldException,
            IllegalAccessException {
        Cursor cursor = mock(Cursor.class);
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        Field field1 = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field1.setAccessible(true);

        field1.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        String searchQuery = PersonalAccountServiceConstants.QUERY_FOR_ALL_DATA
                + TABLE_NAME_ACCOUNT_DATA;
        when(sqLiteDatabase.rawQuery(searchQuery, null)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(false);
        when(cursor.isAfterLast()).thenReturn(false).thenReturn(true);

        mPersonalAccountDatabaseObj.getSettingsDataValuesForEngineeringMode();
    }


    /**
     * @brief Method to test getOtherModulesSettingsDataValuesForDealerMode
     */
    @Test
    public void test_getOtherModulesSettingsDataValuesForDealerMode() throws NoSuchFieldException,
            IllegalAccessException {
        Cursor cursor = mock(Cursor.class);
           String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE),String.valueOf(DATA_VALUE_ONE),
                   String.valueOf(DATA_VALUE_ONE),String.valueOf(DATA_VALUE_NINE)};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        Field field1 = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field1.setAccessible(true);

        field1.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);

        String QUERY_TO_GET_MODULE_VALUES = "SELECT * FROM " + TABLE_NAME_ACCOUNT_DATA
                + " WHERE " + PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID + "=? AND " + COLUMN_MODULE_ID + "=? OR "
                + PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID + "=? AND " + COLUMN_MODULE_ID + "=?";
        when(sqLiteDatabase.rawQuery(QUERY_TO_GET_MODULE_VALUES, selectionArguments)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
        when(cursor.isAfterLast()).thenReturn(false).thenReturn(true);

        mPersonalAccountDatabaseObj.getOtherModulesSettingsDataValuesForDealerMode(DATA_VALUE_ONE);

    }

    /**
     * @brief Method to test insertUpdateSettingsDataValueToDb
     */
    @Test
    public void test_insertUpdateSettingsDataValueToDb() throws NoSuchFieldException,
            IllegalAccessException {
        String dataKey = "favorite_order";
        String dataValue = "{\"favorite0\":0,\"favorite1\":1,\"favorite2\":1003}";
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.insertUpdateSettingsDataValueToDb(DATA_VALUE_ONE,
                DATA_VALUE_ONE, dataKey, dataValue);
    }
    /**
     * @brief Method to test insertUpdateSettingsDataValueToDb else
     */
    @Test
    public void test_insertUpdateSettingsDataValueToDb_else() throws Exception{
        cursor_null();
        Cursor cursor = mock(Cursor.class);
        String s[] = {"sas"};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field fields = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        fields.setAccessible(true);
        fields.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        when(sqLiteDatabase.rawQuery("", s)).thenReturn(cursor);
        when(cursor.getCount()).thenReturn(DATA_VALUE_ONE);
        String dataKey = "favorite_order";
        String dataValue = "{\"favorite0\":0,\"favorite1\":1,\"favorite2\":1003}";
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.insertUpdateSettingsDataValueToDb(DATA_VALUE_ONE,
                DATA_VALUE_ONE, dataKey, dataValue);
    }
    /**
     * @brief Method to test insertUpdateSettingsDataValueToDb failure
     */
    @Test
    public void test_insertUpdateSettingsDataValueToDb_failure() throws Exception{
        Cursor cursor = mock(Cursor.class);
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)   ,String.valueOf(DATA_VALUE_ONE), "favorite_order"};
        String SELECT_ACCOUNT_DATA = "account_id=? AND module_id=? AND data_key=?";
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field fields = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        fields.setAccessible(true);
        fields.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
              when(sqLiteDatabase.query(TABLE_NAME_ACCOUNT_DATA,null,SELECT_ACCOUNT_DATA,selectionArguments,null,null,null,null)).thenReturn(cursor);
        when(cursor.getCount()).thenReturn(DATA_VALUE_ONE);
        String dataKey = "favorite_order";
        String dataValue = "{\"favorite0\":0,\"favorite1\":1,\"favorite2\":1003}";
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.insertUpdateSettingsDataValueToDb(DATA_VALUE_ONE,
                DATA_VALUE_ONE, dataKey, dataValue);
    }
    /**
     * @brief Method to test insertSettingsDataValueToDb
     */
    @Test
    public void test_insertSettingsDataValueToDb() {
        ContentValues contentValues = new ContentValues();
        contentValues.put("123", DATA_VALUE_ONE);
        mPersonalAccountDatabaseObj.insertSettingsDataValueToDb(contentValues);
    }

    /**
     * @brief Method to test insertAccountDataValueToDb
     */
    @Test
    public void test_insertAccountDataValueToDb() {
        ContentValues contentValues = new ContentValues();
        contentValues.put("123", DATA_VALUE_ONE);
        mPersonalAccountDatabaseObj.insertAccountDataValueToDb(contentValues);
    }

    /**
     * @brief Method to test clearSettingsDataFromDb
     */
    @Test
    public void test_clearSettingsDataFromDb() {
        mPersonalAccountDatabaseObj.clearSettingsDataFromDb();
    }

    /**
     * @brief Method to test clearAccountDataFromDbForVehicleModule
     */
    @Test
    public void test_clearAccountDataFromDbForVehicleModule() {
        mPersonalAccountDatabaseObj.clearAccountDataFromDbForVehicleModule();
    }

    /**
     * @brief Method to test getSiriusXmProfile
     */
    @Test
    public void test_getSiriusXmProfile() throws Exception{
        mPersonalAccountDatabaseObj.getSiriusXmProfile(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAccountName
     */
    @Test
    public void test_getAccountName() {
        mPersonalAccountDatabaseObj.getAccountName(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAllAccountDataListByAccountId
     */
    @Test
    public void test_getAllAccountDataListByAccountId() {
        mPersonalAccountDatabaseObj.getAllAccountDataListByAccountId(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAllAccountDataListByAccountId
     */

    @Test
    public void test_getAllAccountDataListByAccountId_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getAllAccountDataListByAccountId(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAllAccountsId
     */
    @Test
    public void test_getAllAccountsId_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getAllAccountsId();
    }

    /**
     * @brief Method to test getAllSecondPartyAppDataListByAccountId
     */
    @Test
    public void test_getAllSecondPartyAppDataListByAccountId_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getAllSecondPartyAppDataListByAccountId(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getModuleDataListByAccountId
     */
    @Test
    public void test_getModuleDataListByAccountId_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getModuleDataListByAccountId(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getCurrentMaxAccountId
     */
    @Test
    public void test_getCurrentMaxAccountId_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getCurrentMaxAccountId();
    }

    /**
     * @brief Method to test getMemorySeat
     */
    @Test
    public void test_getMemorySeat_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getMemorySeat(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test accountCount
     */
    @Test
    public void test_accountCount_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.accountCount();
    }

    /**
     * @brief Method to test getAvailableMemorySeatCount
     */
    @Test
    public void test_getAvailableMemorySeatCount_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getAvailableMemorySeatCount();
    }

    /**
     * @brief Method to test getModuleDataListByAccountId
     */
    @Test
    public void test_getModuleDataListByAccountId() {
        mPersonalAccountDatabaseObj.getModuleDataListByAccountId(DATA_VALUE_ONE);
    }


    /**
     * @brief Method to test clearAccountVehicleDataFromDb
     */
    @Test
    public void test_clearAccountVehicleDataFromDb() {
        mPersonalAccountDatabaseObj.clearAccountVehicleDataFromDb();
    }

    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefault() {
        mPersonalAccountDatabaseObj.restoreVehicleModuleSettingsToDefault(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test restoreVehicleModuleSettingsToDefault fail
     */
    @Test
    public void test_restoreVehicleModuleSettingsToDefault_fail() {
        mPersonalAccountDatabaseObj.restoreVehicleModuleSettingsToDefault(INVALID_LANG_ID);
    }

    /**
     * @brief Method to test writeAvatarDataToTable
     */
    @Test
    public void test_writeAvatarDataToTable() {
        List<PersonalAvatarData> avatarDataList = new ArrayList<>();
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("graphics_pa_avatar_1");
        personalAvatarData.setSecondResourceId("");
        avatarDataList.add(personalAvatarData);
        mPersonalAccountDatabaseObj.writeAvatarDataToTable(avatarDataList, mContext);
    }

    /**
     * @brief Method to test initAccountDetailsTable() success.
     */
    @Test(expected = InvocationTargetException.class)
    public void test_initAccountDetailsTable_Success() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("initAccountDetailsTable", SQLiteDatabase.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
    }

    /**
     * @brief Method to test initAccountDetailsTable() failure.
     */
    @Test(expected = InvocationTargetException.class)
    public void test_initAccountDetailsTable_Failure() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("initAccountDetailsTable", SQLiteDatabase.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
    }

    /**
     * @brief Method to test initWlAccountDetailsToDb().
     */
    @Test(expected = InvocationTargetException.class)
    public void test_initWlAccountDetailsToDb() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        String QUERY_INSERT_ACCOUNT_TABLE
                = "INSERT INTO " + TABLE_NAME_ACCOUNT_DETAILS + "(account_id, account_name, avatar_id,"
                + " popup_size, memory_seat_position, account_status,"
                + " tutorial_status, cpa_status) VALUES ( ?, ?, ?, ?, ?, ?, ? ,?)";
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        SQLiteStatement statement = mock(SQLiteStatement.class);
        when(sqLiteDatabase.compileStatement(QUERY_INSERT_ACCOUNT_TABLE)).thenReturn(statement);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("initWlAccountDetailsToDb", SQLiteDatabase.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, sqLiteDatabase);

    }

    /**
     * @brief Method to test setAccountData() success.
     */
    @Test
    public void test_setAccountData_else() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        // PersonalAvatarData personalAvatarData = mock(PersonalAvatarData.class);
        when(mPersonalAccountDatabaseObj.getAccountAvatarData(DATA_VALUE_TWO)).thenReturn(null);
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAccountData", Cursor.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, mPersonalAccountData);
    }


    /**
     * @brief Method to test updateAccountDatabase() success.
     */
    @Test
    public void test_updateAccountDatabase_Success() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("updateAccountDatabase", String.class, int.class,
                        int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, "account_id", DATA_VALUE_ONE, DATA_VALUE_ONE, false);
    }

    /**
     * @brief Method to test setAccountData() failure.
     */
    @Test
    public void test_setAccountData_Failure() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAccountData", Cursor.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, mPersonalAccountData);
    }

    /**
     * @brief Method to test setAccountData() success.
     */
    @Test
    public void test_setAccountData_Success() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAccountData", Cursor.class, PersonalAccountData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, mPersonalAccountData);
    }

    /**
     * @brief Method to test setAvatarData() success.
     */
    @Test
    public void test_setAvatarData_success() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
        personalAvatarData.setFirstResourceId("img_avatar_1");
        personalAvatarData.setSecondResourceId("");
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAvatarData", Cursor.class, PersonalAvatarData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor, personalAvatarData);
    }

    /**
     * @brief Method to test setAvatarData() failed.
     */
    @Test
    public void test_setAvatarData_failed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("setAvatarData", Cursor.class, PersonalAvatarData.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, null, null);
    }

    /**
     * @brief Method to test addDataToAccountList success.
     */
    @Test
    public void test_addDataToAccountList_success() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true).thenReturn(false);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("addDataToAccountList", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }

    /**
     * @brief Method to test addDataToAccountList success.
     */
    @Test
    public void test_addDataToAccountList_failed() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = null;
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("addDataToAccountList", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }

    /**
     * @brief Method to test getAllAccountsId
     */
    @Test
    public void test_getAllAccountsId() {
        Cursor mCursor = Mockito.mock(Cursor.class);
        Method method = null;
        try {
            method = mPersonalAccountDatabaseObj.getClass()
                    .getDeclaredMethod("processPersonalAccountModuleInfo", Cursor.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountDatabaseObj, mCursor);
            mPersonalAccountDatabaseObj.getAllAccountsId();
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Method to test setTutorialStatus().
     */
    @Test
    public void test_setTutorialStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setTutorialStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setTutorialRemoveStatus().
     */
    @Test
    public void test_setTutorialRemoveStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setTutorialRemoveStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test setCpaStatus().
     */
    @Test
    public void test_setCpaStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setCpaStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test etCpaRemoveStatus().
     */
    @Test
    public void test_setCpaRemoveStatus() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setCpaRemoveStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test deleteSettingsForAllProfiles().
     */
    @Test
    public void test_deleteSettingsForAllProfiles() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.deleteSettingsForAllProfiles(SXM_KEY);
    }

    /**
     * @brief Method to test getPersonalAccountDataByMemorySeat().
     */
    @Test
    public void test_getPersonalAccountDataByMemorySeat() throws Exception{
        Cursor cursor = mock(Cursor.class);
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        mPersonalAccountDatabase = null;
        Field field1 = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        String QUERY_GET_ACCOUNT_DATA_BY_MEMORY_SEAT = "SELECT * FROM "
                + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_MEMORY_SEAT_POSITION + " = ?";

        when(sqLiteDatabase.rawQuery(QUERY_GET_ACCOUNT_DATA_BY_MEMORY_SEAT, selectionArguments)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
        mPersonalAccountDatabaseObj.getPersonalAccountDataByMemorySeat(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getPersonalAccountDataByMemorySeat().
     */
    @Test
    public void test_getAllSecondPartyAppDataListByAccountId() throws NoSuchFieldException,
            IllegalAccessException {
        mPersonalAccountDatabase = null;
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.getAllSecondPartyAppDataListByAccountId(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test memorySeatAllocationAfterProxiPush .
     */
    @Test
    public void test_memorySeatAllocationAfterProxiPush() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("memorySeatAllocationAfterProxiPush", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test allocateMemorySeatToProfiles().
     */
    @Test
    public void test_allocateMemorySeatToProfiles() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        try {
            List<String> mAccountOrder = new ArrayList<>();
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(DATA_VALUE_ONE);
            personalAccountData.setName("Driver");
            personalAccountData.setMemorySeat(DATA_VALUE_THREE);
            personalAccountData.setAccountStatus(DATA_VALUE_ONE);

            Method method = mPersonalAccountDatabaseObj.getClass()
                    .getDeclaredMethod("allocateMemorySeatToProfiles", List.class);
            method.setAccessible(true);
            method.invoke(mPersonalAccountDatabaseObj, mAccountOrder);
        } catch (Exception e) {
            throw new RuntimeException();
        }

    }


    /**
     * @brief Method to test copyCurrentCloudDataToNewAccount().
     */
    @Test
    public void test_copyCurrentCloudDataToNewAccount() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountDatabaseObj.copyCurrentCloudDataToNewAccount(DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test allocateMemorySeatAccountIdToPreference().
     */
    @Test
    public void test_allocateMemorySeatAccountIdToPreference() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("allocateMemorySeatAccountIdToPreference", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, DATA_VALUE_ZERO, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test onUpgrade().
     */
    @Test(expected = NullPointerException.class)
    public void test_onUpgrades() {
        int oldVer = DATA_VALUE_ZERO;
        int newVer = DATA_VALUE_TWO;
        mPersonalAccountDatabaseObj.onUpgrade(mPersonalAccountDatabase, oldVer, newVer);
    }

    /**
     * @brief Method to test setAccountName().
     */
    @Test
    public void test_setAccountNameOne() throws NoSuchFieldException,
            IllegalAccessException {
        String newName = "jhgg";
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_ACCOUNT_NAME, newName);
        contentValues.put(COLUMN_ACCOUNT_STATUS, DATA_VALUE_ONE);
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        when(sqLiteDatabase.update(TABLE_NAME_ACCOUNT_DETAILS, contentValues,
                COLUMN_ACCOUNT_ID + " = " + DATA_VALUE_TWO, null)).thenReturn(DATA_VALUE_ONE);
        Field fields = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        fields.setAccessible(true);
        fields.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        mPersonalAccountDatabaseObj.setAccountName(DATA_VALUE_TWO, "Driver1");
    }

    /**
     * @brief Method to test alterTableOldVersionOne().
     */
    @Test
    public void test_alterTableOldVersionOnee() throws Exception {

        String QUERY_TO_ALTER_ACCOUNT_TUTORIAL = "ALTER TABLE "
                + TABLE_NAME_ACCOUNT_DETAILS + " ADD COLUMN "
                + COLUMN_TUTORIAL_STATUS + " INTEGER DEFAULT(" + TUTORIAL_COMPLETED + ")";

        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("alterTableOldVersionOne", SQLiteDatabase.class);
        method.setAccessible(true);

        doThrow(SQLException.class).when(sqLiteDatabase).execSQL(QUERY_TO_ALTER_ACCOUNT_TUTORIAL);

        method.invoke(mPersonalAccountDatabaseObj, sqLiteDatabase);
    }

    @Test
    public void test_alterTableOldVersionOne() throws Exception {

        String QUERY_TO_ALTER_ACCOUNT_TUTORIAL = "ALTER TABLE "
                + TABLE_NAME_ACCOUNT_DETAILS + " ADD COLUMN "
                + COLUMN_TUTORIAL_STATUS + " INTEGER DEFAULT(" + TUTORIAL_COMPLETED + ")";

        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("alterTableOldVersionOne", SQLiteDatabase.class);
        method.setAccessible(true);

        doThrow(SQLException.class).when(sqLiteDatabase).execSQL(QUERY_TO_ALTER_ACCOUNT_TUTORIAL);

        method.invoke(mPersonalAccountDatabaseObj, sqLiteDatabase);
    }

    @Test
    public void test_alterTableOldVersionOnes() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {

        String QUERY_TO_ALTER_ACCOUNT_CPA = "ALTER TABLE "
                + TABLE_NAME_ACCOUNT_DETAILS + " ADD COLUMN "
                + COLUMN_CPA_STATUS + " INTEGER DEFAULT(" + INVALID_EVENT_STATUS + ")";

        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("alterTableOldVersionOne", SQLiteDatabase.class);
        method.setAccessible(true);

        doThrow(SQLException.class).when(sqLiteDatabase).execSQL(QUERY_TO_ALTER_ACCOUNT_CPA);

        method.invoke(mPersonalAccountDatabaseObj, sqLiteDatabase);
    }

    @Test
    public void test_alterTableOldVersionCloud() throws Exception {
        String CREATE_TABLE = "CREATE TABLE ";
        String INTEGER_WITH_COMA = " INTEGER,";
        String VARCHAR_WITH_COMA = " VARCHAR,";
        String CREATE_CLOUD_ACCOUNT_DATA_TABLE =
                CREATE_TABLE + TABLE_NAME_CLOUD_ACCOUNT_DATA + "("
                        + COLUMN_ACCOUNT_ID + INTEGER_WITH_COMA
                        + COLUMN_MODULE_ID + INTEGER_WITH_COMA
                        + COLUMN_DATA_KEY + VARCHAR_WITH_COMA
                        + COLUMN_DATA_VALUE + VARCHAR_WITH_COMA
                        + "FOREIGN KEY ( " + COLUMN_ACCOUNT_ID + " ) REFERENCES "
                        + TABLE_NAME_ACCOUNT_DETAILS + " ( " + COLUMN_ACCOUNT_ID + " ),"
                        + "PRIMARY KEY (" + COLUMN_ACCOUNT_ID + "," + COLUMN_MODULE_ID + ","
                        + COLUMN_DATA_KEY + "))";

        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("alterTableOldVersionOne", SQLiteDatabase.class);
        method.setAccessible(true);

        doThrow(SQLException.class).when(sqLiteDatabase).execSQL(CREATE_CLOUD_ACCOUNT_DATA_TABLE);

        method.invoke(mPersonalAccountDatabaseObj, sqLiteDatabase);
    }

    /**
     * @brief Method to test addAllAvatarDataByCategory().
     */
    @Test
    public void test_addAllAvatarDataByCategory() throws IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        Cursor mCursor = Mockito.mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true);
        Method method = mPersonalAccountDatabaseObj.getClass()
                .getDeclaredMethod("addAllAvatarDataByCategory", Cursor.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountDatabaseObj, mCursor);
    }

    /**
     * @brief Method to test getPersonalAccountDataByMemorySeat().
     */
    @Test
    public void test_getPersonalAccountDataByMemorySeat_else() throws Exception {
        Cursor mCursor = Mockito.mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true);
        mPersonalAccountDatabaseObj.getPersonalAccountDataByMemorySeat(DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test getAccountName().
     */
    @Test
    public void test_getAccountName_else() throws Exception {
        cursor_null();
        mPersonalAccountDatabaseObj.getAccountName(DATA_VALUE_ONE);
    }
    /**
     * @brief Method to test getAccountName() else .
     */
    @Test
    public void testgetSiriusXmProfile_else() throws Exception {
        Cursor cursor = mock(Cursor.class);
        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)   ,String.valueOf(MODULE_RADIO), PersonalAccountServiceConstants.SXM_KEY};
        SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
        Field field = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountDatabaseObj, sqLiteDatabase);
        Field field1 = mPersonalAccountDatabaseObj.getClass().getDeclaredField("sPersonalAccountDatabase");
        field1.setAccessible(true);
        field1.set(mPersonalAccountDatabaseObj, mPersonalAccountDatabase);
        String QUERY_TO_GET_SIRIUS_XM_PROFILE = "SELECT " + COLUMN_DATA_VALUE + " FROM "
                + TABLE_NAME_ACCOUNT_DATA + " WHERE " + PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID + "  = ? AND " + COLUMN_MODULE_ID
                + " = ? AND " + COLUMN_DATA_KEY + " = ?";

        when(sqLiteDatabase.rawQuery(QUERY_TO_GET_SIRIUS_XM_PROFILE, selectionArguments)).thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
        mPersonalAccountDatabaseObj.getSiriusXmProfile(DATA_VALUE_ONE);
    }
}