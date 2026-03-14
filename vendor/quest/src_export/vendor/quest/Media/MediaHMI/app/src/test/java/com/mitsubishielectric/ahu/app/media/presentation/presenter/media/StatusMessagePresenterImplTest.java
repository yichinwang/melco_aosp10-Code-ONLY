/**
 * @file       StatusMessagePresenterImplTest.java
 * @brief      This file contains test implementation of StatusMessagePresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.media.StatusMessageModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IStatusMessageView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({StatusMessagePresenterImpl.class, LogUtility.class})
/**
 * @brief Test for StatusMessagePresenterImpl class.
 */
public class StatusMessagePresenterImplTest {

    /**
     * Variable to store mock object of StatusMessageModelImpl
     */
    @Mock
    IStatusMessageView mIStatusMessageView;

    /**
     * Variable to store mock object of StatusMessagePresenterImpl
     */
    @InjectMocks
    StatusMessagePresenterImpl mStatusMessagePresenterImpl;

    /**
     * Variable to store mock object of StatusMessageModelImpl
     */
    @Mock
    StatusMessageModelImpl mStatusMessageModelImpl;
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
        mStatusMessagePresenterImpl = new StatusMessagePresenterImpl(mIStatusMessageView);
        Whitebox.setInternalState(mStatusMessagePresenterImpl, "mStatusMessageModel", mStatusMessageModelImpl);
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() {
        mStatusMessagePresenterImpl.getCurrentTrackInfo();
        verify(mStatusMessageModelImpl, times(1)).getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getDeviceName
     */
    @Test
    public void test_getDeviceName() {
        mStatusMessagePresenterImpl.getDeviceName(Constants.SourceType.NONE);
        verify(mStatusMessageModelImpl, times(1)).getDeviceName(Constants.SourceType.NONE);
    }
}
