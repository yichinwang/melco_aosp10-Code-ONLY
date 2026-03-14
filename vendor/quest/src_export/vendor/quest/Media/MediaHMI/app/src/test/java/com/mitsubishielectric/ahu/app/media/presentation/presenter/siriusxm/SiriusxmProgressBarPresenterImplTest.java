/**
 * @file       SiriusxmProgressBarPresenterImplTest.java
 * @brief      This file contains test implementation of SiriusxmProgressBarPresenterImplTest class
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.BuildConfig;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmProgressBarModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmProgressBarView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for SiriusxmPlayingPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@Config(constants = BuildConfig.class)
@PrepareForTest({ServiceInterfaceManager.class, Log.class, LogUtility.class})

public class SiriusxmProgressBarPresenterImplTest {
    /**
     * Variable to store object of SiriusxmProgressBarPresenterImpl.
     */
    @InjectMocks
    SiriusxmProgressBarPresenterImpl mSiriusxmProgressBarPresenter;

    /**
     * Variable to store mock object of ISiriusxmProgressBarView.
     */
    @Mock
    ISiriusxmProgressBarView mSiriusxmProgressBarView;

    /**
     * Variable to store LiveProgress.
     */
    @Mock
    LiveProgress mLiveProgress;

    /**
     * Variable to store SiriusxmProgressBarModelImpl.
     */
    SiriusxmProgressBarModelImpl mSiriusxmProgressBarModel;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    private ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;


    /**
     * @brief Method to invoke constructor of SiriusxmPlayingPresenterImpl
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmProgressBarModel = new SiriusxmProgressBarModelImpl(mSiriusxmProgressBarPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);

    }

    /**
     * @brief Method to test onNotifyLiveProgressChange().
     */
    @Test
    public void test_onNotifyLiveProgressChange() {
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(mLiveProgress);
        verify(mSiriusxmProgressBarView, times(0)).updateTimeStamp("LIVE");
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange().
     */
    @Test
    public void test_onNotifyLiveProgressChangeForNonLive() {
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setTimeToLive(1000);
        liveProgress.setPlayPercentOfFilledBuffer(30);
        liveProgress.setBufferFillPercentOfTotalBuffer(1);
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(liveProgress);
        verify(mSiriusxmProgressBarView, atLeastOnce()).updateTimeStamp("-00:01");
        verify(mSiriusxmProgressBarView, atLeastOnce()).playPercentOfFilledBuffer(1);
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange() for null value.
     */
    @Test
    public void test_onNotifyLiveProgressChange_ForNull() {
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(null);
        verify(mSiriusxmProgressBarView, never()).updateTimeStamp("LIVE");
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange().
     */
    @Test
    public void test_onNotifyLiveProgressChangeForFilledBuffer() {
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setTimeToLive(1000);
        liveProgress.setPlayPercentOfFilledBuffer(30);
        liveProgress.setPlayPercentOfTotalBuffer(30);
        liveProgress.setBufferFillPercentOfTotalBuffer(1);
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(liveProgress);
        verify(mSiriusxmProgressBarView, atLeastOnce()).updateTimeStamp("-00:01");
        verify(mSiriusxmProgressBarView, atLeastOnce()).playPercentOfFilledBuffer(-29);
        verify(mSiriusxmProgressBarView, atLeastOnce()).totalBufferPercent(1);
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange for default time to live values.
     */
    @Test
    public void test_onNotifyLiveProgressChangeForFilledBufferDefault() {
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setTimeToLive(0);
        liveProgress.setBufferFillPercentOfTotalBuffer(1);
        liveProgress.setPlayPercentOfFilledBuffer(30);
        liveProgress.setPlayPercentOfTotalBuffer(30);
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(liveProgress);
        verify(mSiriusxmProgressBarView, times(0)).updateTimeStamp("LIVE");
        verify(mSiriusxmProgressBarView, times(1)).playPercentOfFilledBuffer(0);
        verify(mSiriusxmProgressBarView, times(0)).totalBufferPercent(0);
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange for total buffer.
     */
    @Test
    public void test_onNotifyLiveProgressChangeForTotalBuffer() {
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setTimeToLive(0);
        liveProgress.setPlayPercentOfFilledBuffer(0);
        liveProgress.setPlayPercentOfTotalBuffer(0);
        mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(liveProgress);
        verify(mSiriusxmProgressBarView, times(0)).updateTimeStamp("LIVE");
        verify(mSiriusxmProgressBarView, times(1)).playPercentOfFilledBuffer(0);
        verify(mSiriusxmProgressBarView, times(1)).totalBufferPercent(0);
    }

    /**
     * @brief Method to test getCurrentLiveProgress for total buffer.
     */
    @Test
    public void test_getCurrentLiveProgress() {
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setTimeToLive(0);
        liveProgress.setPlayPercentOfFilledBuffer(0);
        liveProgress.setPlayPercentOfTotalBuffer(0);
        when(mSiriusxmProgressBarPresenter.getCurrentLiveProgress()).thenReturn(liveProgress);
        assertEquals(liveProgress, mSiriusxmProgressBarPresenter.getCurrentLiveProgress());
    }

    /**
     * @brief Method to test getCurrentLiveProgress for null.
     */
    @Test
    public void test_getCurrentLiveProgressForNull() {
        when(mSiriusxmProgressBarPresenter.getCurrentLiveProgress()).thenReturn(null);
        assertEquals(null, mSiriusxmProgressBarPresenter.getCurrentLiveProgress());
    }
}
