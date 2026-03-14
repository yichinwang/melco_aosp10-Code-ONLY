/**
 * @author Reshma C R
 * @version 1.0
 * @brief Used to test the class which  performs all DB functionality.
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.Application;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfoDbHandler;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;

/*
 *@brief   This class is for JUNIT testcases of  UserDb.
 */
@RunWith(RobolectricTestRunner.class)
public class UserDbTest {

    /**
     * Instance of context
     */
    private Context context;

    /**
     * Instance of SQLiteDatabase
     */
    @InjectMocks
    private SQLiteDatabase db;

    /**
     * Instance of UserDb
     */
    private UserDb mUserDb;

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sInstance";


    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setup() {
        Application application = RuntimeEnvironment.application;
        context = application.getApplicationContext();
        mUserDb = UserDb.getInstance(context);
        db = SQLiteDatabase.create(null);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() {
        mUserDb.closeDb();
        resetSingleton(DeviceInfoDbHandler.class, CONST_SINGLETON_INSTANCE_NAME);
    }

    /**
     * @brief test case for oncreate
     */
    @Test
    public void test_onCreate() {
        mUserDb.onCreate(db);
    }

    /**
     * @brief test case for onUpgrade
     */
    @Test
    public void test_onUpgrade() {
        mUserDb.onUpgrade(db, 1, 1);
    }

    /**
     * @brief test case for getInstance
     */
    @Test
    public void test_getInstance() {

        UserDb.getInstance(context);
    }

    /**
     * @brief test case for insertDeviceName
     */
    @Test
    public void test_insertDeviceName() {
        mUserDb.insertDeviceName("devicename");
    }

    /**
     * @brief Method to reset Singleton instance
     * @param className:  The SingleTon class name
     * @param fieldName: SingleTon field name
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
}