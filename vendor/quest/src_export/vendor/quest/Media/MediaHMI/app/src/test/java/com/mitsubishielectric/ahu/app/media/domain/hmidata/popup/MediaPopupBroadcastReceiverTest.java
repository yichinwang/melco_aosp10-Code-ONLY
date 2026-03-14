/**
 * @file       MediaPopupBroadcastReceiverTest.java
 * @brief      This file contains implementation of MediaPopupBroadcastReceiverTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

/**
 * @brief This class contains impilmetationof for MediaPopupBroadcastReceiverTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaPopupBroadcastReceiver.class})

public class MediaPopupBroadcastReceiverTest extends MediaBaseTest{
    @InjectMocks
    MediaPopupBroadcastReceiver mMediaPopupBroadcastReceiver;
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

    @Before
    public void setup() throws Exception {
        super.setUp();
        MockitoAnnotations.initMocks(this);
    }

    /**
    * @breif Method to test OnReceive method on MediaPopupBroadcastReceiver.
    */
    @Test
    public void testOnReceive() throws Exception {
        mMediaPopupBroadcastReceiver.onReceive(mContext, mIntent);
    }
}