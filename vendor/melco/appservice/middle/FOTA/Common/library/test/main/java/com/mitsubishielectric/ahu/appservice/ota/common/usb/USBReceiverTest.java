/*
 * COPYRIGHT (C) 2019, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({StorageVolume.class,
        Environment.class})
public class USBReceiverTest {
    @Mock private IUSBEventListener mockListener;
    @Mock private Context mockContext;
    @Mock private StorageManager mockStorageManager;
    @Mock private StorageVolume mockStorageVolume;
    @Mock private Intent mockIntent;
    @Captor private ArgumentCaptor<IntentFilter> captorIntentFilter;
    @Captor private ArgumentCaptor<File> captorFile;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mockStatic(Environment.class);
    }

    @Test
    public void constructor() {
        final String expectedPath = "/storages/usb_drive";
        when(mockContext.getSystemService(Context.STORAGE_SERVICE)).thenReturn(mockStorageManager);
        when(mockStorageManager.getStorageVolumes()).thenReturn(Arrays.asList(mockStorageVolume));
        when(mockStorageVolume.isRemovable()).thenReturn(true);
        when(mockStorageVolume.getPath()).thenReturn(expectedPath);
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        verify(mockContext).getSystemService(Context.STORAGE_SERVICE);
        verify(mockStorageManager).getStorageVolumes();
        verify(mockStorageVolume).isRemovable();
        verify(mockContext).registerReceiver(eq(usbReceiver), captorIntentFilter.capture());
        assertNotNull(usbReceiver);
        assertEquals(Intent.ACTION_MEDIA_MOUNTED, captorIntentFilter.getValue().getAction(0));
        assertEquals(Intent.ACTION_MEDIA_EJECT, captorIntentFilter.getValue().getAction(1));
    }

    @Test
    public void getPathToUsb() {
        final String expectedPath = "/storages/usb_drive";
        when(mockContext.getSystemService(anyString())).thenReturn(mockStorageManager);
        when(mockStorageManager.getStorageVolumes()).thenReturn(Arrays.asList(mockStorageVolume));
        when(mockStorageVolume.isRemovable()).thenReturn(true);
        when(mockStorageVolume.getPath()).thenReturn(expectedPath);
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        verify(mockContext).getSystemService(Context.STORAGE_SERVICE);
        verify(mockStorageManager).getStorageVolumes();
        verify(mockStorageVolume).isRemovable();
        String path = usbReceiver.getPathToUsb();
        assertEquals(expectedPath + File.separator, path);
    }

    @Test
    public void getPathToUsbNoRemovableVolumes() {
        when(mockContext.getSystemService(anyString())).thenReturn(mockStorageManager);
        when(mockStorageManager.getStorageVolumes()).thenReturn(Arrays.asList(mockStorageVolume));
        when(mockStorageVolume.isRemovable()).thenReturn(false);
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        String path = usbReceiver.getPathToUsb();
        verify(mockContext).getSystemService(Context.STORAGE_SERVICE);
        verify(mockStorageManager).getStorageVolumes();
        verify(mockStorageVolume).isRemovable();
        assertNull(path);
    }

    @Test
    public void onReceiveMediaMounted() throws Exception {
        final String expectedPath = "/storages/usb_drive";
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        when(mockIntent.getAction()).thenReturn(Intent.ACTION_MEDIA_MOUNTED);
        when(mockIntent.getData()).thenReturn(Uri.parse("file://" + expectedPath));
        PowerMockito.when(Environment.class, "isExternalStorageRemovable", captorFile.capture()).thenReturn(true);
        usbReceiver.onReceive(mockContext, mockIntent);
        verify(mockIntent).getAction();
        verify(mockIntent).getData();
        verify(mockListener).onUSBAttach(expectedPath + File.separator);
        assertEquals(expectedPath, captorFile.getValue().getPath());
    }

    @Test
    public void onReceiveNotRemovableMediaMounted() throws Exception {
        final String expectedPath = "/storages/usb_drive";
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        when(mockIntent.getAction()).thenReturn(Intent.ACTION_MEDIA_MOUNTED);
        when(mockIntent.getData()).thenReturn(Uri.parse("file://" + expectedPath));
        PowerMockito.when(Environment.class, "isExternalStorageRemovable", captorFile.capture()).thenReturn(false);
        usbReceiver.onReceive(mockContext, mockIntent);
        verify(mockIntent).getAction();
        verify(mockIntent).getData();
        assertEquals(expectedPath, captorFile.getValue().getPath());
    }

    @Test
    public void onReceiveMediaEjected() throws Exception {
        final String expectedPath = "/storages/usb_drive";
        USBReceiver usbReceiver = new USBReceiver(mockListener, mockContext);
        when(mockIntent.getAction()).thenReturn(Intent.ACTION_MEDIA_EJECT);
        usbReceiver.onReceive(mockContext, mockIntent);
        verify(mockIntent).getAction();
        verify(mockListener).onUSBDetach();
    }
}