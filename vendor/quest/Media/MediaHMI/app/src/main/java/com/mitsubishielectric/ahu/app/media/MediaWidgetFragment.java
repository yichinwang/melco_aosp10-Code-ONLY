/**
 * @file        MediaWidgetFragment.java
 * @brief       This file contains the media widget base fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.WidgetPage.PAGE_NOWPLAY;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.WidgetPage.PAGE_SOURCE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets.MediaWidgetSourceSelectionFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   Implementation for MediaWidgetFragment class.
 *          MediaWidgetFragment contains the base implementations required for MediaFragment class.
 */
public class MediaWidgetFragment extends MeaaFragment implements IMediaView {

    /**
     * Array lists and init time.
     */
    private static double sLastWidgetInitTime = 0;
    /**
     * Constant string to keep TAG
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to check whether Media is initialized or not.
     */
    private static boolean sIsMediaInitialized = false;

    /**
     * Variable to check whether Media is initialized or not.
     */
    private static int sLastFragment = Constants.INVALID_VALUE;

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_LOADING_MINIMUM_DELAY = 2000;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * TextView to show loading text
     */
    private TextView mLoadingText;

    /**
     * Relative layout to hold header.
     */
    private RelativeLayout mWidegetHeader;

    /**
     * Variable to keep the object of OnLayoutChangeListener.
     */
    private View.OnLayoutChangeListener mLayoutChangeListener;

    /**
     * Variable to store the object of View
     */
    private View mView;

    /**
     * Variable to store width of view.
     */
    private int mWidth;

    /**
     * Variable to store height of view.
     */
    private int mHeight;

    /**
     * ImageView to switch between source and widget now play screen
     */
    private int mActivePage;
    /**
     * LinearLayout container for various media sources
     */
    private LinearLayout mLinearLayoutContainer;

    /**
     * RelativeLayout to hold relative layout object
     */
    private RelativeLayout mRelativeLayoutRoot;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store the user visibility of the fragment.
     */
    private boolean mIsVisibleToUser = false;

    /**
     * Variable to store the system time.
     */
    private long mSystemTime;


    /**
     * Runnable to update status bar visibility.
     */
    private Runnable mStatusBarVisibilityRunnable = () -> {
        TraceLog.log(TAG, "mIsVisibleToUser: " + mIsVisibleToUser);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_UPDT_STATUS_VSBL,
                "mIsVisibleToUser: " + mIsVisibleToUser + "mActivePage" + mActivePage);
        if (mIsVisibleToUser) {
            int currentFragment;
            if (mActivePage == PAGE_SOURCE) {
                currentFragment = MediaConstants.FragmentsTag.WIDGET_SOURCE_FRAGMENT;
            } else {
                currentFragment = MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT;
            }
            sendBroadcastToHmiApplication(currentFragment);
        } else  {
            sendBroadcastToHmiApplication(MediaConstants.FragmentsTag.DEFAULT_FRAGMENT);
        }
    };

    /**
     * Handler to update status bar visibility.
     */
    private Handler mStatusBarVisibilityHandler = new Handler();

    /**
     * Variable to store media initialize time out runnable.
     */
    private Handler mMediaInitTimeoutHandler = new Handler();

    /**
     * Variable to store media timeout action.
     */
    private Runnable mMediaInitTimeoutAction = () -> {
        TraceLog.entryLog();
        if (!sIsMediaInitialized) {
            TraceLog.log(TAG, "Not initialized hmi");
            mMediaPresenter.initialize(getApplicationContext(), MediaConstants.ApplicationType.MEDIA_WIDGET);
            mMediaInitTimeoutHandler.postDelayed(this.mMediaInitTimeoutAction,
                    MediaConstants.MEDIA_INITIALIZE_TIME_OUT_DELAY);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_WIDGET_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_INVOKED);
        } else {
            TraceLog.log(TAG, "HMI already initialized");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_WIDGET_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_COMPLETED);
        }
        TraceLog.exitLog();
    };

    /**
     * @brief MediaBaseFragment constructor
     */
    public MediaWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = new MediaPresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaWidgetFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        super.setUserVisibleHint(false);
        mFragmentLog.logOnCreate();
        mMediaPresenter.start();
        TraceLog.exitLog();
    }

    /**
     * @brief onCreateView
     * @param layoutInflater : layoutInflater
     * @param viewGroup : viewGroup
     * @return View  : view object.
     */
    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        final double currentTimeMillis = System.currentTimeMillis();
        if (Math.abs(currentTimeMillis - sLastWidgetInitTime) > WIDGET_LOADING_MINIMUM_DELAY) {
            sLastWidgetInitTime = currentTimeMillis;
            super.setUserVisibleHint(true);
        }
        // Inflate the layout for this fragment
        View view = layoutInflater.inflate(R.layout.fragment_widget, viewGroup,
                false);
        mRelativeLayoutRoot = view.findViewById(R.id.relative_layout_media_widget_container);
        mLinearLayoutContainer = view.findViewById(R.id.linear_layout_media_widget_container);
        mLoadingText = view.findViewById(R.id.loading_text_media_widget);
        mWidegetHeader = view.findViewById(R.id.layout_media_widget_header);
        reloadParentResources();
        mView = view;
        setAllViewsInitialized(true);
        //For getting the width and height of parent view.
        mLayoutChangeListener = (View v, int left, int top, int right, int bottom, int oldLeft, int oldTop,
                                 int oldRight, int oldBottom) -> {
            int height = bottom - top;
            int width = right - left;
            TraceLog.log(Log.INFO, TAG, "width = [" + width + "], height = [" + height + "]");
            if (height > 0 && width > 0) {
                boolean widthChanged = (right - left) != (oldRight - oldLeft);
                boolean heightChanged = (bottom - top) != (oldBottom - oldTop);
                if (widthChanged || heightChanged) {
                    mWidth = width;
                    mHeight = height;
                    TraceLog.log(Log.INFO, TAG, "mWidth = [" + mWidth + "], mHeight = [" + mHeight + "]");
                    if (sIsMediaInitialized) {
                        showProgressBar(true);
                        reloadParentResources();
                        onMediaInitialize(true);
                    }
                }
            }
        };
        mView.addOnLayoutChangeListener(mLayoutChangeListener);
        if (!sIsMediaInitialized) {
            mMediaPresenter.initialize(getApplicationContext(), MediaConstants.ApplicationType.MEDIA_WIDGET);
            mMediaInitTimeoutHandler.postDelayed(mMediaInitTimeoutAction,
                    MediaConstants.MEDIA_INITIALIZE_TIME_OUT_DELAY);
        } else {
            onMediaInitialize(true);
        }
        updateProjectionDevices();
        showProgressBar(true);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment lifecycle method onStart
     */
    @Override
    public void onStart() {
        super.onStart();
    }

    /**
     * @brief Fragment lifecycle method onPause
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mSystemTime = System.currentTimeMillis();
        TraceLog.log(TAG, "mSystemTime : " + mSystemTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onStop
     */
    @Override
    public void onStop() {
        super.onStop();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroyView
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mView.removeOnLayoutChangeListener(mLayoutChangeListener);
        mMediaInitTimeoutHandler.removeCallbacks(mMediaInitTimeoutAction);
        mStatusBarVisibilityHandler.removeCallbacks(mStatusBarVisibilityRunnable);

        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        setAllViewsInitialized(false);
        long currentTime = System.currentTimeMillis();
        long systemTimeDifference = (currentTime - mSystemTime);
        TraceLog.log(TAG, "getUserVisibleHint : " + getUserVisibleHint()
                + " isResumed() " + isResumed() + " mSystemTime : " + mSystemTime
                + " currentTime : " + currentTime + " Time Difference : " + systemTimeDifference);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_ON_DESTROY, "getUserVisibleHint : "
                + getUserVisibleHint() + " Time Difference : " + systemTimeDifference);
        if (getUserVisibleHint() && systemTimeDifference < MediaConstants.WIDGET_SYSTEM_TIME_DELAY) {
            sendBroadcastToHmiApplication(MediaConstants.FragmentsTag.WIDGET_SOURCE_FRAGMENT);
        }
        mFragmentLog.logOnDestroy();
        mMediaPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when FullScreen Icon is clicked from widget.
     */
    @Override
    public void onFullScreenMode() {
        super.onFullScreenMode();
        startMediaMainActivity();
    }

    /**
     * @brief This method is called when fragment is visible to user.
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        TraceLog.entryLog();
        TraceLog.log(TAG, "setUserVisibleHint: " + isVisibleToUser);
        mIsVisibleToUser = isVisibleToUser;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_VISIBLE_TO_USER, mIsVisibleToUser);
        updateStatusBarVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief This method give the status of widget to support Full Screen
     * @return boolean :
     */
    @Override
    public boolean isFullScreenSupported() {
        return true;
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mIsVisibleToUser = getUserVisibleHint();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_VISIBLE_TO_USER_ONRESUME, mIsVisibleToUser);
        reloadWidgetFragment();
        if (mIsVisibleToUser) {
            updateStatusBarVisibility();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch page between media now play and source selection fragment
     * @param pageId : Page id
     */
    public void switchPage(int pageId) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            mActivePage = pageId;
            int currentFragment = MediaConstants.CONST_ZERO;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_SWITCH_PAGE_ID, pageId);
            if (pageId == PAGE_SOURCE) {
                currentFragment = MediaConstants.FragmentsTag.WIDGET_SOURCE_FRAGMENT;
                Fragment fragment = new MediaWidgetSourceSelectionFragment();
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.linear_layout_media_widget_container, fragment, null);
                transaction.commitAllowingStateLoss();
                mWidegetHeader.setVisibility(View.VISIBLE);
            } else if (pageId == PAGE_NOWPLAY) {
                TraceLog.log(Log.INFO, TAG, "switchPage: fragment created");
                currentFragment = MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT;
                Fragment fragment = new WidgetNowPlayFragment();
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.linear_layout_media_widget_container, fragment, null);
                transaction.commitAllowingStateLoss();
                mWidegetHeader.setVisibility(View.GONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "switchPage invalid pageid");
            }
            boolean isVisible = getUserVisibleHint();
            boolean isResumed = isResumed();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_SWITCH_PAGE,
                    "isVisible : " + isVisible + " isResumed: " + isResumed);
            if (isVisible && isResumed) {
                sendBroadcastToHmiApplication(currentFragment);
            } else {
                TraceLog.log(Log.INFO, TAG, "switchPage Failed sendBroadcastToHmiApplication");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To send broadcast intent to media hmi to update status bar from widget.
     */
    public void sendBroadcastToHmiApplication(int currentFragment) {
        TraceLog.entryLog();
        sLastFragment = currentFragment;
        if (mMediaPresenter.getTopActivity() == Constants.ScreenName.HOME) {
            sLastFragment = Constants.INVALID_VALUE;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_SEND_BRDCST_TO_HMI);
            Context context = getContext();
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .post(() -> {
                        if (context != null) {
                            Intent implicitIntent = new Intent();
                            implicitIntent.setAction(MediaConstants.ACTION_LAUNCHER);
                            implicitIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                            implicitIntent.putExtra(MediaConstants.WIDGET_BROADCAST_EXTRA, currentFragment);
                            Intent explicitIntent;
                            PackageManager pm = context.getPackageManager();
                            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                                    MediaConstants.CONST_ZERO);
                            if (resolveInfoList == null || resolveInfoList.size() != 1) {
                                TraceLog.log(Log.INFO, TAG, "No Receivers found");
                            } else {
                                for (ResolveInfo resolveInfo : resolveInfoList) {
                                    explicitIntent = new Intent(implicitIntent);
                                    ComponentName componentName = new
                                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                                            resolveInfo.activityInfo.name);
                                    explicitIntent.setComponent(componentName);
                                    context.sendBroadcast(explicitIntent);
                                }
                            }
                        } else {
                            TraceLog.log(Log.WARN, TAG, "getContext is getting null");
                        }
                    });
        } else {
            TraceLog.log(Log.INFO, TAG, "sendBroadcastToHmiApplication top activity is not HOME");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of playing TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "enablePlayingTab : " + enablePlayingTab);
        TraceLog.log(Log.INFO, TAG, "sIsMediaInitialized : " + sIsMediaInitialized);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_UPDATE_PLYING_TAB, enablePlayingTab);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_UPDATE_PLYING_TAB_MEDIA_INIT, sIsMediaInitialized);
        if (!enablePlayingTab) {
            switchPage(PAGE_SOURCE);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to switch tab view
     */
    @Override
    public void switchTab(int position) {
        //switchTab API is not supported for widget.
    }

    /**
     * Method to update view pager
     */
    @Override
    public void updateViewPager() {
        //updateViewPager API is not supported for widget.
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        //updateViewPager API is not supported for widget.
    }

    @Override
    public void sxmScreenNavigationEvent(String screen) {
        //sxmScreenNavigationEvent API is not supported for widget.
    }

    /**
     * @brief Method to notify media initialize
     * @param status : status for identifying media initialized or not
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        sIsMediaInitialized = status;
        if (!sIsMediaInitialized) {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_ON_MEDIA_INIT_MEDIA_NOT_INIT);
            showProgressBar(true);
        } else {
            mMediaInitTimeoutHandler.removeCallbacks(mMediaInitTimeoutAction);
            setTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify device connection.
     * @param deviceConnectInfo : Device connection info.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        SourceStateInfo stateInfo = mMediaPresenter.getCurrentSourceState();
        int currentSource = stateInfo.getSourceType();
        int connectionStatus = deviceConnectInfo.getConnectionStatus();
        if (currentSource == deviceConnectInfo.getSourceType()
                && mMediaPresenter.isLastProjectionSource(currentSource)) {
            if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                updatePlayingTab(true);
                showProgressBar(false);
            } else {
                switchPage(PAGE_NOWPLAY);
            }
        } else {
            updatePlayingTab(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to reload parent resources.
     */
    private void reloadParentResources() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            mLoadingText.setTextColor(MediaUtils.getColorResource(getActivity(),
                    hmi.common.resources.R.color.color_widget_fg_text_color_1));
            mWidegetHeader.setBackground(MediaUtils.getImageResource(getActivity(),
                    hmi.common.resources.R.drawable.widget_title_bg));
        } else {
            TraceLog.log(Log.WARN, TAG, "reloadParentResources : getActivity null");
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Method update the projection active icon for usb and bt
     */
    private void updateProjectionDevices() {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = mMediaPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int currentSourceType = sourceStateInfo.getSourceType();
            if (mMediaPresenter.isProjectionSupportedSource(currentSourceType)
                    && mMediaPresenter.isLastProjectionSource(currentSourceType)
                    && mMediaPresenter.getConnectionStatus(currentSourceType)
                    != Constants.ConnectionStatus.CONNECTED) {
                updatePlayingTab(false);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaWidgetFragment updateProjectionDevices");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized: " + mIsAllViewsInitialized);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return boolean to check whether view is created or not.
     * @return boolean : status of view creation
     */
    private boolean isAllViewsInitialized() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isAdded(): " + isAdded());
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized(): " + mIsAllViewsInitialized);
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRAGMENT_INITIALIZED,
                " mIsAllViewsInitialized: " + mIsAllViewsInitialized + " isAdded: " + isAdded());
        return (isAdded() && mIsAllViewsInitialized);
    }

    /**
     * @brief To start MediaMainActivity
     */
    private void startMediaMainActivity() {
        TraceLog.entryLog();
        Intent activityIntent =  getApplicationContext().getPackageManager()
                .getLaunchIntentForPackage(MediaConstants.MEDIA_HMI_INIT_BROADCAST_ACTION);
        getApplicationContext().startActivity(activityIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief To show progress bar
     * @param isVisible : to toggle visibility of progress bar
     */
    private void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (isVisible) {
                mLoadingText.setVisibility(View.VISIBLE);
                mLinearLayoutContainer.setVisibility(View.GONE);
                mWidegetHeader.setVisibility(View.VISIBLE);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_SHOW_PROGRESS_BAR_SHOWN);
            } else {
                mLoadingText.setVisibility(View.GONE);
                mLinearLayoutContainer.setVisibility(View.VISIBLE);
                mWidegetHeader.setVisibility(View.GONE);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_SHOW_PROGRESS_BAR_HIDE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to run the timer,after 2000ms it checks whether media is initialised.
     */
    private void setTimer() {
        TraceLog.entryLog();
        Handler handler = new Handler();
        Runnable runnable = () -> {
            if (isAllViewsInitialized() && sIsMediaInitialized) {
                switchPage(PAGE_NOWPLAY);
                showProgressBar(false);
            }
        };
        handler.postDelayed(runnable, WIDGET_LOADING_MINIMUM_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar visibility.
     */
    private void updateStatusBarVisibility() {
        TraceLog.entryLog();
        mStatusBarVisibilityHandler.removeCallbacks(mStatusBarVisibilityRunnable);
        mStatusBarVisibilityHandler.post(mStatusBarVisibilityRunnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to reload widget fragment in onResume.
     */
    private void reloadWidgetFragment() {
        TraceLog.entryLog();
        if ((mActivePage == PAGE_NOWPLAY) && isAllViewsInitialized() && sIsMediaInitialized) {
            switchPage(mActivePage);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RELOAD_NOW_PLAY_WIDGET);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return width of view.
     * @return int : width of view.
     */
    public int getWidth() {
        return mWidth;
    }

    /**
     * @brief Method to return height of view.
     * @return int : height of view.
     */
    public int getHeight() {
        return mHeight;
    }

    /**
     * @brief Default function to notify top activity status.
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity) {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_FRGMNT_CURRENT_ACTIVITY,
                "topActivity " + topActivity + " sLastFragment " + sLastFragment);
        if (sLastFragment != Constants.INVALID_VALUE
                && topActivity.equalsIgnoreCase(Constants.LAUNCHER_ACTIVITY_NAME)) {
            sendBroadcastToHmiApplication(sLastFragment);
        }
    }
}
