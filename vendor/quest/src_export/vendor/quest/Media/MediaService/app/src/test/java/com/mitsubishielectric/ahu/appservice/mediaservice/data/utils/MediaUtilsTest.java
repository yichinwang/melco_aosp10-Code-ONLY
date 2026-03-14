/**
 * @file      MediaUtilsTest.java
 * @brief     This file contains the Junit test cases for MediaUtils class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sumesh
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

@RunWith(RobolectricTestRunner.class)
public class MediaUtilsTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle bundle;

    /**
     * @brief Testcase for testSendBroadcastToHmi method
     */
    @Test
    public void testSendBroadcastToHmi() throws Exception {
        MockitoAnnotations.initMocks(this);
        PackageManager packageManager=mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        MediaUtils.sendBroadcastToHmi(mContext, bundle);
    }

    /**
     * @brief Testcase for testGetFileNameFromUrl method
     */
    @Test
    public void testGetFileNameFromUrl() throws Exception {
        MediaUtils.getFileNameFromUrl("C:/sss.txt");
        MediaUtils.getFileNameFromUrl(null);
    }
}