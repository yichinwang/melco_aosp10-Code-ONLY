/**
 * @file       SiriusxmSettingsListItemTest.java
 * @brief      This file contains implementation of SiriusxmSettingsListItemTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Gokul
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;


import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief This class contains implementation of for SiriusxmSettingsListItemTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmSettingsListItem.class})

public class SiriusxmSettingsListItemTest {

    /**
     * Variable to store mock object of MediaHmiData
     */
    SiriusxmSettingsListItem mSiriusxmSettingsListItem;

    /**
     * Variable to store mock object of mContext;
     */
    @Mock
    Context mContext;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mSiriusxmSettingsListItem =new SiriusxmSettingsListItem(SiriusXmConstants
                .SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION, MediaConstants.SettingsListState
                .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON);
    }

    @Test
    public void test_setItemType() {
        mSiriusxmSettingsListItem.setItemType(SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS);
        Assert.assertEquals(SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS,
                mSiriusxmSettingsListItem.getItemType());
    }

    @Test
    public void test_getItemType() {
        mSiriusxmSettingsListItem.setItemType(SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS);
        Assert.assertEquals(SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS,
                mSiriusxmSettingsListItem.getItemType());
    }

    @Test
    public void test_setSxmSettingsListItemId() {
        mSiriusxmSettingsListItem.setSxmSettingsListItemId(
                SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION);
        Assert.assertEquals(SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION,
                mSiriusxmSettingsListItem.getSxmSettingsListItemId());
    }

    @Test
    public void test_getSxmSettingsListItemName() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String name = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_artist_and_song_notification_text);
        mSiriusxmSettingsListItem.setSxmSettingsListItemName(
                name);
        Assert.assertEquals(name,
                mSiriusxmSettingsListItem.getSxmSettingsListItemName());
    }

    @Test
    public void test_getSxmSettingsListItemState() {
        mSiriusxmSettingsListItem.setSxmSettingsListItemState(
                MediaConstants.SettingsListState
                        .ENABLED);
        Assert.assertEquals(MediaConstants.SettingsListState
                        .ENABLED,
                mSiriusxmSettingsListItem.getSxmSettingsListItemState());
    }

}
