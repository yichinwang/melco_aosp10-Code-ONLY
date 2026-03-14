package com.mitsubishielectric.ahu.appservice.compassservice.data.constants;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;


import com.mitsubishielectric.ahu.appservice.compassservice.R;
import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareEverythingForTest;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;


import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DirectionBitMaps.class, LogUtility.class,
        Bitmap.class, Drawable.class, Context.class, Resources.class})
public class DirectionBitMapsTest {

    /**
     * Variable to store mocked object of Map.
     */
    @Mock
    Map<String, Bitmap> mDirectionBitMap;

    @Mock
    Context mContext;

    /**
     * Variable to store mocked object of DirectionBitMaps.
     */
    DirectionBitMaps directionBitMaps;

    /**
     * Variable for LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to hold direction.
     */
    private static final String DIRECTION = "NW";

    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() throws Exception {
        DirectionBitMaps result = DirectionBitMaps.getInstance(mContext);
        Assert.assertNotNull(result);
    }

    @Test
    public void test_constructor() throws Exception {
        directionBitMaps =  DirectionBitMaps.getInstance(mContext);
        Whitebox.invokeConstructor(DirectionBitMaps.class, mContext);
    }


    /**
     * Method to test getBitMap() method.
     */
    @Test
    public void test_getBitMap() throws Exception {
        PowerMockito.suppress(PowerMockito.method(DirectionBitMaps.class, "getColorBasedBitmap"));
        PowerMockito.suppress(PowerMockito.method(DirectionBitMaps.class, "stringFromResourceHandler"));
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        Bitmap result = directionBitMaps.getBitMap(DIRECTION);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test stringFromResourceHandler() method.
     */
    @Test
    public void test_stringFromResourceHandler_null() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mContext.getResources()).thenReturn(resources);
        String result = directionBitMaps.stringFromResourceHandler(1);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test stringFromResourceHandler() method.
     */
    @Test
    public void test_stringFromResourceHandler() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getString(1)).thenReturn("true");
        String result = directionBitMaps.stringFromResourceHandler(1);
        Assert.assertEquals("true", result);

        try {
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, null);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        String result2 = directionBitMaps.stringFromResourceHandler(1);
        Assert.assertEquals(CompassServiceConstants.DEFAULT_DIR_VAL, result2);

    }

    /**
     * Method to test drawableFromResourceHandler() method.
     */
    @Test
    public void test_drawableFromResourceHandler_null() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field = directionBitMaps.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(directionBitMaps, mLogUtility);
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mContext.getResources()).thenReturn(resources);
        Drawable result = directionBitMaps.drawableFromResourceHandler(1);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test drawableFromResourceHandler() method.
     */
    @Test
    public void test_drawableFromResourceHandler() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field = directionBitMaps.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(directionBitMaps, mLogUtility);
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        Drawable drawable = mock(Drawable.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getDrawable(1, null)).thenReturn(drawable);
        Drawable result = directionBitMaps.drawableFromResourceHandler(1);
        Assert.assertEquals(drawable, result);
    }

    /**
     * Method to test getColorBasedBitmap() method.
     */
    @Test
    public void test_getColorBasedBitmap() throws Exception {
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        Bitmap result = directionBitMaps.getColorBasedBitmap("red");
      Assert.assertEquals(null, result);
    }

    /**
     * Method to test getExtendedBitMap() method.
     */
    @Test
    public void tset_getExtendedBitMap() throws Exception {
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        Bitmap result = directionBitMaps.getExtendedBitMap("North");
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test ClearAndAddNewDirections method.
     */
    @Test
    public void test_clearAndAddNewDirections() throws Exception {
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        Field field = directionBitMaps.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(directionBitMaps, mLogUtility);
        directionBitMaps.clearAndAddNewDirections();
    }


    /**
     * Method to test addAllDirection method.
     */
    @Test
    public void test_addAllDirection() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        PowerMockito.suppress(PowerMockito.method(DirectionBitMaps.class, "getColorBasedBitmap"));
        when(mContext.getResources()).thenReturn(resources);
        Whitebox.invokeMethod(directionBitMaps, "addAllDirection");

    }

    /**
     * Method to test getBitMapOfDrawable method.
     */
    @Test
    public void test_getBitMapOfDrawable() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field = directionBitMaps.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(directionBitMaps, mLogUtility);
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        Drawable drawable = mock(Drawable.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getDrawable(1, null)).thenReturn(drawable);
        when(resources.getDrawable(3,mContext.getTheme())).thenReturn(drawable);
        when(resources
                .getIdentifier(anyString(),any(),any())).thenReturn(3);
        Bitmap result = directionBitMaps.getBitMapOfDrawable(true);
        Assert.assertEquals(null, result);
        Bitmap result1 = directionBitMaps.getBitMapOfDrawable(false);
        Assert.assertEquals(null, result1);
    }

    /**
     * Method to test getBitMapOfString method.
     */
    @Test
    public void getBitMapOfString() throws Exception {
        Resources resources = mock(Resources.class);
        directionBitMaps = DirectionBitMaps.getInstance(mContext);
        try {
            Field field = directionBitMaps.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(directionBitMaps, mLogUtility);
            Field field1 = directionBitMaps.getClass().getDeclaredField("mContext");
            field1.setAccessible(true);
            field1.set(directionBitMaps, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        Drawable drawable = mock(Drawable.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getDrawable(1, null)).thenReturn(drawable);
        when(resources.getDrawable(3,mContext.getTheme())).thenReturn(drawable);
        when(resources
                .getIdentifier(anyString(),any(),any())).thenReturn(3);
        Bitmap result = directionBitMaps.getBitMapOfString("", true);
        Assert.assertEquals(null, result);
        Bitmap result1 = directionBitMaps.getBitMapOfString("",false);
        Assert.assertEquals(null, result1);
    }


}

