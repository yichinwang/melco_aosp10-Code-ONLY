/**
 * @file        MediaExternalKeyManagerTest.java
 * @brief       This file contains the Junit test cases for MediaExternalKeyManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for MediaExternalKeyManager class.
 * All the test cases for methods in the MediaExternalKeyManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, KeyPriorityPair.class, LogUtility.class,
        MediaExternalKeyManager.class, ExternalInputKeyManager.class})
public class MediaExternalKeyManagerTest {

    /**
     * Instance of ExternalInputKeyManager.
     */
    @Mock
    ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of MediaExternalKeyManager.
     */
    MediaExternalKeyManager mMediaExternalKeyManager;

    /**
     * Mock of ExternalInputKeyServiceListener class.
     */
    @Mock
    ExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaExternalKeyManager = MediaExternalKeyManager.getInstance();
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(iBinder);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExtKeyManager);
        mExternalInputKeyServiceListener = PowerMockito.mock(ExternalInputKeyServiceListener.class);
        Whitebox.setInternalState(mMediaExternalKeyManager, "mExtKeyManager", mExtKeyManager);
        KeyPriorityPair keyPriorityPair = PowerMockito.mock(KeyPriorityPair.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);

    }

    /**
     * @brief Test method to test init Method
     */
    @Test
    public void testInit() throws Exception {
        ExternalInputKeyServiceListener.IExternalInputKeyServiceListener externalInputKeyServiceListener;
        externalInputKeyServiceListener = PowerMockito.mock(ExternalInputKeyServiceListener
                .IExternalInputKeyServiceListener.class);
        mMediaExternalKeyManager.init(externalInputKeyServiceListener);
    }

    /**
     * @brief Test method to test_Init_Else Method
     */
    @Test
    public void test_Init_Else() throws Exception {
        ExternalInputKeyServiceListener.IExternalInputKeyServiceListener externalInputKeyServiceListener;
        externalInputKeyServiceListener = PowerMockito.mock(ExternalInputKeyServiceListener
                .IExternalInputKeyServiceListener.class);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mMediaExternalKeyManager.init(externalInputKeyServiceListener);
    }

    /**
     * @brief Test method to test registerTuneScrollKeyListener Method
     */
    @Test
    public void test_RegisterTuneScrollKeyListener() throws Exception {
        mMediaExternalKeyManager.registerTuneScrollKeyListener(0);
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.registerTuneScrollKeyListener(0);
    }

    /**
     * @brief Test method to test unregisterTuneScrollKeyListener Method
     */
    @Test
    public void test_UnregisterTuneScrollKeyListener() throws Exception {
        mMediaExternalKeyManager.unregisterTuneScrollKeyListener();
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.unregisterTuneScrollKeyListener();
    }

    /**
     * @brief Test method to test registerModeAdvanceKeyListener Method
     */
    @Test
    public void test_RegisterModeAdvanceKeyListener() throws Exception {
        mMediaExternalKeyManager.registerModeAdvanceKeyListener(0);
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.registerModeAdvanceKeyListener(0);
    }

    /**
     * @brief Test method to test unregisterModeAdvanceKeyListener Method
     */
    @Test
    public void test_UnregisterModeAdvanceKeyListener() throws Exception {
        mMediaExternalKeyManager.unregisterModeAdvanceKeyListener();
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.unregisterModeAdvanceKeyListener();
    }

    /**
     * @brief Test method to test registerSeekUpDownKeyListener Method
     */
    @Test
    public void test_RegisterSeekUpDownKeyListener() throws Exception {
        mMediaExternalKeyManager.registerSeekUpDownKeyListener(0);
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.registerSeekUpDownKeyListener(0);
    }

    /**
     * @brief Test method to test unregisterSeekUpDownKeyListener Method
     */
    @Test
    public void test_UnregisterSeekUpDownKeyListener() throws Exception {
        mMediaExternalKeyManager.unregisterSeekUpDownKeyListener();
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.unregisterSeekUpDownKeyListener();
    }

    /**
     * @brief Test method to test registerLeftRightKeyListener Method
     */
    @Test
    public void test_RegisterLeftRightKeyListener() throws Exception {
        mMediaExternalKeyManager.registerLeftRightKeyListener(0);
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.registerLeftRightKeyListener(0);
    }

    /**
     * @brief Test method to test registerOkKeyListener Method
     */
    @Test
    public void test_RegisterOkKeyListener() throws Exception {
        mMediaExternalKeyManager.registerOkKeyListener(0);
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.registerOkKeyListener(0);
    }

    /**
     * @brief Test method to test UnregisterOkKeyListener Method
     */
    @Test
    public void testUnregisterOkKeyListener() throws Exception {
        mMediaExternalKeyManager.unregisterOkKeyListener();
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.unregisterOkKeyListener();
    }

    /**
     * @brief Test method to test_unRegisterLeftRightKeyListener Method
     */
    @Test
    public void test_unRegisterLeftRightKeyListener() throws Exception {
        mMediaExternalKeyManager.unRegisterLeftRightKeyListener();
        setReflectPrivateField("mExtKeyManager").set(mMediaExternalKeyManager, null);
        mMediaExternalKeyManager.unRegisterLeftRightKeyListener();
    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaExternalKeyManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}