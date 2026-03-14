/**
 * @file ClimateMainFragment.java
 * @brief ClimateMainFragment loads the Fragments like Front,Rear and Seats.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.BaseActivity;
import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.wl.MultiPagerWlFragment;
import com.mitsubishielectric.ahu.app.climate.common.components.wl.WlPagerFragment;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateMainPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.loading.ClimateLoadingViewFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.ClimateRearBaseFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.ClimateSeatBaseFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief ClimateMainFragment loads the Fragments like Front,Rear and Seats.
 */
public class ClimateMainFragment extends Fragment implements IClimateBaseView, IRootUpdater {

    /**
     * Delay for tab switching.
     */
    public static final int DELAY_TO_SWITCH_TAB = 20;

    /**
     * variable to check whether the tab is single.
     */
    private boolean mIsSingleTab;

    /**
     * Handler for performing tab operation.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Handler for performing tab to disabled state.
     */
    private final Handler mHandlerTimer = new Handler(Looper.getMainLooper());

    /**
     * Climate Main fragment presenter instance
     */
    private ClimateMainPresenter mClimateMainPresenter;

    /**
     * Pager fragment instance for Tab-View creation
     */
    private MultiPagerWlFragment mWlPageGroupViewFragment;

    /**
     * Pager fragment instance for Tab-View creation
     */
    private MultiPagerFragment mPageGroupViewFragment;

    /**
     * Climate front screen fragment object
     */
    private ClimateFrontBaseFragment mFrontBaseFragment;

    /**
     * Climate rear screen fragment object
     */
    private ClimateRearBaseFragment mClimateRearBaseFragment;

    /**
     * Instance for the current selected index.
     */
    private int mCurrentSelectedIndex;

    /**
     * Instance for the Climate Tab index.
     */
    private int mFrontTabIndex = Constants.TabIndex.INVALID_TAB_INDEX;

    /**
     * Instance for the Climate Rear index.
     */
    private int mRearTabIndex = Constants.TabIndex.INVALID_TAB_INDEX;

    /**
     * Instance for the Seats Tab index.
     */
    private int mSeatsTabIndex = Constants.TabIndex.INVALID_TAB_INDEX;

    /**
     * Array to keep the fragments for Pager
     */
    private List<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * Array to keep the fragments for Pager
     */
    private List<WlPagerFragment> mWlPagerFragments = new ArrayList<>();

    /**
     * Current activity context.
     */
    private Context mContext;

    /**
     * Instance of the rear tab availability.
     */
    private boolean mIsRearTabAvailable;

    /**
     * Instance of the rear tab availability.
     */
    private boolean mIsSeatTabAvailble;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the LogUtil.
     */
    private ScreenConfig mScrConfig;

    /**
     * @brief Constructor of ClimateMainFragment Class.
     */
    public ClimateMainFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method to get the index value for the fragment details in factory pattern design.
     * @param indexData Current selected index.
     * @return ClimateMainFragment instance.
     */
    public static ClimateMainFragment getInstance(String indexData) {
        ClimateMainFragment mClimateMainFragment = new ClimateMainFragment();
        Bundle mBundle = new Bundle();
        mBundle.putString(Constants.EXTRA_CURRENT_TAB_INDEX, indexData);
        mClimateMainFragment.setArguments(mBundle);
        return mClimateMainFragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mContext = getContext();
        mClimateMainPresenter = new ClimateMainPresenter(this);
        Bundle mBundle = getArguments();
        if (mBundle != null) {
            mCurrentSelectedIndex = extractTabIndex(mBundle
                    .getString(Constants.EXTRA_CURRENT_TAB_INDEX, "0"));
        }
        initialize();
        TraceLog.exitLog();
    }

    /**
     * @brief On Attached the called.
     * @param context : Application context.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        ((BaseActivity) context).setFullScreen();
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        }
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return climateMainFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View climateMainFragmentView = inflater.inflate(R.layout.fragment_climate_base,
                container, false);
        TraceLog.exitLog();
        return climateMainFragmentView;
    }

    /**
     * @brief Method invokes when view is created.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @param view Current view instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mWlPageGroupViewFragment = new MultiPagerWlFragment();
        } else {
            mPageGroupViewFragment = new MultiPagerFragment();
        }
        loadScreen();
    }

    /**
     * @brief Method gets called on fragment on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        /*
         * Register observer for the first time for the loading of tab.*/
        mClimateMainPresenter.start();
        if (!mClimateMainPresenter.isServiceConnected()) {
            initialize();
        }
        mClimateMainPresenter.setClimateVisibility(true);
        mClimateMainPresenter.updateHvacAvailabilityComplete();
        if (mRearTabIndex == Constants.TabIndex.REAR_TAB_INDEX) {
            TraceLog.log(Log.INFO, TAG, "onResume Power stat : "
                    + mClimateMainPresenter.getFrontHvacPowerStatus());
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_MAIN_FRAG_POWER_STAT,
                    mClimateMainPresenter.getFrontHvacPowerStatus());

            updateRearTab(mClimateMainPresenter.getFrontHvacPowerStatus());
        } else {
            TraceLog.log(Log.DEBUG, TAG, " onResume else");
        }
    }

    /**
     * @brief Method gets called on fragment on pause.
     */
    @Override
    public void onPause() {
        mClimateMainPresenter.stop();
        mClimateMainPresenter.setClimateVisibility(false);
        super.onPause();
    }

    /**
     * @brief Method will update the tabs in the main fragment.
     * @param tabList List of Tabs that need to added in Climate Main Fragment.
     */
    @Override
    public void updateTabs(ArrayList<Integer> tabList) {
        TraceLog.entryLog();
        mIsRearTabAvailable = false;
        mIsSeatTabAvailble = false;
        TraceLog.log(Log.INFO, Constants.TAG,
                "Rear tab available :" + mIsRearTabAvailable);
        mLogUtility.info(Constants.LOG_REAR_TAB_AVAILABLE, mIsRearTabAvailable);

        if (tabList != null && tabList.size() == 1) {
            mIsSingleTab = true;
        } else {
            mIsSingleTab = false;
        }
        if (tabList.contains(Constants.TabIndex.FRONT_TAB_INDEX)) {
            mFrontTabIndex = Constants.TabIndex.FRONT_TAB_INDEX;
            mFrontBaseFragment = ClimateFrontBaseFragment.newInstance();
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                WlPagerFragment pagerFragment = new WlPagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(mContext,
                        ResourceConstants.FRONT_TAB));
                pagerFragment.setFragment(mFrontBaseFragment);
                mWlPagerFragments.add(pagerFragment);
            } else {
                PagerFragment pagerFragment = new PagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(mContext,
                        ResourceConstants.FRONT_TAB));
                pagerFragment.setFragment(mFrontBaseFragment);
                mPagerFragments.add(pagerFragment);
            }
        }

        if (tabList.contains(Constants.TabIndex.REAR_TAB_INDEX)) {
            mRearTabIndex = Constants.TabIndex.REAR_TAB_INDEX;
            mIsRearTabAvailable = true;
            mClimateRearBaseFragment = ClimateRearBaseFragment.getNewInstance();
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                WlPagerFragment pagerFragment = new WlPagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(getContext(),
                        ResourceConstants.REAR_TAB));
                pagerFragment.setFragment(mClimateRearBaseFragment);
                mWlPagerFragments.add(pagerFragment);
            } else {
                PagerFragment pagerFragment = new PagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(getContext(),
                        ResourceConstants.REAR_TAB));
                pagerFragment.setFragment(mClimateRearBaseFragment);
                mPagerFragments.add(pagerFragment);
            }
        }

        if (tabList.contains(Constants.TabIndex.SEATS_TAB_INDEX)) {
            mIsSeatTabAvailble = true;
            if (!tabList.contains(Constants.TabIndex.REAR_TAB_INDEX)) {
                mSeatsTabIndex = Constants.TabIndex.REAR_TAB_INDEX;
            } else {
                mSeatsTabIndex = Constants.TabIndex.SEATS_TAB_INDEX;
            }

            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                WlPagerFragment pagerFragment = new WlPagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(mContext,
                        ResourceConstants.SEAT_TAB));
                pagerFragment.setFragment(ClimateSeatBaseFragment.newInstance());
                mWlPagerFragments.add(pagerFragment);
            } else {
                PagerFragment pagerFragment = new PagerFragment();
                pagerFragment.setFragmentTabName(Util.getStringResource(mContext,
                        ResourceConstants.SEAT_TAB));
                pagerFragment.setFragment(ClimateSeatBaseFragment.newInstance());
                mPagerFragments.add(pagerFragment);
            }
        }

        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mWlPageGroupViewFragment.setPagerFragments(mWlPagerFragments);
            mWlPageGroupViewFragment.setTabHighlightWidth((int) (getResources()
                    .getDimension(R.dimen.tab_highlight_width) / getResources()
                    .getDisplayMetrics().density));
            mWlPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
            if (mIsSingleTab) {
                mWlPageGroupViewFragment.setMultiPagerTabVisibility(false);
            } else {
                mWlPageGroupViewFragment.setMultiPagerTabVisibility(true);
            }
            getChildFragmentManager().beginTransaction().replace(R.id.pgv_holder,
                    mWlPageGroupViewFragment).commit();
        } else {
            mPageGroupViewFragment.setTabHighlightWidth((int) (getResources()
                    .getDimension(R.dimen.tab_highlight_width) / getResources()
                    .getDisplayMetrics().density));
            mPageGroupViewFragment.setPagerFragments(mPagerFragments);
            mPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
            if (mIsSingleTab) {
                mPageGroupViewFragment.setMultiPagerTabVisibility(false);
            } else {
                mPageGroupViewFragment.setMultiPagerTabVisibility(true);
            }
            getChildFragmentManager().beginTransaction().replace(R.id.pgv_holder,
                    mPageGroupViewFragment).commit();

            /*
             * To enable and disable rear tabs.
             */
            updateRearTab(mClimateMainPresenter.getFrontHvacPowerStatus());
        }
        getChildFragmentManager().executePendingTransactions();

        /*
         * Updating the page index to service.*/
        mClimateMainPresenter.updatePageIndex(mCurrentSelectedIndex);

        /*
         * Adding page change listener.*/
        addListener();

        TraceLog.exitLog();
    }

    /**
     *  @brief Method to add loading screen.
     */
    public void loadScreen() {
        Fragment climateLoading = ClimateLoadingViewFragment.newInstance();
        getChildFragmentManager()
                .beginTransaction()
                .replace(R.id.pgv_holder, climateLoading, ClimateLoadingViewFragment.class
                .getSimpleName()).commit();
    }

    /**
     * @brief Method to update the service connection to the sub page.
     */
    @Override
    public void updateServiceConnection() {
        TraceLog.entryLog();
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mWlPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
        } else {
            mPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
        }
        getChildFragmentManager().executePendingTransactions();

        /**
         * @brief updating the page on service re-connect.
         */
        if (mCurrentSelectedIndex == Constants.TabIndex.FRONT_TAB_INDEX
                && mFrontBaseFragment != null) {
            mFrontBaseFragment.onServiceConnected();
        }
        if (mClimateMainPresenter.isPowerStatusChanged()) {
            mClimateMainPresenter.updateNewPowerChange();
            TraceLog.log(Log.INFO, TAG, "Power change");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_MAIN_FRAG_POWER_STAT, "Power change");
        } else  {
            TraceLog.log(Log.INFO, TAG, "No power change");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_MAIN_FRAG_POWER_STAT, "No Power change");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check page already loaded in fragment manager or not.
     * @return Loaded or not.
     */
    @Override
    public boolean isPageLoaded() {
        boolean isLoaded;
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            isLoaded = mWlPagerFragments.size() > Constants.DEFAULT_INDEX_VALUE;
        } else {
            isLoaded = mPagerFragments.size() > Constants.DEFAULT_INDEX_VALUE;
        }
        return isLoaded;
    }

    /**
     * @brief Method to update the tab selection.
     * @param data : Status of Climate.
     */
    @Override
    public void updateRearTab(int data) {
        TraceLog.log(Log.INFO, TAG, "UpdateRearTab data " + data);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_REAR, data);
        if (data == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || data == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || data == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || data == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            if (mPageGroupViewFragment != null && mIsRearTabAvailable && mRearTabIndex == Constants
                    .TabIndex.REAR_TAB_INDEX) {
                rearUpdateHandler(true);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "mPageGroupViewFragment null");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_PAGEGROUP_FRAGMENT_NULL);
            }
        } else {
            if (mPageGroupViewFragment != null && isAdded()
                    && mIsRearTabAvailable
                    && mRearTabIndex == Constants.TabIndex.REAR_TAB_INDEX
                    && data == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                int currentIndex = mPageGroupViewFragment.getCurrentPageIndex();
                if (currentIndex == Constants.TabIndex.REAR_TAB_INDEX) {
                    TraceLog.log(Log.DEBUG, TAG, "Staying in rear tab");
                    mHandlerTimer.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "set rear to disabled");
                            mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_TAB_DISABLED);
                            enableorDisableRearTab(false);
                        }
                    }, DELAY_TO_SWITCH_TAB);

                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "Switch to Front tab");
                            mLogUtility.info(Constants.LOG_CLIMATE_HMI_SWITCH_TO_FRONT_TAB);
                            mPageGroupViewFragment.switchTab(Constants.TabIndex.FRONT_TAB_INDEX);
                        }
                    });

                } else {
                    rearUpdateHandler(false);
                    TraceLog.log(Log.INFO, TAG, "Rear Tab state set to disabled");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_TAB_DISABLED);
                }
                TraceLog.log(Log.DEBUG, TAG, "Rear index is  : " + currentIndex);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_TAB_INDEX_IS, currentIndex);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "Rear tab not present");
            }
        }
    }

    /**
     * @brief Method add the page change listener.
     */
    private void addListener() {
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mWlPageGroupViewFragment.addOnPageChangeListener(position -> {
                mCurrentSelectedIndex = position;
                Intent intent = getActivity().getIntent();
                intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX,
                        String.valueOf(mCurrentSelectedIndex));
                mClimateMainPresenter.updatePageIndex(mCurrentSelectedIndex);
            });
        } else {
            mPageGroupViewFragment.addOnPageChangeListener(position -> {
                mCurrentSelectedIndex = position;
                Intent intent = getActivity().getIntent();
                intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX,
                        String.valueOf(mCurrentSelectedIndex));
                mClimateMainPresenter.updatePageIndex(mCurrentSelectedIndex);
            });
        }
    }

    /**
     * @brief Method to update the page come from short cut.*/
    public void updateNewIntentPage(String data) {
        int selectedIndex = extractTabIndex(data);

        TraceLog.log(Log.DEBUG, Constants.TAG,
                "Change screen position" + selectedIndex);
        mLogUtility.debug(Constants.LOG_CURRENT_CHANGE_SCREEN, selectedIndex);


        if (selectedIndex != mCurrentSelectedIndex) {
            mCurrentSelectedIndex = selectedIndex;
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mWlPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
            } else {
                mPageGroupViewFragment.switchTab(mCurrentSelectedIndex);
            }
        } else {
            TraceLog.log(Log.DEBUG, TAG, " Selected page is "
                    + "on the screen no need to change.");
        }
    }

    /**
     * @brief Method to initialize Fragments.
     */
    public void initialize() {
        TraceLog.log(Log.INFO, TAG, "initiating Hvac service connection");
        mLogUtility.debug(Constants.LOG_INIT_HVAC_SERVICE_CONNECTION,
                "initiating Hvac service connection");
        mClimateMainPresenter.initialize(getContext());
    }

    /**
     * @brief Method to de initialization of instance.
     */
    public void deInitialization() {
        TraceLog.log(Log.INFO, TAG, "initiating Hvac service dis connection");
        mLogUtility.info(Constants.LOG_INIT_HVAC_SERVICE_DISCONNECTION,
                "initiating Hvac service dis connection");
        mClimateMainPresenter.unBindService(getContext());
    }

    /**
     * @brief Method to handel activity bundle extra value.*/
    private int extractTabIndex(String value) {
        int indexValue = Constants.TabIndex.FRONT_TAB_INDEX;
        if (value != null) {
            switch (value) {
                case Constants.TabIndexStr.FRONT_TAB_INDEX:
                    indexValue = Constants.TabIndex.FRONT_TAB_INDEX;
                    break;

                case Constants.TabIndexStr.REAR_TAB_INDEX:
                    indexValue = Constants.TabIndex.REAR_TAB_INDEX;
                    break;

                case Constants.TabIndexStr.SEATS_TAB_INDEX:
                    if (!mIsSeatTabAvailble) {
                        indexValue = Constants.TabIndex.FRONT_TAB_INDEX;
                        TraceLog.log(Log.WARN, TAG, "front" + indexValue);
                    } else {
                        if (mIsRearTabAvailable) {
                            indexValue = Constants.TabIndex.SEATS_TAB_INDEX;
                            TraceLog.log(Log.WARN, TAG, "seat" + indexValue);
                        } else {
                            indexValue = Constants.TabIndex.REAR_TAB_INDEX;
                            TraceLog.log(Log.WARN, TAG, "rear" + indexValue);

                        }
                    }
                    break;

                default:
                    indexValue = Constants.TabIndex.FRONT_TAB_INDEX;
            }
        }
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_TAB_INDEX, "Value" + value + "indexValue"
                + indexValue);
        return indexValue;
    }

    /**
     * @brief Method to update RootView.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "OnConfig Changed");
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (mFrontTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mWlPageGroupViewFragment.setTabTitleAt(mFrontTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.FRONT_TAB));
            }
            if (mRearTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mWlPageGroupViewFragment.setTabTitleAt(mRearTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.REAR_TAB));
            }
            if (mSeatsTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mWlPageGroupViewFragment.setTabTitleAt(mSeatsTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.SEAT_TAB));
            }
        } else {
            if (mFrontTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mPageGroupViewFragment.setTabTitleAt(mFrontTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.FRONT_TAB));
            }
            if (mRearTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mPageGroupViewFragment.setTabTitleAt(mRearTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.REAR_TAB));
            }
            if (mSeatsTabIndex != Constants.TabIndex.INVALID_TAB_INDEX) {
                mPageGroupViewFragment.setTabTitleAt(mSeatsTabIndex,
                        Util.getStringResource(getContext(), ResourceConstants.SEAT_TAB));
            }
        }

        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (isAdded() && mWlPageGroupViewFragment != null) {
                mWlPageGroupViewFragment.updateViewPager();
            }
        } else {
            if (isAdded() && mPageGroupViewFragment != null) {
                TraceLog.log(TAG, "update view pager");
                mPageGroupViewFragment.updateViewPager();
            }
        }
    }

    /**
     * @brief Method to update rear tab
     * @param enable :status of rear tab
     */
    private void enableorDisableRearTab(boolean enable) {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_ENABLEORDISABLE, enable + "seatTab" + mIsSeatTabAvailble);
        TraceLog.log(Log.INFO, TAG, "seatTab" + mIsSeatTabAvailble);
        mPageGroupViewFragment.setTabState(Constants.TabIndex.REAR_TAB_INDEX, enable);
        mPagerFragments.get(Constants.TabIndex.REAR_TAB_INDEX).setPageStatus(enable);
        View view = mPagerFragments.get(Constants.TabIndex.REAR_TAB_INDEX).getFragment().getView();
        if (view != null) {
            FrameLayout layout = view.findViewById(R.id.rear_base_holder);
            if (layout != null) {
                if (enable) {
                    layout.setVisibility(View.VISIBLE);
                    mPageGroupViewFragment.setMultiPagerTabVisibility(true);

                } else {
                    mLogUtility.info(Constants.LOG_CLIMATE_REAR_INVISIBLE, enable);
                    layout.setVisibility(View.INVISIBLE);
                    if (!mIsSeatTabAvailble) {
                        mLogUtility.info(Constants.LOG_CLIMATE_REAR_INVISIBLE, "Swipe disabled" + mIsSeatTabAvailble);
                        TraceLog.log(Log.INFO, TAG, "Swipe disabled" + mIsSeatTabAvailble);
                        mPageGroupViewFragment.setMultiPagerTabVisibility(true, false);
                    }
                    TraceLog.log(Log.INFO, TAG, "Rear invisible:");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to post rear tab update
     * @param status status of rear tab
     */
    private void rearUpdateHandler(boolean status) {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                enableorDisableRearTab(status);
            }
        });
    }

    /**
     * @brief Overridden method to handle fragment pause.
     */
    @Override
    public void onDestroy() {
        deInitialization();
        super.onDestroy();
        TraceLog.log(Log.WARN, TAG, "initiating Hvac service dis connectiononDestroy");
    }

}
