/*
 * @file      ScreenResolutionTest.java
 * @brief     SiriusXM testing class file for ScreenResolution.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.resolution;

import android.content.Context;
import android.os.Message;
import android.util.DisplayMetrics;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;


/**
 * @brief SiriusXM testing class file for ScreenResolution.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        ScreenResolution.class, DisplayMetrics.class})
@PowerMockListener(AnnotationEnabler.class)
public class ScreenResolutionTest {

    /**
     * Member variable for keeping the ScreenResolution instance
     */
    @InjectMocks
    private ScreenResolution mScreenResolution;

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of DisplayMetrics.
     */
    @Mock
    DisplayMetrics metrics;

    /**
     * Member variable for getWidthMethod
     */
    private Method getWidthMethod;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        getWidthMethod = ScreenResolution.class.getDeclaredMethod("getWidth");
        getWidthMethod.setAccessible(true);

        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        metrics = new DisplayMetrics();
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        ScreenResolution result = ScreenResolution.getInstance(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getScreenSize.
     */
    @Test
    public void testGetScreenSize() throws Exception {
        mScreenResolution.getScreenSize();
    }

    /**
     * @brief Method to test getHeight
     */
    @Test
    public void testGetHeight() throws Exception {
        TestUtils.setMethod("getHeight", mScreenResolution);
    }

    /**
     * @brief Method to test getXPpi
     */
    @Test
    public void testGetXPpi() throws Exception {
        TestUtils.setMethod("getXPpi", mScreenResolution);
    }

    /**
     * @brief Method to test getYPpi
     */
    @Test
    public void testGetYPpi() throws Exception {
        TestUtils.setMethod("getYPpi", mScreenResolution);
    }

    /**
     * @brief Method to test getDiagonalDimension
     */
    @Test
    public void testGetDiagonalDimension() throws Exception {
        ScreenResolution sc = ScreenResolution.getInstance(mContext);
        TestUtils.setFieldValue("mMetrics", sc, metrics);
        TestUtils.setMethod("getDiagonalDimension", mScreenResolution);
        Whitebox.invokeMethod(mScreenResolution,
                "getDiagonalDimension");
    }

    /**
     * @brief Method to test getScreenForTenPointOne
     */
    @Test
    public void test_getScreenForTenPointOne() throws Exception {
        ScreenResolution sc = ScreenResolution.getInstance(mContext);
        TestUtils.setMethod("getScreenForTenPointOne", mScreenResolution);
        Whitebox.invokeMethod(mScreenResolution,
                "getScreenForTenPointOne");

    }

}

