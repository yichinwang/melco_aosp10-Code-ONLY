/**
 * @file        MediaShortcutActivity.java
 * @brief       This file contains Shortcut selection and it's action
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut.MediaShortcutFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaShortcutActivity class
 *          MediaShortcutActivity is the entry point to the shortcut selection and its actions
 */
public class MediaShortcutActivity extends FragmentActivity {

    /**
     * String to store trace tag
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Class providing the log writing methods which write callback function logs for Activity class.
     */
    private ActivityLog mActivityLog = new ActivityLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
            "MediaShortcutActivity");

    /**
     * Root view of shortcut activity.
     */
    private LinearLayout mMediaActivityRoot;

    /**
     * @brief Activity lifecycle action
     * @param savedInstanceState : object of bundle
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mActivityLog.logOnCreate();
        TraceLog.log(Log.INFO, TAG, "onCreate() called with: savedInstanceState = ["
                + savedInstanceState + "]");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_ACT_ON_CREATE);
        super.onCreate(savedInstanceState);
        getWidgetIdOrFinish();
        setContentView(R.layout.activity_shortcut);
        mMediaActivityRoot = findViewById(R.id.linear_layout_short_cut_activity);
        Drawable backgroundDrawable = MediaUtils.getImageResource(this, hmi.common.resources.R.drawable.app_bg);
        mMediaActivityRoot.setBackground(backgroundDrawable);
        addShortcutFragment();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onStart() {
        super.onStart();
        mActivityLog.logOnStart();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onStop() {
        super.onStop();
        mActivityLog.logOnStop();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mActivityLog.logOnDestroy();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onPause() {
        super.onPause();
        mActivityLog.logOnPause();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onResume() {
        super.onResume();
        mActivityLog.logOnResume();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onRestart() {
        super.onRestart();
        mActivityLog.logOnRestart();
    }

    /**
     * @brief Method to add MediaShortcutFragment
     */
    private void addShortcutFragment() {
        TraceLog.entryLog();
        Fragment mediaShortcutFragment = new MediaShortcutFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_media_shortcut_fragment, mediaShortcutFragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to finish activity if widget id is invalid.
     */
    private void getWidgetIdOrFinish() {
        // Find the widget id from the intent. The id is set by the launcher.
        Intent intent = getIntent();
        int appwidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (intent != null && intent.getExtras() != null) {
            Bundle extras = intent.getExtras();
            appwidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_ACTIVITY_SHORTCUT_ID_RECEIVED, appwidgetId);
        }
        // If this activity was started with an intent without an app widget ID, finish with an error.
        if (appwidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_SHORTCUT_ACTIVITY_INVALID_SHORTCUT_ID_RECEIVED);
            setResult(RESULT_CANCELED);
            finish();
        }
    }
}
