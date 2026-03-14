/**
 * @file        PhoneDbHandlerTest.java
 * @brief       This class used to test PhoneDbHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.app.Application;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneDbHandler;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;

/**
 * @brief This class used to test PhoneDbHandler class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PhoneDbHandlerTest {

    /**
     * PhoneDbHandler instance
     */
    @Mock
    private PhoneDbHandler mPhoneDbHandler;

    /**
     * Mock object for SQLiteDatabase
     */
    @InjectMocks
    private SQLiteDatabase mDatabase;

    /**
     * @brief This method will run to
     * initialise the member variables berfore running test
     */
    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.application;
        mPhoneDbHandler
                = PhoneDbHandler.getInstance(application.getApplicationContext());
        mDatabase = SQLiteDatabase.create(null);
    }

    /**
     * @brief method to close PhoneDbHandler
     */
    @After
    public void tearDown() throws Exception {
        mPhoneDbHandler.close();
    }

    /**
     * @brief test case for onCreate Method
     */
    @Test
    public void test_onCreate() {
        mPhoneDbHandler.onCreate(mDatabase);
    }

    /**
     * @brief test case for onConfigure Method
     */
    @Test
    public void test_onConfigure() {
        mPhoneDbHandler.onConfigure(mDatabase);
    }

    /**
     * @brief test case for onUpgrade Method
     */
    @Test
    public void test_onUpgrade() {
        mPhoneDbHandler.onUpgrade(mDatabase, 1, 2);
    }

    /**
     * @brief test case for closeDb Method
     */
    @Test
    public void closeDb() {
        mPhoneDbHandler.closeDb();
    }

    /**
     * @brief test case for addPhoneBookCount Method
     */
    @Test
    public void test_addPhoneBookCount() {
        mPhoneDbHandler.addPhoneBookCount(0,"ABC", 1);
    }

    /**
     * @brief test case for getMaxPhoneId Method
     */
    @Test
    public void test_getMaxPhoneId() {
        mPhoneDbHandler.addPhoneBookCount(1,"1", 1);
        mPhoneDbHandler.addPhoneBookCount(2, "2", 2);
        mPhoneDbHandler.addPhoneBookCount(3, "3", 3);
        assertEquals(3,mPhoneDbHandler.getMaxPhoneId());

    }

    /**
     * @brief test case for getPhoneBookCountFromDb Method
     */
   @Test
    public void test_getPhoneBookCountFromDb() {
       assertNotNull(mPhoneDbHandler.getPhoneBookCountFromDb());
    }

    /**
     * @brief test case for deletePhoneData Method
     */
    @Test
    public void test_deletePhoneData() {
        mPhoneDbHandler.deletePhoneData("1");
    }

}
