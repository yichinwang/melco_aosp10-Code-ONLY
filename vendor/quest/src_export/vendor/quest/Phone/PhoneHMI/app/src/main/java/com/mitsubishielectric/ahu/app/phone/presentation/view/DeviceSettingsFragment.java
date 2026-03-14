/**
 * @file DeviceSettingsFragment.java
 * @brief Fragment class used to show device settings list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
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
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.DeviceSettingsIndices;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeleteDeviceHandler;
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceSettingsListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.OnFastScrollStateChangeListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief Class used to show device settings list
 */
public class DeviceSettingsFragment extends DialogFragment implements View.OnClickListener,
        IDeviceSettingsListItemClickListener, IDeviceSettingsView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IBackPressView, IBasePager, IHardControlsView,
        ISettingDialogCloseListener, IRefreshDeviceSettingsDialogListener, IDriverDistractionView,
        IRootUpdater, IProfileDetailsView, ScrollBarFragment.ScrollFragmentInteractionListener,
        DeviceSettingsListAdapter.DownloadStateChangeListener, CallBackgroundGrayOut.BackgroundChangeListener,
        OnFastScrollStateChangeListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = PhoneHmiConstants.DEFAULT_ZERO;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Instance of ListPageScrollerFragment
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsView
     */
    private IDeviceDetailsView mDeviceDetailsView;
    /**
     * instance of Context
     */
    private Context mContext;
    /**
     * variable used for showing device name
     */
    private TextView mTxtDeviceName;
    /**
     * Instance of DeviceData.
     */
    private DeviceData mDeviceData;
    /**
     * Used for storing the device id.
     */
    private String mDeviceId;
    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;
    /**
     * Member for the Recycler view to implement device list
     */
    private FastScrollRecyclerView mDeviceSettingsListRecyclerView;

    /**
     * Instance of DeviceSettingsListAdapter.
     */
    private DeviceSettingsListAdapter mDeviceSettingsListAdapter;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Variable to store adapter item count.
     */
    private int mListCount;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * variable to check DND settings active screen status.
     */

    private boolean mLoadDndSettings = false;
    /**
     * Variable check the back button click.
     */

    private boolean mClosingViaUserInteraction = false;

    /**
     * Instance of DeviceDetailsFragment
     */

    private DeviceDetailsFragment mDeviceDetailsFragment;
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
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of IDriverDistractionPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Fragment instance of DndSettingsListFragment
     */
    private DndSettingsListFragment mDndSettingsListFragment;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * variable used for showing grayout
     */
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * Instance of ScrollBar Fragment
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Instance of BaseActivityContext
     */
    private Context mBaseActivityContext;

    /**
     * @brief Constructor used to set instance of DeviceData.
     */
    public DeviceSettingsFragment() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneBookPresenter =  PhoneBookPresenter.getInstance();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DeviceSettingsFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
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
        TraceLog.entryLog();
        //CACDF-69172 : fix for dnd shrink issue while keyboard displaying in custom auto reply message
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams
                    .SOFT_INPUT_ADJUST_NOTHING);
        }
        View view = inflater
                .inflate(R.layout.fragment_device_settings_list, container, false);
        mContext = view.getContext();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        setActiveStatus(true);
        mFragmentLog.logOnCreateView();
        mTxtDeviceName = view.findViewById(R.id.text_view_device_name);
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
        ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
        mDeviceData = listData.getDeviceData();
        mDeviceSettingsPresenter.addView(this);
        mIncomingCallBackgroundGrayout = view.findViewById(R.id.frame_layout_incoming_call_grayout);
        mDeviceSettingsListRecyclerView = view.findViewById(R.id.recycler_view_device_settings_list);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mDeviceSettingsListRecyclerView.setLayoutManager(mLinearLayoutManager);
        BounceViewHelper.addRecyclerView(mDeviceSettingsListRecyclerView);
        mDeviceSettingsListRecyclerView.setAdapter(new DeviceSettingsListAdapter(
                mDeviceSettingsPresenter.getDeviceSettingsList(mDeviceData),
                this, getContext(), listData));
        mDeviceSettingsListRecyclerView.setStateChangeListener(this);
        RelativeLayout relativeLayoutBack = view.findViewById(R.id.relative_layout_back);
        mDeviceSettingsListAdapter = (DeviceSettingsListAdapter) mDeviceSettingsListRecyclerView
                .getAdapter();
        relativeLayoutBack.setOnClickListener(this);
        setIsShowing(true);
        updateDeviceName();
        mListCount = mDeviceSettingsListAdapter.getItemCount();
        //Scrollbar implementation
        FragmentManager fragmentManager = getChildFragmentManager();
        if (mContext != null && fragmentManager !=  null) {
            setScrollBarFrameBasedOnVariant(fragmentManager);
        }
        mDeviceSettingsListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceSettingsListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mDeviceSettingsListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                if (mContext != null && mDeviceSettingsListRecyclerView != null && mDeviceSettingsListAdapter != null) {
                    setScrollDisplacementUpdate(verticalPosition);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_FOUND_RECYCLER_VIEW_NULL,
                            "DeviceSettingsFragment onScrolled adapter/recylerview is null");
                }
                if (mLinearLayoutManager != null) {
                    if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                    } else {
                        mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    }
                }

                sLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SETTINGS_LIST_FRAGMENT_ON_SCROLLED_POSITION,
                        mScrolledPosition, "DeviceSettingsFragment onScrolled mScrolledPosition");
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
                // happen  rather than tune knob
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
                sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTING_TUNE_KNOB_POSITION_RESET_TO_INVALID);
            }
        });


        setJudgementStateForSettingsAdapter();
        mDeviceDetailsPresenter.setSettingDialogPopupStatus(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        CallBackgroundGrayOut.getInstance().registerListener(this);
        mPhoneBookPresenter.setDownloadStateListener(this);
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
                    .replace(R.id.frame_layout_device_settings_scroll_container,
                            mScrollBarFragment).commit();
            mDeviceSettingsListRecyclerView.setFastScrollEnabled(false);
            mScrollBarFragment.addScrollFragmentInteractionListener(this);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout");
            mListPageScrollerFragment = new ListPageScrollerFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_device_settings_scroll_container,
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
            mDisplacement = mScrollBarFragment.onScrollComplete(mDeviceSettingsListRecyclerView);
            mScrollBarFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDeviceSettingsListRecyclerView
                            .getLayoutManager(), mDeviceSettingsListAdapter.getItemCount());
        } else if (mListPageScrollerFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view");
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mDeviceSettingsListRecyclerView
                            .getLayoutManager(), mDeviceSettingsListAdapter.getItemCount());
            mDisplacement += verticalPosition;
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                            .PHONE_DEVICE_SETTINGS_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                    "DeviceSettingsFragment setScrollDisplacementUpdate ListPageScrollerFragment is null");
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
     * @brief Method to unload DND screen.
     */
    void unLoadDndScreen() {
        TraceLog.entryLog();
        mLoadDndSettings = false;
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setDndPopupStatus(false);
        }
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
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        if (mBaseActivityContext != null) {
            ((BaseActivity) mBaseActivityContext).removeRootUpdater(this);
        }
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        CallBackgroundGrayOut.getInstance().unRegisterListener(this);
        mPhoneBookPresenter.removeDownloadStateListener(this);
        setActiveStatus(false);
        mFragmentLog.logOnDestroyView();
        setFavoriteIndex();
        setIsShowing(false);
        mDeviceSettingsPresenter.removeView(this);
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.removeProfileDeviceView(this);
            mDeviceDetailsPresenter.setSettingDialogPopupStatus(null);
            mDeviceDetailsPresenter.setSettingsPopupStatus(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DSF_ON_DESTROYVIEW_DDP_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsPresenter null");
        }
        mDndSettingsListFragment = null;
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief an overridden function for fragment lifecycle OnStop .
     */
    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        mFragmentLog.logOnStop();
        if (!mClosingViaUserInteraction) {
            if (getTargetFragment() != null && getActivity() != null) {
                getTargetFragment().onActivityResult(getTargetRequestCode(),
                        PhoneHmiConstants.LOAD_SETTINGS_SCREEN, getActivity().getIntent());
                dismiss();
                if (mDeviceDetailsPresenter != null) {
                    mDeviceDetailsPresenter.setSettingsPopupStatus(false);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DSF_ON_STOP_DDP_NULL);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDetailsPresenter null");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Dispatch incoming result to the correct fragment.
     * @param requestCode : Holds the requested code
     * @param resultCode : Holds the result for the request
     * @param data : Holds the data value
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        TraceLog.entryLog();
        super.onActivityResult(requestCode, resultCode, data);
        switch (resultCode) {
            case PhoneHmiConstants.LOAD_SETTINGS_SCREEN:
                mLoadDndSettings = true;
                break;
            default:
                mLoadDndSettings = false;
                break;
        }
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
            mClosingViaUserInteraction = false;
            FragmentTransaction fragmentTransaction = manager.beginTransaction();
            fragmentTransaction.add(this, tag);
            fragmentTransaction.commitAllowingStateLoss();
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("IllegalStateException", exception);
            sLogUtility.error(PhoneHmiLogIds.PH_DSF_SHOW_DIALOG_EXCEPTION, exception.getMessage(),
                    " " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the driver distraction status .
     */
    private void setJudgementStateForSettingsAdapter() {
        int judgementState = mDriverDistractionPresenter.getDdState();
        if (mDeviceSettingsListAdapter != null) {
            mDeviceSettingsListAdapter.setJudgementState(judgementState);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_SJSFSA_SETTINGS_LIST_ADPTR_NULL);
        }
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mDeviceSettingsListRecyclerView.scrollToPosition(PhoneHmiConstants.START_POSITION);
        mFragmentLog.logOnPause();
        pauseDeviceSettingsDialog();
        TraceLog.exitLog();
    }

    /**
     * Method to pause DeviceSettingsScreen
     */
    private void pauseDeviceSettingsDialog() {
        TraceLog.entryLog();
        setIsShowing(false);
        //UnSub bak button event
        handleBackHkSubscription(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        //CACDF-33371 : Scroll knob cursor highlight
        mDeviceSettingsListRecyclerView.setScrollBarPageCountInitStatus(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mDeviceSettingsListAdapter != null) {
            mDeviceSettingsListAdapter.invalidateItemView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle back button click
     */
    private void performBackButtonAction() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            mDeviceDetailsPresenter.setDeviceListFragmentDisplayStatus(true);
            dismiss();
            mDeviceDetailsPresenter.setSettingsPopupStatus(false);
            mClosingViaUserInteraction = true;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_PBBA_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click events for back button.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            if (view.getId() == R.id.relative_layout_back) {
                performBackButtonAction();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_OC_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
        mDeviceData = listData.getDeviceData();
        setIsShowing(true);
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mDeviceSettingsListAdapter.refreshDeviceSettingsScreen(mDeviceData);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page Unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.exitLog();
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
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        //Sub back button event
        handleBackHkSubscription(true);
        mDeviceSettingsListRecyclerView.getLayoutManager()
                .scrollToPosition(PhoneHmiConstants.START_POSITION);
        /*Fix for CACDF-6634 Start*/
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/
        refreshDeviceSettingsDialog();
        mDeviceSettingsListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceSettingsListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the device details fragment instance.
     * @param instance : instance of IDeviceDetailsView
     */
    public void setDeviceDetailsFragmentInstance(IDeviceDetailsView instance) {
        TraceLog.entryLog();
        mDeviceDetailsView = instance;
        TraceLog.exitLog();
    }

    /**
     * @brief function used for set device name
     *
     */
    private void updateDeviceName() {
        TraceLog.entryLog();
        String settingsText =  PhoneHmiConstants.STRING_EMPTY;
        ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
        if (listData != null) {
            mDeviceData = listData.getDeviceData();
            if (mDeviceData != null) {
                String deviceName = PhoneUtilities.checkDeviceName(mContext,
                        mDeviceData.getDeviceName());
                sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_UPDATE_DEVICE_NAME, deviceName);
                settingsText = deviceName;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_UDN_DVC_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listData is null");
        }
        mTxtDeviceName.setText(settingsText);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view
     * @param view : The View for the fragment's UI.
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mDndSettingsListFragment == null) {
            mDndSettingsListFragment = new DndSettingsListFragment();
        }
        mDndSettingsListFragment.setSettingsDialogCloseListener(this);
    }

    /**
     * @brief This method is used for loading fragments based on device settings list item clicks.
     * @param listData : Instance of ListData.
     */
    @Override
    public void onDeviceSettingsItemClick(@NonNull ListData listData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        int deviceSettingsListId = listData.getListItemIndex();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceSettingsListId =>"
                + deviceSettingsListId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_CLICK_DEVICE_SETTING_LIST_ID,
                deviceSettingsListId, "deviceSettingsListId :" + deviceSettingsListId);
        mDeviceDetailsPresenter
                .setPreviousViewedScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
        switch (deviceSettingsListId) {
            case DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE:
                updateConnectDisconnectDeviceItem(listData);
                break;

            case DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE:
                PhoneMainActivity activity = PhoneMainActivity.getInstance();
                if (activity != null && activity.isPhoneScreenShowing()) {
                    bundle.clear();
                    bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                            .PhonePopupIds.DELETE_SELECTED_DEVICE_POPUP);

                    DeleteDeviceHandler deleteDeviceHandler
                            = new DeleteDeviceHandler(getContext(), this);
                    deleteDeviceHandler.showPopup(bundle);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Phone module is not active ");
                }
                break;

            case DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB:
                if (mDndSettingsListFragment != null && mDeviceSettingsPresenter != null
                        && !mDeviceSettingsPresenter.getDndPopupStatus()) {
                    mDeviceSettingsPresenter.setDndPopupStatus(true);
                    mDndSettingsListFragment.setRefreshListener(this);
                    mDndSettingsListFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style.settingsDialogFragment);
                    if (getFragmentManager() != null) {
                        mDndSettingsListFragment.setTargetFragment(this,
                                PhoneHmiConstants.LOAD_SETTINGS_SCREEN);
                        mDndSettingsListFragment.show(this.getFragmentManager(),
                                PhoneHmiConstants.DND_SETTING_FRAGMENT);
                    }

                    // To unregister the tuneKnob key and the dialog show set to false
                    pauseDeviceSettingsDialog();
                    mDeviceDetailsPresenter
                            .changeScreen(PhoneHmiConstants.SCREEN_ID_DND_PER_DEVICE_SETTINGS_LIST);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DSF_ODSIC_MDND_SETTINGS_LIST_FRGMNT_NULL);
                }
                break;

            case DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA:
                updateDownloadDataListItem(listData);
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceSettingsListId "
                        + "is invalid!");
                sLogUtility.warn(PhoneHmiLogIds
                                .DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_CLICK_INVALID_DEVICE_SETTING_LIST_ID,
                        "deviceSettingsListId is invalid!", "deviceSettingsListId is invalid!");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating the device settings status.
     * @param index : Represents index of the device settings list.
     * @param status : Represents the device setting status.
     */
    @Override
    public void onDeviceSettingsItemStatusChange(int index, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index , status: " + status + index);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_STATUS,
                status, "status :" + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_INDEX,
                index, "index :" + index);
        if (mDeviceSettingsPresenter != null) {
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            if (listData != null) {
                mDeviceData = listData.getDeviceData();
                if (mDeviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: " + mDeviceData
                            .toString());
                    String deviceId = mDeviceData.getDeviceId();
                    switch (index) {
                        case DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE:
                            mDeviceSettingsPresenter.changeChargeOnlyMode(deviceId, status, true);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled index");
                            sLogUtility.warn(PhoneHmiLogIds
                                     .DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_UNHANDLED_INDEX,
                                    "unhandled index", "unhandled index");
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device data is null");
                    sLogUtility.warn(PhoneHmiLogIds.DSF_ODSISC_DVC_DATA_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " listData is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_ODSISC_LIST_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mDeviceSettingsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_ODSISC_MDVC_SETTINGS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating the enable status of profiles.
     * @param index : Represents index of the device settings list.
     * @param profileType : Represents the profile type.
     * @param status : Represents the device setting status.
     */
    @Override
    public void onProfileItemStatusChange(int index, int profileType, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index : " + index + " status : " + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_PROFILE_ITEM_STATUS_CHANGE_STATUS,
                status, "status :" + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_PROFILE_ITEM_STATUS_CHANGE_INDEX,
                index, "index :" + index);
        if (mDeviceSettingsPresenter != null) {
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            if (listData != null) {
                mDeviceData = listData.getDeviceData();
                if (mDeviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData: "
                            + mDeviceData.toString());
                    String deviceId = mDeviceData.getDeviceId();
                    switch (index) {
                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE:
                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO:
                        case DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION:
                            mDeviceSettingsPresenter.changeProfileEnableStatus(deviceId,
                                    profileType, status, true);
                            break;

                        default:

                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device data is null");
                    sLogUtility.warn(PhoneHmiLogIds.DSF_OPISC_DVC_DATA_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " listData is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_OPISC_LIST_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mDeviceSettingsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_OPISC_MDVC_SETTINGS_PRSNTR_NULL);
        }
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
     * @brief Method used for changing the screen.
     * @param screenId : Screen id of Device List screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        //Do nothing
    }

    /**
     * @brief Function used to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //Do nothing
    }

    /**
     * @brief Method used for notifying device data status change from DeviceSettingsPresenter to
     *        DeviceSettingsView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData: " + deviceData.toString());
            String currentDeviceId = mDeviceData.getDeviceId();
            String receivedDeviceId = deviceData.getDeviceId();
            if (currentDeviceId != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentDeviceId=>" + currentDeviceId
                        + "__receivedDeviceId=>" + receivedDeviceId);
                sLogUtility.info(PhoneHmiLogIds
                                .DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_DATA_STATUS_CHANGED_CURRENT_DEVICE_ID,
                        currentDeviceId, "currentDeviceId=> " + currentDeviceId);
                sLogUtility.info(PhoneHmiLogIds
                                .DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_DATA_STATUS_CHANGED_RECEIVED_DEVICE_ID,
                        receivedDeviceId, "__receivedDeviceId=> " + receivedDeviceId);
                if (mDeviceSettingsListAdapter != null
                        && (currentDeviceId.equals(receivedDeviceId))) {
                    // Sometimes notifyDataSetChanged doesn't work properly. So that, we are using setAdapter.
                    // For storing the scroll position, we are using the onSaveInstanceState
                    ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
                    mDeviceSettingsListRecyclerView.setAdapter(new DeviceSettingsListAdapter(
                            mDeviceSettingsListAdapter.getmSettingsList(),
                            this, getContext(), listData));
                    //CACDF- 33371 : scroll cursor ring is fixed.
                    mDeviceSettingsListAdapter = (DeviceSettingsListAdapter) mDeviceSettingsListRecyclerView
                            .getAdapter();
                    //CACDF-147187 : retain scrolling position selection(highlight)
                    mDeviceSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
                    Parcelable mState = mLinearLayoutManager.onSaveInstanceState();
                    mLinearLayoutManager.onRestoreInstanceState(mState);
                    // mDeviceSettingsListAdapter.refreshDeviceSettingsScreen(deviceData);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
                    sLogUtility.warn(PhoneHmiLogIds.DSF_ODDSC_DVC_LIST_ADPTR_NULL);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method invoked when the list has been scrolled
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mDeviceSettingsListRecyclerView != null && mContext != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollPositionEightPointFourVariant(position);
            } else {
                mDeviceSettingsListRecyclerView.stopScroll();
                mDeviceSettingsListRecyclerView.scrollBy(PhoneHmiConstants.START_POSITION, position);
            }
            // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
            // happen  rather than tune knob
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTING_TUNE_KNOB_POSITION_RESET_TO_INVALID);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsListRecyclerView is null");
            sLogUtility.warn(PhoneHmiLogIds
                            .PHONE_DEVICE_SETTINGS_LIST_FRAGMENT_DEVICE_SETINGS_LIST_RECYCLER_VIEW_NULL,
                    "DeviceSettingsFragment onScrollDone DeviceSettingsListRecyclerView is null",
                    "DeviceSettingsFragment onScrollDone DeviceSettingsListRecyclerView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled for 8.4,10."L and 10."P variant
     * @param position : position of scroll to be done
     */
    public void setScrollPositionEightPointFourVariant(int position) {
        TraceLog.entryLog();
        if (mDeviceSettingsListRecyclerView != null && mLinearLayoutManager != null
                && mDeviceSettingsListAdapter != null) {
            mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager, mDeviceSettingsListAdapter.getItemCount());
            mDeviceSettingsListRecyclerView.stopScroll();
            mDeviceSettingsListRecyclerView.scrollToPosition(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the favorite index of selected device.
     */
    private void setFavoriteIndex() {
        TraceLog.entryLog();
        if (mDeviceSettingsListAdapter != null) {
            int currentChangedFavoriteIndex = mDeviceSettingsListAdapter.getFavoriteIndex();
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            if (listData != null) {
                if (currentChangedFavoriteIndex != listData.getDeviceFavorite()) {
                    DeviceData deviceData = listData.getDeviceData();
                    if (deviceData != null) {
                        mDeviceDetailsPresenter.setFavoriteDevice(currentChangedFavoriteIndex,
                                deviceData.getDeviceId());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                        sLogUtility.warn(PhoneHmiLogIds.DSF_SFI_DVC_DATA_NULL);
                    }

                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "listData is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_SFI_LIST_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_SFI_DVC_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating connect/disconnect device list item.
     * @param listData : Instance of ListData.
     */
    private void updateConnectDisconnectDeviceItem(@NonNull ListData listData) {
        TraceLog.entryLog();
        ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
        if (selectedListData != null) {
            mDeviceData = selectedListData.getDeviceData();
            if (mDeviceData != null) {
                mDeviceId = mDeviceData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId =>"
                        + mDeviceId + "__ListItemText :" + listData.getListItemName());
                sLogUtility.info(PhoneHmiLogIds
                                .DEVICE_SETTINGS_FRAGMENT_UPDATE_CONNECT_DISCONNECT_DEVICE_ITEM_DEVICE_ID,
                        mDeviceId, "DeviceId=> " + mDeviceId);
                sLogUtility.info(PhoneHmiLogIds
                                .DEVICE_SETTINGS_FRAGMENT_UPDATE_CONNECT_DISCONNECT_ITEM_LIST_ITEM_NAME,
                        listData.getListItemName(), "__ListItemText=> " + listData.getListItemName());
                if (listData.getListItemName() != null
                        && listData.getListItemName().equals(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceSettingsScreen.DEVICE_DISCONNECT_DEVICE))) {
                    /*CACAQ-3718 fix -  To confirm the Delete / Disconnect Confirmation popup
                    behavior in device settings list. */
                    if (mDeviceDetailsPresenter != null) {
                        mDeviceData = selectedListData.getDeviceData();
                        if (mDeviceData != null) {
                            mDeviceId = mDeviceData.getDeviceId();
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                                    "deviceData",
                                    "deviceData is null");
                        }
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + mDeviceId);
                        mDeviceSettingsPresenter.changeDeviceConnectionStatus(mDeviceId,
                                PhoneHmiConstants.DEVICE_DISCONNECT);
                        mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, false);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter is null : ");
                        sLogUtility.warn(PhoneHmiLogIds.DSF_UCDDI_DVC_SETTINGS_PRSNTR_NULL);
                    }
                } else {
                    //CACDF-121821:Fix for device data null issue in Switch Projection after enabling COM
                    mDeviceDetailsPresenter.setDeviceDataForSwitchProjection(mDeviceData);
                    if (mDeviceData.getChargeOnlyMode()) {
                        mDeviceSettingsPresenter.changeChargeOnlyMode(mDeviceId, false, true);
                    }
                    /*CACDF-35310 fix- To connect device after enabling COM while pressing
                      S/K 'Connect device' */
                    mDeviceDetailsPresenter.handleProfileConnectionOnClick(listData, mDeviceData,
                            PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_UCDDI_DVC_DATA_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DSF_UCDDI_SELECTED_LIST_DATA_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating connect/disconnect device list item.
     * @param listData : Instance of ListData
     * */
    private void updateDownloadDataListItem(ListData listData) {
        TraceLog.entryLog();
        ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
        mDeviceData = selectedListData.getDeviceData();
        if ((mDeviceData != null) && (listData != null)) {
            mDeviceId = mDeviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId =>"
                    + mDeviceId + "__ListItemText :" + listData.getListItemName());
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_UPDATE_DOWNLOAD_DATA_LIST_ITEM_DEVICE_ID,
                    mDeviceId, "DeviceId=> " + mDeviceId);
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_UPDATE_DOWNLOAD_DATA_LIST_ITEM_LIST_ITEM_NAME,
                    listData.getListItemName(), "__ListItemText=> " + listData.getListItemName());
            if (listData.getListItemName().equals(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants
                            .DeviceSettingsScreen.DEVICE_DOWNLOAD_DATA))) {
                mDeviceDetailsPresenter.showConfirmationPopup(mContext,
                        PhoneHmiConstants.SCREEN_ID_DOWNLOAD_DATA, mDeviceData);
            }
            if (listData.getListItemName().equals(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants
                            .DeviceSettingsScreen.DEVICE_DELETE_PHONE_DATA))) {
                mDeviceDetailsPresenter.showConfirmationPopup(mContext,
                        PhoneHmiConstants.SCREEN_ID_DELETE_PHONE_DATA, mDeviceData);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Data is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_UDDLI_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isShowing:" + mIsShowing);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_IS_SHOWING, mIsShowing,
                "isShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setIsShowing:" + isShowing);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_SET_IS_SHOWING, mIsShowing,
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
        if (isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE, stepSize,
                    "onScrollLeft:" + stepSize);

            changeListItemPositionUp(stepSize);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListFragment not active");
            sLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                    "onScrollLeft ContactListFragment not active",
                    "onScrollLeft ContactListFragment not active");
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
        if (isShowing()) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollRight" + stepSize);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE, stepSize,
                    "onScrollRight:" + stepSize);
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
            sLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE,
                    "onScrollRight ContactListFragment not active",
                    "onScrollRight ContactListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        if (isShowing() && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE
                && !DeleteDeviceHandler.isShowing() && !mDeviceSettingsPresenter.getDndPopupStatus()) {
            // CACDF-175171 : Fix for delete device popup flickering when browse enter
            // and delete device popup showing when browse enter in DND screen.
            View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSelectedItemPosition : " + mSelectedItemPosition);
            if (mDeviceSettingsListAdapter != null) {
                sLogUtility.info(PhoneHmiLogIds.DSF_OBE_SETTING_ITEM_CLICK);
                mDeviceSettingsListAdapter.onDeviceSettingClick(itemView, mSelectedItemPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsListAdapter is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_OBE_MDVC_SETTINGS_LIST_ADPTR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsFragment not active");
            sLogUtility.warn(PhoneHmiLogIds.DSF_OBE_DVC_SETTINGS_FRGMNT_NOT_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mDeviceSettingsListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = getActualPositionOnScrollLeft(mSelectedItemPosition);
                validateAndSetListPosition(mSelectedItemPosition);

            }
            mIsFirstTimeScrolled = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_CURRENT_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition,
                    "current position" + mSelectedItemPosition);

            mDeviceSettingsListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceSettingsListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mDeviceSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            sLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_LIST_ITEM_SELECTION_NOT_UPDATED,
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
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mDeviceSettingsListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                mSelectedItemPosition = getActualPositionOnScrollRight(mSelectedItemPosition);
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            mDeviceSettingsListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceSettingsListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mDeviceSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_CURRENT_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition,
                    "current position" + mSelectedItemPosition);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
            sLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_LIST_ITEM_SELECTION_NOT_UPDATED,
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
            if (mSelectedItemPosition > mListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = mListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
        }
    }

    /**
     * @brief This method is used to get the actual enabled position when scrolled right.
     * @param position : current position.
     * @return int : Return the actual position when scrolled right.
     */
    private int getActualPositionOnScrollRight(int position) {
        int actualPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mDeviceSettingsListAdapter != null) {
            List<ListData> settingsList = mDeviceSettingsListAdapter.getmSettingsList();
            if (settingsList != null) {
                for (actualPosition = position; actualPosition < settingsList.size(); actualPosition++) {
                    ListData listData = settingsList.get(actualPosition);
                    /* if the list item is greyed out then cursor should jump over to next visible position.*/
                    if (listData != null && listData.isItemEnabled()) {
                        break;
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actual position:" + actualPosition);
                sLogUtility.info(PhoneHmiLogIds
                                .PHONE_DEVICE_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT, actualPosition,
                        "actual position:" + actualPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "settingsList is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_GAPOSR_SETTINGS_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_GAPOSR_MDVC_SETTINGS_LIST_ADPTR_NULL);
        }
        return actualPosition;
    }


    /**
     * @brief This method is used to get the actual enabled position when scrolled left.
     * @param position : current position.
     * @return int : Return the actual position when scrolled left.
     */
    private int getActualPositionOnScrollLeft(int position) {
        int actualPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mDeviceSettingsListAdapter != null) {
            List<ListData> settingsList = mDeviceSettingsListAdapter.getmSettingsList();
            if (settingsList != null) {
                for (actualPosition = position; actualPosition > PhoneHmiConstants.DEFAULT_DEVICE_INDEX;
                     actualPosition--) {
                    ListData listData = settingsList.get(actualPosition);
                    /* if the list item is greyed out then cursor should jump over to next visible position.*/
                    if (listData != null && listData.isItemEnabled()) {
                        break;
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actual position:" + actualPosition);
                sLogUtility.info(PhoneHmiLogIds
                                .PHONE_DEVICE_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT, actualPosition,
                        "actual position:" + actualPosition);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "settingsList is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_GAPOSL_SETTINGS_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_GAPOSL_MDVC_SETTINGS_LIST_ADPTR_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
            sLogUtility.warn(PhoneHmiLogIds
                            .DEVICE_SETTINGS_FRAGMENT_VALIDATE_AND_LIST_POSITION_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition,
                    "Position" + mSelectedItemPosition);
        }
        return actualPosition;
    }

    /**
     * @brief Overridden function method gets called before/after onStop() is called
     * @param outState : Contains the data
     */
    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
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
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTING_LIST_FRAGMENT_VALID_CONTEXT);
            mBaseActivityContext = context;
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTING_LIST_FRAGMENT_INVALID_CONTEXT);
        }
    }


    /**
     * @brief Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            mDeviceDetailsPresenter.setDeviceListFragmentDisplayStatus(true);
            try {
                dismiss();
            } catch (IllegalStateException e) {
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SETTING_LIST_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION,
                        e.getMessage());
            }
            mDeviceDetailsPresenter.setSettingsPopupStatus(false);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_ORVU_OC_MDVC_DTLS_PRSNTR_NULL);
        }
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        Runnable runnable = new TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * Method to close DeviceSettingFragment
     */
    @Override
    public void closeSettingsDialog() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setSettingsPopupStatus(false);
            mClosingViaUserInteraction = true;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DSF_CSD_MDVC_DTLS_PRSNTR_NULL);
        }
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to refresh DeviceSettingListFragment
     */
    @Override
    public void refreshDeviceSettingsDialog() {
        TraceLog.entryLog();
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            //CACDF- 33371 : scroll cursor ring is fixed.
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            mIsFirstTimeScrolled = false;
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            /*CACDF-43514 : Device settings screen is not refreshed correctly with device
                    data after returning from DND settings screen */
            ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
            mDeviceData = selectedListData.getDeviceData();
            if (mDeviceSettingsListAdapter != null) {
                mDeviceSettingsListAdapter.invalidateItemView();
                mDeviceSettingsListAdapter.refreshDeviceSettingsScreen(mDeviceData);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not SEVEN_INCH  ");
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
        if (mLoadDndSettings) {
            mLoadDndSettings = false;
            mDeviceSettingsPresenter.setDndPopupStatus(true);
            mDndSettingsListFragment.setRefreshListener(this);
            mDndSettingsListFragment.setStyle(DialogFragment.STYLE_NO_TITLE,
                    R.style.settingsDialogFragment);
            if (getFragmentManager() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " getFragment is not null");
                mDndSettingsListFragment.setTargetFragment(this,
                        PhoneHmiConstants.LOAD_SETTINGS_SCREEN);
                mDndSettingsListFragment.show(this.getFragmentManager(),
                        PhoneHmiConstants.DND_SETTING_FRAGMENT);
            }
            // To unregister the tuneKnob key and the dialog show set to false
            pauseDeviceSettingsDialog();
            mDeviceDetailsPresenter
                    .changeScreen(PhoneHmiConstants.SCREEN_ID_DND_PER_DEVICE_SETTINGS_LIST);
        }
        Dialog dialog = getDialog();
        if (dialog != null &&  getActivity() != null && getActivity().getWindow() != null
                && mContext != null && getActivity().getWindow().getDecorView() != null
                && getDialog() != null &&  getDialog().getWindow() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDialog() is not null");
            sLogUtility.info(PhoneHmiLogIds.DSF_ON_START_GET_DIALOG_IS_NOT_NULL);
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
            sLogUtility.info(PhoneHmiLogIds.DSF_ON_START_GET_DIALOG_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to set the device settings display status.
     * @param status : device settings display status.
     */
    @Override
    public void setDeviceSettingsDisplayStatus(boolean status) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDeviceSettingsDisplayStatus" + status);
        handleBackHkSubscription(status);
        setIsShowing(status);
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : Driver Distraction state. The value may be zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        if (mDeviceSettingsListAdapter != null) {
            mDeviceSettingsListAdapter.updateSettingsDataOnDdStateChange(state);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.DSF_ODSC_SETTINGS_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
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
     * @brief This method will be invoked when Avrcp connection status change is received.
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId = [" + deviceId
                + "], status = [" + status + "], projectionType = [" + projectionType + "]");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData" + mDeviceData);
        DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
        if (mDeviceSettingsPresenter != null && mDeviceSettingsListRecyclerView != null
                && deviceData != null && mDeviceData != null && mDeviceData.getDeviceId() != null
                && mDeviceData.getDeviceId().equals(deviceId)) {
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            mDeviceSettingsListRecyclerView.setAdapter(new DeviceSettingsListAdapter(
                    mDeviceSettingsPresenter.getDeviceSettingsList(deviceData),
                    this, getContext(), listData));
            //CACDF- 33371 : scroll cursor ring is fixed.
            mDeviceSettingsListAdapter = (DeviceSettingsListAdapter) mDeviceSettingsListRecyclerView
                    .getAdapter();
            //CACDF-147187 : retain scrolling position selection(highlight)
            mDeviceSettingsListAdapter.updateSelectedListItem(mSelectedItemPosition);
            Parcelable scrollState = mLinearLayoutManager.onSaveInstanceState();
            mLinearLayoutManager.onRestoreInstanceState(scrollState);
            mDeviceData = deviceData;
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter or "
                    + "mDeviceSettingsListRecyclerView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * * @brief This method will be invoked when phonebook download status change is received.
     * @param deviceId      :  Paired device details.
     * @param downloadState : Phonebook download state.
     */
    @Override
    public void notifyDownLoadStateChanged(String deviceId, int downloadState) {
        if (mDeviceData != null && mDeviceData.getDeviceId() != null
                && mDeviceData.getDeviceId().equals(deviceId)) {
            mDeviceSettingsListAdapter.notifyDownLoadStateChanged();
        }
    }

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Setting Fragment display bgnd ");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_DISPLAY_BG);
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
                    sLogUtility.warn(PhoneHmiLogIds.DSF_INCOMING_BGND_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_REMOVE_BG);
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
     * @brief Notifies fast scroll start dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStart() {
        // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
        // happen  rather than tune knob
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTING_TUNE_KNOB_POSITION_RESET_TO_INVALID);
    }

    /**
     * @brief Notifies fast scroll end dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStop() {
        // Do nothing
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for DeviceSettingsFragment instance
         */
        private final WeakReference<DeviceSettingsFragment> mDeviceSettingsFragment;

        /**
         * @brief Constructor
         * @param deviceSettingsFragment : DeviceSettingsFragment instance
         */
        public OnResumeHandler(DeviceSettingsFragment deviceSettingsFragment) {
            mDeviceSettingsFragment = new WeakReference<>(deviceSettingsFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            DeviceSettingsFragment deviceSettingsFragmentInstance = mDeviceSettingsFragment.get();
            if (deviceSettingsFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "deviceSettingsFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.DSF_HM_DSF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            switch (type) {
                case ON_RESUME: {
                    deviceSettingsFragmentInstance.handleOnResume();
                }
                break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
                    break;
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Class implements the Runnable interface for resume handler.
     */
    private class TimerHandleOnResume implements Runnable {

        /**
         * @brief Over ride method to execute resume handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after resume handler timeout");
            sLogUtility.info(PhoneHmiLogIds.DSF_TRIGERD_AFTR_RESUM_HANDLR_TIMEOUT);
            Fragment dialogFragment = null;
            ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
            mDeviceData = listData.getDeviceData();
            if (getFragmentManager() != null) {
                dialogFragment = getFragmentManager().findFragmentByTag(PhoneHmiConstants.DEVICE_SETTING_FRAGMENT);
            }
            if (dialogFragment != null) {
                setIsShowing(true);

                mDeviceDetailsPresenter.setDeviceListFragmentDisplayStatus(false);
                mDeviceSettingsListRecyclerView.scrollToPosition(PhoneHmiConstants.START_POSITION);
            }
            mDeviceSettingsListAdapter.refreshDeviceSettingsScreen(mDeviceData);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method invoked during scroll bar initialization
     */
    public void initializeScrollBar() {
        if (mContext != null && mDeviceSettingsListRecyclerView != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Adding global Listerners to recycle view for 8.4");
                initializeScrollBarDisplacement();
            } else if (mDeviceSettingsListAdapter != null && mListPageScrollerFragment != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view");
                mListPageScrollerFragment.initialize(mDeviceSettingsListRecyclerView.getHeight());
                mDeviceSettingsListRecyclerView.calculatePageCount(mDeviceSettingsListAdapter);
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                                .PHONE_DEVICE_SETTINGS_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                        "DeviceSettingsFragment initializeScrollBar ListPageScrollerFragment is null");
            }
        }
    }

    /**
     * @brief Method invoked during scroll bar initialization to initialize displacement
     */
    public void initializeScrollBarDisplacement() {
        TraceLog.entryLog();
        int initialPosition = mDeviceSettingsListRecyclerView.computeVerticalScrollOffset();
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
        int itemHeight = (int) mContext.getResources()
                .getDimension(R.dimen.device_setting_item_list_height);
        if (mDisplacement > PhoneHmiConstants.CONSTANT_ZERO) {
            mScrollBarFragment.initialize(itemHeight, mDisplacement, mDeviceSettingsListRecyclerView);
        } else {
            mScrollBarFragment.initialize(itemHeight, initialPosition, mDeviceSettingsListRecyclerView);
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
        performBackButtonAction();
        TraceLog.exitLog();
    }
}
