/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import android.content.res.AssetManager;
import android.os.Build;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PppConfigurationHelperTest {

    @Mock private AssetManager mAssetManager;

    @Rule public TemporaryFolder mTemporaryFolder = new TemporaryFolder();

    private PppConfigurationHelper mHelper;

    @Before
    public void setUp() {
        mHelper = new PppConfigurationHelper(mAssetManager);
    }

    @Test
    public void testGetFilesystemConfigPath() throws IOException {
        Build.TYPE = "user";
        Assert.assertNull(mHelper.getFilesystemConfigPath("anyPath"));

        Build.TYPE = "userdebug";
        Assert.assertNull(mHelper.getFilesystemConfigPath(null));
        Assert.assertNull(mHelper.getFilesystemConfigPath("/invalid/path"));

        File directory = mTemporaryFolder.newFolder("testFolder");
        Assert.assertNull(mHelper.getFilesystemConfigPath(directory.getPath()));

        File file = mTemporaryFolder.newFile("testFile");
        Assert.assertEquals(file.getPath(), mHelper.getFilesystemConfigPath(file.getPath()));
    }

    @Test
    public void testGetDefaultConfigFromFile() throws IOException {
        InputStream inputStream = new ByteArrayInputStream("noauth\ndebug\nnodetach".getBytes());
        Mockito.when(mAssetManager.open(Mockito.anyString())).thenReturn(inputStream);
        Assert.assertEquals(
                "noauth debug nodetach", mHelper.getDefaultConfigFromFile("options.txt"));
    }

    @Test
    public void testGetDefaultConfigFromFileExceptionCase() throws IOException {
        Mockito.doThrow(new IOException()).when(mAssetManager).open(Mockito.anyString());
        Assert.assertNull(mHelper.getDefaultConfigFromFile("options.txt"));
    }
}
