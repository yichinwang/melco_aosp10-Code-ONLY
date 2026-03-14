/**
 * @file      CarPlayRecentWidgetFragment.java
 * @brief     RecentWidgetFragment extending MeaaFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Christin Chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.CarPlayRecentWidgetAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * RecentWidgetFragment to display the recent call list in Phone widget
 */
public class CarPlayRecentWidgetFragment extends MeaaFragment implements IProfileDetailsView,
        CarPlayRecentWidgetAdapter.CarPlayRecentWidgetAdapterItemClickListener, IRootUpdater, ICpWidgetView {
    /**
     * Ui components
     */
    private RecyclerView mRecyclerViewRecentList;
    private RelativeLayout mTextViewNoRecentHolder;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of RecentWidgetAdapter.
     */
    private CarPlayRecentWidgetAdapter mCarPlayRecentWidgetAdapter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of integer to store parent width
     */
    private int mParentHeight;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * @brief Default constructor.
     */
    public CarPlayRecentWidgetFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                CarPlayRecentWidgetFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment create event
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        super.onCreate(savedInstance);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mScreenSize = PhoneUtilities.getScreenSize(getContext());
    }

    /**
     * @brief Overridden method to handle fragment destroy event
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        super.onDestroy();
        mDeviceDetailsPresenter = null;
        mPhoneBookPresenter = null;
        mFragmentLog = null;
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
        View view = inflater.inflate(R.layout.fragment_recent_widget, container,
                false);
        TextView textViewNoRecent = view.findViewById(R.id.text_view_widget_no_recent_message);
        mTextViewNoRecentHolder = view.findViewById(R.id.relative_layout_widget_no_recent_message_holder);
        textViewNoRecent.setText(PhoneUtilities.getResourceString(getContext(), PhoneStringConstants.PhoneWidget
                .NO_RECENTS));
        setActiveStatus(true);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneRecentWidgetFragment) {
            mParentHeight = ((PhoneRecentWidgetFragment) parentFragment).getParentHeight();
        }

        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_SET_WIDTH_HEIGHT,
                new Integer[]{PhoneHmiConstants.CONSTANT_ZERO, mParentHeight});

        List<RecentData> recentDataList = mPhoneBookPresenter.getCpRecentList();
        int recentCount = recentDataList.size();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentListCountOnCreate:" + recentCount);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_CREATE_RECENT_LIST, recentCount);
        mRecyclerViewRecentList = view.findViewById(R.id.recycler_view_widget_recent_list);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.VERTICAL, false);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CRWF onCreate mParentHeight -:" + mParentHeight);
        WidgetItemDecorator widgetItemDecoration;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            WidgetSpacingDecorator widgetGridItemDecoration
                    = new WidgetSpacingDecorator(PhoneHmiConstants.RECENT_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE,
                    PhoneHmiConstants.RECENT_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE);
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mCarPlayRecentWidgetAdapter = new CarPlayRecentWidgetAdapter(getContext(),
                        recentDataList, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        : recentCount,
                        this, R.layout.item_widget_recent_list_one_forth);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
                mRecyclerViewRecentList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT_25_25,
                        GridLayoutManager.VERTICAL, false));
                mCarPlayRecentWidgetAdapter.setHeight(mParentHeight);
            } else {
                mCarPlayRecentWidgetAdapter = new CarPlayRecentWidgetAdapter(getContext(),
                        recentDataList, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        : recentCount,
                        this, R.layout.item_widget_recent_list);
                mRecyclerViewRecentList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT,
                        GridLayoutManager.VERTICAL, false));
                mCarPlayRecentWidgetAdapter.setHeight(mParentHeight);
            }
            mRecyclerViewRecentList.addItemDecoration(widgetGridItemDecoration);
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCarPlayRecentWidgetAdapter = new CarPlayRecentWidgetAdapter(getContext(),
                    recentDataList, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    : recentCount,
                    this, R.layout.item_widget_recent_list);
            widgetItemDecoration = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.RECENT_SEPARATOR_WIDTH);
            mRecyclerViewRecentList.setLayoutManager(layoutManager);
            mRecyclerViewRecentList.addItemDecoration(widgetItemDecoration);
        }  else {
            mCarPlayRecentWidgetAdapter = new CarPlayRecentWidgetAdapter(getContext(),
                    recentDataList, recentCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    : recentCount,
                    this, R.layout.item_widget_recent_list);
            widgetItemDecoration = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.RECENT_SEPARATOR_WIDTH);
            mRecyclerViewRecentList.setLayoutManager(layoutManager);
            mRecyclerViewRecentList.addItemDecoration(widgetItemDecoration);
        }
        BounceViewHelper.addRecyclerView(mRecyclerViewRecentList);
        mRecyclerViewRecentList.setAdapter(mCarPlayRecentWidgetAdapter);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        setRecentList(recentDataList);
        mPhoneBookPresenter.addCpWidgetListener(this);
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
        setActiveStatus(false);
        mPhoneBookPresenter.removeCpWidgetListener(this);
        mDeviceDetailsPresenter.removeProfileDeviceView(this);

        mCarPlayRecentWidgetAdapter.resetItemClickListener();
        mRecyclerViewRecentList.setAdapter(null);
        mRecyclerViewRecentList = null;
        mTextViewNoRecentHolder = null;
        TraceLog.exitLog();
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CRWF set isActive : " + isActive);
        TraceLog.exitLog();
    }


    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CRWF get isActive : " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Method to set the recent list in the widget if any present.
     * @param recentDataList : Recent data list
     */
    private void setRecentList(List<RecentData> recentDataList) {
        TraceLog.entryLog();
        int recentCount = recentDataList.size();
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_SET_RECENT_LIST_RECENT_COUNT, recentCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setRecentList recentCount"
                + recentCount);
        if (recentCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
            mRecyclerViewRecentList.setVisibility(View.GONE);
            mTextViewNoRecentHolder.setVisibility(View.VISIBLE);
        } else {
            mRecyclerViewRecentList.setVisibility(View.VISIBLE);
            mTextViewNoRecentHolder.setVisibility(View.GONE);
            mCarPlayRecentWidgetAdapter.setRecentsListCount(recentCount);
            mCarPlayRecentWidgetAdapter.updateRecentList(recentDataList);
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
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            mLogUtility.warn(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ATTACH_INVALID_CONTEXT);
        }
    }

    /**
     * @brief Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_ON_ROOT_VIEW_UPDATE_ENTRY);
        if (mCarPlayRecentWidgetAdapter != null) {
            mCarPlayRecentWidgetAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        // Do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        // Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : Avrcp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        // Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param status :  Projection status.
     * @param deviceId :  Paired device details.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        if (projectionType == DeviceConstants.PROFILE_CAR_PLAY
                && status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            setRecentList(mPhoneBookPresenter.getCpRecentList());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when an item is clicked.
     * @param position : Item position in list
     */
    @Override
    public void onCarPlayRecentWidgetItemClicked(int position) {
        TraceLog.entryLog();
        int type = PhoneHmiConstants.CP_CALL_INDEX_ZERO; // Zero for recent call
        int row = position + PhoneHmiConstants.CP_CALL_INDEX_ONE;
        mPhoneBookPresenter.startCpPhoneCallFromWidget(type, row);
        mLogUtility.info(PhoneHmiLogIds.CRWF_ITEM_CLICKED, "type-" + type + "row- " + row);
        TraceLog.exitLog();
    }

    @Override
    public void notifyCpRecentListChanged() {
        TraceLog.entryLog();
        setRecentList(mPhoneBookPresenter.getCpRecentList());
        mLogUtility.info(PhoneHmiLogIds.CRWF_NOTIFY_CP_RECENT);
        TraceLog.exitLog();
    }
}
