/**
 * @file      RecentWidgetFragment.java
 * @brief     RecentWidgetFragment extending MeaaFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneRecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.WidgetItemDecorator;
import com.mitsubishielectric.ahu.app.phone.WidgetSpacingDecorator;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.RecentWidgetAdapter;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;


/**
 * RecentWidgetFragment to display the recent call list in Phone widget
 */
public class RecentWidgetFragment extends MeaaFragment implements IRecentListItemListener,
        IRecentsView, RecentWidgetAdapter.RecentWidgetAdapterItemClickListener, IRootUpdater {
    /**
     * Ui components
     */
    private RecyclerView mRecyclerViewRecentList;
    private RelativeLayout mTextViewNoRecentHolder;
    private FrameLayout mBlankLayout;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentPresenter;

    /**
     * Device address.
     */
    private String mDeviceId;

    /**
     * Instance of RecentWidgetAdapter.
     */
    private RecentWidgetAdapter mRecentWidgetAdapter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable used for storing recents list count.
     */
    private int mRecentsListCount;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of integer to store parent width
     */
    private int mParentWidth = PhoneHmiConstants.CONSTANT_ZERO;

    /**
     * Instance of integer to store parent width
     */
    private int mParentHeight = PhoneHmiConstants.CONSTANT_ZERO;

    /**
     * Instance of Timer.
     */
    private Timer mTimer;

    /**
     * Instance of Timertask.
     */
    private TimerTask mTimerTask;

    /**
     * @brief Default constructor.
     */
    public RecentWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                RecentWidgetFragment.class.getSimpleName());
    }

    /**
     * @brief Overridden method to handle fragment create event
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();
        super.onCreate(savedInstance);
        mFragmentLog.logOnCreate();
        mRecentPresenter = RecentsPresenter.getInstance(getContext());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment onDestroy event
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        mRecentPresenter = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        setActiveStatus(true);
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        View view = inflater.inflate(R.layout.fragment_recent_widget, container,
                false);
        mScreenSize = PhoneUtilities.getScreenSize(getContext());
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_CREATE_RECENT_LIST, mScreenSize);
        mTextViewNoRecentHolder = view.findViewById(R.id.relative_layout_widget_no_recent_message_holder);
        TextView textViewNoRecent = view.findViewById(R.id.text_view_widget_no_recent_message);
        textViewNoRecent.setText(PhoneUtilities.getResourceString(getContext(), PhoneStringConstants.PhoneWidget
                .NO_RECENTS));

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneRecentWidgetFragment) {
            mParentHeight = ((PhoneRecentWidgetFragment) getParentFragment()).getParentHeight();
            mParentWidth = ((PhoneRecentWidgetFragment) parentFragment).getParentWidth();
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_SET_WIDTH_HEIGHT,
                new Integer[]{mParentWidth, mParentHeight});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "RecentWidget parent width & height: " + mParentWidth + ", " + mParentHeight);

        mRecyclerViewRecentList = view.findViewById(R.id.recycler_view_widget_recent_list);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.VERTICAL, false);
        int recentCount = getRecentsListCount();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentListCountOnCreate:" + recentCount);
        WidgetItemDecorator widgetItemDecorator = null;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mRecentWidgetAdapter = new RecentWidgetAdapter(getContext(),
                        this, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        : recentCount,
                        this, R.layout.item_widget_recent_list_one_forth);
                mRecentWidgetAdapter.setHeight(mParentHeight);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
            } else {
                mRecentWidgetAdapter = new RecentWidgetAdapter(getContext(),
                        this, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        : recentCount,
                        this, R.layout.item_widget_recent_list);
            }
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mRecentWidgetAdapter = new RecentWidgetAdapter(getContext(),
                    this, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    : recentCount,
                    this, R.layout.item_widget_recent_list);
            widgetItemDecorator = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.RECENT_SEPARATOR_WIDTH);
        }  else {
            mRecentWidgetAdapter = new RecentWidgetAdapter(getContext(),
                    this, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    : recentCount,
                    this, R.layout.item_widget_recent_list);
            if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
                widgetItemDecorator = new WidgetItemDecorator(getContext(),
                        PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                        PhoneHmiConstants.FAV_LIST_ITEM_DECORATOR_HEIGHT);
            } else {
                widgetItemDecorator = new WidgetItemDecorator(getContext(),
                        PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                        PhoneHmiConstants.RECENT_SEPARATOR_WIDTH);
            }
        }

        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mRecyclerViewRecentList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT_25_25,
                        GridLayoutManager.VERTICAL, false));
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
            } else {
                mRecyclerViewRecentList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT,
                        GridLayoutManager.VERTICAL, false));
            }
            WidgetSpacingDecorator gridItemDecoration
                    = new WidgetSpacingDecorator(PhoneHmiConstants.RECENT_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE,
                    PhoneHmiConstants.RECENT_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE);
            mRecyclerViewRecentList.addItemDecoration(gridItemDecoration);
        } else {
            mRecyclerViewRecentList.setLayoutManager(layoutManager);
            mRecyclerViewRecentList.addItemDecoration(widgetItemDecorator);
        }
        BounceViewHelper.addRecyclerView(mRecyclerViewRecentList);
        mRecyclerViewRecentList.setAdapter(mRecentWidgetAdapter);
        mRecentPresenter.addView(this);
        if (PhoneUtilities.isTenPointOneLVariant(getActivity())) {
            mBlankLayout = view.findViewById(R.id.blank_layout);
            hideView();
        }
        setRecentList(getRecentsListCount());
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        if (mRecentPresenter != null) {
            mRecentPresenter.removeView(this);
        }
        setActiveStatus(false);
        mRecentWidgetAdapter.resetItemClickListener();
        mRecentWidgetAdapter.resetRecentListItemListener();
        mRecyclerViewRecentList.setAdapter(null);
        mRecyclerViewRecentList = null;
        mTextViewNoRecentHolder = null;
        mBlankLayout = null;
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    private void hideView() {
        TraceLog.entryLog();
        //CACAQ-9640
        if (mParentWidth == PhoneHmiConstants.CONSTANT_ZERO) {
            //all views are hidden
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth zero views hidden ");
            mBlankLayout.setVisibility(View.VISIBLE);
        } else {
            //Single Call View visible
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth available views shown ");
            mBlankLayout.setVisibility(View.GONE);
        }
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + isActive);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_RECENT_SET_ACTIVE_STATUS, isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_RECENT_GET_ACTIVE_STATUS, mIsActive);
        return mIsActive;
    }

    /**
     * @brief Method to set the recent list in the widget if any present.
     * @param recentCount : recent list count
     */
    private void setRecentList(int recentCount) {
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_SET_RECENT_LIST_RECENT_COUNT, recentCount);
        TraceLog.entryLog();
        getActivity().runOnUiThread(() -> {
            if (mRecyclerViewRecentList != null && mTextViewNoRecentHolder != null) {
                if (recentCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    mRecyclerViewRecentList.setVisibility(View.GONE);
                    mTextViewNoRecentHolder.setVisibility(View.VISIBLE);
                } else {
                    mRecyclerViewRecentList.setVisibility(View.VISIBLE);
                    mTextViewNoRecentHolder.setVisibility(View.GONE);
                    mRecentWidgetAdapter.setRecentsListCount(recentCount);
                    mRecentWidgetAdapter.notifyDataSetChanged();
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData: Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsData(int index, String deviceId) {
        return mRecentPresenter.getRecentData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single missed recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData: Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsMissedCallData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentPresenter.getRecentMissedCallData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single outgoing recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData: Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsOutGoingCallData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentPresenter.getRecentOutGoingCallData(index, deviceId);
    }

    /**
     * @brief Method used for fetching the single incoming recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData: Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsInComingCallData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentPresenter.getRecentIncomingCallData(index, deviceId);
    }

    /**
     * @brief Method used for getting recents list count.
     * @return int: Returns the recent list count.
     */
    @Override
    public int getRecentsListCount() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_GET_RECENT_LIST_COUNT_ENTRY, mDeviceId);
        if (mRecentPresenter != null) {
            mRecentsListCount = mRecentPresenter.getRecentsListCount(mDeviceId);
        }
        TraceLog.exitLog();
        return mRecentsListCount;
    }

    /**
     * @brief Method invoked when an item is clicked.
     * @param index : Item position in list
     * @param deviceId : Bluetooth device address
     */
    @Override
    public void onRecentItemClicked(int index, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param position : current position.
     */
    @Override
    public void onTouch(int position) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying pbap status change from RecentsPresenter to
     *        RecentsFragment.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_PBAP_STATE_CHANGED_ENTRY);
        Thread serviceAccessThread = new Thread(() -> {
            String activeDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
            if (activeDeviceId != null  && deviceData != null && deviceData.getDeviceId() != null
                    && deviceData.getDeviceId().equals(activeDeviceId)) {
                mRecentsListCount = mRecentPresenter.getRecentsListCount(deviceData.getDeviceId());
                setRecentList(mRecentsListCount);
            }
        });
        serviceAccessThread.start();
        try {
            serviceAccessThread.join();
        } catch (InterruptedException exception) {
            mLogUtility.error(PhoneHmiLogIds.PR_WIDGET_PBAP_STATE_CHNGED_THREAD_INTERRUPT_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog("FavWidgetFrgmnt PBAP state chnged Thread Exception", exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_NOTIFY_RECENTS_LIST_CHANGED_ENTRY, deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyRecentsListChanged : " + deviceId);
        if (mDeviceId != null) {
            if (mDeviceId.equals(deviceId)) {
                setRecentList(recentListSize);
                getRecentsListCount();
                if (mTimer == null) {
                    startTimer();
                }
            } else  {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "available_active_device_id mDevice : " + mDeviceId);
                mLogUtility.info(
                        PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_NOTIFY_RECENTS_LIST_AVAIL_ACTIVE_DEVICE_ID,
                        mDeviceId);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {

    }

    /**
     * @brief This method will be invoked when active phone change is received from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        mDeviceId = deviceId;
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_ENTRY, deviceId);
        setRecentList(getRecentsListCount());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing
    }

    /**
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Method invoked when an item is clicked.
     * @param position : Item position in list
     */
    @Override
    public void onRecentWidgetItemClicked(int position) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_ENTRY);
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceID :" + mDeviceId);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_DEVICE_ID,
                mDeviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mRecentsListCount :" + mRecentsListCount);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_RECENT_LIST_COUNT,
                mRecentsListCount);
        if (mRecentsListCount != PhoneHmiConstants.NO_CONTACTS_COUNT) {
            RecentData recentData = mRecentPresenter.getRecentData(position, mDeviceId);
            String number = recentData.getRecentContactNumber();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "number :" + number);
            ((PhoneRecentWidgetFragment) getParentFragment()).dialNumber(number);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_NUMBER,
                    number, Log.INFO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
    }

    /**
     * @param deviceId : Represents the device id.
     * @brief This callback is notified when recent list count is zero.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceId != null) {
            //The below condition checks whether the active deviceid is equals to
            // recieve deviceId and then displays no recent
            if (mDeviceId.equals(deviceId)) {
                setRecentList(getRecentsListCount());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recieved deviceID: " + deviceId);
                mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_NOTIFY_ZERO_RECENT_RCVD_ID, deviceId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "available active deviceID: " + mDeviceId);
                mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_NOTIFY_ZERO_RECENT_AVAIL_ACTIVE_ID, mDeviceId);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : Instance of Context
     * @brief Fragment life cycle method
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ATTACH_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ATTACH_INVALID_CONTEXT);
        }
    }

    /**
     * @brief Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ROOT_VIEW_UPDATE_ENTRY);
        if (mRecentWidgetAdapter != null) {
            mRecentWidgetAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @breif This method is to update emergency numbers when list is changed.
     * @param emergencyNumbers : represents changed emergency numbers.
     */
    public void updateEmergencyNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_UPDATE_EMERGENCY_NUMBER_CHANGED_ENTRY);
        if (emergencyNumbers != null && mRecentWidgetAdapter != null) {
            mRecentWidgetAdapter.setEmergencyNumbers(emergencyNumbers);
            mRecentWidgetAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for starting timer.
     */
    private void startTimer() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_START_TIMER);
        stopTimer();
        mTimer = new Timer();
        mTimerTask = new TimerTask() {
            @Override
            public void run() {
                FragmentActivity parentActivity = getActivity();
                if (parentActivity != null) {
                    parentActivity.runOnUiThread(() -> {
                        if (mRecentWidgetAdapter != null) {
                            mRecentWidgetAdapter.notifyDataSetChanged();
                        }
                    });
                }
            }
        };
        // Repeat the same runnable code block again within one minute for updating recent list.
        mTimer.schedule(mTimerTask, PhoneHmiConstants.ZERO_MILLI_SECONDS,
                PhoneHmiConstants.SIXTY_THOUSAND_MILLI_SECONDS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for stopping timer.
     */
    private void stopTimer() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_STOP_TIMER);
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        if (mTimerTask != null) {
            mTimerTask.cancel();
            mTimerTask = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle onResume event
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        if (mRecentWidgetAdapter != null) {
            if (mRecentWidgetAdapter.getItemCount() > PhoneHmiConstants.DEFAULT_ZERO) {
                startTimer();
            }
        }
    }

    /**
     * @brief Overridden method to handle onPause event
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        stopTimer();
    }

    /**
     * @brief Method to refresh recent list
     */
    public void refreshList() {
        if (mRecentWidgetAdapter != null) {
            mRecentWidgetAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method to update dial feature in recent list
     */
    public void dialupdate() {
        if (mRecentWidgetAdapter != null) {
            boolean isDialEnable = mRecentWidgetAdapter.getDialStatus();
            boolean adapterDialStatus = mRecentWidgetAdapter.getAdapterDialStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "isDialEnable : " + isDialEnable
                            + " adapterDialStatus : " + adapterDialStatus);
            mLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CALL_STATUS_ENABLED, isDialEnable);
            mLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_ADAPTER_STATUS, adapterDialStatus);
            //Refresh recent widget and check dial status
            if (isDialEnable != adapterDialStatus) {
                refreshList();
                mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_REFRESH_LIST_TRIGGERED);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "isDialEnable and adapterDialStatus values are same");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.RLF_CSC_CALLDATA_LIST_OR_MCNTCT_ADPTR_VALUE_NULL);
        }
    }
}
