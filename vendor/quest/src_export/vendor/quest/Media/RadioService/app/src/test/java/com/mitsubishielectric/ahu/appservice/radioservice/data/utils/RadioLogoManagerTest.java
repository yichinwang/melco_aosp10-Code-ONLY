/**
 * @file      RadioLogoManagerTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PATH_DELIMITER;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_IMAGES_DIRECTORY;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        RadioLogoManager.class,
        LogUtility.class,File.class,
        ByteArrayOutputStream.class,
        BitmapFactory.class,
        })
public class RadioLogoManagerTest {

    /**
     * Member variable for keeping the instance of mContext.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of File.
     */
    @Mock
    File file;

    /**
     * Member variable for keeping the instance of ByteArrayOutputStream.
     */
    @Mock
    ByteArrayOutputStream mStream;

    /**
     * Member variable for keeping the instance of ByteArrayOutputStream.
     */
    @Mock
    BitmapFactory mBitmapFactory;

    /**
     * Member variable for keeping the instance of Bitmap.
     */
    @Mock
    Bitmap mImage;

    /**
     * Member variable for keeping the instance of Bitmap.
     */
    @Mock
    Bitmap mAlbumArtBitmap;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    RadioLogoManager radioLogoManager;

    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        radioLogoManager = RadioLogoManager.getInstance();
    }


    /**
     * @brief Method to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        RadioLogoManager result = RadioLogoManager.getInstance();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test GetLogoImageExistStatus.
     */
    @Test
    public void testGetLogoImageExistStatus() throws Exception {
        PowerMockito.mockStatic(File.class);
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(file);

        Field fieldContext = radioLogoManager.getClass().getDeclaredField("mContext");
        FieldSetter.setField(radioLogoManager, fieldContext, mContext);


        Mockito.when(mContext.getCacheDir()).thenReturn(file);
        Mockito.when(file.getPath()).thenReturn("/sdcard/image");

        file = new File(mContext.getCacheDir().getPath()+ PATH_DELIMITER + DAB_IMAGES_DIRECTORY, "fileName");
        Mockito.when(file.exists()).thenReturn(true);

        boolean result = radioLogoManager.getLogoImageExistStatus("fileName");
        Assert.assertEquals(true, result);
    }


    /**
     * @brief Method to test aveImageLogo.
     */
    @Test
    public void testSaveImageLogo() throws Exception {
        PowerMockito.mockStatic(ByteArrayOutputStream.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.whenNew(ByteArrayOutputStream.class).withAnyArguments().thenReturn(mStream);
        PowerMockito.whenNew(BitmapFactory.class).withAnyArguments().thenReturn(mBitmapFactory);
        when(mAlbumArtBitmap.getByteCount()).thenReturn(2);
        Field fieldContext = radioLogoManager.getClass().getDeclaredField("mAlbumArtBitmap");
        FieldSetter.setField(radioLogoManager, fieldContext, mAlbumArtBitmap);
        try {
            radioLogoManager.saveImageLogo(mAlbumArtBitmap);
        } catch (Exception e) {

        }
    }

    /**
     * @brief Method to test aveImageLogo.
     */
    @Test
    public void testSaveImageLogo_image_null() throws Exception {
        PowerMockito.mockStatic(ByteArrayOutputStream.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.whenNew(ByteArrayOutputStream.class).withAnyArguments().thenReturn(mStream);
        PowerMockito.whenNew(BitmapFactory.class).withAnyArguments().thenReturn(mBitmapFactory);
        when(mAlbumArtBitmap.getByteCount()).thenReturn(2);
        Field fieldContext = radioLogoManager.getClass().getDeclaredField("mAlbumArtBitmap");
        FieldSetter.setField(radioLogoManager, fieldContext, null);
        radioLogoManager.saveImageLogo(null);

    }


    /**
     * @brief Method to test DeleteImageLogo.
     */
    @Test
    public void testDeleteImageLogoElse() throws Exception {
        PowerMockito.mockStatic(File.class);
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(file);

        Field fieldContext = radioLogoManager.getClass().getDeclaredField("mContext");
        FieldSetter.setField(radioLogoManager, fieldContext, mContext);

        Mockito.when(mContext.getCacheDir()).thenReturn(file);
        Mockito.when(file.getPath()).thenReturn("/sdcard/image");
        Mockito.when(file.exists()).thenReturn(true);
        radioLogoManager.deleteImageLogo("fileName");
    }

    @Test
    public void testDeleteImageLogo() throws Exception {
        PowerMockito.mockStatic(File.class);
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(file);

        Field fieldContext = radioLogoManager.getClass().getDeclaredField("mContext");
        FieldSetter.setField(radioLogoManager, fieldContext, mContext);

        Mockito.when(mContext.getCacheDir()).thenReturn(file);
        Mockito.when(file.getPath()).thenReturn("/sdcard/image");
        Mockito.when(file.exists()).thenReturn(false);
        radioLogoManager.deleteImageLogo("fileName");
    }


    @Test
    public void testsetContext() {
        radioLogoManager.setContext(mContext);
    }

    @Test
    public void testgetImageBitmap() {
        radioLogoManager.getImageBitmap();
    }
}
