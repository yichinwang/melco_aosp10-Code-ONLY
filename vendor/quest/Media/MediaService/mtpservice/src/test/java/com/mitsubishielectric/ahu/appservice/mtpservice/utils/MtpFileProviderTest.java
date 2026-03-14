/*
 * @file      MtpFileProviderTest.java
 * @brief     This is the file provider for sharing files saved in files directory.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Gokul
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.utils;

import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.android.XmlResourceParserImpl;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.mockito.Mockito.doThrow;

/**
 * @brief Class contains the JUnit test cases for MtpFileProviderTest class.
 * All the test cases for methods in the MtpFileProviderTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, XmlResourceParserImpl.class})
public class MtpFileProviderTest {

    /**
     * Variable for holding mock instance of MtpFileProvider.
     */
    MtpFileProvider mMtpFileProvider;

    /**
     * Variable for holding mock instance of MtpFileProvider.
     */
    @Mock
    File mMediaFile;

    /**
     * Variable for holding mock instance of MtpFileProvider.
     */
    @Mock
    Context mContext;
    @Mock
    private MtpFileProvider.PathStrategy mStrategy;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(XmlResourceParserImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpFileProvider = new MtpFileProvider();
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        ProviderInfo providerInfo = mock(ProviderInfo.class);
        when(packageManager.resolveContentProvider(any(), anyInt()))
                .thenReturn(providerInfo);
        when(packageManager.resolveContentProvider(anyString(), anyInt()))
                .thenReturn(providerInfo);
        Whitebox.setInternalState(mMtpFileProvider, "mStrategy", mStrategy);
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotEquals(null, mMtpFileProvider);
    }

    /**
     * @brief Method for testing getUriForFile method.
     */
/*    @Test
    public void test_getUriForFile() throws Exception {
        Uri uri = Uri.parse("content://external/images/media/470939");
        PackageManager manager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(manager);
        ProviderInfo providerInfo = mock(ProviderInfo.class);
        when(manager.resolveContentProvider(anyString(), anyInt()))
                .thenReturn(providerInfo);
        when(providerInfo.loadXmlMetaData(manager,
                "android.support.FILE_PROVIDER_PATHS"))
                .thenReturn(mock(XmlResourceParserImpl.class));
        when(MtpFileProvider.getUriForFile(mContext,
                Constants.MTP_AUTHORITY_FILE_PROVIDER, mMediaFile)).thenReturn(uri);
        Assert.assertNotEquals(uri, MtpFileProvider.getUriForFile(mContext,
                Constants.MTP_AUTHORITY_FILE_PROVIDER, mMediaFile));
    }*/

    /**
     * @brief Method for testing getSourceTypeFromHubDescriptors method.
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
     * @brief Method for testing copyOf method.
     */
    @Test
    public void test_copyOf_object() throws Exception {
            setReflectPrivateMethod_withParam("copyOf",
                    Object[].class, int.class).invoke(mMtpFileProvider,new String[2], 1);
    }

    /**
     * @brief Method for testing copyOf method.
     */
    @Test
    public void test_copyOf_test2() throws Exception {
        setReflectPrivateMethod_withParam("copyOf",
                String[].class, int.class).invoke(mMtpFileProvider,new String[2], 1);
    }

    /**
     * @brief Method for testing getSourceTypeFromHubDescriptors method.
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
        mMtpFileProvider.onCreate();
    }

    /**
     * @brief Method for testing attachInfo method.
     */
    @Test(expected = SecurityException.class)
    public void test_attachInfo() throws Exception {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.exported = false;
        mMtpFileProvider.attachInfo(mContext, providerInfo);
    }

    /**
     * @brief Method for testing attachInfo method.
     */
    @Test(expected = SecurityException.class)
    public void test_attachInfo_test2() throws Exception {
        ProviderInfo providerInfo = new ProviderInfo();
        providerInfo.exported = true;
        providerInfo.grantUriPermissions = false;
        providerInfo.authority = "authority";
        mMtpFileProvider.attachInfo(mContext, providerInfo);

    }

    /**
     * @brief Method for testing insert method.
     */
    @Test (expected = UnsupportedOperationException.class )
    public void test_insert() throws Exception {
        mMtpFileProvider.insert(Uri.parse("Sample/file/name"), new ContentValues());
    }

    /**
     * @brief Method for testing update method.
     */
    @Test (expected = UnsupportedOperationException.class)
    public void test_update() throws Exception {
        mMtpFileProvider.update(Uri.parse("Sample/file/name"), new ContentValues(), "", new String[0]);
    }

    /**
     * @brief Method for testing openFile method.
     */
    @Test
    public void test_openFile() throws Exception {
        mMtpFileProvider.openFile(Uri.parse("Sample/file/name"),"rw");
    }

    /**
     * @brief Method for testing delete method.
     */
    @Test
    public void test_delete() {
        File file = mock(File.class);
        when(mStrategy.getFileForUri(any()))
                .thenReturn(file);
        mMtpFileProvider.delete(Uri.parse("Sample/file/name"),"",new String[0]);
        mMtpFileProvider.delete(Uri.parse(""),"",new String[0]);
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"r");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode2()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"w");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode3()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"wa");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode4()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"rw");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test
    public void test_modeToMode5()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"rwt");
    }

    /**
     * @brief Method to  test modeToMode
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_modeToMode_Invalid()  throws Exception{
        setReflectPrivateMethod_withParam("modeToMode",
                String.class).invoke(mMtpFileProvider,"");
    }

    /**
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     * @brief Method for reflection of private method.
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mMtpFileProvider.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMtpFileProvider.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

}
