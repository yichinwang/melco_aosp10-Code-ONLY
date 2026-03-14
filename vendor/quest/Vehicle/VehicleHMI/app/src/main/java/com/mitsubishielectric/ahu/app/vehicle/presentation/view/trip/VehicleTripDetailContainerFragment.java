/**
 * @file VehicleTripDetailContainerFragment.java
 * @brief VehicleTripDetailContainerFragment loads view for trip detail.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripDetailContainerPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsGridItemDecoration;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.util.ArrayList;

/**
 * @brief VehicleTripDetailContainerFragment loads view for trip detail.
 */
public class VehicleTripDetailContainerFragment extends Fragment implements IVehicleTripDetailContainerView, View
        .OnClickListener, View.OnLongClickListener, VehicleTripDetailAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {


    /**
     * Instance of VehicleTripContainerFragment
     */
    private VehicleTripDetailContainerPresenter mVehicleTripDetailsPresenter =
            new VehicleTripDetailContainerPresenter(this);

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Recycler View where the trip details are listed.
     */
    private FastScrollRecyclerView mTripDetailRecyclerView;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Instance of VehicleTripDetailAdapter.
     */
    private VehicleTripDetailAdapter mVehicleTripDetailAdapter;

    /**
     * Instance of Button for Reset.
     */
    private Button mResetTripButton;

    /**
     * Reference to Setting Detail List Items.
     */
    private ArrayList<TripItem> mTripList;

    /**
     * Variable to hold reset button status.
     */
    private Boolean mIsResetTripButtonActive = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    private Data mData = Data.getInstance();

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mData.setmVehicleSettingsTimeoutPositionId(VehicleHmiConstants.VALUE_INVALID);
        mTripList = new ArrayList<TripItem>();
        mVehicleTripDetailAdapter = new VehicleTripDetailAdapter(getContext(), mTripList, this);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
    }

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleMainFragmentView.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        // View to inflate the layout for this fragment
        View vehicleTripDetailFragmentView = inflater.inflate(R.layout.fragment_vehicle_trip_detail_container,
                container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mTripDetailRecyclerView = vehicleTripDetailFragmentView.findViewById(R.id.rv_trip_details);
        mTripDetailRecyclerView.setPopupBgColor(getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mTripDetailRecyclerView.setPopupTextColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setThumbColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setThumbInactiveColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setTrackColor(getColor(VehicleHmiConstants.ColorConst.COLOR_DIVIDER));
        mTripDetailRecyclerView.setAdapter(mVehicleTripDetailAdapter);
        mResetTripButton = vehicleTripDetailFragmentView.findViewById(R.id
                .vehicle_trip_detail_button_trip_reset);
        mScrollLayout = vehicleTripDetailFragmentView.findViewById(R.id.frame_layout_scroll_bar);
        mResetTripButton.setOnClickListener(this);
        mResetTripButton.setOnLongClickListener(this);

        initializeScrollView();
        initializeRecyclerView();
        loadTripDetails();
        exitLog();
        return vehicleTripDetailFragmentView;
    }


    /**
     * @brief Method to load trip detail list
     */
    public void loadTripDetails() {
        mVehicleTripDetailsPresenter.loadTripDetails();
    }


    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        entryLog();
        super.onResume();
        loadTripDetails();
        updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mVehicleTripDetailsPresenter.startObserver();
        showMainView();
        exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment
     */
    @Override
    public void onPause() {
        entryLog();

        mData
                .setmVehicleTripDetailContainerPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        mVehicleTripDetailsPresenter.stopObserver();
        super.onPause();
        exitLog();
    }

    @Override
    public void updateTripDetailsHeader(int tripId) {
        entryLog();
        exitLog();
    }

    /**
     * @param tripList : List of trip detail.
     * @brief Method to update trip details list.
     */
    @Override
    public void updateTripDetails(ArrayList<TripItem> tripList) {
        entryLog();
        if (tripList != null) {
            mTripList = (ArrayList<TripItem>) tripList.clone();
            mVehicleTripDetailAdapter.setTripDetailList(mTripList);
            mVehicleTripDetailAdapter.notifyDataSetChanged();

        }
        exitLog();
    }

    /**
     * @param tripList : List of trip detail.
     * @brief Method to update trip details list.
     */
    @Override
    public void updateChangedTripDetails(ArrayList<TripItem> tripList) {
        entryLog();
        if (mVehicleTripDetailAdapter != null) {
            mTripList = (ArrayList<TripItem>) tripList.clone();
            mVehicleTripDetailAdapter.setTripDetailList(mTripList);
            mVehicleTripDetailAdapter.notifyDataSetChanged();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @param view : View.
     * @brief Method for onClick action for back button.
     */
    @Override
    public void onClick(View view) {
        entryLog();
        if (view.getId() == R.id.vehicle_trip_detail_button_trip_reset) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED);
            if (!mIsResetTripButtonActive) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "FX_KEYPRESS_INVALID");
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            } else {
                mVehicleTripDetailsPresenter.resetTripShortClick();
            }
        }
        exitLog();
    }

    /**
     * @param view     : View.
     * @param position : Item Position.
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onListClick(View view, int position) {
        entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_PRESENTER_NOT_NULL, "List Clicked");
        exitLog();
    }

    /**
     * @brief Interface for Touch view.
     */
    @Override
    public void onTouchView() {
        entryLog();
        if (mData.getmVehicleTripDetailContainerPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            mData.setmVehicleTripDetailContainerPickedPosition(VehicleHmiConstants.VALUE_INVALID);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        exitLog();
    }

    /**
     * @param status : button enable status.
     * @brief Method to enable Reset button.
     */
    @Override
    public void enableResetButton(boolean status) {
        entryLog();
        if (getContext() != null) {
            mIsResetTripButtonActive = status;
            mResetTripButton.setSoundEffectsEnabled(status);
            if (status) {
                mResetTripButton.setBackground(getContext().getResources().getDrawable(
                        hmi.common.resources.R.drawable.popup_generic_single_bt_bg, null));
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mResetTripButton.setTextColor(Util.getColorFromResourceManager(getContext(),
                            UiResourceConstant.COLOR_TEXT_WHITE));
                }
            } else {
                mResetTripButton.setBackground(getContext().getResources().getDrawable(
                        hmi.common.resources.R.drawable.popup_generic_single_bt_bg_disabled, null));
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mResetTripButton.setTextColor(Util.getColorFromResourceManager(getContext(),
                            UiResourceConstant.COLOR_TUNE_TEXT_GREY));
                }
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getContext() is null");
        }
        exitLog();
    }

    /**
     * @param tripId : Trip ID.
     * @brief Method to show reset button.
     */
    @Override
    public void showResetButton(int tripId) {
        entryLog();
        if (tripId == TripId.CURRENT_TRIP_ID || tripId == TripId.FUEL_ID) {
            mResetTripButton.setVisibility(View.GONE);
        } else {
            mResetTripButton.setVisibility(View.VISIBLE);
        }
        exitLog();
    }

    /**
     * @param tripId : int.
     * @brief Method to update reset button text.
     */
    @Override
    public void updateResetButtonText(int tripId) {
        entryLog();
        switch (tripId) {

            case 1:
                mResetTripButton.setText(Util.getStringResource(getContext(), UiResourceConstant
                        .HOLD_TRIP_RESET_A));
                break;

            case 2:
                mResetTripButton.setText(Util.getStringResource(getContext(), UiResourceConstant
                        .HOLD_TRIP_RESET_B));
                break;

            default:
                break;
        }
        exitLog();
    }

    /**
     * @param visibility : boolean.
     * @brief Method to show scroll Button.
     */
    @Override
    public void showScrollButton(boolean visibility) {
        entryLog();
        if (mScreenSize.getData() != CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollLayout.setVisibility(View.VISIBLE);
        }
        exitLog();
    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTuneKnobEnterPressed");
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mTripList.size() - VehicleHmiConstants.DECREMENT_VALUE > mData
                .getmVehicleTripDetailContainerPickedPosition()) {
            int position = mData.getmVehicleTripDetailContainerPickedPosition();
            mData.setmVehicleTripDetailContainerPickedPosition(position);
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
                && mData.getmVehicleTripDetailContainerPickedPosition() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            int position = mData.getmVehicleTripDetailContainerPickedPosition();
            mData.setmVehicleTripDetailContainerPickedPosition(position);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {
            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_TRIP_RIGHT_ITEM_SELECTED_NOT_UPDATED);
        }
    }

    /**
     * @brief Method to initialize scroll view
     */
    private void initializeScrollView() {
        entryLog();

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollerFragment = new ScrollBarFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        exitLog();
    }

    /**
     * @param position : Position to scroll.
     * @brief Method to trigger after scroll.
     */
    @Override
    public void onScrollDone(int position) {
        entryLog();
        mTripDetailRecyclerView.stopScroll();
        mTripDetailRecyclerView.scrollBy(0, position);
        exitLog();
    }

    /**
     * @brief Method to initialize recycler view.
     */
    private void initializeRecyclerView() {
        entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(),
                    VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_EIGHT_POINT_FOUR);
            mTripDetailRecyclerView.setLayoutManager(gridLayoutManager);
            int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
            mTripDetailRecyclerView.addItemDecoration(new VehicleControlsGridItemDecoration(
                    VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_EIGHT_POINT_FOUR, spacingInPixels, false));
            mTripDetailRecyclerView.setFastScrollEnabled(false);
            mScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
            mTripDetailRecyclerView.setLayoutManager(layoutManager);
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mTripDetailRecyclerView.setFastScrollEnabled(false);
            }
        }

        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView : Object of the recycler view.
             * @param dx : Horizontal displacement.
             * @param dy : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mScrollerFragment.onScrollComplete(mTripDetailRecyclerView);
                    mScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mTripDetailRecyclerView
                                    .getLayoutManager(),
                            mVehicleTripDetailAdapter.getItemCount());
                } else {
                    mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mTripDetailRecyclerView
                                    .getLayoutManager(),
                            mVehicleTripDetailAdapter.getItemCount());
                }
            }
        };
        mTripDetailRecyclerView.addOnScrollListener(mScrollListener);

        mOnGlobalLayoutListener = () -> {
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                showScrollButton(false);
                if (getContext() != null) {
                    int current = mTripDetailRecyclerView.computeVerticalScrollOffset();
                    mScrollerFragment.initialize((int) getContext().getResources().getDimension(R.dimen
                            .trip_list_item_height), current, mTripDetailRecyclerView);
                }
            } else {
                mListPageScrollerFragment.initialize(mTripDetailRecyclerView.getHeight());
            }
        };
        mTripDetailRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
        exitLog();
    }

    /**
     * @param scrollToPosition : boolean to check adapter scroll.
     * @brief Method to update the Selected Item using Hard Control.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        if (scrollToPosition) {
            mTripDetailRecyclerView.scrollToPosition(mData.getmVehicleTripDetailContainerPickedPosition());
        }
        mVehicleTripDetailAdapter.updateSelectedListItem(mData.getmVehicleTripDetailContainerPickedPosition(),
                scrollToPosition);
        TraceLog.exitLog();
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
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
        if (isAdded() && mVehicleTripDetailAdapter != null) {
            mVehicleTripDetailAdapter.notifyDataSetChanged();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @param colorName : resource name.
     * @return int : resource color value.
     * @brief Method to get the value from ResourceManager.
     */
    private int getColor(String colorName) {
        TraceLog.exitLog();
        int color = 0;
        Util util = new Util();
        try {
            color = util.getColorFromResourceManager(getContext(),
                    colorName);
        } catch (NoSuchFieldError noSuchFieldError) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_NAME_NOT_FOUND_EXCEPTION,
                    String.valueOf(noSuchFieldError));
        }
        TraceLog.exitLog();
        return color;
    }

    /**
     * @brief Method to show main fragment view
     */
    private void showMainView() {
        entryLog();
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).showMainView();
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity is null");
        }
        exitLog();
    }

    /**
     * @param view : View
     * @brief Method to handle the long press event
     */
    @Override
    public boolean onLongClick(View view) {
        entryLog();
        if (view.getId() == R.id.vehicle_trip_detail_button_trip_reset) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED);
            if (mIsResetTripButtonActive) {
                mVehicleTripDetailsPresenter.resetTrip();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "FX_KEYPRESS_INVALID");
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        exitLog();
        return true;
    }

    /**
     * @brief Method to invoke onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        if (mTripDetailRecyclerView != null) {
            mTripDetailRecyclerView.setAdapter(null);
            if (mOnGlobalLayoutListener != null) {
                mTripDetailRecyclerView.getViewTreeObserver()
                        .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            if (mScrollListener != null) {
                mTripDetailRecyclerView.removeOnScrollListener(mScrollListener);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleTripDetailContainerFragment "
                    + "onDestroyView recycler is null");
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        mVehicleTripDetailsPresenter = null;
        mLoggerInstance = null;
        super.onDestroy();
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