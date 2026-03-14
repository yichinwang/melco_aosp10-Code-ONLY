package com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaKeySenseManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MediaUtils.class})

public class MediaKeySenseManagerTest {

    /**
     * Variable to store object of MediaKeySenseManager
     */
    MediaKeySenseManager mMediaKeySenseManager;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaUtils.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaKeySenseManager = MediaKeySenseManager.getInstance();
        Whitebox.setInternalState(mMediaKeySenseManager, "mContext", mContext);

    }

    /**
     * Method to test init .
     **/
    @Test
    public void test_init() {
        mMediaKeySenseManager.init(mContext);
    }

    /**
     * Method to test showKeySenseVolumeLimitPopup .
     **/
    @Test
    public void test_showKeySenseVolumeLimitPopup() {
        mMediaKeySenseManager.showKeySenseVolumeLimitPopup();
    }

    /**
     * Method to test showKeySenseEntertainmentMutePopup .
     **/
    @Test
    public void test_showKeySenseEntertainmentMutePopup() {
        Whitebox.setInternalState(mMediaKeySenseManager, "mKeySenseEntertainmentMuteStatus",
                MediaConstants.KeySenseMuteStatus.MUTE_ON);
        mMediaKeySenseManager.showKeySenseEntertainmentMutePopup();

//        MediaPopupManager mediaPopupManager = mock(MediaPopupManager.class);
//        doAnswer(invocation -> {
//            IMediaPopupCallback callback = invocation.getArgument(1);
//            callback.onPopupTimeout(100);
//            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE,
//                    MediaConstants.MediaPopupButtonId.BUTTON1);
//            return null;
//        }).when(mediaPopupManager).showPopup(any(), any());
//        mMediaKeySenseManager.showKeySenseEntertainmentMutePopup();

    }

    /**
     * Method to test getKeySenseVolumeLimitStatus .
     **/
    @Test
    public void test_getKeySenseVolumeLimitStatus() {
        mMediaKeySenseManager.getKeySenseVolumeLimitStatus();
    }

    /**
     * Method to test setKeySenseVolumeLimitStatus .
     **/
    @Test
    public void test_setKeySenseVolumeLimitStatus() {
        mMediaKeySenseManager.setKeySenseVolumeLimitStatus(1);
    }

    /**
     * Method to test getKeySenseEntertainmentMuteStatus .
     **/
    @Test
    public void test_getKeySenseEntertainmentMuteStatus() {
        when(MediaUtils.isSeven(mContext)).thenReturn(true);
        mMediaKeySenseManager.getKeySenseEntertainmentMuteStatus();
    }

    /**
     * Method to test setKeySenseEntertainmentMuteStatus .
     **/
    @Test
    public void test_setKeySenseEntertainmentMuteStatus() {
        mMediaKeySenseManager.setKeySenseEntertainmentMuteStatus(1);
    }
}