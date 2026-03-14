/**
 * @file      RecentDbHandlerTest.java
 * @brief     Test class for RecentDbHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static junit.framework.Assert.assertNotNull;

/**
 * @brief This class used for testing the methods in RecentDbHandler class.
 */
@RunWith(RobolectricTestRunner.class)
public class RecentDbHandlerTest {

    /**
     *  Instance of RecentDbHandler
     */
    @Mock
    private RecentDbHandler mRecentDbHandler;
    /**
     * Instance of Context class.
     */
    @Mock
    public Context mContext;

    /**
     * Instance of SQLiteDatabase
     */
    private SQLiteDatabase mSQLiteDatabase;

    /**
     * Instance of ContentValues
     */
    private ContentValues mContentValues;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() {

        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mRecentDbHandler = new RecentDbHandler(mContext);
        mContentValues = new ContentValues();
    }

    /**
     * @brief Test case for test onCreate().
     */
    @Test
    public void test_onCreate() {
        mRecentDbHandler.onCreate(mSQLiteDatabase);
    }

    /**
     * @brief test case for test createRecentTable()
     */
    @Test
    public void test_createRecentTable() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mRecentDbHandler.getClass()
                .getDeclaredMethod("createRecentTable", SQLiteDatabase.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentDbHandler, mSQLiteDatabase);
    }

    /**
     * @brief test case for test onUpgrade().
     */
    @Test
    public void test_onUpgrade() {

        mRecentDbHandler.onUpgrade(mSQLiteDatabase, 1, 2);
    }

    /**
     * @brief test case for test deleteRecentData().
     */
    @Test
    public void test_deleteRecentData() {
        mRecentDbHandler.deleteRecentData("deviceId");
    }

    /**
     * @brief test case for test insertRecentData().
     */
    @Test
    public void test_insertRecentData() {

        mRecentDbHandler.insertRecentData(mContentValues);
    }

    /**
     * @brief test case for test getRecentGroupByType().
     */
    @Test
    public void test_getRecentGroupByType() {
        assertNotNull(mRecentDbHandler.getRecentGroupByType("deviceId",1));
    }
    /**
     * @brief test case for test OnCreate() with parameter null.
     */
    @Test
    public void test_onCreate_parameterNull() throws Exception {
        mRecentDbHandler.onCreate(null);
    }

    /**
     * @brief test case for test onUpgrade() with sqLiteDatabase null.
     */
    @Test
    public void test_onUpgrade_sqLiteDatabaseNull() throws Exception {
        mRecentDbHandler.onUpgrade(null, 0, 0);
    }

    /**
     * @brief test case for test InsertRecentData().
     */
    @Test
    public void test_insertRecentData_parameterNull() throws Exception {
        mRecentDbHandler.insertRecentData(null);
    }
    /**
     * @brief test case for test GetRecentGroupByData().
     */
    @Test
    public void test_getRecentGroupByData() throws Exception {
        Cursor result = mRecentDbHandler.getRecentGroupByData("deviceId");
        Assert.assertNotEquals(null, result);
    }
}
