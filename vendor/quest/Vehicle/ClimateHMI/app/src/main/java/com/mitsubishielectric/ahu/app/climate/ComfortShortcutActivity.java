/**
 * @file       ComfortShortcutActivity.java
 * @brief      Main activity class of Comfort Shortcut HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Locale;

/**
 * @brief Main activity class of Comfort HMI.
 */
public class ComfortShortcutActivity  extends FragmentActivity {

    /**
     * Instance of the ComfortShortcutFragment.
     */
    private ComfortShortcutFragment mComfortShortcutFragment;

    /**
     *Instance of IRootUpdater array list.
     */
    private ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();

    /**
     * Instance of BroadcastReceiver
     */
    private BroadcastReceiver mThemeChangeReceiver;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of LinearLayout.
     */
    private LinearLayout mLinearArabicLayout;

    /**
     * Variable to store the shortCutId
     */
    private int mShortcutId;

    /**
     * Variable to store the current ui mode
     */
    private int mCurrentUiMode;

    /**
     * @param hasFocus : Whether the window now has focus.
     * @brief This function is called when the window focus is changed
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        TraceLog.log(Log.INFO, Constants.TAG, "Has focus =" + hasFocus);
        if (hasFocus) {
            if (ScreenConfig.getInstance().getCurrentScreenSize()
                    != CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                setFullScreen();
            }
        } else {
            TraceLog.log(Constants.TAG, " hasFocus " + hasFocus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when the window set to full screen
     */
    public void setFullScreen() {
        getWindow().clearFlags(View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

    }

    /**
     * @brief Invokes when activity is created.
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        setContentView(R.layout.activity_comfort_shortcut);
        mCurrentUiMode = getResources().getConfiguration().uiMode;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mLinearArabicLayout = findViewById(R.id.root_view);
        initScreenResolution();
        mShortcutId = getWidgetIdOrFinish();
        if (mShortcutId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            mLogUtility.info(Constants.LOG_COMFORT_INVALID_SHORTCUT_WIDGET_ID,
                    "Shortcut widget id is invalid:");
            finish();
        } else {
            addBaseFragment();
            initArabicView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Climate Base Fragment to the view.
     */
    private void addBaseFragment() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_SHORTCUT_FRAGMENT, mShortcutId);
        mComfortShortcutFragment = new ComfortShortcutFragment();
        mComfortShortcutFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.fragment_comfort_shortcut, mComfortShortcutFragment).commit();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to used to destroy the activity.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        TraceLog.exitLog();

    }

    @Override
    protected void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    @Override
    protected void onPause() {
        TraceLog.entryLog();
        super.onPause();
        TraceLog.exitLog();
    }

    @Override
    protected void onStop() {
        TraceLog.entryLog();
        super.onStop();
        TraceLog.exitLog();
    }

    @Override
    protected void onStart() {
        TraceLog.entryLog();
        super.onStart();
        TraceLog.exitLog();
    }

    /**
     * @brief Activity lifecycle for configuration change in case theme change.
     * @param newConfig : configuration for new locale change.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        mLogUtility.info(Constants.LOG_COMFORT_ONCONFIGURATION_CHANGED,
                "onConfigurationChanged NewConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);
        int newUiMode = newConfig.uiMode;
        if (newUiMode != mCurrentUiMode) {
            mCurrentUiMode = newUiMode;
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    /**
     * @brief Get and store  screen resolution of the device.
     */
    private void initScreenResolution() {
        TraceLog.entryLog();
        /*
         * Updating the screen size.*/
        int screenSize = ScreenResolution.getInstance(getApplicationContext()).getScreenSize();
        ScreenConfig.getInstance().setScreenSize(screenSize);
        TraceLog.log(Log.DEBUG, Constants.TAG, "Current Screen size :" + screenSize);
        mLogUtility.debug(Constants.LOG_CURRENT_SCREEN_RESOLUTION,
                "Current Screen size :" + screenSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register OverlayChangesReceiver.
     */
    private void registerOverlayChangesReceiver() {
        TraceLog.entryLog();
        mThemeChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                TraceLog.log(TAG, "on Receive overlay changes");
                onThemeChanged();
            }
        };
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister OverlayChangesReceiver.
     */
    private void unRegisterOverlayChangesReceiver() {
        mCallbackList.clear();
        getApplicationContext().unregisterReceiver(mThemeChangeReceiver);
    }

    /**
     * @brief Method to notify when Theme is changed.
     */
    public void onThemeChanged() {
        startRootUpdate();
    }

    /**
     * @brief Method to start updating rootView.
     */
    private void startRootUpdate() {
        TraceLog.log(TAG, "update root views");
        if (!mCallbackList.isEmpty()) {
            for (int i = 0; i < mCallbackList.size(); i++) {
                mCallbackList.get(i).onRootViewUpdate();
            }
        } else {
            TraceLog.log(Constants.TAG, " Empty Callbacks");
        }
    }

    /**
     * @brief Method to to get the widget Id
     * @return Returns shortcut id.
     */
    private int getWidgetIdOrFinish() {
        TraceLog.entryLog();
        int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        TraceLog.log(Log.INFO, Constants.TAG, "getWidgetIdOrFinish Intent: " + intent);
        if (extras != null) {
            shortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            TraceLog.log(Constants.TAG, " Comfort widget Id" + shortcutId);
            mLogUtility.info(Constants.LOG_COMFORT_SHORTCUT_WIDGET_ID, "Shortcut widget id:" + shortcutId);
        } else {
            mLogUtility.info(Constants.LOG_COMFORT_SHORTCUT_WIDGET_ID, "Shortcut widget id is null, intent is null");
        }
        TraceLog.exitLog();
        return shortcutId;
    }

    private void initArabicView() {
        if (ScreenConfig.getInstance().getCurrentScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH
                || ScreenConfig.getInstance().getCurrentScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            if (mLinearArabicLayout != null) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT);
                mLinearArabicLayout.setOrientation(LinearLayout.VERTICAL);
                TraceLog.log(Log.WARN, Constants.TAG, "Selectedlang" + Locale.getDefault().getLanguage());
                int marginStartVal = getResources().getInteger(R.integer.climate_main_screen_left);
                int marginEndVal = getResources().getInteger(R.integer.climate_main_screen_right);
                int marginTopVal = getResources().getInteger(R.integer.climate_main_screen_top);
                int marginBottomVal = getResources().getInteger(R.integer.climate_main_screen_right);
                if (Locale.getDefault().getLanguage().equals(Constants.CLIMATE_ARABIC_LANGUAGE)) {
                    params.setMargins(marginEndVal, marginTopVal, marginStartVal, marginBottomVal);
                } else {
                    params.setMargins(marginStartVal, marginTopVal, marginEndVal, marginBottomVal);
                }
                mLinearArabicLayout.setLayoutParams(params);
            }
        }
    }
}
