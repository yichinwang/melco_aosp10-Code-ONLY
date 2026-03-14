/**
 * @file       PtyTableTest.java
 * @brief      This class is for creating table in SQLite  database for pty code.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.test.mock.MockCursor;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SQLiteDatabase.class,
        PtyTable.class, RadioServiceDatabase.class,
       LogUtility.class,
        PtyInfo.class})
@PowerMockListener(AnnotationEnabler.class)
public class PtyTableTest {

    /**
     * Member variable for keeping pty_code
     */
    public static final int CONSTANT_PTY_CODE = 3;

    /**
     * Member variable for keeping table name.
     */
    private static final String TABLE_NAME = "ptyTable";

    /**
     * Member variable for keeping table name.
     */
    private static final String GENRE = "Sports";

    /**
     * Member variable for keeping nafta 8 character pty value.
     */
    private static final String COLUMN_NAFTA_8 = "nafta_8";

    /**
     * Member variable for keeping pty code.
     */
    private static final String COLUMN_PTY_CODE = "ptyCode";

    /**
     * Member variable for keeping the instance of SQLiteDatabase.
     */
    @Mock
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    private PtyTable mPtyTable;

    /**
     * Member variable for keeping the instance of RadioServiceDatabase.
     */
    @Mock
    private RadioServiceDatabase mRadioServiceDatabase;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Setting up instances.
     */
    @Before
    public void setUp() {
        mLogUtility = PowerMockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);MockitoAnnotations.initMocks(this);
        mPtyTable = new PtyTable(mContext);
        PowerMockito.mockStatic(RadioServiceDatabase.class);
        when(RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext)).thenReturn(mRadioServiceDatabase);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);
    }

    /**
     *@brief Method to Create table
     */
    @Test
    public void test_createTable() {
        mPtyTable.createTable(mSqLiteDatabase);
        mRadioServiceDatabase.onCreate(mSqLiteDatabase);
        verify(mRadioServiceDatabase, times(1)).onCreate(mSqLiteDatabase);
    }

    /**
     * @brief Method to dropTable
     */
    @Test
    public void test_dropTable() {
        mPtyTable.dropTable(mSqLiteDatabase);
        mRadioServiceDatabase.closeDb();
        verify(mRadioServiceDatabase, times(1)).closeDb();
    }

    /**
     * @brief Method to getPtyInfo
     */
    @Test
    public void test_getPtyInfoCursorWithoutValues() {
        Cursor cursor = mock(MockCursor.class);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);
        String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                + COLUMN_PTY_CODE + "=" + CONSTANT_PTY_CODE;
        when(mSqLiteDatabase.rawQuery(countQuery, null)).thenReturn(cursor);
        mPtyTable.getPtyInfo(CONSTANT_PTY_CODE);
        Assert.assertNotNull(mPtyTable.getPtyInfo(CONSTANT_PTY_CODE));
    }

    /**
     * @brief Method to getPtyInfo with values
     */
    @Test
    public void test_getPtyInfoCursorWithValues() {
        Cursor cursor = mock(MockCursor.class);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);
        String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                + COLUMN_PTY_CODE + "=" + CONSTANT_PTY_CODE;
        when(cursor.moveToFirst())
                .thenReturn(true);
        when(mSqLiteDatabase.rawQuery(countQuery, null)).thenReturn(cursor);
        when(cursor.getInt(anyInt())).thenReturn(CONSTANT_PTY_CODE);
        when(cursor.getString(anyInt())).thenReturn(GENRE);
        mPtyTable.getPtyInfo(CONSTANT_PTY_CODE);
        Assert.assertNotNull(mPtyTable.getPtyInfo(CONSTANT_PTY_CODE));
    }

    /**
     * @brief Method to getPtyInfo with null values
     */
    @Test
    public void test_getPtyInfoCursorWithNullPointer() {
        Cursor cursor = mock(MockCursor.class);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);
        String countQuery = "SELECT * FROM " + TABLE_NAME + " where "
                + COLUMN_PTY_CODE + "=" + CONSTANT_PTY_CODE;
        when(cursor.moveToFirst())
                .thenReturn(true);
        try {
            PtyInfo ptyInfo = PowerMockito.mock(PtyInfo.class);
            //  ptyInfo=null;
            PowerMockito.whenNew(PtyInfo.class).withAnyArguments().thenReturn(ptyInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mSqLiteDatabase.rawQuery(countQuery, null)).thenReturn(cursor);
        when(cursor.getInt(anyInt())).thenReturn(CONSTANT_PTY_CODE);
        when(cursor.getString(cursor.getColumnIndex(anyString()))).thenReturn(null);
        mPtyTable.getPtyInfo(CONSTANT_PTY_CODE);
        Assert.assertNotNull(mPtyTable.getPtyInfo(CONSTANT_PTY_CODE));
    }
}
