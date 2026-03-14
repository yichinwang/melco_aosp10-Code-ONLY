/**
 * @file MediaShortcutProviderTest.java
 * @brief This is the multipane vertical fragment of browse fragments.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.shortcut;

import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar.MediaStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_EXTERNAL_UPDATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_WIDGET_SIZE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * @brief Implementation for MediaShortcutProviderTest class.
 * This Fragment is to add multipane vertical media browse view.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MediaStatusBarManager.class,
        AppWidgetManager.class, TextUtils.class,
        MediaLiveModelImpl.class,MediaShortcutProvider.class, Bundle.class,
        MediaUtils.class, LogUtility.class})

public class MediaShortcutProviderTest {

    /**
     * Variable to store log utility instance.
     */
    @Mock
    private LogUtility mLogUtility;
    /**
     * Variable to store mock object of MediaShortcutProvider.
     */
    private MediaShortcutProvider mMediaShortcutProvider;
    /**
     * Variable to store mock object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * Variable to store mock object of AppWidgetManager.
     */
    @Mock
    private AppWidgetManager mAppWidgetManager;
    /**
     * Variable to store mock object of AppWidgetManager.
     */
    @Mock
    private MediaLiveModelImpl mMediaLiveModel;
    /**
     * @brief Method to init test classes.
     * @throws Exception : field setter init exception.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(MediaStatusBarManager.class);
        PowerMockito.mockStatic(AppWidgetManager.class);
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(Bundle.class);
        PowerMockito.mockStatic(MediaLiveModelImpl.class);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaShortcutProvider = new MediaShortcutProvider();
        PowerMockito.when(MediaLiveModelImpl.getInstance())
                .thenReturn(mMediaLiveModel);
        when(mContext.getSystemService(Context.APPWIDGET_SERVICE))
                .thenReturn(mAppWidgetManager);
    }

    /**
     * @brief Method verify for on update method.
     */
    @Test
    public void testOnUpdate() {
        int[] appWidgetIds = {35};
        PowerMockito.when(TextUtils.isEmpty(anyString())).thenReturn(false);
        PowerMockito.when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Bundle mock = PowerMockito.mock(Bundle.class);
        when(mock.getString(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(String.valueOf(Constants.SourceType.RADIO_FM));
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mock.getString(EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        PowerMockito.when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        AppWidgetProviderInfo appWidgetProviderInfo = mock(AppWidgetProviderInfo.class);
        when(mAppWidgetManager.getAppWidgetInfo(35)).thenReturn(appWidgetProviderInfo);
        when(mAppWidgetManager.getAppWidgetOptions(anyInt()))
                .thenReturn(mock);
        mMediaShortcutProvider.onUpdate(mContext, mAppWidgetManager, appWidgetIds);
        verify(mMediaLiveModel).onUpdateShortcut(String.valueOf(35), Constants.SourceType.RADIO_FM,
                false, MediaConstants.WIDGET_SIZE_H100_W50);
    }


    /**
     * @brief Method verify for on update method.
     */
    @Test
    public void testOnUpdate_false() {
        int[] appWidgetIds = {35};
        Bundle mock = PowerMockito.mock(Bundle.class);
        when(mock.getString(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(String.valueOf(Constants.SourceType.RADIO_FM));
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mock.getString(EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        PowerMockito.when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        AppWidgetProviderInfo appWidgetProviderInfo = mock(AppWidgetProviderInfo.class);
        when(mAppWidgetManager.getAppWidgetInfo(35)).thenReturn(appWidgetProviderInfo);
        when(mAppWidgetManager.getAppWidgetOptions(anyInt()))
                .thenReturn(mock);
        mMediaShortcutProvider.onUpdate(mContext, mAppWidgetManager, appWidgetIds);
        verify(mMediaLiveModel, never()).onUpdateShortcut(String.valueOf(35), Constants.SourceType.RADIO_FM,
                false, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
     * @brief Method verify for on update method.
     */
    @Test
    public void testOnUpdateEmptySource() {
        int[] appWidgetIds = {35};
        PowerMockito.when(TextUtils.isEmpty(anyString())).thenReturn(false);
        PowerMockito.when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Bundle mock = PowerMockito.mock(Bundle.class);
        when(mock.getString(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(String.valueOf(Constants.SourceType.NONE));
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mock.getString(EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        PowerMockito.when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        AppWidgetProviderInfo appWidgetProviderInfo = mock(AppWidgetProviderInfo.class);
        when(mAppWidgetManager.getAppWidgetInfo(35)).thenReturn(appWidgetProviderInfo);
        when(mAppWidgetManager.getAppWidgetOptions(anyInt()))
                .thenReturn(mock);
        mMediaShortcutProvider.onUpdate(mContext, mAppWidgetManager, appWidgetIds);
        verify(mMediaLiveModel, never()).onUpdateShortcut(String.valueOf(35),
                Constants.SourceType.NONE, false, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
     * @brief Method to test shortcut delete method.
     */
    @Test
    public void testOnDeleted() {
        int[] appWidgetIds = {35};
        Bundle mock = mock(Bundle.class);
        when(mock.getInt(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(Constants.SourceType.RADIO_FM);
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mAppWidgetManager.getAppWidgetOptions(35))
                .thenReturn(mock);
        mMediaShortcutProvider.onDeleted(mContext, appWidgetIds);
        verify(mMediaLiveModel).onDelete(String.valueOf(35));
    }

    /**
     * @brief Method to verify shortcut update method call.
     */
    @Test
    public void testUpdateShortcut() {
        PackageManager packageManager = mock(PackageManager.class);
        ArrayList<ResolveInfo> resolveInfos = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo.name = "test";
        resolveInfo.activityInfo.applicationInfo = new ApplicationInfo();
        resolveInfo.activityInfo.applicationInfo.packageName = "packageName";
        resolveInfos.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt()))
                .thenReturn(resolveInfos);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(MediaUtils.class));
        PowerMockito.when(TextUtils.isEmpty(anyString())).thenReturn(false);
        PowerMockito.when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Bundle mock = PowerMockito.mock(Bundle.class);
        when(mock.getString(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(String.valueOf(Constants.SourceType.RADIO_FM));
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mock.getString(EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        PowerMockito.when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        AppWidgetProviderInfo appWidgetProviderInfo = mock(AppWidgetProviderInfo.class);
        when(mAppWidgetManager.getAppWidgetInfo(35)).thenReturn(appWidgetProviderInfo);
        when(mAppWidgetManager.getAppWidgetOptions(anyInt()))
                .thenReturn(mock);
        mMediaShortcutProvider.updateShortcut(mContext, 35, "title",
                null, 0, true);
    }

    /**
     * @brief Method to verify shortcut update method call with status.
     */
    @Test
    public void testUpdateShortcut2() {
        PackageManager packageManager = mock(PackageManager.class);
        ArrayList<ResolveInfo> resolveInfos = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo.name = "test";
        resolveInfo.activityInfo.applicationInfo = new ApplicationInfo();
        resolveInfo.activityInfo.applicationInfo.packageName = "packageName";
        resolveInfos.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(any(), anyInt()))
                .thenReturn(resolveInfos);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(MediaUtils.class));
        PowerMockito.when(TextUtils.isEmpty(anyString())).thenReturn(false);
        PowerMockito.when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Bundle mock = PowerMockito.mock(Bundle.class);
        when(mock.getString(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(String.valueOf(Constants.SourceType.RADIO_FM));
        when(mock.containsKey(MediaConstants.SHORTCUT_TYPE))
                .thenReturn(true);
        when(mock.getString(EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        PowerMockito.when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        AppWidgetProviderInfo appWidgetProviderInfo = mock(AppWidgetProviderInfo.class);
        when(mAppWidgetManager.getAppWidgetInfo(35)).thenReturn(appWidgetProviderInfo);
        when(mAppWidgetManager.getAppWidgetOptions(anyInt()))
                .thenReturn(mock);
        mMediaShortcutProvider.updateShortcut(mContext, 35, "title", null,
                Constants.SourceType.BTA, true, false, MediaConstants.WIDGET_SIZE_H100_W50);
    }


    /**
     * @brief Method to verify shortcut update method call with status.
     */
    @Test
    public void test_isInEditMode() {
        when(AppWidgetManager.getInstance(mContext)).thenReturn(mock(AppWidgetManager.class));
        when(mContext.getSystemService(Service.APPWIDGET_SERVICE))
                .thenReturn(mock(AppWidgetManager.class));
        mMediaShortcutProvider.isInEditMode(10,mAppWidgetManager);
    }


    /**
     * @brief Method to test edit mode.
     */
    @Test
    public void testOnEditMode() {
        Bundle value = new Bundle();
        value.putBoolean(EXTRA_EXTERNAL_UPDATE, true);
        when(mAppWidgetManager.getAppWidgetOptions(35)).thenReturn(value);
        mMediaShortcutProvider.onAppWidgetOptionsChanged(mContext, mAppWidgetManager, 35, null);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(MediaShortcutProvider.getInstance());
    }

    /**
     * @brief Method to verify get widget size method call.
     */
    @Test
    public void test_GetWidgetSize() {
        when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        Bundle mock = mock(Bundle.class);
        when(mAppWidgetManager.getAppWidgetOptions(35))
                .thenReturn(mock);
        when(mock.getString(MediaConstants.EXTRA_WIDGET_SIZE))
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
     * @brief Method to verify get widget size method call with widget size 25.
     */
    @Test
    public void test_GetWidgetSize_25() {
        when(AppWidgetManager.getInstance(mContext)).thenReturn(mAppWidgetManager);
        Bundle mock = mock(Bundle.class);
        mock.putString(AppWidgetManager.EXTRA_APPWIDGET_ID, "12");
        mock.putString(MediaConstants.SHORTCUT_TYPE,
                String.valueOf(Constants.SourceType.USB1));
        mock.putString(MediaConstants.EXTRA_WIDGET_SIZE,
                MediaConstants.WIDGET_SIZE_H50_W50);
        when(mAppWidgetManager.getAppWidgetOptions(12))
                .thenReturn(mock);
        mMediaShortcutProvider.getWidgetSize(mContext, 12);
    }

}
