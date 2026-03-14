/**
 * @file DndSettingsListFragment.java
 * @brief Fragment class used to show DND setting list for a particular device, SID:DND_Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DndSettingsListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief class used to show DND setting list for a particular device.
 */
public class DndSettingsListFragment extends DialogFragment implements View.OnClickListener,
        IDeviceDetailsView, IDndListItemClickListener, IDeviceSettingsView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IBackPressView, IDriverDistractionView,
        IHardControlsView, IBasePager, PhoneKeyboardDialogFragment.IOnDismissListener,
        IRefreshDndSettingsDialogListener, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        CallBackgroundGrayOut.BackgroundChangeListener {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;
    /**
     * Instance of IDriverDistractionPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;
    /**
     * Instance of DndSettingsListAdapter.
     */
    private DndSettingsListAdapter mDndSettingsListAdapter;
    /**
     * Instance of DndCustomMessageFragment
     */
    private DndCustomMessageFragment mDndCustomMessageFragment;
    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;
    /**
     * variable used for showing device name
     */
    private TextView mTxtDeviceName;
    /**
     * Member for the Recycler view to implement device list
     */
    private FastScrollRecyclerView mDndListRecyclerView;
    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacementDnd = PhoneHmiConstants.START_POSITION;

    /**
     * Variable to store adapter item count.
     */
    private int mListCount;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to check the back button click.
     */
    private boolean mBackButtonClick = false;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Variable to calculate the displacement of the scroll bar
     */
    private int mDisplacement = 0;

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * variable used for showing grayout
     */
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * Instance of deviceData
     */
    private DeviceData mDeviceData;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of IRefreshDeviceSettingsDialogListener
     */
    private IRefreshDeviceSettingsDialogListener mRefreshDeviceSettingsDialogListener;

    /**
     * instance of ISettingDialogClose
     */
    private ISettingDialogCloseListener mSettingDialogCloseListener;

    /**
     * instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of ScrollBar Fragment
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Instance of boolean to check back button registered on disiss of custom msg
     */
    private boolean mIsRegisterBackButtonOnCustomMsgDismiss = false;

    /**
     * Instance of BaseActivityContext
     */
    private Context mBaseActivityContext;

    /**
     * @brief Constructor used to set DndSettingsListFragment values.
     */
    public DndSettingsListFragment() {
        TraceLog.entryLog();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DndSettingsListFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief an overridden function for fragment lifecycle OnStop .
     */
    public void onStop() {
        super.onStop();
        if (!mBackButtonClick) {
            if (getTargetFragment() != null && getActivity() != null) {
                getTargetFragment().onActivityResult(getTargetRequestCode(),
                        PhoneHmiConstants.LOAD_SETTINGS_SCREEN, getActivity().getIntent());
                dismiss();
            }
        }
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                             onSaveInstanceState
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        if (getContext() != null) {
            mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext()
                    .getApplicationContext());
            if (mDeviceSettingsPresenter != null) {
                ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
                if (listData != null) {
                    mDeviceData = listData.getDeviceData();
                    updateDndCustomText();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate
     *                             any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        //CACDF-69172 : fix for dnd shrink issue while keyboard displaying in custom auto reply message
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams
                    .SOFT_INPUT_ADJUST_NOTHING);
        }
        View view = inflater
                .inflate(R.layout.fragment_dnd_settings_list, container, false);
        mContext = view.getContext();
        setActiveStatus(true);
        mTxtDeviceName = view.findViewById(R.id.text_view_header);
        RelativeLayout relativeLayoutBack = view.findViewById(R.id.relative_layout_back);
        mIncomingCallBackgroundGrayout = view.findViewById(R.id.frame_layout_incoming_call_grayout);
        relativeLayoutBack.setOnClickListener(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mDndListRecyclerView = view.findViewById(R.id.recycler_view_dnd_setting_list);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mDndListRecyclerView.setLayoutManager(mLinearLayoutManager);
        BounceViewHelper.addRecyclerView(mDndListRecyclerView);

        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
        mDeviceSettingsPresenter.addView(this);
        if (mDeviceData != null) {
            mDndSettingsListAdapter = new DndSettingsListAdapter(mDeviceData, this,
                    mDeviceSettingsPresenter.getPerDeviceDndSettingsList());
            mDndListRecyclerView.setAdapter(mDndSettingsListAdapter);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OCV_DVC_DATA_NULL);
        }
        mListCount = mDndSettingsListAdapter.getItemCount();
        FragmentManager fragmentManager = getChildFragmentManager();
        if (mContext != null && fragmentManager != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                RelativeLayout relativeLayoutClose = view.findViewById(R.id.relative_layout_close);
                relativeLayoutClose.setOnClickListener(this);
            }
            setScrollBarFrameBasedOnVariant(fragmentManager);
        }
        mDndListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDndListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mDndListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                if (mContext != null && mDndListRecyclerView != null && mDndSettingsListAdapter != null) {
                    setScrollDisplacementUpdate(verticalPosition);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_FOUND_RECYCLER_VIEW_NULL,
                            "DndSettingsListFragment onScrolled adapter/recylerview is null");
                }
                if (mLinearLayoutManager != null) {
                    if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                    } else {
                        mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    }
                }
                mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_FRAGMENT_ON_SCROLLED_POSITION,
                            mScrolledPosition, "DndSettingsListFragment onScrolled mScrolledPosition");
            }
        });
        setIsShowing(true);
        updateDeviceName();
        setJudgementStateforDndAdapter();
        CallBackgroundGrayOut.getInstance().registerListener(this);
        mDeviceDetailsPresenter.setDndDialogPopupStatus(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method invoked to set frame layout of scrollbar based on variants
     * @param fragmentManager : contains child fragmentManager
     */
    private void setScrollBarFrameBasedOnVariant(FragmentManager fragmentManager) {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 8.4");
            mScrollBarFragment = new ScrollBarFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_dnd_settings_scroll_container,
                            mScrollBarFragment).commit();
            mScrollBarFragment.addScrollFragmentInteractionListener(this);
            mDndListRecyclerView.setFastScrollEnabled(false);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout");
            mListPageScrollerFragment = new ListPageScrollerFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_dnd_settings_scroll_container,
                            mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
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
            mDisplacement = mScrollBarFragment.onScrollComplete(mDndListRecyclerView);
            mScrollBarFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDndListRecyclerView
                            .getLayoutManager(), mDndSettingsListAdapter.getItemCount());
        } else if (mListPageScrollerFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view");
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDndListRecyclerView
                            .getLayoutManager(), mDndSettingsListAdapter.getItemCount());
            mDisplacement += verticalPosition;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "DndSettingsListFragment ListPageScrollerFragment is null");
            sLogUtility.warn(PhoneHmiLogIds
                            .PHONE_DND_SETTINGS_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                    "DndSettingsListFragment setScrollDisplacementUpdate ListPageScrollerFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment start.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null &&  getActivity() != null && getActivity().getWindow() != null
                && mContext != null && getDialog() != null && getDialog().getWindow() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDialog() is not null");
            sLogUtility.info(PhoneHmiLogIds.DNDSF_ON_START_GET_DIALOG_IS_NOT_NULL);
            Window window = getActivity().getWindow();
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = window.getDecorView().getHeight();
            if (PhoneUtilities.isEightPointFour(mContext)) {
                height = (int) (height * PhoneHmiConstants.CONST_EIGHT_POINT_FOUR_HEIGHT);
            } else if (PhoneUtilities.isTenPointOneLVariant(mContext)) {
                height = (int) (height * PhoneHmiConstants.CONST_TEN_POINT_ONE_L_HEIGHT);
            } else if (PhoneUtilities.getScreenSize(mContext)
                    == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                height = (int) (height * PhoneHmiConstants.CONST_SEVEN_INCH_HEIGHT);
            } else if ((PhoneUtilities.getScreenSize(mContext)
                    == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
                height = (int) (height * PhoneHmiConstants.CONST_TEN_PONT_ONE_TWO_FIVE_HEIGHT);
            } else if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                height = (int) (height * PhoneHmiConstants.CONST_TEN_PONT_ONE_P_HEIGHT);
            } else {
                height = ViewGroup.LayoutParams.MATCH_PARENT;
            }
            dialog.getWindow().setLayout(width, height);
            WindowManager.LayoutParams p = getDialog().getWindow().getAttributes();
            p.x = R.integer.device_settings_dialog_fragment_xpos;
            p.y = R.integer.device_settings_dialog_fragment_ypos;
            getDialog().getWindow().setAttributes(p);
            setCancelable(false);
        } else {
            TraceLog.log(Log.ERROR, PhoneHmiConstants.TAG, "getDialog() is null");
            sLogUtility.info(PhoneHmiLogIds.DNDSF_ON_START_GET_DIALOG_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden method is invoked when new contact info dialog is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        return dialog;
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
        if (mBaseActivityContext != null) {
            ((BaseActivity) mBaseActivityContext).removeRootUpdater(this);
        }
        mDeviceSettingsPresenter.removeView(this);
        CallBackgroundGrayOut.getInstance().unRegisterListener(this);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        setIsShowing(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mDeviceSettingsPresenter.setIsCustomMessageScreenActive(false);
        if (mDndCustomMessageFragment != null) {
            mDndCustomMessageFragment.dismiss();
        } else {
            // Do Nothing
        }
        mDeviceDetailsPresenter.setDndDialogPopupStatus(null);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden method to display the dialog, adding the fragment to the given
     *        FragmentManager.
     * @param manager : FragmentManager this fragment will be added to.
     * @param tag : The tag for this fragment
     */
    @Override
    public void show(FragmentManager manager, String tag) {
        TraceLog.entryLog();
        try {
            mBackButtonClick = false;
            FragmentTransaction fragmentTransaction = manager.beginTransaction();
            fragmentTransaction.add(this, tag);
            fragmentTransaction.commitAllowingStateLoss();
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("show:IllegalStateException", exception);
            mLogUtility.error(PhoneHmiLogIds.PH_DND_SETTING_SHOW_DIALOG_EXCEPTION, exception.getMessage(),
                    " " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        setIsShowing(true);
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        setIsShowing(false);
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getActiveStatus() {
        return mIsActive;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    private void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
    }

    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        // sub back button event
        handleBackHkSubscription(true);
        refreshDndSettingsDialog();
        mDndListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDndListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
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
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mLogUtility.info(PhoneHmiLogIds.DND_SETTING_LIST_FRAGMENT_VALID_CONTEXT);
            mBaseActivityContext = context;
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            mLogUtility.info(PhoneHmiLogIds.DND_SETTING_LIST_FRAGMENT_INVALID_CONTEXT);
        }
    }


    /**
     * @brief Method to handle configuration change
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        updateDndCustomText();
        if (mRefreshDeviceSettingsDialogListener != null) {
            mRefreshDeviceSettingsDialogListener.refreshDeviceSettingsDialog();
            mRefreshDeviceSettingsDialogListener.setDeviceSettingsDisplayStatus(true);
        } else {
            mLogUtility.info(PhoneHmiLogIds.DND_SETTING_LIST_FRAGMENT_ON_VIEW_UPDATE,
                    "DndSettingsListFragment " + " mRefreshDeviceSettingsDialogListener is null",
                    " mRefreshDeviceSettingsDialogListener is null");
        }
        try {
            dismiss();
        } catch (IllegalStateException e) {
            sLogUtility.warn(PhoneHmiLogIds.DND_SETTING_LIST_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION, e.getMessage());
        }
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndPopupStatus(false);
        }

    }

    /**
     * @brief Method used to update dnd text content based on language change.
     */
    // Fix for CACDF-30054
    private void updateDndCustomText() {
        TraceLog.entryLog();
        if (mDeviceData != null && isAdded()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, mDeviceData
                    .getDeviceId());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, mDeviceData.getCustomAutoReplyMessage());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getAutoReplyMsgOption" + mDeviceData.getAutoReplyMsgOption());
            mLogUtility.info(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_FRAGMENT_CUSTOM_MESSAGE,
                    mScrolledPosition, mDeviceData.getCustomAutoReplyMessage());
            // Fix for CACDF-30054 - Custom message need to be changed basis on
            // the language if user doesn't edited custom message.

            // This if case is to check default option is selected in auto reply
            if (mDeviceData.getAutoReplyMsgOption() == DeviceData
                    .AUTO_REPLY_DEFAULT_MESSAGE) {
                String defaultMsg = PhoneUtilities
                        .getResourceString(getActivity(),
                                PhoneStringConstants.DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE);
                mDeviceData.setDefaultAutoReplyMessage(defaultMsg);
                mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
            }
            // Fix for CACDF-30054 - Custom message need to be changed basis on
            // the language if user doesn't edited custom message.

            // This if case is to check whether user has edited the custom message
            if (mDeviceData.getCustomAutoReplyMessage()
                    .equalsIgnoreCase(PhoneHmiConstants.CUSTOM_AUTO_DND_MSG)) {
                String defaultMsg = PhoneUtilities
                        .getResourceString(getActivity(),
                                PhoneStringConstants.DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE);
                mDeviceData.setDefaultAutoReplyMessage(defaultMsg);
                mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "defaultMsg " + defaultMsg);
            } else {
                mDeviceData.setCustomAutoReplyMessage(mDeviceData.getCustomAutoReplyMessage());
                mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mFragmentLog.logOnPause();
        //Us sub back button evnt
        handleBackHkSubscription(false);
        //CACDF-33371 : Scroll knob cursor highlight.
        mDndListRecyclerView.setScrollBarPageCountInitStatus(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mDndSettingsListAdapter.invalidateItemView();
        setIsShowing(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to close dnd settings dialogue
     */
    @Override
    public void closeDndSettingsDialog() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "closeDndSettingsDialog");
        sLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_DIALOG_DISMISS);
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndPopupStatus(false);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DSLF_CDSD_MDVC_SETTINGS_PRSNTR_NULL);
        }
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to dismiss the window
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        super.dismissAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled
     * @param position : Represents the position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mDndListRecyclerView != null && mContext != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollPositionEightPointFourVariant(position);
            } else {
                mDndListRecyclerView.stopScroll();
                mDndListRecyclerView.scrollBy(PhoneHmiConstants.START_POSITION, position);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DndListRecyclerView is null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_DND_SETTINGS_LIST_FRAGMENT_DND_LIST_RECYCLER_VIEW_NULL,
                    "DndSettingsListFragment onScrollDone DndListRecyclerView is null",
                    "DndSettingsListFragment onScrollDone DndListRecyclerView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled for 8.4,10."L and 10."P variant
     * @param position : position of scroll to be done
     */
    public void setScrollPositionEightPointFourVariant(int position) {
        TraceLog.entryLog();
        if (mLinearLayoutManager != null && mDndListRecyclerView.getAdapter() != null) {
            if ((mLinearLayoutManager.findLastVisibleItemPosition()
                    - mLinearLayoutManager.findFirstVisibleItemPosition())
                    == (mDndListRecyclerView.getAdapter().getItemCount()
                    - PhoneHmiConstants.CONSTANT_ONE)) {
                mDndListRecyclerView.smoothScrollToPosition(position);
            } else {
                mDndListRecyclerView.scrollToPosition(position);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Dnd settings list item click
     * @param view : Variable to hold the view object.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            int id = view.getId();
            if (id == R.id.relative_layout_back && mDeviceSettingsPresenter != null) {
                mBackButtonClick = true;
                onDndSettingsBackPress();
                mDeviceSettingsPresenter.setDndPopupStatus(false);
            } else if (id == R.id.relative_layout_close && mDeviceSettingsPresenter != null) {
                mBackButtonClick = true;
                mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
                if (mSettingDialogCloseListener != null) {
                    mSettingDialogCloseListener.closeSettingsDialog();
                }
                onDndSettingsBackPress();
                mDeviceSettingsPresenter.setDndPopupStatus(false);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button click");
                mLogUtility.warn(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON,
                        "DndSettingsListFragment onClick unhandled button click",
                        "DndSettingsListFragment onClick unhandled button click");

            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "view is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OC_VIEW_NULL);
        }
        TraceLog.exitLog();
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
        //do nothing.
    }


    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Method invoked when connection status of the device is changed.
     * @param deviceData : Data of a particular device.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();

        if (deviceData != null && mDndListRecyclerView != null) {
            boolean status = isDeviceIdSame(deviceData);
            if (status) {
                DndSettingsListAdapter dndListAdapter = (DndSettingsListAdapter)
                        mDndListRecyclerView.getAdapter();
                if (dndListAdapter != null) {
                    dndListAdapter.updateDndSettingsOnConnectionChange(deviceData);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                    mLogUtility.warn(PhoneHmiLogIds.DSLF_ODDSC_DND_SETTINGS_LIST_ADPTR_NULL);
                }
            } else {
                // Do Nothing
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData or mDndListRecyclerView "
                    + "is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_ODDSC_DVC_DATA_OR_MDND_LIST_RCLR_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        // Do Nothing
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        // To be implemented.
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
     * @brief Override method to notify multi phone suppport status
     * @param status : status of multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        // do nothing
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
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    @Override
    public void onDndStatusChange(String deviceId, boolean status) {
        TraceLog.entryLog();

        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndStatus(deviceId, status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_ODSC_MDVC_SETTINGS_PRSNTR_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    @Override
    public void onAutoReplyStatusChange(String deviceId, boolean status) {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setAutoReplyStatus(deviceId, status);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OARSC_MDVC_SETTINGS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    @Override
    public void onAutoReplyOptionChange(String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setAutoReplyOptionStatus(deviceId, autoReplyOption);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OAROC_MDVC_SETTINGS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    @Override
    public void onAutoReplyMsgOptionChange(String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            mLogUtility.info(PhoneHmiLogIds.DSLF_AUTO_REPLY_MSG_OPTION, autoReplyMsgOption);
            mDeviceSettingsPresenter.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OARMOC_MDVC_SETTINGS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function triggers when custom message item is selected in DND settings
     * @param listData : DND settings list item data.
     */
    @Override
    public void onCustomMsgClick(ListData listData) {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "active status :"
                            + mDeviceSettingsPresenter.getIsCustomMessageScreenActive());

            if (!mDeviceSettingsPresenter.getIsCustomMessageScreenActive()) {
                mDeviceSettingsPresenter.setIsCustomMessageScreenActive(true);
                mDndCustomMessageFragment = new DndCustomMessageFragment();
                mDndCustomMessageFragment.addRefreshSettingListener(this);
                mDndCustomMessageFragment.addDismissListener(this);
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                mDndCustomMessageFragment.show(fragmentTransaction, PhoneUtilities
                        .getResourceString(mContext, PhoneStringConstants
                                .DndCustomMessage.TAG_DND_CUSTOM_MESSAGE_FRAGMENT));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "custom message screen instance is available");
                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_ON_CUSTOM_MSG_CLICK_INSTANCE_AVAILABLE,
                        "custom message screen instance is available",
                        "custom message screen instance is available");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OCMC_DVC_SETTINGS_PRSNTR_NULL);
        }

        handleBackHkSubscription(false);
        mIsRegisterBackButtonOnCustomMsgDismiss = false;
        TraceLog.exitLog();
    }

    /**
     * @brief This function triggers when AutoReplyText is clicked in DND settings
     */
    @Override
    public void onAutoReplyTextClick() {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.showPopupForDndSetting(mContext, mDeviceData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OARTC_DVC_SETTINGS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function triggers when back button is pressed in DND settings
     */
    public void onDndSettingsBackPress() {
        TraceLog.entryLog();
        if (mRefreshDeviceSettingsDialogListener != null) {
            mRefreshDeviceSettingsDialogListener.refreshDeviceSettingsDialog();
            mRefreshDeviceSettingsDialogListener.setDeviceSettingsDisplayStatus(true);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DSLF_ODSBP_MRFRSH_DVC_SETTINGS_DIALOG_LSTNR_NULL);
        }
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param position : current position.
     */
    @Override
    public void onTouch(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        TraceLog.entryLog();
    }


    /**
     * @brief This function is used to check whether the previous and current deviceId is same
     *        or not.
     * @param deviceData : Data of a particular device.
     */
    private boolean isDeviceIdSame(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceSettingsPresenter != null) {
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            if (listData != null) {
                DeviceData previousDeviceData = listData.getDeviceData();
                if (previousDeviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "previousDeviceData.getDeviceID()"
                            + " : " + previousDeviceData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds
                                    .DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_PREVIOUS_DEVICEDATA_DEVICE_ID,
                            previousDeviceData.getDeviceId(),
                            "previousDeviceData.getDeviceID()"
                                    + " : " + previousDeviceData.getDeviceId());

                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDeviceID() : "
                            + deviceData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds
                                    .DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_DEVICEDATA_DEVICE_ID,
                            deviceData.getDeviceId(),
                            "deviceData.getDeviceID()"
                                    + " : " + deviceData.getDeviceId());

                    status = previousDeviceData.getDeviceId().equals(deviceData.getDeviceId());
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.DSLF_IDIS_LIST_DATA_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_STATUS,
                status, "status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief function used for set navigator
     *
     */
    private void updateDeviceName() {
        TraceLog.entryLog();
        ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
        String dndTitleName = "";
        if (listData != null) {
            DeviceData deviceData = listData.getDeviceData();
            if (deviceData != null) {
                String deviceName = PhoneUtilities.checkDeviceName(mContext,
                        mDeviceData.getDeviceName());
                mLogUtility.info(PhoneHmiLogIds.DND_SETTING_UPDATE_DEVICE_NAME, deviceName);
                dndTitleName = PhoneUtilities.getResourceString(mContext,
                        (PhoneStringConstants.DndSettingsScreen.DND_SETTINGS_TITLE));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLF_UDN_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_UDN_LIST_DATA_NULL);
        }
        mTxtDeviceName.setText(dndTitleName);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : Driver Distraction state. The value may be zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        DndSettingsListAdapter dndListAdapter = (DndSettingsListAdapter)
                mDndListRecyclerView.getAdapter();
        if (dndListAdapter != null) {
            dndListAdapter.updateDndSettingsOnDdStateChange(state);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_ODSCH_DND_SETTINGS_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isShowing:" + mIsShowing);
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_IS_SHOWING, mIsShowing,
                "isShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "setIsShowing:" + isShowing);
        mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_SET_IS_SHOWING, mIsShowing,
                "setIsShowing:" + mIsShowing);
        this.mIsShowing = isShowing;
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize :Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        List<ListData> settingsList = mDndSettingsListAdapter.getmDndSettingsList();
        if (settingsList != null && settingsList.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX) != null) {
            if (isShowing() && settingsList.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX).isItemEnabled()) {
                if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                    mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                    if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                        mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    } else {
                        mSelectedItemPosition = mScrolledPosition;
                    }
                }
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE, stepSize,
                        "onScrollLeft : " + stepSize);
                changeListItemPositionUp(stepSize);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListFragment not active");
                mLogUtility.info(PhoneHmiLogIds
                                .DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                        "DndSettingsListFragmnet not active", "DndSettingsListFragmnet not active");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OSL_SETTINGS_LIST_NULL);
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
        List<ListData> settingsList = mDndSettingsListAdapter.getmDndSettingsList();
        if (settingsList != null && settingsList.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX) != null) {
            if (isShowing() && settingsList.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX).isItemEnabled()) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollRight" + stepSize);
                mLogUtility.info(PhoneHmiLogIds.DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE, stepSize,
                        "onScrollRight : " + stepSize);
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
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListFragment not active");
                mLogUtility.warn(PhoneHmiLogIds
                                .DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                        "DndSettingsListFragmnet not active", "DndSettingsListFragmnet not active");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.DSLF_OSR_SETTINGS_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        if (isShowing() && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
            if (mDndSettingsListAdapter != null) {
                mDndSettingsListAdapter.onDndSettingListClick(itemView, mSelectedItemPosition, true);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsListAdapter is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLF_OBE_MDND_SETTINGS_LIST_ADPTR_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DndSettingsListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void onDismiss() {
        TraceLog.entryLog();
        if (!mIsRegisterBackButtonOnCustomMsgDismiss) {
            handleBackHkSubscription(true);
            mIsRegisterBackButtonOnCustomMsgDismiss = true;
        }
        mDndListRecyclerView.getLayoutManager()
                .scrollToPosition(PhoneHmiConstants.START_POSITION);

        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mDndSettingsListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = getActualPositionOnScrollLeft(mSelectedItemPosition);
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "current position" + mSelectedItemPosition);
            mDndListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDndListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mDndSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            mLogUtility.warn(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_NOT_UPDATED,
                    "changeListItemPositionUp list item selection not updated",
                    "changeListItemPositionUp list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mDndSettingsListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                mSelectedItemPosition = getActualPositionOnScrollRight(mSelectedItemPosition);
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;

            mDndListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDndListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mDndSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "current position" + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            mLogUtility.warn(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_NOT_UPDATED,
                    "changeListItemPositionUp list item selection not updated",
                    "changeListItemPositionUp list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to validate and set list position.
     * @param position : current position.
     */
    private void validateAndSetListPosition(int position) {
        if (isAdded() && isVisible() && getUserVisibleHint()) {
            if (mSelectedItemPosition > mListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = mListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
            mLogUtility.info(PhoneHmiLogIds
                            .DND_SETTINGS_LIST_FRAGMENT_VALIDATE_AND_SET_LIST_POSITION_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition, "Position" + mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to get the driver distraction status .
     */
    private void setJudgementStateforDndAdapter() {
        int judgementState = mDriverDistractionPresenter.getDdState();
        DndSettingsListAdapter dndListAdapter = (DndSettingsListAdapter)
                mDndListRecyclerView.getAdapter();
        if (dndListAdapter != null) {
            dndListAdapter.setJudgementState(judgementState);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_SJSDA_DND_SETTINGS_LIST_ADPTR_NULL);
        }
    }

    /**
     * @brief This method is used to get the actual enabled position when scrolled right.
     * @param position : current position.
     * @return int : Return the actual position when scrolled right.
     */
    private int getActualPositionOnScrollRight(int position) {
        TraceLog.entryLog();
        int actualPosition;
        int nextScrollPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mDndSettingsListAdapter != null) {
            List<ListData> settingsList = mDndSettingsListAdapter.getmDndSettingsList();
            if (settingsList != null) {
                for (actualPosition = position; actualPosition < settingsList.size(); actualPosition++) {
                    ListData listData = settingsList.get(actualPosition);
                    /* if the list item is greyed out then cursor should jump over to next visible position.*/
                    if (listData != null && listData.isItemEnabled()) {
                        nextScrollPosition = actualPosition;
                        break;
                    }
                }
                if (nextScrollPosition == PhoneHmiConstants.INVALID_POSITION && !settingsList.isEmpty()
                        && settingsList.get(settingsList.size() - PhoneHmiConstants.DEFAULT_INDEX_ONE) != null
                        && settingsList.get(settingsList.size() - PhoneHmiConstants.DEFAULT_INDEX_ONE)
                        .isItemEnabled()) {
                    nextScrollPosition = settingsList.size() + PhoneHmiConstants.DEFAULT_INDEX_ONE;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "nextScrollPosition:" + nextScrollPosition);
                mLogUtility.info(PhoneHmiLogIds
                                .PHONE_DND_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT, nextScrollPosition,
                        "nextScrollPosition:" + nextScrollPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "settingsList is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLF_GAPOSR_SETTINGS_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_GAPOSR_MDND_SETTINGS_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
        return nextScrollPosition;
    }


    /**
     * @brief This method is used to get the actual enabled position when scrolled left.
     * @param position : current position.
     * @return int : Return the actual position when scrolled left.
     */
    private int getActualPositionOnScrollLeft(int position) {
        TraceLog.entryLog();
        int actualPosition;
        int nextScrollPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mDndSettingsListAdapter != null && position > PhoneHmiConstants.INVALID_POSITION) {
            List<ListData> settingsList = mDndSettingsListAdapter.getmDndSettingsList();
            if (settingsList != null) {
                for (actualPosition = position; actualPosition > PhoneHmiConstants.DEFAULT_DEVICE_INDEX;
                     actualPosition--) {
                    ListData listData = settingsList.get(actualPosition);
                    /* if the list item is greyed out then cursor should jump over to next visible position.*/
                    if (listData != null && listData.isItemEnabled()) {
                        nextScrollPosition = actualPosition;
                        break;
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "nextScrollPosition:" + nextScrollPosition);
                mLogUtility.info(PhoneHmiLogIds
                                .PHONE_DND_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT, nextScrollPosition,
                        "nextScrollPosition:" + nextScrollPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "settingsList is null");
                mLogUtility.warn(PhoneHmiLogIds.DSLF_GAPOSL_SETTINGS_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsListAdapter is null");
            mLogUtility.warn(PhoneHmiLogIds.DSLF_GAPOSL_MDND_SETTINGS_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
        return nextScrollPosition;
    }

    /**
     * @brief : Method to refresh DndSettingListFragment
     */
    @Override
    public void refreshDndSettingsDialog() {
        TraceLog.entryLog();
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to set the IRefreshDeviceSettingsDialogListener
     * @param refreshDeviceSettingsDialogListener : instance of IRefreshDeviceSettingsDialogListener
     */
    public void setRefreshListener(IRefreshDeviceSettingsDialogListener refreshDeviceSettingsDialogListener) {
        this.mRefreshDeviceSettingsDialogListener = refreshDeviceSettingsDialogListener;
    }

    /**
     * @brief : Method to set the ISettingDialogCloseListener
     * @param settingDialogCloseListener : instance of ISettingDialogCloseListener
     */
    public void setSettingsDialogCloseListener(ISettingDialogCloseListener settingDialogCloseListener) {
        this.mSettingDialogCloseListener = settingDialogCloseListener;
    }

    /**
     * @brief Method invoked during scroll bar initialization
     */
    public void initializeScrollBar() {
        if (mContext != null && mDndListRecyclerView != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view for 8.4");
                initializeScrollBarDisplacement();
            } else if (mDndSettingsListAdapter != null && mListPageScrollerFragment != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view");
                mListPageScrollerFragment.initialize(mDndListRecyclerView.getHeight());
                mDndListRecyclerView.calculatePageCount(mDndSettingsListAdapter);
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                                .PHONE_DND_SETTINGS_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                        "DndSettingsListFragment initializeScrollBar ListPageScrollerFragment is null");
            }
        }
    }


    /**
     * @brief Method invoked during scroll bar initialization to initialize displacement
     */
    public void initializeScrollBarDisplacement() {
        TraceLog.entryLog();
        int initialPosition = mDndListRecyclerView.computeVerticalScrollOffset();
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
        int itemHeight = (int) mContext.getResources().getDimension(R.dimen.dnd_settings_item_list_height);
        if (mDisplacement > PhoneHmiConstants.CONSTANT_ZERO) {
            mScrollBarFragment.initialize(itemHeight, mDisplacement, mDndListRecyclerView);
        } else {
            mScrollBarFragment.initialize(itemHeight, initialPosition, mDndListRecyclerView);
            mDisplacement = initialPosition;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DND setting fragment display bgnd");
        sLogUtility.info(PhoneHmiLogIds.DND_SETTING_DISPLAY_BG);
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mIncomingCallBackgroundGrayout != null) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.VISIBLE);
                    mIncomingCallBackgroundGrayout.setClickable(true);
                    mIncomingCallBackgroundGrayout.setBackgroundColor(Color.BLACK);
                    mIncomingCallBackgroundGrayout.setAlpha(disableAlpha);
                    mIncomingCallBackgroundGrayout.setFocusable(true);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mIncomingCallBackgroundGrayout null");
                    sLogUtility.warn(PhoneHmiLogIds.DND_INCOMING_BGND_NULL);
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to remove grayout screen in incoming call
     */
    @Override
    public void removeBackgroundGrayOut() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DND_SETTING_REMOVE_BG);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mIncomingCallBackgroundGrayout != null) {
                    mIncomingCallBackgroundGrayout.setVisibility(View.GONE);
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            mBackButtonClick = true;
            onDndSettingsBackPress();
            mDeviceSettingsPresenter.setDndPopupStatus(false);
        }
        TraceLog.exitLog();
    }
}
