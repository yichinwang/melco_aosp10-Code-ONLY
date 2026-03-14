/**
 * @file        MediaServiceDatabaseTest.java
 * @brief       This file contains the Junit test cases for MediaServiceDatabaseTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaServiceDatabaseTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DatabaseManager.class, LogUtility.class})
public class MediaServiceDatabaseTest {

    /**
     * Instance of MediaServiceDatabase
     */
    MediaServiceDatabase mMediaServiceDatabase;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of SQLiteDatabase
     */
    @Mock
    SQLiteDatabase mDatabase;

    /**
     * Member variable to store object of SourceStateTable
     */
    @Mock
    private SourceStateTable mSourceStateTable;

    /**
     * Member variable to store instance of DiagDataTable
     */
    @Mock
    private DiagDataTable mDiagDataTable;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mMediaServiceDatabase = new MediaServiceDatabase(mContext);
    }

    /**
     * @brief Method to test onCreate function
     */
    @Test
    public void test_onCreate() {
        mMediaServiceDatabase.onCreate(mDatabase);
    }

    /**
     * @brief Method to test onUpgrade function
     */
    @Test
    public void test_onUpgrade() {
        mMediaServiceDatabase.onUpgrade(mDatabase, 1, 2);
    }

    /**
     * @brief Method to test_getSourceStateTable function
     */
    @Test
    public void test_getSourceStateTable() {
        mMediaServiceDatabase.getSourceStateTable();

    }

    /**
     * @brief Method to test_getDiagDataTable function
     */
    @Test
    public void test_getDiagDataTable() {
        mMediaServiceDatabase.getDiagDataTable();

    }
}