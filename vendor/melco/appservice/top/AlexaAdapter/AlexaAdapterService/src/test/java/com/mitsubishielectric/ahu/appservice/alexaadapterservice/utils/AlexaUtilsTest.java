/**
 * @file        AlexaUtilsTest.java
 * Class used to test alexa utils test.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Class used to test alexa utils test.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class})
public class AlexaUtilsTest {

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        AlexaAdapterLog adapterLog = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                adapterLog);
        when(AlexaAdapterLog.getLogInstance())
                .thenReturn(adapterLog);
    }

    /**
     * Method to test getStringResource;
     */
    @Test
    public void test_getStringResource() {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        String expected = "data";
        when(resources.getString(0)).thenReturn(expected);
        String result = AlexaUtils.getStringResource(context, 0);
        Assert.assertEquals(expected, result);
    }

    /**
     * Method to test getStringResource_throwsException;
     */
    @Test
    public void test_getStringResource_throwsException() {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        String expected = "data";
        when(resources.getString(0)).thenThrow(NoSuchFieldError.class)
                .thenReturn(expected);
        String result = AlexaUtils.getStringResource(context, 0);
        Assert.assertNotEquals(expected, result);
    }

    /**
     * Method to test getStringResource_contextNull;
     */
    @Test
    public void test_getStringResource_contextNull() {
        String expected = "data";
        String result = AlexaUtils.getStringResource(null, 0);
        Assert.assertNotEquals(expected, result);
    }

    /**
     * Method to test sendCloseAlexaSessionToNavi;
     */
    @Test
    public void test_sendCloseAlexaSessionToNavi() {
        String expected = "data";
        Context context = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        ArrayList<ResolveInfo> value = new ArrayList<>();
        ResolveInfo resolveInfo = mock(ResolveInfo.class);
        ActivityInfo activityInfo = mock(ActivityInfo.class);
        ApplicationInfo applicationInfo = mock(ApplicationInfo.class);
        Whitebox.setInternalState(resolveInfo, "activityInfo", activityInfo);
        Whitebox.setInternalState(activityInfo, "applicationInfo",
                applicationInfo);
        Whitebox.setInternalState(applicationInfo,
                "packageName", "djkfdshf");
        Whitebox.setInternalState(applicationInfo,
                "name", "djkfdshf");
        value.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt()))
                .thenReturn(value);
        AlexaUtils.sendCloseAlexaSessionToNavi(context, expected);
    }

    /**
     * Method to test sendCloseAlexaSessionToNavi_packageNull;
     */
    @Test
    public void test_sendCloseAlexaSessionToNavi_packageNull() {
        String expected = "data";
        Context context = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        AlexaUtils.sendCloseAlexaSessionToNavi(context, expected);
    }

    /**
     * Method to test sendCloseAlexaSessionToNavi_resolveInfoNull;
     */
    @Test
    public void test_sendCloseAlexaSessionToNavi_resolveInfoNull() {
        String expected = "data";
        Context context = mock(Context.class);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(any(), anyInt())).thenReturn(null);
        AlexaUtils.sendCloseAlexaSessionToNavi(context, expected);
    }
}