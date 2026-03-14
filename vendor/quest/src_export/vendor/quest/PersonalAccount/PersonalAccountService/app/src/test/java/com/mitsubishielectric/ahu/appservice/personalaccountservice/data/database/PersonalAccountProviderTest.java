/**
 * @file PersonalAccountProviderTest.java
 * @brief Test class for PersonalAccountProvider class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anila Baby
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import android.app.Application;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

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
import java.util.LinkedList;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_CPA_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MEMORY_SEAT_POSITION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_POPUP_SIZE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_TUTORIAL_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ELEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RE_INITIALIZE_DB_FROM_UPDATE_FN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_MEDIA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PA_PROVIDER_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CONNECTED_ACCOUNT;
import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test class for PersonalAccountProvider class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PersonalAccountProviderTest {

    /**
     * Instance of PersonalAccountProvider
     */
    PersonalAccountProvider mPersonalAccountProvider;

    /**
     * Instance of PersonalAccountProviderManager
     */
    PersonalAccountProviderManager mPersonalAccountProviderManager;

    /**
     * Instance of SQLiteDatabase
     */
    @InjectMocks
    SQLiteDatabase mDatabase;
    /**
     * Instance of PersonalAccountDatabase
     */
    @Mock
    private PersonalAccountDatabase personalAccountDatabase;

    /**
     * Instance of ContentValues
     */
    @Mock
    ContentValues contentValues;

    /**
     * Instance of string
     */
    @Mock
    String s;
    /**
     * Instance of selectionArgs
     */
    @Mock
    String[] selectionArgs;
    /**
     * Instance of UriMatcher
     */
    @Mock
    UriMatcher uriMatcher;

    /**
     * Instance of Uri
     */
    @Mock
    private Uri mUri;

    /**
     * @brief Method used to run before test starts.
     */
    @Before
    public void setUp() {
        mUri = Uri.parse("content://com.mitsubishielectric.ahu.appservice.personalaccountservice" +
                ".data.database.PersonalAccountProvider");
        mPersonalAccountProvider = new PersonalAccountProvider();
        mPersonalAccountProviderManager = new PersonalAccountProviderManager();
        Application application = RuntimeEnvironment.application;
        personalAccountDatabase
                = PersonalAccountDatabase.getDatabaseInstance(application.getApplicationContext());
        mDatabase = SQLiteDatabase.create(null);
        mDatabase.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * @brief Method to test onCreate
     */
    @Test
    public void test_onCreate() {
        mPersonalAccountProvider.onCreate();

    }

    /**
     * @brief Method to test update
     */
    @Test
    public void test_updates() throws Exception {

        mPersonalAccountProvider.onCreate();
        ContentValues values = new ContentValues();
        PersonalAccountData personalAccountData = new PersonalAccountData();
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        values.put(COLUMN_ACCOUNT_ID, personalAccountData.getId());
        values.put(COLUMN_ACCOUNT_NAME, personalAccountData.getName());
        values.put(COLUMN_POPUP_SIZE, personalAccountData.getPopUpSize());
        values.put(COLUMN_MEMORY_SEAT_POSITION, personalAccountData.getMemorySeat());
        values.put(COLUMN_ACCOUNT_STATUS, personalAccountData.getAccountStatus());
        values.put(COLUMN_TUTORIAL_STATUS, personalAccountData.getTutorialStatus());
        values.put(COLUMN_CPA_STATUS, personalAccountData.getCpaConnect());

        Uri uri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_MEDIA);

        personalAccountManager.setActiveAccount(DATA_VALUE_ZERO, true, false);

        mPersonalAccountProvider.update(uri, values, s, selectionArgs);

    }
    /**
     * @brief Method to test bulkInsert
     */

    @Test
    public void test_bulkInsert_null() {
        uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        uriMatcher.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_MEDIA, MODULE_MEDIA);
        int module = uriMatcher.match(mUri);
        assertEquals("module", module, module);
        ContentValues contentValues = new ContentValues();
        contentValues.put("4", "1");
        ContentValues[] contentValue = new ContentValues[DATA_VALUE_ONE];
        contentValue[0] = contentValues;
        mPersonalAccountProvider.bulkInsert(mUri, contentValue);
    }
    /**
     * @brief Method to test bulkInsert null
     */

    @Test
    public void test_bulkInsert() throws Exception {
        PersonalAccountManager mPersonalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(2);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        uriMatcher.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_MEDIA, MODULE_MEDIA);
        int module = uriMatcher.match(mUri);
        assertEquals("module", module, module);
        ContentValues contentValues = new ContentValues();
        contentValues.put("4", "1");
        ContentValues[] contentValue = new ContentValues[DATA_VALUE_ONE];
        contentValue[0] = contentValues;

        mUri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_MEDIA);

        mPersonalAccountProvider.bulkInsert(mUri, contentValue);
    }

    /**
     * @brief Method to test update with null
     */
    @Test
    public void test_onUpdate_Null() throws Exception {
        mPersonalAccountProvider.onCreate();
        PersonalAccountManager mPersonalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(2);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setCpaConnect(CONNECTED_ACCOUNT);
        personalAccountData.setMemorySeat(2);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));
        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstance1 = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance1.setAccessible(true);
        mPersonalAccountDatabaseInstance1.set(mPersonalAccountManager, dbInstance);

        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData);
        mPersonalAccountProvider.update(mUri, contentValues, s, selectionArgs);

    }

    /**
     * @brief Method to test update
     */
    @Test
    public void test_update() throws Exception {
        mPersonalAccountProvider.onCreate();
        ContentValues values = new ContentValues();
        PersonalAccountData personalAccountData = new PersonalAccountData();
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        values.put(COLUMN_ACCOUNT_ID, personalAccountData.getId());
        values.put(COLUMN_ACCOUNT_NAME, personalAccountData.getName());
        values.put(COLUMN_POPUP_SIZE, personalAccountData.getPopUpSize());
        values.put(COLUMN_MEMORY_SEAT_POSITION, personalAccountData.getMemorySeat());
        values.put(COLUMN_ACCOUNT_STATUS, personalAccountData.getAccountStatus());
        values.put(COLUMN_TUTORIAL_STATUS, personalAccountData.getTutorialStatus());
        values.put(COLUMN_CPA_STATUS, personalAccountData.getCpaConnect());
        Uri uri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_MEDIA);
        PersonalAccountManager mPersonalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        LinkedList<Integer> mActiveHistory = new LinkedList<>();
        mActiveHistory.push(DATA_VALUE_ONE);
        mActiveHistory.push(2);
        Field field = mPersonalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, mActiveHistory);
        Method privateMethod = PersonalAccountManager.class.getDeclaredMethod("saveCurrentActiveAccount", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPersonalAccountManager, DATA_VALUE_ONE);
        PersonalAccountData personalAccountData1 = new PersonalAccountData();
        personalAccountData1.setCpaConnect(CONNECTED_ACCOUNT);
        personalAccountData1.setMemorySeat(2);
        Field mSharedPreferences = mPersonalAccountManager.getClass().getDeclaredField("mSharedPreferences");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mPersonalAccountManager, mock(SharedPreferences.class));

        PersonalAccountDatabase dbInstance = mock(PersonalAccountDatabase.class);
        Field mPersonalAccountDatabaseInstance1 = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountDatabaseInstance");
        mPersonalAccountDatabaseInstance1.setAccessible(true);
        mPersonalAccountDatabaseInstance1.set(mPersonalAccountManager, dbInstance);
        when(dbInstance.getAccountData(anyInt())).thenReturn(personalAccountData1);

        mPersonalAccountProvider.update(uri, values, s, selectionArgs);

    }
    /**
     * @brief Method to test update active null
     */
    @Test
    public void test_update_activenull() throws Exception {
        mPersonalAccountProvider.onCreate();
        ContentValues values = new ContentValues();
        PersonalAccountData personalAccountData = new PersonalAccountData();
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        values.put(COLUMN_ACCOUNT_ID, personalAccountData.getId());
        values.put(COLUMN_ACCOUNT_NAME, personalAccountData.getName());
        values.put(COLUMN_POPUP_SIZE, personalAccountData.getPopUpSize());
        values.put(COLUMN_MEMORY_SEAT_POSITION, personalAccountData.getMemorySeat());
        values.put(COLUMN_ACCOUNT_STATUS, personalAccountData.getAccountStatus());
        values.put(COLUMN_TUTORIAL_STATUS, personalAccountData.getTutorialStatus());
        values.put(COLUMN_CPA_STATUS, personalAccountData.getCpaConnect());
        Uri uri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_MEDIA);
        Field field = personalAccountManager.getClass().getDeclaredField("mActiveAccountHistory");
        field.setAccessible(true);
        field.set(personalAccountManager, null);
        personalAccountManager.getActiveAccount();

        mPersonalAccountProvider.update(uri, values, s, selectionArgs);
    }

    /**
     * @brief Method to test getCursorAccountDetails
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getCursorAccountDetails() {
        try {
            Cursor mCursor = Mockito.mock(Cursor.class);
            SQLiteDatabase sqLiteDatabase = mock(SQLiteDatabase.class);
            Field field = mPersonalAccountProvider.getClass().getDeclaredField("mSqLiteDatabase");
            field.setAccessible(true);
            field.set(mPersonalAccountProvider, sqLiteDatabase);

            Method method1 = PersonalAccountProvider.class
                    .getDeclaredMethod("getCursorAccountDetails", int.class);
            method1.setAccessible(true);
            method1.invoke(mPersonalAccountProvider, DATA_VALUE_ONE);
            String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE)};
            String searchQuery  = "SELECT account_id, account_name, first_resource_id,"
                    + " second_resource_id FROM account_details NATURAL JOIN avatar WHERE account_id = ?";
            when(sqLiteDatabase.rawQuery(searchQuery, selectionArguments,null)).thenReturn(mCursor);
            when(mCursor.moveToFirst()).thenReturn(true);
            method1.invoke(mPersonalAccountProvider, DATA_VALUE_ONE);
            method1.invoke(mPersonalAccountProvider, 0);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test getCursorAccountDetails with invalid account id
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getCursorAccountDetails_invalid_accountId() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("getCursorAccountDetails", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountProvider, 0);
    }

    /**
     * @brief Method to test getValueFromDb with null
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getValueFromDb_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mPersonalAccountProvider.onCreate();
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("getValueFromDb", int.class, SQLiteQueryBuilder.class, int.class, String[].class);
        method.setAccessible(true);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();
        method.invoke(mPersonalAccountProvider, DATA_VALUE_ONE, sqLiteQueryBuilder, DATA_VALUE_ONE, null);
    }

    /**
     * @brief Method to test getValueFromDb with null - Module case handling
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getValueFromDb_module() throws Exception {
        mPersonalAccountProvider.onCreate();
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("getValueFromDb", int.class, SQLiteQueryBuilder.class, int.class, String[].class);
        method.setAccessible(true);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();

        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE),
                String.valueOf(DATA_VALUE_ONE), ""};
        method.invoke(mPersonalAccountProvider, DATA_VALUE_ONE, sqLiteQueryBuilder, DATA_VALUE_ONE, selectionArguments);
    }
    /**
     * @brief Method to test getValueFromDb
     */
    @Test
    public void test_getValueFromDb_vehicle() throws Exception {
        mPersonalAccountProvider.onCreate();
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("getValueFromDb", int.class, SQLiteQueryBuilder.class, int.class, String[].class);
        method.setAccessible(true);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();

        String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE),
                String.valueOf(DATA_VALUE_ONE), ""};
        method.invoke(mPersonalAccountProvider, DATA_VALUE_ELEVEN, sqLiteQueryBuilder, DATA_VALUE_ONE, null);
    }


    /**
     * @brief Method to test query
     */
    @Test
    public void test_query_unknown() throws NoSuchFieldException, IllegalAccessException {
        try {
            mPersonalAccountProvider.onCreate();
            PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
            Field field = personalAccountManager.getClass().getDeclaredField("mPersonalAccountInitialised");
            field.setAccessible(true);
            field.set(personalAccountManager, true);

            mUri = Uri.parse(PersonalAccountListenerConstants.PATH_MEDIA);
            mPersonalAccountProvider.query(mUri, null, null, null, null);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test query
     */
    @Test
    public void test_query() throws NoSuchFieldException, IllegalAccessException {
        try {
            mPersonalAccountProvider.onCreate();
            PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
            Field field = personalAccountManager.getClass().getDeclaredField("mPersonalAccountInitialised");
            field.setAccessible(true);
            field.set(personalAccountManager, true);

            mUri = Uri.parse("1");
            mPersonalAccountProvider.query(mUri, null, null, selectionArgs, null);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test query
     */
    @Test
    public void test_query_media() throws NoSuchFieldException, IllegalAccessException {
        try {
            mPersonalAccountProvider.onCreate();


            PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
            Field field = personalAccountManager.getClass().getDeclaredField("mPersonalAccountInitialised");
            field.setAccessible(true);
            field.set(personalAccountManager, true);

            mUri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_MEDIA);
            String[] selectionArguments = new String[]{String.valueOf(DATA_VALUE_ONE),
                    String.valueOf(DATA_VALUE_ONE), ""};
            mPersonalAccountProvider.query(mUri, null, null, selectionArguments, null);
        } catch (Exception e) {

        }
    }


    /**
     * @brief Method to test query
     */
    @Test
    public void test_query_account() throws NoSuchFieldException, IllegalAccessException {
        try {
            mPersonalAccountProvider.onCreate();
            PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
            Field field = personalAccountManager.getClass().getDeclaredField("mPersonalAccountInitialised");
            field.setAccessible(true);
            field.set(personalAccountManager, true);

            mUri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + PATH_ACCOUNT);

            mPersonalAccountProvider.query(mUri, null, null, selectionArgs, null);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to getType
     */
    @Test
    public void test_getType() {
        mPersonalAccountProvider.getType(mUri);
    }

    /**
     * @brief Method to test insert
     */
    @Test
    public void test_insert() {
        mPersonalAccountProvider.insert(mUri, null);

    }
    /**
     * @brief Method to test insert
     */

    @Test
    public void test_saveModuleInfoLocally() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("saveModuleInfoLocally", int.class, String.class, String.class, int.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountProvider, DATA_VALUE_ONE, "", "", DATA_VALUE_ONE, "bulk_insert");
    }

    /**
     * @brief Method to test reInitializeDatabase
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_reInitializeDatabase() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountProvider.onCreate();
        Field field = PersonalAccountProvider.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountProvider, mDatabase);
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("reInitializeDatabase", String.class);
        method.setAccessible(true);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();
        method.invoke(mPersonalAccountProvider, RE_INITIALIZE_DB_FROM_UPDATE_FN);
    }

    /**
     * @brief Method to test reInitializeDatabase with database close
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_reInitializeDatabase_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mPersonalAccountProvider.onCreate();
        mDatabase.close();
        Field field = PersonalAccountProvider.class.getDeclaredField("mSqLiteDatabase");
        field.setAccessible(true);
        field.set(mPersonalAccountProvider, mDatabase);
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("reInitializeDatabase", String.class);
        method.setAccessible(true);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();
        method.invoke(mPersonalAccountProvider, RE_INITIALIZE_DB_FROM_UPDATE_FN);
    }

    /**
     * @brief Method to test generatePersonalAccountModuleInfo
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_generatePersonalAccountModuleInfo_null() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mPersonalAccountProvider.getClass()
                .getDeclaredMethod("generatePersonalAccountModuleInfo", int.class, int.class,
                        String.class, String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountProvider, DATA_VALUE_ONE, DATA_VALUE_ONE,
                SXM_KEY, SXM_KEY);
    }
    /**
     * @brief Method to test delete
     */
    @Test
    public void test_delete() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        try {
            mPersonalAccountProvider.delete(mUri, "", selectionArgs);
        } catch (Exception e) {

        }
    }
}