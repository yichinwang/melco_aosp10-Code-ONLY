/**
 * @file        RestoreStatusListenerTest.java.java
 * @brief       This file contains the Junit test cases for RestoreStatusListenerTest.java class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class RestoreStatusListenerTest {

    /**
     * Instance of RestoreStatusListener.
     */
    RestoreStatusListener mRestoreStatusListener;

    /**
     * Instance of IRestoreCallback.
     */
    @Mock
    AppRestoreManager.IRestoreCallback mCallback;

    /**
     * @brief Method to setup test
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mRestoreStatusListener = new RestoreStatusListener(mock(AppRestoreManager.IRestoreCallback.class));
        Whitebox.setInternalState(mRestoreStatusListener, "mCallback", mCallback);
    }

    /**
     * @brief Testcase for test_restoreComplete method
     */
    @Test
    public void test_restoreComplete() {
        mRestoreStatusListener.restoreComplete(Constants.CONST_TRUE);
    }
}