/**
 * @file       StatusMessageModelImplTest.java
 * @brief      This file contains test implementation of StatusMessageModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IStatusMessagePresenter;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for StatusMessageModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({StatusMessageModelImpl.class, ServiceInterfaceManager.class, LogUtility.class})

public class StatusMessageModelImplTest {

    /**
     * variable to store mock object of StatusMessageModelImpl
     */
    @InjectMocks
    StatusMessageModelImpl mStatusMessageModelImpl;

    /**
     * Variable to store mock object of IStatusMessagePresenter
     */
    @Mock
    IStatusMessagePresenter mStatusMessagePresenter;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Instance of  LogUtility class
     **/
    LogUtility mLogUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        mLogUtility = mock(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
    }

    /**
     * @brief Method to test getCurrentTrackInfo with null
     */
    @Test
    public void test_getCurrentTrackInfo_null() {
        Mockito.when(mMediaHmiData.getCurrentTrackData()).thenReturn(null);
        assertEquals(null, mStatusMessageModelImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() {
        Mockito.when(mMediaHmiData.getCurrentTrackData()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mStatusMessageModelImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getDeviceName
     */
    @Test
    public void test_getDeviceName() {
        StatusMessageModelImpl statusMessageModel = Mockito.spy(mStatusMessageModelImpl);
        statusMessageModel.getDeviceName(Constants.SourceType.NONE);
        verify(statusMessageModel, times(1)).getDeviceName(Constants.SourceType.NONE);
    }


    /**
     * Method to test notifyEvent.
     **/
    @Test
    public void test_notifyEvent() throws Exception {
        mStatusMessageModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE
                , (Object[]) null);

        mStatusMessageModelImpl.notifyEvent(1
                , (Object[]) null);
    }


    /**
     * Method to test StatusMessageModelImpl.
     **/
    @Test
    public void test_StatusMessageModelImpl() throws Exception {
        mStatusMessageModelImpl = new StatusMessageModelImpl(mock(IStatusMessagePresenter.class));
    }
}