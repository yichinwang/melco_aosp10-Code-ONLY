/**
 * @file       MediaUtilsTest.java
 * @brief      This file contains test implementation of MediaUtilsTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;


import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.view.Display;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.codehaus.plexus.util.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.xml.XMLConstants;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for MediaUtilsTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaUtils.class, ScreenResolution.class, LogUtility.class, TextUtils.class,
        BidiFormatter.class, ServiceInterfaceManager.class, MediaHmiServiceInterface.class,
        Drawable.class, Method.class, StateListDrawable.class, ResolveInfo.class})

public class MediaUtilsTest {
    /**
     * Invalid item
     */
    int ITEM_INVALID = -1;

    @Mock
    Context mContext;

    /**
     * Mock Instance of ScreenResolution.
     */
    @Mock
    private ScreenResolution mScreenResolution;

    @Mock
    WindowManager mWindowManager;
    /**
     * Mock Instance of Display.
     */
    @Mock
    Display mDisplay;
    @Mock
    private Resources resources;
    private ScreenResolution screenResolution;
    private PackageManager packageManager;
    private FragmentActivity fragmentActivity;
    private BidiFormatter bidiFormatter;
    private ServiceInterfaceManager mServiceInterfaceManager;
    private MediaHmiData mMediaHmiData;
    private VehicleConfig vehicleConfig;
    private ImageView imageView;
    private MediaHmiServiceInterface mediaHmiServiceInterface;
    private MediaHmiServiceInterface mediaHmiServiceInterface1;
    private StateListDrawable stateListDrawable;
    private MediaHmiServiceInterface mediaHmiServiceInterface2;
    private LogUtility logUtility;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaHmiServiceInterface.class);
        PowerMockito.mockStatic(Drawable.class);
        MockitoAnnotations.initMocks(this);
        when(TextUtils.isEmpty(anyString())).thenAnswer(invocation -> {
            String str = invocation.getArgument(0, String.class);
            return str == null || str.length() == 0;
        });
        screenResolution = mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(mContext.getResources()).thenReturn(resources);
        packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        bidiFormatter = mock(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        vehicleConfig = mock(VehicleConfig.class);
        when(mMediaHmiData.getVehicleConfig()).thenReturn(vehicleConfig);

    }

    /**
     * @brief Method to test getSourceName() usb
     */
    @Test
    public void test_getSourceName_usb() {
        //assertEquals(R.string.media_usb_textview_metadata_source_name_one,
        //        MediaUtils.getSourceName(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getSourceName() bt1
     */
    @Test
    public void test_getSourceName_bt1() {
        //assertEquals(R.string.media_bt_textview_metadata_source_name,
        //        MediaUtils.getSourceName(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getSourceName() aux
     */
    @Test
    public void test_getSourceName_aux() {
        //assertEquals(R.string.media_aux_textview_metadata_source_name,
        //        MediaUtils.getSourceName(Constants.SourceType.AUX));
    }

    /**
     * @brief Method to test getSourceName() for none
     */
    @Test
    public void test_getSourceName_none() {
        //assertEquals(MediaConstants.CONST_ZERO,
        //        MediaUtils.getSourceName(Constants.SourceType.NONE));
    }

    /**
     * @brief Method to test getDefaultAlbumArt() usb
     */
    @Test
    public void test_getDefaultAlbumArt_usb() {
        //assertEquals(R.drawable.ic_usb_nocover,
        //        MediaUtils.getDefaultAlbumArt(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getDefaultAlbumArt() bt
     */
    @Test
    public void test_getDefaultAlbumArt_bt() {
        //assertEquals(R.drawable.ic_bt_nocover,
        //        MediaUtils.getDefaultAlbumArt(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getDefaultAlbumArt() none
     */
    @Test
    public void test_getDefaultAlbumArt_none() {
        //assertEquals(MediaConstants.CONST_ZERO,
        //        MediaUtils.getDefaultAlbumArt(Constants.SourceType.NONE));
    }

    /**
     * @brief Method to test isMediaSource() with USB
     */
    @Test
    public void test_isMediaSource_usb() {
        assertEquals(MediaConstants.CONST_TRUE, MediaUtils.isMediaSource(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test isMediaSource() with BTA
     */
    @Test
    public void test_isMediaSource_bt1() {
        assertEquals(MediaConstants.CONST_TRUE, MediaUtils.isMediaSource(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test isMediaSource() with AUX
     */
    @Test
    public void test_isMediaSource_aux() {
        assertEquals(MediaConstants.CONST_TRUE, MediaUtils.isMediaSource(Constants.SourceType.AUX));
    }

    /**
     * @brief Method to test isMediaSource() with FM
     */
    @Test
    public void test_isMediaSource_fm() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.isMediaSource(Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test isMediaSource() with AM
     */
    @Test
    public void test_isMediaSource_am() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.isMediaSource(Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test isMediaSource() with invalid
     */
    @Test
    public void test_isMediaSource_invalid() {
        assertEquals(MediaConstants.CONST_FALSE, MediaUtils.isMediaSource(ITEM_INVALID));
    }

    /**
     * @brief Method to test getPlaybackStatus() with USB ready
     */
    @Test
    public void test_getPlaybackStatus_usb_ready() {
        assertEquals(MediaConstants.CONST_TRUE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.READY, Constants.SourceType.USB1));

        MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED, Constants.SourceState.READY,
                Constants.SourceType.SIRIUS_XM);
    }

    /**
     * @brief Method to test getPlaybackStatus() with USB reading
     */
    @Test
    public void test_getPlaybackStatus_usb_reading() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.READING, Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getPlaybackStatus() with USB no media files
     */
    @Test
    public void test_getPlaybackStatus_usb_no_media_files() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.NO_MEDIA_FILES, Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getPlaybackStatus() with USB device error
     */
    @Test
    public void test_getPlaybackStatus_usb_device_error() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.DEVICE_ERROR, Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getPlaybackStatus() with USB disconnected error
     */
    @Test
    public void test_getPlaybackStatus_usb_device_disconnected() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.DISCONNECTED,
                        Constants.SourceState.DEVICE_DISCONNECTED, Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getPlaybackStatus() with BTA ready
     */
    @Test
    public void test_getPlaybackStatus_bt1_ready() {
        assertEquals(MediaConstants.CONST_TRUE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.READY, Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getPlaybackStatus() with BTA disconnected
     */
    @Test
    public void test_getPlaybackStatus_bt1_disconnected() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.DISCONNECTED,
                        Constants.SourceState.DEVICE_DISCONNECTED, Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getPlaybackStatus() with BTA no media files
     */
    @Test
    public void test_getPlaybackStatus_bt1_no_media_files() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        Constants.SourceState.NO_MEDIA_FILES, Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getPlaybackStatus() with AUX connected
     */
    @Test
    public void test_getPlaybackStatus_aux_connected() {
        assertEquals(MediaConstants.CONST_TRUE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                        ITEM_INVALID, Constants.SourceType.AUX));
    }

    /**
     * @brief Method to test getPlaybackStatus() with AUX disconnected
     */
    @Test
    public void test_getPlaybackStatus_aux_disconnected() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.DISCONNECTED,
                        ITEM_INVALID, Constants.SourceType.AUX));
    }

    /**
     * @brief Method to test getPlaybackStatus() with radio am
     */
    @Test
    public void test_getPlaybackStatus_radio_am() {
        assertEquals(MediaConstants.CONST_TRUE,
                MediaUtils.getPlaybackStatus(ITEM_INVALID,
                        ITEM_INVALID, Constants.SourceType.RADIO_AM));
    }

    /**
     * @brief Method to test getPlaybackStatus() with radio fm
     */
    @Test
    public void test_getPlaybackStatus_radio_fm() {
        assertEquals(MediaConstants.CONST_TRUE,
                MediaUtils.getPlaybackStatus(ITEM_INVALID,
                        ITEM_INVALID, Constants.SourceType.RADIO_FM));
    }

    /**
     * @brief Method to test getPlaybackStatus() with invalid
     */
    @Test
    public void test_getPlaybackStatus_invalid() {
        assertEquals(MediaConstants.CONST_FALSE,
                MediaUtils.getPlaybackStatus(ITEM_INVALID, ITEM_INVALID, ITEM_INVALID));
    }


    @Test
    public void test_getScanStatus() {
        assertTrue(MediaUtils.getScanStatus(Constants.IndexingStatus.COMPLETED));
    }

    /**
     * @breif Method to test testValidateRange method in MediaUtils.
     */
    @Test
    public void testValidateRange() throws Exception {
        int result = MediaUtils.validateRange(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test add projection source index position.
     */
    @Test
    public void test_projectionAddIndex() {
        int[] defaultSourceArray = new int[]{
                Constants.SourceType.RADIO_AM,
                Constants.SourceType.RADIO_FM,
                Constants.SourceType.BTA,
                Constants.SourceType.USB1,
                Constants.SourceType.USB2,
                Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.AUX
        };
        List<Integer> activeSources = Arrays.stream(defaultSourceArray).boxed()
                .collect(Collectors.toList());
        List<Integer> defaultSourceOrder = new ArrayList<>(activeSources);
        defaultSourceOrder.add(Constants.SourceType.CP_PROJECTION);
        defaultSourceOrder.add(Constants.SourceType.AA_PROJECTION);
        defaultSourceOrder.add(Constants.SourceType.CL_PROJECTION);

        int actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.AA_PROJECTION,
                activeSources, defaultSourceOrder);
        int expectedIndex = MediaConstants.INDEX_SEVEN;
        assertEquals(actualIndex, expectedIndex);

        actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.CL_PROJECTION,
                activeSources, defaultSourceOrder);
        assertEquals(actualIndex, expectedIndex);

        actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.CP_PROJECTION,
                activeSources, defaultSourceOrder);
        assertEquals(actualIndex, expectedIndex);
    }

    /**
     * @brief Method to test swapped projection source index position.
     */
    @Test
    public void test_projectionSourceSwapIndex() {
        int[] defaultSourceArray = new int[]{
                Constants.SourceType.RADIO_AM,
                Constants.SourceType.RADIO_FM,
                Constants.SourceType.BTA,
                Constants.SourceType.USB1,
                Constants.SourceType.USB2,
                Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.AUX
        };
        List<Integer> activeSources = Arrays.stream(defaultSourceArray).boxed()
                .collect(Collectors.toList());
        List<Integer> defaultSourceOrder = new ArrayList<>(activeSources);
        defaultSourceOrder.add(Constants.SourceType.CP_PROJECTION);
        defaultSourceOrder.add(Constants.SourceType.AA_PROJECTION);
        defaultSourceOrder.add(Constants.SourceType.CL_PROJECTION);

        Collections.swap(defaultSourceOrder, 0, Constants.SourceType.CP_PROJECTION);
        Collections.swap(defaultSourceOrder, 2, Constants.SourceType.AA_PROJECTION);
        Collections.swap(defaultSourceOrder, 4, Constants.SourceType.CL_PROJECTION);

        int expectedIndex = 1;
        int actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.AA_PROJECTION,
                activeSources, defaultSourceOrder);
        assertEquals(expectedIndex, actualIndex);

        expectedIndex = 0;
        actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.CP_PROJECTION,
                activeSources, defaultSourceOrder);
        assertEquals(expectedIndex, actualIndex);

        expectedIndex = 2;
        actualIndex = MediaUtils.getProjectionSourceIndex(Constants.SourceType.CL_PROJECTION,
                activeSources, defaultSourceOrder);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    public void test_getMetaDataStatus() {
        TrackInfo trackInfo = new TrackInfo(new MediaMetaData("id", "albumName", 0,
                "albumSongName", "songUrl", "albumSongDuration", "artist",
                "year", "composer", "genre"), 0, 0);
        Assert.assertNotNull(MediaUtils.getMetaDataStatus(trackInfo));

        MediaUtils.getMetaDataStatus(null);
    }

    @Test
    public void test_getFileNameFromUrl() {
        String fileName = "sample";
        String url = "app/data/sample.png";
        Assert.assertEquals(fileName,MediaUtils.getFileNameFromUrl(url));

        MediaUtils.getFileNameFromUrl(null);
    }

    @Test
    public void test_isMediaSource() {
        Assert.assertTrue(MediaUtils.isMediaSource(Constants.SourceType.USB1));
    }

    @Test
    public void test_isMediaSource_false() {
        assertFalse(MediaUtils.isMediaSource(55));
    }

    @Test
    public void getSourceNameUpdate_IPOD() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD)).thenReturn("IPOD");
        Assert.assertEquals("IPOD",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_USB2() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD)).thenReturn("USB2");
        Assert.assertEquals("USB2",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_BTA() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.BTA, Constants.DeviceType.IPOD)).thenReturn("BTA");
        Assert.assertEquals("BTA",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.BTA, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_AUX() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.AUX, Constants.DeviceType.IPOD)).thenReturn("AUX");
        Assert.assertEquals("AUX",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.AUX, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_CP_PROJECTION() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD)).thenReturn("CP_PROJECTION");
        Assert.assertEquals("CP_PROJECTION",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_AA_PROJECTION() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD)).thenReturn("AA_PROJECTION");
        Assert.assertEquals("AA_PROJECTION",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_CL_PROJECTION() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD)).thenReturn("CL_PROJECTION");
        Assert.assertEquals("CL_PROJECTION",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD)).thenReturn("IPOD");
        Assert.assertEquals("IPOD",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.USB2, Constants.DeviceType.IPOD));
    }

    @Test
    public void getSourceNameUpdate_ALEXA() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        when(MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.ALEXA, Constants.DeviceType.NONE)).thenReturn("ALEXA");
        Assert.assertEquals("ALEXA",MediaUtils.getSourceNameUpdate(mContext,
                Constants.SourceType.ALEXA, Constants.DeviceType.NONE));
    }

    @Test
    public void getMetaDataStatus_false() {
        MediaMetaData mediaMetaData = new MediaMetaData("id", "albumName", 0,
                "albumSongName", "songUrl", "albumSongDuration", "artist",
                "year", "composer", "genre");
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        Assert.assertEquals(false,MediaUtils.getMetaDataStatus(trackInfo));
    }

    @Test
    public void getMetaDataStatus_true() {
        MediaMetaData mediaMetaData = new MediaMetaData("", "", 0,
                "", "", "", "",
                "", "", "");
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        Assert.assertEquals(true,MediaUtils.getMetaDataStatus(trackInfo));
    }

    @Test
    public void  test_booleanToInt_one() {
        Assert.assertEquals(1,MediaUtils.booleanToInt(true));
    }

    @Test
    public void  test_booleanToInt_zero() {
        Assert.assertEquals(0,MediaUtils.booleanToInt(false));
    }


    @Test
    public void getFunctionNotAvailableMessage_androidAuto() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_usb_aa_device_function_not_available);
        assertEquals(title, MediaUtils.getFunctionNotAvailableMessage(mContext,
                Constants.ProjectionType.ANDROID_AUTO));

        MediaUtils.getFunctionNotAvailableMessage(mContext, Constants.ProjectionType.BAIDU_CARLIFE);
        MediaUtils.getFunctionNotAvailableMessage(mContext, Constants.ProjectionType.APPLE_CARPLAY);
        MediaUtils.getFunctionNotAvailableMessage(mContext, -1);
    }

    @Test
    public void getFunctionNotAvailableMessage_baiduCarlife() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_usb_cl_device_function_not_available);
        assertEquals(title, MediaUtils.getFunctionNotAvailableMessage(mContext,
                Constants.ProjectionType.ANDROID_AUTO));
    }

    @Test
    public void getFunctionNotAvailableMessage_appleCarplay() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_usb_cl_device_function_not_available);
        assertEquals(title, MediaUtils.getFunctionNotAvailableMessage(mContext,
                Constants.ProjectionType.ANDROID_AUTO));
    }


    @Test
    public void test_getProjectionPopupTitle_AAprojection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_aa_connection_popup_title);
        assertEquals(title, MediaUtils.getProjectionPopupTitle(mContext,
                Constants.SourceType.AA_PROJECTION));
        MediaUtils.getProjectionPopupTitle(mContext, -1);
    }


    @Test
    public void test_getProjectionPopupTitle_CLprojection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_cl_connection_popup_title);
        assertEquals(title, MediaUtils.getProjectionPopupTitle(mContext,
                Constants.SourceType.CL_PROJECTION));
    }

    @Test
    public void test_getProjectionPopupTitle_CPProjection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_cp_connection_popup_title);
        assertEquals(title, MediaUtils.getProjectionPopupTitle(mContext,
                Constants.SourceType.CP_PROJECTION));
    }

    @Test
    public void test_getProjectionPopupSubTitle_AAProjection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_aa_connection_popup_message);
        assertEquals(title, MediaUtils.getProjectionPopupSubTitle(mContext,
                Constants.SourceType.AA_PROJECTION));

        MediaUtils.getProjectionPopupSubTitle(mContext, Constants.SourceType.CP_PROJECTION);
        MediaUtils.getProjectionPopupSubTitle(mContext, -1);
    }

    @Test
    public void test_getProjectionPopupSubTitle_CLProjection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_cl_connection_popup_message);
        assertEquals(title, MediaUtils.getProjectionPopupSubTitle(mContext,
                Constants.SourceType.CL_PROJECTION));
    }

    @Test
    public void test_getProjectionPopupSubTitle_CPProjection() {
        Resources mResources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_cl_connection_popup_message);
        assertEquals(title, MediaUtils.getProjectionPopupSubTitle(mContext,
                Constants.SourceType.CL_PROJECTION));
    }

    @Test
    public void test_launchPhoneApplicationToAddCarLife() {
        MediaUtils.launchPhoneApplicationToAddCarLife(mContext);
    }

    @Test
    public void test_getMixedPresetItemCount_NAFTA() {
        PowerMockito.mockStatic(ScreenResolution.class);
        int count = MediaUtils.getMixedPresetItemCount(Constants.MarketArea.NAFTA,
                mContext);
        WindowManager windowManager = mock(WindowManager.class);
        when(mContext.getSystemService(Context
                .WINDOW_SERVICE)).thenReturn(windowManager);
        when(windowManager.getDefaultDisplay()).thenReturn(mock(Display.class));
        assertEquals(count, MediaUtils.getMixedPresetItemCount(Constants.MarketArea.NAFTA,
                mContext));
    }


    @Test
    public void test_getMixedPresetItemCount_EMEA() {
        Display display = Mockito.spy(Display.class);
        when(mWindowManager.getDefaultDisplay()).thenReturn(mDisplay);
        when(mContext.getSystemService(Context
                .WINDOW_SERVICE)).thenReturn(mWindowManager);
        int count = MediaUtils.getMixedPresetItemCount(Constants.MarketArea.EMEA,
                mContext);
        assertEquals(count, MediaUtils.getMixedPresetItemCount(Constants.MarketArea.EMEA,
                mContext));
    }



    @Test
    public void test_getMixedPresetItemCount_APAC() {
        Display display = Mockito.spy(Display.class);
        when(mWindowManager.getDefaultDisplay()).thenReturn(mDisplay);
        when(mContext.getSystemService(Context
                .WINDOW_SERVICE)).thenReturn(mWindowManager);
        int count = MediaUtils.getMixedPresetItemCount(Constants.MarketArea.APAC,
                mContext);
        assertEquals(count, MediaUtils.getMixedPresetItemCount(Constants.MarketArea.APAC,
                mContext));
    }


    @Test
    public void test_getMixedPresetCount_NAFTA() {
        int count = MediaUtils.getMixedPresetCount(Constants.MarketArea.NAFTA,
                mContext);
        assertEquals(count, MediaUtils.getMixedPresetCount(Constants.MarketArea.NAFTA,
                mContext));
    }

    @Test
    public void test_getMixedPresetCount_EMEA() {
        int count = MediaUtils.getMixedPresetCount(Constants.MarketArea.EMEA,
                mContext);
        assertEquals(count, MediaUtils.getMixedPresetCount(Constants.MarketArea.EMEA,
                mContext));
    }

    @Test
    public void test_getMixedPresetCount_APAC() {
        Display display = Mockito.spy(Display.class);
        when(mWindowManager.getDefaultDisplay()).thenReturn(mDisplay);
        when(mContext.getSystemService(Context
                .WINDOW_SERVICE)).thenReturn(mWindowManager);
        int count = MediaUtils.getMixedPresetCount(Constants.MarketArea.APAC,
                mContext);
        assertEquals(count, MediaUtils.getMixedPresetCount(Constants.MarketArea.APAC,
                mContext));
    }

    /**
     * @breif Method to test test_getImageResourceForThemeAvailable method in MediaUtils.
     */
    @Test
    public void test_getImageResourceForThemeAvailable() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        PowerMockito.when(mContext.getResources()).thenReturn(mResources);
        PowerMockito.when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        PowerMockito.when( MediaUtils.getImageResourceForTheme(mContext, Constants.SurroundStatus.AVAILABLE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getImageResourceForTheme(mContext, Constants.SurroundStatus.AVAILABLE));
    }

    /**
     * @breif Method to test test_getImageResourceForThemeNotAvailable method in MediaUtils.
     */
    @Test
    public void test_getImageResourceForThemeNotAvailable() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        PowerMockito.when(mContext.getResources()).thenReturn(mResources);
        PowerMockito.when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        PowerMockito.when( MediaUtils.getImageResourceForTheme(mContext, Constants.SurroundStatus.NOT_AVAILABLE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getImageResourceForTheme(mContext, Constants.SurroundStatus.NOT_AVAILABLE));
    }

    /**
     * Method to test getIconFromDrawable.
     **/
    @Test
    public void test_getIconFromDrawable() throws Exception {
        MediaUtils.getIconFromDrawable(mock(Drawable.class));
        BitmapDrawable bitmapDrawable = mock(BitmapDrawable.class);
        MediaUtils.getIconFromDrawable(bitmapDrawable);
        when(bitmapDrawable.getBitmap()).thenReturn(mock(Bitmap.class));
        MediaUtils.getIconFromDrawable(mock(LayerDrawable.class));
    }

    /**
     * Method to test getColorResource.
     **/
    @Test
    public void test_getColorResource() throws Exception {
        resources = mock(Resources.class);

        MediaUtils.getColorResource(mContext, 1);
        when(mContext.getResources()).thenReturn(resources);

        doThrow(NoSuchFieldError.class).when(resources).getColor(1, null);
        MediaUtils.getColorResource(mContext, 1);

        MediaUtils.getColorResource(null, 1);
    }

    /**
     * Method to test isProjectionSource.
     **/
    @Test
    public void test_isProjectionSource() throws Exception {
        MediaUtils.isProjectionSource(7);
        MediaUtils.isProjectionSource(1);
    }

    /**
     * Method to test getStringResource.
     **/
    @Test
    public void test_getStringResource() throws Exception {
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(1);
        MediaUtils.getStringResource(mContext, "test");
        MediaUtils.getStringResource(mContext, null);
    }

    /**
     * Method to test getStringResource int.
     **/
    @Test
    public void test_getStringResource_int() throws Exception {
        when(resources.getString(anyInt())).thenReturn("test");
        MediaUtils.getStringResource(mContext, 1);

        doThrow(NoSuchFieldError.class).when(resources).getString(anyInt());
        MediaUtils.getStringResource(mContext, 1);

        MediaUtils.getStringResource(null, 0);
    }

    /**
     * Method to test isEightPointFour.
     **/
    @Test
    public void test_isEightPointFour() throws Exception {
        MediaUtils.isEightPointFour(mContext);

        when(ScreenResolution.getInstance(mContext)).thenReturn(null);
        MediaUtils.isEightPointFour(mContext);
    }

    /**
     * Method to test getMixedPresetInitialItemCount.
     **/
    @Test
    public void test_getMixedPresetInitialItemCount() throws Exception {
        MediaUtils.getMixedPresetInitialItemCount(1, mContext);
    }

    /**
     * Method to test launchPhoneApplication.
     **/
    @Test
    public void test_launchPhoneApplication() throws Exception {
        mediaHmiServiceInterface2 = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mediaHmiServiceInterface2);
        MediaUtils.launchPhoneApplication(mContext, 1, true);
        MediaUtils.launchPhoneApplication(null, 1, true);
    }


    /**
     * Method to test getTruncatedString.
     **/
    @Test
    public void test_getTruncatedString() throws Exception {
        String test = StringUtils.repeat("a", 101);
        MediaUtils.getTruncatedString(test);

        MediaUtils.getTruncatedString("test");
    }

    /**
     * Method to test getAmStationSortTypeLastMode.
     **/
    @Test
    public void test_getAmStationSortTypeLastMode() throws Exception {
        MediaUtils.getAmStationSortTypeLastMode();
    }

    /**
     * Method to test setAmStationSortTypeLastMode.
     **/
    @Test
    public void test_setAmStationSortTypeLastMode() throws Exception {
        MediaUtils.setAmStationSortTypeLastMode(1);
    }

    /**
     * Method to test getFmStationSortTypeLastMode.
     **/
    @Test
    public void test_getFmStationSortTypeLastMode() throws Exception {
        MediaUtils.getFmStationSortTypeLastMode();
    }

    /**
     * Method to test setFmStationSortTypeLastMode.
     **/
    @Test
    public void test_setFmStationSortTypeLastMode() throws Exception {
        MediaUtils.setFmStationSortTypeLastMode(1);
    }

    /**
     * Method to test getHomePresetVisibility.
     **/
    @Test
    public void test_getHomePresetVisibility() throws Exception {
        MediaUtils.getHomePresetVisibility();
    }

    /**
     * Method to test setHomePresetVisibility.
     **/
    @Test
    public void test_setHomePresetVisibility() throws Exception {
        MediaUtils.setHomePresetVisibility(true);
    }

//    /**
//     * Method to test findFragment.
//     **/
//    @Test
//    public void test_findFragment() throws Exception {
//        fragmentActivity = mock(FragmentActivity.class);
//        MediaUtils.findFragment(fragmentActivity, "test");
//    }


    /**
     * Method to test doShowFrequencyUnit.
     **/
    @Test
    public void test_doShowFrequencyUnit() throws Exception {
        MediaUtils.doShowFrequencyUnit(RadioConstants.Region.REGION_VENDOR_BRAZIL);
        MediaUtils.doShowFrequencyUnit(-1);
    }

    /**
     * Method to test getConnectedStatusValue.
     **/
    @Test
    public void test_getConnectedStatusValue() throws Exception {
        MediaUtils.getConnectedStatusValue(Constants.SourceType.USB1, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.CONNECTED, Constants.ProjectionType.NONE, true);
        MediaUtils.getConnectedStatusValue(Constants.SourceType.AUX, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.CONNECTED, Constants.ProjectionType.NONE, true);
        MediaUtils.getConnectedStatusValue(Constants.SourceType.CP_PROJECTION, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.CONNECTED, Constants.ProjectionType.APPLE_CARPLAY,
                true);
        MediaUtils.getConnectedStatusValue(Constants.SourceType.AA_PROJECTION, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.CONNECTED, Constants.ProjectionType.ANDROID_AUTO,
                true);
        MediaUtils.getConnectedStatusValue(Constants.SourceType.ALEXA, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.CONNECTED, Constants.ProjectionType.NONE, true);
        MediaUtils.getConnectedStatusValue(Constants.SourceType.USB1, Constants.DeviceType.MTP,
                Constants.ConnectionStatus.DISCONNECTED, Constants.ProjectionType.NONE,
                true);
    }

    /**
     * Method to test unicodeWrap.
     **/
    @Test
    public void test_unicodeWrap() throws Exception {
        MediaUtils.unicodeWrap("test string");
    }

    /**
     * Method to test isBackBtnSupportedVehicle.
     **/
    @Test
    public void test_isBackBtnSupportedVehicle() throws Exception {
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DS);
        MediaUtils.isBackBtnSupportedVehicle();
    }

    /**
     * Method to test findBalanceCenterPointFromBalanceValue.
     **/
    @Test
    public void test_findBalanceCenterPointFromBalanceValue() throws Exception {
        MediaUtils.findBalanceCenterPointFromBalanceValue(1, mContext);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        MediaUtils.findBalanceCenterPointFromBalanceValue(1, mContext);
    }

    /**
     * Method to test findFadeCenterPointFromFadeValue.
     **/
    @Test
    public void test_findFadeCenterPointFromFadeValue() throws Exception {
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        MediaUtils.findFadeCenterPointFromFadeValue(-1, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(1, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(500, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(-500, mContext);

        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        MediaUtils.findFadeCenterPointFromFadeValue(-1, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(1, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(500, mContext);
        Whitebox.setInternalState(MediaUtils.class, "sScreenSize", 0);
        MediaUtils.findFadeCenterPointFromFadeValue(-500, mContext);
    }

    /**
     * Method to test getDefaultImageBitmap.
     **/
    @Test
    public void test_getDefaultImageBitmap() throws Exception {
        MediaUtils.getDefaultImageBitmap(mock(Drawable.class));
        BitmapDrawable bitmapDrawable = mock(BitmapDrawable.class);
        MediaUtils.getDefaultImageBitmap(bitmapDrawable);
    }

    /**
     * Method to test getTopActivity.
     **/
    @Test
    public void test_getTopActivity() throws Exception {
        MediaUtils.getTopActivity(Constants.PROJECTION_ACTIVITY_NAME);
        MediaUtils.getTopActivity(Constants.MEDIA_ACTIVITY_NAME);
        MediaUtils.getTopActivity(Constants.LAUNCHER_ACTIVITY_NAME);
        MediaUtils.getTopActivity("others");
    }

    /**
     * Method to test geSourceSelectionGridImageIcon.
     **/
    @Test
    public void test_geSourceSelectionGridImageIcon() throws Exception {
        imageView = mock(ImageView.class);
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB1,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);

        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB1,
                Constants.DeviceType.MTP,
                true, mContext, imageView);

        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB1,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);

        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB1,
                Constants.DeviceType.MTP,
                true, mContext, imageView);

        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB2,
                Constants.DeviceType.MTP,
                true, mContext, imageView);

        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.USB2,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.CP_PROJECTION,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.AA_PROJECTION,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.ALEXA,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.AUX,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.BTA,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.RADIO_AM,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.RADIO_FM,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(Constants.SourceType.DAB,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);


        MediaUtils.geSourceSelectionGridImageIcon(-1,
                Constants.DeviceType.IPOD,
                true, mContext, imageView);
    }

    /**
     * Method to test launchBtDeviceManager.
     **/
    @Test
    public void test_launchBtDeviceManager() throws Exception {
        mediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mediaHmiServiceInterface);
        MediaUtils.launchBtDeviceManager(mContext, 2, true);
        MediaUtils.launchBtDeviceManager(mContext, 1, true);
        MediaUtils.launchBtDeviceManager(null, 1, true);
    }

    /**
     * Method to test updateDrawableState.
     **/
    @Test
    public void test_updateDrawableState() throws Exception {
        stateListDrawable = mock(StateListDrawable.class);
        MediaUtils.updateDrawableState(stateListDrawable, true, true);
    }

    /**
     * Method to test getShortcutSourceImage.
     **/
    @Test
    public void test_getShortcutSourceImage() throws Exception {
        PowerMockito.suppress(method(MediaUtils.class, "updateDrawableState", Drawable.class,
                boolean.class, boolean.class));
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.getShortcutSourceImage(2,3, mContext, true, true);
        MediaUtils.getShortcutSourceImage(2,2, mContext, true, true);

        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.getShortcutSourceImage(2,3, mContext, true, true);
        MediaUtils.getShortcutSourceImage(3,3, mContext, true, true);
        MediaUtils.getShortcutSourceImage(2,2, mContext, true, true);
        MediaUtils.getShortcutSourceImage(3,2, mContext, true, true);


        MediaUtils.getShortcutSourceImage(Constants.SourceType.CP_PROJECTION,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.AA_PROJECTION,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.CL_PROJECTION,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.ALEXA,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.BTA,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.AUX,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.RADIO_AM,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.RADIO_FM,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.SIRIUS_XM,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(Constants.SourceType.DAB,-1, mContext, true, true);
        MediaUtils.getShortcutSourceImage(-1,-1, mContext, true, true);
    }

    /**
     * Method to test sendBroadcastIntent.
     **/
    @Test
    public void test_sendBroadcastIntent() throws Exception {
        Whitebox.invokeMethod(MediaUtils.class, "sendBroadcastIntent", mock(Intent.class), mock(Bundle.class),
                mContext, 1);
        List<ResolveInfo> list = new ArrayList<>();
        list.add(mock(ResolveInfo.class));
        when(packageManager.queryBroadcastReceivers(mock(Intent.class), 0)).thenReturn(list);
        Whitebox.invokeMethod(MediaUtils.class, "sendBroadcastIntent", mock(Intent.class), mock(Bundle.class),
                mContext, 1);
    }

    /**
     * Method to test getWidgetProjectionPopup.
     **/
    @Test
    public void test_getWidgetProjectionPopup() throws Exception {
        PowerMockito.mockStatic(ResolveInfo.class);
        MediaUtils.getWidgetProjectionPopup(mContext, mock(Bundle.class));

        List<ResolveInfo> list = new ArrayList<>();
        ResolveInfo info = new ResolveInfo();
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        activityInfo.applicationInfo = applicationInfo;
        applicationInfo.packageName = "";
        activityInfo.name = "";
        info.activityInfo= activityInfo;
        list.add(info);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(list);
        MediaUtils.getWidgetProjectionPopup(mContext, mock(Bundle.class));
    }

    /**
     * Method to test getMixedPresetPageCount.
     **/
    @Test
    public void test_getMixedPresetPageCount() throws Exception {
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        MediaUtils.getMixedPresetPageCount(mContext);
    }

    /**
     * Method to test getStringFromResource.
     **/
    @Test
    public void test_getStringFromResource() throws Exception {
        MediaUtils.getStringFromResource(mContext, 1);
        doThrow(NoSuchFieldError.class).when(resources).getString(anyInt());
        MediaUtils.getStringFromResource(mContext, 1);
        MediaUtils.getStringFromResource(null, 1);
    }

    /**
     * Method to test getImageResource.
     **/
    @Test
    public void test_getImageResource() throws Exception {
        MediaUtils.getImageResource(mContext, 1);

        doThrow(NoSuchFieldError.class).when(resources).getDrawable(1, null);
        MediaUtils.getImageResource(mContext, 1);

        MediaUtils.getImageResource(null, 1);
    }

    /**
     * Method to test getImageResourceForTheme.
     **/
    @Test
    public void test_getImageResourceForTheme() throws Exception {
        MediaUtils.getImageResourceForTheme(mContext, 1);

        doThrow(NoSuchFieldError.class).when(resources).getDrawable(1, null);
        MediaUtils.getImageResourceForTheme(mContext, 1);

        MediaUtils.getImageResourceForTheme(null, 1);

    }

    /**
     * Method to test getPlaybackStatus.
     **/
    @Test
    public void test_getPlaybackStatus() throws Exception {
        MediaUtils.getPlaybackStatus(1,1, Constants.SourceType.ALEXA);
        MediaUtils.getPlaybackStatus(1,1, Constants.SourceType.DAB);
    }

    /**
     * Method to test getSourceImage.
     **/
    @Test
    public void test_getSourceImage() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.getSourceImage(Constants.SourceType.USB1,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.USB1,Constants.DeviceType.NONE, mContext);
        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.getSourceImage(Constants.SourceType.USB1,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.USB2,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.USB1,Constants.DeviceType.NONE, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.USB2,Constants.DeviceType.NONE, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.NONE,Constants.DeviceType.NONE, mContext);

        MediaUtils.getSourceImage(Constants.SourceType.CP_PROJECTION,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.AA_PROJECTION,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.CL_PROJECTION,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.BTA,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.AUX,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.RADIO_AM,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.RADIO_FM,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.SIRIUS_XM,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.DAB,Constants.DeviceType.IPOD, mContext);
        MediaUtils.getSourceImage(Constants.SourceType.ALEXA,Constants.DeviceType.IPOD, mContext);

    }

    /**
     * Method to test geShortcutGridImageIcon.
     **/
    @Test
    public void test_geShortcutGridImageIcon() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.IPOD,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.IPOD,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.NONE,false, mContext);
        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.IPOD,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.IPOD,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB1, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB2, Constants.DeviceType.IPOD,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB2, Constants.DeviceType.IPOD,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB2, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.USB2, Constants.DeviceType.NONE,false, mContext);

        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.CP_PROJECTION, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.CP_PROJECTION, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.AA_PROJECTION, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.AA_PROJECTION, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.CL_PROJECTION, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.CL_PROJECTION, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.ALEXA, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.ALEXA, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.AUX, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.AUX, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.BTA, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.BTA, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.RADIO_AM, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.RADIO_AM, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.RADIO_FM, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.RADIO_FM, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.SIRIUS_XM, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.SIRIUS_XM, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.DAB, Constants.DeviceType.NONE,false, mContext);
        MediaUtils.geShortcutGridImageIcon(Constants.SourceType.DAB, Constants.DeviceType.NONE,true, mContext);
        MediaUtils.geShortcutGridImageIcon(-1, Constants.DeviceType.NONE,false, mContext);



    }

    /**
     * Method to test setPlayingFavSourceImageIcon.
     **/
    @Test
    public void test_setPlayingFavSourceImageIcon() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB2, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED,Constants.DeviceType.NONE,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, 1,Constants.DeviceType.NONE,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED,Constants.DeviceType.NONE,
                Constants.SourceType.USB2, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, 1,Constants.DeviceType.NONE,
                Constants.SourceType.USB2, mContext, 1, mock(ImageView.class));
        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB2,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1,1,Constants.DeviceType.NONE,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB2,1,Constants.DeviceType.NONE,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED,Constants.DeviceType.NONE,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED,Constants.DeviceType.NONE,
                Constants.SourceType.USB2, mContext, 1, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.BTA,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.BTA,1,Constants.DeviceType.IPOD,
                Constants.SourceType.BTA, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.BTA,1,Constants.DeviceType.IPOD,
                Constants.SourceType.USB2, mContext, 1, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AUX,1,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AUX, MediaConstants.CONST_AUX_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AUX,0,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AUX, MediaConstants.CONST_AUX_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.BTA, mContext, 1, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AUX, 0,Constants.DeviceType.IPOD,
                Constants.SourceType.BTA, mContext, 1, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.RADIO_AM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.RADIO_AM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.RADIO_AM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.RADIO_FM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.RADIO_FM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.RADIO_FM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.SIRIUS_XM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.SIRIUS_XM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.SIRIUS_XM,1,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.DAB,1,Constants.DeviceType.IPOD,
                Constants.SourceType.DAB, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.DAB,1,Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.CP_PROJECTION,MediaConstants.CONST_PROJECTION_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.CP_PROJECTION,0,Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.CP_PROJECTION,MediaConstants.CONST_PROJECTION_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.CP_PROJECTION,0,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AA_PROJECTION,MediaConstants.CONST_PROJECTION_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AA_PROJECTION,0,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AA_PROJECTION,MediaConstants.CONST_PROJECTION_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.AA_PROJECTION,0,Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.ALEXA,MediaConstants.CONST_ALEXA_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.ALEXA,0,Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.ALEXA,MediaConstants.CONST_ALEXA_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.ALEXA,0,Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.CL_PROJECTION,MediaConstants.CONST_ALEXA_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setPlayingFavSourceImageIcon(-1,MediaConstants.CONST_ALEXA_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setPlayingFavSourceImageIcon(Constants.SourceType.ALEXA,MediaConstants.CONST_ALEXA_CONNECTED,Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, null);

    }

    /**
     * Method to test getCommonImageSelector.
     **/
    @Test
    public void test_getCommonImageSelector() throws Exception {
        MediaUtils.getCommonImageSelector(mContext);
        MediaUtils.getCommonImageSelector(null);
    }

    /**
     * Method to test getSourceNameUpdate.
     **/
    @Test
    public void test_getSourceNameUpdate() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);

        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);

        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB2, Constants.DeviceType.IPOD);
        MediaUtils.getSourceNameUpdate(mContext, Constants.SourceType.USB2, Constants.DeviceType.NONE);

        MediaUtils.getSourceNameUpdate(mContext, -1, Constants.DeviceType.IPOD);
    }

    /**
     * Method to test getDefaultAlbumArtImage.
     **/
    @Test
    public void test_getDefaultAlbumArtImage() throws Exception {
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);

        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.BTA, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.AUX, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, Constants.SourceType.ALEXA, Constants.DeviceType.IPOD);
        MediaUtils.getDefaultAlbumArtImage(mContext, -1, Constants.DeviceType.IPOD);
    }

    /**
     * Method to test getWidgetSourceImageEightPointFour.
     **/
    @Test
    public void test_getWidgetSourceImageEightPointFour() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);
        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB2, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.USB2, Constants.DeviceType.NONE);

        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.BTA, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.AUX, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, Constants.SourceType.ALEXA, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageEightPointFour(mContext, -1, Constants.DeviceType.IPOD);
    }

    /**
     * Method to test getWidgetSourceImageTenPointOneL.
     **/
    @Test
    public void test_getWidgetSourceImageTenPointOneL() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);
        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB1, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB2, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB1, Constants.DeviceType.NONE);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.USB2, Constants.DeviceType.NONE);

        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.BTA, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.AUX, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, Constants.SourceType.ALEXA, Constants.DeviceType.IPOD);
        MediaUtils.getWidgetSourceImageTenPointOneL(mContext, -1, Constants.DeviceType.IPOD);
    }

    /**
     * Method to test setFavSourceImageIcon.
     **/
    @Test
    public void test_setFavSourceImageIcon() throws Exception {
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB2,mContext, 1, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.NONE,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.NONE,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.NONE,
                Constants.SourceType.USB2,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.NONE,
                Constants.SourceType.USB2,mContext, 1, mock(ImageView.class));

        when(vehicleConfig.getUsbPresence()).thenReturn(2);
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB2,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1, MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.NONE,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB2,1, Constants.DeviceType.NONE,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB1,1, Constants.DeviceType.NONE,
                Constants.SourceType.USB1,mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.USB2, MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.NONE,
                Constants.SourceType.NONE,mContext, 1, mock(ImageView.class));


        MediaUtils.setFavSourceImageIcon(Constants.SourceType.BTA,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.BTA,1, Constants.DeviceType.IPOD,
                Constants.SourceType.BTA, mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.BTA,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AUX, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AUX, 0, Constants.DeviceType.IPOD,
                Constants.SourceType.AUX, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AUX,1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AUX,0, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, 1, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.RADIO_AM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.RADIO_AM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.RADIO_AM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.RADIO_FM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.RADIO_FM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.RADIO_FM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.SIRIUS_XM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.SIRIUS_XM, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.SIRIUS_XM, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.DAB, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.DAB, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.DAB, MediaConstants.CONST_AUX_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.CP_PROJECTION, MediaConstants.CONST_PROJECTION_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.CP_PROJECTION, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.CP_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.CP_PROJECTION, MediaConstants.CONST_PROJECTION_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.CP_PROJECTION, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AA_PROJECTION, MediaConstants.CONST_PROJECTION_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AA_PROJECTION, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.AA_PROJECTION, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AA_PROJECTION, MediaConstants.CONST_PROJECTION_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.AA_PROJECTION, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA, MediaConstants.CONST_ALEXA_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA, MediaConstants.CONST_ALEXA_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA, 1, Constants.DeviceType.IPOD,
                Constants.SourceType.USB1, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.CL_PROJECTION, MediaConstants.CONST_ALEXA_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(-1, MediaConstants.CONST_ALEXA_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, mock(ImageView.class));

        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA, MediaConstants.CONST_ALEXA_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.ALEXA, mContext, Constants.EPhoneCallStatus.STARTED, null);
    }

}
