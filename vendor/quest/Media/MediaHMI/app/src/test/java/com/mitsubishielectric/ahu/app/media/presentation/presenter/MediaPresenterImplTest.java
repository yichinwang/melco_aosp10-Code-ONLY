/**
 * @file       MediaPresenterImplTest.java
 * @brief      This file contains test implementation of MediaPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaModel;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM;
import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.CONST_ZERO;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaPresenterImpl.class, LogUtility.class})
/**
 * @brief Test for MediaPresenterImpl class.
 */
public class MediaPresenterImplTest {

    /**
     * Variable to store mock object of IMediaView
     */
    @Mock
    IMediaView mMediaView;

    /**
     * Variable to store mock object of MediaPresenterImpl
     */
    MediaPresenterImpl mMediaPresenterImpl;

    /**
     * Variable to store mock object of MediaModelImpl
     */
    @Mock
    MediaModelImpl mMediaModelImpl;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of IMediaBaseModel
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable store mock object of IMediaModel
     */
    @Mock
    IMediaModel mMediaModel;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;
    private LogUtility logUtility;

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
        mMediaPresenterImpl = new MediaPresenterImpl(mMediaView);
        Whitebox.setInternalState(mMediaPresenterImpl, "mMediaBaseModel", mMediaBaseModel);
        Whitebox.setInternalState(mMediaPresenterImpl, "mMediaModel", mMediaModel);
    }

    /**
     * @brief Method to test start
     */
    @Test
    public void test_start() {
        mMediaPresenterImpl.start();
        verify(mMediaBaseModel, times(1)).start();
    }

    /**
     * @brief Method to test stop
     */
    @Test
    public void test_stop() {
        mMediaPresenterImpl.stop();
        verify(mMediaBaseModel, times(1)).stop();
    }

    /**
     * @brief Method to test getCurrentSource
     */
    @Test
    public void test_getCurrentSource() {
        Mockito.when(mMediaBaseModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mMediaPresenterImpl.getCurrentSourceState());
    }

    /**
     * @brief Method to test initialize
     */
    @Test
    public void test_initialize() {
        mMediaPresenterImpl.initialize(mContext, MediaConstants.ApplicationType.MEDIA_HMI);
        verify(mMediaModel, times(1)).initialize(mContext, MediaConstants.ApplicationType.MEDIA_HMI);
    }

    /**
     * @brief Method to test deInitialize
     */
    @Test
    public void test_deInitialize() {
        mMediaPresenterImpl.deInitialize();
        verify(mMediaModel, times(1)).deInitialize();
    }

    /**
     * @brief Method to test onMediaInitialize with true
     */
    @Test
    public void test_onMediaInitialize_true() {
        mMediaPresenterImpl.onMediaInitialize(true);
        verify(mMediaView, times(1)).onMediaInitialize(true);
    }

    /**
     * @brief Method to test onMediaInitialize with false
     */
    @Test
    public void test_onMediaInitialize_false() {
        mMediaPresenterImpl.onMediaInitialize(false);
        verify(mMediaView, times(1)).onMediaInitialize(false);
    }

    /**
     * @brief Method to test test_onMediaResume
     */
    @Test
    public void test_onMediaResume() {
        mMediaPresenterImpl.onMediaResume();
        verify(mMediaModel, times(1)).onMediaResume();
    }

    /**
     * @brief Method to test onMediaPause
     */
    @Test
    public void test_onMediaPause() {
        mMediaPresenterImpl.onMediaPause();
        verify(mMediaModel, times(1)).onMediaPause();
    }

    /**
     * @brief Method to test isRadioServiceBound
     */
    @Test
    public void test_isRadioServiceBound() {
        mMediaPresenterImpl.isRadioServiceBound();
        verify(mMediaModel, times(1)).isRadioServiceBound();
    }

    /**
     * @brief Method to test onNotifySourceStateChange
     */
    @Test
    public void test_onNotifySourceStateChange() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.DEFAULT_INT_VALUE_ONE);
        mMediaPresenterImpl.onNotifySourceStateChange(sourceStateInfo);
        verify(mMediaView, times(1)).onNotifySourceStateChange(sourceStateInfo);
    }

    /**
     * @brief Method to test onWaveBandChanged
     */
    @Test
    public void test_onWaveBandChanged() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.DEFAULT_INT_VALUE_ONE);
        mMediaPresenterImpl.onWaveBandChanged(sourceStateInfo);
        verify(mMediaView, times(1)).onWaveBandChanged(sourceStateInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(Constants.DEFAULT_INT_VALUE_ONE);
        mMediaPresenterImpl.onNotifyDeviceConnection(deviceConnectionInfo);
        verify(mMediaView, times(1)).onNotifyDeviceConnection(deviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyCameraStatus
     */
    @Test
    public void test_onNotifyCameraStatus() {
        mMediaPresenterImpl.onNotifyCameraStatus(Constants.DEFAULT_INT_VALUE_ONE);
        verify(mMediaView, times(1)).onNotifyCameraStatus(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyProjectionSourceActiveStatus
     */
    @Test
    public void test_notifyProjectionSourceActiveStatus() {
        mMediaPresenterImpl.notifyProjectionSourceActiveStatus(true);
        verify(mMediaView, times(1)).notifyProjectionSourceActiveStatus(true);
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent
     */
    @Test
    public void test_sxmScreenNavigationEvent() {
        String name = BUNDLE_SCREEN_NAME_SXM;
        mMediaPresenterImpl.sxmScreenNavigationEvent(name);
        verify(mMediaView, times(1)).sxmScreenNavigationEvent(name);
    }


    /**
     * @brief Method to test isSiriusServiceBound
     */
    @Test
    public void test_isSiriusServiceBound() {
        Mockito.when(mMediaPresenterImpl.isSiriusServiceBound()).thenReturn(true);
        assertEquals(true, mMediaPresenterImpl.isSiriusServiceBound());
    }

    /**
     * @brief Method to test getTopActivity
     */
    @Test
    public void test_getTopActivity() {
        Mockito.when(mMediaPresenterImpl.getTopActivity()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mMediaModel.getTopActivity());
    }

}
