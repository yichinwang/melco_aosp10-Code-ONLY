/**
 * @file       RadioImageInfoListenerTest.java
 * @brief      This file contains test implementation of RadioImageInfoListener class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sumesh S S
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.os.IBinder;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Test class for RadioImageInfoListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioImageInfoListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioImageInfoListenerTest {

    /**
     * Variable for ServiceEventHandler instance
     */
    @Mock
    ServiceEventHandler mServiceEventHandler;

    /**
     * Variable for RadioImageInfoListener instance
     */
    RadioImageInfoListener radioImageInfoListener;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        radioImageInfoListener=new RadioImageInfoListener(mServiceEventHandler);
    }

    /**
     * @brief Function to test OnStationLogoChanged
     */
    @Test
    public void testOnStationLogoChanged() throws Exception {
        radioImageInfoListener.onStationLogoChanged(new StationInfo());
    }

    /**
     * @brief Function to test OnAlbumArtChanged
     */
    @Test
    public void testOnAlbumArtChanged() throws Exception {
        //radioImageInfoListener.onAlbumArtChanged(new MetaInfo("title", "artist", "album", "composer", "conductor", "band", "comment", "composition", "movement", "radioText"));
    }

    /**
     * @brief Function to test OnRequestAlbumArt
     */
    @Test
    public void testOnRequestAlbumArt() throws Exception {
        //radioImageInfoListener.onRequestAlbumArt(0, new MetaInfo("title", "artist", "album", "composer", "conductor", "band", "comment", "composition", "movement", "radioText"));
    }

    /**
     * @brief Function to test GetRadioImageInfoCallback
     */
    @Test
    public void testGetRadioImageInfoCallback() throws Exception {
        IRadioImageInfoCallback result = radioImageInfoListener.getRadioImageInfoCallback();

    }

    /**
     * @brief Function to test onDisplayImageTypeChanged
     */
    @Test
    public void test_onDisplayImageTypeChanged() throws Exception {
        radioImageInfoListener.onDisplayImageTypeChanged(RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Function to test onDisplayImageTypeChanged
     */
    @Test
    public void test_onDisplayImageTypeChangedOFF() throws Exception {
        radioImageInfoListener.onDisplayImageTypeChanged(RadioConstants.ZERO_VALUE);
    }



}