/**
 * @file       ComfortShortCutProviderTest.java
 * @brief      This file contains test implementation of ComfortShortCutProvider class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate;

import static org.powermock.api.mockito.PowerMockito.when;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Display;
import android.view.WindowManager;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;


@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*" })
@PrepareForTest({Bundle.class, Util.class, Bitmap.class, Display.class, ScreenConfig.class, ShortcutCacheManager.class, ComfortShortCutProvider.class})
public class ComfortShortCutProviderTest {

    /**
     * Instance of the ComfortShortCutUpdateViewReceiver.
     */
    @InjectMocks
    ComfortShortCutProvider mComfortShortCutProvider;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of the AppWidgetManager.
     */
    @Mock
    AppWidgetManager mAppWidgetManager;

    /**
     * Instance of the Bitmap.
     */
    @Mock
    Bitmap mBitmap;

    /**
     * Instance of the Util.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of the ScreenResolution.
     */
    @Mock
    ScreenResolution mScreenResolution;

    /**
     * List of the ComfortShortcutOption.
     */
    @Mock
    ArrayList<ComfortShortcutOption> mComfortShortcutOptions;

    /**
     * Instance of the ComfortShortcutOption.
     */
    ComfortShortcutOption mComfortShortcutOption;

    /**
     * Instance of the ComfortShortcutListItem.
     */
    @Mock
    ComfortShortcutListItem mComfortShortcutListItem;

    /**
     * List of theComfortShortcutListItem.
     */
    @Mock
    ArrayList<ComfortShortcutListItem> mComfortShortcutListItems;

    /**
     * List of the ComfortShortcutOption.
     */
    @Mock
    List<ComfortShortcutOption>  mComfortShortcutOptionList;

    /**
     * Instance of the WindowManager.
     */
    @Mock
    WindowManager mWindowManager;

    /**
     * Instance of the Display.
     */
    @Mock
    Display mDisplay;

    /**
     * Instance of the Resources.
     */
    @Mock
    Resources mResources;

    /**
     * Instance of the IntentFilter.
     */
    @Mock
    IntentFilter mFilter;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of the Drawable.
     */
    @Mock
    Drawable mDrawable, mIndicatorDrawable;

    /**
     * Instance of the Runnable.
     */
    @Mock
    Runnable mUpdateViewRunnable;

    /**
     * Instance of ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * Instance of ShortcutCacheManager.
     */
    @Mock
    ShortcutCacheManager mShortcutCacheManager;

    /**
     * Instance of the ComfortShortCutUpdateViewReceiver.
     */
    @Mock
    ComfortShortCutUpdateViewReceiver mShortCutUpdateReceiver;

    /**
     * Instance of the RemoteViews.
     */
    @Mock
    RemoteViews mRemoteViews;

    /**
     * Instance of the Context.
     */
    int[] mAppWidgetIds;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mComfortShortcutOptions = new ArrayList<>();
        mComfortShortcutListItems = new ArrayList<>();
        when(mContext.getApplicationContext()).thenReturn(mContext);
        when(mContext.getSystemService(Context.WINDOW_SERVICE)).thenReturn(mWindowManager);
        when(mWindowManager.getDefaultDisplay()).thenReturn(mDisplay);
        when(mContext.getResources()).thenReturn(mResources);
        mAppWidgetIds = new int[]{ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT
        };
        when(mAppWidgetManager.getAppWidgetOptions(mAppWidgetIds[0])).thenReturn(mBundle);
        mComfortShortcutListItems.add(mComfortShortcutListItem);
        when(mRemoteViews.getLayoutId()).thenReturn(2131427520);
        Whitebox.setInternalState(mComfortShortCutProvider, "mLoggerInstance", mLoggerInstance);
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mComfortShortCutProvider);
    }

    /**
     * @brief test case to run onReceive method.
     */
    @Test
    public void test_onReceive()  {
        when(mIntent.getAction()).thenReturn(Constants.ACTION_WIDGET_CLICKED);
        mComfortShortCutProvider.onReceive(mContext, mIntent);
    }
    /**
     * @brief test case to run onAppWidgetOptionsChanged method.
     */
    @Test
    public void test_onAppWidgetOptionsChanged() {
        when(mBundle.getBoolean(Constants.EXTRA_SHORTCUT_EXTERNAL_UPDATE)).thenReturn(false);
        mComfortShortCutProvider.onAppWidgetOptionsChanged(mContext, mAppWidgetManager, mAppWidgetIds[0], mBundle);
    }

    /**
     * @brief test case to run handleComfortShortCutClick method.
     */
    @Test
    public void test_handleComfortShortCutClick() {
        mComfortShortCutProvider.handleComfortShortCutClick(mContext, mAppWidgetIds[0], 1);
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_updateShortcutViews() {
        mComfortShortCutProvider.updateShortcutViews(mContext, mAppWidgetIds, mComfortShortcutOptions);
    }

    /**
     * @brief test case to run isInEditMode method.
     */
    @Test
    public void test_isInEditMode() {
        when(mAppWidgetManager.getAppWidgetOptions(mAppWidgetIds[0])).thenReturn(mBundle);
        mComfortShortCutProvider.isInEditMode(mAppWidgetIds[0], mAppWidgetManager);
    }

    /**
     * @brief test case to run filterValidShortcuts method.
     */
    @Test
    public void test_filterValidShortcuts() {
        mComfortShortCutProvider.filterValidShortcuts(mContext, mComfortShortcutListItems);
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getShortcutWidgetSize()  {
        when(mAppWidgetManager.getAppWidgetOptions(1)).thenReturn(mBundle);
        mComfortShortCutProvider.getShortcutWidgetSize(mContext, 1);
    }

    /**
     * @brief test case to run getComfortShortcutItems method.
     */
    @Test
    public void test_getComfortShortcutItems() {
        mComfortShortCutProvider.getComfortShortcutItems(mContext);
    }

    /**
     * @brief test case to run executeShortcutUpdateViews method.
     */
    @Test
    public void test_executeShortcutUpdateViews() {
        Whitebox.setInternalState(mComfortShortCutProvider, "mUpdateViewRunnable", mUpdateViewRunnable);
        mComfortShortCutProvider.executeShortcutUpdateViews(mContext, mAppWidgetIds);
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_executeShortcutUpdateViews_null() {
        Whitebox.setInternalState(mComfortShortCutProvider, "mUpdateViewRunnable", (Object[]) null);
        mComfortShortCutProvider.executeShortcutUpdateViews(mContext, mAppWidgetIds);
    }

    /**
     * @brief test case to run cancelWaitingForList method.
     */
    @Test
    public void test_cancelWaitingForList() {
        mComfortShortCutProvider.cancelWaitingForList();
    }

    /**
     * @brief test case to run startWaitingForList method.
     */
    @Test
    public void test_startWaitingForList() throws Exception {
        Whitebox.setInternalState(mComfortShortCutProvider, "mIsWaitingForList", false);
        Whitebox.invokeMethod(mComfortShortCutProvider, "startWaitingForList");
    }

    /**
     * @brief test case to run sendRequestListBroadcast method.
     */
    @Test
    public void test_sendRequestListBroadcast() throws Exception {
        Whitebox.setInternalState(mComfortShortCutProvider, "mIsWaitingForList", false);
        Whitebox.invokeMethod(mComfortShortCutProvider, "sendRequestListBroadcast", mContext, mAppWidgetIds);
    }

    /**
     * @brief test case to run isTenPointOneLSmallWidget method.
     */
    @Test
    public void test_isTenPointOneLSmallWidget() throws Exception {
        when(mScreenConfig.getCurrentScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        Whitebox.invokeMethod(mComfortShortCutProvider, "isTenPointOneLSmallWidget", "H50_W50");
    }

    /**
     * @brief test case to run registerComfortShortcutReceiver method.
     */
    @Test
    public void test_registerComfortShortcutReceiver() throws Exception {
        Whitebox.setInternalState(mComfortShortCutProvider, "mShortCutUpdateReceiver", mShortCutUpdateReceiver);
        Whitebox.invokeMethod(mComfortShortCutProvider, "registerComfortShortcutReceiver", mContext);
    }

    /**
     * @brief test case to run registerComfortShortcutReceiver method.
     */
    @Test
    public void test_registerComfortShortcutReceiver_null() throws Exception {
        Whitebox.setInternalState(mComfortShortCutProvider, "mShortCutUpdateReceiver", (Object[]) null);
        Whitebox.invokeMethod(mComfortShortCutProvider, "registerComfortShortcutReceiver", mContext);
    }

    /**
     * @brief test case to run onDeleted method.
     */
    @Test
    public void test_onDeleted() {
        int[] appWidgetIds = new int[0];
        mComfortShortCutProvider.onDeleted(mContext, appWidgetIds);
    }

    /**
     * @brief test case to run getRemoteView method.
     */
    @Test
    public void test_getRemoteView() throws Exception {
        when(mScreenConfig.getDriverSide()).thenReturn(ComfortSeatInterfaceConstants.SeatZone.LEFT);
        Whitebox.invokeMethod(mComfortShortCutProvider, "getRemoteView",mContext, mAppWidgetIds[0], false, "H50_W50");
    }
}