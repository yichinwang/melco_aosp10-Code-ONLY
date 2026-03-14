/**
 * @file      GenericClickHandlerTest.java
 * @brief     Test class for GenericClickHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shanooj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler;

import android.os.SystemClock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief This class is a test class used for GenericClickHandler.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class GenericClickHandlerTest<T> {

    /**
     * Instance of Image Bitmap
     */
    @InjectMocks
    private GenericClickHandler mGenericClickHandler = new GenericClickHandler<>();

    @InjectMocks
    IClickHandlerInterface mClickHandlerInterface;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() throws Exception {
       // MockitoAnnotations.initMocks(this);
        mClickHandlerInterface= Mockito.mock(IClickHandlerInterface.class);
    }

    /**
     * @brief Method that run @Test for clickHandler.
     */
    @Test
    public void test_clickHandler() throws Exception {
        int mType = 100;
        GenericClickData<Integer, String> mClickData = new GenericClickData<>(mType, null);
        mGenericClickHandler.clickHandler(mType, mClickData);
    }

    /**
     * @brief Method that run @Test for clickHandler.
     */
    @Test
    public void test_clickHandler_click() throws Exception {
        int mType = 100;
        GenericClickData<Integer, String> mClickData = new GenericClickData<>(mType, null);
        Field field = mGenericClickHandler.getClass().getDeclaredField("sLastPressedTime");
        field.setAccessible(true);
        field.set(mGenericClickHandler, SystemClock.elapsedRealtime() - 2000);
        Field fieldmClickHandlerListener = mGenericClickHandler.getClass().getDeclaredField("mClickHandlerListener");
        fieldmClickHandlerListener.setAccessible(true);
        fieldmClickHandlerListener.set(mGenericClickHandler, mClickHandlerInterface);
        mGenericClickHandler.clickHandler(mType, mClickData);
    }


}