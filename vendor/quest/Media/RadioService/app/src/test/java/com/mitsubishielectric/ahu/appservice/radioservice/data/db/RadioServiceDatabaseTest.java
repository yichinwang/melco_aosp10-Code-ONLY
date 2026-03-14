/**
 * @file      RadioServiceDatabase.java
 * @brief     Database class to create the database and all the tables required in Radio Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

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


import static org.junit.Assert.assertNotNull;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SQLiteDatabase.class,
        LogUtility.class,
        RadioServiceDatabase.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioServiceDatabaseTest {

    /**
     * Member variable for keeping constant one
     */
    private static final int CONSTANT_OLD_VERSION = 1;

    /**
     * Member variable for keeping constant two
     */
    private static final int CONSTANT_NEW_VERSION = 2;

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
     * Member variable for keeping the instance of RadioServiceDatabase.
     */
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
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mRadioServiceDatabase = RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext);
        RadioServiceDatabase.getSqLiteDbInstance();
    }

    /**
     * @brief Method to test onCreate
     */
    @Test
    public void test_onCreate() {
        mRadioServiceDatabase.onCreate(mSqLiteDatabase);
    }

    /**
     * @brief Method to test onUpgrade
     */
    @Test
    public void test_onUpgrade() {
     mRadioServiceDatabase.onUpgrade(mSqLiteDatabase,CONSTANT_OLD_VERSION,CONSTANT_NEW_VERSION);
    }

    /**
     * @brief Method to test getPtyTable
     */
    @Test
    public void test_getPtyTable() {
        mRadioServiceDatabase.getPtyTable();
        assertNotNull(mRadioServiceDatabase.getPtyTable());
    }

    /**
     * @brief Method to test closeDb
     */
    @Test
    public void test_closeDb() {
        mRadioServiceDatabase.closeDb();
    }
}