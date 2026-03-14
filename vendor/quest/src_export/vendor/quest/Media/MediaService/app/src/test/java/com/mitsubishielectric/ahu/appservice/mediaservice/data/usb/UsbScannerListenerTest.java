/**
 * @file        UsbScannerListenerTest.java
 * @brief       This file contains the Junit test cases for UsbScannerListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import android.os.AsyncTask;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for UsbScannerListener class.
 * All the test cases for methods in the UsbScannerListener is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MddbModule.class, LogUtility.class, MediaConfigManager.class, AsyncTask.class})
public class UsbScannerListenerTest {

    /**
     * Instance of ContentManager.
     */
    @Mock
    ContentManager sContentManager;

    /**
     * Instance of StorageScanner.
     */
    @Mock
    StorageScanner sStorageScanner;

    /**
     * Instance of IUsbScannerListener.
     */
    @Mock
    IUsbScannerListener mUsb1listener;

    /**
     * Instance of IUsbScannerListener.
     */
    @Mock
    IUsbScannerListener mUsb2listener;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of MediaConfigManager.
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Instance of UsbScannerListener.
     */
    UsbScannerListener usbScannerListener;

    /**
     * @brief Test case for getInstance method
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MddbModule.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        PowerMockito.mockStatic(AsyncTask.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaConfigManager = mock(MediaConfigManager.class);
        usbScannerListener = UsbScannerListener.getInstance();
        Whitebox.setInternalState(usbScannerListener, "mMediaConfigManager", mMediaConfigManager);
    }

    /**
     * @brief Test case for onMounted method
     */
    @Test
    public void testOnMounted() throws Exception {
        usbScannerListener.onMounted(mock(StorageVolumeInfo.class));
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();
        usbScannerListener.onMounted(null);
    }

    /**
     * @brief Test case for onUnmounted method
     */
    @Test
    public void testOnUnmounted() throws Exception {
        when(sContentManager.findVolume(any())).thenReturn(null);
        usbScannerListener.onUnmounted(null);
    }

    /**
     * @brief Test case for onScanInfoUpdated method
     */
    @Test
    public void testOnScanInfoUpdated() throws Exception {
        when(sContentManager.findVolume(any())).thenReturn(null);
        usbScannerListener.onScanInfoUpdated(mock(StorageVolumeInfo.Id.class), mock(ScanInfo.class));
    }

    /**
     * @brief Test case for onContentUpdated method
     */
    @Test
    public void testOnContentUpdated() throws Exception {
        when(sContentManager.findVolume(any())).thenReturn(null);
        usbScannerListener.onContentUpdated(mock(StorageVolumeInfo.Id.class), mock(ContentInfo.class));

    }

    /**
     * @brief Test case for init method
     */
    @Test
    public void testInit() throws Exception {
        MediaConfigManager mediaConfigManager = mock(MediaConfigManager.class);
        PowerMockito.when(MediaConfigManager.getInstance())
                .thenReturn(mediaConfigManager);
        IUsbScannerListener _usbScannerListener = mock(IUsbScannerListener.class);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(mMediaConfigManager.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getUsbPresence()).thenReturn(1);
        usbScannerListener.init(mContext, 2, _usbScannerListener, "1");
        when(vehicleConfig.getUsbPresence()).thenReturn(0);
        usbScannerListener.init(mContext, 2, _usbScannerListener, "1");
        when(mMediaConfigManager.getVehicleConfiguration()).thenReturn(null);
        usbScannerListener.init(mContext, 2, _usbScannerListener, "1");
    }

    /**
     * @brief Test case for getContentManager method
     */
    @Test
    public void test_getContentManager() throws Exception {
        usbScannerListener.getContentManager();
    }

    /**
     * @brief Test case for getStorageScanner method
     */
    @Test
    public void test_getStorageScanner() throws Exception {
        usbScannerListener.getStorageScanner();
    }

    /**
     * @brief Test case for destroy method
     */
    @Test
    public void testDestroy() throws Exception {
        usbScannerListener.destroy(0);
    }

    /**
     * @brief Test case for unRegisterListeners method
     */
    @Test
    public void testUnRegisterListeners() throws Exception {
        usbScannerListener.unRegisterListeners(0);
    }

    /**
     * @brief Test case for getCorrectedPortNo method
     */
    @Test
    public void testGetCorrectedPortNo() throws Exception {
        String result = usbScannerListener.getCorrectedPortNo("receivedPortNo.");
        Assert.assertEquals("", result);
    }
}