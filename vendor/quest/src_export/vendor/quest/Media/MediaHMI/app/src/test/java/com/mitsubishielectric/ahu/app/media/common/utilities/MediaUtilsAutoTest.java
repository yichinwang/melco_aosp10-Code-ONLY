/**
 * @file        MediaUtilsAutoTest.java
 * @brief       This file contains test implementation of MediaUtils class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.test.mock.MockResources;
import android.util.Log;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.BuildConfig;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.verification.VerificationModeFactory;
import org.mockito.runners.MockitoJUnitRunner;
import org.mockito.verification.VerificationMode;
import org.mockito.verification.VerificationStrategy;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDrawable;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.AA_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.AUX;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.BTA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.CL_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.CP_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.RADIO_AM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.RADIO_FM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.USB1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.USB2;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief Test for MediaUtils class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaUtils.class})

public class MediaUtilsAutoTest {
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context context;

    /**
     * Variable to store mock object of PackageManager
     */
    @Mock
    PackageManager manager;

    Resources mResources ;
    Drawable mDrawable ;

    /**
     * Variable to store mock object of PackageManager
     */
//    @Mock
//    ResourceManager mResourceManager;

    /**
     * Variable to store the object of PowerMockRule.
     */

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @breif Method to test testIsMediaSource method in MediaUtils.
     */
    @Test
    public void testIsMediaSource() throws Exception {
        boolean result = MediaUtils.isMediaSource(Constants.SourceType.USB1);
        assertTrue( result);
    }

    /**
     * @breif Method to test testIsMediaSourceSiriusXm method in MediaUtils.
     */
    @Test
    public void testIsMediaSourceSiriusXm() throws Exception {
        boolean result = MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceState.READY,Constants.SourceType.SIRIUS_XM);
        assertTrue( result);
    }

    /**
     * @breif Method to test testGetPlaybackStatus method in MediaUtils.
     */
    @Test
    public void testGetPlaybackStatus() throws Exception {
        boolean result = MediaUtils.getPlaybackStatus(0, 0, 0);
        assertTrue( result);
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
     * @breif Method to test testDefaultAlbumArtUSB method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtUSB() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getDefaultAlbumArtImage(context,USB1, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getDefaultAlbumArtImage(context,USB1, Constants.DeviceType.NONE));
    }

    /**
     * @breif Method to test testDefaultAlbumArtUSB method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtUSB_IPod() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getDefaultAlbumArtImage(context,USB2, Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getDefaultAlbumArtImage(context,USB2, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test testDefaultAlbumArtBTA method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtBTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context,BTA, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getDefaultAlbumArtImage(context,BTA, Constants.DeviceType.NONE));
    }

    /**
     * @breif Method to test testDefaultAlbumArtAUX method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtAUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context, AUX, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context, AUX, Constants.DeviceType.NONE) );
    }

    /**
     * @breif Method to test testDefaultAlbumArtCP method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtCP() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context, Constants.SourceType.CP_PROJECTION, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context, Constants.SourceType.CP_PROJECTION, Constants.DeviceType.NONE) );
    }


    /**
     * @breif Method to test testDefaultAlbumArtCP method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtAA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.NONE) );
    }

    /**
     * @breif Method to test testDefaultAlbumArtCP method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtCL() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context, Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context,
                Constants.SourceType.CL_PROJECTION, Constants.DeviceType.NONE) );
    }

    /**
     * @breif Method to test testDefaultAlbumArtALEXA method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtALEXA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context, Constants.SourceType.ALEXA, Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context, Constants.SourceType.ALEXA, Constants.DeviceType.NONE) );
    }

    /**
     * @breif Method to test testDefaultAlbumArtDefault method in MediaUtils.
     */
    @Test
    public void testDefaultAlbumArtDefault() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when(MediaUtils.getDefaultAlbumArtImage(context,-1,
                Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable ,MediaUtils.getDefaultAlbumArtImage(context,-1,
                Constants.DeviceType.NONE));
    }


    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_BTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.BTA,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.BTA, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_AUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.AUX,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.AUX, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_CP() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.CP_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_AA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.AA_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_CL() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageEightPointFour_ALEXA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageEightPointFour(context,Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageEightPointFour(context,
                Constants.SourceType.ALEXA, Constants.DeviceType.NONE));
    }







    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_BTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(BTA,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(BTA,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_BTA_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(BTA,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(BTA,
                Constants.DeviceType.IPOD,false,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_AUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(AUX,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(AUX,
                Constants.DeviceType.IPOD,true,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_AUX_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(AUX,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(AUX,
                Constants.DeviceType.IPOD,false,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_CP() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(CP_PROJECTION,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(CP_PROJECTION,
                Constants.DeviceType.IPOD,true,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_AA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(AA_PROJECTION,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(AA_PROJECTION,
                Constants.DeviceType.IPOD,true,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_CL() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(CP_PROJECTION,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(CP_PROJECTION,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_AM_enabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(RADIO_AM,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(RADIO_AM,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_AM_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(RADIO_AM,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(RADIO_AM,
                Constants.DeviceType.IPOD,false,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_FM_enabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(RADIO_FM,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(RADIO_FM,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_FM_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(RADIO_FM,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(RADIO_FM,
                Constants.DeviceType.IPOD,false,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_SXM_enabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_SXM_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon( Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon( Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD,false,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_DAB_enabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(Constants.SourceType.DAB,
                Constants.DeviceType.IPOD,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(Constants.SourceType.DAB,
                Constants.DeviceType.IPOD,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_ALEXA_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon( Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon( Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE,false,context));
    }

    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_ALEXA_enabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon(Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE,true,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon(Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE,true,context));
    }


    /**
     * @breif Method to test geShortcutGridImageIcon method in MediaUtils.
     */
    @Test
    public void test_geShortcutGridImageIcon_DAB_disabled() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.geShortcutGridImageIcon( Constants.SourceType.DAB,
                Constants.DeviceType.IPOD,false,context
        )).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.geShortcutGridImageIcon( Constants.SourceType.DAB,
                Constants.DeviceType.IPOD,false,context));
    }


    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_BTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.BTA,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                Constants.SourceType.BTA, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_AUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.AUX,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                Constants.SourceType.AUX, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_CP() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.CP_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                Constants.SourceType.CP_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_AA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.AA_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                Constants.SourceType.AA_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_CL() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.IPOD)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                Constants.SourceType.CL_PROJECTION, Constants.DeviceType.IPOD));
    }

    /**
     * @breif Method to test getWidgetSourceImageEightPointFour method in MediaUtils.
     */
    @Test
    public void test_getWidgetSourceImageTenPointOneL_ALEXA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        when( MediaUtils.getWidgetSourceImageTenPointOneL(context,Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE)).thenReturn(mDrawable);
        Assert.assertEquals(mDrawable , MediaUtils.getWidgetSourceImageTenPointOneL(context,
                    Constants.SourceType.ALEXA, Constants.DeviceType.NONE));
    }

    /**
     * @breif Method to test test_setFavSourceImageIcon_BTA method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_BTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(BTA,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                BTA, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_AUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(AUX,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                AUX, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_CP() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(CP_PROJECTION,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                CP_PROJECTION, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_AA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(AA_PROJECTION,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                AA_PROJECTION, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_CL() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(CL_PROJECTION,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                CL_PROJECTION, context, 0, mImageView);
    }


    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_AM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(RADIO_AM,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                RADIO_AM, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_FM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(RADIO_FM,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                RADIO_FM, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_SXM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.SIRIUS_XM,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.SIRIUS_XM, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_DAB() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.DAB,
                MediaConstants.CONST_USB_CONNECTED, Constants.DeviceType.IPOD,
                Constants.SourceType.DAB, context, 0, mImageView);
    }

    /**
     * @breif Method to test setFavSourceImageIcon method in MediaUtils.
     */
    @Test
    public void test_setFavSourceImageIcon_ALEXA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.setFavSourceImageIcon(Constants.SourceType.ALEXA,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.NONE,
                Constants.SourceType.ALEXA, context, 0, mImageView);
    }

    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_CP_PROJECTION() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.CP_PROJECTION,
                Constants.DeviceType.IPOD, context);
    }

    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_AA_PROJECTION() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.AA_PROJECTION,
                Constants.DeviceType.IPOD, context);
    }


    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_CL_PROJECTION() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.IPOD, context);
    }



    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_BTA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        ImageView mImageView =  Mockito.mock(ImageView.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.BTA,
                Constants.DeviceType.IPOD, context);
    }


    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_AUX() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.AUX,
                Constants.DeviceType.IPOD, context);
    }

    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_RADIO_AM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.RADIO_AM,
                Constants.DeviceType.IPOD, context);
    }
    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_RADIO_FM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.RADIO_FM,
                Constants.DeviceType.IPOD, context);
    }
    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_SIRIUS_XM() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.SIRIUS_XM,
                Constants.DeviceType.IPOD, context);
    }
    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_DAB() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.DAB,
                Constants.DeviceType.IPOD, context);
    }

    /**
     * @breif Method to test getSourceImage method in MediaUtils.
     */
    @Test
    public void test_getSourceImage_ALEXA() throws Exception {
        Resources mResources = Mockito.mock(Resources.class);
        Drawable mDrawable =  Mockito.mock(Drawable.class);
        when(context.getResources()).thenReturn(mResources);
        when(mResources.getDrawable(anyInt())).thenReturn(mDrawable);
        MediaUtils.getSourceImage(Constants.SourceType.ALEXA,
                Constants.DeviceType.NONE, context);
    }


    /**
     * @breif Method to test getPlaybackStatus method in MediaUtils.
     */
    @Test
    public void getPlaybackStatus() {
        assertTrue(MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceState.READY,
                Constants.SourceType.USB1));
        assertTrue(MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceState.READY,
                Constants.SourceType.USB2));
        assertTrue(MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceState.READY,
                Constants.SourceType.BTA));
        assertTrue(MediaUtils.getPlaybackStatus(Constants.ConnectionStatus.CONNECTED,
                Constants.SourceState.READY,
                Constants.SourceType.AUX));
    }

    /**
     * @breif Method to test getScanStatus method in MediaUtils.
     */
    @Test
    public void getScanStatus() {
        assertTrue(MediaUtils.getScanStatus(Constants.IndexingStatus.COMPLETED));
    }

    /**
     * @breif Method to test validateRange method in MediaUtils.
     */
    @Test
    public void validateRange() {
        MediaUtils.validateRange(10,11,10);
        MediaUtils.validateRange(11,1,2);
    }
}
