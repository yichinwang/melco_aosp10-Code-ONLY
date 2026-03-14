/**
 * @file        CallDbHandlerTest.java
 * @brief       Test class for CallDbHandler
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief  This class used for testing the methods in CallDbHandler class.
 */
public class CallDbHandlerTest {

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility sLogerInstance;

    /**
     * Instance of the Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of the CallDbHandler
     */
    @InjectMocks
    CallDbHandler mCallDbHandler;

    /**
     * Instance of the SQLiteDatabase
     */
    @Mock
    SQLiteDatabase mDataBase;

    private static final String QUERY_GET_TOTAL_CALL_COUNT = "SELECT * FROM %s";

    /**
     * @brief Method that run before @Test method
     */

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mCallDbHandler = CallDbHandler.getInstance(mContext);

    }

    /**
     * @brief Testcase for the GetInstance method
     */
    @Test
    public void test_getInstance() throws Exception {

        CallDbHandler result = CallDbHandler.getInstance(null);
        Assert.assertNotNull(null, result);
    }

    /**
     * @brief Testcase for the OnCreate method
     */
    @Test
    public void test_onCreate() throws Exception {
        mCallDbHandler.onCreate(mDataBase);
    }

    /**
     * @brief Testcase for the AddCallCount method
     */
    @Test
    public void test_addCallCount() throws Exception {

        mCallDbHandler= Mockito.spy(mCallDbHandler);
        doReturn(mDataBase).when(mCallDbHandler).getWritableDatabase();
        mCallDbHandler.addCallCount(0);
    }

    /**
     * @brief Testcase for the GetCallCount method
     */
    @Test
    public void test_getCallCount() throws Exception {
        mCallDbHandler = Mockito.spy(mCallDbHandler);
        doReturn(mDataBase).when(mCallDbHandler).getWritableDatabase();
        Cursor cursor = mock(Cursor.class);
        String query = String.format(QUERY_GET_TOTAL_CALL_COUNT,
                PhoneServiceConstants.TABLE_NAME_CALL_COUNT);
        when(mDataBase.rawQuery(query, null)).thenReturn(cursor);

        int result = mCallDbHandler.getCallCount();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Testcase for the OnUpgrade method
     */
    @Test
    public void test_onUpgrade() throws Exception {
        mCallDbHandler.onUpgrade(null, 0, 0);
    }
}