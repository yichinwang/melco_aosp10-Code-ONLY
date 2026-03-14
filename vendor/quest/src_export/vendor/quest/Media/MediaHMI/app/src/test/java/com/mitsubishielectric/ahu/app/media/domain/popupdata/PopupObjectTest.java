/**
 * @file        PopupObjectTest.java
 * @brief       This file contains test implementation of BrowseModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Gokul
 */
package com.mitsubishielectric.ahu.app.media.domain.popupdata;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests;
import com.mitsubishielectric.ahu.app.media.domain.model.BrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaModelImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.when;

/**
 * @brief Test for PopupObject class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaModelImpl.class, ServiceInterfaceManager.class})

public class PopupObjectTest {
    /**
     * Mock Instance of ExtPopupReqInfo
     */
    @Mock
    private ExtPopupReqInfo mExtPopupReqInfo;

    /**
     * Mock Instance of ExtPopupNotificationListener
     */
    @Mock
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Mock Instance of {@link PopupHandlerListener}
     */
    @Mock
    private PopupHandlerListener mPopupHandlerLister;

    /**
     * Mock Instance of PopupObject
     */
    @InjectMocks
    private  PopupObject mPopupObject;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test method to test new instance of PopupObject
     */
    @Test
    public void  test_init() {
        PopupObject popupObject= new PopupObject(mExtPopupReqInfo,
                mExtPopupNotificationListener, mPopupHandlerLister);
        Assert.assertNotNull(popupObject);
    }

    /**
     * @brief Test method to test setExtPopupReqInfo
     */
    @Test
    public void test_setExtPopupReqInfo() {
       mPopupObject.setExtPopupReqInfo(mExtPopupReqInfo);
       Assert.assertEquals(mExtPopupReqInfo,mPopupObject.getExtPopupReqInfo());
    }

    /**
     * @brief Test method to test getExtPopupReqInfo
     */
    @Test
    public void test_getExtPopupReqInfo() {
        mPopupObject.setExtPopupReqInfo(mExtPopupReqInfo);
        Assert.assertEquals(mExtPopupReqInfo,mPopupObject.getExtPopupReqInfo());
    }

    /**
     * @brief Test method to test setExtPopupNotificationListener
     */
    @Test
    public void test_setExtPopupNotificationListener() {
        mPopupObject.setExtPopupNotificationListener(mExtPopupNotificationListener);
        Assert.assertEquals(mExtPopupNotificationListener,mPopupObject.getExtPopupNotificationListener());
    }

    /**
     * @brief Test method to test setExtPopupNotificationListener
     */
    @Test
    public void test_getExtPopupNotificationListener() {
        mPopupObject.setExtPopupNotificationListener(mExtPopupNotificationListener);
        Assert.assertEquals(mExtPopupNotificationListener,mPopupObject.getExtPopupNotificationListener());
    }

    /**
     * @brief Test method to test setPopupHandlerLister
     */
    @Test
    public void test_setPopupHandlerLister() {
        mPopupObject.setPopupHandlerLister(mPopupHandlerLister);
        Assert.assertEquals(mPopupHandlerLister,mPopupObject.getPopupHandlerLister());
    }

    /**
     * @brief Test method to test getPopupHandlerLister
     */
    @Test
    public void test_getPopupHandlerLister() {
        mPopupObject.setPopupHandlerLister(mPopupHandlerLister);
        Assert.assertEquals(mPopupHandlerLister,mPopupObject.getPopupHandlerLister());
    }

}
