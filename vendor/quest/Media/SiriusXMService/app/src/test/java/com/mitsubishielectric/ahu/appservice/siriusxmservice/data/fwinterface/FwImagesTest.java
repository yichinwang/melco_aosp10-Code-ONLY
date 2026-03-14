/*
 * @file      FwImagesTest.java
 * @brief     SiriusXM testing class file for FwImages.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.LiveChannel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.anyInt;

import java.io.File;


/**
 * @brief SiriusXM testing class file for FwImages.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        SiriusxmServiceManager.class,
        SiriusxmObjectConverter.class,
        LogUtility.class,
        FwImages.class,
        Context.class})
@PowerMockListener(AnnotationEnabler.class)
public class FwImagesTest {

    /**
     * Member variable for keeping the LogUtility instance
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the FwImages instance
     */
    @InjectMocks
    FwImages fwImages;

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the SiriusxmObjectConverter instance
     */
    @Mock
    SiriusxmObjectConverter siriusxmObjectConverter;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Context.class);
        PowerMockito.mockStatic(FwImages.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.whenNew(FwImages.class).withNoArguments().thenReturn(fwImages);
        TestUtils.setFieldValue("mContext", siriusxmObjectConverter, mContext);
        TestUtils.setFieldValue("mFwImages", siriusxmObjectConverter, fwImages);
        Mockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
    }

    /**
     * @brief Method to test getChannelLogoUri.
     */
    @Test
    public void testGetChannelLogoUri() throws Exception {
        Uri result = fwImages.getChannelLogoUri(0L);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getImageUriString.
     */
    @Test
    public void testGetImageUriString() throws Exception {
        Context context = mock(Context.class);
        when(SiriusxmServiceManager.getInstance().getContext()).thenReturn(mContext);
        Uri result = fwImages.getImageUriString(0, 0L);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getImageUriString.
     */
    @Test
    public void testGetImageUriString2() throws Exception {
        when(SiriusxmServiceManager.getInstance().getContext()).thenReturn(mContext);
        Uri result = fwImages.getImageUriString("fileName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getImageSelector.
     */
    @Test
    public void testGetImageSelector() throws Exception {
        fwImages.getImageSelector(1);
//        ImageSelector result = fwImages.getImageSelector(1);
//        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test clearDirectory.
     */
    @Test
    public void testClearDirectory() throws Exception {
        fwImages.clearDirectory("");
    }

    /**
     * @brief Method to test logoUpdateEvent.
     */
    @Test
    public void testClogoUpdateEvent() throws Exception {
        AsyncResult<String> callBack = mock(AsyncResult.class);
        LiveChannel liveChannel = mock(LiveChannel.class);
        fwImages.logoUpdateEvent(liveChannel, callBack,1);
    }
}

