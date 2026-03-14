/**
 * @file       ComfortWidgetFragment.java
 * @brief      ComfortWidgetFragment class manage to show the comfort widget details page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ComfortWidgetBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IComfortWidgetPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.ComfortWidgetDetailsFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.ComfortWidgetSmallDetailsFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IComfortWidgetFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.LoadingViewFragment;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief Class to handel the loading of comfort widget and the page details.
 */
public class ComfortWidgetFragment extends MeaaFragment implements IComfortWidgetFragment, ITouchToneListener {

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_LOADING_MAX_DELAY = 5 * 1000;

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_THRESHOLD = 50;

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_LOADING_MIN_DELAY = 2 * 1000;

    /**
     * Variable to store widget count.
     */
    private static int sNumberWidgetCount;

    /**
     * Variable to check view first initialization.
     */
    private static boolean sFirstPageLoadingDone = false;

    /**
     * Instance to store the screen resolution of the device.
     */
    private int mScreenSize;

    /**
     * Instance of the IComfortWidgetModelNotifier class.
     */
    private IComfortWidgetPresenter mComfortWidgetPresenter;

    /**
     * Variable to store width of view.
     */
    private int mWidth;

    /**
     * Variable to store height of view.
     */
    private int mHeight;

    /**
     * Instance of OnLayoutChangeListener
     */
    private View.OnLayoutChangeListener mOnLayoutChangeListener;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to check view initialization.
     */
    private boolean mIsPageLoaded;

    /**
     * Variable to check view initialization.
     */
    private boolean mIsReloadInProgress;

    /**
     * Variable to check view initialization.
     */
    private ComfortWidgetSmallDetailsFragment mSmallDetails;

    /**
     * Variable to check view initialization.
     */
    private ComfortWidgetDetailsFragment mComfortDetails;

    /**
     * TextView to show loading text
     */
    private TextView mLoadingText;

    /**
     * Instance for Linearlayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * TextView to show loading text
     */
    private FrameLayout mContainer;

    /**
     * TextView to show loading text
     */
    private Handler mHandler;

    /**
     * Parent view change.
     */
    private View mRootView;

    /**
     * Variable to check view first initialization.
     */
    private int mWidgetPageConfig = Constants.WidgetPageConfig.INVALID;

    /**
     * Variable to check widget visibility.
     */
    private boolean mWidgetVisible = false;


    private Runnable mRunnable = () -> {
        if (isAdded()) {
            if (mComfortWidgetPresenter != null) {
                mComfortWidgetPresenter.updateServiceConnection();
            }
            updatePageFirstLoaded();
            showProgressBar(false);
        } else {
            TraceLog.log(Constants.TAG, "onComfortInitialize: Fragment is not attached");
        }
    };

    /**
     * @brief Default constructor.
     */
    public ComfortWidgetFragment() {
        mIsReloadInProgress = false;
    }

    /**
     * @breif Method will get called on activity creation or on fragment creation
     *        while transition of fragment.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mHandler = new Handler();
        sNumberWidgetCount = sNumberWidgetCount + Constants.DEFAULT_INT_VALUE_ONE;

        /*
         * Updating the screen size.*/
        ScreenConfig.getInstance().setScreenSize(ScreenResolution
                .getInstance(getContext()).getScreenSize());
        mComfortWidgetPresenter = new ComfortWidgetBasePresenter(this, getContext());
        mComfortWidgetPresenter.registerObserver();
        onComfortInitialize();
        mIsPageLoaded = false;
        TraceLog.exitLog();
    }

    /**
     * @breif Method will get called on fragment view creation.
     * @param inflater Activity inflater to inflate the the view.
     * @param container View container to load the view.
     * @return current fragment view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mRootView = inflater.inflate(R.layout.fragment_comfrot_widget, container, false);
        mLoadingText = mRootView.findViewById(R.id.loading_text_media_widget);
        mWidgetTitle = mRootView.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        // CACDF-137479 : loading text color theme issue fix.
        mLoadingText.setTextColor(
                Util.getColorResource(
                        getActivity(),
                        ResourceConstants.WIDGET_LOADING_TEXTCOLOR)
        );
        mContainer = mRootView.findViewById(R.id.comfort_widget_container);

        mOnLayoutChangeListener = (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int height = mRootView.getHeight();
            int width = mRootView.getWidth();
            if (height > 0 && width > 0) {
                if (mIsPageLoaded && (isValueChange(mWidth, width) || isValueChange(mHeight, height))) {
                    mWidth = width;
                    mHeight = height;
                    onReloadUpdatePage();
                } else {
                    mWidth = width;
                    mHeight = height;
                }
            }
        };

        mRootView.addOnLayoutChangeListener(mOnLayoutChangeListener);
        TraceLog.log(Constants.TAG, "On onCreateView called");
        TraceLog.exitLog();
        return mRootView;
    }

    /**
     * @breif Method will get called on vieW RESUME.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort seat widget onResume called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_RESUME_CALLED);
        handleOnResume();
    }

    /**
     * @breif Method will get called on vieW RESUME.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort seat widget onPause called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_PAUSE_CALLED);
        handleOnPause();
    }

    /**
     * @breif Method will get called on view.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showProgressBar(true);
    }

    /**
     * Set a hint to the system about whether this fragment's UI is currently visible
     * to the user. This hint defaults to true and is persistent across fragment instance
     * state save and restore.
     * @param isVisibleToUser true if this fragment's UI is currently visible to the user (default),
     *                        false if it is not.
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        TraceLog.log(Constants.TAG, "Comfort seat widget Visibility called" + isVisibleToUser);
        if (mComfortWidgetPresenter == null) {
            return;
        }
        mWidgetVisible = isVisibleToUser;
        mComfortWidgetPresenter.updateWidgetVisibilityChanged(isVisibleToUser);
        if (isVisibleToUser && mIsPageLoaded) {
            if (mWidgetPageConfig == Constants.WidgetPageConfig.SMALL && !isTenPoinOne()) {
                if (mSmallDetails != null) {
                    mSmallDetails.updateDetails();
                }
            } else {
                if (mComfortDetails != null) {
                    mComfortDetails.updateDetails();
                }
            }
        }
    }

    /**
     * @brief This method is called to run the timer,after 2000ms
     *        it checks whether HVAC is initialised.
     */
    @Override
    public void onComfortInitialize() {
        TraceLog.entryLog();
        int delay;
        if (sFirstPageLoadingDone) {
            delay = WIDGET_LOADING_MIN_DELAY;
        } else {
            delay = WIDGET_LOADING_MAX_DELAY;
        }

        mHandler.postDelayed(mRunnable, delay);
        TraceLog.exitLog();
    }

    /**
     * Synchronised block
     */
    private synchronized void updatePageFirstLoaded() {
        sFirstPageLoadingDone = true;
    }

    /**
     * @brief This method is called to run the timer,after 2000ms
     *        it checks whether HVAC is initialised.
     */
    @Override
    public void onReloadUpdatePage() {
        mIsReloadInProgress = true;
        showProgressBar(true);
        onComfortInitialize();
    }

    /**
     * @brief To show progress bar
     * @param isVisible : to toggle visibility of progress bar
     */
    private void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (isVisible) {
                mLoadingText.setVisibility(View.VISIBLE);
                mContainer.setVisibility(View.GONE);
                mWidgetTitle.setVisibility(View.VISIBLE);

            } else {
                mLoadingText.setVisibility(View.GONE);
                mContainer.setVisibility(View.VISIBLE);
                mWidgetTitle.setVisibility(View.GONE);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment pause.
     */
    @Override
    public void onDestroyView() {
        if (mRootView != null && mOnLayoutChangeListener != null) {
            mRootView.removeOnLayoutChangeListener(mOnLayoutChangeListener);
        }
        if (mComfortDetails != null) {
            getChildFragmentManager().beginTransaction().remove(mComfortDetails).commitAllowingStateLoss();
            mComfortDetails = null;
        } else if (mSmallDetails != null) {
            getChildFragmentManager().beginTransaction().remove(mSmallDetails).commitAllowingStateLoss();
            mSmallDetails = null;
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "onDestroyView not Comfort Widget.");
        }

        super.onDestroyView();
    }

    /**
     * @brief Overridden method to handle fragment pause.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        resetValue();
        super.onDestroy();
        TraceLog.log(Log.WARN, Constants.TAG, "Comfort seat widget destroy called");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the loading page.
     */
    @Override
    public void showLoadingPage() {
        TraceLog.entryLog();
        Fragment fragment = new LoadingViewFragment();
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.comfort_widget_container, fragment, null);
        transaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @breif Loading the details fragment for comfort for left hand driver widget.
     */
    @Override
    public void loadDetailsFragment() {
        TraceLog.entryLog();
        mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                "loadDetailsFragment page entry");
        /*
         * Check for page request size.*/
        int tmpConfig;
        if (isSmallFrag()) {
            tmpConfig = Constants.WidgetPageConfig.SMALL;
            TraceLog.log(Log.INFO, TAG, "Comfort seat small called");
        } else {
            tmpConfig = Constants.WidgetPageConfig.LARGE;
            TraceLog.log(Log.INFO, TAG, "Comfort seat large called");
        }

        if (mIsReloadInProgress && tmpConfig == mWidgetPageConfig) {
            TraceLog.log(Log.INFO, TAG, "Page updated");
        } else {
            mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                    "mWidgetPageConfig :" + mWidgetPageConfig);
            mWidgetPageConfig = tmpConfig;
            if (mWidgetPageConfig == Constants.WidgetPageConfig.SMALL && !isTenPoinOne()) {
                mSmallDetails = new ComfortWidgetSmallDetailsFragment();
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.comfort_widget_container, mSmallDetails, null);
                transaction.commitAllowingStateLoss();
            } else {
                mComfortDetails = new ComfortWidgetDetailsFragment();
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.comfort_widget_container, mComfortDetails, null);
                transaction.commitAllowingStateLoss();
            }
        }
        mIsPageLoaded = true;
        mIsReloadInProgress = false;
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
     * @brief This method is called when FullScreen Icon is clicked from widget.
     */
    @Override
    public void onFullScreenMode() {
        super.onFullScreenMode();
        Intent intent = getContext().getPackageManager()
                .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
        intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX, Constants.COMFORT_TAB_INDEX);
        startActivity(intent);
    }

    /**
     * @breif Method to handle the on resume method.
     */
    private void handleOnResume() {
        if (mComfortWidgetPresenter == null) {
            TraceLog.log(Log.INFO, Constants.TAG, "Comfort seat widget onResume mComfortWidgetPresenter is null");
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_PRESENTER_NULL);
            return;
        }
        mIsPageLoaded = false;
        TraceLog.log(Log.INFO, TAG, "Comfort widget Visibility called mWidgetVisible :" + mWidgetVisible);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_ON_RESUME_WIDGET_VISIBLE_STATUS, mWidgetVisible);
        if (mWidgetVisible) {
            mComfortWidgetPresenter.updateWidgetVisibilityChanged(true);
        }
    }

    /**
     * @breif Method to handle the on pause method.
     */
    private void handleOnPause() {
        if (mComfortWidgetPresenter == null) {
            TraceLog.log(Log.INFO, Constants.TAG, "Comfort seat widget onPause mComfortWidgetPresenter is null");
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_PRESENTER_NULL);
            return;
        }
        TraceLog.log(Log.INFO, TAG, "Comfort widget Visibility called :" + false);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_ON_POUSE_WIDGET_VISIBLE_FALSE);
        mComfortWidgetPresenter.updateWidgetVisibilityChanged(false);
    }

    /**
     * @breif Method to handle the on destroy method.
     */
    private void resetValue() {
        if (mComfortWidgetPresenter != null) {
            mComfortWidgetPresenter.unRegisterObserver();
            if (sNumberWidgetCount <= Constants.DEFAULT_INT_VALUE_ONE) {
                mComfortWidgetPresenter.unBindServiceConnection();
            }
        }

        mHandler.removeCallbacks(mRunnable);
        mRunnable = null;
        mHandler.removeCallbacksAndMessages(null);
        mHandler = null;
        mComfortWidgetPresenter = null;
        mIsPageLoaded = false;
        mIsReloadInProgress = false;
        sNumberWidgetCount = sNumberWidgetCount - Constants.DEFAULT_INT_VALUE_ONE;
        if (sNumberWidgetCount < Constants.DEFAULT_INDEX_VALUE) {
            sNumberWidgetCount = Constants.DEFAULT_INDEX_VALUE;
        }
    }

    /**
     * @brief Mehtod to check the curretn change difference more then 50
     *          either in positive or negative way.
     * @param current Last change.
     * @param newChange New change.
     * @return There is change or not.
     */
    private boolean isValueChange(int current, int newChange) {
        boolean isChange;
        if (current < newChange) {
            isChange = (newChange - current) > WIDGET_THRESHOLD;
        } else {
            isChange = (current - newChange) > WIDGET_THRESHOLD;
        }
        return isChange;
    }

    /**
     * @brief Mehtod to check the curretn change difference more then 50
     *          either in positive or negative way.
     * @return There is change or not.
     */
    private boolean isSmallFrag() {
        boolean isSmall;
        TraceLog.log(Log.INFO, TAG, "isSmallFrag : mWidth : " + mWidth + " mHeight : " + mHeight);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_IS_SAMLL_FRAGMENT,
                new Integer[]{mWidth, mHeight});
        if (isTenPoinOne() && mWidth == Constants.WIDGET_ONE_FULL_WIDTH_POTRAIT) {
            isSmall = true;
        } else if ((ScreenConfig.getInstance().isTenPointOne()
                || ScreenConfig.getInstance().isEightPointFour())
                && mWidth == Constants.WIDGET_ONE_FULL_WIDTH
                && (mHeight == Constants.WIDGET_ONE_FULL_HEIGHT
                || mHeight == Constants.WIDGET_ONE_FULL_HEIGHT_TEN)) {
            isSmall = true;
        } else {
            isSmall = false;
        }
        return isSmall;
    }

    /**
     * @brief Since the 10.1p code is already integrated with the large page
     *         and small. Need separate check to achive this one.
     * @return There is change or not.
     */
    private boolean isTenPoinOne() {
        return Util.isTenPointOneP(getContext());
    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(getContext(), view);
    }
}
