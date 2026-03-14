/**
 * @file      PersonalAccountServiceInterfaceTest.java
 * @brief     Test class for PersonalAccountServiceInterfaceTest class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback
        .IPersonalAccountListenerService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  PersonalAccountServiceInterface.
 */
@RunWith(RobolectricTestRunner.class)
public class PersonalAccountServiceInterfaceTest {
    /**
     * Instance of Context .
     */
   @Mock
    Context mContext;
    /**
     * Instance of PersonalAccountServiceInterface .
     */
    @InjectMocks
    PersonalAccountServiceInterface personalAccountServiceInterface;
    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    /**
     * @brief method used to test BindService
     */
    @Test
    public void testBindService() throws Exception {
        personalAccountServiceInterface.bindService(mContext);
    }
    /**
     * @brief method used to test UnbindService
     */
    @Test
    public void testUnbindService() throws Exception {
        personalAccountServiceInterface.unbindService();
    }

}