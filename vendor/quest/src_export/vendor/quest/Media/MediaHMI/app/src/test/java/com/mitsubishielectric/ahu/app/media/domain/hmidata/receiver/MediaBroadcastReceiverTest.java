/**
 * @file       MediaBroadcastReceiverTest.java
 * @brief      This file contains implementation of MediaBroadcastReceiverTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.receiver;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class contains implementation of for MediaBroadcastReceiverTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaBroadcastReceiver.class})

public class MediaBroadcastReceiverTest extends MediaBaseTest{

    @InjectMocks
    MediaBroadcastReceiver mMediaBroadcastReceiver;
    /**
     * Mock variable to store the object of Context
     **/
    @Mock
    private Context mContext;
    /**
     * Mock variable to store the object of Intent
     **/
    @Mock
    private Intent mIntent;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;

    @Mock
    MediaHmiData mMediaHmiData;


    @Before
    public void setup() throws Exception {
        super.setUp();
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = getServiceInterfaceManager();
        when(mIntent.getAction()).thenReturn(MediaConstants.MEDIA_HMI_INIT_BROADCAST_ACTION);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        Whitebox.setInternalState(mMediaBroadcastReceiver, "mServiceInterfaceManager",
                mServiceInterfaceManager);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(mock(SourceStateInfo.class));
    }

    /**
     * Method to test MediaBroadcastReceiver.
     **/
    @Test
    public void testMediaBroadcastReceiver() throws Exception {
        MediaBroadcastReceiver mediaBroadcastReceiver = new MediaBroadcastReceiver();
    }

    /**
    * @breif Method to test OnReceive_isServiceReady.
    */
    @Test
    public void testOnReceive_isServiceReady() throws Exception {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaBroadcastReceiver.onReceive(mContext, mIntent);
    }

    /**
    * @breif Method to test OnReceive.
    */
    @Test
    public void testOnReceive() throws Exception {
        mMediaBroadcastReceiver.onReceive(mContext, mIntent);
    }

    /**
     * @breif Method to test handleIntentExtra.
     */
    @Test
    public void testHandleIntentExtra() throws Exception {

        setPrivateField(mIntent,"mIntent");
        setPrivateField(mContext,"mContext");
        setPrivateField(mock(MediaLiveModelImpl.class),"mMediaLiveModel");
        Bundle mBundle=mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mIntent.hasExtra(MediaConstants.WIDGET_BROADCAST_EXTRA)).thenReturn(true);
        Method method=mMediaBroadcastReceiver.getClass().getDeclaredMethod("handleIntentExtra");
        method.setAccessible(true);
        method.invoke(mMediaBroadcastReceiver);
        when(mIntent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)).thenReturn(true);
        when(mIntent.hasExtra(MediaConstants.WIDGET_BROADCAST_EXTRA)).thenReturn(false);

        when(mIntent.getBundleExtra(MediaConstants.STATUS_BAR_BUNDLE)).thenReturn(mBundle);
        AudioManager audioManager=mock(AudioManager.class);

        when(mContext.getSystemService(Context.AUDIO_SERVICE)).thenReturn(audioManager);
        method.invoke(mMediaBroadcastReceiver);

        when(mIntent.hasExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(true);
        when(mIntent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)).thenReturn(false);

        when(mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(mBundle);

        when(mBundle.containsKey(Constants.PHONE_CALL_BUNDLE_KEY)).thenReturn(true);
        method.invoke(mMediaBroadcastReceiver);

        Bundle mBundle1=mock(Bundle.class);
        when(mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(mBundle1);
        when(mIntent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)).thenReturn(true);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(null);
        Whitebox.invokeMethod(mMediaBroadcastReceiver, "handleIntentExtra");

        when(mBundle.getBoolean(MediaConstants.EXTRA_STATUS_BAR_PROJECTION_STATUS))
                .thenReturn(true);
        when(mMediaHmiData.getProjectionType(1)).thenReturn(Constants.ProjectionType.BAIDU_CARLIFE);
        when(mMediaHmiData.getTopActivity()).thenReturn(Constants.ScreenName.MEDIA);
        when(mMediaHmiData.getCurrentFragment()).thenReturn(MediaConstants.TabIndex.PLAYING);
        Whitebox.invokeMethod(mMediaBroadcastReceiver, "handleIntentExtra");
        when(mIntent.hasExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(true);
        when(mIntent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)).thenReturn(false);
        when(mBundle1.containsKey(Constants.PHONE_CALL_BUNDLE_KEY)).thenReturn(false);
        when(mBundle1.containsKey("source")).thenReturn(true);
        when(mBundle1.getInt("source")).thenReturn(Constants.SourceType.BTA);
        Whitebox.invokeMethod(mMediaBroadcastReceiver, "handleIntentExtra");
        when(mIntent.hasExtra(Constants.BROADCAST_HMI_EXTRA)).thenReturn(false);
        when(mIntent.hasExtra("WIDGET_SOURCE")).thenReturn(true);
        Whitebox.invokeMethod(mMediaBroadcastReceiver, "handleIntentExtra");



    }

    /**
     * @breif Method to test startLiveModel.
     */
    @Test
    public void test_startLiveModel() throws Exception {
        MediaHmiData mediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mediaHmiData);
        when(mediaHmiData.isServiceReady()).thenReturn(false);
        Whitebox.setInternalState(mMediaBroadcastReceiver, "mMediaLiveModel", mock(MediaLiveModelImpl.class));
        Whitebox.invokeMethod(mMediaBroadcastReceiver, "startLiveModel");
    }

    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField = mMediaBroadcastReceiver.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mMediaBroadcastReceiver,field);
    }

}