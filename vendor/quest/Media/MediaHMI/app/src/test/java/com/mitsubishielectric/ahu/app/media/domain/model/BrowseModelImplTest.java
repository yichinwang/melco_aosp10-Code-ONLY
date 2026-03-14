/**
 * @file       BrowseModelImplTest.java
 * @brief      This file contains test implementation of BrowseModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Lincy Babu
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;


import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Bundle;
import android.os.Message;

/**
 * @brief Test for BrowseModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BrowseModelImpl.class, ServiceInterfaceManager.class, LogUtility.class})
public class BrowseModelImplTest {

    /**
     * Mock of BrowseModelImpl
     */
    @Mock
    BrowseModelImpl mBrowseModelImpl;

    /**
     * Variable to store object of MediaIndexingStatus
     */
    @Mock
    private MediaIndexingStatus mIndexingStatus;

    /**
     * Variable to store object of MediaHmiServiceInterface
     */
    MediaHmiServiceInterface mediaHmiServiceInterface;

    /**
     * Mock of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Mock of IBrowsePresenter
     */
    @Mock
    IBrowsePresenter mBrowsePresenter;

    /**
     * Constant variable to store Invalid value
     */
    int ITEM_INVALID = -1;
    private LogUtility logUtility;

    /**
     * @brief Method to invoke the constructor of BrowseModelImpl
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        Mockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        mBrowseModelImpl = new BrowseModelImpl(mBrowsePresenter);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mediaHmiServiceInterface);
        when(mBrowseModelImpl.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mBrowseModelImpl.getIndexingStatus()).thenReturn(mIndexingStatus);
    }

    /**
     * @brief Method to test getIndexingStatus with started
     */
    @Test
    public void test_getIndexingStatus_started() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        mBrowseModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mBrowseModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        mBrowseModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(mIndexingStatus);
        assertEquals(Constants.DEFAULT_INT_VALUE_ZERO,
                mBrowseModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with not available
     */
    @Test
    public void test_getIndexingStatus_not_available() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE,
                        MediaConstants.CONST_ZERO);
        when(mMediaHmiData.getIndexingStatus()).thenReturn(mIndexingStatus);
        assertEquals(mIndexingStatus,
                mBrowseModelImpl.getIndexingStatus());
    }

    /**
     * @brief Method to test getIndexingStatus with in progress
     */
    @Test
    public void test_getIndexingStatus_in_progress() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE,
                        MediaConstants.CONST_ZERO);
        when(mMediaHmiData.getIndexingStatus()).thenReturn(mIndexingStatus);
        assertEquals(mIndexingStatus,
                mBrowseModelImpl.getIndexingStatus());

    }

    /**
     * @brief Method to test getIndexingStatus with invalid
     */
    @Test
    public void test_getIndexingStatus_invalid() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(ITEM_INVALID, MediaConstants.CONST_ZERO);
        mBrowseModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);

    }

    /**
     * @brief Method to test playConfirmationTone with invalid value
     */
    @Test(expected = Exception.class)
    public void test_playConfirmationTone_invalid() {
        mBrowseModelImpl.playConfirmationTone(Constants.INVALID_VALUE);

    }

    /**
     * @brief Method to test playConfirmationTone
     */

    @Test(expected = Exception.class)
    public void test_playConfirmationTone() {
        mBrowseModelImpl.playConfirmationTone(
                Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test(expected = Exception.class)
    public void stopSeek(){
        mBrowseModelImpl.stopSeek();

    }

}