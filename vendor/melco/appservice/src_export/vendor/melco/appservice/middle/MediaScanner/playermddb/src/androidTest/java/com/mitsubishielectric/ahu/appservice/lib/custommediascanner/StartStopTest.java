/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import android.content.Context;
import androidx.test.InstrumentationRegistry;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiver;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.Charset;
import java.util.Locale;

import static org.junit.Assert.*;

public class StartStopTest {

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getContentManager() {
        ContentManager contentManager = MddbModule.getContentManager();
        assertNotNull(contentManager);
    }

    @Test
    public void getStorageScanner() {
        StorageScanner storageScanner = MddbModule.getStorageScanner();
        assertNotNull(storageScanner);
    }

    @Test
    public void getStorageReceiver() {
        StorageDeviceReceiver storageDeviceReceiver = MddbModule.getStorageReceiver();
        assertNotNull(storageDeviceReceiver);
    }

    @Test
    public void start() {
        Context appContext = InstrumentationRegistry.getTargetContext();
        MddbModule.start(appContext, Locale.JAPAN, Charset.defaultCharset());
    }

    @Test
    public void stop() {
        MddbModule.stop();
    }

    @Test
    public void systemReset() {
    }
}