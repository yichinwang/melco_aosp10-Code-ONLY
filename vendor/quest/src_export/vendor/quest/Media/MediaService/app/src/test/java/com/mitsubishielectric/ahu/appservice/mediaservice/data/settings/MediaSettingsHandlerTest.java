/**
 * @file        MediaSettingsHandlerTest.java
 * @brief       This file contains the Junit test cases for MediaSettingsHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaSettingsHandler class.
 */
@RunWith(PowerMockRunner.class)

@PrepareForTest({LogUtility.class, AudioModeManager.VolumeInfo.class, AudioModeManager.AudioSettings.class, PersonalAccountManager.class})

public class MediaSettingsHandlerTest {

    /**
     * Instance of MediaSettingsHandler
     */
    private MediaSettingsHandler mMediaSettingsHandler;

    /**
     * Instance of WeakReference
     */
    @Mock
    private WeakReference<MediaSettingsManager> mMediaSettingsInstance;

    /**
     * Instance of MediaSettingsManager
     */
    private MediaSettingsManager mMediaSettingsManager;

    /**
     * Instance of MediaSettingsManager
     */
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of LogUtility
     * */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of Message
     */
    @Mock
    private Message mMessage = new Message();

    /**
     * @brief This method is similar to constructor used for initializations required.
     * @exception Exception: Handles unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        mPersonalAccountManager = mock(PersonalAccountManager.class);
        mMediaSettingsManager = mock(MediaSettingsManager.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
        mMediaSettingsHandler = new MediaSettingsHandler(mMediaSettingsManager);
    }

    /**
     * @brief Method to test handleMessage call.
     */
    @Test
    public void test_handleMessage_balanceAndFade() throws RemoteException {
        Mockito.when(mMediaSettingsInstance.get()).thenReturn(mMediaSettingsManager);
        Mockito.when(mMediaSettingsManager.beginBroadcast()).thenReturn(1);
        RemoteCallbackList<IMediaSettingsListener> remoteCallbackList = mock(RemoteCallbackList.class);
        when(mMediaSettingsManager.getCallbackList()).thenReturn(remoteCallbackList);
        IMediaSettingsListener iMediaSettingsListener = mock(IMediaSettingsListener.class);
        when(remoteCallbackList.getBroadcastItem(anyInt())).thenReturn(iMediaSettingsListener);
        EqualizerValues equalizerValues = mock(EqualizerValues.class);
        VolumeData volumeData = mock(VolumeData.class);
        BalanceFadeValues balanceFadeValues = mock(BalanceFadeValues.class);
        mMessage.arg1 = 0;
        mMessage.arg2 = 0;
        for (int i = 0; i < 12; i++) {
            mMessage.what = i;
            mMessage.obj = i;
            if (i == 6) {
                mMessage.obj = equalizerValues;
            } else if (i == 11) {
                mMessage.obj = volumeData;
            } else if (i == 8) {
                mMessage.obj = balanceFadeValues;
            }
            mMediaSettingsHandler.handleMessage(mMessage);
        }
        mMessage.what = Constants.SettingsAidlTags.SOURCE_CHANGE;
        mMessage.obj = 13;
        mMediaSettingsHandler.handleMessage(mMessage);
        mMessage.what = Constants.SettingsAidlTags.SURROUND_SOUND_AVAILABILITY_CHANGE;
        mMessage.obj = true;
        mMediaSettingsHandler.handleMessage(mMessage);
        doThrow(RemoteException.class).when(iMediaSettingsListener).onSurroundSoundAvailabilityChange(anyBoolean());
        mMediaSettingsHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(iMediaSettingsListener).onSurroundSoundAvailabilityChange(anyBoolean());
        mMediaSettingsHandler.handleMessage(mMessage);
    }
}