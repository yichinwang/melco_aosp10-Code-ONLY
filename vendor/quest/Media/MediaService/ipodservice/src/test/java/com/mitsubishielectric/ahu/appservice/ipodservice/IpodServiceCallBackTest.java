/**
 * @file      IpodServiceCallBackTest.java
 * @brief     This file contains the Junit test cases for IpodServiceCallBack class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */
package com.mitsubishielectric.ahu.appservice.ipodservice;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
 * All the test cases for methods in the MtpService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IpodServiceCallBackTest {

    /**
     * Member variable for keeping the instance of IpodServiceCallBack
     */
    private IpodServiceCallBack mIpodServiceCallBack;

    /**
     * Member variable for mock object of IpodServiceManager
     */
    private IpodServiceManager mIpodServiceManager;

    /**
     * Member variable for mock object of IipodServiceListener
     */
    @Mock
    private IipodServiceListener mIpodServiceListener;

    /**
     * Member variable for mock object of IipodProjectionServiceListener
     */
    @Mock
    private IipodProjectionServiceListener mIpodProjectionServiceListener;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodServiceManager  = mock(IpodServiceManager.class);
        mIpodServiceCallBack = new IpodServiceCallBack();
        Whitebox.setInternalState(mIpodServiceCallBack, "mIpodServiceManager", mIpodServiceManager);
    }

    /**
     * @brief Method to initialize mock
     */
    @Test
    public void test_getSyncConnection()  {
        IipodServiceInterface ipodServiceInterface = mIpodServiceCallBack.getSyncConnection();
    }

    /**
     * @brief Method to test registerAsyncConnection test.
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_registerAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodServiceManager").set(mIpodServiceCallBack, mIpodServiceManager);
        mIpodServiceCallBack.registerAsyncConnection(mIpodServiceListener);
        Mockito.verify(mIpodServiceManager, atLeastOnce()).registerAsyncConnection(mIpodServiceListener);
    }

    /**
     * @brief Method to test unRegisterAsyncConnection method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_unRegisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodServiceManager").set(mIpodServiceCallBack, mIpodServiceManager);
        mIpodServiceCallBack.unRegisterAsyncConnection(mIpodServiceListener);
        Mockito.verify(mIpodServiceManager, atLeastOnce()).unregisterAsyncConnection(mIpodServiceListener);
    }

    /**
     * @brief Method to test registerProjectionListener method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_registerProjectionListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodServiceManager").set(mIpodServiceCallBack,mIpodServiceManager);
        mIpodServiceCallBack.registerProjectionListener(mIpodProjectionServiceListener);
        Mockito.verify(mIpodServiceManager,atLeastOnce()).registerProjectionListener(mIpodProjectionServiceListener);
    }

    /**
     * @brief Method to test unregisterProjectionListener method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_unRegisterProjectionListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodServiceManager").set(mIpodServiceCallBack,mIpodServiceManager);
        mIpodServiceCallBack.unRegisterProjectionListener(mIpodProjectionServiceListener);
        Mockito.verify(mIpodServiceManager,atLeastOnce()).unRegisterProjectionListener(mIpodProjectionServiceListener);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodServiceCallBack.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}