/**
 * @file        MediaFileProviderTest.java
 * @brief       This file contains the implementation of MediaFileProviderTest class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal T Salim
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.android.XmlResourceParserImpl;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, XmlResourceParserImpl.class})
public class MediaFileProviderTest {

    /**
     * Member variable for keeping the instance of MediaFileProvider
     */
    MediaFileProvider mMediaFileProvider;

    /**
     * Variable for holding mock instance of MediaFileProvider.
     */
    @Mock
    File mMediaFile;

    /**
     * Variable for holding mock instance of context
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of ProviderInfo
     */
    private ProviderInfo info;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(XmlResourceParserImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaFileProvider = new MediaFileProvider();
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        ProviderInfo providerInfo = mock(ProviderInfo.class);
        when(packageManager.resolveContentProvider(any(), anyInt()))
                .thenReturn(providerInfo);
        when(packageManager.resolveContentProvider(anyString(), anyInt()))
                .thenReturn(providerInfo);
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotEquals(null, mMediaFileProvider);
    }

    /**
     * @brief Method for testing copyOf method.
     */
    @Test
    public void test_copyOf() throws Exception {
        try {
            setReflectPrivateMethod_withParam("copyOf",
                    Object.class, Integer.class).invoke(new Object(), Constants.SourceType.USB1);
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method for testing copyOf object method.
     */
    @Test
    public void test_copyOf_object() throws Exception {
        setReflectPrivateMethod_withParam("copyOf",
                Object[].class, int.class).invoke(mMediaFileProvider, new String[2], 1);
    }

    /**
     * @brief Method for testing copyOf method.
     */
    @Test
    public void test_copyOf_test2() throws Exception {
        setReflectPrivateMethod_withParam("copyOf",
                String[].class, int.class).invoke(mMediaFileProvider, new String[2], 1);
    }

    /**
     * @brief Method for testing copyOf string method.
     */
    @Test
    public void test_copyOfString() throws Exception {
        String[] cols = {"j,k,"};
        try {
            setReflectPrivateMethod_withParam("copyOf",
                    String.class, Integer.class).invoke(cols, Constants.SourceType.USB1);
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method for testing onCreate method.
     */
    @Test
    public void test_onCreate() throws Exception {
        mMediaFileProvider.onCreate();
    }

    /**
     * @brief Method for testing attachInfo method.
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_attachInfo() throws Exception {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.exported = true;
        providerInfo.grantUriPermissions = true;
        mMediaFileProvider.attachInfo(mContext, providerInfo);
    }

    /**
     * @brief Method for testing attachInfo method.
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_attachInfo_test2() throws Exception {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.exported = true;
        providerInfo.grantUriPermissions = true;
        providerInfo.authority = "authority";
        mMediaFileProvider.attachInfo(mContext, providerInfo);
    }

    /**
     * @brief Method for testing insert method.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void test_insert() throws Exception {
        mMediaFileProvider.insert(Uri.parse("Sample/file/name"), new ContentValues());
    }

    /**
     * @brief Method for testing update method.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void test_update() throws Exception {
        mMediaFileProvider.update(Uri.parse("Sample/file/name"), new ContentValues(), "", new String[0]);
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "r");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode2() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "w");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode3() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "wa");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode4() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "rw");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode5() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "rwt");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_modeToMode_Invalid() throws Exception {
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMediaFileProvider, "");
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mMediaFileProvider.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMediaFileProvider.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }
}