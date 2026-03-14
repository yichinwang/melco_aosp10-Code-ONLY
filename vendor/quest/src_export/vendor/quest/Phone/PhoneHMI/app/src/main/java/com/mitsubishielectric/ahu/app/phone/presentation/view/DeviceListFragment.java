/**
 * @file      DeviceListFragment.java
 * @brief     Fragment class used to show paired device list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekala K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeviceManagerInfoPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchConnectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.OnFastScrollStateChangeListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used to show paired device list.
 */
public class DeviceListFragment extends Fragment implements View.OnClickListener,
        IDeviceListItemClickListener, IDeviceDetailsView, IDeviceSettingsView,
        IDriverDistractionView, IFavoriteDeviceDetailsView, IProfileDetailsView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IHardControlsView, IBackPressView, IBasePager,
        SwitchCompat.OnCheckedChangeListener, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        IBtStatusListener, ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface,
        OnFastScrollStateChangeListener {

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Variable for store "ADD Device" button state.
     */
    private boolean mAddDeviceEnableStatus = true;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Used for storing the device id.
     */
    private String mDeviceId;

    /**
     * Instance of DeviceData.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IProjectionDetailsPresenter
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Button variable for AddDevice
     */
    private Button mBtnAddDevice;

    /**
     * Checkbox variable for DND state image
     */
    private CheckBox mChkDnd;

    /**
     * Checkbox variable for Active phone checkbox
     */
    private CheckBox mChkActive;

    /**
     * ImageView variable for DND image
     */
    private ImageView mDndImage;

    /**
     * Button variable for DND
     */
    private Button mBtnDnd;

    /**
     * Button variable for active phone
     */
    private LinearLayout mBtnAddDeviceLinearLayout;

    /**
     * Linear layout variable for linearlayout DND
     */
    private LinearLayout mLinearLayoutDnd;

    /**
     * Linear layout variable for linearlayout DND checkbox
     */
    private LinearLayout mChkDndLayout;

    /**
     * Linear layout variable for linearlayout DND
     */
    private LinearLayout mLinearLayoutNopairedScreen;

    /**
     * Linear layout variable for Device List
     */
    private LinearLayout mLinearLayoutDeviceList;

    /**
     * Member for the Recycler view to implement device list
     */
    private FastScrollRecyclerView mDeviceListRecyclerView;

    /**
     * Instance of ListPageScrollerFragment
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Instance of DeviceListAdapter.
     */
    private DeviceListAdapter mDeviceListAdapter;

    /**
     * Used for display disabled text.
     */
    private Float mDisableText;

    /**
     * Used for display enabled text.
     */
    private Float mEnableText;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Variable to check whether Global DND button is pressed or not
     */
    private boolean mIsGlobalDndPressed = false;

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Flag of DND state
     */
    private boolean mIsCurrentStateActive = false;

    /**
     * Instance of Flag of Multi-phone support state
     */
    private boolean mIsMultiPhoneSupportActive = false;

    /**
     * Flag to check if scrolled using tune-knob
     */
    private boolean mIsTuneKnobScroll = false;

    /**
     * Instance of TextView to display no connected text
     */
    private TextView mNoConnectedText;

    /**
     * Instance of TextView to display no paired text
     */
    private TextView mNoPairedText;

    /**
     * Instance of TextView to display device manager title in header of 8.4,10.1"L
     */
    private TextView mTextViewDeviceManager;

    /**
     * Instance of TextView to display two active phone in bottom layout of 8.4,10.1"L
     */
    private TextView mBtnActive;

    /**
     * Instance of ScrollBar Fragment
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Instance of ProjectionSwitchConnectionPopupHandler.
     */
    private ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Presenter class of PhoneBookFragment
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * @brief Constructor used to set DeviceListFragment values.
     */
    public DeviceListFragment() {
        TraceLog.entryLog();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DeviceListFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                          onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        mContext = getContext();
        setActiveStatus(true);
        mFragmentLog.logOnCreateView();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
        mDeviceDetailsPresenter.addView(this);
        mDeviceDetailsPresenter.addDeviceListViewListener(new IDeviceListViewListener() {
            @Override
            public void onDisplayDeviceList(boolean status) {
                setIsShowing(status);
                if (status) {
                    handleBackHkSubscription(status);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onDisplayDeviceList"
                            + status);
                }

            }
        });


        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mDeviceDetailsPresenter.addFavoriteDeviceView(this);

        mDeviceSettingsPresenter.addView(this);
        mIsCurrentStateActive = mDeviceSettingsPresenter.getGlobalDndStatus();
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();

        View view = inflater.inflate(R.layout.fragment_paired_phone_list, container, false);
        mBtnAddDevice = view.findViewById(R.id.button_add_device);
        mBtnDnd = view.findViewById(R.id.button_dnd);
        mBtnDnd.setOnClickListener(this);
        mChkDnd = view.findViewById(R.id.checkbox_dnd);
        mChkDndLayout = view.findViewById(R.id.check_box_container);
        mChkDndLayout.setOnClickListener(this);
        mChkDnd.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.SELECTOR_DEVICE_DND_CHECKBOX));
        mBtnAddDevice.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.ADD_DEVICE_BTN_TEXT));
        mBtnDnd.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.DND_DEVICE_BTN_TEXT));
        mLinearLayoutDnd = view.findViewById(R.id.linear_layout_dnd);
        mLinearLayoutNopairedScreen = view.findViewById(R.id.layout_no_paired_view);
        mLinearLayoutDeviceList = view.findViewById(R.id.linear_layout_device_list);
        mNoConnectedText = view.findViewById(R.id.no_connected_txt_view);
        mNoPairedText = view.findViewById(R.id.no_paired_txt_view);
        //Layout handling for 8.4 inch screens
        initializeLayoutsForEpf(view);
        mLinearLayoutDnd.setOnClickListener(this);
        if (!(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext))) {
            mBtnAddDevice.setOnClickListener(this);
        }
        mChkDnd.setOnCheckedChangeListener(this);
        mDeviceListRecyclerView = view.findViewById(R.id.recycler_view_device_list);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mDeviceListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mDeviceListRecyclerView.setStateChangeListener(this);
        // CACDF-126755 : Removing bounce effect of device list as sometimes ontouch event is mishandled
        // BounceViewHelper.addRecyclerView(mDeviceListRecyclerView);
        mDisableText = PhoneUtilities.getFloatFromId(
                mContext,
                R.dimen.device_setting_text_disable_alpha_value);
        mEnableText = PhoneUtilities.getFloatFromId(
                mContext,
                R.dimen.device_setting_text_enable_alpha_value);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                + mDdJudgementState);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CREATE_DD_JUDGEMENT_STATE,
                mDdJudgementState, "mDdJudgementState OnCreate" + mDdJudgementState);

        if (mDeviceSettingsPresenter != null) {
            boolean globalDndStatus = mDeviceSettingsPresenter.getGlobalDndStatus();
            mDeviceSettingsPresenter.setDndGlobalStatus(globalDndStatus);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCV_MDVC_SETTINGS_PRSNTR_NULL);
        }

        if (mDeviceDetailsPresenter != null) {

            mAddDeviceEnableStatus = mDeviceDetailsPresenter.getAddDeviceButtonState();
            mLogUtility.info(PhoneHmiLogIds.DLF_CREATE_ADD_DEVICE_BUTTON_STATE, mAddDeviceEnableStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DLF_OnCreate_mAddDeviceEnableStatus: " + mAddDeviceEnableStatus);

            // Update add device button state
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                buttonChangeOnStateChange(mDdJudgementState, mAddDeviceEnableStatus);
            } else {
                buttonChangeOnStateChangeEpf(mDdJudgementState, mAddDeviceEnableStatus);
            }

            // Create adapter by passing device list
            mDeviceListAdapter = new
                    DeviceListAdapter(mDeviceDetailsPresenter.getDevicesList(), this);
            mDeviceListRecyclerView.setAdapter(mDeviceListAdapter);
            ((SimpleItemAnimator) mDeviceListRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsPresenter== "
                    + mDeviceDetailsPresenter);
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCV_DVC_DTLS_PRSNTR_NULL);
        }
        updateListScroll();
        updatedDndStatus();

        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            updateMultiPhoneStatus();
        }
        mDeviceDetailsPresenter.addBtDeviceCapabilitiesListener(this);
        return view;
    }

    /**
     * @brief Mehod to handle back HK sub and unSub
     * @param doSubscribe : true - subscribe
     *                    false - unSubscribe
     */
    private void handleBackHkSubscription(boolean doSubscribe) {
        TraceLog.entryLog();
        if (doSubscribe) {
            mPhoneBookPresenter.addBackPressListener(this);
        } else {
            mPhoneBookPresenter.removeBackPressListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Layout handling for setting layouts for 8.4 inch screens
     * @param view : View Instance
     */
    private void initializeLayoutsForEpf(View view) {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
            LinearLayout backButtonContainerDeviceManager = view.findViewById(R.id.back_button_container);
            backButtonContainerDeviceManager.setOnClickListener(this);
            LinearLayout linearLayoutInfoDeviceManager = view.findViewById(R.id.linear_layout_info);
            linearLayoutInfoDeviceManager.setOnClickListener(this);
            mTextViewDeviceManager = view.findViewById(R.id.device_manager_title_text_view);
            mTextViewDeviceManager.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT));
            mDndImage = view.findViewById(R.id.image_view_dnd);
            mChkActive = view.findViewById(R.id.checkbox_active_phone);
            mBtnActive = view.findViewById(R.id.button_active_phone);
            mBtnActive.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .TWO_ACTIVE_PHONE));
            mBtnAddDeviceLinearLayout = view.findViewById(R.id.add_device_button_lay);
            mBtnAddDeviceLinearLayout.setOnClickListener(this);
            mBtnAddDevice.setClickable(false);
            mBtnAddDeviceLinearLayout.setClickable(false);
            mChkActive.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.SELECTOR_DEVICE_DND_CHECKBOX));
            mChkActive.setSoundEffectsEnabled(true);
            mChkActive.setClickable(true);
            mIsMultiPhoneSupportActive = mDeviceDetailsPresenter.getMultiPhoneSupport();
            mChkActive.setOnCheckedChangeListener(this);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onStart.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        displayNoPhoneConnected();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        super.onResume();
        //back button sub while module switch happens and come back
        mPhoneBookPresenter.subscribeBackButtonHk();
        mPhoneBookPresenter.addBackPressListener(this);
        Fragment fragment = null;
        if (getFragmentManager() != null) {
            fragment = getFragmentManager().findFragmentById(R.id.frame_layout_device_list);
        }

        // CACDF-145019: Added screen variant 8.4",10.1"L condition check to initialize
        // list scroll status as no specific tab for Device list screen in 8.4" base variants.
        if (fragment != null && fragment.isVisible() && (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                == PhoneHmiConstants.TAB_ID_DEVICE
                || PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext))) {
            invalidateScrollHighlight();
            setIsShowing(true);
        } else {
            mLogUtility.warn(
                    PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_DEVICES_FRAGMENT_NULL);
        }
        updatedDndStatus();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            setIsShowing(true);
            updateMultiPhoneStatus();
        }
        displayNoPhoneConnected();

        mDeviceListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to invalidate all the variables of list scroll highlight.
     */
    private void invalidateScrollHighlight() {
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mLogUtility.info(PhoneHmiLogIds.DLF_INVALIDATE_SCROLL_HIGHLIGHT);
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        super.onPause();
        //fix for CACDF - 33371
        Fragment fragment = null;
        if (getFragmentManager() != null) {
            fragment = getFragmentManager().findFragmentById(R.id.frame_layout_device_list);
        }
        if (fragment != null && fragment.isVisible() && (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                == PhoneHmiConstants.TAB_ID_DEVICE
                || PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext))
                && mDeviceListAdapter != null) {
            invalidateScrollHighlight();
            mDeviceListAdapter.invalidateItemView();
        } else {
            mLogUtility.warn(
                    PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_DEVICES_FRAGMENT_NULL);
        }
        setIsShowing(false);
        handleBackHkSubscription(false);
        mPhoneBookPresenter.unSubscribeBackButtonHk();
        TraceLog.exitLog();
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
        mFragmentLog.logOnDestroyView();
        setIsShowing(false);
        mDeviceDetailsPresenter.removeView(this);
        mDeviceDetailsPresenter.removeFavoriteDeviceView(this);
        mDeviceSettingsPresenter.removeView(this);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        mDeviceDetailsPresenter.removeProfileDeviceView(this);
        invalidateScrollHighlight();
        mDeviceDetailsPresenter.addBtDeviceCapabilitiesListener(null);
        mDeviceDetailsPresenter.addDeviceListViewListener(null);
        mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to know tab click
     * @param status :Status of the tab.true-Enabled, false otherwise
     */
    @Override
    public void onTabClicked(boolean status) {
        // Do Nothing
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getActiveStatus() {
        mLogUtility.info(PhoneHmiLogIds.DLF_GET_ACTIVE_STATUS, mIsActive);
        return mIsActive;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    private void setActiveStatus(boolean isActive) {
        mLogUtility.info(PhoneHmiLogIds.DLF_SET_ACTIVE_STATUS, isActive);
        this.mIsActive = isActive;
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        mLogUtility.info(PhoneHmiLogIds.PH_DEVICE_LIST_FRAGEMENT_ON_PAGE_SELECTED);
        super.onResume();
        setIsShowing(true);
        invalidateScrollHighlight();
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        mLogUtility.info(PhoneHmiLogIds.PH_DEVICE_LIST_FRAGEMENT_ON_PAGE_UNSELECTED);
        super.onPause();
        setIsShowing(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        //CACDF-33371 : Scroll knob cursor highlight issue.
        if (mDeviceListAdapter != null) {
            mDeviceListAdapter.invalidateItemView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF_isShowing:" + mIsShowing);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_IS_SHOWING,
                mIsShowing, "DLF_isShowing: " + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF setIsShowing:" + isShowing);
        this.mIsShowing = isShowing;
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_SET_IS_SHOWING,
                isShowing, "DLF_isShowing: " + mIsShowing);
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setDeviceListDisplayStatus(isShowing);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_SET_IS_SHOWING_DVC_DTLS_PRSNTR_NULL);
        }
        if (!isShowing) {
            // if screen is not active then scrolling should not be possible.
            invalidateScrollHighlight();
            if (mDeviceListAdapter != null) {
                mDeviceListAdapter.invalidateItemView();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SET_IS_SHOWING_DEVICE_LIST_ADAPTER_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SET_IS_SHOWING_DEVICE_LIST_ADAPTER_NULL");
            }
        }
    }


    /**
     * @brief Method to handle AddDevice button click event
     *        By clicking AddDevice button it start to enable device discovery
     * @param view : variable to hold view
     */
    @Override
    public void onClick(View view) {
        mIsTuneKnobScroll = false;
        Bundle bundle = new Bundle();
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState " + mDdJudgementState);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DD_JUDGEMENT_STATE,
                mDdJudgementState, "mDdJudgementState OnClick" + mDdJudgementState);
        if (view != null) {
            if (view.getId() == R.id.button_add_device && mDeviceDetailsPresenter != null) {
                addDeviceButtonClicked();
            }

            if (view.getId() == R.id.add_device_button_lay && mDeviceDetailsPresenter != null) {
                addDeviceButtonClicked();
            }

            if (view.getId() == R.id.back_button_container && mDeviceDetailsPresenter != null) {
                backButtonClicked();
            }

            if (view.getId() == R.id.linear_layout_dnd || view.getId() == R.id.check_box_container
                    || view.getId() == R.id.button_dnd) {
                if (mDeviceDetailsPresenter != null
                        && mLinearLayoutNopairedScreen.getVisibility() == View.VISIBLE
                        && !mChkDnd.isClickable()) {
                    //CACDF-168960: To fix "Rejection tone played when touchscreen beep was off"
                    mDeviceDetailsPresenter.playRejectionTone();

                } else if (mDeviceDetailsPresenter != null && mChkDnd.isClickable()) {
                    mIsGlobalDndPressed = true;
                    onCheckedChanged(mChkDnd, !mChkDnd.isChecked());
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_DETAILS_PRESENTER_NULL);
                }
            }

            if (view.getId() == R.id.linear_layout_info) {
                DeviceManagerInfoPopupHandler deviceManagerInfoPopupHandler =
                        new DeviceManagerInfoPopupHandler(mContext);
                bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                        .PairingPopupType.TYPE_DEVICE_MANAGER_INFO);
                int receiptId = deviceManagerInfoPopupHandler.showPopup(bundle);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceManager info popup: Receipt No - " + receiptId);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "View is null!");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCV_VIEW_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * brief : Action to perform during back button is clicked
     */
    private void backButtonClicked() {
        TraceLog.entryLog();
        Intent launchIntent = null;
        if (getActivity() != null && mPhoneFragmentPresenter != null
                && getActivity().getPackageManager() != null
                && mPhoneFragmentPresenter.getBackButtonLaunchPackage() != null
                && mPhoneFragmentPresenter.getIsModuleSwitch()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF_backButtonClick_Package"
                    + mPhoneFragmentPresenter.getBackButtonLaunchPackage());
            mLogUtility.info(PhoneHmiLogIds.DLF_BACK_BTN_CLICK_PKGE_NAME,
                    mPhoneFragmentPresenter.getBackButtonLaunchPackage());
            launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    mPhoneFragmentPresenter.getBackButtonLaunchPackage());
            if (launchIntent != null) {
                launchIntent.putExtra(PhoneHmiConstants
                        .INTENT_DM_BACKBUTTON_PRESSED, "DM_BACKBUTTON_PRESSED");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF_backButtonClicked_Intent: "
                        + launchIntent.getExtras().toString());
                mLogUtility.info(PhoneHmiLogIds.DLF_BACKBUTTON_INTENT,
                        launchIntent.getExtras().toString());
                startActivity(launchIntent);
            }
            mPhoneFragmentPresenter.setBackButtonLaunchPackage(null);
            // when the phone screen is hidden, notify the status to phone service
            mLogUtility.info(PhoneHmiLogIds.DLF_ON_PHONE_SCREEN_HIDDEN_TRIGER);
            mPhoneFragmentPresenter.onPhoneScreenHidden();
            mPhoneFragmentPresenter.setPhoneModuleActiveStatus(false);
            // when DM screen is not visible to user, set status as false.
            mPhoneFragmentPresenter.setDmScreenActiveStatus(false);
        } else {
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.switchToMultiPagerFragment();
            }
            setIsShowing(false);
        }
    }

    /**
     * @brief : Action to perform during add device button click.
     */
    private void addDeviceButtonClicked() {
        TraceLog.entryLog();
        if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
            mLogUtility.info(PhoneHmiLogIds.DLF_ADBC_ADD_BTN_ENABLE_STATUS, mAddDeviceEnableStatus);
            if (mAddDeviceEnableStatus) {
                checkForProjectionSwitchConnectionPopupForAddBtn();
            } else if (mDriverDistractionPresenter != null) {
                mDriverDistractionPresenter.playRejectionTone();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDriverDistractionPresenter null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_ADBC_ADD_BTN_DISABLE_DSTRCTN_PRSNTR_NULL);
            }
        } else if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            showDdlLockoutPopup();
            if (mDriverDistractionPresenter != null) {
                mDriverDistractionPresenter.playRejectionTone();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDriverDistractionPresenter null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_ADBC_OC_MDRVR_DSTRCTN_PRSNTR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDdJudgementState null "
                    + mDdJudgementState);
            mLogUtility.warn(PhoneHmiLogIds.DLF_ADBC_OC_MDD_JDGMNT_STATE_NULL);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to check if projection switch connection popup need to show for add btn.
     */
    private void checkForProjectionSwitchConnectionPopupForAddBtn() {
        TraceLog.entryLog();
        String profile = checkActiveProjectionProfile();
        if (!profile.isEmpty() && !mDeviceDetailsPresenter.isProjectionSwitchPopupShowing()) {
            mProjectionSwitchConnectionHandler = new ProjectionSwitchConnectionPopupHandler(mContext, this);
            mProjectionSwitchConnectionHandler.setOkEventStatus(
                    PhoneHmiConstants.ProjectionSwitchStatus.DEVICE_DISCOVERY);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE,
                    PhoneHmiConstants.PhonePopupIds.PROJECTION_SWITCH_CONNECTION_POPUP);

            mLogUtility.info(PhoneHmiLogIds.DDF_ACTIVE_PROFILE, profile);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile : " + profile);
            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                    && !mDeviceDetailsPresenter.isProjectionSwitchPopupShowing()) {
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                mProjectionSwitchConnectionHandler.showPopup(bundle);
            }
        } else {
            mDeviceDetailsPresenter.startDiscoveryMode();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the current profile
     * @return String : Processed output.
     */
    private String checkActiveProjectionProfile() {
        TraceLog.entryLog();
        String profileValue = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
        //CACDF-132466 - Active projection profile is validated using interface isAnyDeviceActiveForProfile
        if (mDeviceDetailsPresenter != null) {
            if (mDeviceDetailsPresenter.isAnyDeviceActiveForProfile(DeviceConstants.PROFILE_CAR_PLAY)) {
                profileValue = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DISCONN_PROJECTION_CARPLAY);
            } else if (mDeviceDetailsPresenter.isAnyDeviceActiveForProfile(DeviceConstants.PROFILE_ANDROID_AUTO)) {
                profileValue = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DISCONN_PROJECTION_ANDROID_AUTO);
            } else {
                //do nothing
            }

        }

        /*In some rare case the profile value will be empty in that case it will directly fetch the
          profile value from service in below code snippet
         */
        if (profileValue.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            int profile = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
            if (profile != PhoneHmiConstants.KEY_PROJECTION_INVALID) {
                if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                    profileValue = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.DISCONN_PROJECTION_CARPLAY);
                } else if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    profileValue = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.DISCONN_PROJECTION_ANDROID_AUTO);
                } else {
                    // Do Nothing
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "checkActiveProjectionProfile profileValue : " + profileValue);
        mLogUtility.info(PhoneHmiLogIds.ACTIVE_PROJ_PROFILE, profileValue);
        TraceLog.exitLog();
        return profileValue;
    }

    /**
     * @brief Method to handle Device list click event
     *        This method handles the function icon presses.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    @Override
    public void onClickDeviceList(DeviceData deviceData, int functionType, int state) {
        TraceLog.entryLog();
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId: " + deviceId
                    + ", functionType : " + functionType + ", state : " + state);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_LIST_DEVICE_ID,
                    deviceId, "deviceId-: " + deviceId);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_LIST_ITEMS,
                    new Integer[] {functionType, state},
                    " functionType : " + functionType + ", state : " + state);
            if (state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, false,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, true);
            } else if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                showPopupForDisableChargeOnlyMode(deviceData, functionType);
            } else {
                mDeviceDetailsPresenter.changeFunctionIconState(deviceData.getDeviceId(),
                        functionType, state);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCDL_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Device list click event
     *        This method handles the media function icon presses.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Media
     * @param state : Status of the profile
     */
    @Override
    public void onClickAudioIcon(DeviceData deviceData, int functionType, int state) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId-: " + deviceData.getDeviceId()
                    + ", functionType : " + functionType + ", state : " + state);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_AUDIO_ICON_DEVICE_ID,
                    deviceData.getDeviceId(), "DeviceId: " +  deviceData.getDeviceId());
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_AUDIO_ICON_ITEMS,
                    new Integer[] {functionType, state},
                    " functionType : " + functionType + ", state : " + state);
            if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                showPopupForDisableChargeOnlyMode(deviceData, functionType);
            } else {
                mDeviceDetailsPresenter.changeFunctionIconState(deviceData.getDeviceId(),
                        functionType, state);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData Is Null-");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCAI_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Device list click event
     *        This method handles the projection function icon presses.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Projection
     * @param state : Status of the profile
     * @param projectionProfileType : Contains the projection profile type
     */
    @Override
    public void onClickProjectionIcon(DeviceData deviceData, int functionType, int state,
                                      int projectionProfileType) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId : " + deviceData.getDeviceId()
                    + ", functionType : " + functionType + ", state : " + state);
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            String deviceId = deviceData.getDeviceId();
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_PROJECTION_ICON,
                    new Integer[]{connectionManagerId, functionType, state, projectionProfileType},
                    "deviceId = [" + deviceId + "]");
            if (state == PhoneHmiConstants.FUNCTION_CHARGING) {
                // show popup for disabling charge-only mode
                showPopupForDisableChargeOnlyMode(deviceData, projectionProfileType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onClickProjectionIcon startProjection");
                if (projectionProfileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                        && state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                    // notifying DMM to launch projection
                    deviceData.setShouldLaunchProjection(true);
                }
                // start projection for all other states
                mProjectionDetailsPresenter.startProjection(deviceData, projectionProfileType);
            }
            if (projectionProfileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                if (state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "userConnectedDevices");
                    mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
                } else {
                    mDeviceDetailsPresenter.userConnectedDevices(deviceId, false);
                }
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null-");
            mLogUtility.info(PhoneHmiLogIds.DLF_ON_CLICK_PROJECTION_ICON_DEVICE_DATA_IS_NULL);
            mLogUtility.warn(PhoneHmiLogIds.DLF_OCPI_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Device name click event
     *        This method handles the device name presses.
     * @param listData : Contains the Device list item instance
     */
    @Override
    public void onClickDeviceName(ListData listData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DLF_ON_CLICK_DEVICE_NAME);
        checkForProjectionSwitchConnPopupForDeviceNameClick(listData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if Switch projection connection need to show.
     * @param listData : Instance of ListData.
     */
    private void checkForProjectionSwitchConnPopupForDeviceNameClick(ListData listData) {
        TraceLog.entryLog();
        mLogUtility.warn(PhoneHmiLogIds.DLF_CHECK_FOR_SWITCH_CONN_POPUP);
        if (listData != null) {
            handleDeviceNameClick(listData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Instance of list data is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_CHECK_FOR_SWITCH_CONN_POPUP_LIST_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle device name click event.
     * @param listData : Instance of listData.
     */
    private void handleDeviceNameClick(ListData listData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ListData: " + listData.toString());
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_NAME_LIST_DATA,
                listData.toString(), "ListData : " + listData.toString());
        mDeviceSettingsPresenter.setSelectedDevice(listData);
        mDeviceDetailsPresenter.setPreviousViewedScreen(PhoneHmiConstants
                .SCREEN_ID_ADD_DEVICE_PAGE);
        updateConnectionStatusDeviceItem(listData);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of RecyclerView item.
     */
    @Override
    public void onTouch() {
        TraceLog.entryLog();
        mIsTuneKnobScroll = false;
        invalidateScrollHighlight();
        TraceLog.entryLog();
    }

    /**
     * @brief Method to update connection status of device.
     * @param listData : Instance of list data.
     */
    private void updateConnectionStatusDeviceItem(@NonNull ListData listData) {
        TraceLog.entryLog();
        DeviceData deviceData = listData.getDeviceData();
        if (deviceData != null && mDeviceSettingsPresenter != null) {
            listData.setConnectionStatus(mDeviceSettingsPresenter.checkDeviceProfileConnectionStatus(deviceData));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData.isDeviceConnected()"
                    + listData.isDeviceConnected());
            mLogUtility.info(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_IS_DEVICE_CONNECTED,
                    listData.isDeviceConnected(), "listData.isDeviceConnected()");
            if (listData.isDeviceConnected()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Disconnect device");
                mLogUtility.info(PhoneHmiLogIds
                                .DEVICE_LIST_FRAGMENT_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DISCONNECT_DEVICE,
                        "Disconnect device", "Disconnect device");
                /*CACAQ-3718 fix -  To confirm the Delete / Disconnect Confirmation popup
                    behavior in device settings list. */
                if (mDeviceDetailsPresenter != null) {
                    ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
                    if (selectedListData != null) {
                        mDeviceData = selectedListData.getDeviceData();
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list data is null");
                        mLogUtility.warn(PhoneHmiLogIds.LIST_DATA_NULL,
                                "list data",
                                "listData is null");
                    }

                    if (mDeviceData != null) {
                        mDeviceId = mDeviceData.getDeviceId();
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData_is_null");
                        mLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                                "deviceData",
                                "deviceData_is_null:");
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId- " + mDeviceId);
                    mDeviceSettingsPresenter.changeDeviceConnectionStatus(mDeviceId,
                            PhoneHmiConstants.DEVICE_DISCONNECT);
                    mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, false);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter is null : ");
                    mLogUtility.warn(PhoneHmiLogIds
                            .DLF_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DEVICE_DETAILS_PRESENTER_NULL);
                }
            } else {
                handleDeviceConnection(listData, deviceData);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData_is_null:");
            mLogUtility.warn(PhoneHmiLogIds.DLF_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show popup for disable charge only mode
     * @param deviceData : device data
     * @param functionType : Represents function type
     */
    private void showPopupForDisableChargeOnlyMode(DeviceData deviceData, int functionType) {
        TraceLog.entryLog();
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_SHOW_POPUP_FOR_CHARGE_ONLY_MODE,
                    functionType, "deviceId = [" + deviceId + "]");
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData_is_Null:");
            mLogUtility.info(PhoneHmiLogIds.DLF_SHOW_POPUP_FOR_DISABLE_CHARGE_ONLY_MODE_DEVICE_DATA_NULL);
        }
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.showPopupForDisableCom(mContext, deviceData, functionType);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_SPFDCOM_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hanlde the connection opertion of device.
     * @param listData : Instance of list data.
     * @param deviceData : Instance of device data.
     */
    private void handleDeviceConnection(@NonNull ListData listData,
                                        @NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Connect device");
        mLogUtility.info(PhoneHmiLogIds
                        .DEVICE_LIST_FRAGMENT_HANDLE_DEVICE_CONNECTION_CONNECT_DEVICE,
                "connect device", "connect device");
        //CACDF-121821:Fix for device data null issue in Switch Projection after enabling COM
        mDeviceDetailsPresenter.setDeviceDataForSwitchProjection(deviceData);
        if (deviceData.getChargeOnlyMode()) {
            mDeviceSettingsPresenter.changeChargeOnlyMode(deviceData.getDeviceId(), false, false);
        }
        /*CACDF-35310 fix- To connect device after enabling COM while pressing device name*/
        mDeviceDetailsPresenter.handleProfileConnectionOnClick(listData, deviceData,
                PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Device setting click event
     *        This method handles the setting icon presses.
     * @param listData : Contains the Device list item instance
     */
    @Override
    public void onClickDeviceSettings(@NonNull ListData listData) {
        TraceLog.entryLog();
        handleBackHkSubscription(false);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData: " + listData.toString());
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_SETTINGS_LIST_DATA,
                listData.toString(), "ListData : " + listData.toString());
        mDeviceSettingsPresenter.setSelectedDevice(listData);
        mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
        setIsShowing(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle global DND option click event.
     *        This method handles the global DND option changes.
     * @param status : contains global DND status
     */
    @Override
    public void onClickGlobalDndOption(boolean status) {
        TraceLog.entryLog();
        mDeviceSettingsPresenter.setGlobalDndStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle multi phone support option click event.
     *        This method handles multi phone support changes.
     * @param multiPhoneStatus : contains multiPhone support status
     */
    @Override
    public void onClickMultiPhoneSupportOption(boolean multiPhoneStatus) {
        TraceLog.entryLog();
        mDeviceDetailsPresenter.setMultiPhoneSupport(multiPhoneStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the device list.
     * @param devicesList : Details of devices list.
     */
    @Override
    public void updateDeviceList(List<ListData> devicesList) {
        TraceLog.entryLog();
        if (devicesList != null) {
            mDeviceListRecyclerView.setScrollBarPageCountInitStatus(false);
            //CACDF-33371 : scroll knob cursor is not displayed.
            mDeviceListAdapter.refreshDeviceList(devicesList);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceDataList is null!");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_DEVICE_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Represents the instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DLF_DD_STATUS_CHANGED, deviceData.getDeviceId());
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            deviceListAdapter.updateProfileStatus(deviceData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_DD_STATUS_ADAPTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null && deviceDataList != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null) {
                mLogUtility.info(PhoneHmiLogIds.REFRESH_LIST_TRIGGERED, deviceDataList.size());
                TraceLog.log(Log.INFO,
                        PhoneHmiConstants.TAG, "refreshDeviceList triggered");
                mDeviceListRecyclerView.setScrollBarPageCountInitStatus(false);
                deviceListAdapter
                        .refreshDeviceList(mDeviceDetailsPresenter.getDevicesList());
                initializeScrollBar();
                displayNoPhoneConnected();

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.ADAPTER_NULL,
                        "DeviceListFragment onPairedDeviceListChanged DeviceListAdapter is null",
                        "DeviceListFragment onPairedDeviceListChanged DeviceListAdapter is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OPDLC_MDVC_LIST_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null && sortedDeviceList != null) {
            mLogUtility.info(PhoneHmiLogIds.DLF_SORTED_LIST_CHANGED, sortedDeviceList.size());
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null) {
                mDeviceListRecyclerView.setScrollBarPageCountInitStatus(false);
                deviceListAdapter
                        .refreshDeviceList(mDeviceDetailsPresenter.getDevicesList());
                displayNoPhoneConnected();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_OSDLC_DVC_LIST_ADAPTER_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OSDLC_MDVC_LIST_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to notify the connected device AudioGateWay State change
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // do nothing
    }

    /**
     * @brief Override method to notify the multi phone support status change
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "multiphone support status: " + status);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_MULTI_PHONE_STATUS_CHANGED_STATUS,
                status, "multiphone support status: " + status);
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            deviceListAdapter.updateMultiPhoneSupportStatus(status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OMPSC_DVC_LIST_ADAPTER_NULL);
        }
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            updateMultiPhoneStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
    }

    /**
     * @brief Overridden function used when new screen to displayed.
     * @param screenId : Screen id of new screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        TraceLog.entryLog();

        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndGlobalStatus(status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OGDSC_MDVC_SETTINGS_PRSNTR_NULL);
        }

        if (mDeviceListRecyclerView != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null) {
                deviceListAdapter
                        .updatePhoneDndStatus(mDeviceDetailsPresenter.getDevicesList());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_OGDSC_DVC_LIST_ADAPTER_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OGDSC_MDVC_LIST_RECYCLER_VIEW_NULL);
        }
        updatedDndStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //Do Nothing
    }

    /**
     * @brief Method to change the button state on the  basis of driver distraction status .
     * @param state : State of Driver Distraction
     */
    private void buttonChangeOnStateChange(int state, Boolean enableStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_STATE,
                state, "state: " + state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
            if (enableStatus != null && enableStatus) {
                mBtnAddDevice.setAlpha(mEnableText);
                mBtnAddDevice.setSoundEffectsEnabled(true);
            } else {
                mBtnAddDevice.setAlpha(mDisableText);
                mBtnAddDevice.setSoundEffectsEnabled(false);
            }
            mBtnAddDevice.setClickable(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
        } else if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            mBtnAddDevice.setAlpha(mDisableText);
            mBtnAddDevice.setSoundEffectsEnabled(false);
            mBtnAddDevice.setClickable(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid State");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_INVALID_STATE,
                    "Invalid State", "Invalid State");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to change the button state on the  basis of driver distraction status .
     * @param state : State of Driver Distraction
     */
    private void buttonChangeOnStateChangeEpf(int state, Boolean enableStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_STATE,
                state, "state: " + state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
            if (enableStatus != null && enableStatus) {
                mBtnAddDevice.setAlpha(mEnableText);
                mBtnAddDeviceLinearLayout.setAlpha(mEnableText);
                mBtnAddDeviceLinearLayout.setSoundEffectsEnabled(true);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "enableStatus is null or false");
                mBtnAddDevice.setAlpha(mDisableText);
                mBtnAddDeviceLinearLayout.setAlpha(mDisableText);
                mBtnAddDeviceLinearLayout.setSoundEffectsEnabled(false);
            }
            mBtnAddDeviceLinearLayout.setClickable(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
        } else if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            mBtnAddDevice.setAlpha(mDisableText);
            mBtnAddDeviceLinearLayout.setAlpha(mDisableText);
            mBtnAddDeviceLinearLayout.setSoundEffectsEnabled(false);
            mBtnAddDeviceLinearLayout.setClickable(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state: " + state);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid State");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_INVALID_STATE,
                    "Invalid State", "Invalid State");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        mDdJudgementState = state;
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            buttonChangeOnStateChange(mDdJudgementState, mAddDeviceEnableStatus);
        } else {
            buttonChangeOnStateChangeEpf(mDdJudgementState, mAddDeviceEnableStatus);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE,
                mDdJudgementState, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show warning popup when user clicks on add device button .
     */
    public void showDdlLockoutPopup() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DriverDistractionLockPopupHandler showPopup");
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_DD_POPUP_SHOW);
        DriverDistractionLockPopupHandler ddlPopupHandler
                = new DriverDistractionLockPopupHandler(mContext);
        ddlPopupHandler.showPopup(null);
    }

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite devices list.
     */
    @Override
    public void onFavoriteDeviceListChanged(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null) {
                mDeviceListRecyclerView.smoothScrollToPosition(PhoneHmiConstants.START_POSITION);
                mDeviceListRecyclerView.setScrollBarPageCountInitStatus(false);
                deviceListAdapter
                        .refreshDeviceList(mDeviceDetailsPresenter.getDevicesList());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_OFDLC_DVC_LIST_ADAPTER_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OFDLC_MDVC_LIST_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Hfp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_HFP_STATUS_CHANGED, status);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_HFP_STATUS_CHANGED_DEVICE_ID, deviceId);
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device list adapter not null");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_CHANGE_ENABLE_STATUS);
            deviceListAdapter.changeEnableStatus(
                    mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_ADAPTER_NULL);
        }

        if (deviceId != null) {
            checkAndResetRequestedDevice(deviceId, status, PhoneHmiConstants.KEY_HFP_PROFILE);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_DEVICE_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to check and update the connection requested device details.
     * @param deviceId : Contains the paired device details.
     * @param status : Contains the profile status.
     * @param profileType : Contains the profile type details.
     */
    private void checkAndResetRequestedDevice(@NonNull String deviceId, int status,
                                              int profileType) {
        TraceLog.entryLog();
        HashMap<Integer, String> requestedDevices = mDeviceDetailsPresenter.getConnectionRequestedDevice();

        if (requestedDevices != null) {
            int connected = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
            int disconnected = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
            if (profileType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE
                    || profileType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                    || profileType == PhoneHmiConstants.KEY_CAR_LIFE_PROFILE) {
                connected = PhoneHmiConstants.ProjectionProfile.STATE_CONNECT;
                disconnected = PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId
                    + " status : " + status);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_CHECK_AND_REQUESTED_DEVICE_DEVICEID,
                    deviceId, "deviceId: " + deviceId);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_CHECK_AND_REQUESTED_DEVICE_STATUS,
                    status, "status: " + status);
            if (requestedDevices.containsKey(profileType)
                    && deviceId.equals(requestedDevices.get(profileType))) {
                if (status == connected || status == disconnected) {
                    mDeviceDetailsPresenter.setConnectionRequestedDevice(null, profileType);
                } else {
                    // Do nothing
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "requestedDeviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_CARRD_RQSTD_DVC_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the A2dp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_A2DP_STATUS_CHANGED, status);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_A2DP_STATUS_CHANGED_DEVICE_ID, deviceId);
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Device list fragment A2DP status changed");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_A2DP_CHANGE_ENABLE_STATUS);
            deviceListAdapter.changeEnableStatus(
                    mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OA2SC_DVC_LIST_ADAPTER_NULL);
        }

        if (deviceId != null) {
            checkAndResetRequestedDevice(deviceId, status, PhoneHmiConstants.KEY_A2DP_PROFILE);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OA2SC_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the AVRCP connection status changed.
     * @param deviceId : Paired device details.
     * @param status : AVRCP status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_AVRCP_STATUS_CHANGED, status);
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_AVRCP_STATUS_CHANGED_DEVICE_ID, deviceId);
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Device list fragment AVRCP status changed");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_AVRCP_CHANGE_ENABLE_STATUS);
            deviceListAdapter.changeEnableStatus(
                    mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ADAPTER_NULL,
                    "DeviceListFragment updateListItems DeviceListAdapter is null");
        }

        if (deviceId != null) {
            checkAndResetRequestedDevice(deviceId, status, PhoneHmiConstants.KEY_AVRCP_PROFILE);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OASC_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Projection status.
     * @param projectionType : Type of Projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_HPROJECTION_STATUS_CHANGED_DEVICE_ID, deviceId);
        DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                .getAdapter();
        if (deviceListAdapter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Device list fragment projection status changed");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_PROJECTION_CHANGE_ENABLE_STATUS);
            deviceListAdapter.changeEnableStatus(
                    mDeviceDetailsPresenter.isNotIntermediateConnectionStatusForAnyDevice());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OPSC_DVC_LIST_ADAPTER_NULL);
        }

        if (deviceId != null) {
            checkAndResetRequestedDevice(deviceId, status, projectionType);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_OPSC_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null && mContext != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollPositionEightPointFourVariant(position);
            } else {
                mDeviceListRecyclerView.stopScroll();
                mDeviceListRecyclerView.scrollBy(PhoneHmiConstants.START_POSITION, position);
            }
            // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
            // happen  rather than tune knob
            invalidateScrollHighlight();
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_DEVICE_LIST_RECYCLER_VIEW_NULL,
                    "DeviceListFragment onScrollDone DeviceListRecyclerView is null",
                    "DeviceListFragment onScrollDone DeviceListRecyclerView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled for 8.4,10."L and 10."P variant
     * @param position : position of scroll to be done
     */
    public void setScrollPositionEightPointFourVariant(int position) {
        TraceLog.entryLog();
        if (mLinearLayoutManager != null && mDeviceListRecyclerView.getAdapter() != null) {
            if ((mLinearLayoutManager.findLastVisibleItemPosition()
                    - mLinearLayoutManager.findFirstVisibleItemPosition())
                    == (mDeviceListRecyclerView.getAdapter().getItemCount()
                    - PhoneHmiConstants.CONSTANT_ONE)) {
                mDeviceListRecyclerView.smoothScrollToPosition(position);
            } else {
                mDeviceListRecyclerView.scrollToPosition(position);
            }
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
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF_onAddDeviceButtonStateChanged: "
                + enableStatus);
        mLogUtility.info(PhoneHmiLogIds.DLF_ADD_DEVICE_BUTTON_STATE, enableStatus);
        mAddDeviceEnableStatus = enableStatus;
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            buttonChangeOnStateChange(mDdJudgementState, enableStatus);
        } else {
            buttonChangeOnStateChangeEpf(mDdJudgementState, enableStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //Do nothing
    }

    /**
     * @brief Method used to update device list.
     */
    @Override
    public void updateListItems() {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null) {
                mDeviceListRecyclerView.setScrollBarPageCountInitStatus(false);
                deviceListAdapter
                        .refreshDeviceList(mDeviceDetailsPresenter.getDevicesList());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_LIST_ITEMS_NULL,
                        "DeviceListFragment updateListItems DeviceListAdapter is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListRecyclerView is null");
            mLogUtility.warn(PhoneHmiLogIds.DLF_ULI_MDVC_LIST_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DLF_PowerStatus: " + powerState);
        mLogUtility.info(PhoneHmiLogIds.DLF_POWER_STATE_CHANGE, powerState);
        //Display No Phone connected screen upon IGN OFF->ON
        if (powerState == PhoneHmiConstants.VehiclePowerStatus.ON_APP_RESTART
                || powerState == PhoneHmiConstants.VehiclePowerStatus.ON_APP_RESUME) {
            displayNoPhoneConnected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating DND status forcefully.
     * @param dndStatus : Hold the global DND status value.
     */
    @Override
    public void notifyForceDndStatusChanged(boolean dndStatus) {
        TraceLog.entryLog();
        mChkDnd.setChecked(dndStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to set frame layout of scrollbar based on variants
     * @param fragmentManager : contains child fragmentManager
     */
    private void setScrollBarFrameBasedOnVariant(FragmentManager fragmentManager) {
        TraceLog.entryLog();
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && !PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 7");
            mListPageScrollerFragment = new ListPageScrollerFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_device_list_scroll_container,
                            mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 8.4");
            mScrollBarFragment = new ScrollBarFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_device_list_scroll_container,
                            mScrollBarFragment).commit();
            mDeviceListRecyclerView.setFastScrollEnabled(false);
            mScrollBarFragment.addScrollFragmentInteractionListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled
     */
    private void updateListScroll() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        if (mContext != null && fragmentManager != null) {
            setScrollBarFrameBasedOnVariant(fragmentManager);
        }
        mDeviceListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mDeviceListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                if (mContext != null && mDeviceListRecyclerView != null && mDeviceListAdapter != null) {
                    setScrollDisplacementUpdate(verticalPosition);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_DEVICE_LIST_RECYCLER_VIEW_NULL,
                            "DeviceListFragment onScrolled adapter/recylerview is null");
                }
                if (mLinearLayoutManager != null) {
                    if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                    } else {
                        mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    }
                }
                mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition,
                        "DeviceListFragment onScrolled mScrolledPosition");
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
                // happen  rather than tune knob
                if (!mIsTuneKnobScroll) {
                    invalidateScrollHighlight();
                }
                mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled inorder to update displacement
     * @param verticalPosition : contains scrollbar vertical position
     */
    private void setScrollDisplacementUpdate(int verticalPosition) {
        TraceLog.entryLog();
        if ((PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || PhoneUtilities.isTenPointOnePortraitVariant(mContext))
                && mScrollBarFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view for 8.4");
            mDisplacement = mScrollBarFragment.onScrollComplete(mDeviceListRecyclerView);
            mScrollBarFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDeviceListRecyclerView
                            .getLayoutManager(), mDeviceListAdapter.getItemCount());
        } else if (mListPageScrollerFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view");
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDeviceListRecyclerView
                            .getLayoutManager(), mDeviceListAdapter.getItemCount());
            mDisplacement += verticalPosition;
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                    "DeviceListFragment setScrollDisplacementUpdate ListPageScrollerFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled
     */
    private void setScrollVisibility() {
        TraceLog.entryLog();
        if (mListPageScrollerFragment.isAdded() && mDeviceListRecyclerView != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            boolean scrollVisibility = (deviceListAdapter != null
                    && deviceListAdapter.getItemCount() > PhoneHmiConstants
                    .DEVICE_LIST_COUNT_THREE);
            mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(scrollVisibility);

            //CACDF-149591 : Updated scrollbar Up/Down button, enable/disable status on device list change
            if (scrollVisibility && mDeviceListAdapter != null) {
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                        mDeviceListRecyclerView
                                .getLayoutManager(), mDeviceListAdapter.getItemCount());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled for eight point four and Ten Point One variant
     * */
    private void setScrollVisibilityEightPointFourOrTenPointOne() {
        TraceLog.entryLog();
        if (mScrollBarFragment != null && mScrollBarFragment.isAdded() && mDeviceListRecyclerView != null) {
            DeviceListAdapter deviceListAdapter = (DeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (deviceListAdapter != null && deviceListAdapter.getItemCount() > PhoneHmiConstants
                    .DEVICE_LIST_COUNT_FOUR) {
                mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_PAIRED_PHONE_ITEM_COUNT,
                        deviceListAdapter.getItemCount(), "Paired devices count"
                                + deviceListAdapter.getItemCount());
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(true);
            } else {
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize :Rotated step size of tune knob.
     * @brief Method to get the listener of tune knob scrolled left.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        checkScrollEnabledInDeviceList();
        if (isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE,
                    stepSize, "onScrollLeft: " + stepSize);
            changeListItemPositionUp(stepSize);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListFragment not active");
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                    "ContactListFragment not active", "ContactListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onScrollRight(int stepSize) {
        TraceLog.entryLog();
        checkScrollEnabledInDeviceList();
        if (isShowing()) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollRight" + stepSize);
            mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE,
                    stepSize, "onScrollLeft: " + stepSize);
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_RIGHT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            changeListItemPositionDown(stepSize);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListFragment not active");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListFragment not active");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                    "ContactListFragment not active", "ContactListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        checkScrollEnabledInDeviceList();
        // As part of CACDF-123371 pairing popup status check added.
        if (isShowing() && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE
                && !mDeviceDetailsPresenter.getPairingDialogShowStatus()) {
            View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
            if (mDeviceListAdapter != null) {
                mDeviceListAdapter.onDeviceListClick(itemView, mSelectedItemPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DLF_OBE_DVC_LIST_ADAPTER_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceListFragment not active");
            mLogUtility.info(PhoneHmiLogIds.DLF_DEVICE_LIST_FRAGMENT_NOT_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mDeviceListAdapter != null
                && mDeviceListAdapter.getItemCount() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            } else {
                mIsFirstTimeScrolled = true;
            }
            mIsTuneKnobScroll = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "current position: " + mSelectedItemPosition);
            mDeviceListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceListRecyclerView.smoothScrollToPosition(mSelectedItemPosition);
                    mDeviceListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            mLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_LIST_ITEM_SELECTION_NOT_UPDATED,
                    "list item selection not updated",
                    "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        if (mDeviceListAdapter != null
                && mDeviceListAdapter.getItemCount() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            } else {
                mIsFirstTimeScrolled = true;
            }
            mIsTuneKnobScroll = true;
            mDeviceListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceListRecyclerView.smoothScrollToPosition(mSelectedItemPosition);
                    mDeviceListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "current position: " + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            mLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_LIST_ITEM_SELECTION_NOT_UPDATED,
                    "list item selection not updated",
                    "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to validate and set list position.
     * @param position : current position.
     */
    private void validateAndSetListPosition(int position) {
        if (isAdded() && isVisible() && getUserVisibleHint()) {
            if (mDeviceListAdapter != null && mSelectedItemPosition > mDeviceListAdapter.getItemCount()
                    - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = mDeviceListAdapter.getItemCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_VALIDATE_AND_SET_LIST_POSITION_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "current position: " + mSelectedItemPosition);
        }
    }

    /**
     * @brief This method is used to validate and get DND status
     */
    private void updatedDndStatus() {
        TraceLog.entryLog();
        boolean dndstatus;
        if (mDeviceSettingsPresenter != null) {
            dndstatus = mDeviceSettingsPresenter.getGlobalDndStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updatedDndStatus:" + dndstatus);
            mLogUtility.info(PhoneHmiLogIds.DLF_UPDATED_DND_STATUS, dndstatus);
            mChkDnd.setChecked(dndstatus);
        } else {
            mLogUtility.warn(
                    PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_DND_STATUS_NULL_OBJECT,
                    "DeviceListFragment  updatedDndStatus DevicesettingsPresenter is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to validate and get Multi-phone status
     */
    private void updateMultiPhoneStatus() {
        TraceLog.entryLog();
        boolean multiPhoneStatus;
        if (mDeviceDetailsPresenter != null) {
            multiPhoneStatus = mDeviceDetailsPresenter.getMultiPhoneSupport();
            mChkActive.setChecked(multiPhoneStatus);
        } else {
            mLogUtility.warn(
                    PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_DND_STATUS_NULL_OBJECT,
                    "DeviceListFragment  updateMultiPhoneStatus mDeviceDetailsPresenter is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle DND ON/OFF case.
     * @param buttonView : Variable to hold button view.
     * @param isChecked : True when option is turned ON or else false.
     */
    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        TraceLog.entryLog();
        //Global DND logic will be executed only when user presses the Global DND button in
        //device manager screen.
        if (buttonView.getId() == R.id.checkbox_dnd) {
            if (mIsGlobalDndPressed || buttonView.isPressed()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onCheckedChanged_value of dnd"
                        + mIsCurrentStateActive);
                mLogUtility.info(PhoneHmiLogIds.DLF_ON_CHECKED_CHANGED_VALUE_OF_DND, mIsCurrentStateActive);
                mIsGlobalDndPressed = false;
                handleDndPhoneOnChange(isChecked);
            } else {
                if (mDeviceSettingsPresenter != null && mDeviceDetailsPresenter != null) {
                    mDeviceSettingsPresenter.setDndGlobalStatus(isChecked);
                    //Global DND status is updated to service only when there is a change in global DND status.
                    if (mDeviceDetailsPresenter.getGlobalDndStatus() != isChecked) {
                        mDeviceDetailsPresenter.setGlobalDndForceStatus(isChecked);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_DND_STATUS_NULL_OBJECT);
                }
            }
        } else if (buttonView.getId() == R.id.checkbox_active_phone) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "value of multiphone "
                    + mIsCurrentStateActive);
            handleMultiphoneSupportChange(isChecked);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Dnd error");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the status change DND.
     * @param isChecked : Contains the status of DND item
     */
    private void handleDndPhoneOnChange(boolean isChecked) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "value of dnd "
                + isChecked);
        // This if case is to check whether global dnd is checked,
        // if yes we need to update default message according to the language
        if (isChecked) {
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.setDefaultDndLanguage();
            }
        }
        if (!mIsCurrentStateActive) {
            mChkDnd.setChecked(true);
            mIsCurrentStateActive = true;
        } else {
            mChkDnd.setChecked(false);
            mIsCurrentStateActive = false;

        }
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndGlobalStatus(isChecked);
            mDeviceSettingsPresenter.setGlobalDndStatus(isChecked);
        } else {
            mLogUtility.warn(
                    PhoneHmiLogIds.DEVICE_LIST_FRAGMENT_UPDATE_DND_STATUS_NULL_OBJECT,
                    "DeviceListFragment handleDndPhoneOnChange  DevicesettingsPresenter is null ");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle the status change of multiphone support.
     * @param isChecked : Contains the status of DND item
     */
    private void handleMultiphoneSupportChange(boolean isChecked) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "value of multiphone:isChecked"
                + isChecked);
        if (!mIsMultiPhoneSupportActive) {
            mChkActive.setChecked(true);
            mIsMultiPhoneSupportActive = true;

        } else {
            mChkActive.setChecked(false);
            mIsMultiPhoneSupportActive = false;
        }
        onClickMultiPhoneSupportOption(isChecked);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display no phone connected
     */
    private void displayNoPhoneConnected() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            boolean registerTuneKnob;
            // if any device is paired, tune knob is subscribed
            // else it is not subscribed when no phone connected.
            List<ListData> deviceList = mDeviceDetailsPresenter.getDevicesList();
            if (deviceList != null && deviceList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                registerTuneKnob = true;
                setIsShowing(true);
            } else {
                registerTuneKnob = false;
                setIsShowing(false);
            }
            //Tune knob is subscribed only if phone module is active.
            if (mDeviceDetailsPresenter.isPhoneScreenShowing()) {
                mDeviceDetailsPresenter.registerForTuneKnobEvents(registerTuneKnob);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Phone module not active");
                mLogUtility.warn(PhoneHmiLogIds
                        .DLF_DISPLAY_NO_PHONE_CONNECTED_PHONE_MODULE_NOT_ACTIVE);
            }
            if (deviceList != null && deviceList.size() == PhoneHmiConstants.DEFAULT_ZERO) {
                mLogUtility.info(PhoneHmiLogIds
                        .DEVICE_LIST_FRAGMENT_DISPLAY_NO_PPHONE_CONNECTED_DEVCE_LIST_SIZE_ZERO);
                mNoConnectedText.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .AddText.NO_CONNECTED_TEXT));
                mNoPairedText.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .AddText.NO_PAIRED_TEXT));
                mLinearLayoutDeviceList.setVisibility(View.INVISIBLE);
                mLinearLayoutNopairedScreen.setVisibility(View.VISIBLE);
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mLinearLayoutDnd.setEnabled(false);
                    mLinearLayoutDnd.setSelected(false);
                } else if (PhoneUtilities.isEightPointFour(mContext)) {
                    mDndImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.IC_DND_ALL_DISABLED_40));
                } else {
                    mDndImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.IC_DND_ALL_DISABLED_64));
                }
                mBtnDnd.setEnabled(false);
                mChkDnd.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.SELECTOR_DEVICE_DND_CHECKBOX_DISABED));
                mChkDnd.setSoundEffectsEnabled(false);
                mChkDnd.setClickable(false);
                //CACDF-168960:Touch tone was played on greyed out button
                mChkDndLayout.setSoundEffectsEnabled(false);
                mLinearLayoutDnd.setSoundEffectsEnabled(false);
            } else {
                mLogUtility.info(PhoneHmiLogIds
                        .DEVICE_LIST_FRAGMENT_DISPLAY_NO_PPHONE_CONNECTED_DEVCE_LIST_SIZE_NON_ZERO);
                mLinearLayoutNopairedScreen.setVisibility(View.INVISIBLE);
                mLinearLayoutDeviceList.setVisibility(View.VISIBLE);
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mLinearLayoutDnd.setEnabled(true);
                } else {
                    mChkActive.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.SELECTOR_DEVICE_DND_CHECKBOX));
                    if (PhoneUtilities.isEightPointFour(mContext)) {
                        mDndImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.IC_DND_ALL_40));
                    } else {
                        mDndImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.IC_DND_ALL_64));
                    }
                    mChkActive.setSoundEffectsEnabled(true);
                    mChkActive.setClickable(true);
                }
                mBtnDnd.setEnabled(true);
                mChkDnd.setButtonDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.SELECTOR_DEVICE_DND_CHECKBOX));
                mChkDnd.setSoundEffectsEnabled(true);
                mChkDnd.setClickable(true);
                //CACDF-168960:Touch tone was played on greyed out button
                mChkDndLayout.setSoundEffectsEnabled(true);
                mLinearLayoutDnd.setSoundEffectsEnabled(true);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsPresenter== "
                    + mDeviceDetailsPresenter);
            mLogUtility.warn(PhoneHmiLogIds
                    .DEVICE_LIST_FRAGMENT_DISPLAY_NO_PHONE_CONNECTED_DEVICE_DETAILS_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DeviceListFragment onAttach:Invalid context");
        }
    }


    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        mLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_ON_ROOT_VIEW_UPDATE_ENTRY);
        if (mDeviceListAdapter != null) {
            mDeviceListAdapter.notifyDataSetChanged();
        }
        if (mContext != null) {
            //As per CACDF-54724 , language change issue fix is only for 8.4 and 10.1"L variant
            setTextValues();
        }
    }

    /**
     * @brief Function to set text for all the textviews and buttons in 8.4 and 10.1"L variant
     */
    private void setTextValues() {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (mBtnAddDevice != null) {
                mBtnAddDevice.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.AddDeviceScreen.ADD_DEVICE_BTN_TEXT));
            }
            if (mBtnDnd != null) {
                mBtnDnd.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.AddDeviceScreen.DND_DEVICE_BTN_TEXT));
            }
            if (mNoConnectedText != null) {
                mNoConnectedText.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.AddText.NO_CONNECTED_TEXT));
            }
            if (mNoPairedText != null) {
                mNoPairedText.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.AddText.NO_PAIRED_TEXT));
            }
            if (mBtnActive != null) {
                mBtnActive.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TWO_ACTIVE_PHONE));
            }
            if (mTextViewDeviceManager != null) {
                mTextViewDeviceManager.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify btDevice capabilities change
     * @param deviceId : deviceId
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        TraceLog.entryLog();
        updateDeviceList(mDeviceDetailsPresenter.getDevicesList());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onBtDeviceCapabilitiesChanged");
        mLogUtility.info(PhoneHmiLogIds.DLF_ONBT_DEVICE_CAPABILITIES_CHANGED);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param status : status where the popup event need to be handled.
     */
    @Override
    public void onProjectionPopupOkEventTriggered(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onProjectionPopupOkEventTriggered "
                + status);
        mLogUtility.info(PhoneHmiLogIds
                .DEVICE_LIST_FRAGMENT_PROJECTION_OK_EVENT_STATUS, status);
        switch (status) {
            case PhoneHmiConstants.ProjectionSwitchStatus.DEVICE_DISCOVERY:
                //FRRM-19225 : if 2.4GHZ CP active and user performs pairing,stop active CP
                //when ok button pressed on switch popup
                if (mProjectionDetailsPresenter.isWirelessCpWifeModeSupportedDeviceActive()) {
                    ProjectionDetailsPresenter.getInstance().stopActiveProjection();
                }
                mDeviceDetailsPresenter.startDiscoveryMode();
                mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                        .ProjectionSwitchStatus.DEFAULT_STATUS);
                break;

            case PhoneHmiConstants.ProjectionSwitchStatus.DEVICE_NAME_CLICK:
                ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
                handleDeviceNameClick(listData);
                mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                        .ProjectionSwitchStatus.DEFAULT_STATUS);
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "onProjectionPopupOkEventTriggered for invalid event");
                mLogUtility.info(PhoneHmiLogIds
                        .DEVICE_LIST_FRAGMENT_PROJECTION_OK_EVENT_INVALID_CASE);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies rejection in popup to listeners
     * @param status : Info about next action
     */
    public void onProjectionPopupNoEventTriggered(int status){
        // Do nothing
    }

    /**
     * @brief Notifies fast scroll start dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStart() {
        // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
        // happen  rather than tune knob
        invalidateScrollHighlight();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);

    }

    /**
     * @brief Notifies fast scroll end dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStop() {
        // Do nothing
    }

    /**
     * @brief This is an Interface class used to set device list display status.
     */
    public interface IDeviceListViewListener {

        /**
         * @brief Method to set device list display status.
         * @param status : device list display status.
         */
        void onDisplayDeviceList(boolean status);
    }

    /**
     * @brief Method invoked during scroll bar initialization
     */
    public void initializeScrollBar() {
        TraceLog.entryLog();
        if (mContext != null && mDeviceListRecyclerView != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Adding global Listerners to recycle view for 8.4");
                initializeScrollBarDisplacement();
            } else if (mListPageScrollerFragment != null && mDeviceListAdapter != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view");
                mListPageScrollerFragment.initialize(mDeviceListRecyclerView.getHeight());
                mDeviceListRecyclerView.calculatePageCount(mDeviceListAdapter);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                        "DeviceListFragment initializeScrollBar ListPageScrollerFragment is null");
            }
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    && !PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollVisibility();
            } else {
                setScrollVisibilityEightPointFourOrTenPointOne();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during scroll bar initialization to initialize displacement
     */
    public void initializeScrollBarDisplacement() {
        TraceLog.entryLog();
        int initialPosition = mDeviceListRecyclerView.computeVerticalScrollOffset();
        if (mContext.getResources() != null && mScrollBarFragment != null) {
            initializeScrollBarHeight(initialPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during scroll bar initialization to initialize displacement
     * @param initialPosition : Initial position of scrollbar
     */
    public void initializeScrollBarHeight(int initialPosition) {
        TraceLog.entryLog();
        int itemHeight = (int) mContext.getResources().getDimension(R.dimen.devicelist_item_height);
        if (mDisplacement > PhoneHmiConstants.CONSTANT_ZERO) {
            mScrollBarFragment.initialize(itemHeight, mDisplacement, mDeviceListRecyclerView);
        } else {
            mScrollBarFragment.initialize(itemHeight, initialPosition, mDeviceListRecyclerView);
            mDisplacement = initialPosition;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        // Check to ensure no pairing or drive distraction pop is displayed.
        if (!mDeviceDetailsPresenter.getPairingDialogShowStatus()) {
            backButtonClicked();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Back button click blocked as pairing popup is shown");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_LIST_FRAGMENT_BACK_PRESS_PAIRING_POPUP_SHOWN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check scroll is enabled in device list based on variant.
     */
    private void checkScrollEnabledInDeviceList() {
        TraceLog.entryLog();
        if (isShowing() && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            //CACDF-144097: setIsShowing() makes true, only either it's 8.4" or 10.1" variant or
            //It's 7" or 10.25" variant and currently viewing tab as 'Devices'.
            if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                    != PhoneHmiConstants.TAB_ID_DEVICE) {
                setIsShowing(false);
                int lastViewedTab = PhoneFragmentPresenter.getInstance().getLastViewedTab();
                mLogUtility.info(PhoneHmiLogIds.DLF_SET_IS_SHOWING_NOT_DEVICE_TAB, lastViewedTab);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not device tab: " + lastViewedTab);
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }
}