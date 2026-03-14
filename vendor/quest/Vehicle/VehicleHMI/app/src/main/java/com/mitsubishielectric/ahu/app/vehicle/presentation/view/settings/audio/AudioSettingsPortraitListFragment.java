/**
 * @file VehicleSettingsFragment.java
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsListView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.VehicleSettingsListAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 */
public class AudioSettingsPortraitListFragment extends Fragment implements IVehicleSettingsListView,
        AudioSettingsListAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Recycler View where the Settings are listed.
     */
    private FastScrollRecyclerView mRecyclerViewVehicleSettingsList;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = VehicleHmiConstants.DISPLACEMENT;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Reference to Setting Detail List Items.
     */
    private ArrayList<SettingsListItem> mSettingDetailListItems = new ArrayList<>();

    /**
     * Reference to VehicleSettingsListAdapter.
     */
    private AudioSettingsListAdapter mVehicleSettingsListAdapter;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Member variable to next feature enable status.
     */
    private boolean mNextFeatureEnableStatus;

    /**
     * Member variable to previous feature enable status.
     */
    private boolean mPreviousFeatureEnableSatus;

    /**
     * Instance of ItemClickListener
     */
    private ItemClickListener mOnItemClickListener;

    /**
     * Instance of Data
     */
    private Data mData = Data.getInstance();

    /**
     * Variable to Store currently selected Item
     */
    private int mCurrentlySelectedSettingsItem = -1;


    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return VehicleMainFragmentView.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();

        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        init();
        mListPageScrollerFragment = new ListPageScrollerFragment();
        View vehicleSettingsListFragmentView = inflater.inflate(R.layout
                .fragment_vehicle_settings_list, container, false);
        mScrollLayout = vehicleSettingsListFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_list);
        mRecyclerViewVehicleSettingsList = vehicleSettingsListFragmentView
                .findViewById(R.id.rv_settings_list);

        mRecyclerViewVehicleSettingsList.setPopupBgColor(getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mRecyclerViewVehicleSettingsList.setPopupTextColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleSettingsList.setThumbColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleSettingsList.setThumbInactiveColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleSettingsList.setTrackColor(getColor(VehicleHmiConstants.ColorConst.COLOR_DIVIDER));
        BounceViewHelper.addRecyclerView(mRecyclerViewVehicleSettingsList);

        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        initializeScrollView();

        TraceLog.exitLog();
        return vehicleSettingsListFragmentView;
    }

    private void init() {
        mData.setIndexAudioSettingsPortraitListFragment(VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX);
        mData.setmTopAudioSettingsPortraitListFragment(VehicleHmiConstants.INITIAL_RECYCLERVIEW_TOP);
        mData.setmPickedPositionAudioSettingsPortraitragment(VehicleHmiConstants.VALUE_INVALID);
    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        mScrollerFragment = new ScrollBarFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                mScrollerFragment).commitAllowingStateLoss();
        mRecyclerViewVehicleSettingsList.setFastScrollEnabled(false);
        mScrollerFragment.addScrollFragmentInteractionListener(this);

        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onResume method
     */
    @Override
    public void onResume() {
        super.onResume();
        mData.setmPickedPositionAudioSettingsPortraitragment(VehicleHmiConstants.VALUE_INVALID);
        if (mData.getIndexAudioSettingsPortraitListFragment()
                != VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX) {
            mLinearLayoutManager.scrollToPositionWithOffset(mData
                            .getIndexAudioSettingsPortraitListFragment(),
                    mData.getmTopAudioSettingsPortraitListFragment());
        }
        updateSelectedListItem(false);
    }

    /**
     * @brief Invokes the onPause method
     */
    @Override
    public void onPause() {
        // To pick the latest first index while switching
        int index = mLinearLayoutManager.findFirstVisibleItemPosition();
        mData.setIndexAudioSettingsPortraitListFragment(index);
        mData.setmPickedPositionAudioSettingsPortraitragment(VehicleHmiConstants.VALUE_INVALID);
        //To pick the view from the child at zero index
        View v = mRecyclerViewVehicleSettingsList.getChildAt(VehicleHmiConstants.ZERO_INDEX);

        //To get the Top index of the Recycler view
        int top = (v == null) ? VehicleHmiConstants.ZERO_INDEX : (v.getTop()
                - mRecyclerViewVehicleSettingsList.getPaddingTop());
        mData.setmTopAudioSettingsPortraitListFragment(top);
        super.onPause();
    }

    /**
     * @param verticalDisplacement : vertical displacement of scroll bar.
     * @brief Method to trigger after scroll.
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();

        if (mLinearLayoutManager.findLastVisibleItemPosition()
                - mLinearLayoutManager.findFirstVisibleItemPosition()
                == mRecyclerViewVehicleSettingsList.getAdapter().getItemCount() - 1) {
            mRecyclerViewVehicleSettingsList.smoothScrollToPosition(verticalDisplacement);
        } else {
            mRecyclerViewVehicleSettingsList.scrollToPosition(verticalDisplacement);
        }

        TraceLog.exitLog();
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
     * @param settingsItem : List of Settings items.
     * @brief Method to update Settings list items.
     */
    @Override
    public void updateSettingsList(ArrayList<SettingsListItem> settingsItem) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "AudioSettingsPortraitListFrag updateSettingsList isMovedOtherApps : " + mData.getMovedOtherApps());
        if (!mData.getMovedOtherApps()) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_LIST);
            if (settingsItem != null) {
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsItem.clone();
            } else {
                mSettingDetailListItems.clear();
            }
            mRecyclerViewVehicleSettingsList.setLayoutManager(mLinearLayoutManager);
            mVehicleSettingsListAdapter = new AudioSettingsListAdapter(settingsItem,
                    this, true);
            mRecyclerViewVehicleSettingsList.setAdapter(mVehicleSettingsListAdapter);

            mScrollListener = new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement = mScrollerFragment.onScrollComplete(mRecyclerViewVehicleSettingsList);
                    mRecyclerViewVehicleSettingsList.calculatePageCount(mVehicleSettingsListAdapter);
                    mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mVehicleSettingsListAdapter.getItemCount());
                }
            };
            mRecyclerViewVehicleSettingsList.addOnScrollListener(mScrollListener);

            // Vertical ScrollBar initialization.
            mOnGlobalLayoutListener = () -> {
                if (isAdded() && getContext() != null) {
                    final int current = mRecyclerViewVehicleSettingsList
                            .computeVerticalScrollOffset();
                    int initialPosition = VehicleHmiConstants.ZERO_INDEX;
                    if (mDisplacement > VehicleHmiConstants.ZERO_INDEX) {
                        mScrollerFragment.initialize((int) getContext().getResources()
                                        .getDimension(R.dimen.vf_setting_list_item_height), mDisplacement,
                                mRecyclerViewVehicleSettingsList);
                    } else {
                        mScrollerFragment.initialize((int) getContext().getResources()
                                        .getDimension(R.dimen.vf_setting_list_item_height),
                                initialPosition, mRecyclerViewVehicleSettingsList);
                        mDisplacement = initialPosition;
                    }
                    mRecyclerViewVehicleSettingsList.getViewTreeObserver()
                            .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
                    mRecyclerViewVehicleSettingsList
                            .calculatePageCount(mVehicleSettingsListAdapter);
                    mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mVehicleSettingsListAdapter.getItemCount());
                    mDisplacement = current;
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                }
            };
            mRecyclerViewVehicleSettingsList.getViewTreeObserver()
                    .addOnGlobalLayoutListener(mOnGlobalLayoutListener);

            boolean visibility = true;
            if (settingsItem != null && settingsItem.size()
                    <= VehicleHmiConstants.CURRENT_SETTING_DETAIL_VERTICAL_SPAN) {
                visibility = false;
            }
            showScrollButton(visibility);
        } else {
            mData.setmIsMovedOtherApps(false);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Navigate from other apps");
        }
        TraceLog.exitLog();
    }

    /**
     * @param settingsListItems : List of settings main list.
     * @brief Method to update changed Settings main list.
     */
    @Override
    public void updateChangedSettingsList(ArrayList<SettingsListItem> settingsListItems) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "AudioSettingsPortraitListFrag updateChangedSettingsList isMovedOtherApps : "
                        + mData.getMovedOtherApps());
        if (!mData.getMovedOtherApps()) {
            if (settingsListItems != null) {
                if (null == mVehicleSettingsListAdapter) {
                    updateSettingsList(settingsListItems);
                }
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsListItems.clone();
                mVehicleSettingsListAdapter.setSettingsList(mSettingDetailListItems);
                mVehicleSettingsListAdapter.notifyDataSetChanged();
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST);
            }
        } else {
            mData.setmIsMovedOtherApps(false);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Navigate from other apps");
        }

        TraceLog.exitLog();
    }

    @Override
    public void showKeySenseKeyPadValidationFragment() {

    }

    @Override
    public void closeKeypad() {

    }

    @Override
    public void notifyCloseKeypad() {

    }

    /**
     * @param visibility : boolean.
     * @brief Method to show/hide scroll button in Main List in Settings Tab
     */
    void showScrollButton(boolean visibility) {
        TraceLog.entryLog();

        if (visibility) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RECYCLERVIEW_PARAMETER_CHANGES);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MARGIN_LEFT, String.valueOf(
                    VehicleHmiConstants.SettingDetailListParam.MARGIN_LEFT));
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MARGIN_TOP, String.valueOf(
                    VehicleHmiConstants.SettingDetailListParam.MARGIN_TOP));
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MARGIN_RIGHT, String.valueOf(
                    VehicleHmiConstants.SettingDetailListParam.MARGIN_RIGHT));
            mScrollLayout.setVisibility(View.VISIBLE);
            mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                    mVehicleSettingsListAdapter.getItemCount());
        } else {
            mScrollLayout.setVisibility(View.INVISIBLE);
        }

        TraceLog.exitLog();
    }

    /**
     * @param position : Item Position of item clicked
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onListClick(View view, int position) {
        mCurrentlySelectedSettingsItem = position;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MAIN_SETTING_LIST_CLICK, position);
        if (!mSettingDetailListItems.get(position).getIsEnable()) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            if (mSettingDetailListItems.get(position).getRestrictionStatus()
                    == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {
                mOnItemClickListener.onItemClick(position);
                mVehicleSettingsListAdapter.setSelectedItemposition(position);
                mVehicleSettingsListAdapter.notifyDataSetChanged();
            } else {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
    }

    /**
     * @brief Interface for Touch view.
     */
    @Override
    public void onTouchView() {
        if (mData.getmPickedPositionAudioSettingsPortraitragment()
                != VehicleHmiConstants.VALUE_INVALID) {
            mData.setmPickedPositionAudioSettingsPortraitragment(VehicleHmiConstants.VALUE_INVALID);
            mVehicleSettingsListAdapter.updateSelectedListItem(
                    mData.getmPickedPositionAudioSettingsPortraitragment(), true);
        }
    }

    /**
     * @brief Temporary solution to open Engineering Mode from Vehicle Settings
     */
    @Override
    public void startEngineeringMode() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.ENGINEERING_MODE_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                mData.setmIsMovedOtherApps(true);
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }

    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        if (mData.getmPickedPositionAudioSettingsPortraitragment()
                != VehicleHmiConstants.VALUE_INVALID) {
            mData.getmExternalKeyRefrAudioSettingsPortraitFragment().handleTuneKnobEnterPressed();
        }
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mSettingDetailListItems.size() != 0
                && mSettingDetailListItems.size() - 1
                > mData.getmPickedPositionAudioSettingsPortraitragment()) {
            int pickedPosition = mData.getmPickedPositionAudioSettingsPortraitragment();
            int tempPreviousPos = pickedPosition;
            pickedPosition++;
            mData.setmPickedPositionAudioSettingsPortraitragment(pickedPosition);
            if (checkNextFeatureEnable()) {
                updateSelectedListItem(true);
            } else {
                mData.setmPickedPositionAudioSettingsPortraitragment(tempPreviousPos);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_RIGHT_LIST_ITEM_SELECTED_NOT_UPDATED);
        }
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find next enabled feature.
     */
    public boolean checkNextFeatureEnable() {
        int pickedPosition = mData.getmPickedPositionAudioSettingsPortraitragment();
        mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        if (mSettingDetailListItems.get(pickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(pickedPosition).getIsEnable())) {
            if (mSettingDetailListItems.size() - VehicleHmiConstants.DECREMENT_VALUE > pickedPosition) {
                pickedPosition++;
                mData.setmPickedPositionAudioSettingsPortraitragment(pickedPosition);
                checkNextFeatureEnable();
            } else {
                mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
            }
        }
        return mNextFeatureEnableStatus;
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find previous enabled feature.
     */
    public boolean checkPreviousFeatureEnable() {
        int pickedPosition = mData.getmPickedPositionAudioSettingsPortraitragment();
        mPreviousFeatureEnableSatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        if (mSettingDetailListItems.get(pickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(pickedPosition).getIsEnable())) {
            if (pickedPosition > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                pickedPosition--;
                mData.setmPickedPositionAudioSettingsPortraitragment(pickedPosition);
                checkPreviousFeatureEnable();
            } else {
                mPreviousFeatureEnableSatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
            }
        }
        return mPreviousFeatureEnableSatus;
    }

    /**
     * @brief Method for handle Tune knob left scroll.
     */
    @Override
    public void onTuneKnobLeftScroll() {
        int pickedPosition = mData.getmPickedPositionAudioSettingsPortraitragment();
        if (mSettingDetailListItems.size() != 0
                && pickedPosition > 0) {
            int tempPreviousPos = pickedPosition;

            if (checkPreviousFeatureEnable()) {
                updateSelectedListItem(true);
            } else {
                mData.setmPickedPositionAudioSettingsPortraitragment(tempPreviousPos);
            }
        } else if (mSettingDetailListItems.size() != 0
                && pickedPosition == VehicleHmiConstants.INVALID_INT_VALUE) {
            int tempPreviousPos = pickedPosition;
            mData.setmPickedPositionAudioSettingsPortraitragment(VehicleHmiConstants
                    .DEFAULT_INT_VALUE);
            if (checkNextFeatureEnable()) {
                updateSelectedListItem(true);
            } else {
                mData.setmPickedPositionAudioSettingsPortraitragment(tempPreviousPos);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LEFT_LIST_ITEM_SELECTED_NOT_UPDATED);
        }
    }

    /**
     * @brief Temporary solution to open Dealer Mode from Vehicle Settings.
     */
    @Override
    public void startDealerMode() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.DEALER_MODE_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                mData.setmIsMovedOtherApps(true);
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    /**
     * @brief Temporary solution to open Anti Theft from Vehicle Settings.
     */
    @Override
    public void startAntiTheft() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.ANTI_THEFT_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                mData.setmIsMovedOtherApps(true);
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    /**
     * @brief Temporary solution to open Compass from Vehicle Settings.
     */
    @Override
    public void startCompass() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.COMPASS_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                mData.setmIsMovedOtherApps(true);
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Main SettingsListAdapter.
     */
    public void assignArrowWithValueViewHolderReference(
            VehicleSettingsListAdapter.VehicleSettingsListViewHolder holder) {
        TraceLog.entryLog();
        mData.setmExternalKeyRefrAudioSettingsPortraitFragment(holder);
        TraceLog.exitLog();
    }

    /**
     * @param scrollToPosition : boolean to check adapter scroll.
     * @brief Method to update the Selected Item using Hard Control.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        int pickedPosition = mData.getmPickedPositionAudioSettingsPortraitragment();
        if (scrollToPosition) {
            mRecyclerViewVehicleSettingsList.scrollToPosition(pickedPosition);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SCROLL_TO_POSITION_FALSE);
        }
        mVehicleSettingsListAdapter = mVehicleSettingsListAdapter == null
                ? new AudioSettingsListAdapter(mSettingDetailListItems,
                this, true) : mVehicleSettingsListAdapter;
        mVehicleSettingsListAdapter.updateSelectedListItem(pickedPosition, scrollToPosition);
        TraceLog.exitLog();
    }

    /**
     * @param status : boolean.
     * @brief Method to show toast in Main List in Settings Tab
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        if (!status) {
            Toast.makeText(getContext(), "Functionality Not Implemented", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * @brief Method to update the list when language changed
     */
    public void updateLanguageChange() {
        TraceLog.entryLog();
        if (mVehicleSettingsListAdapter != null) {
            mVehicleSettingsListAdapter.notifyDataSetChanged();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_UPDATE_LANG_CHANGE_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param listener : instance of ItemClick Listener
     * @brief Method to set item click listener
     */
    public void setClickListener(ItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_ON_CONFIG_CHANGED);
        updateLanguageChange();
        TraceLog.exitLog();
    }

    /**
     * Interface to pass the click event
     */
    public interface ItemClickListener {
        /**
         * @param index : Index of the item
         * @brief Method to Item Clickk listener
         */
        default void onItemClick(int index) {
        }

    }

    /**
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        mListPageScrollerFragment = null;
        mLoggerInstance = null;
        mAudioManager = null;
        mOnItemClickListener = null;
        mRecyclerViewVehicleSettingsList = null;
        super.onDestroy();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mRecyclerViewVehicleSettingsList != null) {
            mRecyclerViewVehicleSettingsList.setAdapter(null);
            if (mOnGlobalLayoutListener != null) {
                mRecyclerViewVehicleSettingsList.getViewTreeObserver()
                        .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            if (mScrollListener != null) {
                mRecyclerViewVehicleSettingsList.removeOnScrollListener(mScrollListener);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "AudioSettingsPortraitListFragment "
                    + "onDestroyView recycler is null");
        }
        TraceLog.exitLog();
    }

}
