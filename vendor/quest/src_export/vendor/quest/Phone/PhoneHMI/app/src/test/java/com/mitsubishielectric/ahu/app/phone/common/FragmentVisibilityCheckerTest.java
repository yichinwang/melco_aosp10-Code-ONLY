/**
 * @file FragmentVisibilityCheckerTest.java
 * @brief Test class for FragmentVisibilityCheckerTest
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanooj P P
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, DeviceDetailsPresenter.class, Handler.class})
public class FragmentVisibilityCheckerTest {

    FragmentVisibilityChecker mFragmentVisibilityChecker;

    @Mock
    Context mContext;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(constructorsDeclaredIn(Handler.class));
        suppress(methodsDeclaredIn(Handler.class));

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        MockitoAnnotations.openMocks(this);
        mFragmentVisibilityChecker = FragmentVisibilityChecker.getInstance(mContext);
    }


    @Test
    public void test_setContext() {
        mFragmentVisibilityChecker.setContext(mContext);
    }

    @Test
    public void test_updateRecentFragmentVisibility() {
        mFragmentVisibilityChecker.updateRecentFragmentVisibility(1, true);
    }

    @Test
    public void test_updateRecentOnresume_true() {
        mFragmentVisibilityChecker.updateRecentOnresume(1, true);
    }

    @Test
    public void test_updateRecentOnresume_false() {
        mFragmentVisibilityChecker.updateRecentOnresume(1, false);
    }

    @Test
    public void test_updateFavoriteOnresume_true() {
        mFragmentVisibilityChecker.updateFavoriteOnresume(1, true);
    }

    @Test
    public void test_updateFavoriteOnresume_false() {
        mFragmentVisibilityChecker.updateFavoriteOnresume(1, false);
    }

    @Test
    public void test_updateFavoriteFragmentVisibility() {
        mFragmentVisibilityChecker.updateFavoriteFragmentVisibility(1, false);
    }

    @Test
    public void test_clearAllMaps() {
        mFragmentVisibilityChecker.clearAllMaps();
    }

    @Test
    public void test_isAtLeastOneRecentFragmentVisible() {
        mFragmentVisibilityChecker.isAtLeastOneRecentFragmentVisible();
    }

    @Test
    public void test_isAtLeastOneFavoriteFragmentVisible() {
        mFragmentVisibilityChecker.isAtLeastOneFavoriteFragmentVisible();
    }

    @Test
    public void test_isRecentOnresumeAvailable() {
        mFragmentVisibilityChecker.isRecentOnresumeAvailable();
    }

    @Test
    public void test_isFavoriteOnresumeAvailable() {
        mFragmentVisibilityChecker.isFavoriteOnresumeAvailable();
    }

    @Test
    public void test_updateStatusBarInfo() {
        mFragmentVisibilityChecker.updateStatusBarInfo();
    }

    @Test
    public void test_createExplicitFromImplicitIntent() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();

        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));

        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        when(packageManager.queryBroadcastReceivers(intent, PhoneHmiConstants.DEFAULT_INDEX_ZERO)).thenReturn(resolveInfoList);

        mFragmentVisibilityChecker.createExplicitFromImplicitIntent(mContext, intent, "key", bundle);
    }

    @Test
    public void test_createExplicitFromImplicitIntent_with_list() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();

        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));

        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();

        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.app.phone";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";

        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(intent, PhoneHmiConstants.DEFAULT_INDEX_ZERO)).thenReturn(resolveInfoList);

        mFragmentVisibilityChecker.createExplicitFromImplicitIntent(mContext, intent, "key", bundle);
    }
}