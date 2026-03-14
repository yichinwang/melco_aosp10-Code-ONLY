/**
 * @file VehicleSettingsListFragment.java
 * @brief VehicleSettingsListFragment loads view for Settings List.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;

import android.os.Handler;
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
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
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
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsListPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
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
 * @brief VehicleSettingsListFragment loads view for Settings List.
 */

public class VehicleSettingsListFragment extends Fragment implements IVehicleSettingsListView,
        VehicleSettingsListAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleSettingsListFragment.
     */
    private VehicleSettingsListPresenter mVehicleSettingsListPresenter =
            new VehicleSettingsListPresenter(this);

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mPickedPosition = VehicleHmiConstants.VALUE_INVALID;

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
    private VehicleSettingsListAdapter mVehicleSettingsListAdapter;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of the handler
     */

    private VehicleSettingsListFragmentHandler mHandler = new VehicleSettingsListFragmentHandler();


    /**
     * Member variable to next feature enable status.
     */
    private boolean mNextFeatureEnableStatus;

    /**
     * Member variable to previous feature enable status.
     */
    private boolean mPreviousFeatureEnableSatus;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    private Data mData = Data.getInstance();

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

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
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "startObserver onCreateView");
        mVehicleSettingsListPresenter.startObserver();
        mData.setFragStopObserver(true);
        mData.setmVehicleSettingsTimeoutPositionId(0);
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        View vehicleSettingsListFragmentView = inflater.inflate(R.layout
                .fragment_vehicle_settings_list, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollerFragment = new ScrollBarFragment();
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
        }
        mScrollLayout = vehicleSettingsListFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_list);
        mRecyclerViewVehicleSettingsList = vehicleSettingsListFragmentView
                .findViewById(R.id.rv_settings_list);

        mRecyclerViewVehicleSettingsList.setPopupBgColor(getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mRecyclerViewVehicleSettingsList.setPopupTextColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleSettingsList.setThumbColor(getColor(UiResourceConstant.COLOR_SCROLLBAR));
        mRecyclerViewVehicleSettingsList.setThumbInactiveColor(getColor(UiResourceConstant.COLOR_INACTIVE_SCROLLBAR));
        mRecyclerViewVehicleSettingsList.setTrackColor(getColor(UiResourceConstant.COLOR_TRACK));
        BounceViewHelper.addRecyclerView(mRecyclerViewVehicleSettingsList);

        mLinearLayoutManager = new LinearLayoutManager(getContext().getApplicationContext());
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mVehicleSettingsListPresenter.loadSettingsList();
        initializeScrollView();
        TraceLog.exitLog();
        return vehicleSettingsListFragmentView;
    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                    mScrollerFragment).commitAllowingStateLoss();
            mScrollerFragment.addScrollFragmentInteractionListener(this);
            mRecyclerViewVehicleSettingsList.setFastScrollEnabled(false);
        } else {
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                    mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSLF initializeScrollView");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onResume method
     */
    @Override
    public void onResume() {
        super.onResume();
        if (!mData.getFragStopObserver()) {
            mVehicleSettingsListPresenter.startObserver();
        }
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        if (mData.getmVehicleSettingListIndex() != VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX) {
            if (mData.getmVehicleSettingListTop() == VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX) {
                mData.setmVehicleSettingListTop(VehicleHmiConstants.DEFAULT_INT_VALUE);
            }
            mLinearLayoutManager.scrollToPositionWithOffset(mData.getmVehicleSettingListIndex(),
                    mData.getmVehicleSettingListTop());
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSLF onResume");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, " VSLF-onResume : ");
        mVehicleSettingsListPresenter.loadSettingsList();
        updateSelectedListItem(false);
    }

    /**
     * @brief Invokes the onPause method
     */
    @Override
    public void onPause() {
        // To pick the latest first mIndex while switching
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, " VSLF-onPause : ");
        mData.setmVehicleSettingListIndex(mLinearLayoutManager.findFirstVisibleItemPosition());
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        //To pick the view from the child at zero mIndex
        View v = mRecyclerViewVehicleSettingsList.getChildAt(VehicleHmiConstants.ZERO_INDEX);

        //To get the Top mIndex of the Recycler view
        mData.setmVehicleSettingListTop((v == null) ? VehicleHmiConstants.ZERO_INDEX : (v.getTop()
                - mRecyclerViewVehicleSettingsList.getPaddingTop()));
        mVehicleSettingsListPresenter.stopObserver();
        mData.setFragStopObserver(false);
        super.onPause();
    }


    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mHandler.postDelayed(() -> {
            if (null != mVehicleSettingsListPresenter) {
                mVehicleSettingsListPresenter.onRefreshLanguageList();
            }
        }, 300);
        TraceLog.exitLog();
    }

    /**
     * @param verticalDisplacement : vertical displacement of scroll bar.
     * @brief Method to trigger after scroll.
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            if (mLinearLayoutManager.findLastVisibleItemPosition()
                    - mLinearLayoutManager.findFirstVisibleItemPosition()
                    == mRecyclerViewVehicleSettingsList.getAdapter().getItemCount() - 1) {
                mRecyclerViewVehicleSettingsList.smoothScrollToPosition(verticalDisplacement);
            } else {
                mRecyclerViewVehicleSettingsList.scrollToPosition(verticalDisplacement);
            }

        } else {
            mRecyclerViewVehicleSettingsList.stopScroll();
            mRecyclerViewVehicleSettingsList.scrollBy(mDisplacement, verticalDisplacement);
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
        Context context = null;
        if (null != getContext()) {
            context = getContext().getApplicationContext();
        }
        try {
            color = Util.getColorFromResourceManager(context, colorName);
        } catch (NoSuchFieldError noSuchFieldError) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_NAME_NOT_FOUND_EXCEPTION,
                    String.valueOf(noSuchFieldError));
        }
        TraceLog.exitLog();
        return color;
    }

    /**
     * @brief : This method is used to trigger Ign popup.
     */
    private void triggerIgnPopup() {
        if (mData.isSelectedSettingsTab() && null != mVehicleSettingsListPresenter) {
            int ignStatus = mVehicleSettingsListPresenter.getworkingConditions();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIST_FRAGMENT_TRIGGER_IGN_POPUP,
                    ignStatus);
            if (ignStatus ==  VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                        .Kind.SHOW_IGN_OFF_POPUP, VehicleHmiConstants.ZERO_INDEX);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "refreshSettingListAfterIgnOffOn popup not allowed");
            }
        }
    }


    /**
     * @param settingsItem : List of Settings items.
     * @brief Method to update Settings list items.
     */
    @Override
    public void updateSettingsList(ArrayList<SettingsListItem> settingsItem) {
        TraceLog.entryLog();
        triggerIgnPopup();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_LIST);
        mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsItem.clone();
        mRecyclerViewVehicleSettingsList.setLayoutManager(mLinearLayoutManager);
        mVehicleSettingsListAdapter = new VehicleSettingsListAdapter(settingsItem,
                this, true);
        mRecyclerViewVehicleSettingsList.setAdapter(mVehicleSettingsListAdapter);

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

            mScrollListener = new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement += dy;
                    mDisplacement = mScrollerFragment.onScrollComplete(mRecyclerViewVehicleSettingsList);
                    mRecyclerViewVehicleSettingsList.calculatePageCount(mVehicleSettingsListAdapter);
                    if (mLinearLayoutManager != null && mVehicleSettingsListAdapter != null) {
                        mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mVehicleSettingsListAdapter.getItemCount());
                    }

                }
            };
            mRecyclerViewVehicleSettingsList.addOnScrollListener(mScrollListener);
            mOnGlobalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    Context context = null;
                    if (null != getContext()) {
                        context = getContext().getApplicationContext();
                    }
                    if (isAdded() && context != null) {
                        if (mScrollerFragment != null) {
                            final int current = mRecyclerViewVehicleSettingsList
                                    .computeVerticalScrollOffset();
                            int initialPosition = VehicleHmiConstants.ZERO_INDEX;
                            if (mDisplacement > VehicleHmiConstants.ZERO_INDEX) {
                                mScrollerFragment.initialize((int) context.getResources()
                                                .getDimension(R.dimen.vf_setting_list_item_height), mDisplacement,
                                        mRecyclerViewVehicleSettingsList);
                            } else {
                                mScrollerFragment.initialize((int) context.getResources()
                                                .getDimension(R.dimen.vf_setting_list_item_height),
                                        initialPosition, mRecyclerViewVehicleSettingsList);
                            }
                            mRecyclerViewVehicleSettingsList
                                    .calculatePageCount(mVehicleSettingsListAdapter);
                            if (mLinearLayoutManager != null && mVehicleSettingsListAdapter != null) {
                                mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                        mVehicleSettingsListAdapter.getItemCount());
                            }
                            mDisplacement = current;
                        }
                    }
                }
            };

            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mViewTreeObserver = mRecyclerViewVehicleSettingsList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }

        } else {
            mRecyclerViewVehicleSettingsList.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mRecyclerViewVehicleSettingsList.calculatePageCount(mVehicleSettingsListAdapter);
                    mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mVehicleSettingsListAdapter.getItemCount());
                }
            });

            mRecyclerViewVehicleSettingsList.getViewTreeObserver()
                    .addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            if (mRecyclerViewVehicleSettingsList != null) {
                                mListPageScrollerFragment.initialize(mRecyclerViewVehicleSettingsList.getHeight());
                                mRecyclerViewVehicleSettingsList.calculatePageCount(mVehicleSettingsListAdapter);
                                mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                        mVehicleSettingsListAdapter.getItemCount());
                            }
                        }
                    });
        }

        boolean visibility = true;
        if (settingsItem.size() <= VehicleHmiConstants.CURRENT_SETTING_DETAIL_VERTICAL_SPAN) {
            visibility = false;
        }
        showScrollButton(visibility);

        TraceLog.exitLog();
    }

    /**
     * @param settingsListItems : List of settings main list.
     * @brief Method to update changed Settings main list.
     */
    @Override
    public void updateChangedSettingsList(ArrayList<SettingsListItem> settingsListItems) {
        TraceLog.entryLog();
        triggerIgnPopup();
        if (settingsListItems != null && settingsListItems.size() > 0) {
            mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsListItems.clone();

            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                    && mVehicleSettingsListPresenter != null && mVehicleSettingsListPresenter.isReturnFromLanguage()) {
                mVehicleSettingsListPresenter.setReturnFromLanguage(false);
            }
            mVehicleSettingsListAdapter.setSettingsList(mSettingDetailListItems);
            mVehicleSettingsListAdapter.notifyDataSetChanged();

            if (null != mLoggerInstance) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show keysense fragment.
     */
    @Override
    public void showKeySenseKeyPadValidationFragment() {
        KeySenseKeyPadFragment mKeySenseKeypadDeactivation;
        int timerStatus = mVehicleSettingsListPresenter.getKeySenseTimerStatus();
        TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG, "showKeySenseKeyPad "
                + " getKeySenseTimerStatus " + timerStatus);
        mLoggerInstance.info(VehicleHmiLogId.KEYSENSE_TIMER_STATUS, timerStatus);
        if (getFragmentManager() != null && timerStatus == VehicleHmiConstants.KeySenseTimer.STOP) {
            mLoggerInstance.info(VehicleHmiLogId.KEYSENSE_KEYPAD_SHOW);
            mKeySenseKeypadDeactivation = new KeySenseKeyPadFragment();
            mKeySenseKeypadDeactivation.show(getFragmentManager(), "KeySense");
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG, "showKeysensePinEntryBlocked "
                    + timerStatus);
            mVehicleSettingsListPresenter.showKeysensePinEntryBlocked(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_SETUP_BLOCKED);
            mVehicleSettingsListPresenter.startTimer();
        }
    }

    @Override
    public void notifyCloseKeypad() {
        clearDialogs();
    }

    /**
     * @brief Method to close keypad
     */
    @Override
    public void closeKeypad() {
        clearDialogs();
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
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (mLinearLayoutManager != null && mVehicleSettingsListAdapter != null && mScrollerFragment != null) {
                    mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mVehicleSettingsListAdapter.getItemCount());
                }
            }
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
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MAIN_SETTING_LIST_CLICK, position);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MAIN_SETTING_LIST_CLICK_ITEM,
                mSettingDetailListItems.get(position).toString());
        mData.clearSelectedPositions();
        mData.clearmPickedPositions();
        if (!mSettingDetailListItems.get(position).getIsEnable()) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP,
                    mSettingDetailListItems.get(position).getSettingId());
            mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                    .Kind.SHOW_IGN_OFF_POPUP, mSettingDetailListItems.get(position).getSettingValue());
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            if (mSettingDetailListItems.get(position).getRestrictionStatus()
                    == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {
                mVehicleSettingsListPresenter.loadSettingsDetails(mSettingDetailListItems.get(position)
                        .getSettingId(), mSettingDetailListItems.get(position).getSettingValue());
            } else if (mSettingDetailListItems.get(position).getRestrictionStatus()
                    == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                    && mSettingDetailListItems.get(position).getSettingId()
                    == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                        .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                        mSettingDetailListItems.get(position).getSettingValue());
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
        if (mData.getmVehicleSettingListPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.VALUE_INVALID);
            mVehicleSettingsListAdapter.updateSelectedListItem(mData
                    .getmVehicleSettingListPickedPosition(), true);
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
        if (mPickedPosition != VehicleHmiConstants.VALUE_INVALID) {
            mData.getmExternalKeyRefForSettingsListAdapter().handleTuneKnobEnterPressed();
        }
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mSettingDetailListItems.size() != 0
                && mSettingDetailListItems.size() - 1 > mPickedPosition) {
            int tempPreviousPos = mPickedPosition;
            mPickedPosition++;
            if (checkNextFeatureEnable()) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTuneKnobRightScroll "
                        + mPickedPosition);
                updateSelectedListItem(true);
            } else {
                mPickedPosition = tempPreviousPos;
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
        mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        if (mSettingDetailListItems.get(mPickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(mPickedPosition).getIsEnable())) {
            if (mSettingDetailListItems.size() - VehicleHmiConstants.DECREMENT_VALUE > mPickedPosition) {
                mPickedPosition++;
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "checkNextFeatureEnable "
                        + mPickedPosition);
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
        mPreviousFeatureEnableSatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        if (mSettingDetailListItems.get(mPickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(mPickedPosition).getIsEnable())) {
            if (mPickedPosition > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mPickedPosition--;
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "checkPreviousFeatureEnable "
                        + mPickedPosition);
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
        if (mSettingDetailListItems.size() != 0
                && mPickedPosition > 0) {
            int tempPreviousPos = mPickedPosition;
            mPickedPosition--;
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTuneKnobLeftScroll "
                    + mPickedPosition);
            if (checkPreviousFeatureEnable()) {
                updateSelectedListItem(true);
            } else {
                mPickedPosition = tempPreviousPos;
            }
        } else if (mSettingDetailListItems.size() != 0
                && mPickedPosition == VehicleHmiConstants.INVALID_INT_VALUE) {
            int tempPreviousPos = mPickedPosition;
            mPickedPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;
            if (checkNextFeatureEnable()) {
                updateSelectedListItem(true);
            } else {
                mPickedPosition = tempPreviousPos;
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
    public static void assignArrowWithValueViewHolderReference(
            VehicleSettingsListAdapter.VehicleSettingsListViewHolder holder) {
        TraceLog.entryLog();
        Data.getInstance().setmExternalKeyRefForSettingsListAdapter(holder);
        TraceLog.exitLog();
    }

    /**
     * @param scrollToPosition : boolean to check adapter scroll.
     * @brief Method to update the Selected Item using Hard Control.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();

        if (scrollToPosition) {
            mRecyclerViewVehicleSettingsList.scrollToPosition(mPickedPosition);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SCROLL_TO_POSITION_FALSE);
        }
        mVehicleSettingsListAdapter.updateSelectedListItem(mPickedPosition,
                scrollToPosition);
        TraceLog.exitLog();
    }

    /**
     * @param status : boolean.
     * @brief Method to show toast in Main List in Settings Tab
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        if (!status) {
            Toast.makeText(getContext().getApplicationContext(),
                    "Functionality Not Implemented", Toast.LENGTH_LONG).show();
        }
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
        if (isAdded() && mVehicleSettingsListAdapter != null) {
            mVehicleSettingsListAdapter.notifyDataSetChanged();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief Method to clear dialog fragment.
     */
    public void clearDialogs() {
        TraceLog.entryLog();
        String[] fragments = {"KeySense"};
        FragmentManager accountFragmentManager = getFragmentManager();
        FragmentTransaction clearTransaction = null;
        if (accountFragmentManager != null) {
            clearTransaction = accountFragmentManager.beginTransaction();
            for (String popupName : fragments) {
                Fragment accountDialogFragment = accountFragmentManager.findFragmentByTag(popupName);
                if (accountDialogFragment != null) {
                    clearTransaction.remove(accountDialogFragment);
                }
            }
        }
        if (clearTransaction != null) {
            clearTransaction.commitAllowingStateLoss();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroyView fragment
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsListFragment"
                + "onDestroyView() called");
        if (mRecyclerViewVehicleSettingsList != null) {
            mRecyclerViewVehicleSettingsList.setAdapter(null);
            if (mOnGlobalLayoutListener != null) {
                if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                    mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
                } else {
                    mViewTreeObserver = mRecyclerViewVehicleSettingsList.getViewTreeObserver();
                    mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
                }
            }
            if (mScrollListener != null) {
                mRecyclerViewVehicleSettingsList.removeOnScrollListener(mScrollListener);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "AudioSettingsPortraitListFragment "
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
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSLF onDestroy");
        mVehicleSettingsListPresenter = null;
        mRecyclerViewVehicleSettingsList = null;
        mAudioManager = null;
        mListPageScrollerFragment = null;
        super.onDestroy();

    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        mHandler.removeCallbacksAndMessages(null);
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        super.onDetach();
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleMainActivityLayoutHandler class.
     */
    private static class VehicleSettingsListFragmentHandler extends Handler {

    }

}
