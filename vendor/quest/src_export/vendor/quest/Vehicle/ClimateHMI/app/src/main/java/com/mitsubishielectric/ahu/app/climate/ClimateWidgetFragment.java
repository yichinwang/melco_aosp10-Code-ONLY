/**
 * @file       ClimateWidgetFragment.java
 * @brief      ClimateWidgetFragment class manage to show the climate widget details page.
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
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ClimateWidgetPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IClimateWidgetPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.ClimateWidgetDetailsFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.ClimateWidgetDetailsOffFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.ClimateWidgetSmallDetailsFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.LoadingViewFragment;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief This is the fragment class for climate widget.
 */
public class ClimateWidgetFragment extends MeaaFragment
        implements IClimateWidgetFragment, ITouchToneListener {

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_LOADING_MAX_DELAY = 3 * 1000;

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_THRESHOLD = 50;

    /**
     * Constant for keeping the timer delay of widget loading.
     */
    private static final int WIDGET_LOADING_MIN_DELAY = 1000;

    /**
     * Variable to check view first initialization.
     */
    private static boolean sFirstPageLoadingDone = false;

    /**
     * Variable to store widget count.
     */
    private static int sNumberWidgetCount;

    /**
     * TextView to show loading text
     */
    Handler mHandler = null;

    /**
     * Variable to check view first initialization.
     */
    private boolean mIsClimateOn;

    /*
     * Instance for the ClimateWidgetPresenter.
     */
    private IClimateWidgetPresenter mClimateWidgetPresenter;

    /**
     * Instance of OnLayoutChangeListener
     */
    private View.OnLayoutChangeListener mOnLayoutChangeListener;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to keep the object of OnGlobalLayoutListener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mLayoutListener;

    /**
     * Variable to store width of view.
     */
    private int mWidth;

    /**
     * Variable to store height of view.
     */
    private int mHeight;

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
    private ClimateWidgetDetailsFragment mDetailsFrg;

    /**
     * Variable to check view initialization.
     */
    private ClimateWidgetSmallDetailsFragment mSmallDetailsFrg;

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
     * Parent view change.
     */
    private View mRootView;

    /**
     * Variable to check view first initialization.
     */
    private int mWidgetPageConfig = Constants.WidgetPageConfig.INVALID;


    /**
     * Variable to check view first initialization.
     */
    private int mWidgetOffPageConfig = Constants.WidgetPageConfig.INVALID;

    /**
     * Variable to check widget visibility.
     */
    private boolean mWidgetVisible = false;

    /**
     * Runnable to initialise
     */
    private Runnable mRunnable = () -> {
        if (isAdded()) {
            if (mClimateWidgetPresenter != null) {
                mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_BIND_SERVICE);
                mClimateWidgetPresenter.bindClimateService();
            }
            mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_IS_ADDED);
            updatePageFirstLoaded();
            showProgressBar(false);
        } else {
            TraceLog.log(TAG, "onHvacInitialize: Fragment is not attached");
        }
    };

    /**
     * @brief Default Constructor
     */
    public ClimateWidgetFragment() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mIsReloadInProgress = false;
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_WIDGET_CONSTRUCTOR);

    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "Climate widget onCreate called");
        mHandler = new Handler();
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_WIDGET_ONCREATE);
        sNumberWidgetCount = sNumberWidgetCount + Constants.DEFAULT_INT_VALUE_ONE;
        mOnLayoutChangeListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(final View view, final int left, final int top, final int right,
                                       final int bottom, final int oldLeft, final int oldTop,
                                       final int oldRight, final int oldBottom) {
                int width = right - left;
                int height = bottom - top;
                ScreenConfig screenConfig = ScreenConfig.getInstance();
                if ((screenConfig.isTenPointOne() || screenConfig.isTenPointOneP())
                        && (isValueChange(mWidth, width) || isValueChange(mHeight, height)))  {
                    mWidth = width;
                    mHeight = height;
                    TraceLog.log(Log.INFO, TAG, "Comfort Reload called");
                    mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_RELOAD_CALLED,
                            "mIsClimateOn :" + mIsClimateOn);
                    if (mIsClimateOn) {
                        loadDetailsFragment();
                    } else {
                        mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_RELOAD_CALLED,
                                "Loaded climate off page");
                        loadClimateOffPage();
                    }
                }
            }
        };

        //For getting the width and height of parent view.
        mLayoutListener = () -> {
            int height = mRootView.getHeight();
            int width = mRootView.getWidth();
            if (height > 0 && width > 0) {
                if (mIsPageLoaded && (isValueChange(mWidth, width) || isValueChange(mHeight, height))) {
                    mWidth = width;
                    mHeight = height;
                    TraceLog.log(Log.INFO, TAG, "Comfort Reload called");
                    mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_RELOAD_CALLED);
                    onReloadUpdatePage();
                } else {
                    mWidth = width;
                    mHeight = height;
                }
            }
        };

        /*
         * Updating the screen size.*/
        ScreenConfig.getInstance().setScreenSize(ScreenResolution
                .getInstance(getContext()).getScreenSize());
        mIsPageLoaded = false;
        mClimateWidgetPresenter = new ClimateWidgetPresenter(this, getContext());
        TraceLog.log(TAG, "On created first called");
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views fragment
     * @param container : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mRootView = inflater.inflate(R.layout.fragment_climate_widget, container, false);
        TraceLog.log(Log.INFO, TAG, "Climate widget onCreateView called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_WIDGET_ONCREATE_VIEW_CALL);
        /*
         * Updating the screen size.*/
        ScreenConfig.getInstance().setScreenSize(ScreenResolution
                .getInstance(getContext()).getScreenSize());

        mLoadingText = mRootView.findViewById(R.id.loading_text_media_widget);
        // CACDF-137479 : loading text color theme issue fix.
        mLoadingText.setTextColor(
                Util.getColorResource(
                        getActivity(),
                        ResourceConstants.WIDGET_LOADING_TEXTCOLOR)
        );
        mWidgetTitle = mRootView.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mContainer = mRootView.findViewById(R.id.climate_widget_container);
        if (mLayoutListener != null) {
            mRootView.getViewTreeObserver().addOnGlobalLayoutListener(mLayoutListener);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_WID_GLOB_LAYOUTLISTENER_NULL_CHECK);
        }
        mClimateWidgetPresenter = new ClimateWidgetPresenter(this, getContext());
        mClimateWidgetPresenter.registerObserver();
        TraceLog.log(TAG, "On onCreateView called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_MAIN_ACTIVITY_CREATED);
        if (mOnLayoutChangeListener != null) {
            mRootView.addOnLayoutChangeListener(mOnLayoutChangeListener);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_WIDGET_LAYOUTLISTENER_NULL_CHECK);
        }
        TraceLog.exitLog();
        return mRootView;
    }

    /**
     * @breif Method will get called on vieW RESUME.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        TraceLog.log(Log.INFO, TAG, "Comfort widget onStart called");
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_WIDGET_ONSTART_CALL);
        mIsPageLoaded = false;
        onHvacInitialize();
        TraceLog.exitLog();
    }

    /**
     * @breif Method will get called on vieW RESUME.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, TAG, "Comfort widget resume called");
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_WIDGET_ONRESUME_CALL);
        handleOnResume();
    }

    /**
     * @breif Method will get called on vieW RESUME.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.log(Log.INFO, TAG, "Comfort widget pause called");
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_WIDGET_ONPAUSECALL);
        handleOnPause();
    }

    /**
     * @breif Method will get called on view get destroy.
     */
    @Override
    public void onDestroyView() {
        if (mRootView != null) {
            if (mOnLayoutChangeListener != null) {
                mRootView.removeOnLayoutChangeListener(mOnLayoutChangeListener);
            }
            if (mLayoutListener != null) {
                mRootView.getViewTreeObserver().removeOnGlobalLayoutListener(mLayoutListener);
            }
        }
        if (mSmallDetailsFrg != null) {
            getChildFragmentManager().beginTransaction().remove(mSmallDetailsFrg).commitAllowingStateLoss();
            mSmallDetailsFrg = null;
        } else if (mDetailsFrg != null) {
            getChildFragmentManager().beginTransaction().remove(mDetailsFrg).commitAllowingStateLoss();
            mDetailsFrg = null;
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Climate onDestroyView not Comfort Widget");
        }
        super.onDestroyView();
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
        ScreenConfig.getInstance().setWidgetVisible(isVisibleToUser);
        mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_VISIBILITY_CALLED, "is Visible to User: " + isVisibleToUser);
        if (mClimateWidgetPresenter == null) {
            return;
        }
        mWidgetVisible = isVisibleToUser;
        TraceLog.log(Log.INFO, TAG, "Climate widget updating called" + isVisibleToUser);
        mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_UPDATING_CALLED, "Comfort widget is updating:");
        mClimateWidgetPresenter.updateWidgetVisibilityChanged(isVisibleToUser);

        if (isVisibleToUser && mIsPageLoaded) {
            if (mClimateWidgetPresenter.isClimatePowerChanged()) {
                mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_UPDATING_CALLED, "updateClimatePowerChanged");
                mClimateWidgetPresenter.updateClimatePowerChanged();
            } else if (mClimateWidgetPresenter.isClimateOn()) {
                if (mWidgetPageConfig == Constants.WidgetPageConfig.SMALL && !isTenPoinOne()) {
                    if (mSmallDetailsFrg != null) {
                        mSmallDetailsFrg.reUpdateDetails();
                    }
                } else {
                    if (mDetailsFrg != null) {
                        mDetailsFrg.reUpdateDetails();
                    }
                }
            }  else {
                TraceLog.log(Log.DEBUG, TAG, "Climate setUserVisibleHint Climate Power not changed");
            }

        }
    }

    /**
     * @brief This method is called to run the timer,after 2000ms
     *        it checks whether HVAC is initialised.
     */
    @Override
    public void onHvacInitialize() {
        TraceLog.entryLog();
        int delay;
        if (sFirstPageLoadingDone) {
            delay = WIDGET_LOADING_MIN_DELAY;
        } else {
            delay = WIDGET_LOADING_MAX_DELAY;
        }
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_LOADIND_DELAY, delay);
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
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_RELOAD_UPDATE);
        onHvacInitialize();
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
    public void onDestroy() {
        TraceLog.entryLog();
        restValue();
        super.onDestroy();
        mLayoutListener = null;
        mOnLayoutChangeListener = null;
        TraceLog.log(Log.INFO, TAG, "Comfort widget onDestroy called");
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_WIDGET_ONDESTROY_CALL);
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
        transaction.replace(R.id.climate_widget_container, fragment, null);
        transaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the loading page.
     */
    @Override
    public void onViewCreated(final View view, @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showProgressBar(true);
    }

    /**
     * @breif Loading the details fragment for climate widget.
     */
    @Override
    public void loadDetailsFragment() {
        TraceLog.entryLog();
        mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                "loadDetailsFragment page entry");

        /*
        * Check for page request size.*/
        mIsClimateOn = true;
        int tmpConfig;
        if (isSmallFrag()) {
            tmpConfig = Constants.WidgetPageConfig.SMALL;
            TraceLog.log(Log.INFO, TAG, "Comfort small called");
        } else {
            tmpConfig = Constants.WidgetPageConfig.LARGE;
            TraceLog.log(Log.INFO, TAG, "Comfort large called");
        }

        if (mIsReloadInProgress && tmpConfig == mWidgetPageConfig) {
            TraceLog.log(Log.INFO, TAG, "Page updated");
            mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                    "Page updated");
        } else {
            mWidgetPageConfig = tmpConfig;
            mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                    "mWidgetPageConfig" + mWidgetPageConfig + "isTenPoinOne" + isTenPoinOne());
            if (mWidgetPageConfig == Constants.WidgetPageConfig.SMALL && !isTenPoinOne()) {
                handleSmallWidget();

            } else {
                Bundle bundle = new Bundle();
                bundle.putBoolean(Constants.IS_TRANSPARENT, false);
                mDetailsFrg = new ClimateWidgetDetailsFragment();
                mDetailsFrg.setArguments(bundle);
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.climate_widget_container, mDetailsFrg, null);
                transaction.commitAllowingStateLoss();
            }
        }

        mIsPageLoaded = true;
        mIsReloadInProgress = false;
        TraceLog.exitLog();
    }


    /**
     * @brefi Method to handle the small widget .
     */
    private void handleSmallWidget() {
        Bundle bundle = new Bundle();
        bundle.putBoolean(Constants.IS_TRANSPARENT, false);
        mSmallDetailsFrg = new ClimateWidgetSmallDetailsFragment();
        mSmallDetailsFrg.setArguments(bundle);
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.climate_widget_container, mSmallDetailsFrg, null);
        transaction.commitAllowingStateLoss();
    }

    /**
     * @breif Loading the climate off fragment for climate widget.
     */
    @Override
    public void loadClimateOffPage() {
        TraceLog.entryLog();
        mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                "Climate widget off page entry");
        /*
         * Checking for page size.*/
        int tmpConfig;
        mIsClimateOn = false;
        if (isSmallFrag()) {
            tmpConfig = Constants.WidgetPageConfig.SMALL;
        } else {
            tmpConfig = Constants.WidgetPageConfig.LARGE;
        }

        if (mIsReloadInProgress && tmpConfig == mWidgetOffPageConfig) {
            TraceLog.log(Log.INFO, TAG, "Off Page updated");
            mLoggerInstance.info(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                    "Climate widget off page updated");
        } else {
            mWidgetOffPageConfig = tmpConfig;
            mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                    "Climate widget off page else entry" + "mWidgetOffPageConfig" + mWidgetOffPageConfig
                            + "isTenPoinOne" + isTenPoinOne());
            FragmentManager manager = getFragmentManager();
            Fragment fragment = manager.findFragmentById(R.id.front_holder);
            if (fragment == null || fragment instanceof LoadingViewFragment || mIsReloadInProgress) {
                mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                        "Climate widget off entry loadClimateOffPage");
                if (mWidgetOffPageConfig == Constants.WidgetPageConfig.SMALL && !isTenPoinOne()) {
                    Bundle bundle = new Bundle();
                    bundle.putBoolean(Constants.IS_TRANSPARENT, true);
                    mSmallDetailsFrg = new ClimateWidgetSmallDetailsFragment();
                    mSmallDetailsFrg.setArguments(bundle);
                    FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                    transaction.replace(R.id.climate_widget_container, mSmallDetailsFrg, null);
                    transaction.commitAllowingStateLoss();
                } else {
                    Bundle bundle = new Bundle();
                    bundle.putBoolean(Constants.IS_TRANSPARENT, true);
                    mDetailsFrg = new ClimateWidgetDetailsFragment();
                    mDetailsFrg.setArguments(bundle);
                    FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                    transaction.replace(R.id.climate_widget_container, mDetailsFrg, null);
                    transaction.commitAllowingStateLoss();
                }

                /*
                 * Loading off fragment*/
                Fragment offFragment = new ClimateWidgetDetailsOffFragment();
                FragmentTransaction offTransition = getChildFragmentManager().beginTransaction();
                offTransition.add(R.id.climate_widget_container, offFragment, null);
                offTransition.commitAllowingStateLoss();


            } else if (fragment instanceof ClimateWidgetDetailsFragment) {
                mLoggerInstance.warn(Constants.LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED,
                        "Climate widget off entry fragment instanceof ClimateWidgetDetailsFragment");
                /*
                 * Loading off fragment*/
                Fragment offFragment = new ClimateWidgetDetailsOffFragment();
                FragmentTransaction offTransition = getChildFragmentManager().beginTransaction();
                offTransition.add(R.id.climate_widget_container, offFragment, null);
                offTransition.commitAllowingStateLoss();
            } else {
                TraceLog.log(Constants.TAG, " invalid fragment instance ");
                mLoggerInstance.info(Constants.LOG_COMFORT_INVALID_FRAGMENT,
                        "invalid fragment called");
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
        if (getApplicationContext() != null) {
            Intent intent = getApplicationContext().getPackageManager()
                    .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
            intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX, Constants.CLIMATE_TAB_INDEX);
            startActivity(intent);
        } else {
            mLoggerInstance.info(Constants.CLIMATE_HMI_NULL, "getApplicationContext is null");
        }
    }

    /**
     * @breif Method to handle the on resume method.
     */
    private void handleOnResume() {
        if (mClimateWidgetPresenter == null) {
            return;
        }
        TraceLog.log(Log.INFO, TAG, "Climate widget Visibility called :" + mWidgetVisible);
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_HANDLE_ON_RESUME, mWidgetVisible);
        //if widget is currently visible to user then only need to change the widget visibility
        if (mWidgetVisible) {
            mClimateWidgetPresenter.updateWidgetVisibilityChanged(true);
        }
    }

    /**
     * @breif Method to handle the on pause method.
     */
    private void handleOnPause() {
        if (mClimateWidgetPresenter == null) {
            return;
        }
        TraceLog.log(Log.INFO, TAG, "climate widget Visibility called :" + mWidgetVisible);
        mLoggerInstance.warn(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_HANDLE_ON_PAUSE, mWidgetVisible);
        mClimateWidgetPresenter.updateWidgetVisibilityChanged(false);
    }

    /**
     * @breif Method to handle the o Destroy method.
     */
    private void restValue() {
        TraceLog.log(Log.INFO, TAG, "Comfort widget reset value called sNumberWidgetCount: "
                + sNumberWidgetCount);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_RESET_VALUE_WIDGET_COUNT, sNumberWidgetCount);
        mClimateWidgetPresenter.unRegisterObserver();
        mHandler.removeCallbacks(mRunnable);
        mHandler.removeCallbacksAndMessages(null);
        mRunnable = null;
        mHandler = null;
        mIsReloadInProgress = false;
        mIsPageLoaded = false;
        sNumberWidgetCount = sNumberWidgetCount - Constants.DEFAULT_INT_VALUE_ONE;
        if (sNumberWidgetCount < Constants.DEFAULT_INDEX_VALUE) {
            sNumberWidgetCount = Constants.DEFAULT_INDEX_VALUE;
        }
        if (sNumberWidgetCount < Constants.DEFAULT_INT_VALUE_ONE) {
            mClimateWidgetPresenter.unBindService();
        }
        TraceLog.log(Log.INFO, TAG, "Comfort widget reset value sNumberWidgetCount after: "
                + sNumberWidgetCount);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_RESET_VALUE_WIDGET_LAST_COUNT, sNumberWidgetCount);
        mClimateWidgetPresenter = null;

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
        if ((isTenPoinOne() && mWidth == Constants.WIDGET_ONE_FULL_WIDTH_POTRAIT)
                || (ScreenConfig.getInstance().isTenPointOne()
                && mHeight == Constants.WIDGET_ONE_FULL_HEIGHT_POTRAIT))  {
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
