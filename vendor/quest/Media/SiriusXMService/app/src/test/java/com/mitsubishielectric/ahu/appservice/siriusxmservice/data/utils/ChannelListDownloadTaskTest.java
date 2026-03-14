/*
 * @file      ChannelListDownloadTaskTest.java
 * @brief     ChannelListDownloadTaskTest testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhinand P
 */


package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.siriusxm.emma.generated.ChannelInfo;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.VectorLiveChannel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit Test class for ChannelListDownloadTaskTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class, SiriusxmFactoryResetManager.class, SiriusxmServiceManager.class,
        VCByte.class})
@PowerMockListener(AnnotationEnabler.class)
public class ChannelListDownloadTaskTest {

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ChannelListDownloadTask.
     */
    @InjectMocks
    ChannelListDownloadTask channelListDownloadTask;

    @Mock
    VectorLiveChannel vectorLive;

    /**
     * @brief Method to set up the ChannelListDownloadTask.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
    }

    /**
     * @brief Method to test DoInBackground().
     */
    @Test
    public void testDoInBackground() throws Exception {
        VectorLiveChannel vectorLiveChannel = mock(VectorLiveChannel.class);
        Void result = channelListDownloadTask.doInBackground(vectorLiveChannel);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test onCancelled().
     */
    @Test
    public void test_onCancelled() {
        channelListDownloadTask.onCancelled();
    }

    /**
     * @brief Method to test SaveChannelList.
     */
    @Test
    public void testSaveChannelList() throws Exception {
        VectorLiveChannel vectorLive = mock(VectorLiveChannel.class);
        ChannelInfo channelInfo = mock(ChannelInfo.class);
        LiveChannel liveChannel = mock(LiveChannel.class);
        when(vectorLive.size()).thenReturn(Long.valueOf(3));
        when(vectorLive.at(0)).thenReturn(liveChannel);
        SiriusxmServiceManager context = mock(SiriusxmServiceManager.class);
        whenNew(SiriusxmServiceManager.class).withAnyArguments().thenReturn(context);
        Method method = ChannelListDownloadTask.class
                .getDeclaredMethod("saveChannelList", VectorLiveChannel.class);
        method.setAccessible(true);
        try {
            method.invoke(channelListDownloadTask, vectorLive);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Method to test SaveChannelLogo.
     */
    @Test
    public void testSaveChannelLogo() throws Exception {
        when(vectorLive.size()).thenReturn(Long.valueOf(3));
        ImageSet imageSet = mock(ImageSet.class);
        whenNew(ImageSet.class).withAnyArguments().thenReturn(imageSet);
        Method method=ChannelListDownloadTask.class
                .getDeclaredMethod("saveChannelLogo", VectorLiveChannel.class);
        method.setAccessible(true);
        try {
            method.invoke(channelListDownloadTask, vectorLive);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Method to test Check And Notify ChannelListDownloadTask.
     */
    @Test
    public void testCheckAndNotify() throws Exception {
        ImageSet imageSet = mock(ImageSet.class);
        whenNew(ImageSet.class).withAnyArguments().thenReturn(imageSet);
        Method method=ChannelListDownloadTask.class
                .getDeclaredMethod("checkAndNotify", boolean.class);
        method.setAccessible(true);
        try {
            method.invoke(channelListDownloadTask, true);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }
}
