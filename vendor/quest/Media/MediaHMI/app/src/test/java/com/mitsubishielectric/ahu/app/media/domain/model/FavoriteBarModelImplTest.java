/**
 * @file       FavoriteBarModelImplTest.java
 * @brief      This file contains test implementation of FavoriteBarModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Kiran
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar.MediaStatusBarManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IFavoriteBarPresenter;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for FavoriteBarModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({FavoriteBarModelImpl.class, ServiceInterfaceManager.class, LogUtility.class,MediaKeySenseManager.class})

public class FavoriteBarModelImplTest {

    /**
     * Variable to store mock object of FavoriteBarModelImpl
     */
    @InjectMocks
    FavoriteBarModelImpl mFavoriteBarModelImpl;


    MediaHmiServiceInterface mediaHmiServiceInterface;

    /**
     * Variable to store mock object of IFavoriteBarPresenter
     */
    @Mock
    IFavoriteBarPresenter mFavoriteBarPresenter;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;
    @Mock
    MediaKeySenseManager mediaKeySenseManager ;

    /**
     * Variable to store the favorite list.
     */
    int mFavList[] = {
            MediaConstants.ITEM_INVALID,
            MediaConstants.ITEM_INVALID,
            MediaConstants.ITEM_INVALID
    };

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);
        PowerMockito.when(MediaKeySenseManager.getInstance()).thenReturn(mediaKeySenseManager);
        MockitoAnnotations.initMocks(this);
        mFavoriteBarModelImpl = new FavoriteBarModelImpl(mFavoriteBarPresenter);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        mediaHmiServiceInterface=mock(MediaHmiServiceInterface.class);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mediaHmiServiceInterface);
        RadioHmiData mRadioHMIData= mock(RadioHmiData.class);
        when(serviceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHMIData);
    }

    /*
     * @brief Method to test notifyEvent with FavoriteBarModelImplTestNOTIFY_SOURCE_STATE_CHANGE
     */
    @Test
    public void test_notifyEvent_source_state_change() {
        mFavoriteBarModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE
                , mSourceStateInfo);
    }

    /**
     * @brief Method to test notifyEvent with NOTIFY_FAVORITE_CHANGE
     */
    @Test
    public void test_notifyEvent_Favorite_change() {
        mFavoriteBarModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE
                , mFavList);
        verify(mFavoriteBarPresenter, times(1)).
                onNotifyFavoriteChange(mFavList);
    }

    /**
     * @brief Method to test notifyEvent with NOTIFY_MEDIA_INIT
     */
    @Test
    public void test_notifyEvent_default() {
        mFavoriteBarModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS, 1);
    }

    /**
     * @brief Method to test switchSource with any sourceType
     */
    @Test
    public void test_switch_source_any() {

        mFavoriteBarModelImpl.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test switchSource with any sourceType
     */
    @Test
    public void test_switch_source_any_else() {
        when(MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus())
                .thenReturn(MediaConstants.KeySenseMuteStatus.MUTE_ON);
        mFavoriteBarModelImpl.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test bt paired device available
     */
    @Test
    public void test_isBtPairedDeviceAvailable() {
        mFavoriteBarModelImpl.isBtPairedDeviceAvailable();
    }
}