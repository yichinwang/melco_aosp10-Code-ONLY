/**
 * @file      MtpSearchCallbackTest.java
 * @brief     This file contains the Junit test cases for MtpSearchCallback class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Gokul
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MtpServiceClient.class})
public class MtpSearchCallbackTest {
    /**
     * Member variable for keeping the instance of MtpSearchCallback
     */
    private MtpSearchCallback mtpSearchCallback;

    /**
     * Member variable for keeping the mock object of IMtpServiceNotification.
     */
    @Mock
    private IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Member variable for keeping the mock object of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.mockStatic(MtpServiceClient.class);
        MockitoAnnotations.initMocks(this);
        mMtpServiceClient = mock(MtpServiceClient.class);
        PowerMockito.when(MtpServiceClient.getInstance())
                .thenReturn(mMtpServiceClient);
        mMtpServiceClient = MtpServiceClient.getInstance();
        mtpSearchCallback = new MtpSearchCallback();
    }

    /**
     * brief Method to test setCanNotifyWithSize method.
     */
    @Test
    public void test_setCanNotifyWithSize() {
        mtpSearchCallback.setCanNotifyWithSize(true);
        Assert.assertTrue(mtpSearchCallback.canNotifyWithSize());
    }

    /**
     * brief Method to test initMtpServiceNotification method.
     */
    @Test
    public void test_initMtpServiceNotification() {
        mtpSearchCallback.initMtpServiceNotification(mIMtpServiceNotification);
    }

    /**
     * brief Method to test onError method.
     */
    @Test
    public void test_onError() {
        mtpSearchCallback.onError("",new Bundle());
    }

    /**
     * brief Method to test onSearchResult method.
     */
    @Test
    public void test_onSearchResult() {
        List<MediaBrowserCompat.MediaItem> mediaItems = new ArrayList<>();
        mtpSearchCallback.onSearchResult("",new Bundle(),mediaItems);
    }

}
