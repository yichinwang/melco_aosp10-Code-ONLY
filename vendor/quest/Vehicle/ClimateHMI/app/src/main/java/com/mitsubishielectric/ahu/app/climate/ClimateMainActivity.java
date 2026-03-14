/**
 * @file ClimateMainActivity.java
 * @brief Main activity class of Climate HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.view.ClimateMainFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Locale;


/**
 * @brief Main activity class of Climate HMI.
 */
public class ClimateMainActivity extends BaseActivity implements ITouchToneListener {

    /**
     * Instance of the ClimateMainFragment.
     */
    private ClimateMainFragment mClimateFragment;

    /**
     *Instance of IRootUpdater array list.
     */
    private ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    private LinearLayout mLinearArabicLayout;

    /**
     * Variable to store Audio manager object
     */
    private AudioManager mAudioManager;


    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyThemeRunnable implements Runnable {

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            if (mLogUtility != null) {
                mLogUtility.warn(Constants.LOG_CURRENT_SELECTED_SCREEN, "Config change");
            }
            ClimateMainActivity.this.onThemeChanged();
        }
    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(this, view);
    }

    /**
     * @brief Invokes when activity is created.
     *
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_climate_main);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mLinearArabicLayout = findViewById(R.id.root_view);
        mLogUtility.info(Constants.LOG_CLIMATE_MAIN_ACTIVITY_CREATED);
        initScreenResolution();
        String index = extractTabIndex(getIntent());
        addBaseFragment(index);
        StatusBarSupport.init(getApplicationContext());
        StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        if (mStatusBarSupport != null) {
            mStatusBarSupport.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
        }
        initArabicView();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Climate Base Fragment to the view.
     * @param tabIndex Current selected tab index.
     */
    private void addBaseFragment(String tabIndex) {
        TraceLog.entryLog();
        mClimateFragment = ClimateMainFragment.getInstance(tabIndex);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.fragment, mClimateFragment).commit();
        TraceLog.exitLog();
    }

    private void initArabicView() {
        if (ScreenConfig.getInstance().getCurrentScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH
                || ScreenConfig.getInstance().getCurrentScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            if (mLinearArabicLayout != null) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(R.dimen.empty_width,
                        LinearLayout.LayoutParams.MATCH_PARENT);
                mLinearArabicLayout.setOrientation(LinearLayout.VERTICAL);
                params.weight = 1;
                TraceLog.log(Log.INFO, Constants.TAG, "Selectedlang" + Locale.getDefault().getLanguage());
                mLogUtility.warn(Constants.LOG_CLIMATE_HMI_SELECTED_LANGUAGE,
                        "Selectedlang" + Locale.getDefault().getLanguage());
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

    /**
     * @breif Method will get called on any changes in intent on already launched activity.
     * @param intent Current intent index.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (mClimateFragment != null) {
            mClimateFragment.updateNewIntentPage(extractTabIndex(intent));
        }
    }

    /**
     * @brief Method to used to onResume the activity.
     */
    @Override
    protected void onResume() {
        super.onResume();
    }

    /**
     * @brief Method to used to destroy the activity.
     */
    @Override
    protected void onDestroy() {
        mLogUtility.info(Constants.LOG_CLIMATE_MAIN_ACTIVITY_DESTROYED);
        super.onDestroy();
        unRegisterOverlayChangesReceiver();
    }

    /**
     * @brief Method to handel activity bundle extra value.
     */
    private String extractTabIndex(Intent intent) {
        String indexData = null;
        if (intent != null) {
            indexData = String.valueOf(intent.getIntExtra(Constants.EXTRA_CLIMATE_TAB_INDEX, 0));
            intent.removeExtra(Constants.EXTRA_CLIMATE_TAB_INDEX);
        }

        TraceLog.log(Log.DEBUG, Constants.TAG, "Current Screen id :" + indexData);
        mLogUtility.debug(Constants.LOG_CURRENT_SELECTED_SCREEN,
                "Current Screen id :" + indexData);

        return indexData;
    }

    /**
     * @brief Get and store  screen resolution of the device.
     */
    private void initScreenResolution() {
        /*
         * Updating the screen size.*/
        int screenSize = ScreenResolution.getInstance(getApplicationContext()).getScreenSize();
        ScreenConfig.getInstance().setScreenSize(screenSize);
        TraceLog.log(Log.DEBUG, Constants.TAG, "Current Screen size :" + screenSize);
        mLogUtility.debug(Constants.LOG_CURRENT_SCREEN_RESOLUTION,
                "Current Screen size :" + screenSize);
    }

    /**
     * @brief Method to set RootUpdater for updating views.
     * @param rootUpdater : instance of IRootUpdater.
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {
        mCallbackList.add(rootUpdater);
    }

    /**
     * @brief Method to register OverlayChangesReceiver.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.log(TAG, "on Receive overlay changes");
        NotifyThemeRunnable configurationRunnable = new NotifyThemeRunnable();
        mHandler.post(configurationRunnable);
        initArabicView();
    }

    /**
     * @brief Method to unregister OverlayChangesReceiver.
     */
    private void unRegisterOverlayChangesReceiver() {
        mCallbackList.clear();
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
            for (int i = Constants.DEFAULT_INDEX_VALUE; i < mCallbackList.size(); i++) {
                if (mCallbackList.get(i) != null) {
                    mCallbackList.get(i).onRootViewUpdate();
                }
            }
        } else {
            TraceLog.log(Constants.TAG, " Empty Callbacks");
        }
    }
}
