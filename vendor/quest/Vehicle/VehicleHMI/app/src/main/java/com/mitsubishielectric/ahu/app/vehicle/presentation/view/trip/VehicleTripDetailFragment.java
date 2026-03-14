/**
 * @file       VehicleTripDetailFragment.java
 * @brief      VehicleTripDetailFragment loads view for trip detail.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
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
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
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
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsGridItemDecoration;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.util.ArrayList;

/**
 * @brief VehicleTripDetailFragment loads view for trip detail.
 */

public class VehicleTripDetailFragment extends Fragment implements IVehicleTripDetailView, View
        .OnClickListener, View.OnLongClickListener, VehicleTripDetailAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Instance of VehicleTripContainerFragment
     */
    private VehicleTripDetailPresenter mVehicleTripDetailsPresenter =
            new VehicleTripDetailPresenter(this);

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
     * Instance of the TextView to show Trip Name.
     */
    private TextView mTxtHeader;

    /**
     * Instance of the ImageView for back button.
     */
    private ImageView mImgBtnBack;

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
        mData.setmVehicleTripDetailPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        // View to inflate the layout for this fragment
        View vehicleTripDetailFragmentView = inflater.inflate(R.layout.fragment_vehicle_trip_detail,
                container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        mTxtHeader =  vehicleTripDetailFragmentView.findViewById(R.id.text_view_trip_header);
        mImgBtnBack =  vehicleTripDetailFragmentView.findViewById(R.id
                .vehicle_trip_detail_image_button_back_button);

        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mTripDetailRecyclerView = vehicleTripDetailFragmentView.findViewById(R.id.rv_trip_details);
        mTripDetailRecyclerView.setPopupBgColor(getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mTripDetailRecyclerView.setPopupTextColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setThumbColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setThumbInactiveColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mTripDetailRecyclerView.setTrackColor(getColor(VehicleHmiConstants.ColorConst.COLOR_DIVIDER));
        mResetTripButton = vehicleTripDetailFragmentView.findViewById(R.id
                .vehicle_trip_detail_button_trip_reset);
        mResetTripButton.setBackground(getContext().getResources().getDrawable(
                hmi.common.resources.R.drawable.popup_generic_single_bt_bg, null));
        mScrollLayout = vehicleTripDetailFragmentView.findViewById(R.id.frame_layout_scroll_bar);

        mImgBtnBack.setOnClickListener(this);
        mResetTripButton.setOnClickListener(this);
        mResetTripButton.setOnLongClickListener(this);

        initializeScrollView();
        initializeRecyclerView();

        mVehicleTripDetailsPresenter.loadTripDetails();

        exitLog();
        return vehicleTripDetailFragmentView;
    }

    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        entryLog();
        super.onResume();
        mVehicleTripDetailsPresenter.loadTripDetails();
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
        mData.setmVehicleTripDetailPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        mVehicleTripDetailsPresenter.stopObserver();
        super.onPause();
        exitLog();
    }

    /**
     * @brief Method to update trip name.
     * @param tripId : Trip Name.
     */
    @Override
    public void updateTripDetailsHeader(int tripId) {
        entryLog();
        switch (tripId) {

            case TripId.CURRENT_TRIP_ID:
                mTxtHeader.setText(Util.getStringResource(getContext(), UiResourceConstant.CURRENT_TRIP));
                break;

            case TripId.TRIP_A_ID:
                mTxtHeader.setText(Util.getStringResource(getContext(), UiResourceConstant.TRIP_A));
                break;

            case TripId.TRIP_B_ID:
                mTxtHeader.setText(Util.getStringResource(getContext(), UiResourceConstant.TRIP_B));
                break;
            case TripId.FUEL_ID:
                mTxtHeader.setText(Util.getStringResource(getContext(), UiResourceConstant.FUEL_TRIP));
                break;

            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method to update trip details list.
     * @param tripList : List of trip detail.
     */
    @Override
    public void updateTripDetails(ArrayList<TripItem> tripList) {
        entryLog();
        mTripList = (ArrayList<TripItem>) tripList.clone();
        mVehicleTripDetailAdapter = new VehicleTripDetailAdapter(getContext(), tripList, this);
        mTripDetailRecyclerView.setAdapter(mVehicleTripDetailAdapter);
        exitLog();
    }

    /**
     * @brief Method to update trip details list.
     * @param tripList : List of trip detail.
     */
    @Override
    public void updateChangedTripDetails(ArrayList<TripItem> tripList) {
        entryLog();
        if (mVehicleTripDetailAdapter != null) {
            mTripList = (ArrayList<TripItem>) tripList.clone();
            mVehicleTripDetailAdapter.setTripDetailList(tripList);
            mVehicleTripDetailAdapter.notifyDataSetChanged();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_ADAPTER_NOT_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @brief Method for onClick action for back button.
     * @param view : View.
     */
    @Override
    public void onClick(View view) {
        entryLog();

        if (view.getId() == R.id.vehicle_trip_detail_image_button_back_button) {
            switch (mScreenSize.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    if (mData.ismIsOpenedFromTripWidget()) {
                        android.os.Process.killProcess(android.os.Process.myPid());
                    } else {
                        mVehicleTripDetailsPresenter.loadTripListView();
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    getActivity().onBackPressed();
                    break;
                default:
                    break;
            }
        } else if (view.getId() == R.id.vehicle_trip_detail_button_trip_reset) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_SHORT_CLICKED);
            if (! mIsResetTripButtonActive) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "play audio sound FX_KEYPRESS_INVALID");
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            } else {
                mVehicleTripDetailsPresenter.resetTripShortClick();
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
        }
        exitLog();
    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param view : View.
     * @param position : Item Position.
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
        if (mData.getmVehicleTripDetailPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            mData.setmVehicleTripDetailPickedPosition(VehicleHmiConstants.VALUE_INVALID);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        exitLog();
    }

    /**
     * @brief Method to enable Reset button.
     * @param status : button enable status.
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
                mResetTripButton.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_POPUP_BG_FG_TEXT));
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
     * @brief Method to show reset button.
     * @param tripId : Trip ID.
     */
    @Override
    public void showResetButton(int tripId) {
        entryLog();
        if (tripId != TripId.CURRENT_TRIP_ID) {
            mResetTripButton.setVisibility(View.VISIBLE);
        } else {
            mResetTripButton.setVisibility(View.GONE);
        }
        exitLog();
    }

    /**
     * @brief Method to update reset button text.
     * @param tripId : int.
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
     * @brief Method to show scroll Button.
     * @param visibility : boolean.
     */
    @Override
    public void showScrollButton(boolean visibility) {
        entryLog();
        if (visibility) {
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mScrollLayout.setVisibility(View.INVISIBLE);
            } else {
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        } else {
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mScrollLayout.setVisibility(View.INVISIBLE);
            } else {
                mScrollLayout.setVisibility(View.GONE);
                ConstraintLayout.LayoutParams recyclerViewParams = (ConstraintLayout.LayoutParams)
                        mTripDetailRecyclerView.getLayoutParams();

                recyclerViewParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
                recyclerViewParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                recyclerViewParams.setMarginEnd(36);
                mTripDetailRecyclerView.setLayoutParams(recyclerViewParams);
            }
        }
        exitLog();
    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTuneKnobEnterPressed: ");
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mTripList.size() - VehicleHmiConstants.DECREMENT_VALUE > mData
                .getmVehicleTripDetailPickedPosition()) {
            int position = mData.getmVehicleTripDetailPickedPosition();
            mData.setmVehicleTripDetailPickedPosition(position);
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
                && mData.getmVehicleTripDetailPickedPosition() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            int position = mData.getmVehicleTripDetailPickedPosition();
            mData.setmVehicleTripDetailPickedPosition(position);
            updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else if (mTripList.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                && mData
                .getmVehicleTripDetailPickedPosition() == VehicleHmiConstants.INVALID_INT_VALUE) {
            mData.setmVehicleTripDetailPickedPosition(VehicleHmiConstants.DEFAULT_INT_VALUE);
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
            mResetTripButton.setBackground(getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.popup_generic_single_bt_bg, null));
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
            exitLog();
        }
    }

    /**
     * @brief Method to trigger after scroll.
     * @param position : Position to scroll.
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
            mTripDetailRecyclerView.setFastScrollEnabled(false);
            int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
            mTripDetailRecyclerView.addItemDecoration(
                    new VehicleControlsGridItemDecoration(VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_EIGHT_POINT_FOUR,
                            spacingInPixels, false));
            mScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
            mTripDetailRecyclerView.setLayoutManager(layoutManager);
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mTripDetailRecyclerView.setFastScrollEnabled(false);
            }
        }
        if (!(mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {

            BounceViewHelper.addRecyclerView(mTripDetailRecyclerView);
            mTripDetailRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                        mScrollerFragment.onScrollComplete(mTripDetailRecyclerView);
                    } else {
                        mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mTripDetailRecyclerView
                                        .getLayoutManager(),
                                mVehicleTripDetailAdapter.getItemCount());
                    }
                }
            });

            mTripDetailRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                    .OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                        if (getContext() != null) {
                            showScrollButton(false);
                            int current = mTripDetailRecyclerView.computeVerticalScrollOffset();
                            mScrollerFragment.initialize((int) getContext().getResources().getDimension(R.dimen
                                    .trip_list_item_height), current, mTripDetailRecyclerView);
                        }
                    } else {
                        mListPageScrollerFragment.initialize(mTripDetailRecyclerView.getHeight());
                    }
                }
            });
        }
        exitLog();
    }

    /**
     * @brief Method to update the Selected Item using Hard Control.
     * @param scrollToPosition : boolean to check adapter scroll.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        if (scrollToPosition) {
            mTripDetailRecyclerView.scrollToPosition(mData.getmVehicleTripDetailPickedPosition());
        }
        mVehicleTripDetailAdapter.updateSelectedListItem(mData.getmVehicleTripDetailPickedPosition(),
                scrollToPosition);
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
        if (isAdded() && mVehicleTripDetailAdapter != null) {
            mVehicleTripDetailAdapter.notifyDataSetChanged();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief  Method to get the value from ResourceManager.
     * @param  colorName : resource name.
     * @return int : resource color value.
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
        return  color;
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
     * @brief Method for on Long Click action for button.
     * @param view : View.
     */
    @Override
    public boolean onLongClick(View view) {
        entryLog();
        if (view.getId() == R.id.vehicle_trip_detail_button_trip_reset) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_RESET_BUTTON_LONG_CLICKED);
            if (mIsResetTripButtonActive) {
                mVehicleTripDetailsPresenter.resetTrip();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "play audio sound FX_KEYPRESS_INVALID");
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        exitLog();
        return true;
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
