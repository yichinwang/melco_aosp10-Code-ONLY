/**
 * @file BtServiceTest.java
 * @brief This file contains the Junit test cases for BtServiceTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.btservice;

import android.app.Service;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;


/**
 * @brief Class contains the JUnit test cases for BtService class.
 * All the test cases for methods in the BtService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, BtServiceManager.class})
public class BtServiceTest {

    /**
     * Member variable for keeping the instance of BtService.
     */
    private BtService mBtService;

    /**
     * Member variable for keeping the instance of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for keeping the instance of Context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBtService = new BtService();
        mBtServiceManager = mock(BtServiceManager.class);
        Whitebox.setInternalState(mBtService, "mBtServiceManager", mBtServiceManager);
    }

    /**
     * @brief Method to test onCreate method.
     */
    @Test
    public void test_onCreate() {
        mBtService.onCreate();
        verify(mBtServiceManager, atLeastOnce()).init(mContext);
    }

    /**
     * @brief Method to test onStartCommand method.
     */
    @Test
    public void test_onStartCommand() {
        int flags = 1;
        int startId = 1;
        assertEquals(Service.START_STICKY, mBtService.onStartCommand(mIntent, flags, startId));
    }

    /**
     * @brief Method to test onBind method.
     */
    @Test
    public void test_onBind() {
        assertNotNull(mBtService.onBind(mIntent));
    }

    /**
     * @brief Method to test onDestroy method.
     */
    @Test
    public void test_onDestroy() {
        mBtService.onDestroy();
        verify(mBtServiceManager, atLeastOnce()).onDestroy();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtService = null;
    }
}