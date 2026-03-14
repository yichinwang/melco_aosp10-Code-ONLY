/**
 * @file       ServiceExternalKeyListenerTest.java
 * @brief      This file contains test implementation of ServiceExternalKeyListener class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * @brief Test for ServiceExternalKeyListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceExternalKeyListener.class})


public class ServiceExternalKeyListenerTest{

    /**
     * Variable to store mock object of ServiceExternalKeyListener.
     */
    ServiceExternalKeyListener mServiceExternalKeyListener;

    /**
     * Variable to store mock object of ServiceExternalKeyListener.
     */
    IExternalInputKeyCallback mExternalInputKeyCallback;

    /**
     * Variable to store mock object of ServiceExternalKeyListener.
     */
    ISiriusxmExternalInputKeyCallback mSiriusxmExternalInputKeyCallback;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    @Mock
    ServiceEventHandler mServiceEventHandler;

    /**
     * Variable to store mock object of ServiceExternalKeyListener.
     */
    Field mMediaServiceListenerField;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mServiceExternalKeyListener = new ServiceExternalKeyListener(mServiceEventHandler);
        mExternalInputKeyCallback = Whitebox.getInternalState(mServiceExternalKeyListener,
                "mExternalInputKeyCallback");
        mSiriusxmExternalInputKeyCallback = Whitebox.getInternalState(mServiceExternalKeyListener,
                "mSiriusxmExternalInputKeyCallback");
    }


    /**
     * @brief Method to test getExternalInputKeyCallback().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_getExternalInputKeyCallback() throws Exception {
        Field mMediaServiceListenerField = mServiceExternalKeyListener.getClass()
                .getDeclaredField("mExternalInputKeyCallback");
        mMediaServiceListenerField.setAccessible(true);
        IExternalInputKeyCallback iMediaListener = (IExternalInputKeyCallback) mMediaServiceListenerField
                .get(mServiceExternalKeyListener);
        assertEquals(iMediaListener, mServiceExternalKeyListener.getExternalInputKeyCallback());
    }

    /**
     * @brief Method to test getExternalInputKeyCallback().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_getSiriusxmExternalInputKeyCallback() throws Exception {
        Field mMediaServiceListenerField = mServiceExternalKeyListener.getClass()
                .getDeclaredField("mSiriusxmExternalInputKeyCallback");
        mMediaServiceListenerField.setAccessible(true);
        ISiriusxmExternalInputKeyCallback iSiriusxmExternalInputKeyCallback
                = (ISiriusxmExternalInputKeyCallback) mMediaServiceListenerField
                .get(mServiceExternalKeyListener);
        assertEquals(iSiriusxmExternalInputKeyCallback,
                mServiceExternalKeyListener.getSiriusxmExternalInputKeyCallback());
    }



    /**
     * @brief Method to test onPresetHardKeyPress.
     */
    @Test
    public void test_onPresetHardKeyPress() throws Exception {
        mServiceExternalKeyListener.getExternalInputKeyCallback().onPresetHardKeyPress(0);
    }

    /**
     * @brief Method to test onScreenOnOFF.
     */
    @Test
    public void test_onScreenOnOFF() throws Exception {
        mServiceExternalKeyListener.getExternalInputKeyCallback().onScreenOnOFF(true);
    }

    /**
     * @brief Method to test onPresetHardKeyPress for sxm.
     */
    @Test
    public void test_onPresetHardKeyPress_sxm() throws Exception {
        mSiriusxmExternalInputKeyCallback.onPresetHardKeyPress(0);
    }

    /**
     * @brief Method to test onScreenOnOFF for sxm.
     */
    @Test
    public void test_onScreenOnOFF_sxm() throws Exception {
        mSiriusxmExternalInputKeyCallback.onScreenOnOFF(true);
    }
}
