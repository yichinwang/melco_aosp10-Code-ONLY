/**
 * @file        MediaMainActivity.java
 * @brief       MediaMainActivity class act as the base activity of media fragments
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.common.utilities.IDispatchTouchEventListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar.MediaStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.HorizontalDotedProgressBar;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Implementation for MediaMainActivity class.
 *          MediaMainActivity is the entry point to the application which extends AppCompatActivity.
 *          MediaMainActivity is responsible for initial loading different fragments based on
 *          conditions.
 */
public class MediaMainActivity extends FragmentActivity {


    /**
     * instance of Intent variable.
     */
    private static Intent sIntent = null;

    /**
     * instance of explicit tab index.
     */
    private static int sTabIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * instance of explicit source type.
     */
    private static int sExplicitSource = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * instance of sxm index.
     */
    private static int sSxmIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Boolean for source switch intent status
     */
    private static boolean sIsSourceSwitchIntentReceived = MediaConstants.CONST_FALSE;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant for background change delay
     */
    private static final long BKGRND_CHNGE_DELAY = 10;

    /**
     * Boolean for media click
     */
    private boolean mIsMediaVisible;

    /**
     * Variable to store Vehicle setting transition.
     */
    private boolean mActivityStartFromVehicleSetting = false;

    /**
     * ImageView to show album art of current playing music
     */
    private ImageView mImageViewAlbumArt;

    /**
     * View to show album art image background.
     */
    private View mAlbumArtBackground;

    /**
     * Instance of constraint Layout container.
     */
    private ConstraintLayout mMediaActivityContainer;

    /**
     * Instance of linear layout
     */
    private LinearLayout mMediaActivityLinearLayout;

    /**
     * Instance of progress bar linear layout container
     */
    private ConstraintLayout mProgressBarConstraintContainer;

    /**
     * Frame layout to change to change source drag and drop shadow.
     */
    private FrameLayout mLayoutSourceDragBackground;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep last received cover art
     */
    private Bitmap mCoverArtBmp = null;

    /**
     * Handler object for cover art display
     */
    private Handler mCoverArtHandler = new Handler();

    /**
     * Handler object for onResume.
     */
    private Handler mOnResumeHandler = new Handler();

    /**
     * Runnable object to define the cover art handler action
     */
    private Runnable mCoverArtAction = MediaMainActivity.this::loadBackground;

    /**
     * Variable to keep last received sxm cover art.
     */
    private Bitmap mSxmCoverArtBmp = null;

    /**
     * Class providing the log writing methods which write callback function logs for Activity class.
     */
    private ActivityLog mActivityLog = new ActivityLog(LogUtility.MEDIA_HMI_FUNCTION_ID, "MediaMainActivity");

    /**
     * Variable to store radio bitmap background.
     */
    private Bitmap mRadioBackground;

    /**
     * Variable to store Media fragment.
     */
    @Nullable
    private MediaFragment mMediaFragment;

    /**
     * Variable to store the locate change receiver.
     */
    private BroadcastReceiver mLocaleObserver = null;

    /**
     * Variable to store array of dispatchTouchEvent listeners.
     */
    private List<IDispatchTouchEventListener> mListeners = new ArrayList<>();

    /**
     * Instance of timer.
     */
    private Timer mTimer;

    /**
     * Handler object.
     */
    private Handler mAddBaseHandler = new Handler();

    /**
     * Variable to store MediaStatusBarManager.
     */
    private MediaStatusBarManager mMediaStatusBarManager = MediaStatusBarManager.getInstance();

    /**
     * Variable to store ProgressBarView instance.
     */
    private View mProgressBarView;

    /**
     * @brief Android lfe cycle function.
     * @param savedInstanceState : object of Bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        TraceLog.entryLog();
        mActivityLog.logOnCreate();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media);
        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->
                insets.replaceSystemWindowInsets(0, 0, 0, 0));
        mImageViewAlbumArt = findViewById(R.id.image_view_album_art);
        mImageViewAlbumArt.setOnApplyWindowInsetsListener((v, insets) -> insets.consumeSystemWindowInsets());

        mAlbumArtBackground = findViewById(R.id.image_view_album_art_back_ground);
        mAlbumArtBackground.setOnApplyWindowInsetsListener((v, insets) -> insets.consumeSystemWindowInsets());

        mMediaActivityContainer = findViewById(R.id.constraint_layout_media_main_activity_container);
        mMediaActivityLinearLayout = findViewById(R.id.linear_layout_media_activity);
        mProgressBarConstraintContainer = findViewById(R.id.constraint_layout_media_progress_container);
        mProgressBarView = findViewById(R.id.progress_bar_loading);
        getSourceDragLayoutHandle();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        showProgressBar(MediaConstants.CONST_TRUE);
        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                "MediaMainActivity onCreate savedInstanceState");
        mMediaFragment = new MediaFragment();
        if (mMediaStatusBarManager != null) {
            mMediaStatusBarManager.initStatusBar(getApplicationContext());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity onCreate mMediaStatusBarManager");
        }
        setCustomIntent(getIntent());
        AsyncTask.execute(() -> {
            Drawable radioBg = MediaUtils.getImageResource(this,
                    hmi.common.resources.R.drawable.bg_radio);
            if (radioBg != null) {
                mRadioBackground = ((BitmapDrawable) radioBg).getBitmap();
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaMainActivity onCreate radioBg");
            }
        });
        Intent intent = getIntent();
        if (intent != null && intent.getAction() != null
                && intent.getAction().equals(MediaConstants.ACTION_SOURCE_SWITCH)) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(MediaConstants.SOURCE_SWITCH_BUNDLE_KEY)) {
                    sourceSwitch(bundle);
                    intent.removeExtra(MediaConstants.SOURCE_SWITCH_BUNDLE_KEY);
                } else if (intent.hasExtra(MediaConstants.TAB_SWITCH_BUNDLE_KEY)) {
                    switchTab();
                    intent.removeExtra(MediaConstants.TAB_SWITCH_BUNDLE_KEY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "onCreate Expected keys are not found in intent");
                }
            }
        }
        if (intent != null) {
            handleIntentForSxm(intent);
        }


        mAddBaseHandler.post(() -> {
            addBaseFragment();
            registerForLocaleChange();
        });
    }

    /**
     * @brief Function used to initialize SourceDragLayout.
     */
    private void getSourceDragLayoutHandle() {
        mLayoutSourceDragBackground = findViewById(R.id.linear_layout_source_drag_visibility);
        int color = MediaUtils.getColorResource(this,
                hmi.common.resources.R.color.color_background_primary_screen);
        mLayoutSourceDragBackground.setBackgroundColor(color);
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
        Intent customIntent = getCustomIntent();
        if (customIntent != null && customIntent.hasExtra(MediaConstants.VEHICLE_EXTRA)) {
            customIntent.removeExtra(MediaConstants.VEHICLE_EXTRA);
        }
        if (mRadioBackground != null) {
            mRadioBackground.recycle();
            mRadioBackground = null;
        }
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mActivityLog.logOnDestroy();
        mMediaFragment = null;
        mAddBaseHandler.removeCallbacksAndMessages(null);
        mProgressBarView = null;
        mLayoutSourceDragBackground = null;
        if (mLocaleObserver != null) {
            getApplicationContext().unregisterReceiver(mLocaleObserver);
            mLocaleObserver = null;
        }
        if (mCoverArtBmp != null) {
            mCoverArtBmp.recycle();
            mCoverArtBmp = null;
        }
        mProgressBarView = null;
        mLayoutSourceDragBackground = null;
    }

    /**
     * @brief Activity lifecycle for configuration change in our case language change.
     * @param newConfig : configuration for new locale change.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_ONCNFG_CHANGED);
        updateLanguageOnLocaleChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mIsMediaVisible = false;
        setVisibilityOfMediaActivityLinearLayout(View.INVISIBLE);
        if (MediaUtils.isEightPointFour(getApplicationContext())
                || MediaUtils.isTenPointOneL(getApplicationContext())) {
            handleOnPauseTimerForSecondaryPopup();
        }
        mActivityLog.logOnPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mIsMediaVisible = true;
        mActivityLog.logOnResume();
        if (!mActivityStartFromVehicleSetting) {
            setVisibilityOfMediaActivityLinearLayout(View.VISIBLE);
        } else {
            setVisibilityOfMediaActivityLinearLayout(View.GONE);
        }
        if (MediaUtils.isEightPointFour(getApplicationContext())
                || MediaUtils.isTenPointOneL(getApplicationContext())) {
            TraceLog.log(Log.INFO, TAG, "onResume mTimer");
            if (mTimer != null) {
                mTimer.cancel();
                mTimer.purge();
            }
            mOnResumeHandler.post(() -> {
                Fragment fragment =
                        getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
                if (fragment instanceof MediaFragment) {
                    mMediaFragment = (MediaFragment) fragment;
                    if (mMediaFragment.getCurrentTab() == MediaConstants.TabIndex.PLAYING) {
                        setCaretIcon(mIsMediaVisible);
                    }
                }
            });
        }
        TraceLog.exitLog();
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
     * @brief Android lfe cycle function.
     * @param outState : object of Bundle
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        TraceLog.log(Log.INFO, TAG, "onSaveInstanceState bundle size" + outState.size());
        outState.clear();
    }

    /**
     * @brief Function used to add Media Fragment to the view.
     */
    private void addBaseFragment() {
        TraceLog.entryLog();
        TraceLog.log("isFinishing " + isFinishing());
        if (!isFinishing()) {
            Fragment fragment =
                    getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
            if (fragment instanceof MediaFragment) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_ADD_BASE_FRGMNT_MEDIA_FRGMNT_INSTANCE);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_ADD_BASE_FRGMNT_NOT_MEDIA_FRGMNT_INSTANCE);
                FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                fragmentTransaction.replace(R.id.frame_layout_media_fragment,
                        mMediaFragment, MediaFragment.class.getSimpleName()).commitAllowingStateLoss();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to enable or disable the multipager tab.
     */
    public void enableOrDisableMultipagerTab(boolean tabstatus) {
        TraceLog.entryLog();
        Fragment fragment =
                getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
        if (fragment instanceof MediaFragment) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_ENABLE_DISABLE_MULTIPAGER_TAB_MEDIA_FRGMNT_INSTANCE);
            mMediaFragment = (MediaFragment) fragment;
            mMediaFragment.showHideMediaTab(tabstatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to update the album art of entire screen
     * @param albumArt of current paying media
     */
    public void updateAlbumArt(@Nullable Bitmap albumArt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "albumArt =" + albumArt);
        if (albumArt != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_UPDATE_ALBUM_ART,
                    albumArt.getByteCount());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity updateAlbumArt albumArt");
        }
        mCoverArtBmp = albumArt;
        mCoverArtHandler.removeCallbacks(mCoverArtAction);
        //Load background without delay
        loadBackground();
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to update the radio background
     * @param showBackground of radio
     */
    public void updateRadioBackground(boolean showBackground) {
        TraceLog.entryLog();
        mAlbumArtBackground.setVisibility(View.GONE);
        if (showBackground) {
            if (mRadioBackground != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_UPDATE_ALBUM_ART,
                        mRadioBackground.getByteCount());
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaMainActivity updateRadioBackground mRadioBackground");
            }
            mImageViewAlbumArt.setImageBitmap(mRadioBackground);
            mImageViewAlbumArt.setAlpha(MediaConstants.RADIO_BACKGROUND_ALPHA_ONE);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity updateRadioBackground albumArt");
            mImageViewAlbumArt.setImageBitmap(null);
            mImageViewAlbumArt.setAlpha(MediaConstants.RADIO_BACKGROUND_ALPHA);
        }
        if (mMediaStatusBarManager != null) {
            mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to update the album art of entire screen for SiriusXM.
     * @param albumArtUri : Album Art URI of current paying media.
     * @param isUpdateTheme : Whether need to update status bar theme or not.
     * @param isPageSelected : Variable to check whether tab switching takes place or not.
     */
    public void updateAlbumArtForSxm(@Nullable Uri albumArtUri, boolean isUpdateTheme, boolean isPageSelected) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_UPDATE_BACKGROUND_ENTRY);
        mCoverArtHandler.removeCallbacks(mCoverArtAction);
        new Handler().post(() -> {
            mAlbumArtBackground.setVisibility(View.GONE);
            mImageViewAlbumArt.setImageBitmap(null);
            if (albumArtUri == null) {
                if (isUpdateTheme && mMediaStatusBarManager != null) {
                    mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
                }
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaMainActivity updateAlbumArtForSxm : mCoverArtBmp");
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm: " + isPageSelected);
                if (isPageSelected) {
                    TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm");
                    updateBackground();
                } else if (SiriusxmUtils.checkUriExists(getApplicationContext(), albumArtUri)) {
                    TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm: checkUriExists true");
                    try {
                        mSxmCoverArtBmp = MediaStore.Images.Media.getBitmap(getApplicationContext()
                                .getContentResolver(), albumArtUri);
                        updateBackground();
                        TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm: else if ");
                    } catch (FileNotFoundException e) {
                        TraceLog.exceptionLog("FileNotFoundException: ", e);
                    } catch (IOException e) {
                        TraceLog.exceptionLog("IOException: ", e);
                    }
                    TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm: checkUriExists false");
                } else {
                    updateBackground();
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to update the siriusxm background.
     */
    public void updateBackground() {
        TraceLog.entryLog();
        if (mSxmCoverArtBmp != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB_MR1) {
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_UPDATE_BACKGROUND, "mSxmCoverArtBmp size:" + mSxmCoverArtBmp.getByteCount());
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_UPDATE_BACKGROUND, "mSxmCoverArtBmp size: null");
            }
            mImageViewAlbumArt.setImageBitmap(mSxmCoverArtBmp);
            mImageViewAlbumArt.setAlpha(MediaConstants.SXM_BACKGROUND_ALPHA);
            if (mMediaStatusBarManager != null) {
                TraceLog.log(Log.INFO, TAG, "updateBackground mMediaStatusBarManager :");
                mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_TRANSPARENT);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_UPDATE_BACKGROUND, "mSxmCoverArtBmp is null ");
            TraceLog.log(Log.INFO, TAG, "updateAlbumArtForSxm: mSxmCoverArtBmp is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to update the album art of entire screen
     * @param albumArt of current paying media
     */
    public void updateAlbumArtWithDelay(@Nullable Bitmap albumArt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "albumArt =" + albumArt);
        if (albumArt != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_UPDATE_ALBUM_ART_WITH_DELAY,
                    albumArt.getByteCount());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity updateAlbumArtWithDelay albumArt");
        }
        mCoverArtBmp = albumArt;
        mCoverArtHandler.removeCallbacks(mCoverArtAction);
        mCoverArtHandler.postDelayed(mCoverArtAction, BKGRND_CHNGE_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to update the album art of entire screen
     * @param albumArt of current paying media
     * @param isFromLoadAlbumArt : is requested from default album-art.
     */
    public void updateAlbumArtWithDelayForMedia(@Nullable Bitmap albumArt,
                                                boolean isFromLoadAlbumArt) {
        TraceLog.entryLog();
        // If the call is requested from album-art method it should be blocked.
        if (isFromLoadAlbumArt && albumArt == null) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity updateAlbumArtWithDelayForMedia isFromLoadAlbumArt");
        } else {
            updateAlbumArtWithDelay(albumArt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to clear the album art of entire screen
     */
    public void clearAlbumArtWithDelay() {
        TraceLog.entryLog();
        mAlbumArtBackground.setVisibility(View.GONE);
        mImageViewAlbumArt.setImageBitmap(null);
        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                "MediaMainActivity clearAlbumArtWithDelay");
        if (mMediaStatusBarManager != null) {
            mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function called to load the media background
     */
    private void loadBackground() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_UPDATE_BACKGROUND_ENTRY);
        if (mCoverArtBmp == null || mCoverArtBmp.isRecycled() || !mIsMediaVisible) {
            mAlbumArtBackground.setVisibility(View.GONE);
            mImageViewAlbumArt.setImageBitmap(null);
            if (mMediaStatusBarManager != null) {
                mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
            }
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity loadBackground : mCoverArtBmp null");
        } else {
            mAlbumArtBackground.setVisibility(View.VISIBLE);
            mImageViewAlbumArt.setImageBitmap(mCoverArtBmp);
            mImageViewAlbumArt.setAlpha(MediaConstants.RADIO_BACKGROUND_ALPHA);
            if (mMediaStatusBarManager != null) {
                mLogUtility.info(SiriusxmHmiLogIds.MEDIA_UPDATE_BACKGROUND);
                mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_TRANSPARENT);
            }
            mImageViewAlbumArt.setAlpha(MediaConstants.RADIO_BACKGROUND_ALPHA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to change the background of activity for source item drag events.
     * @param show : boolean too show or hide the view.
     */
    public void showDragBackground(boolean show) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.DRAG_BACKGROUND_UPDATE_ENTRY);
        if (mLayoutSourceDragBackground == null) {
            getSourceDragLayoutHandle();
        }
        if (show) {
            mLayoutSourceDragBackground.setVisibility(View.VISIBLE);
            if (mMediaStatusBarManager != null) {
                mLogUtility.info(SiriusxmHmiLogIds.DRAG_BACKGROUND_UPDATE);
                mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_TRANSPARENT);
            }

        } else {
            mLayoutSourceDragBackground.setVisibility(View.GONE);
            if (mMediaStatusBarManager != null) {
                mMediaStatusBarManager.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide progress bar.
     * @param isVisible : flag to show or hide.
     */
    public void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_SHOW_PROGRESS_BAR_VISIBILITY, isVisible);
        boolean isSourcePopupSupported = MediaUtils.isEightPointFour(getApplicationContext())
                || MediaUtils.isTenPointOneL(getApplicationContext());
        if (isVisible) {
            mMediaActivityContainer.setVisibility(View.GONE);
            mProgressBarConstraintContainer.setVisibility(View.VISIBLE);
            if (mProgressBarView instanceof HorizontalDotedProgressBar) {
                ((HorizontalDotedProgressBar) mProgressBarView).startAnimation();
            }
            //CACAQ-9832 : Handle caret icon display progressbar showing.
            if (isSourcePopupSupported) {
                MediaMenuBarSupportManager.getInstance(getApplicationContext())
                        .setCaretIconState(MenuBarSupport.CARET_NONE);
            }
        } else {
            mMediaActivityContainer.setVisibility(View.VISIBLE);
            mProgressBarConstraintContainer.setVisibility(View.GONE);
            if (mProgressBarView instanceof HorizontalDotedProgressBar) {
                ((HorizontalDotedProgressBar) mProgressBarView).stopAnimation();
            }
            //CACAQ-9832 : Handle caret icon display progressbar showing.
            if (isSourcePopupSupported && mIsMediaVisible) {
                MediaMenuBarSupportManager.getInstance(getApplicationContext())
                        .setCaretIconState(MenuBarSupport.CARET_UP);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to receive the get sIntent.
     * @return Intent : Current intent received on broadcast receiver.
     */
    public static Intent getCustomIntent() {
        return sIntent;
    }

    /**
     * @brief Method used to receive the set sIntent.
     * @param intent : Current intent received on broadcast receiver.
     */
    public static void setCustomIntent(Intent intent) {
        TraceLog.log(Log.INFO, TAG, "setCustomIntent() called with: intent = [" + intent + "]");
        sIntent = intent;
    }

    /**
     * @brief Method used to get received source info.
     * @return int : Source type.
     */
    public static int getExplicitSource() {
        return sExplicitSource;
    }

    /**
     * @brief Method used to set received source info.
     * @param sourceType : Source type.
     */
    public static void setExplicitSource(int sourceType) {
        sExplicitSource = sourceType;
    }

    /**
     * @brief Method used to get received tab index.
     * @return int : Intent to switch tab.
     */
    public static int getExplicitTabIndex() {
        return sTabIndex;
    }

    /**
     * @brief Method used to set received tab index.
     * @param index : Tab index.
     */
    public static void setExplicitTabIndex(int index) {
        sTabIndex = index;
    }

    /**
     * @brief Method used to get received sourceSwitchIntent.
     * @return boolean : sourceSwitchIntent status.
     */
    public static boolean getSourceSwitchIntentReceived() {
        return sIsSourceSwitchIntentReceived;
    }

    /**
     * @brief Method used to set received sourceSwitchIntent.
     * @param sourceSwitchIntentStatus : sourceSwitchIntentStatus.
     */
    public static void setSourceSwitchIntentReceived(boolean sourceSwitchIntentStatus) {
        sIsSourceSwitchIntentReceived = sourceSwitchIntentStatus;
    }


    /**
     * @brief Method used to set transition to siriusxm settings.
     * @param index : Tab index.
     */
    public static void setSxmSettingsIndex(int index) {
        sSxmIndex = index;
    }

    /**
     * @brief Method used to set transition to siriusxm settings.
     * @return index : Tab index.
     */
    public static int getSxmSettingsIndex() {
        return sSxmIndex;
    }

    /**
     * @brief Method to set the visibility of mMediaActivityRoot view
     * @param visibility : View.GONE or VISIBLE or INVISIBLE
     */
    public void setVisibilityOfMediaActivityLinearLayout(int visibility) {
        TraceLog.entryLog();
        if (visibility != View.GONE) {
            mActivityStartFromVehicleSetting = false;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_ACTIVITY_LINEAR_LAYOUT_SET_VISIBILITY, visibility);
        mMediaActivityLinearLayout.setVisibility(visibility);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle unwanted OnPause trigger.
     */
    private void handleOnPauseTimerForSecondaryPopup() {
        TraceLog.entryLog();
        if (mTimer != null) {
            mLogUtility.info(MediaHmiLogIds.MMA_TIMER_CANCEL);
            mTimer.cancel();
            mTimer.purge();
        }
        //Timer will start when onPause event triggers. If it's a quick switch
        //between modules, then setCaretIcon trigger will be ignored.
        mTimer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                setCaretIcon(mIsMediaVisible);
                mLogUtility.info(MediaHmiLogIds.MMA_TIMER_EXECUTED);
            }
        };
        mTimer.schedule(task, MediaConstants.ON_PAUSE_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Android lfe cycle function.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        TraceLog.entryLog();
        handleSourceSwitchIntent(intent);
        if (intent != null) {
            setCustomIntent(intent);
            handleIntentForSxm(intent);
            if (!mActivityStartFromVehicleSetting) {
                setVisibilityOfMediaActivityLinearLayout(View.VISIBLE);
            } else {
                setVisibilityOfMediaActivityLinearLayout(View.GONE);
            }
        } else {
            TraceLog.log(TAG, "onNewIntent intent is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity onNewIntent intent");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle intent for source switch.
     * @param intent : Intent received on broadcast receiver.
     */
    private void handleSourceSwitchIntent(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getAction() != null
                && intent.getAction().equals(MediaConstants.ACTION_SOURCE_SWITCH)) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(MediaConstants.SOURCE_SWITCH_BUNDLE_KEY)) {
                    sourceSwitch(bundle);
                    intent.removeExtra(MediaConstants.SOURCE_SWITCH_BUNDLE_KEY);
                } else if (intent.hasExtra(MediaConstants.TAB_SWITCH_BUNDLE_KEY)) {
                    switchTab();
                    intent.removeExtra(MediaConstants.TAB_SWITCH_BUNDLE_KEY);
                } else if (intent.hasExtra(MediaConstants.LOAD_SOURCE_POP_UP) && mIsMediaVisible) {
                    mMediaFragment.onMediaPressed();
                } else if (intent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE_SWTCH_PLAYING_TAB)) {
                    mMediaFragment.switchTab(MediaConstants.TabIndex.PLAYING);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Expected keys are not found in intent");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "bundle is null");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaMainActivity onNewIntent bundle");
            }
        } else if (intent != null && intent.getAction() != null
                && intent.getAction().equals(Intent.ACTION_LOCALE_CHANGED)) {
            updateLanguageOnLocaleChange();
        } else {
            if (intent != null && intent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE_SWTCH_PLAYING_TAB)) {
                mMediaFragment.switchTab(MediaConstants.TabIndex.PLAYING);
                mMediaFragment.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
            } else {
                TraceLog.log(Log.INFO, TAG, "intent is null/no switch action");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaMainActivity onNewIntent intent");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Caret Icon.
     * @param isMediaVisible : isMediaVisible.
     */
    private void setCaretIcon(boolean isMediaVisible) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "setCaretIcon mIsMediaVisible : " + isMediaVisible);
        if (isMediaVisible) {
            MediaMenuBarSupportManager.getInstance(getApplicationContext())
                    .setCaretIconState(MenuBarSupport.CARET_UP);
        } else {
            MediaMenuBarSupportManager.getInstance(getApplicationContext())
                    .setCaretIconState(MenuBarSupport.CARET_NONE);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Method to invoke source switch method in MediaFragment
     * @param bundle : bundle
     */
    private void sourceSwitch(Bundle bundle) {
        TraceLog.entryLog();
        int sourceType = bundle.getInt(MediaConstants.SOURCE_SWITCH_BUNDLE_KEY);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_APP_DRAWER, "sourceSwitch" + sourceType);
        if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            if (mMediaFragment != null) {
                mMediaFragment.switchTab(MediaConstants.TabIndex.PLAYING);
            } else {
                TraceLog.log(Log.WARN, TAG, "sourceSwitch mMediaFragment is null");
            }
        } else {
            if (sourceType == Constants.SourceType.RADIO_AM
                    || sourceType == Constants.SourceType.RADIO_FM
                    || sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2
                    || sourceType == Constants.SourceType.BTA
                    || sourceType == Constants.SourceType.SIRIUS_XM
                    || sourceType == Constants.SourceType.DAB
                    || sourceType == Constants.SourceType.AUX
                    || sourceType == Constants.SourceType.AA_PROJECTION) {
                setExplicitSource(sourceType);
                TraceLog.log(TAG, "sourceSwitch bundle has value" + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SOURCE_SWITCH_SOURCE_TYPE, sourceType);
                Fragment fragment =
                        getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
                if (fragment instanceof MediaFragment) {
                    mMediaFragment = (MediaFragment) fragment;
                    mMediaFragment.switchSource(sourceType);
                }
            } else {
                TraceLog.log(TAG, "sourceSwitch sourceType is invalid");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load settings tab
     */
    private void switchTab() {
        TraceLog.entryLog();
        setExplicitTabIndex(MediaConstants.TabIndex.SETTINGS);
        Fragment fragment =
                getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
        if (fragment instanceof MediaFragment) {
            mMediaFragment = (MediaFragment) fragment;
            mMediaFragment.loadAudioTab(MediaConstants.TabIndex.SETTINGS);
            TraceLog.log(Log.INFO, TAG, "mMediaFragment is exist");
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity switchTab mMediaFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load settings tab.
     */
    private void switchSxmSettingsTab() {
        TraceLog.entryLog();
        setSxmSettingsIndex(MediaConstants.TabIndex.SETTINGS);
        Fragment fragment =
                getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
        if (fragment instanceof MediaFragment) {
            mMediaFragment = (MediaFragment) fragment;
            mMediaFragment.loadSxmTab(MediaConstants.TabIndex.SETTINGS);
            TraceLog.log(Log.INFO, TAG, "mMediaFragment is exist");
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity switchTab mMediaFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register Locale changes.
     */
    private void registerForLocaleChange() {
        TraceLog.entryLog();
        if (mLocaleObserver == null) {
            mLocaleObserver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    TraceLog.log(TAG, "registerForLocaleChange" + intent.toString());
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LANGUAGE_CHANGE_UPDATE,
                            "registerForLocaleChange intent" + intent.toString());
                    handleSourceSwitchIntent(intent);
                    MediaLiveModelImpl.getInstance().updateStatusBarOnLocaleChange();
                }
            };
            IntentFilter intentFilter = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);
            intentFilter.addAction(MediaConstants.ACTION_SOURCE_SWITCH);
            getApplicationContext().registerReceiver(mLocaleObserver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the intent.
     * @param intent : Object of Intent.
     */
    private void handleIntentForSxm(Intent intent) {
        TraceLog.entryLog();
        Bundle bundle = intent.getBundleExtra(MediaConstants.VEHICLE_EXTRA);
        if (bundle != null) {
            mActivityStartFromVehicleSetting = true;
            switchSxmSettingsTab();
        } else {
            mActivityStartFromVehicleSetting = false;
            TraceLog.log(TAG, "Intent bundle is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaMainActivity Intent bundle");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register DispatchTouchEventListener.
     * @param listener : Instance of IDispatchTouchEventListener.
     */
    public void registerTouchDispatchListener(IDispatchTouchEventListener listener) {
        TraceLog.entryLog();
        if (listener != null && !mListeners.contains(listener)) {
            mListeners.add(listener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister DispatchTouchEventListener.
     * @param listener : Instance of IDispatchTouchEventListener.
     */
    public void unregisterTouchDispatchListener(IDispatchTouchEventListener listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mListeners.remove(listener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify touch listeners.
     * @param event : Instance of MotionEvent.
     */
    private void notifyTouchListeners(MotionEvent event) {
        TraceLog.entryLog();
        for (IDispatchTouchEventListener listener : mListeners) {
            if (listener != null) {
                listener.dispatchTouchEvent(event);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to receive touch event.
     * @param event : MotionEvent
     * @return boolean : touchEvent
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        TraceLog.entryLog();
        boolean touchEvent = super.dispatchTouchEvent(event);
        if (MediaUtils.isEightPointFour(getApplicationContext())
                || MediaUtils.isTenPointOneL(getApplicationContext())) {
            notifyTouchListeners(event);
        }
        TraceLog.exitLog();
        return touchEvent;
    }

    /**
     * @brief Method to update language.
     */
    private void updateLanguageOnLocaleChange() {
        TraceLog.entryLog();
        Fragment fragment =
                getSupportFragmentManager().findFragmentById(R.id.frame_layout_media_fragment);
        if (fragment instanceof MediaFragment) {
            mMediaFragment = (MediaFragment) fragment;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_ACT_UPDATE_LANGUAGE);
            // Updates tab title on language change.
            mMediaFragment.updateLanguage();
        } else {
            TraceLog.log(TAG, "LocaleChange fragment is null");
        }
        TraceLog.exitLog();
    }
}