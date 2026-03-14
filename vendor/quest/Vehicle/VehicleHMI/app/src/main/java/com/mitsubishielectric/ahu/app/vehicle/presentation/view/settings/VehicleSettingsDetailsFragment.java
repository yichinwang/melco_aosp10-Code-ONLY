/**
 * @file VehicleSettingsDetailsFragment.java
 * @brief VehicleSettingsDetailsFragment loads view for Settings detail.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.FROM_VEHICLE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.STATUS_CODE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;

import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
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
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AudioSettingsPortriatContainerFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.TrustedCredentialsFragment;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief VehicleSettingsDetailsFragment loads view for Settings detail.
 */
public class VehicleSettingsDetailsFragment extends Fragment implements IVehicleSettingsDetailView,
    VehicleSettingsDetailAdapter.ItemClickListener, View.OnClickListener, View.OnTouchListener,
    ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
    ScrollBarFragment.ScrollFragmentInteractionListener, ITrailerTypeClickEvent {


    /**
     * Variable for picked positions
     */
    private static List<Integer> sPickedPositions = new ArrayList<>();

    /**
     * Reference to ExternalKeyInputs for Toggle View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForToggle;

    /**
     * Reference to ExternalKeyInputs for Toggle View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForTextToggle;

    /**
     * Reference to ExternalKeyInputs for Toggle View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForMultiTextToggle;

    /**
     * Reference to ExternalKeyInputs for Increment/Decrement View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForSelector;

    /**
     * Reference to ExternalKeyInputs for Radio View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForRadio;

    /**
     * Reference to ExternalKeyInputs for Radio Two Rows View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForRadioTwoRows;

    /**
     * Reference to ExternalKeyInputs for Arrow View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForArrow;

    /**
     * Reference to ExternalKeyInputs for Select View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForSelect;

    /**
     * Reference to ExternalKeyInputs for Select Radio View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForSelectRadio;

    /**
     * Reference to ExternalKeyInputs for Default View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForDefault;

    /**
     * Reference to ExternalKeyInputs for Arrow With value View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForArrowWithValue;

    /**
     * Reference to ExternalKeyInputs for Buttons View Holder.
     */
    private static IExternalKeyEvent sExternalKeyRefForButtons;

    private static IExternalKeyEvent sExternalKeyRefForArrorwIcon;


    /**
     * Reference to handle Increment/Decrement for Tune Knob Hard Control.
     */
    private boolean mHandleExternalKnobIncrementDecrement;

    /**
     * Reference to store back arrow press.
     */
    private boolean mBackPressed = false;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Toast
     */
    private Toast mToast = null;

    /**
     * Instance of VehicleSettingsDetailFragment.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
        new VehicleSettingsDetailPresenter(this, null);

    /**
     * Instance of VehicleSettingsPropertyPool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool =
        VehicleSettingsPropertyPool.getInstance();

    /**
     * Instance of Recycler View where the Settings Details are listed.
     */
    private FastScrollRecyclerView mVehicleSettingsDetailsRecyclerView;

    /**
     * Instance of the TextView to show Settings Name.
     */
    private TextView mTextViewHeader;

    /**
     * Instance of the TextView to data not found.
     */
    private TextView mTextViewDataNotFound;

    /**
     * Instance of the ImageButton for back button.
     */
    private ImageView mImageButtonBack;

    /**
     * Instance of the ProgressBar for showing progress.
     */
    private RelativeLayout mProgressBar;

    /**
     * Instance of the ProgressBar for showing progress.
     */
    private LinearLayout mHeaderLayout;
    /**
     * Instance of the ScrollBAr for showing progress.
     */
    private FrameLayout mScrollBar;
    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = VehicleHmiConstants.DISPLACEMENT;

    /**
     * Instance of VehicleSettingsDetailAdapter.
     */
    private VehicleSettingsDetailAdapter mVehicleSettingsDetailAdapter;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Reference to Setting Detail List Items.
     */
    private ArrayList<SettingsListItem> mSettingDetailListItems = new ArrayList<>();

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mPickedPosition = VehicleHmiConstants.VALUE_INVALID;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of the RealativeLayoutBlank screen
     */
    private RelativeLayout mBlankSpace;

    /**
     * Member variable to know weather it is clock shortcut
     */
    private boolean mIsClockShortcutPage = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;

    /**
     * Variable to hold dab categories opened status.
     */
    private boolean mDabCategoriesOpened = false;

    /**
     * Variable to hold radio setup screen opened status.
     */
    private boolean mRadioSetupScreenOpened = false;

    /**
     * Variable to hold radio setup screen with Bank Scroller status.
     */
    private boolean mIsWithBankScroller;

    /**
     * Reference to store current view index
     */
    private int mViewListSize;

    /**
     * Variable to store mSetting Id.
     */
    private int mSettingId = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to to know weather source screen is settings container or not
     */
    private boolean mIsFromSettingsContainer = false;

    /**
     * Variable for Vehicle Settings container callback.
     */
    private IVehicleSettingsContainerView mIVehicleSettingsContainerView;

    /**
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * Instance of the handler
     */

    private VehicleSettingsDetailsFragmentHandler mHandler = new VehicleSettingsDetailsFragmentHandler();

    /**
     * Variable to know the status of Recycler View load
     */
    private boolean mIsRecyclerViewLoaded = false;

    /**
     * Variable to Check from Clock And date page
     */
    private int mShowClockAndDate;

    /**
     * Variable for BankScroller add  callback
     */
    private IVehicleSettingsDetailsAddListener mSettingsDetailsAddCallback;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Instance of Data class
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of IVehicleSettingsInfoListener
     */
    private IVehicleSettingsInfoListener mVehicleSettingsInfoListener;

    /**
     * Instance of Setting Info ID
     */
    private int mSettingInfoId = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * constant for speed.
     */
    private double mSpeedConst;

    /**
     * Instance of VsmServiceInterfaceManager.
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager = VsmServiceInterfaceManager
            .getInstance();

    /**
     * Variable to store next feature enable status.
     */
    private boolean mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;

    /**
     * Variable to store previous feature enable status.
     */
    private boolean mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;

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
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onCreateView called");
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mSpeedConst = Util.getSpeedConstant();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        // View to inflate the layout for this fragment.
        View vehicleSettingsDetailFragmentView = inflater.inflate(R.layout
            .fragment_vehicle_settings_detail, container, false);
        getInitExtra();
        initViews(vehicleSettingsDetailFragmentView);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        BounceViewHelper.addRecyclerView(mVehicleSettingsDetailsRecyclerView);
        checkVisibility();
        initializeScrollView();
        mBackPressed = false;
        mViewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        loadData();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SET_VISIBLITY_CONTROL_I, " setVisibilityOfControls 1");
            setVisibilityOfControls();
        }
        boolean setPosition = getArguments().getBoolean(VehicleHmiConstants.EXTRA_SET_DETAIL_PAGE_POSITION);

        if (setPosition) {
            mVehicleSettingsDetailPresenter.getSelectedPosition();
        }

        mImageButtonBack.setOnClickListener(this);
        mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;

        TraceLog.exitLog();
        return vehicleSettingsDetailFragmentView;
    }

    /**
     * @param view               - View
     * @param savedInstanceState - saved instance state
     * @brief - Callback method
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onViewCreated");
        if (null != mSettingsDetailsAddCallback) {
            mSettingsDetailsAddCallback.onVehicleSettingsDetailsAdded();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "mSettingsDetailsAddCallback null");
        }
    }

    /**
     * @param vehicleSettingsDetailFragmentView : Vehicle Settings details view
     * @brief : Initialize Views
     */
    private void initViews(View vehicleSettingsDetailFragmentView) {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF initViews called");
        mTextViewHeader = vehicleSettingsDetailFragmentView.findViewById(R.id
            .text_view_settings_details_header);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mImageButtonBack = vehicleSettingsDetailFragmentView.findViewById(R.id
            .vehicle_detail_image_button_back);
        mProgressBar = vehicleSettingsDetailFragmentView.findViewById(R.id
            .progress_bar_indicator_layout);
        mBlankSpace = vehicleSettingsDetailFragmentView.findViewById(R.id
            .r1RelativeLayout_blank);
        mHeaderLayout = vehicleSettingsDetailFragmentView.findViewById(R.id.vehicle_detail_header_layout);
        mScrollBar = vehicleSettingsDetailFragmentView.findViewById(R.id.frame_layout_scroll_bar_detail);
        mTextViewDataNotFound = vehicleSettingsDetailFragmentView.findViewById(R.id.text_view_no_data_found);
        mVehicleSettingsDetailsRecyclerView = vehicleSettingsDetailFragmentView
            .findViewById(R.id.rv_settings_details_list);
        mVehicleSettingsDetailsRecyclerView.setPopupBgColor(
            getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mVehicleSettingsDetailsRecyclerView.setPopupTextColor(
            getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mVehicleSettingsDetailsRecyclerView.setThumbColor(
            getColor(UiResourceConstant.COLOR_SCROLLBAR));
        mVehicleSettingsDetailsRecyclerView.setThumbInactiveColor(
            getColor(UiResourceConstant.COLOR_INACTIVE_SCROLLBAR));
        mVehicleSettingsDetailsRecyclerView.setTrackColor(
            getColor(UiResourceConstant.COLOR_TRACK));
    }

    /**
     * @brief : Load Data
     */
    private void loadData() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF loadData called");
        mShowClockAndDate = getArguments().getInt(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS);
        if (mShowClockAndDate > 0 && (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {
            if (sPickedPositions == null) {
                sPickedPositions = new ArrayList<>();
            } else {
                sPickedPositions.clear();
            }
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
            }, 100);
        }
        if (mShowClockAndDate == VehicleHmiConstants.SettingDetailExtra.CLOCK_AND_DATE_SETTING) {
            mIsClockShortcutPage = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
            mVehicleSettingsDetailPresenter.loadClockAndDateDetails();
        } else if (mShowClockAndDate == VehicleHmiConstants.SettingDetailExtra.MY_PROFILE_SETTING) {
            mVehicleSettingsDetailPresenter.loadMyProfileDetails();
        } else if (mShowClockAndDate == VehicleHmiConstants.SettingDetailExtra.NOTIFICATION_SETTING) {
            mVehicleSettingsDetailPresenter.loadNotificationDetails();
        } else if (mShowClockAndDate == VehicleHmiConstants.SettingDetailExtra.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
            mHeaderLayout.setVisibility(View.GONE);
            mVehicleSettingsDetailPresenter.loadSystemTrustedCredentials();
        } else {
            mVehicleSettingsDetailPresenter.loadSettingsDetailList();
        }
    }

    /**
     * @brief : Check and Do visibility of views
     */
    private void checkVisibility() {
        mTextViewDataNotFound.setVisibility(View.GONE);
        if (mIsFromSettingsContainer || mShowClockAndDate == VehicleHmiConstants
            .SettingDetailExtra.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
            mHeaderLayout.setVisibility(View.GONE);
        } else {
            mHeaderLayout.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to Initialize Scroll View.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollerFragment = new ScrollBarFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar_detail, mScrollerFragment)
                    .commitAllowingStateLoss();
            mVehicleSettingsDetailsRecyclerView.setFastScrollEnabled(false);
            mScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_detail,
                mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Get intent extra from Bundle
     */
    private void getInitExtra() {
        Bundle bundleArgs = getArguments();
        if (null != bundleArgs) {
            if (bundleArgs.containsKey(VehicleHmiConstants.BUNDLE_VEHICLE_SETTINGS_SOURCE_SCREEN)) {
                mIsFromSettingsContainer = bundleArgs.getBoolean(
                    VehicleHmiConstants.BUNDLE_VEHICLE_SETTINGS_SOURCE_SCREEN);
            } else {
                mIsFromSettingsContainer = false;
            }
        }
    }

    /**
     * @param verticalDisplacement : int vertical displacement
     * @brief Method to to listen Scroll.
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();

        if (mVehicleSettingsDetailsRecyclerView != null) {
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition()
                        == mVehicleSettingsDetailsRecyclerView.getAdapter().getItemCount() - 1) {
                    mVehicleSettingsDetailsRecyclerView.smoothScrollToPosition(verticalDisplacement);
                } else {
                    mVehicleSettingsDetailsRecyclerView.scrollToPosition(verticalDisplacement);
                }
            } else {
                mVehicleSettingsDetailsRecyclerView.stopScroll();
                mVehicleSettingsDetailsRecyclerView.scrollBy(mDisplacement, verticalDisplacement);
            }
        }
        if (mHandleExternalKnobIncrementDecrement) {
            mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NO_OPAERAION_NEED_TO_PERFORM);

            log(Log.INFO, VehicleHmiConstants.TAG,
                "onTouch - no operation need to perform.");
        }
        resetTimeoutTimer();
        TraceLog.exitLog();
    }

    /**
     * @param settingId : int Setting Id.
     * @brief Method to Update Settings Details header.
     */
    @Override
    public void updateSettingsDetailsHeader(int settingId) {
        TraceLog.entryLog();
        mSettingId = settingId;
        // Added t handle the null pointer issue
        if (mUtil == null) {
            mUtil = new Util();
        }
        if (mTextViewHeader != null) {
            if (mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                if (!Util.getStoredTrailerName(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER).equals("")) {
                    mTextViewHeader.setText(new Util().getCurrentTrailerStringFromTrailerValue(getContext(),
                            Util.getStoredTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER))
                            + " | " + mUtil.propertyToStringHeader(getContext(), settingId));
                } else {
                    mTextViewHeader.setText(mUtil.propertyToStringHeader(getContext(),
                            settingId));
                }
            } else if (mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3
                    || mSettingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4) {
                if (Util.getStoredTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER)
                        != VehicleHmiConstants.INVALID_INT_VALUE) {
                    mTextViewHeader.setText(new Util().getCurrentTrailerStringFromTrailerValue(getContext(),
                            Util.getStoredTrailerNumber(getContext(),
                                    VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER)));
                } else {
                    try {
                        mTextViewHeader.setText(mUtil.propertyToStringHeader(getContext(),
                                settingId));
                    } catch (RuntimeException exception) {
                        TraceLog.exceptionLog(VehicleHmiConstants.TAG, exception);
                    }
                }

            } else {
                mTextViewHeader.setText(mUtil.propertyToStringHeader(getContext(),
                        settingId));
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param settingListItems : int Setting Id.
     * @brief Method to Update Settings Details list.
     */
    @Override
    public void updateSettingsDetailList(ArrayList<SettingsListItem> settingListItems) {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailPresenter == null) {
            mVehicleSettingsDetailPresenter =
                    new VehicleSettingsDetailPresenter(this, null);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updateSettingsDetailList Presenter is null");
        }
        if (isAdded() && isResumed() && mVehicleSettingsDetailsRecyclerView != null) {
            int ignitionStatus = mVehicleSettingsDetailPresenter.getworkingConditions();
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VSDF updateSettingsDetailList ignitionStatus: " + ignitionStatus);
            reInitializeLoggerInstance();
            if (settingListItems != null && settingListItems.size() > VehicleHmiConstants.ZERO_VALUE) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_DETAIL_LIST_SIZE,
                        settingListItems.size());
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingListItems.clone();
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "VehicleSettingsDetailsFrag:updateSettingsDetailList(): First item:"
                                + mSettingDetailListItems.get(0).getSettingId() + "Name:"
                                + mSettingDetailListItems.get(0).getSettingName());
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTINGS_DETAIL_LIST,
                        "VehicleSettingsDetailsFrag:updateSettingsDetailList(): First item:"
                                + mSettingDetailListItems.get(0).getSettingId() + "Name:"
                                + mSettingDetailListItems.get(0).getSettingName());
                mIsRecyclerViewLoaded = false;
                mVehicleSettingsDetailsRecyclerView.setLayoutManager(mLinearLayoutManager);
                mVehicleSettingsDetailAdapter = new VehicleSettingsDetailAdapter(
                        settingListItems, this, true);
                mVehicleSettingsDetailsRecyclerView.setAdapter(mVehicleSettingsDetailAdapter);

                if (ignitionStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
                    if (null != mSettingsDetailsAddCallback) {
                        mSettingsDetailsAddCallback.onVehicleSettingsDetailsAdded();
                    } else {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                "mSettingsDetailsAddCallback null");
                    }
                }
                if (mData != null) {
                    mData.setmIsReturnFromPopup(false);
                    mData.setmIsExternalKeyPress(false);
                    if (mData.getmIsReturnFromAudio()
                            && (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
                        mData.setmIsReturnFromAudio(false);
                        setRecyclerViewInitialStatus();
                    }
                }
                mVehicleSettingsDetailPresenter.updateDriverDistractionStatus();
                if (mScrollerFragment == null) {
                    mScrollerFragment = new ScrollBarFragment();
                }
                if (mScrollListener == null) {
                    mScrollListener = new RecyclerView.OnScrollListener() {
                        /**
                         * @param recyclerView : Object of the recycler view.
                         * @param dx           : Horizontal displacement.
                         * @param dy           : Vertical displacement.
                         * @brief Method notifies the Scroll Bar that the scroll view has changed.
                         */
                        @Override
                        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                            super.onScrolled(recyclerView, dx, dy);
                            if (isAdded() && mVehicleSettingsDetailAdapter != null) {
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                    mDisplacement = mScrollerFragment
                                            .onScrollComplete(mVehicleSettingsDetailsRecyclerView);
                                    mVehicleSettingsDetailsRecyclerView
                                            .calculatePageCount(mVehicleSettingsDetailAdapter);
                                    mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                            mVehicleSettingsDetailAdapter.getItemCount());
                                } else {
                                    mVehicleSettingsDetailsRecyclerView
                                            .calculatePageCount(mVehicleSettingsDetailAdapter);
                                    mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                            mVehicleSettingsDetailAdapter.getItemCount());
                                }
                            } else {
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                            }

                        }
                    };
                    mVehicleSettingsDetailsRecyclerView.addOnScrollListener(mScrollListener);
                }
                // Vertical ScrollBar initialization.
                if (mOnGlobalLayoutListener == null) {
                    mOnGlobalLayoutListener = () -> {
                        if (isAdded() && getContext() != null) {
                            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                if (getContext() != null && !mIsRecyclerViewLoaded) {
                                    mIsRecyclerViewLoaded = true;
                                    final int current = mVehicleSettingsDetailsRecyclerView
                                            .computeVerticalScrollOffset();
                                    int initialPosition = 0;
                                    if (mDisplacement > 0) {
                                        mScrollerFragment.initialize((int) getContext().getResources()
                                                        .getDimension(R.dimen.vf_setting_list_item_height),
                                                mDisplacement,
                                                mVehicleSettingsDetailsRecyclerView);
                                    } else {
                                        mScrollerFragment.initialize((int) getContext().getResources()
                                                        .getDimension(R.dimen.vf_setting_list_item_height),
                                                initialPosition, mVehicleSettingsDetailsRecyclerView);
                                        mDisplacement = initialPosition;
                                    }
                                    mVehicleSettingsDetailsRecyclerView.getViewTreeObserver()
                                            .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
                                    if (mVehicleSettingsDetailAdapter != null) {
                                        mVehicleSettingsDetailsRecyclerView
                                                .calculatePageCount(mVehicleSettingsDetailAdapter);
                                        mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                                mVehicleSettingsDetailAdapter.getItemCount());
                                    }
                                    mDisplacement = current;
                                }
                            } else {
                                mListPageScrollerFragment.initialize(mVehicleSettingsDetailsRecyclerView.getHeight());
                                if (mVehicleSettingsDetailAdapter != null) {
                                    mVehicleSettingsDetailsRecyclerView
                                            .calculatePageCount(mVehicleSettingsDetailAdapter);
                                    mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                            mVehicleSettingsDetailAdapter.getItemCount());
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                        }
                    };
                    mVehicleSettingsDetailsRecyclerView.getViewTreeObserver()
                            .addOnGlobalLayoutListener(mOnGlobalLayoutListener);
                }
                boolean visibility = true;
                updateSelectedListItem(false);
                mPickedPosition = INVALID_INT_VALUE;
                showScrollButton(visibility);
                mTextViewDataNotFound.setVisibility(View.GONE);

                if (mSettingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                    TrustedCredentialsFragment parentFrag = ((TrustedCredentialsFragment) this.getParentFragment());
                    parentFrag.hideProgressBar();
                } else if (mSettingId == SysInterfaceConstant.Kind.RADIO_SET_UP) {
                    TraceLog.log(Log.INFO, "DAB_RADIO", "RADIO_SET_UP " + mSettingId);
                    mRadioSetupScreenOpened = true;
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "updateSettingsDetailList: Unknown SettingId");
                }

                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SET_VISIBLITY_CONTROL_II,
                            "setVisibilityOfControls 2");
                    setVisibilityOfControls();
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                            "settingListItems_SIZE:" + settingListItems.size());
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_SIZE,
                            "settingListItems_SIZE:" + settingListItems.size());
                    if (settingListItems.size() == 0) {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                "VSDF- updateSettingsDetailList() "
                                        + "mVehicleSettingsDetailsRecyclerView gone" + settingListItems.size());
                        mVehicleSettingsDetailsRecyclerView.setVisibility(View.GONE);
                        mTextViewDataNotFound.setVisibility(View.VISIBLE);
                        mTextViewDataNotFound.setText(UiResourceConstant.NO_DATA_AVAILABLE);
                        mScrollBar.setVisibility(View.GONE);
                    } else {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                "VSDF- updateSettingsDetailList() "
                                        + "mVehicleSettingsDetailsRecyclerView visible size ="
                                        + settingListItems.size());
                        mVehicleSettingsDetailsRecyclerView.setVisibility(View.VISIBLE);
                        mTextViewDataNotFound.setVisibility(View.GONE);
                        mScrollBar.setVisibility(View.VISIBLE);
                    }
                }
            }
        } else {
            if (mLoggerInstance == null) {
                mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGS_FRAGMENT_NULL,
                        "VSDF updateSettingsDetailList isAdded(): " + isAdded() + ",isResumed(): " + isResumed());
            }
            TraceLog.exitLog();
        }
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
     * @param settingsListItems : List of settings detail.
     * @brief Method to update changed Settings details list.
     */
    @Override
    public void updateChangedSettingsDetails(ArrayList<SettingsListItem> settingsListItems) {
        TraceLog.entryLog();
        int mIgnStatus = -1;
        if (mVehicleSettingsDetailPresenter != null && mScreenSize != null) {
            reInitializeLoggerInstance();
            mIgnStatus = mVehicleSettingsDetailPresenter.getworkingConditions();

            int marketArea = VsmServiceInterfaceManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);

            int activeId = mVehicleSettingsDetailPresenter.getActiveSettingsDetailId();
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF updateChangedSettingsDetails activeId: "
                    + activeId);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_STG_LIST_IGN_STATUS_ACTIVE_ID_MARKET_AREA,
                new Integer[]{mIgnStatus,
                    activeId, marketArea});
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_STG_LIST_JUDGEMENT_TYPE_STATE_SCREEN_SIZE,
                new Integer[]{mVehicleSettingsDetailPresenter.getJudgmentType(),
                    mScreenSize.getData(),
                    mVehicleSettingsDetailPresenter.getJudgmentState()});
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GET_DRIVER_DISTRACTION_RESTRICTED,
                mData.getDriverDistraction());

            if (mIgnStatus == 0 && (mScreenSize.getData()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {
                mVehicleSettingsDetailPresenter.updateListView();
            } else if (mVehicleSettingsDetailPresenter.getJudgmentState()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                && mVehicleSettingsDetailPresenter.getJudgmentType()
                == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                && mData.getDriverDistraction()
                && marketArea == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM
                && (activeId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                || activeId == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY
                || activeId == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING
                || activeId == VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING)) {
                hideInfoPopup();
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mVehicleSettingsDetailPresenter.updateListView();
                } else {
                    mData.setmSelectedSettingIndex(mVehicleSettingsDetailPresenter.getSettingsSelectedIndex());
                    if (mIVehicleSettingsContainerView != null) {
                        mIVehicleSettingsContainerView.updateBankScroller();
                    }
                }

            } else {
                if (settingsListItems != null && !settingsListItems.isEmpty()
                    && settingsListItems.size() != mSettingDetailListItems.size()) {
                    mIsRecyclerViewLoaded = false;
                }


                if (settingsListItems != null) {
                    mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsListItems.clone();
                    if ((mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                        && (mVehicleSettingsDetailPresenter != null
                        && mVehicleSettingsDetailPresenter.isReturnFromLanguage())) {

                        mVehicleSettingsDetailPresenter.setReturnFromLanguage(false);
                        mVehicleSettingsDetailAdapter = new VehicleSettingsDetailAdapter(
                                settingsListItems, this, true);
                        if (mVehicleSettingsDetailsRecyclerView != null) {
                            mVehicleSettingsDetailsRecyclerView.setAdapter(mVehicleSettingsDetailAdapter);
                        }
                    } else {
                        if (mVehicleSettingsDetailAdapter == null) {
                            mVehicleSettingsDetailAdapter = new VehicleSettingsDetailAdapter(
                                settingsListItems, this, true);
                        }
                        mVehicleSettingsDetailAdapter.setSettingsDetailList(settingsListItems);
                        mVehicleSettingsDetailAdapter.notifyDataSetChanged();
                    }

                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DETAIL_ADAPTER_NOT_INITIALIZED);

                }
                mTextViewDataNotFound.setVisibility(View.GONE);

            }

            mData.setDriverDistraction(false);
            TraceLog.exitLog();
        }
    }

    /**
     * @param settingsDetailList : List of settings detail.
     * @brief Method to update third level Settings details list.
     */
    @Override
    public void updateListDetails(ArrayList<SettingsListItem> settingsDetailList) {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF updateListDetails called");
        TraceLog.entryLog();
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        mIsRecyclerViewLoaded = false;
        if (mBlankSpace != null) {
            //mBlankSpace.setVisibility(View.GONE);
        }
        reInitializeLoggerInstance();
        if (mVehicleSettingsDetailAdapter != null) {
            if (settingsDetailList != null) {

                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                        + " updateListDetails size : " + settingsDetailList.size()
                        + " viewListSize : " + viewListSize
                        + " mBackPressed : " + mBackPressed);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_LIST_DETAILS_ADAPTER,
                        "VehicleSettingsDetailsFragment "
                                + " updateListDetails size : " + settingsDetailList.size()
                                + " viewListSize : " + viewListSize + " mBackPressed : " + mBackPressed);
                if (mBackPressed
                    && viewListSize == VehicleHmiConstants.FIRST_INDEX) {
                    mData.setmIsBackPressed(mBackPressed);
                    if (mIVehicleSettingsContainerView != null) {
                        mIVehicleSettingsContainerView.updateBankScroller();
                    }
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SET_VISIBLITY_CONTROL_III,
                            "setVisibilityOfControls 3");
                        setVisibilityOfControls();
                    }
                    mBackPressed = false;
                    mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
                    mVehicleSettingsDetailAdapter.setSettingsDetailList(settingsDetailList);
                    mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsDetailList.clone();
                    mPickedPosition = VehicleHmiConstants.VALUE_INVALID;
                    mVehicleSettingsDetailAdapter.notifyDataSetChanged();
                    updateSelectedListItem(true);
                    setRecyclerViewInitialStatus();
                    mTextViewDataNotFound.setVisibility(View.GONE);
                } else {
                    mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
                    mVehicleSettingsDetailAdapter.setSettingsDetailList(settingsDetailList);
                    mVehicleSettingsDetailAdapter.notifyDataSetChanged();
                    if (mVehicleSettingsDetailsRecyclerView != null) {
                        if (mBackPressed && viewListSize != VehicleHmiConstants.SECOND_INDEX
                                && (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                || mScreenSize.getData() == CommonControlConstants.ScreenSize
                                .TEN_POINT_TWO_FIVE_INCH)) {
                            mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
                        } else if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
                        } else if (!mBackPressed) {
                            mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ELSE,
                                    "VehicleSettingsDetailAdapter invalid screen size and mBackPressed is true");
                        }
                    }
                    mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsDetailList.clone();
                    mPickedPosition = VehicleHmiConstants.VALUE_INVALID;
                    updateSelectedListItem(true);
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        if (mShowClockAndDate == VehicleHmiConstants
                            .SettingDetailExtra.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                            mHeaderLayout.setVisibility(View.GONE);
                        } else {
                            mHeaderLayout.setVisibility(View.VISIBLE);
                        }
                    }
                    if (mSettingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS
                        && settingsDetailList.size() == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        mTextViewDataNotFound.setVisibility(View.VISIBLE);
                        mTextViewDataNotFound.setText(Util.getStringResource(getContext(),
                            UiResourceConstant.NO_USER_CREDENTIALS));
                        mScrollBar.setVisibility(View.GONE);
                    } else {
                        mTextViewDataNotFound.setVisibility(View.GONE);
                        mScrollBar.setVisibility(View.VISIBLE);
                    }
                    if (mBackPressed && viewListSize == VehicleHmiConstants.SECOND_INDEX
                            && (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
                        setRecyclerViewInitialStatus();
                    }
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_OBJECT,
                    "VehicleSettingsDetailAdapter is null");
            }
            TraceLog.exitLog();
        }
    }

    @Override
    public void updateListDetailsForTrailer(ArrayList<SettingsListItem> settingsDetailList) {
        TraceLog.entryLog();
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        mIsRecyclerViewLoaded = false;
        if (settingsDetailList != null) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                    + " updateListDetails size : " + settingsDetailList.size()
                    + " viewListSize : " + viewListSize);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_LIST_FOR_TRAILER,
                "VehicleSettingsDetailsFragment "
                    + " updateListDetails size : " + settingsDetailList.size()
                    + " viewListSize : " + viewListSize);
            if (mBackPressed
                && viewListSize == VehicleHmiConstants.FIRST_INDEX) {
                if (mIVehicleSettingsContainerView != null) {
                    mIVehicleSettingsContainerView.updateBankScroller();
                }
                if (mScreenSize.getData()
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData()
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData()
                    == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SET_VISIBLITY_CONTROL_IV,
                        "setVisibilityOfControls 4");
                    setVisibilityOfControls();
                }
                mBackPressed = false;
                mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
                mVehicleSettingsDetailAdapter.setSettingsDetailList(settingsDetailList);
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsDetailList.clone();
                mVehicleSettingsDetailAdapter.notifyDataSetChanged();
                updateSelectedListItem(true);
                mTextViewDataNotFound.setVisibility(View.GONE);
            } else {
                mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
                mVehicleSettingsDetailAdapter.setSettingsDetailList(settingsDetailList);
                mVehicleSettingsDetailAdapter.notifyDataSetChanged();
                if (mVehicleSettingsDetailsRecyclerView != null) {
                    mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
                }
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsDetailList.clone();
                mPickedPosition = VehicleHmiConstants.VALUE_INVALID;
                updateSelectedListItem(true);
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    if (mShowClockAndDate == VehicleHmiConstants
                        .SettingDetailExtra.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                        mHeaderLayout.setVisibility(View.GONE);
                    } else {
                        mHeaderLayout.setVisibility(View.VISIBLE);
                    }
                    if (mBackPressed && viewListSize == VehicleHmiConstants.SECOND_INDEX) {
                        setRecyclerViewInitialStatus();
                    }
                }

                if (mSettingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS
                    && settingsDetailList.size() == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    mTextViewDataNotFound.setVisibility(View.VISIBLE);
                    mTextViewDataNotFound.setText(Util.getStringResource(getContext(),
                        UiResourceConstant.NO_USER_CREDENTIALS));
                    mScrollBar.setVisibility(View.GONE);
                } else {
                    mTextViewDataNotFound.setVisibility(View.GONE);
                    mScrollBar.setVisibility(View.VISIBLE);
                }


            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Recycler View Initial Status.
     */
    private void setRecyclerViewInitialStatus() {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailsRecyclerView != null) {
            if (mData.getmPickedPositions() != null && !mData.getmPickedPositions().isEmpty()
                    && mData.getSelectedPositions() != null
                    && !mData.getSelectedPositions().isEmpty()) {
                int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
                int index = mData.getSelectedPositions().size() - 1;
                int topPos = mData.getSelectedPositions().get(index);
                mData.removeSelectedPositions(index);

                int lastPosition = mData.getmPickedPositions().size() - 1;
                int pos = mData.getmPickedPositions().get(lastPosition);
                mData.removemPickedPositions(lastPosition);
                if (pos != VehicleHmiConstants.INVALID_INT_VALUE) {
                    Handler handler = new Handler();
                    if (viewListSize == VehicleHmiConstants.CONST_VALUE_TWO) {
                        handler.postDelayed(() -> {
                            mLinearLayoutManager.scrollToPositionWithOffset(pos, topPos);
                        }, VehicleHmiConstants.ZERO_VALUE);
                    } else {
                        handler.postDelayed(() -> {
                            mLinearLayoutManager.scrollToPositionWithOffset(pos, topPos);
                        }, 40);
                    }
                } else {
                    mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
                }
            } else {
                mVehicleSettingsDetailsRecyclerView.scrollToPosition(0);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param visibility : boolean.
     * @brief Method to show/hide scroll button in Detail List in Settings Tab
     */
    @Override
    public void showScrollButton(Boolean visibility) {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            if (mScrollerFragment == null) {
                mScrollerFragment = new ScrollBarFragment();
            }
            mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                mVehicleSettingsDetailAdapter.getItemCount());
        }
        TraceLog.exitLog();
    }

    /**
     * @param count : Tap number
     * @brief Method used to show toast/popup on Developer Options tap.
     */
    @Override
    public void onDeveloperOptionTap(int count) {
        if (mToast != null) {
            mToast.cancel();
        }
        String msg = String.format(Locale.getDefault(),
            "You are now %d steps away from being a developer.", count);
        mToast = Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT);
        mToast.show();
    }

    /**
     * @brief Method used to show toast/popup on Developer Options Enabled.
     */
    @Override
    public void onDeveloperOptionEnabled() {
        if (mToast != null) {
            mToast.cancel();
        }
        mToast = Toast.makeText(getActivity(), "Now you are a developer", Toast.LENGTH_SHORT);
        mToast.show();
    }

    /**
     * @brief Method used to show toast/popup on Developer Options is already Enabled.
     */
    @Override
    public void onDeveloperOptionAlreadyEnabled() {
        if (mToast != null) {
            mToast.cancel();
        }
        mToast = Toast.makeText(getActivity(), "You are already a developer", Toast.LENGTH_SHORT);
        mToast.show();
    }

    /**
     * @brief Method used to show toast/popup when SAM is disabled.
     */
    @Override
    public void onSamDisabled() {
        if (mToast != null) {
            mToast.cancel();
        }
        mToast = Toast.makeText(getActivity(), "Please apply SAM to be a developer!", Toast.LENGTH_SHORT);
        mToast.show();
    }

    /**
     * @param view     : view reference.
     * @param position : current position.
     * @brief Method to show/hide scroll button in Detail List in Settings Tab
     */
    @Override
    public void onLayoutClick(View view, int position) {
        mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
        resetTimeoutTimer();
    }

    /**
     * @param position : Item Position.
     * @param isUpdate : boolean
     * @param isTuneKnob : boolean
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onListClick(View v, int position, boolean isUpdate, boolean isTuneKnob) {

        if (!isTuneKnob) {
            if (mSettingDetailListItems.get(position).getSettingType()
                == VsmServiceInterfaceConstants
                .Kind.RESET
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
                mPickedPosition = VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX;
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "else "
                + " getAdapterPosition " + position + " mPickedPosition :" + mPickedPosition);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_LIST_CLICK,
                    "else " + " getAdapterPosition " + position + " mPickedPosition :" + mPickedPosition);
        }
        onListClick(v, position, isUpdate);
    }


    /**
     * @param position : Item Position.
     * @param isUpdate : boolean
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onListClick(View v, int position, boolean isUpdate) {
        mBackPressed = false;
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "onListClick VSDF -viewListSize : " + viewListSize
                        + " position : " + position + " id : "
                        + mSettingDetailListItems.get(position).getSettingId());
        if (viewListSize == 1) {
            mData.clearmPickedPositions();
        }
        try {
            int firstVisiblePos;
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                firstVisiblePos = mLinearLayoutManager.findFirstVisibleItemPosition();
                View topView = mVehicleSettingsDetailsRecyclerView.getChildAt(VehicleHmiConstants.ZERO_INDEX);
                int topPos = (topView == null) ? VehicleHmiConstants.ZERO_INDEX : (topView.getTop()
                        - mVehicleSettingsDetailsRecyclerView.getPaddingTop());
                mData.addSelectedPositions(topPos);
            } else {
                firstVisiblePos = mLinearLayoutManager.findFirstVisibleItemPosition();
                View topView = mVehicleSettingsDetailsRecyclerView.getChildAt(VehicleHmiConstants.ZERO_INDEX);
                int topPos = (topView == null) ? VehicleHmiConstants.ZERO_INDEX : (topView.getTop()
                        - mVehicleSettingsDetailsRecyclerView.getPaddingTop());
                mData.addSelectedPositions(topPos);
            }
            mData.addmPickedPositions(firstVisiblePos);
        } catch (NullPointerException ex) {
            mLoggerInstance.warn(VehicleHmiLogId
                    .VEHICLE_HMI_SYS_SETTING_LIST_NULL_EXCEPTION, ex.getMessage());
        }

        mData.setmVehicleSettingsDetailListsPickedPositions(sPickedPositions);
        TraceLog.log(Log.WARN, "SAMPLE", "KIND : " + mSettingDetailListItems.get(position).getSettingId());
        if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4) {
            if (VehicleSettingsDetailAdapter.sIsTrailerSurroundCameraAvailable) {
                Util.saveTrailerName(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER,
                    mUtil.getCurrentTrailer(getContext(), position - 1));
                Util.saveTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER, position - 1);
            } else {
                Util.saveTrailerName(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER,
                    mUtil.getCurrentTrailer(getContext(), position));
                Util.saveTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER, position);
            }
        }
        if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA) {
            TraceLog.log(Log.INFO, "Details:onListClick", "TRAILER_SURROUND_CAMERA");
            mVehicleSettingsDetailPresenter.trailerSurroundCameraClicked(mSettingDetailListItems.get(position));
            return;
        }
        if (mSettingDetailListItems.get(position).getIsEnable()) {
            TraceLog.log(Log.INFO, "Details:onListClick", "getIsenable"
                    + mSettingDetailListItems.get(position).getIsEnable());
            if (mSettingDetailListItems.get(position).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                && (mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.UNITS
                    || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                    || mSettingDetailListItems.get(position).getSettingId()
                    == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES)) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            } else if (mSettingDetailListItems.get(position).getSettingType() == VsmServiceInterfaceConstants
                .Kind.RESET || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS
                || mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI) {
                TraceLog.log(Log.INFO, "SAMPLE", "KIND : "
                    + mSettingDetailListItems.get(position).getSettingId());
                if (isUpdate) {
                    updateSelectedListItem(true);
                }
                mVehicleSettingsDetailPresenter.onSettingsViewChangedForShortcut(position);
                TraceLog.log(Log.INFO, "AOSP", "inside onListClick");
            } else if (mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                if (isUpdate) {
                    updateSelectedListItem(true);
                }
                mVehicleSettingsDetailPresenter.checkKeysenseStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE);
            } else if (mSettingDetailListItems.get(position).getSettingId()
                == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                    .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                    TraceLog.log(Log.INFO, "TrailerSurroundSettingsFragment:",
                        "-->Speed greater -Details Details Fragment-Speed:"
                            + VsmServiceInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                    mVehicleSettingsDetailPresenter.showDriverDistractionPopup();
                } else {
                    if (mSettingDetailListItems.get(position).getRestrictionStatus()
                        == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {
                        mVehicleSettingsDetailPresenter.loadSettingsDetailSubList(position);
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SUR_STG_DETAILS_NOT_RESTRICTED,
                            VsmServiceInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants
                                    .Kind.VEHICLE_INFO_SPEED_VSO));
                    } else {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SURROUND_SETTINGS_DETAILS_RESTRICTED,
                            VsmServiceInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants
                                    .Kind.VEHICLE_INFO_SPEED_VSO));
                    }
                }
            } else {
                int syncWithGpsIndex = Util.getPositionOfItemFromList(
                    VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS, mSettingDetailListItems);
                if (!(mSettingDetailListItems.get(position).getSettingId() == VsmServiceInterfaceConstants
                    .Kind.SET_DATE && syncWithGpsIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE
                    && mSettingDetailListItems.get(syncWithGpsIndex)
                    .getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED)) {
                    if (isUpdate) {
                        updateSelectedListItem(true);
                    }
                    if (mSettingDetailListItems.get(position).getSettingId() == SysInterfaceConstant
                        .Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES) {
                        mDabCategoriesOpened = true;
                        TraceLog.log(Log.INFO, "DAB_RADIO", "RADIO_DAB_ANNOUNCEMENT_CATEGORIES "
                            + mSettingDetailListItems.get(position).getSettingId());
                    }
                    int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                        VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
                    if (mSettingDetailListItems.get(position).getSettingId()
                        == VsmServiceInterfaceConstants.Kind.AUDIO
                        && screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                        Fragment fragment = new AudioSettingsPortriatContainerFragment();
                        fragment.setTargetFragment(this, 1);
                        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
                        fragmentTransaction.addToBackStack("VehicleSettingsDetailsFragment");
                        fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                            .commitAllowingStateLoss();
                    } else if (mSettingDetailListItems.get(position).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING
                        || mSettingDetailListItems.get(position).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO
                        || mSettingDetailListItems.get(position).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO
                        || mSettingDetailListItems.get(position).getSettingId() == VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO) {
                        //Do Nothing
                    } else {
                        mVehicleSettingsDetailPresenter.loadSettingsDetailSubList(position);
                    }

                }
            }
        } else if (!mSettingDetailListItems.get(position).getIsEnable()
            && mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .SETTING_ECALL_NOT_AVAILABLE_POPUP, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        } else if (!mSettingDetailListItems.get(position).getIsEnable()
            && (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS
            || mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE)) {
            if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                mVehicleSettingsDetailPresenter.showDriverDistractionPopup();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DD_POPUP_SPEED_VSO,
                    VsmServiceInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
            }
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        resetTimeoutTimer();
    }

    /**
     * @param view     :  view.
     * @param position : Item Position.
     * @param isUpdate : boolean
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onListValueClick(View view, int position, boolean isUpdate) {
        mPickedPosition = position;
        if (isUpdate) {
            updateSelectedListItem(true);
        }

        resetTimeoutTimer();
    }

    /**
     * @param position             :             Item Position.
     * @param radioButtonArrayList : array list.
     * @param isUpdate             : boolean
     * @brief Method for onClick action of Recycler View for radio button click.
     */
    @Override
    public void onRadioListClick(View v, int position, ArrayList<RadioButton>
        radioButtonArrayList, boolean isUpdate) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_RADIO_LIST_CLICK);
        if (isUpdate) {
            updateSelectedListItem(true);
        }
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, radioButtonArrayList);
        resetTimeoutTimer();
    }

    /**
     * @param position  :  Item Position.
     * @param isChecked : boolean
     * @param isUpdate  : boolean
     * @brief Method for onClick action of Recycler View for toggle button click.
     */
    @Override
    public void onToggleListClick(View v, int position, boolean isChecked, boolean isUpdate) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_TOGGLE_LIST_CLICK);
        if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
            if (isUpdate) {
                updateSelectedListItem(true);
            }
            mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, isChecked);
        } else {
            if (mSettingDetailListItems.get(position).getIsEnable()) {
                if (isUpdate) {
                    updateSelectedListItem(true);
                }
                mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, isChecked);
            } else {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        resetTimeoutTimer();
    }

    /**
     * @param position  :  Item Position.
     * @param isChecked : boolean
     * @param isUpdate  : boolean
     * @brief Method for onClick action of Recycler View for toggle button click.
     */
    @Override
    public void onMultiTextToggleListClick(View v, int position, boolean isChecked, boolean isUpdate) {
        if (mSettingDetailListItems.get(position).getIsEnable()) {
            mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, isChecked);
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        resetTimeoutTimer();
    }


    /**
     * @param settingId : Setting ID
     * @param listener  : Instance of listener
     * @brief Interface to add listener for notification
     */
    @Override
    public void onInfoFragListener(int settingId, IVehicleSettingsInfoListener listener) {
        mVehicleSettingsInfoListener = listener;
        mSettingInfoId = settingId;
    }

    @Override
    public int getVehicleModel() {
        return mVehicleSettingsDetailPresenter.getVehicleModel();
    }

    /**
     * @brief Method to get status of auto on driver status.
     */
    @Override
    public int getAutoOnDriverComfort() {
        return mVehicleSettingsDetailPresenter.getAutoOnDriverComfort();
    }

    /**
     * @param position     :     Item Position.
     * @param currentValue : int current set value
     * @brief Method for onClick action of Recycler View on number picker click.
     */
    @Override
    public void onNumberPickerClick(int position, int currentValue) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_CLICK);

        mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, currentValue);
        resetTimeoutTimer();
    }

    /**
     * @brief Interface for Number Pick long click.
     */
    @Override
    public void onNumberPickerLongClick() {
        resetTimeoutTimer();
    }

    /**
     * @param view            :            Item Position.
     * @param adapterPosition : int current set value
     * @param isUpdate        : boolean
     * @brief Method for onClick action of Recycler View.
     */
    @Override
    public void onSelectListClick(View view, int adapterPosition, boolean isUpdate) {

        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_SELECT_LIST_CLICK);
        if (mSettingDetailListItems.get(adapterPosition).getIsEnable()) {
            if (mSettingDetailListItems.get(adapterPosition).getSettingValue() != VehicleHmiConstants
                .ToggleSelection.CHECKED) {
                if (isUpdate) {
                    mPickedPosition = adapterPosition;
                    updateSelectedListItem(true);
                }
                mVehicleSettingsDetailPresenter.setContext(getContext(), false);
                mVehicleSettingsDetailPresenter.onSettingsViewChangedForSubListSelection(adapterPosition);
            } else {
                if (mSettingDetailListItems.get(adapterPosition).getSettingId()
                    == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                    if (isUpdate) {
                        updateSelectedListItem(true);
                    }
                    mVehicleSettingsDetailPresenter.setContext(getContext(), true);
                    mVehicleSettingsDetailPresenter.onSettingsViewChangedForSubListSelection(adapterPosition);
                } else {
                    mPickedPosition = adapterPosition;
                    updateSelectedListItem(true);
                }
            }
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        resetTimeoutTimer();
    }

    /**
     * @param position   :  Item Position.
     * @param isSelected : boolean
     * @param isUpdate   : boolean
     * @brief Method for onClick action of Recycler View for toggle button click.
     */
    @Override
    public void onButtonClick(View v, int position, boolean isSelected, boolean isUpdate) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_BUTTONS_LIST_CLICK);
        if (mSettingDetailListItems.get(position).getIsEnable()) {
            if (isUpdate) {
                updateSelectedListItem(true);
            }
            mVehicleSettingsDetailPresenter.onSettingsViewChanged(position, isSelected);
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        resetTimeoutTimer();
    }


    /**
     * @param view            :            Item Position.
     * @param adapterPosition : int current set value
     * @param isUpdate        : boolean
     * @brief Method for onClick action of Recycler View on shortcut list click.
     */
    @Override
    public void onShortcutListClick(View view, int adapterPosition, boolean isUpdate) {
        if (mSettingDetailListItems.get(adapterPosition).getIsEnable()) {
            if (isUpdate) {
                updateSelectedListItem(true);
            }
            mVehicleSettingsDetailPresenter.onSettingsViewChangedForShortcut(adapterPosition);
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }

        resetTimeoutTimer();
    }

    /**
     * @param adapterPosition : int current list position
     * @param isUpdate        : boolean
     * @brief Method for highlight Selected list;.
     */
    @Override
    public void highlightSelectedList(int adapterPosition, boolean isUpdate) {
        mPickedPosition = adapterPosition;
        updateSelectedListItem(isUpdate);
        resetTimeoutTimer();
    }

    /**
     * @brief Method to play rejection tone;.
     */
    @Override
    public void playRejectionTone() {
        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
    }

    /**
     * @brief Method for Touch view.
     */
    @Override
    public void onTouchView() {
        if (mPickedPosition != VehicleHmiConstants.VALUE_INVALID) {
            mPickedPosition = VehicleHmiConstants.VALUE_INVALID;
            mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
            mVehicleSettingsDetailAdapter.updateSelectedListItem(mPickedPosition, true);
        }
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onresume called");
        mVehicleSettingsDetailPresenter.loadSettingsDetailList();
        mPickedPosition = VehicleHmiConstants.VALUE_INVALID;
        updateSelectedListItem(false);
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeBackKeyPress();
        ExternalInputKeyServiceInterfaceManager.getInstance()
            .setHardKeyBackPress(VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);
        mVehicleSettingsDetailPresenter.startObserver();
        if (null != mData) {
            String lastActivityName = mData.getLastActivityName();
            String topActivityName = mData.getTopActivityName();
            int ignStatus = mVsmServiceInterfaceManager
                    .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
            if (((null != lastActivityName
                    && lastActivityName.equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME))
                    || (null != topActivityName
                    && topActivityName.equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)))
                    && (ignStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID)
                    && (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH)) {
                mLoggerInstance.info(VehicleHmiLogId
                        .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_FRAGMENT_IGN_STATUS_INSIDE_IF, ignStatus);
                mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_CANCELABLE_IGN_OFF_POPUP,
                        VehicleHmiConstants.DEFAULT_INT_VALUE);
            } else {
                mLoggerInstance.info(VehicleHmiLogId
                        .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_FRAGMENT_IGN_STATUS, ignStatus);
                mLoggerInstance.info(VehicleHmiLogId
                        .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_FRAGMENT_LAST_ACTIVITY, lastActivityName);
                mLoggerInstance.info(VehicleHmiLogId
                        .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_FRAGMENT_TOP_ACTIVITY, topActivityName);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId
                    .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_FRAGMENT_DATA_NULL);
        }

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onpause called");
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubScribeBackPress();
        ExternalInputKeyServiceInterfaceManager.getInstance()
            .setHardKeyBackPress(VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        if (mVehicleSettingsDetailPresenter != null) {
            if (mDabCategoriesOpened) {
                mDabCategoriesOpened = false;
                mVehicleSettingsDetailPresenter.handleRadioDabCategoriesBack();
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    mVehicleSettingsDetailPresenter.handleRadioSetupBack();
                }
            }

            if (mRadioSetupScreenOpened) {
                mRadioSetupScreenOpened = false;
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    if (!mIsWithBankScroller && mViewListSize > VehicleHmiConstants.ZERO_INDEX) {
                        mVehicleSettingsDetailPresenter.handleRadioSetupBack();
                    }
                } else {
                    mVehicleSettingsDetailPresenter.handleRadioSetupBack();
                }
            }

            mPickedPosition = VehicleHmiConstants.VALUE_INVALID;

            mVehicleSettingsDetailPresenter.stopObserver();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                    + "VehicleSettingsDetailPresenter is null");
        }
        super.onPause();
    }

    /**
     * @param holder : Reference to VehicleSettingsToggleListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Toggle option.
     */
    public static void assignToggleViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsToggleListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForToggle = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsToggleListTextViewHolder.
     * @brief Method for ExternalInputKey reference to handle Toggle option.
     */
    public static void assignToggleTextViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsToggleListTextViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForTextToggle = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsMultiTextToggleListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Toggle option.
     */
    public static void assignMultiTextToggleViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsMultiTextToggleListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForMultiTextToggle = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsDetailNumberPickerViewHolder.
     * @brief Method for ExternalInputKey reference to handle NumberPicker option.
     */
    public static void assignNumberPickerViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsDetailNumberPickerViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForSelector = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListRadioViewHolder.
     * @brief Method for ExternalInputKey reference to handle Radio Group option.
     */
    public static void assignRadioViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListRadioViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForRadio = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListRadioViewTwoRowsHolder.
     * @brief Method for ExternalInputKey reference to handle Radio Group with Two rows option.
     */
    public static void assignRadioTwoRowsViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListRadioViewTwoRowsHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForRadioTwoRows = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolderWithArrow.
     * @brief Method for ExternalInputKey reference to handle Arrow option.
     */
    public static void assignArrowViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolderWithArrow holder) {
        TraceLog.entryLog();
        sExternalKeyRefForArrow = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolderSelect.
     * @brief Method for ExternalInputKey reference to handle Select option.
     */
    public static void assignSelectViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolderSelect holder) {
        TraceLog.entryLog();
        sExternalKeyRefForSelect = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolderSelectRadio.
     * @brief Method for ExternalInputKey reference to handle Select option.
     */
    public static void assignSelectRadioViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolderSelectRadio holder) {
        TraceLog.entryLog();
        sExternalKeyRefForSelectRadio = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Default option.
     */
    public static void assignDefaultViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForDefault = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListViewHolderWithArrowAndValue.
     * @brief Method for ExternalInputKey reference to handle Arrow with value option.
     */
    public static void assignArrowWithValueViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolderWithArrowAndValue holder) {
        TraceLog.entryLog();
        sExternalKeyRefForArrowWithValue = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsListOptionTextViewHolder.
     * @brief Method for ExternalInputKey reference to handle Arrow with value option.
     */
    public static void assignOptionTextViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListOptionTextViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForDefault = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsButtonsListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Toggle option.
     */
    public static void assignButtonsViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsButtonsListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForButtons = holder;
        TraceLog.exitLog();
    }

    /**
     * @param holder : Reference to VehicleSettingsButtonsListViewHolder.
     * @brief Method for ExternalInputKey reference to handle Toggle option.
     */
    public static void assignArrowsWithIconsViewHolderReference(
        VehicleSettingsDetailAdapter.VehicleSettingsListViewHolderArrowWithIcons holder) {
        TraceLog.entryLog();
        sExternalKeyRefForArrorwIcon = holder;
        TraceLog.exitLog();
    }

    /**
     * @param view : View.
     * @brief Method for onClick action for back button.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.vehicle_detail_image_button_back) {
            if (mSettingDetailListItems != null && !mSettingDetailListItems.isEmpty()
                    && (mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES
                    || mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                    || mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                    || mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS)) {
                mVehicleSettingsDetailAdapter.updateSelectedListItem(VehicleHmiConstants.VALUE_INVALID,
                    true);
            }
            int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                    + "onClick viewListSize: " + viewListSize);
            if (viewListSize == VehicleHmiConstants.SECOND_INDEX) {
                hideViewPagerTab(true);
                hideProgressbar();
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mVehicleSettingsDetailsRecyclerView.setVisibility(View.GONE);
                }
            }

            if (mSettingDetailListItems != null && !mSettingDetailListItems.isEmpty()
                && mIsClockShortcutPage == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                == VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                == VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_DAY
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {
                mIsClockShortcutPage = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
                if (mData.ismIsOpenFromVehicle()) {
                    mVehicleSettingsDetailPresenter.handelTimeoutScreen();
                } else {
                    mVehicleSettingsDetailPresenter.resetTimeoutScreen();
                    removeInitialization();
                    getActivity().finish();
                }
            } else {
                mBackPressed = true;
                if (mDabCategoriesOpened) {
                    mDabCategoriesOpened = false;
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                        mIsWithBankScroller = true;
                    }
                    mVehicleSettingsDetailPresenter.handleRadioDabCategoriesBack();
                }
                if (mSettingDetailListItems != null && !mSettingDetailListItems.isEmpty()
                        && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                        == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                    mVehicleSettingsDetailPresenter
                            .setIsOpenFromDeleteTireSettings(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick loadSettingsListView empty");
                }
                mVehicleSettingsDetailPresenter.loadSettingsListView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the restriction mode pop up.
     */
    @Override
    public void showRestrictionModePopUp() {
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SYS_JUDGEMENT_STATE);
        TraceLog.exitLog();
    }

    /**
     * @param showHide : Flag to show/hide the tab
     * @brief Method to show/hide Vehicle tab
     */
    @Override
    public void hideViewPagerTab(boolean showHide) {
        TraceLog.entryLog();
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Navigation Show view.
     */
    @Override
    public void loadNavigationShowView() {
        entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NAV_SHOW_VIEW_INDEX, index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        Intent navShowIntent = new Intent();
        navShowIntent.setClassName(VehicleHmiConstants.NAV_SETTINGS_PACKAGE_NAME,
            VehicleHmiConstants.NAV_SETTINGS_ACTIVITY_NAME);
        navShowIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        navShowIntent.setAction(VehicleHmiConstants.ACTION_NAV_SETTINGS_LAUNCH);
        navShowIntent.putExtra(VehicleHmiConstants.NAV_LAUNCH_KEY,
            VehicleHmiConstants.NavSettingsValue.NAV_LAUNCH_VALUE_SHOW);
        startActivity(navShowIntent);
        exitLog();
    }

    /**
     * @brief Method to start Navigation MapView view.
     */
    @Override
    public void loadNavigationMapView() {
        entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NAV_MAP_VIEW_INDEX, index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        Intent navMapViewIntent = new Intent();
        navMapViewIntent.setClassName(VehicleHmiConstants.NAV_SETTINGS_PACKAGE_NAME,
            VehicleHmiConstants.NAV_SETTINGS_ACTIVITY_NAME);
        navMapViewIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        navMapViewIntent.setAction(VehicleHmiConstants.ACTION_NAV_SETTINGS_LAUNCH);
        navMapViewIntent.putExtra(VehicleHmiConstants.NAV_LAUNCH_KEY,
            VehicleHmiConstants.NavSettingsValue.NAV_LAUNCH_VALUE_MAPVIEW);
        startActivity(navMapViewIntent);
        exitLog();
    }

    /**
     * @brief Method to start Navigation Routing view.
     */
    @Override
    public void loadNavigationRoutingView() {
        entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NAV_ROUTING_VIEW_INDEX, index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        Intent navRoutingIntent = new Intent();
        navRoutingIntent.setClassName(VehicleHmiConstants.NAV_SETTINGS_PACKAGE_NAME,
            VehicleHmiConstants.NAV_SETTINGS_ACTIVITY_NAME);
        navRoutingIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        navRoutingIntent.setAction(VehicleHmiConstants.ACTION_NAV_SETTINGS_LAUNCH);
        navRoutingIntent.putExtra(VehicleHmiConstants.NAV_LAUNCH_KEY,
            VehicleHmiConstants.NavSettingsValue.NAV_LAUNCH_VALUE_ROUTING);
        startActivity(navRoutingIntent);
        exitLog();
    }

    /**
     * @brief Method to start Navigation Sounds view.
     */
    @Override
    public void loadNavigationSoundsView() {
        entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "NavigationSoundsView index " + index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        Intent navSoundsIntent = new Intent();
        navSoundsIntent.setClassName(VehicleHmiConstants.NAV_SETTINGS_PACKAGE_NAME,
            VehicleHmiConstants.NAV_SETTINGS_ACTIVITY_NAME);
        navSoundsIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        navSoundsIntent.setAction(VehicleHmiConstants.ACTION_NAV_SETTINGS_LAUNCH);
        navSoundsIntent.putExtra(VehicleHmiConstants.NAV_LAUNCH_KEY,
            VehicleHmiConstants.NavSettingsValue.NAV_LAUNCH_VALUE_SOUNDS);
        startActivity(navSoundsIntent);
        exitLog();
    }

    /**
     * @brief Method to start Navigation General view.
     */
    @Override
    public void loadNavigationGeneralView() {
        entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "NavigationGeneralView index " + index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        Intent navGeneralIntent = new Intent();
        navGeneralIntent.setClassName(VehicleHmiConstants.NAV_SETTINGS_PACKAGE_NAME,
            VehicleHmiConstants.NAV_SETTINGS_ACTIVITY_NAME);
        navGeneralIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        navGeneralIntent.setAction(VehicleHmiConstants.ACTION_NAV_SETTINGS_LAUNCH);
        navGeneralIntent.putExtra(VehicleHmiConstants.NAV_LAUNCH_KEY,
            VehicleHmiConstants.NavSettingsValue.NAV_LAUNCH_VALUE_GENERAL);
        startActivity(navGeneralIntent);
        exitLog();
    }

    @Override
    public void notifyInfoStatus(int kind, int status) {
        if (mVehicleSettingsInfoListener != null && mSettingInfoId == kind) {
            mVehicleSettingsInfoListener.notify(status);
        }
    }

    @Override
    public void showKeySenseKeyPadValidationFragment() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG, "show keypad");
        int timerStatus = mVehicleSettingsDetailPresenter.getKeySenseTimerStatus();
        TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG,
            "showKeySenseKeyPad getKeySenseTimerStatus "
                + timerStatus);
        if (getFragmentManager() != null && timerStatus == VehicleHmiConstants.KeySenseTimer.STOP) {
            FragmentTransaction keySenseKeypadDeactivationTransaction = getFragmentManager().beginTransaction();
            KeySenseKeyPadFragment keySenseKeypadDeactivation
                = new KeySenseKeyPadFragment();
            keySenseKeypadDeactivation.show(keySenseKeypadDeactivationTransaction,
                "KeySense");
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG,
                "showKeysensePinEntryBlocked "
                    + timerStatus);
            mVehicleSettingsDetailPresenter.showKeysensePinEntryBlocked(VsmServiceInterfaceConstants
                .Kind.KEY_SENSE_SETUP_BLOCKED);
            mVehicleSettingsDetailPresenter.startTimer();
        }
    }

    @Override
    public void closeKeypad() {
        if (getVehicleModel()
            == VsmServiceInterfaceConstants.VehicleModel.RU) {
            clearDialogs();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.KEYSENSE_TAG,
                "closeKeypad else case");
        }
    }

    /**
     * @brief : This method is used to update the trailer name title.
     */
    @Override
    public void updateTrailerTitle() {
        if (mSettingDetailListItems != null && mSettingDetailListItems
            .get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
            == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER) {
            String trailerName = new Util().getCurrentTrailerStringFromTrailerValue(getContext(),
                    Util.getStoredTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER));
            int selectedIndex = Util.getStoredTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER);
            if (selectedIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                if (mTextViewHeader != null) {
                    mTextViewHeader.setText(trailerName + " | " + mUtil.propertyToStringHeader(getContext(),
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                }
                TraceLog.log(Log.INFO, "VehicleSettingsDetailsFrag:", "mPickedPosition before: " + mPickedPosition);
                mVehicleSettingsDetailAdapter.notifyDataSetChanged();
            } else {
                TraceLog.log(Log.INFO, "VehicleSettingsDetailsFrag:",
                    "updateTrailerTitle() selectedIndex invalid");
            }
        }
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
     * @brief Method to open installed apps.
     */
    @Override
    public void openInstalledApps() {
        TraceLog.entryLog();
        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "openInstalledApps index " + index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);
        mData.setmIsInstalledAppsOpen(true);
        mData.setmIsClockSettingsSelected(false);
        startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
        TraceLog.exitLog();
    }

    /**
     * @param scrollViewToPosition : boolean to check Recyclear view scroll.
     * @brief Method to update the Selected Item using Hard Control.
     */
    private void updateSelectedListItem(boolean scrollViewToPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
            "VehicleSettingsDetailsFrag updateSelectedListItem : " + scrollViewToPosition
                + " picked position : " + mPickedPosition);
        reInitializeLoggerInstance();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SELECTED_LIST_ITEM,
                "VehicleSettingsDetailsFrag updateSelectedListItem : " + scrollViewToPosition
                + " picked position : " + mPickedPosition);
        if (mVehicleSettingsDetailAdapter != null
            && null != mVehicleSettingsDetailsRecyclerView) {
            mVehicleSettingsDetailsRecyclerView.setVisibility(View.VISIBLE);
            mVehicleSettingsDetailAdapter.updateSelectedListItem(mPickedPosition, scrollViewToPosition);
            if (scrollViewToPosition
                && mPickedPosition != VehicleHmiConstants.VALUE_INVALID) {
                mVehicleSettingsDetailsRecyclerView.scrollToPosition(mPickedPosition);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Temporary solution to open WifiClientSettings
     */
    @Override
    public void startWifiClientSettings() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                VehicleHmiConstants.WIFI_CLIENT_SETTINGS_PACKAGE_NAME);
            if (launchIntent != null) {
                int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "WifiClientSettings index " + index);
                mData.setmSelectedSettingIndex(index);
                mData.setmIsMovedOtherApps(true);
                launchIntent.putExtra(STATUS_CODE, FROM_VEHICLE);
                launchIntent.putExtra(VehicleHmiConstants.VEHICLE_PACKAGE_EXTRA,VehicleHmiConstants.PACKAGE_VEHICLE_HMI);
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_WIFI_CLIENT_ACTIVITY_NOT_FOUND,
                String.valueOf(e));
        }
    }

    /**
     * @brief Temporary solution to send check for updates intent to FOTA HMI.
     */
    @Override
    public void sendCheckforUpdateIntent() {
        log(Log.INFO, VehicleHmiConstants.TAG,
            "sendCheckforUpdateIntent");
        Intent intent = new Intent();
        intent.setAction(Const.ACTION_OTA_CHECK_FOR_UPDATE_NOW);
        intent.addCategory(Const.CATEGORY_WIFI_UPDATE);
        intent.putExtra(VehicleHmiConstants.VEHICLE_PACKAGE_EXTRA,VehicleHmiConstants.PACKAGE_VEHICLE_HMI);
        getContext().sendBroadcast(intent);
        log(Log.INFO, VehicleHmiConstants.TAG,
            "CheckforUpdate Broadcast sent to FOTA HMI.");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CHECK_FOR_UPDATE);

    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        if (mSettingDetailListItems != null && mPickedPosition < mSettingDetailListItems.size()
            && mPickedPosition > VehicleHmiConstants.VALUE_INVALID) {

            if (mSettingDetailListItems.get(mPickedPosition).getSettingType()
                == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                if (mProgressBar.getVisibility() != View.VISIBLE) {
                    sExternalKeyRefForSelect.handleTuneKnobEnterPressed();
                }
            } else if (mSettingDetailListItems.get(mPickedPosition).getSettingType()
                == VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                sExternalKeyRefForMultiTextToggle.handleTuneKnobEnterPressed();
            } else {
                if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition).getSettingId(),
                    mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.TOGGLE) {
                    sExternalKeyRefForToggle.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition).getSettingId(),
                    mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.TOGGLE_TEXT) {
                    sExternalKeyRefForTextToggle.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.SELECTOR) {
                    mHandleExternalKnobIncrementDecrement = !mHandleExternalKnobIncrementDecrement;
                    mVehicleSettingsDetailAdapter.handleTuneKnobHoldControlStatus();
                    sExternalKeyRefForSelector.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.RADIO) {
                    sExternalKeyRefForRadio.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.RADIOTWOROWS) {
                    sExternalKeyRefForRadioTwoRows.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.ARROW) {
                    sExternalKeyRefForArrow.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.ARROWVALUE) {
                    sExternalKeyRefForArrowWithValue.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.SELECT) {
                    sExternalKeyRefForSelect.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.SELECT_RADIO) {
                    sExternalKeyRefForSelectRadio.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.BUTTONS) {
                    sExternalKeyRefForButtons.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.ARROW_WITH_ICONS) {
                    sExternalKeyRefForArrorwIcon.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition).getSettingId(),
                    mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.TOGGLE_WITH_SPACE) {
                    sExternalKeyRefForToggle.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition).getSettingId(),
                    mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.ARROW_WITH_SPACE) {
                    sExternalKeyRefForToggle.handleTuneKnobEnterPressed();
                } else if (mUtil.getButtonType(mSettingDetailListItems.get(mPickedPosition)
                    .getSettingId(), mSettingDetailListItems.get(mPickedPosition).getSettingPossibleValues())
                    == VsmServiceInterfaceConstants.ButtonType.DEFAULT) {
                    sExternalKeyRefForDefault.handleTuneKnobEnterPressed();
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CAN_NOT_PERFORM_ACTION);

                    log(Log.INFO, VehicleHmiConstants.TAG, "Cannot perform action");
                }
            }
        }

        resetTimeoutTimer();
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "VSDF  onTuneKnobRightScroll mHandleExternalKnobIncrementDecrement  "
                + mHandleExternalKnobIncrementDecrement);
        if (isResumed()) {
            mData.setmIsExternalKeyPress(true);
            if (mSettingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                return;
            }

            if (mHandleExternalKnobIncrementDecrement) {
                sExternalKeyRefForSelector.handleTuneKnobRightScroll();
            } else {
                if (mSettingDetailListItems.size() != 0
                        && mSettingDetailListItems.size() - 1 > mPickedPosition) {
                    int tempPreviousPos = mPickedPosition;
                    mPickedPosition++;
                    if (checkNextFeatureEnable()) {
                        updateSelectedListItem(true);
                    } else {
                        mPickedPosition = tempPreviousPos;
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SELECTED_ITEM_NOT_UPDATED);
                }
            }

            resetTimeoutTimer();
        }
    }

    /**
     * @brief Method for handle Tune knob left scroll.
     */
    @Override
    public void onTuneKnobLeftScroll() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "VSDF  onTuneKnobLeftScroll mHandleExternalKnobIncrementDecrement: "
                        + mHandleExternalKnobIncrementDecrement);
        if (isResumed()) {
            mData.setmIsExternalKeyPress(true);
            if (mSettingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                return;
            }

            if (mHandleExternalKnobIncrementDecrement) {
                sExternalKeyRefForSelector.handleTuneKnobLeftScroll();
            } else {
                if (mSettingDetailListItems.size() != 0 && mPickedPosition > 0) {
                    int tempPreviousPos = mPickedPosition;
                    mPickedPosition--;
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
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LIST_ITEM_NOT_UPDATED);
                }
            }

            resetTimeoutTimer();
        }

    }

    @Override
    public void onBackKeyPress() {
        Log.d("BACK_KEY", "onBackKeyPress");

        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        Log.d("BACK ", "viewlistsize--" + viewListSize);

        if (viewListSize < 2) {
            Log.d("viewlistsize", "viewListSize < 2:" + viewListSize);
        } else {

            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                + "onClick viewListSize: " + viewListSize);
            if (viewListSize == VehicleHmiConstants.SECOND_INDEX) {
                hideViewPagerTab(true);
                hideProgressbar();
                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "VSDF onBackKeyPress() : "
                            + "mVehicleSettingsDetailsRecyclerView "
                            + "setting gone ");
                    mVehicleSettingsDetailsRecyclerView.setVisibility(View.GONE);
                }
            }

            if (mIsClockShortcutPage == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                == VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                == VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_DAY
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR
                && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingId()
                != VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {

                mIsClockShortcutPage = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
                if (mData.ismIsOpenFromVehicle()) {

                    mVehicleSettingsDetailPresenter.handelTimeoutScreen();
                } else {

                    mVehicleSettingsDetailPresenter.resetTimeoutScreen();
                    removeInitialization();
                    getActivity().finish();
                }
            } else {

                mBackPressed = true;
                if (mDabCategoriesOpened) {

                    mDabCategoriesOpened = false;
                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                        mIsWithBankScroller = true;
                    }
                    mVehicleSettingsDetailPresenter.handleRadioDabCategoriesBack();
                }
                if (mSettingDetailListItems != null && !mSettingDetailListItems.isEmpty()
                        && mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).getSettingType()
                        == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                    mVehicleSettingsDetailPresenter
                            .setIsOpenFromDeleteTireSettings(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onBackKeyPress loadSettingsListView empty");
                }
                mVehicleSettingsDetailPresenter.loadSettingsListView();
            }

        }
    }


    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find next enabled feature.
     */
    public boolean checkNextFeatureEnable() {
        mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
        if (mSettingDetailListItems.get(mPickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(mPickedPosition).getIsEnable())) {
            if (mSettingDetailListItems.size() - VehicleHmiConstants.DECREMENT_VALUE > mPickedPosition) {
                mPickedPosition++;
                checkNextFeatureEnable();
            }
        } else {
            mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        }
        return mNextFeatureEnableStatus;
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find previous enabled feature.
     */
    public boolean checkPreviousFeatureEnable() {
        mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
        if (mSettingDetailListItems.get(mPickedPosition).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingDetailListItems.get(mPickedPosition).getIsEnable())) {
            if (mPickedPosition > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mPickedPosition--;
                checkPreviousFeatureEnable();
            }
        } else {
            mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        }
        return mPreviousFeatureEnableStatus;
    }

    /**
     * @param view        : Reference to View.
     * @param motionEvent : Reference to MotionEvent.
     * @brief Method for onTouch Action on Screen.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (mHandleExternalKnobIncrementDecrement) {
            mHandleExternalKnobIncrementDecrement = VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE;
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ONTOUCH_OPERATION_NOT_REQUIRED);
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @param status : implementation status.
     * @brief Method to show toast in Main List in Settings Tab
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        if (!status) {
            Toast.makeText(getContext(), "Functionality Not Implemented", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * @brief Method to start Device Manager.
     */
    @Override
    public void loadDeviceManagerView() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(VehicleHmiConstants.BUNDLE_TAB_POSITION,
            VehicleHmiConstants.DEVICE_MANAGER_TAB_POSITION);

        int index = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "DeviceManagerView index " + index);
        mData.setmSelectedSettingIndex(index);
        mData.setmIsMovedOtherApps(true);

        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction(VehicleHmiConstants.PHONE_PACKAGE_NAME);
        intent.putExtra(VehicleHmiConstants.VEHICLE_BUNDLE_KEY, bundle);
        createExplicitFromImplicitIntent(getContext(), intent, bundle);
        TraceLog.exitLog();
    }

    /**
     * @param position : selected position.
     * @brief Method to update selected Tune knob position.
     */
    @Override
    public void updateTuneKnobSelectedPosition(int position) {
        TraceLog.entryLog();
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        if (mBackPressed) {
            if (mData.getSelectedPositions() != null && !mData.getSelectedPositions().isEmpty()
                    && mData.getmPickedPositions() != null
                    && !mData.getmPickedPositions().isEmpty()) {
                int index = mData.getSelectedPositions().size() - 1;
                int topPos = mData.getSelectedPositions().get(index);
                mData.removeSelectedPositions(index);

                int lastPosition = mData.getmPickedPositions().size() - 1;
                int pos = mData.getmPickedPositions().get(lastPosition);
                mData.removemPickedPositions(lastPosition);
                if (pos != VehicleHmiConstants.INVALID_INT_VALUE) {
                    if (viewListSize == VehicleHmiConstants.CONST_VALUE_TWO) {
                        Handler handler = new Handler();
                        handler.postDelayed(() -> {
                            mLinearLayoutManager.scrollToPositionWithOffset(pos, topPos);
                        }, VehicleHmiConstants.ZERO_VALUE);
                    } else {
                        mLinearLayoutManager.scrollToPositionWithOffset(pos, topPos);
                    }
                } else {
                    mLinearLayoutManager.scrollToPositionWithOffset(VehicleHmiConstants.ZERO_VALUE, topPos);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Clicked positions are empty.");
            }
        } else {
            if (mVehicleSettingsDetailsRecyclerView != null) {
                mVehicleSettingsDetailsRecyclerView.scrollToPosition(position);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load My Profile More Options.
     */
    @Override
    public void loadMyProfileMoreOptions() {
        TraceLog.entryLog();

        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.PERSONAL_ACCOUNT_PACKAGE_NAME,
            VehicleHmiConstants.PERSONAL_ACCOUNT_ACTIVITY);
        sendIntent.putExtra(VehicleHmiConstants.PERSONAL_ACCOUNT_TAB_POSITION_KEY,
            VehicleHmiConstants.PERSONAL_ACCOUNT_TAB_POSITION_VALUE);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show progressbar.
     */
    @Override
    public void showProgressbar() {
        TraceLog.entryLog();
        mProgressBar.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide progressbar.
     */
    @Override
    public void hideProgressbar() {
        TraceLog.entryLog();
        if (mProgressBar != null && mProgressBar.getVisibility() == View.VISIBLE) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                    + "hideProgressbar");
            mProgressBar.setVisibility(View.GONE);
            VehicleMainActivity vehicleMainActivity = (VehicleMainActivity) this.getActivity();
            if (vehicleMainActivity != null) {
                vehicleMainActivity.onThemeChanged();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param context        : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle         : Instance of bundle
     * @brief Method to create explicit intent for the given implicit intent.
     */
    private void createExplicitFromImplicitIntent(Context context, Intent implicitIntent,
                                                  Bundle bundle) {
        TraceLog.entryLog();
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
            VehicleHmiConstants.ZERO_INDEX);

        if (resolveInfoList == null || resolveInfoList.size() != VehicleHmiConstants.FIRST_INDEX) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NO_RECEIVERS_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                    ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                    resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(VehicleHmiConstants.VEHICLE_BUNDLE_KEY, bundle);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onAttach called");
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @param kind  : kind
     * @param value : value
     * @brief Interface to update show the popoup related to DDC
     */
    @Override
    public void showDdcPopup(int kind, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
        if (kind == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SETTING_ECALL_NOT_AVAILABLE_POPUP, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        } else {
            mVehicleSettingsDetailPresenter.showDdcPopup(kind, value);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                + "onRootViewUpdate" + "ProgressBar visibility" + mProgressBar.getVisibility());
        if (isAdded() && mVehicleSettingsDetailAdapter != null) {
            mVehicleSettingsDetailAdapter.notifyDataSetChanged();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                + "onRootViewUpdate view is not added");
        }
        if (mProgressBar.getVisibility() == View.VISIBLE) {
            mProgressBar.setVisibility(View.GONE);
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset timeout
     */
    public void resetTimeoutTimer() {
        TraceLog.entryLog();
        if (mIsClockShortcutPage) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSDF resetTimeoutTimer ClockShortcutPage");
        }
        if (null != mVehicleSettingsDetailPresenter) {
            mVehicleSettingsDetailPresenter.handelResetTimeoutScreen();
        }

        TraceLog.exitLog();
    }

    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        if (mVehicleSettingsDetailPresenter != null) {
            mVehicleSettingsDetailPresenter.onLanguageChanged();
        }

        mHandler.postDelayed(() -> {
            if (null != mVehicleSettingsDetailPresenter) {
                mVehicleSettingsDetailPresenter.onRefreshLanguageList();
            }
        }, 300);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED, "onConfigurationChanged:"
            + newConfig.toString());
        TraceLog.exitLog();
    }

    /**
     * @param iVehicleSettingsContainerView - IVehicleSettingsContainerView object
     * @brief : Method to add a callback from VehicleSettingsDetailsContainer Fragment
     */
    public void addDetailsFragmentCallBack(IVehicleSettingsContainerView
                                               iVehicleSettingsContainerView) {
        TraceLog.entryLog();
        mIVehicleSettingsContainerView = iVehicleSettingsContainerView;
        mVehicleSettingsDetailPresenter.addVehicleSettingsDetailPresenter(mIVehicleSettingsContainerView);
        TraceLog.exitLog();
    }

    /**
     * @brief : Set visibility of controls
     */
    private void setVisibilityOfControls() {
        int size = mVehicleSettingsDetailPresenter.getSettingsViewListCount();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
            + "setVisibilityOfControls : " + size);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SET_VISIBLITY_CONTROL, "VehicleSettingsDetailsFragment "
                + "setVisibilityOfControls : " + size);
        if (size <= VehicleHmiConstants
            .DEFAULT_INT_VALUE_ONE) {
            mHeaderLayout.setVisibility(View.GONE);
            mVehicleSettingsDetailPresenter.updateSettingsContainerBankScroller();
        } else {
            if (mShowClockAndDate == VehicleHmiConstants.SettingDetailExtra.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM) {
                mHeaderLayout.setVisibility(View.GONE);
            } else {
                mHeaderLayout.setVisibility(View.VISIBLE);
            }
            ((VehicleMainActivity) getActivity()).showHideMultiPager(false);
        }
    }

    /**
     * @param vehicleSettingsDetailsAddListener : SettingsDetails Add Listener
     * @brief : Register for SettingsDetails addListener
     */
    public void setBankScrollerAddListener(IVehicleSettingsDetailsAddListener vehicleSettingsDetailsAddListener) {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailFragment"
                + "setBankScrollerAddListener");
        mSettingsDetailsAddCallback = vehicleSettingsDetailsAddListener;
    }

    /**
     * This method is used to load trailer type fragment.
     */
    @Override
    public void onTrailerTypeClick() {
        Fragment fragment = new TrailerTypeFragment();
        fragment.setTargetFragment(this, 1);
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(TrailerTypeFragment.class.getSimpleName());
        fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
            .commitAllowingStateLoss();
    }

    /**
     * @brief Callback interface for VehicleSettings  add.
     */
    public interface IVehicleSettingsDetailsAddListener {
        /**
         * @brief This method will be called when the VehicleSettings Details view has created.
         */
        void onVehicleSettingsDetailsAdded();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF ondestroyview called");
        TraceLog.entryLog();
        if (mVehicleSettingsDetailsRecyclerView != null) {
            mVehicleSettingsDetailsRecyclerView.setAdapter(null);
            if (mVehicleSettingsDetailAdapter != null) {
                mVehicleSettingsDetailAdapter = null;
            }
            if (mOnGlobalLayoutListener != null) {
                mVehicleSettingsDetailsRecyclerView.getViewTreeObserver()
                    .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            if (mScrollListener != null) {
                mVehicleSettingsDetailsRecyclerView.removeOnScrollListener(mScrollListener);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsFragment "
                + "onDestroyView recylcer is null");
        }
        mScrollerFragment = null;
        mImageButtonBack = null;
        mVehicleSettingsDetailsRecyclerView = null;
        mAudioManager = null;
        mBlankSpace = null;
        mSettingsDetailsAddCallback = null;
        mVsmServiceInterfaceManager = null;
        mTextViewHeader = null;
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF ondestroy called");
        sExternalKeyRefForToggle = null;
        sExternalKeyRefForTextToggle = null;
        sExternalKeyRefForMultiTextToggle = null;
        sExternalKeyRefForSelector = null;
        sExternalKeyRefForRadio = null;
        sExternalKeyRefForRadioTwoRows = null;
        sExternalKeyRefForArrow = null;
        sExternalKeyRefForSelect = null;
        sExternalKeyRefForSelectRadio = null;
        sExternalKeyRefForDefault = null;
        sExternalKeyRefForArrowWithValue = null;
        sExternalKeyRefForButtons = null;
        sExternalKeyRefForArrorwIcon = null;
        mVehicleSettingsDetailPresenter = null;
        mVehicleSettingsPropertyPool = null;
        mTextViewDataNotFound = null;
        mImageButtonBack = null;
        mSettingsDetailsAddCallback = null;
        mToast = null;
        mProgressBar = null;
        mAudioManager = null;
        mHeaderLayout = null;
        mScrollBar = null;
        mVehicleSettingsDetailAdapter = null;
        mSettingDetailListItems = null;
        mListPageScrollerFragment = null;
        mScreenSize = null;
        mScrollListener = null;
        mOnGlobalLayoutListener = null;
        mData = null;
        mVehicleSettingsInfoListener = null;
        mVsmServiceInterfaceManager = null;
        mBlankSpace = null;
        mScrollerFragment = null;
        sPickedPositions = null;
        mLoggerInstance = null;
        mVehicleSettingsDetailsRecyclerView = null;
        mUtil = null;
        mLinearLayoutManager = null;
        super.onDestroy();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF onDetach called");
        mHandler.removeCallbacksAndMessages(null);
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        mIVehicleSettingsContainerView = null;
        sExternalKeyRefForToggle = null;
        sExternalKeyRefForTextToggle = null;
        sExternalKeyRefForMultiTextToggle = null;
        sExternalKeyRefForSelector = null;
        sExternalKeyRefForRadio = null;
        sExternalKeyRefForRadioTwoRows = null;
        sExternalKeyRefForArrow = null;
        sExternalKeyRefForSelect = null;
        sExternalKeyRefForSelectRadio = null;
        sExternalKeyRefForDefault = null;
        sExternalKeyRefForArrowWithValue = null;
        sExternalKeyRefForButtons = null;
        sExternalKeyRefForArrorwIcon = null;
        mVehicleSettingsDetailPresenter = null;
        mVehicleSettingsPropertyPool = null;
        mHandler = null;
        super.onDetach();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide info popup
     */
    public void hideInfoPopup() {
        if (mVehicleSettingsDetailAdapter != null) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSDF_HIDE_INFO_POPUP,
                    "VSDF " + "hideInfoPopup called");
            mVehicleSettingsDetailAdapter.hideInfoPopup();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDF"
                + "mVehicleSettingsDetailAdapter is null");
        }
    }

    /**
     * @brief This Method is used to launch Trailer Surround Camera
     */

    public void loadTrailerSurroundCamera() {
        TraceLog.entryLog();
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        Fragment prev = getFragmentManager().findFragmentByTag("dialog");
        if (prev != null) {
            ft.remove(prev);
        }

        // Create and show the dialog.
        TrailerSurroundSettingsFragment newFragment = new TrailerSurroundSettingsFragment();
        newFragment.show(getFragmentManager(), "dialog");
    }

    /**
     * @brief Method to remove all service binding.
     */
    public void removeInitialization() {
        if (getActivity() != null) {
            TraceLog.log(Log.INFO, "BIND", "VSDF removeInitialization called ");
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).removeInitialization();
            } else {
                TraceLog.log(Log.INFO, "BIND",
                        "VSDF removeInitialization VehicleMainFragment not instance");
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "removeInitialization getActivity null");
        }
    }

    /**
     * @brief Method to reinitialize logger instance
     */
    private void reInitializeLoggerInstance() {
        if (mLoggerInstance == null) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        }
    }

    /**
     * @brief This Class provides implementation details of VehicleMainActivityLayoutHandler class.
     */
    private static class VehicleSettingsDetailsFragmentHandler extends Handler {

    }

}
