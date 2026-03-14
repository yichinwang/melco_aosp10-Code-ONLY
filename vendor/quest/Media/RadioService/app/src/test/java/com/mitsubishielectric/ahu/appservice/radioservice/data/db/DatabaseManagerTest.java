/**
 * @file       DatabaseManagerTest.java
 * @brief      This class contains junit test suites for DatabaseManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Hemen Talukdar.
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SQLiteDatabase.class,
        LogUtility.class,
        DatabaseManager.class,
        RadioServiceDatabase.class})
public class DatabaseManagerTest {

    public static final int CONSTANT_ONE = 1;

    /**
     * Member variable for keeping the instance of DatabaseManager.
     */
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of RadioServiceDatabase.
     */
    @Mock
    private RadioServiceDatabase mRadioServiceDatabase;

    /**
     * Member variable for keeping the instance of SQLiteDatabase.
     */
    @Mock
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Member variable for keeping the instance of PresetTable
     */
    @Mock
    private PresetTable mPresetTable;


    /**
     * Member variable for keeping the instance of PtyTable.
     */
    @Mock
    private PtyTable mPtyTable;

    /**
     * Member variable for keeping the instance of Preset List.
     */
    @Mock
    private PresetList mPresetList;

    /**
     * Member variable for keeping the instance of Preset List.
     */
    @Mock
    private LogUtility mLogUtility;


    /**
     * @brief Setting up instances.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioServiceDatabase.class);
        when(RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext)).thenReturn(mRadioServiceDatabase);
        when(RadioServiceDatabase.getSqLiteDbInstance()).thenReturn(mSqLiteDatabase);
        mDatabaseManager = DatabaseManager.getDatabaseManagerInstance();
        when(mRadioServiceDatabase.getPtyTable()).thenReturn(mPtyTable);
        try {
            Field logUtilField = mRadioServiceDatabase.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioServiceDatabase, logUtilField, mLogUtility);
            Field stepExprField = mRadioServiceDatabase.getClass().getDeclaredField("mPresetTable");
            FieldSetter.setField(mRadioServiceDatabase, stepExprField, mPresetTable);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method for test to init the radio service db, Preset, PtyTable and LastMode.
     */
    @Test
    public void test_initDb() {
        mDatabaseManager.initDb(mContext);
    }

    /**
     * @brief Method for test insert success status for preset table.
     */
    @Test
    public void test_trueInsertPreset() {
        TestUtils.setFieldValue("mPresetTable", mDatabaseManager, mPresetTable);
        when(mPresetTable.insert(mPresetList)).thenReturn(true);
        Assert.assertEquals(true, mPresetTable.insert(mPresetList));
    }


    /**
     * @brief Method for test insert failed status for preset table.
     */
    @Test
    public void test_falseInsertPreset() {
        Assert.assertEquals(false, mPresetTable.insert(mPresetList));
    }


    /**
     * @brief Method for test to get the Program type item with id.
     */
    @Test
    public void test_getPtyInfo() {
        TestUtils.setFieldValue("mPtyTable", mDatabaseManager, mPtyTable);
        mDatabaseManager.getPtyInfo(CONSTANT_ONE);
        verify(mPtyTable, times(1)).getPtyInfo(CONSTANT_ONE);
        Assert.assertNotNull(mPresetList);
    }
}
