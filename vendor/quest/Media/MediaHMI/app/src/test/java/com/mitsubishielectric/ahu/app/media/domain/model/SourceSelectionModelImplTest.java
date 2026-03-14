/**
 * @file       SourceSelectionModelImplTest.java
 * @brief      This file contains test implementation of SourceSelectionModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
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
import org.powermock.reflect.Whitebox;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceSelectionModelImpl.class, LogUtility.class,
        ServiceInterfaceManager.class, MediaBaseModelImpl.class})
//
/**
 * @brief Test for SourceSelectionModelImpl class.
 */

public class SourceSelectionModelImplTest {

    /**
     * Variable to store mock object of ISourceSelectionPresenter
     */
    @Mock
    ISourceSelectionPresenter mSourceSelectionPresenter;


    /**
     * Variable to store mock object of SourceSelectionModelImpl
     */
    SourceSelectionModelImpl mSourceSelectionModelImpl;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store the object of MediaHmiData.
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store the object of MediaHmiServiceInterface.
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store the object of RadioHmiData.
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store the object of RadioHmiData.
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                IAuxPlayingPresenter.class));
        MockitoAnnotations.initMocks(this);        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mSourceSelectionModelImpl= new SourceSelectionModelImpl(mSourceSelectionPresenter);
        MediaBaseModelImpl model = mSourceSelectionModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", Mockito.mock(LogUtility.class));
        Whitebox.setInternalState(mSourceSelectionModelImpl, "mLogUtility", Mockito.mock(LogUtility.class));
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_SOURCE_CHANGE
     */
    @Test
    public void test_notifyEvent_source_change() {
        mSourceSelectionModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, mSourceStateInfo);
        verify(mSourceSelectionPresenter, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_usb_connect() {
        mSourceSelectionModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, mDeviceConnectionInfo);
        verify(mSourceSelectionPresenter, times(1)).
                onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND
     */
    @Test
    public void test_notifyEvent_change_wave_band_null() {
        mSourceSelectionModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND, null);
        verify(mSourceSelectionPresenter, times(1)).
                onWaveBandChanged(null);
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_BIND_STATUS
     */
    @Test
    public void test_notifyEvent_default() {
        mSourceSelectionModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS,
                1);
    }

    /**
     * @brief Method to test playConfirmationTone with invalid value
     */
    @Test
    public void test_playConfirmationTone_invalid() {
        mSourceSelectionModelImpl.playConfirmationTone(Constants.INVALID_VALUE);
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        mSourceSelectionModelImpl.playConfirmationTone(
                Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
    }

    /**
     * @brief Method to test switchSource with any source
     */
    @Test
    public void test_switchSource_any() {
        mSourceSelectionModelImpl.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test getJudgementState with zero
     */
    @Test
    public void test_getJudgementState_zero() {
        mSourceSelectionModelImpl.getMediaHmiData().setJudgementState(CONST_ZERO,0);
        assertEquals(CONST_ZERO, mSourceSelectionModelImpl
                .getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test getJudgementState with negative value
     */
    @Test
    public void test_getJudgementState_negetive() {
        when(mMediaHmiData.getJudgementState(Constants.JudgmentType.TYPE_4))
                .thenReturn(ITEM_INVALID);
        assertEquals(ITEM_INVALID, mSourceSelectionModelImpl
                .getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test getJudgementState with positive value
     */
    @Test
    public void test_getJudgementState_positive() {
        mSourceSelectionModelImpl.getMediaHmiData().setJudgementState(CONST_ONE,1);
        when(mSourceSelectionModelImpl
                .getJudgementState(Constants.JudgmentType.TYPE_4)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSourceSelectionModelImpl
                .getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test bt paired device available
     */
    @Test
    public void test_isBtPairedDeviceAvailable() {
        mSourceSelectionModelImpl.isBtPairedDeviceAvailable();
    }
}