/**
 * @file BtServiceCallBackTest.java
 * @brief This file contains the Junit test cases for BtServiceCallBack class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for BtServiceCallBack class.
 * All the test cases for methods in the BtServiceCallBack is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class BtServiceCallBackTest {

    /**
     * Member variable for storing the instance of BtServiceCallBack.
     */
    private BtServiceCallBack mBtServiceCallBack;

    /**
     * Member variable for storing the instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager;

    /**
     * Member variable for storing the instance of IBtServiceListener.
     */
    @Mock
    private IBtServiceListener mIBtServiceListener;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        mBtServiceCallBack = new BtServiceCallBack();
        mBtServiceManager = mock(BtServiceManager.class);
        Whitebox.setInternalState(mBtServiceCallBack, "mBtServiceManager", mBtServiceManager);
    }

    /**
     * @brief Method for testing getSyncConnection.
     */
    @Test
    public void test_getSyncConnection() {
        IBtServiceInterface iBtServiceInterface = mBtServiceCallBack.getSyncConnection();
        assertNotNull(iBtServiceInterface);
    }

    /**
     * @brief Method for testing registerAsyncConnection.
     */
    @Test
    public void test_registerAsyncConnection() throws NoSuchFieldException,
            IllegalAccessException {
        String mediaBrowserManagerName = "mBtServiceManager";
        setReflectPrivateField(mediaBrowserManagerName).set(mBtServiceCallBack, mBtServiceManager);
        mBtServiceCallBack.registerAsyncConnection(mIBtServiceListener);
        verify(mBtServiceManager, atLeastOnce()).registerAsyncConnection(mIBtServiceListener);
    }

    /**
     * @brief Method for testing unRegisterAsyncConnection.
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_unRegisterAsyncConnection() throws NoSuchFieldException,
            IllegalAccessException {
        String mediaBrowserManagerName = "mBtServiceManager";
        setReflectPrivateField(mediaBrowserManagerName).set(mBtServiceCallBack, mBtServiceManager);
        mBtServiceCallBack.unRegisterAsyncConnection(mIBtServiceListener);
        verify(mBtServiceManager, atLeastOnce()).unRegisterAsyncConnection(mIBtServiceListener);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceCallBack = null;
    }


    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mBtServiceCallBack.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}