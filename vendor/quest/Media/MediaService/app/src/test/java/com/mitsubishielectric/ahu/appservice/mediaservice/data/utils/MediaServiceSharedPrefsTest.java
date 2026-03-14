/**
 * @file        MediaServiceSharedPrefsTest.java
 * @brief       This file contains the Junit test cases for MediaServiceSharedPrefs class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;

/**
 * @brief Class contains the JUnit test cases for MediaServiceSharedPrefs class.
 * All the test cases for methods in the MediaServiceSharedPrefs is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaServiceSharedPrefsTest {

    /**
     * Instance of MediaServiceSharedPrefs.
     */
    private MediaServiceSharedPrefs mMediaServiceSharedPrefs;

    /**
     * Variable to keep the object of SharedPreferences
     */
    @Mock
    private SharedPreferences mSharedPref;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of SharedPreferences.Editor.
     */
    @Mock
    private SharedPreferences.Editor mSharedPreferencesEditor;

    /**
     * Instance of SharedPreferences.
     */
    @Mock
    private SharedPreferences mSharedPreferences;


    /**
     * @brief Method to setup test
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        Mockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn
                (mSharedPreferences);
        mMediaServiceSharedPrefs = MediaServiceSharedPrefs.getInstance();
        mMediaServiceSharedPrefs.init(mContext);
    }

    /**
     * @brief Method to setSharedPrefInt method in MediaServiceSharedPrefs
     */
    @Test
    public void test_sharedPrefPutInt() throws Exception {
        Mockito.when(mSharedPreferences.edit()).thenReturn(mSharedPreferencesEditor);
        mMediaServiceSharedPrefs.setSharedPrefInt("Test", 1);
    }

    /**
     * @brief Method to setSharedPrefInt method in MediaServiceSharedPrefs
     */
    @Test
    public void test_sharedPrefPutInt_keyNull() throws Exception {
        mMediaServiceSharedPrefs.setSharedPrefInt(null, 1);
    }

    /**
     * @brief Method to getSharedPrefInt method in MediaServiceSharedPrefs
     */
    @Test
    public void test_sharedPrefGetInt() throws Exception {
        Mockito.when(mSharedPreferences.getInt(anyString(), anyInt())).thenReturn(1);
        int result = mMediaServiceSharedPrefs.getSharedPrefInt("Test", 1);
        assertEquals(1, result);
        Whitebox.setInternalState(mMediaServiceSharedPrefs, "mSharedPref", (Object[]) null);
        mMediaServiceSharedPrefs.getSharedPrefInt("", 0);
    }

    /**
     * @brief Method to setSharedPrefBoolean method in MediaServiceSharedPrefs
     */
    @Test
    public void test_setSharedPrefBoolean() throws Exception {
        SharedPreferences.Editor sharedPreferencesEditor = mock(SharedPreferences.Editor.class);
        Mockito.when(mSharedPreferences.edit()).thenReturn(sharedPreferencesEditor);
        mMediaServiceSharedPrefs.setSharedPrefBoolean("Test", true);
        mMediaServiceSharedPrefs.setSharedPrefBoolean(null, true);
        Whitebox.setInternalState(mMediaServiceSharedPrefs, "mSharedPref", (Object[]) null);
        mMediaServiceSharedPrefs.setSharedPrefBoolean("Test", true);
    }

    /**
     * @brief Method to getSharedPrefBoolean method in MediaServiceSharedPrefs
     */
    @Test
    public void test_getSharedPrefBoolean() throws Exception {
        Mockito.when(mSharedPreferences.getBoolean("Test", true)).thenReturn(true);
        assertEquals(true, mMediaServiceSharedPrefs.getSharedPrefBoolean("Test", true));
        Whitebox.setInternalState(mMediaServiceSharedPrefs, "mSharedPref", (Object[]) null);
        mMediaServiceSharedPrefs.getSharedPrefBoolean("Test", true);

    }

}