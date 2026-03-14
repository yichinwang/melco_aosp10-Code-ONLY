/*
 * @file      FileProviderTest.java
 * @brief     SiriusXM testing class file for FileProvider.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.custom;

import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceHandler;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for FileProvider
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({FileProvider.class,
        LogUtility.class,})
@PowerMockListener(AnnotationEnabler.class)

public class FileProviderTest {

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the ProviderInfo instance
     */
    @Mock
    ProviderInfo providerInfo;

    /**
     * Member variable for keeping the FileProvider instance
     */
    @InjectMocks
    FileProvider fileProvider;

    File file;

    Uri uri;

    FileProvider.SimplePathStrategy simplePathStrategy = new FileProvider.SimplePathStrategy("authority");

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test onCreate.
     */
    @Test
    public void test_OnCreate() throws Exception {
        boolean result = fileProvider.onCreate();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test attachInfo.
     */
    @Test
    public void test_attachInfo() throws SecurityException {
        try {
            fileProvider.attachInfo(mContext, providerInfo);
        } catch (SecurityException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test query.
     */
    @Test
    public void test_getUriForFile1() throws Exception {
        try {
            FileProvider.PathStrategy pathStrategy = mock(FileProvider.PathStrategy.class);
            Whitebox.setInternalState(fileProvider, "mStrategy", pathStrategy);
            File file = mock(File.class);
            fileProvider.getUriForFile(mContext, "authority", file);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test query.
     */
    @Test
    public void test_query() throws Exception {
        FileProvider.PathStrategy pathStrategy = mock(FileProvider.PathStrategy.class);
        Whitebox.setInternalState(fileProvider,"mStrategy",pathStrategy);
        fileProvider.query(null, new String[]{"projection"},
                "selection", new String[]{"selectionArgs"}, "sortOrder");
    }

    @Test (expected = NullPointerException.class)
    public void test_getPathStrategy() throws Exception {
        Whitebox.invokeMethod(fileProvider, "getPathStrategy", mContext,"");
    }

    /**
     * @brief Method to test insert.
     */
    @Test
    public void test_getType() throws Exception {
        try {
            Field field = FileProvider.class.getDeclaredField("mStrategy");
            field.setAccessible(true);
            FileProvider.PathStrategy mStrategy = mock(FileProvider.PathStrategy.class);
            field.set(fileProvider, mStrategy);
            Uri uri = mock(Uri.class);
            fileProvider.getType(uri);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test insert.
     */
    @Test
    public void test_insert() throws Exception {
        try {
            fileProvider.insert(null, null);
        } catch (UnsupportedOperationException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test update.
     */
    @Test
    public void test_update() throws Exception {
        try {
            fileProvider.update(null, null, "selection", new String[]{"selectionArgs"});
        } catch (UnsupportedOperationException e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test delete method.
     */
    @Test
    public void test_delete() throws Exception {
        try {
            Field field = FileProvider.class.getDeclaredField("mStrategy");
            field.setAccessible(true);
            FileProvider.PathStrategy mStrategy = mock(FileProvider.PathStrategy.class);
            field.set(fileProvider, mStrategy);
            Uri uri = mock(Uri.class);
            fileProvider.delete(uri, "selection", new String[]{"selectionArgs"});
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "exception :" + e);
        }
    }

    /**
     * @brief Method to test openFile.
     */
    @Test
    public void test_openFile() throws FileNotFoundException {
        try {
            Field field = FileProvider.class.getDeclaredField("mStrategy");
            field.setAccessible(true);
            FileProvider.PathStrategy mStrategy = mock(FileProvider.PathStrategy.class);
            field.set(fileProvider, mStrategy);
            Uri uri = mock(Uri.class);
            fileProvider.openFile(uri, "r");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case 'r'.
     */
    @Test
    public void test_modeToMode_withModeEqualsr() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "r");
            method.invoke(fileProvider, "wa");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case 'w'.
     */
    @Test
    public void modeToMode_withModeEqualsw() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "w");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case 'wa'.
     */
    @Test
    public void modeToMode_withModeEqualswa() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "wa");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case 'rw'.
     */
    @Test
    public void modeToMode_withModeEqualsrw() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "rw");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case 'rwt'.
     */
    @Test
    public void modeToMode_withModeEqualsrwt() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "rwt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test modeToMode, case null.
     */
    @Test
    public void modeToMode_withModeEqualsnull() throws FileNotFoundException {
        try {
            Method method = FileProvider.class.getDeclaredMethod("modeToMode", String.class);
            method.setAccessible(true);
            method.invoke(fileProvider, "aaaa");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test (expected = NullPointerException.class)
    public void test_getUriForFile() throws Exception {
        fileProvider.getUriForFile(mContext,"",file);
    }

    @Test (expected = NullPointerException.class)
    public void test_getFileForUri() throws Exception {
        fileProvider.getFileForUri(mContext,"",uri);
    }

    /**
     * @brief Method to test buildPath.
     */
    @Test
    public void test_buildPath() throws Exception {
        File base = mock(File.class);
        Whitebox.invokeMethod(fileProvider, "buildPath", base, "segment");
    }

    /**
     * @brief Method to test addRoot.
     */
    @Test
    public void test_addRoot() throws Exception {
        File root = mock(File.class);
        simplePathStrategy.addRoot("name",root);
    }

    /**
     * @brief Method to test getUriForFile.
     */
    @Test
    public void test_getUriForFile2() throws Exception {
        File file = mock(File.class);
        simplePathStrategy.getUriForFile(file);
    }

    /**
     * @brief Method to test getFileForUri.
     */
    @Test
    public void test_getFileForUri1() throws Exception {
        Uri uri = mock(Uri.class);
        simplePathStrategy.getFileForUri(uri);
    }

}

