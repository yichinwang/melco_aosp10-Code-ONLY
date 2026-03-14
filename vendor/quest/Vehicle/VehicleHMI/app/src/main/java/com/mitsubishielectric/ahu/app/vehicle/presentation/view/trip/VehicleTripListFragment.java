/**
 * @file       VehicleTripListFragment.java
 * @brief      VehicleTripListFragment loads view for list of trips.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripListPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IExternalKeyEvent;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief VehicleTripListFragment loads view for list of trips.
 */
public class VehicleTripListFragment extends Fragment implements IVehicleTripListView,
        VehicleTripListAdapter.ItemClickListener, IRootUpdater {

    /**
     * Reference to ExternalKeyInputs for SettingsListHolder.
     */
    private static IExternalKeyEvent sExternalKeyRefForSettingsListAdapter;

    /**
     * Instance of VehicleTripContainerFragment
     */
    private VehicleTripListPresenter mVehicleTripListPresenter =
            new VehicleTripListPresenter(this);

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Recycler View where the trips are listed.
     */
    private RecyclerView mTripListRecyclerView;

    /**
     * Instance of the layout where the recycler view is displayed.
     */
    private FrameLayout mVehicleTripView;

    /**
     * Instance of the Vehicle Trip List Adapter
     */
    private VehicleTripListAdapter mVehicleTripListAdapter;

    /**
     * Reference to Setting Detail List Items.
     */
    private ArrayList<Integer> mTripList;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mVehicleTripProperty;

    private Data mData = Data.getInstance();

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleMainFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        mData.setmVehicleTripListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        // View to inflate the layout for this fragment
        View vehicleTripListFragmentView = inflater.inflate(R.layout.fragment_vehicle_trip_list,
                container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripProperty = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

        mVehicleTripView = vehicleTripListFragmentView.findViewById(R.id.frame_layout_trip_list);
        loadTripList();

        exitLog();
        return vehicleTripListFragmentView;
    }

    /**
     * @brief Method to load trip list
     */
    public void loadTripList() {
        mVehicleTripListPresenter.loadTripList();
    }

    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        entryLog();
        super.onResume();
        updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mVehicleTripListPresenter.startObserver();
        exitLog();
    }

    /**
     * @brief Interface for Touch view.
     */
    @Override
    public void onTouchView() {
        entryLog();
        if (mData.getmVehicleTripListPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            mData.setmVehicleTripListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment
     */
    @Override
    public void onPause() {
        entryLog();
        mData.setmVehicleTripListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        mVehicleTripListPresenter.stopObserver();
        super.onPause();
        exitLog();
    }

    /**
     * @brief Method when called after on the trip list items.
     * @param view : View.
     * @param position : Trip List mIndex.
     */
    @Override
    public void onListClick(View view, int position) {
        entryLog();
        TraceLog.log(Log.INFO, "[Trip] VehicleTripListFragment onListClick", "position "
                + position);
        if (mVehicleTripListPresenter != null) {
            mVehicleTripListPresenter.loadTripSelected(position);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PRESENTER_NULL);
        }

        exitLog();
    }

    /**
     * @brief Method to update trip list items.
     * @param tripList : List of trip items.
     */
    @Override
    public void updateTripList(ArrayList<Integer> tripList) {
        entryLog();

        switch (mVehicleTripProperty.getData()) {
            case CommonControlConstants.ScreenSize.SEVEN_INCH:

                mTripList = (ArrayList<Integer>) tripList.clone();
                mTripListRecyclerView = new RecyclerView(getContext());
                mVehicleTripView.addView(mTripListRecyclerView);
                BounceViewHelper.addRecyclerView(mTripListRecyclerView);
                mTripListRecyclerView.setLayoutManager(new GridLayoutManager(getContext(),
                        VehicleHmiConstants.TRIP_LIST_HORIZONTAL_SPAN));
                mVehicleTripListAdapter = new VehicleTripListAdapter(getContext(), mTripList, this);
                mTripListRecyclerView.setAdapter(mVehicleTripListAdapter);
                break;

            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:

                mTripList = (ArrayList<Integer>) tripList.clone();
                mTripListRecyclerView = new RecyclerView(getContext());
                mVehicleTripView.addView(mTripListRecyclerView);
                BounceViewHelper.addRecyclerView(mTripListRecyclerView);
                mTripListRecyclerView.setLayoutManager(new GridLayoutManager(getContext(),
                        VehicleHmiConstants.CURRENT_SETTING_DETAIL_VERTICAL_SPAN));
                mVehicleTripListAdapter = new VehicleTripListAdapter(getContext(), mTripList, this);
                mTripListRecyclerView.setAdapter(mVehicleTripListAdapter);
                break;

            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                if (mTripListRecyclerView == null) {

                    mTripList = (ArrayList<Integer>) tripList.clone();
                    mTripListRecyclerView = new RecyclerView(getContext());
                    mTripListRecyclerView.setNestedScrollingEnabled(false);
                    mVehicleTripView.addView(mTripListRecyclerView);
                    mTripListRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
                    ViewGroup.MarginLayoutParams marginLayoutParams =
                            (ViewGroup.MarginLayoutParams) mTripListRecyclerView.getLayoutParams();
                    marginLayoutParams.setMargins(
                            (int) getResources().getDimension(R.dimen.trip_list_recyclerview_margin_left),
                            (int) getResources().getDimension(R.dimen.trip_list_recyclerview_margin_top),
                            (int) getResources().getDimension(R.dimen.trip_list_recyclerview_margin_right),
                            (int) getResources().getDimension(R.dimen.trip_list_recyclerview_margin_bottom));
                    mTripListRecyclerView.setLayoutParams(marginLayoutParams);
                    mVehicleTripListAdapter = new VehicleTripListAdapter(getContext(), mTripList, this);
                    mTripListRecyclerView.setAdapter(mVehicleTripListAdapter);

                } else {

                    TraceLog.log("recyclerview is not empty");
                    mTripList = (ArrayList<Integer>) tripList.clone();
                    mVehicleTripListAdapter.notifyDataSetChanged();
                }
                break;
            default:
                break;
        }

        exitLog();
    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        entryLog();
        if (mData.getmVehicleTripListPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            sExternalKeyRefForSettingsListAdapter.handleTuneKnobEnterPressed();
        }

        exitLog();
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mTripList.size() - VehicleHmiConstants.DECREMENT_VALUE > mData.getmVehicleTripListPickedPosition()) {
            int position = mData.getmVehicleTripDetailPickedPosition();
            mData.setmVehicleTripListPickedPosition(position);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {
            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_TRIP_LEFT_ITEM_SELECTED_NOT_UPDATED);
        }
    }

    /**
     * @brief Method for handle Tune knob left scroll.
     */
    @Override
    public void onTuneKnobLeftScroll() {
        if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mData.getmVehicleTripListPickedPosition() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            int position = mData.getmVehicleTripDetailPickedPosition();
            mData.setmVehicleTripListPickedPosition(position);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mData.getmVehicleTripListPickedPosition() == VehicleHmiConstants.INVALID_INT_VALUE) {
            mData.setmVehicleTripListPickedPosition(VehicleHmiConstants.DEFAULT_INT_VALUE);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {
            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED);
        }
    }

    /**
     * @brief Method for ExternalInputKey reference to handle Main SettingsListAdapter.
     * @param holder : Reference to VehicleSettingsListViewHolder.
     */
    public static void assignViewHolderReference(
            VehicleTripListAdapter.VehicleTripListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForSettingsListAdapter = holder;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Selected Item using Hard Control.
     * @param scrollToPosition : boolean to check adapter scroll.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        if (scrollToPosition) {
            mTripListRecyclerView.scrollToPosition(mData.getmVehicleTripListPickedPosition());
        }
        mVehicleTripListAdapter.updateSelectedListItem(mData.getmVehicleTripListPickedPosition(), scrollToPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        if (isAdded() && mVehicleTripListAdapter != null) {
            mVehicleTripListAdapter.notifyDataSetChanged();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        sExternalKeyRefForSettingsListAdapter = null;
        mVehicleTripListPresenter = null;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mVehicleTripListAdapter != null) {
            mVehicleTripListAdapter.notifyDataSetChanged();
        } else {
            Log.d("TLF", "Adapter is null");
        }
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        TraceLog.exitLog();
    }
}