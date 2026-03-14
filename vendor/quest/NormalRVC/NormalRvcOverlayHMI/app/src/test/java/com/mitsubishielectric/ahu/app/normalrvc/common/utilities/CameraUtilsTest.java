/**
 * @file CameraUtilsTest.java
 * @brief This file contains the Junit test cases for CameraUtils class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anju Das
 */
package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.CameraRvcModelImpl;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;


@RunWith(PowerMockRunner.class)
@PrepareForTest({Resources.Theme.class,
        Display.class, DisplayMetrics.class,
        LogUtility.class})
public class CameraUtilsTest {

    /**
     * variable to store object of CameraRvcModelImpl.
     */
    @InjectMocks
    private CameraUtils cameraUtils;

    @Mock
    Context  mContext;
    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(Display.class);
        PowerMockito.mockStatic(DisplayMetrics.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Resources.Theme.class);
        MockitoAnnotations.openMocks(this);
        when(LogUtility.getLogUtilityInstance(anyInt()))
            .thenReturn(mock(LogUtility.class));
        PowerMockito.whenNew(DisplayMetrics.class)
                .withNoArguments()
                .thenReturn(mock(DisplayMetrics.class));
        mContext = Mockito.mock(Context.class);
        when(mContext.getResources()).thenReturn(Mockito.mock(Resources.class));
        when(mContext.getTheme()).thenReturn(mock(Resources.Theme.class));
    }


    /**
     * @brief Method to test getStringResource method.
     */
    @Test
    public void test_getStringResource() {
        CameraUtils.getStringResource(mContext,1);
    }
    /**
     * @brief Method to test getResourceImage method.
     */
    @Test
    public void test_getResourceImage() {
        CameraUtils.getResourceImage(mContext,1);
    }

    /**
     * @brief Method to test getResourceColor method.
     */
    @Test
    public void test_getResourceColor() {
        Resources resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        CameraUtils.getResourceColor(mContext,111111);
    }

    /**
     * @brief Method to test getDisplayMetrics method.
     */
    @Test
    public void test_getDisplayMetrics()throws RuntimeException {
        WindowManager windowManager = Mockito.mock(WindowManager.class);
        when(mContext.getSystemService(Context.WINDOW_SERVICE)).thenReturn(windowManager);
        when(windowManager.getDefaultDisplay()).thenReturn(Mockito.mock(Display.class));
        CameraUtils.getDisplayMetrics(mContext);
    }

    /**
     * @brief Method to test getY method.
     */
    @Test
    public void test_getY() {
        WindowManager windowManager = Mockito.mock(WindowManager.class);
        when(mContext.getSystemService(Context.WINDOW_SERVICE)).thenReturn(windowManager);
        when(windowManager.getDefaultDisplay()).thenReturn(Mockito.mock(Display.class));
        CameraUtils.getY(mContext,1);
    }
    /**
     * @brief Method to test getX method.
     */
    @Test
    public void test_getX() {
        WindowManager windowManager = Mockito.mock(WindowManager.class);
        when(mContext.getSystemService(Context.WINDOW_SERVICE)).thenReturn(windowManager);
        when(windowManager.getDefaultDisplay()).thenReturn(Mockito.mock(Display.class));
        CameraUtils.getX(mContext,1);
    }

    /**
     * @brief Method to test toIntArray method.
     */
    @Test
    public void test_toIntArray() {
        List<Integer> list = new ArrayList<>();
        list.add(2);
        CameraUtils.toIntArray(list);
    }
}