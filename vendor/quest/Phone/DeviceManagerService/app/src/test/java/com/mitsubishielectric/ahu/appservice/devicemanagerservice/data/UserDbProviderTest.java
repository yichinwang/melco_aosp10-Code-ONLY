/**
 * @author Reshma C R
 * @version 1.0
 * @brief Used to test the class which shares the DB to other applications via content provider.
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/*
 *@brief   This class is for JUNIT testcases of  UserDbProvider.
 */
@RunWith(RobolectricTestRunner.class)
public class UserDbProviderTest {

    /**
     * Instance of UserDbProvider
     */
    @InjectMocks
    private UserDbProvider userDbProvider;

    /**
     * Instance of UserDb
     */
    @Mock
    private UserDb userDb;

    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case for onCreate()
     */
    @Test
    public void test_onCreate() {
        userDbProvider.onCreate();
    }

    /**
     * @brief test case for query()
     */
    @Test
    public void test_query() {

        Uri uri = Uri.parse("content://com.mitsubishielectric.ahu.phoneservice.data.UserDbProvider/devicedetails");
        String[] projection = {};
        String selection = " ";
        String[] selectionArgs = {};
        String sortOrder = " ";

        Field field1= null;
        try {
            field1 = userDbProvider.getClass().getDeclaredField("mUserDb");
            field1.setAccessible(true);
            field1.set(userDbProvider,userDb);
        } catch (NoSuchFieldException |IllegalAccessException e) {
            e.printStackTrace();
        }

        Mockito.when(userDb.getWritableDatabase()).thenReturn(Mockito.mock(SQLiteDatabase.class));
        userDbProvider.query(uri, projection, selection, selectionArgs, sortOrder);
    }

    /**
     * @brief test case for getType()
     */
    @Test
    public void test_getType() {
        Uri uri = Uri.parse("content://com.mitsubishielectric.ahu.phoneservice.data.UserDbProvider/devicedetails");
        userDbProvider.getType(uri);
    }

    /**
     * @brief test case for insert()
     */
    @Test
    public void test_insert() {
        Uri uri = Uri.parse("content://com.mitsubishielectric.ahu.phoneservice.data.UserDbProvider/devicedetails");
        assertEquals(null, userDbProvider.insert(uri, null));
    }

    /**
     * @brief test case for delete()
     */
    @Test
    public void test_delete() {
        Uri uri = Uri.parse("content://com.mitsubishielectric.ahu.phoneservice.data.UserDbProvider/devicedetails");
        assertEquals(0, userDbProvider.delete(uri, null, null));
    }

    /**
     * @brief test case for update()
     */
    @Test
    public void test_update() {
        Uri uri = Uri.parse("content://com.mitsubishielectric.ahu.phoneservice.data.UserDbProvider/devicedetails");
        assertEquals(0, userDbProvider.update(uri, null, null, null));
    }
}