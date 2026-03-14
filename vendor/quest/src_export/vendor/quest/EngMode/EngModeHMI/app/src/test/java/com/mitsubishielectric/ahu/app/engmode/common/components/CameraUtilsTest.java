package com.mitsubishielectric.ahu.app.engmode.common.components;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for CameraUtils class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ResourceHandler.class)
public class CameraUtilsTest {

    /**
     * variable to store object of CameraUtils
     */
    @InjectMocks
    CameraUtils cameraUtils;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test the getStringResource.
     */
    @Test
    public void test_getStringResource() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getString(context, "abc")).thenReturn("abc");
        String result = CameraUtils.getStringResource(context, "abc");
        Assert.assertEquals("abc", result);
    }

    /**
     * Method to test the getResourceImage.
     */
    @Test
    public void test_getResourceImage() throws Exception {
        Context context = mock(Context.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getDrawableImage(context, "abc")).thenReturn(null);
        Drawable result = CameraUtils.getResourceImage(context, "resourceImage");
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test the getResourceImage for exception.
     */
    @Test
    public void test_getResourceImage_exception() throws Exception {
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getDrawableImage(null, "")).thenReturn(null);
        CameraUtils.getResourceImage(null, "");
    }
}