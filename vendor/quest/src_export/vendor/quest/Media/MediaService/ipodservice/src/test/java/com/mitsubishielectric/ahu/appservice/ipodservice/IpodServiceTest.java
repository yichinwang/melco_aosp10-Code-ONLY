/**
 * @file      IpodServiceTest.java
 * @brief     This file contains the Junit test cases for IpodService class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */
package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.content.Context;
import android.content.Intent;

import org.junit.After;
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

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * @brief Class contains the JUnit test cases for IpodService class.
 * All the test cases for methods in the IpodService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, IpodServiceInterface.class, IpodServiceManager.class})
public class IpodServiceTest {

    /**
     * Variable for holding instance of IpodService.
     */
    private IpodService mIpodService;

    /**
     * Member variable for keeping the instance of IpodServiceInterface.
     */
    private IpodServiceInterface mIpodServiceInterface;

    /**
     * Variable for holding the value of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Variable for holding the value of Context
     */
    @Mock
    private  Context mContext;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodServiceInterface = mock(IpodServiceInterface.class);
        mIpodService = new IpodService();
        setReflectPrivateFinalField("mIpodServiceInterface").set(mIpodService,mIpodServiceInterface);
        PowerMockito.mockStatic(IpodServiceInterface.class);
        PowerMockito.mockStatic(IpodServiceManager.class);
        PowerMockito.whenNew(IpodServiceInterface.class)
                .withNoArguments().thenReturn(mIpodServiceInterface);
        PowerMockito.when(IpodServiceManager.getIpodServiceManager())
                .thenReturn(mock(IpodServiceManager.class));
    }

    /**
     * @brief Method for testing onCreate method.
     */
    @Test
    public void test_onCreate() {
        mIpodService.onCreate();
    }

    /**
     * @brief Method for testing onStartCommand.
     */
    @Test
    public void test_onStartCommand() {
        int flags = 3;
        int startId = 4;
        assertEquals(1, mIpodService.onStartCommand(mIntent, flags, startId));
    }

    /**
     * @brief Method for testing onBind
     */
    @Test
    public void test_onBind() {
       assertNotNull(mIpodService.onBind(mIntent));
    }

    /**
     * @brief Method for testing onDestroy.
     */
    @Test
    public void test_onDestroy() {
        mIpodService.onDestroy();
        Mockito.verify(mIpodServiceInterface, Mockito.atLeastOnce()).unregisterIpodIapService();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodService = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodService.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}