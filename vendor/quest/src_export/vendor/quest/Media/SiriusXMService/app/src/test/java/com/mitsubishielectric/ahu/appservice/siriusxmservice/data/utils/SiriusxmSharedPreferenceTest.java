/*
 * @file      SiriusxmSharedPreferenceTest.java
 * @brief     SiriusXM SiriusxmSharedPreference testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for SiriusxmSharedPreferenceTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        SharedPreferences.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmSharedPreferenceTest {

    /**
     * Member variable for keeping the SiriusxmSharedPreference instance
     */
    @Mock
    SiriusxmSharedPreference sSiriusxmSharedPreference;

    /**
     * Member variable for keeping the mContext instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the SiriusxmSharedPreference instance
     */
    @InjectMocks
    SiriusxmSharedPreference siriusxmSharedPreference;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        SiriusxmSharedPreference result = SiriusxmSharedPreference.getInstance();
        Assert.assertEquals(SiriusxmSharedPreference.getInstance(), result);
    }

    /**
     * @brief Method to test Init.
     */
    @Test
    public void testInit() throws Exception {
        siriusxmSharedPreference.init(null);
    }

    /**
     * @brief Method to test SetSiriusXmSharedPrefInt.
     */
    @Test
    public void testSetSiriusXmSharedPrefInt() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        try {
            siriusxmSharedPreference.setSiriusXmSharedPrefInt("key", 0);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Method to test SetSiriusXmSharedPrefLong.
     */
    @Test
    public void testSetSiriusXmSharedPrefLong() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        try {
            siriusxmSharedPreference.setSiriusXmSharedPrefLong("key", 0L);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Method to test GetSiriusXmSharedPrefInt.
     */
    @Test
    public void testGetSiriusXmSharedPrefInt() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        int result = siriusxmSharedPreference.getSiriusXmSharedPrefInt("key");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test GetSiriusXmSharedPrefLong.
     */
    @Test
    public void testGetSiriusXmSharedPrefLong() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        long result = siriusxmSharedPreference.getSiriusXmSharedPrefLong("key");
        Assert.assertEquals(0L, result);
    }

    /**
     * @brief Method to test PutString.
     */
    @Test
    public void testPutString() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        try {
            siriusxmSharedPreference.putString("key", null);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Method to test getString.
     */
    @Test
    public void testGetString() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences("RadioHistoricalData",
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);

        String result = siriusxmSharedPreference.getString("key");
        Assert.assertEquals(null, result);
    }

}

