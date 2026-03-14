/**
 * @file        WiFiListFragment.java
 * @brief       Class to load available WiFi list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.adapter.WifiListAdapter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to load available WiFi list and update it
 */
public class WiFiListFragment extends Fragment implements IWifiListItemClickListener,
        IWiFiDetailsView, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ScrollBarFragment.ScrollFragmentInteractionListener, View.OnClickListener {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Recycler view to implement WiFi list
     */
    private FastScrollRecyclerView mWiFiListRecyclerView;


    /**
     * Stores available WiFi list.
     */
    private List<WiFiData> mWiFiList;

    /**
     * Used for showing list scroller
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Stores WifiListAdapter instance;
     */
    private WifiListAdapter mWifiListAdapter;

    /**
     * Instance of ScrollBar Fragment
     */
    private ScrollBarFragment mScroll;

    /**
     * Instance of device screen size
     */
    private boolean mScreenSize;

    /**
     * Instance of device screen size
     */
    private boolean mIsTenpointOneP;


    private LinearLayout mWifiSignalHeader;
    private TextView mSsidtextview;
    private TextView mSignalStrengthTextView;
    private LinearLayout mMainLayout;


    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = WifiClientSettingsHmiConstants.INVALID_POSITION;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = WifiClientSettingsHmiConstants.DEFAULT_LIST_START_POSITION;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of Scrollbar framelayout
     */
    private FrameLayout mFrameLayout;

    /**
     * Instance of IWiFiDetailsPresenter
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;


    /**
     *  Default Constructor
     */
    public WiFiListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of WiFiListFragment
     * @return  mWiFiListFragment: instance of WiFiListFragment
     */
    public static WiFiListFragment newInstance() {
        WiFiListFragment mWiFiListFragment = new WiFiListFragment();
        return mWiFiListFragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *     view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                          onSaveInstanceState(Bundle)
     * @return Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_wifi_list, container, false);
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mWiFiDetailsPresenter.addView(this);
        mWiFiListRecyclerView = view.findViewById(R.id.recycler_view_wifi_list);
        mMainLayout = view.findViewById(R.id.relative_layout_available_wifi_list);
        mFrameLayout = view.findViewById(R.id.frame_layout_wifi_list_scroll_container);
        mContext = view.getContext();
        mScreenSize = WifiClientSettingsUtilities.isEightPointFourOrTenPointOneVariant(mContext);
        mIsTenpointOneP = WifiClientSettingsUtilities.isTenPointOneP(mContext);
        mLinearLayoutManager = new LinearLayoutManager(mContext);
        mWiFiListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mListPageScrollerFragment = new ListPageScrollerFragment();
        mMainLayout.setOnClickListener(this);

        if (!mScreenSize) {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_wifi_list_scroll_container,
                            mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            mScroll = new ScrollBarFragment();
            if (mIsTenpointOneP) {
                // Do Nothing
            } else {
                mWifiSignalHeader = view.findViewById(R.id.layout_wifi_signal_header);
                mSsidtextview = view.findViewById(R.id.ssidtextview);
                mSignalStrengthTextView = view.findViewById(R.id.textview_signal_strength);
                mSsidtextview.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants.STRING_NETWORK_NAME));
                mSignalStrengthTextView.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants.STRING_SIGNAL_STRENGTH));
            }
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_CREATEVIEW,
                    WifiClientSettingsHmiConstants.TAG + "Adding ScrollFragment to the layout 8.4");
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_wifi_list_scroll_container,
                            mScroll).commit();
            mWiFiListRecyclerView.setFastScrollEnabled(false);
            mScroll.addScrollFragmentInteractionListener(this);
        }
        mWiFiList = mWiFiDetailsPresenter.getAvailableWiFiList();

        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mWiFiListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                mScrollDisplacement += verticalPosition;
                if (mScreenSize) {
                    mDisplacement = mScroll.onScrollComplete(recyclerView);
                    mScroll.updateUpDownVisibility(mLinearLayoutManager, mWiFiList.size());
                }
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_CREATEVIEW,
                        WifiClientSettingsHmiConstants.TAG + "mScrollDisplacement:" + mScrollDisplacement);
                if (mWifiListAdapter != null && mWifiListAdapter.getItemCount() > 0) {
                    if (mScreenSize) {
                        mScroll.updateUpDownVisibility(mLinearLayoutManager,
                                mWifiListAdapter.getItemCount());
                    } else {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mWifiListAdapter.getItemCount());
                    }
                }
            }
        });

        mWifiListAdapter = new WifiListAdapter(mContext, mWiFiList, this);
        mWiFiListRecyclerView.setAdapter(mWifiListAdapter);

        mWiFiListRecyclerView.getViewTreeObserver()
                .addOnGlobalLayoutListener(new WifiListLayoutListener());

        TraceLog.exitLog();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        WiFiDetailsPresenter.getInstance().subscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_LISTFrag onResume()->subscribeHkBackBtn",
                WifiClientSettingsHmiConstants.TAG + " WC WIFI_LISTFrag onResume()->subscribeHkBackBtn");
        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        WiFiDetailsPresenter.getInstance().unSubscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_LISTFrag onPause->UnsubscribeHKBackBtn",
                WifiClientSettingsHmiConstants.TAG + " WC WIFI_LISTFrag onPause->UnsubscribeHKBackBtn");
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *     the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.removeView(this);
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle WiFi option click event
     * @param wiFiData : details of wifi network
     */
    @Override
    public void onClickWiFiOption(WiFiData wiFiData) {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        WiFiOptionDialog wiFiOptionDialog = new WiFiOptionDialog(mContext, wiFiData);
        wiFiOptionDialog.showDialog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_LISTFrag onClickWiFiOption",
                WifiClientSettingsHmiConstants.TAG + "WC WIFI_LISTFrag onClickWiFiOption");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle WiFi list item click event
     * @param wiFiData : details of wifi network
     */
    @Override
    public void onClickWiFiList(WiFiData wiFiData) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_LISTFrag onClickWiFiList",
                WifiClientSettingsHmiConstants.TAG + "WC WIFI_LISTFrag onClickWiFiList");
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        if (wiFiData != null) {
            if (!wiFiData.getNetWorkConnectionStatus()) {
                String networkPassword = WifiClientSettingsHmiConstants.EMPTY_STRING;
                //Saved network password is passed to edit field, if the network is saved.
                if (wiFiData.getNetworkSavedStatus()) {
                    networkPassword = WiFiDetailsPresenter.getInstance()
                            .getNetworkCredentials(wiFiData.getNetworkName());
                    networkPassword = networkPassword.replace(
                            WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE, "");
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_NETWORKSTATUS_FALSE,
                            "getNetworkSavedStatus : false",
                            WifiClientSettingsHmiConstants.TAG + " getNetworkSavedStatus : false");
                }
                if (wiFiData.getNetWorkLevel() != WifiClientSettingsHmiConstants
                        .SignalStrength.SIGNAL_STRENGTH_INVALID) {
                    Bundle bundle = new Bundle();
                    bundle.putString("networkName", wiFiData.getNetworkName());
                    bundle.putString("networkPassword", networkPassword);
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_NETWORKSRTY,
                            WifiClientSettingsHmiConstants.TAG,
                            "wiFiData.getNetworkSecurity() in WLF: " + wiFiData.getNetworkSecurity());
                    bundle.putInt("networkSecurity", wiFiData.getNetworkSecurity());
                    PasswordEntryFragment passwordEntryFragment = new PasswordEntryFragment();
                    passwordEntryFragment.setArguments(bundle);
                    getActivity().getSupportFragmentManager().beginTransaction()
                            .add(android.R.id.content, passwordEntryFragment, "PasswordEntryFragment")
                            .commit();
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_NETWORKALREADY_CONNECTED);
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_WIFIDATA,
                    "wiFiData is null",
                    WifiClientSettingsHmiConstants.TAG + " wiFiData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle WiFi list clicks.
     * @param view : variable to hold view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        switch (view.getId()) {
            case R.id.mainLayout:
                mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_WIFIDATA_ONCLCK_MNLYT_RSHLD,
                        WifiClientSettingsHmiConstants.TAG + "UserInteraction_WiFiListFragment mainLayout reschedule");
                break;
            default:
                // Do Nothing
                break;
        }
    }

    /**
     * @brief Function used to fetch changed wifi list.
     * @param wiFiList : list of available wifi networks.
     */
    @Override
    public void availableWiFiListChanged(List<WiFiData> wiFiList) {
        TraceLog.entryLog();

        this.mWiFiList = new ArrayList<>(wiFiList);
        if (!mScreenSize) {
            if (mWifiListAdapter != null) {
                mWifiListAdapter.updateWiFiList(mWiFiList);
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_WIFILISTADAPTER,
                        "WifiListAdapter is null",
                        WifiClientSettingsHmiConstants.TAG + " WifiListAdapter is null");
            }
        } else {
            if (mWifiListAdapter != null) {
                mWifiListAdapter.updateWiFiList(mWiFiList);
                if (mIsTenpointOneP) {
                    // Do Nothing
                } else {
                    mWifiSignalHeader.setVisibility(View.VISIBLE);
                }
            } else {
                if (mIsTenpointOneP) {
                    // Do Nothing
                } else {
                    mWifiSignalHeader.setVisibility(View.INVISIBLE);
                }
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_WIFILISTADAPTER,
                        "WifiListAdapter is null",
                        WifiClientSettingsHmiConstants.TAG + " WifiListAdapter is null");
            }
        }

        if (!mScreenSize) {
            setScrollVisibility();
        } else {
            setScrollVisibilityEightPointFourOrTenPointOne();
        }

        mWifiListAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief The method to show Connection Delay Popup
     */
    @Override
    public void showConnectionDelayPopUp() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief The method to getting changed wifi status.
     * @param wifiEnableStatus : wifi enable status.
     */
    @Override
    public void onWiFiEnableStatusChanged(boolean wifiEnableStatus) {
        //Do Nothing.
    }

    /**
     * @brief Function used to notify wifi start scanning.
     */
    @Override
    public void wiFiScanStarted() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for notifying connection failure on incorrect
     *     password entry.
     */
    @Override
    public void onConnectionFailure() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check whether wifi authenticating ongoing or not
     * @param status : Status of wifi authenticating
     */
    @Override
    public void isAuthenticatingOngoing(boolean status) {
        TraceLog.entryLog();
        if (mWifiListAdapter != null) {
            mWifiListAdapter.setClickEventStatus(status);
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_ISAUTHENTICATING_WIIFLISTADAPTER_NULL,
                    "WifiListAdapter is null",
                    WifiClientSettingsHmiConstants.TAG + " WifiListAdapter is null");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onIsmSystemStateChangedtoTimed() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief The method used to check whether its from details view.
     */
    @Override
    public boolean isFromDetailsView() {
        return false;
    }

    /**
     * @brief The method to dismiss Connection Delay Popup
     */
    @Override
    public void dismissConnectionDelayPopup() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled.
     * @param position :The last position up to which scrolling want to be done.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mScreenSize) {
            mWiFiListRecyclerView.scrollToPosition(position);
        } else {
            mWiFiListRecyclerView.stopScroll();
            mWiFiListRecyclerView.scrollBy(WifiClientSettingsHmiConstants.ScrollBarPosition
                    .START_POSITION, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is the Layout Listener class for Wifi list.
     */
    public class WifiListLayoutListener implements ViewTreeObserver.OnGlobalLayoutListener {

        /**
         * @brief method to be invoked when the global layout state or the visibility of views
         *     within the view tree changes
         */
        @Override
        public void onGlobalLayout() {
            TraceLog.entryLog();
            if (!mScreenSize) {
                mListPageScrollerFragment.initialize(mWiFiListRecyclerView.getHeight());
                if (mWifiListAdapter.getItemCount() > 0) {
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_ONGLOBAL_LAYOUT_ITEM_COUNT,
                            WifiClientSettingsHmiConstants.TAG + "Item Count " + mWifiListAdapter.getItemCount());
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_ONGLOBAL_LAYOUT_HGHT,
                            WifiClientSettingsHmiConstants.TAG + "Height " + mWiFiListRecyclerView.getHeight());
                    mWiFiListRecyclerView.calculatePageCount(mWifiListAdapter);
                }
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFILISTFRAGMENT_ONGLOBAL_LAYOUT,
                        WifiClientSettingsHmiConstants.TAG + "Adding global Listerners to recycle view for 8.4");
                int initialPosition = 0;
                if (mDisplacement > WifiClientSettingsHmiConstants.DEFAULT_LIST_START_POSITION) {
                    mScroll.initialize((int) mContext.getResources().getDimension(
                            R.dimen.device_settings_list_scrollbar), mDisplacement, mWiFiListRecyclerView);
                } else {
                    mScroll.initialize((int) mContext.getResources().getDimension(
                            R.dimen.device_settings_list_scrollbar), initialPosition, mWiFiListRecyclerView);
                    mDisplacement = initialPosition;
                }
                mWiFiListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method invoked when the list has been scrolled for eight point four
     *          and Ten Point One variant
     */
    private void  setScrollVisibilityEightPointFourOrTenPointOne() {
        TraceLog.entryLog();
        if (mScroll != null && mScroll.isAdded() && mWiFiListRecyclerView != null) {
            WifiListAdapter wifiListAdapter = (WifiListAdapter) mWiFiListRecyclerView
                    .getAdapter();
            if (wifiListAdapter != null && wifiListAdapter.getItemCount() > WifiClientSettingsHmiConstants
                    .NETWORK_LIST_COUNT_FOUR) {
                mScroll.changeScrollUpAndDownButtonsVisibility(true);
                mFrameLayout.setVisibility(View.VISIBLE);
                mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_SET_SCROLLBAR_FOR_SCREENSET2);
            } else {
                mScroll.changeScrollUpAndDownButtonsVisibility(false);
                mFrameLayout.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method invoked to check the scrollBar visibility.
     */
    private void setScrollVisibility() {
        TraceLog.entryLog();
        if (mListPageScrollerFragment.isAdded() && mWiFiListRecyclerView != null) {
            WifiListAdapter wifiListAdapter = (WifiListAdapter) mWiFiListRecyclerView
                    .getAdapter();
            if (wifiListAdapter != null && wifiListAdapter.getItemCount() > WifiClientSettingsHmiConstants
                    .NETWORK_LIST_COUNT_TWO) {
                mFrameLayout.setVisibility(View.VISIBLE);
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                mLogUtility.info(WifiClientSettingsLogIds.WC_LIST_SET_SCROLLBAR_FOR_SCREENSET1);
            } else {
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                mFrameLayout.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }
}
