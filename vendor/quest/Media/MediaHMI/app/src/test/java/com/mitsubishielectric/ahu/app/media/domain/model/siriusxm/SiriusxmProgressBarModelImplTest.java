/**
 * @file       SiriusxmProgressBarModelImplTest.java
 * @brief      This file contains test implementation of SiriusxmProgressBarModelImpl class
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmProgressBarPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import java.util.HashMap;

/**
 * @brief Test for MetadataModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmProgressBarModelImplTest {
    /**
     * Variable to store object of SiriusxmProgressBarModelImpl.
     */
    SiriusxmProgressBarModelImpl mSiriusxmProgressBarModel;

    /**
     * Variable to store mock object of ISiriusxmProgressBarPresenter.
     */
    @Mock
    ISiriusxmProgressBarPresenter mSiriusxmProgressBarPresenter;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store LiveProgress object.
     */
    @Mock
    LiveProgress mLiveProgress;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmProgressBarModel = new SiriusxmProgressBarModelImpl(mSiriusxmProgressBarPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_LIVE_PROGRESS_CHANGE.
     */
    @Test
    public void test_notifyEvent_liveprogress() {
        mSiriusxmProgressBarModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_LIVE_PROGRESS_CHANGE, mLiveProgress);
        verify(mSiriusxmProgressBarPresenter, times(1)).onNotifyLiveProgressChange(mLiveProgress);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_LIVE_PROGRESS_CHANGE with null.
     */
    @Test
    public void test_notifyEvent_liveprogress_fornull() {
        mSiriusxmProgressBarModel.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_LIVE_PROGRESS_CHANGE, null);
        verify(mSiriusxmProgressBarPresenter, times(1)).onNotifyLiveProgressChange(null);
    }

    /**
     * @brief Method to test getCurrentLiveProgress.
     */
    @Test
    public void test_getCurrentLiveProgress() {
        mSiriusxmProgressBarModel.getCurrentLiveProgress();
    }
}
