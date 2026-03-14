package com.mitsubishielectric.ahu.app.personalaccount.common;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountUtilities.class, StatusBarSupport.class})
public class PersonalAccountUtilitiesTest {
    @Mock
    private Context mockApplicationContext;

    @Mock
    Drawable drawable;

    @Mock
    StatusBarSupport statusBarSupport;

    @Mock
    Bitmap bitmap;

    @Mock
    FragmentManager fragmentManager;

    @Mock
    List<Fragment> fragments;

    @Mock
    Resources resources;

    @Mock
    RoundedBitmapDrawable roundedBitmapDrawable;


    int i=10;
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.when(StatusBarSupport.getInstance(mockApplicationContext)).thenReturn(statusBarSupport);


    }


    @Test
    public void testGetFloatFromId() throws Exception {
        float result = PersonalAccountUtilities.getFloatFromId(null, 0);
        Assert.assertEquals(0f, result,0f);
    }

    @Test
    public void testGetColorBasedBitmap() throws Exception {
        Bitmap result = PersonalAccountUtilities.getColorBasedBitmap("text", "colorText", "background");
        Assert.assertEquals(null, result);
    }

    @Test
    public void testGetAvatarBitmap() throws Exception {
        Bitmap result = PersonalAccountUtilities.getAvatarBitmap(drawable);
        Assert.assertEquals(null, result);
    }

    @Test
    public void testDismissAllDialogs() throws Exception {
        int result = PersonalAccountUtilities.dismissAllDialogs(null);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testDismissAllDialogsWithFragmentManager() throws Exception {
        int result = PersonalAccountUtilities.dismissAllDialogs(fragmentManager);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSendBroadCastMessage() throws Exception {
        PersonalAccountUtilities.sendBroadCastMessage(null, null);
    }

    @Test
    public void testIsDefaultIcon() throws Exception {
        boolean result = PersonalAccountUtilities.isDefaultIcon(UiConstants.PA_DEFAULT_PROFILE_1);
        Assert.assertEquals(true, result);
    }

    @Test
    public void testCreateRoundedBitmapDrawable() throws Exception {
        try {
            RoundedBitmapDrawable result = PersonalAccountUtilities.createRoundedBitmapDrawable(resources, bitmap);
            Assert.assertEquals(null, result);
        }catch (Exception e){

        }
    }

    @Test
    public void testCreateBitmapFromDrawable() throws Exception {
        Bitmap result = PersonalAccountUtilities.createBitmapFromDrawable(drawable, 0, 0);
        Assert.assertEquals(null, result);
    }
}

//Generated with love by TestMe :) Please report issues and submit feature requests at: http://weirddev.com/forum#!/testme