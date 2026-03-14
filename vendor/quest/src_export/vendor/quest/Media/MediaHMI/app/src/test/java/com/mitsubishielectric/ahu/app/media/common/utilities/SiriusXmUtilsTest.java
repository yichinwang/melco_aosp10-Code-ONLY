/**
 * @file        SiriusXmUtilsTest.java
 * @brief       This file contains implementation of SiriusXmUtilsTest
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.View;

import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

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
import org.robolectric.annotation.Config;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmUtils.class, MediaStringConstants.class, ResourceHandler.class})

public class SiriusXmUtilsTest {
    /**
     * Mock instance of SiriusxmUtils class
     */
    @Mock
    SiriusxmUtils mSiriusxmUtils;

    /**
     * Mock instance of PresetInfo
     */
    @Mock
    PresetInfo mPresetInfo;

    @Mock
    ChannelContent mChannelContent;

    @Mock
    Context mContext;

    @Mock
    FastScrollRecyclerView categoryRecycler;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_convertToBoolean_true() {
     Assert.assertTrue(SiriusxmUtils.convertToBoolean(1));
    }

    @Test
    public void test_convertToBoolean_false() {
        Assert.assertFalse(SiriusxmUtils.convertToBoolean(0));
    }

    @Test
    public void test_handleTeamAndChannelAvailability_true() {
        mChannelContent.setContentType( SiriusxmConstants.ChannelType.SPORTS);
        mChannelContent.setChannelAvailability(true);
        mPresetInfo.setChannelContent(mChannelContent);
        Assert.assertTrue(SiriusxmUtils.handleTeamAndChannelAvailability(mPresetInfo));
    }

    @Test
    public void test_handleTeamAndChannelAvailability_false() {
        mChannelContent.setContentType( SiriusxmConstants.ChannelType.LIVE);
        mChannelContent.setChannelAvailability(false);
        mPresetInfo.setChannelContent(mChannelContent);
        Assert.assertTrue(SiriusxmUtils.handleTeamAndChannelAvailability(mPresetInfo));
    }

    @Test
    public void test_textWrapper() {
       Assert.assertEquals("ab...",SiriusxmUtils.textWrapper("abc",2));
    }

    @Test
    public void test_textWrapper_null() {
        Assert.assertNotNull(null,SiriusxmUtils.textWrapper(null,2));
    }

    @Test
    public void test_textWrapper_lower_limit() {
        Assert.assertEquals("a...",SiriusxmUtils.textWrapper("abc",1));
    }

    @Test
    public void test_checkUriExists() {
        Assert.assertFalse(SiriusxmUtils.checkUriExists("file:///storage/emulated/0/Pictures/image.jpg"));
    }

    @Test
    public void test_checkUriExists_with_context() {
        SiriusxmUtils.checkUriExists(mContext,
                Uri.parse("content:///storage/emulated/0/Pictures/image.jpg"));
    }

    @Test
    public void test_checkUriExists_with_context_false() {
        SiriusxmUtils.checkUriExists(mContext,
                Uri.parse("file:///storage/emulated/0/Pictures/image.jpg"));
    }

    @Test
    public void test_getResourceString() throws PackageManager.NameNotFoundException {
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getString(any(), anyString())).thenReturn("test");
        Assert.assertNotNull(SiriusxmUtils.getResourceString(mContext, MediaStringConstants.TEXT_NOT_AVAILABLE));
    }

    @Test
    public void test_getResourceString_null() throws PackageManager.NameNotFoundException {
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getString(any(), anyString())).thenReturn("test");
        Assert.assertNotNull(SiriusxmUtils.getResourceString(mContext,
                MediaStringConstants.TEXT_SETTING_LIST_ITEM_AUTO_PLAY));
    }
}
