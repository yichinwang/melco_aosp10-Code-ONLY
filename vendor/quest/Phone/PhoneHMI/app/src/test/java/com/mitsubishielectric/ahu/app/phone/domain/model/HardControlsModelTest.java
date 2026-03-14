/**
 * @file      HardControlsModelTest.java
 * @brief     Test class for HardControlsModelTest
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/*
 *@brief   This class is for JUNIT testcases of  HardControlsModel.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class HardControlsModelTest {

    /*
     *Instance of HardControlsModel.
     */
    @InjectMocks
    HardControlsModel hardControlsModel;

    /**
     * IHardControlsModel instance
     */
    private IHardControlsModel mHardControlsModel;

    /**
     * Instance of ITuneKnobScroll interface.
     */
    private IHardControlsModel.ITuneKnobScroll mTuneKnobScroll;

    private IHardControlsModel.ITuneKnobScroll mITuneKnobScroll;

    /*
     *@brief  method  set up before test case call.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        mHardControlsModel = HardControlsModel.getInstance();
        MockitoAnnotations.initMocks(this);
        mTuneKnobScroll = Mockito.mock(IHardControlsModel.ITuneKnobScroll.class);
        Field field = hardControlsModel.getClass().getDeclaredField("mTuneKnobScroll");
        field.setAccessible(true);
        field.set(hardControlsModel, mTuneKnobScroll);
    }
    /*
     *@brief  method  test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        hardControlsModel.addListener();
    }
    /*
     *@brief  method test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        hardControlsModel.removeListener();
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = HardControlsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(hardControlsModel);
    }

    /*
     *@brief  method  test setTuneKnobScrolledListener.
     */
    @Test
    public void testSetTuneKnobScrolledListener() throws Exception {
        hardControlsModel.setTuneKnobScrolledListener(mTuneKnobScroll);
    }

    /*
     *@brief  method  test onScrollLeft.
     */
    @Test
    public void testOnScrollLeft() throws Exception {
        mHardControlsModel.setTuneKnobScrolledListener(mITuneKnobScroll);
        mTuneKnobScroll = mITuneKnobScroll;
        hardControlsModel.onScrollLeft( 1);
    }

    /*
     *@brief  method  test onScrollRight.
     */
    @Test
    public void testOnScrollRight() throws Exception {
        hardControlsModel.onScrollRight( 1);
    }

    /*
     *@brief  method  test onBrowseEnter.
     */
    @Test
    public void testonBrowseEnter() throws Exception {
        hardControlsModel.onBrowseEnter();
    }

}

