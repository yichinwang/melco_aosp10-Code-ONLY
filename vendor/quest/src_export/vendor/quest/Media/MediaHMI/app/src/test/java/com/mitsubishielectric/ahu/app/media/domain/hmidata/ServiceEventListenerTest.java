/**
 * @file       ServiceEventListenerTest.java
 * @brief      This file contains test implementation of ServiceEventListener class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for ServiceEventListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceEventListener.class, LogUtility.class})

public class ServiceEventListenerTest extends MediaBaseTest {

    /**
     * Variable to store mock object of ServiceEventListener
     */
    ServiceEventListener mMediaServiceEventListener;
    private LogUtility logUtility;
    private MediaHmiData mediaHmiData;
    private ServiceEventHandler serviceEventHandler;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mediaHmiData = mock(MediaHmiData.class);
        serviceEventHandler = mock(ServiceEventHandler.class);
        mMediaServiceEventListener = new ServiceEventListener(serviceEventHandler, mediaHmiData);
    }

    /**
     * @brief Method to test getMediaServiceListener()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getMediaServiceListener() throws Exception {

        Field mMediaServiceListenerField = mMediaServiceEventListener.getClass()
                .getDeclaredField("mMediaServiceListener");
        mMediaServiceListenerField.setAccessible(true);
        IMediaListener iMediaListener = (IMediaListener) mMediaServiceListenerField
                .get(mMediaServiceEventListener);
        assertEquals(iMediaListener, mMediaServiceEventListener.getMediaServiceListener());
    }

}
