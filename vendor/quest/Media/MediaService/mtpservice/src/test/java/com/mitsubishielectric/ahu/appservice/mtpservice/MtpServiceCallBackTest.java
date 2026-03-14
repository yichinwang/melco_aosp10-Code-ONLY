/**
 * @file      MtpServiceCallBackTest.java
 * @brief     This file contains the Junit test cases for MtpService class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for MtpService class.
 *        All the test cases for methods in the MtpService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MtpServiceCallBackTest {

    /**
     * Member variable for keeping the instance of MtpServiceCallBack.
     */
    private MtpServiceCallBack mMtpServiceCallBack;

    /**
     * Variable store mock object of MtpServiceManager
     */
    private MtpServiceManager mMtpServiceManager;

    /**
     * Variable store mock object of IMtpServiceListener
     */
    @Mock
    private IMtpServiceListener mMtpServiceListener;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceManager  = mock(MtpServiceManager.class);
        mMtpServiceCallBack = new MtpServiceCallBack();
        Whitebox.setInternalState(mMtpServiceCallBack, "mMtpServiceManager", mMtpServiceManager);
    }

    /**
     * @brief Method for testing getSyncConnection.
     */
    @Test
    public void test_getSyncConnection() throws Exception {
        IMtpServiceInterface mtpServiceInterface = mMtpServiceCallBack.getSyncConnection();
    }

    /**
     * @brief Method for testing registerAsyncConnection.
     */
    @Test
    public void test_registerAsyncConnection() throws Exception {
        setReflectPrivateFinalField("mMtpServiceManager").set(mMtpServiceCallBack,mMtpServiceManager);
        mMtpServiceCallBack.registerAsyncConnection(mMtpServiceListener);
        Mockito.verify(mMtpServiceManager, atLeastOnce()).registerAsyncConnection(mMtpServiceListener);
    }

    /**
     * @brief Method for testing unRegisterAsyncConnection.
     */
    @Test
    public void test_unRegisterAsyncConnection() throws Exception {
        setReflectPrivateFinalField("mMtpServiceManager").set(mMtpServiceCallBack,mMtpServiceManager);
        mMtpServiceCallBack.unRegisterAsyncConnection(mMtpServiceListener);
        Mockito.verify(mMtpServiceManager, atLeastOnce()).unRegisterAsyncConnection(mMtpServiceListener);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMtpServiceCallBack.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}