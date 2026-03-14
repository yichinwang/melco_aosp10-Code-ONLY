/**
 * @file        DeviceInquiryFragment.java
 * @brief       Class used to display device enquiry fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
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
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceInquiryListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;



/**
 *@brief Class used to display device enquiry fragment.
 */
public class DeviceInquiryFragment extends DialogFragment implements IDeviceEnquiryListItemListener,
        View.OnClickListener, IDeviceDetailsView, IDriverDistractionView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener,
        CallBackgroundGrayOut.BackgroundChangeListener, IDialogDismissListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable used search button
     */
    private Button mBtnSearch;

    /**
     * Variable used cancel button
     */
    private Button mBtnCancel;

    /**
     * Variable used title
     */
    private TextView mTitleText;

    /**
     * Variable used second title
     */
    private TextView mSecondTitle;

    /**
     * Variable used third title
     */
    private TextView mThirdTitle;

    /**
     * Variable used for fourth title
     */
    private TextView mFourthTitle;

    /**
     * Instance for Linear Layout Searching Device
     */
    private LinearLayout mLinearLayoutSearchingDevice;

    /**
     * Instance for Linear Layout Found Device
     */
    private LinearLayout mLinearLayoutFoundDevice;

    /**
     * Instance for Linear Layout Progress Bar Gap
     */
    private LinearLayout mLinearLayoutProgressBarGap;

    /**
     * Instance for Linear Layout Top Gap
     */
    private LinearLayout mLinearLayoutTopGap;

    /**
     * variable used for showing grayout
     */
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of RecyclerView for list view.
     */
    private FastScrollRecyclerView mFoundDeviceRecyclerView;

    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * List to store all inquired devices.
     */
    private List<DeviceData> mFoundDeviceList = new ArrayList<>();

    /**
     * Instance of DeviceInquiryListAdapter.
     */
    private DeviceInquiryListAdapter mDeviceInquiryListAdapter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance to check found mode or not.
     */
    private boolean mFoundMode = false;

    /**
    * Instance to show list item selector.
    */
    private boolean mListItemSelector = false;

    /**
     * Instance of BaseActivityContext
     */
    private Context mBaseActivityContext;

    /**
     * @brief Constructor used to set DeviceInquiryFragment object.
     */
    public DeviceInquiryFragment() {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_CONSTRUCT_ENTRY);
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, DeviceInquiryFragment.class.getSimpleName());
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden method is invoked when new Device Inquiry fragment is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_CREATE_ENTRY);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mDeviceDetailsPresenter.addView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden method is invoked when new Device Inquiry dialog is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_CREATE_DIALOG_ENTRY);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        //handle menu bar or status bar visibility
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_CREATE_VIEW_ENTRY);
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_device_inquiry, container, false);
        mContext = view.getContext();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        initializeViews(view);
        mDeviceDetailsPresenter.startDeviceSearch(mContext);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        CallBackgroundGrayOut.getInstance().registerListener(this);
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState DeviceInquiry"
                + mDdJudgementState);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_CREATE_DD_STATE, mDdJudgementState);
        PhoneFragmentPresenter.getInstance().setDialogDismissListener(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief : Method to initialize views in device inquiry fragment
     * @param view : Instance of view
     */
    private void initializeViews(View view) {
        TraceLog.entryLog();
        //Initialising views
        mBtnCancel = view.findViewById(R.id.button_cancel);
        mBtnSearch = view.findViewById(R.id.button_search);
        mTitleText = view.findViewById(R.id.text_view_search_tab_title);
        mSecondTitle = view.findViewById(R.id.text_view_search_tab_second_title);
        mThirdTitle = view.findViewById(R.id.text_view_search_tab_third_title);
        mIncomingCallBackgroundGrayout = view.findViewById(R.id.frame_layout_incoming_call_grayout);
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            mFourthTitle = view.findViewById(R.id.text_view_search_tab_fourth_title);
            mLinearLayoutProgressBarGap = view.findViewById(R.id.progress_bar_gap);
            mLinearLayoutTopGap = view.findViewById(R.id.linear_layout_top_gap);
        }
        mFoundDeviceRecyclerView = view.findViewById(R.id.recycler_view_found_device_list);
        mLinearLayoutSearchingDevice = view.findViewById(R.id.linear_lay_middle_layout_searching);
        mLinearLayoutFoundDevice = view.findViewById(R.id.linear_lay_middle_layout_found);
        RelativeLayout relativeLayoutCloseBtn = view.findViewById(R.id.relative_layout_close_button);
        relativeLayoutCloseBtn.setOnClickListener(this);
        ImageView btnClose = view.findViewById(R.id.ic_close);
        btnClose.setOnClickListener(this);
        mBtnCancel.setOnClickListener(this);
        mBtnSearch.setOnClickListener(this);
        mDeviceInquiryListAdapter = new DeviceInquiryListAdapter(mContext,
                mFoundDeviceList, mListItemSelector, this);
        mFoundDeviceRecyclerView.setAdapter(mDeviceInquiryListAdapter);
        setDevicesFoundMode(false);
        FragmentManager fragmentManager = getChildFragmentManager();
        if (mContext != null && fragmentManager != null) {
            setScrollBarFrameBasedOnVariant(fragmentManager);
        }
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mFoundDeviceRecyclerView.setLayoutManager(mLinearLayoutManager);

        BounceViewHelper.addRecyclerView(mFoundDeviceRecyclerView);
        mFoundDeviceRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mFoundDeviceRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mFoundDeviceRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                if (mContext != null && mFoundDeviceRecyclerView != null && mDeviceInquiryListAdapter != null) {
                    setScrollDisplacementUpdate(verticalPosition);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_FOUND_RECYCLER_VIEW_NULL,
                            "DeviceInquiryFragment onScrolled adapter/recylerview is null");
                }
                if (mLinearLayoutManager != null) {
                    if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                    } else {
                        mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    }
                }
                sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition,
                        "Device Inquiry onScrolled mScrolledPosition");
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
            mDisplacement = mScrollBarFragment.onScrollComplete(mFoundDeviceRecyclerView);
            mScrollBarFragment.updateUpDownVisibility((LinearLayoutManager)
                    mFoundDeviceRecyclerView
                            .getLayoutManager(), mDeviceInquiryListAdapter.getItemCount());
        } else if (mListPageScrollerFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view");
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mFoundDeviceRecyclerView
                            .getLayoutManager(), mDeviceInquiryListAdapter.getItemCount());
            mDisplacement += verticalPosition;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                    "DeviceInquiryFragment setScrollDisplacementUpdate ListPageScrollerFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to set frame layout of scrollbar based on variants
     * @param fragmentManager : contains child fragmentManager
     */
    private void setScrollBarFrameBasedOnVariant(FragmentManager fragmentManager) {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            mFoundDeviceRecyclerView.setFastScrollEnabled(false);
            mFoundDeviceRecyclerView.setVerticalScrollBarEnabled(false);
            mScrollBarFragment = new ScrollBarFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_found_device_scroll_bar_container,
                            mScrollBarFragment).commit();
            mScrollBarFragment.addScrollFragmentInteractionListener(this);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            if (isAdded()) {
                fragmentManager.beginTransaction()
                        .replace(R.id.frame_layout_found_device_scroll_bar_container,
                                mListPageScrollerFragment).commitAllowingStateLoss();
                fragmentManager.executePendingTransactions();
                mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Fragment is not added");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to switch searching mode and found mode
     * @param devicesFoundMode : true if mode is found, else false
     */
    void setDevicesFoundMode(boolean devicesFoundMode) {
        TraceLog.entryLog();
        if (devicesFoundMode) {
            mFoundMode = true;
            mLinearLayoutSearchingDevice.setVisibility(View.GONE);
            mLinearLayoutFoundDevice.setVisibility(View.VISIBLE);
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                mFourthTitle.setVisibility(View.VISIBLE);
                mLinearLayoutProgressBarGap.setVisibility(View.VISIBLE);
                mLinearLayoutTopGap.setVisibility(View.VISIBLE);
                mFourthTitle.setText(PhoneUtilities.getResourceString(
                        mContext, PhoneStringConstants.SearchForDevices.TYPE_SELECT_DEVICE));
            }
            mTitleText.setText(PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SearchForDevices.TYPE_DEVICE_FOUND));
            mThirdTitle.setText(PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SearchForDevices.TYPE_SELECT_DEVICE));
            mBtnSearch.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.AddDeviceScreen.SEARCH_FOR_DEVICES));
            mBtnCancel.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.VrScreen.VR_CANCEL));
        } else {
            mFoundMode = false;
            mFoundDeviceList.clear();
            mListItemSelector = false;
            refreshRecyclerView();
            mLinearLayoutSearchingDevice.setVisibility(View.VISIBLE);
            mLinearLayoutFoundDevice.setVisibility(View.GONE);
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                mFourthTitle.setVisibility(View.GONE);
                mLinearLayoutProgressBarGap.setVisibility(View.GONE);
                mLinearLayoutTopGap.setVisibility(View.GONE);
            }
            mTitleText.setText(PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SearchForDevices.TYPE_SEARCH_FOR_DEVICE));
            mSecondTitle.setText(PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SearchForDevices.TYPE_PLEASE_WAIT));
            mThirdTitle.setText(PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SearchForDevices.TYPE_MAKE_SURE_VISIBLE));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_DESTROY_VIEW_ENTRY);
        TraceLog.entryLog();
        if (mBaseActivityContext != null) {
            ((BaseActivity) mBaseActivityContext).removeRootUpdater(this);
        }
        CallBackgroundGrayOut.getInstance().unRegisterListener(this);
        // CACDF-66659 : Removing listener so that DD popup not shown again.
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        mFragmentLog.logOnDestroyView();
        PhoneFragmentPresenter.getInstance().removeDialogDismissListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
    }

    /**
     * @brief This is an overridden function called on stop.
     */
    @Override
    public void onStop() {
        super.onStop();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_STOP_ENTRY);
        TraceLog.entryLog();
        mDeviceDetailsPresenter.setInquiryDialogStatus(false);
        mFragmentLog.logOnStop();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_DESTROY_ENTRY);
        TraceLog.entryLog();
        mDeviceDetailsPresenter.removeView(this);
        mFragmentLog.logOnDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when view in Device Inquiry screen is clicked.
     * @param viewItem : Instance of View object.
     */
    @Override
    public void onClick(View viewItem) {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_CLICK_ENTRY);
        TraceLog.entryLog();
        int i = viewItem.getId();
        if (i == R.id.button_cancel || i == R.id.ic_close || i == R.id.relative_layout_close_button) {
            dismiss();
            mDeviceDetailsPresenter.startDiscoveryMode();
            mDeviceDetailsPresenter.enableDiscoveryMode();
        } else if (i == R.id.button_search) {
            mListItemSelector = false;
            setDevicesFoundMode(false);
            mDeviceDetailsPresenter.startDeviceSearch(mContext);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid button click");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment resumes.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();

        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            if (getDialog() != null) {
                Window window = getDialog().getWindow();
                if (window != null) {
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_FOR_SEVEN_INCH);
                    WindowManager.LayoutParams layoutParams = window.getAttributes();
                    window.setAttributes(layoutParams);
                    setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                    window.setLayout(RelativeLayout.LayoutParams.MATCH_PARENT,
                            RelativeLayout.LayoutParams.MATCH_PARENT);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_WINDOW_IS_NULL);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL);
            }

        } else {
            if (getDialog() != null) {
                Window window = getDialog().getWindow();
                if (window != null) {
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_FOR_EIGHT_POINT_FOUR_INCH);
                    WindowManager.LayoutParams layoutParams = window.getAttributes();
                    window.setAttributes(layoutParams);
                    setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                    window.setLayout(RelativeLayout.LayoutParams.MATCH_PARENT,
                            RelativeLayout.LayoutParams.MATCH_PARENT);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_WINDOW_IS_NULL);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL);
            }
        }

        mFoundDeviceRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mFoundDeviceRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment start.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Dialog dialog = getDialog();
            if (dialog != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height;
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    height = ViewGroup.LayoutParams.MATCH_PARENT;
                } else {
                    height = ViewGroup.LayoutParams.WRAP_CONTENT;
                }
                dialog.getWindow().setLayout(width, height);
                sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE);
                WindowManager.LayoutParams p = getDialog().getWindow().getAttributes();
                p.x = mContext.getResources().getInteger(R.integer.device_inquiry_dialog_fragment_xpos);
                p.y = mContext.getResources().getInteger(R.integer.device_inquiry_dialog_fragment_ypos);
                getDialog().getWindow().setAttributes(p);
                setCancelable(false);
            } else {
                sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL);
            }
        }

        mDeviceDetailsPresenter.setInquiryDialogStatus(true);

        TraceLog.entryLog();
    }

    /**
     * @breif This is an overridden method called when the fragment pauses.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        dismiss();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onPause");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_PAUSE_ENTRY);
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_SCROLL_DONE_ENTRY);
        TraceLog.entryLog();
        if (mFoundDeviceRecyclerView != null && mContext != null) {
            mFoundDeviceRecyclerView.stopScroll();
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollPositionEightPointFourVariant(position);
            } else {
                mFoundDeviceRecyclerView.scrollBy(PhoneHmiConstants.START_POSITION, position);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "FoundDeviceRecyclerView is null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_FOUND_RECYCLER_VIEW_NULL,
                    "DeviceInquiryFragment onScrollDone FoundDeviceRecyclerView is null",
                    "DeviceInquiryFragment onScrollDone FoundDeviceRecyclerView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled for 8.4,10."L and 10."P variant
     * @param position : position of scroll to be done
     */
    public void setScrollPositionEightPointFourVariant(int position) {
        TraceLog.entryLog();
        if (mLinearLayoutManager != null && mFoundDeviceRecyclerView.getAdapter() != null) {
            if ((mLinearLayoutManager.findLastVisibleItemPosition()
                    - mLinearLayoutManager.findFirstVisibleItemPosition())
                    == (mFoundDeviceRecyclerView.getAdapter().getItemCount()
                    - PhoneHmiConstants.CONSTANT_ONE)) {
                mFoundDeviceRecyclerView.smoothScrollToPosition(position);
            } else {
                mFoundDeviceRecyclerView.scrollToPosition(position);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to create bond corresponding device.
     * @param deviceId : deviceId of the particular device
     */
    @Override
    public void onFoundDeviceItemClick(String deviceId) {
        // Create bond implementation
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "deviceId - " + deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "proceeding pairing. mFoundMode - "
                + mFoundMode);
        dismiss();
        mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_PROGRESS_PAGE);
        mDeviceDetailsPresenter.createBond(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param position : current position.
     */
    @Override
    public void onTouch(int position) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initialize the scroll bar
     */
    private void initializeScrollBar() {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_INITIALIZE_SCROLL_BAR_ENTRY);
        TraceLog.entryLog();
        if (isAdded() && mFoundDeviceRecyclerView != null
                && mFoundDeviceRecyclerView.getAdapter() != null && mContext != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Adding global Listerners to recycle view for 8.4");
                initializeScrollBarDisplacement();
            } else if (mDeviceInquiryListAdapter != null && mListPageScrollerFragment != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view");
                mListPageScrollerFragment.initialize(mFoundDeviceRecyclerView.getHeight());
                mFoundDeviceRecyclerView.calculatePageCount(mDeviceInquiryListAdapter);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_INQUIRY_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                        "DeviceInquiryFragment initializeScrollBar ListPageScrollerFragment is null");
            }
            setScrollVisibility();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during scroll bar initialization to initialize displacement
     */
    public void initializeScrollBarDisplacement() {
        TraceLog.entryLog();
        int initialPosition = mFoundDeviceRecyclerView.computeVerticalScrollOffset();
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
                .getDimension(R.dimen.popup_searching_list_item_height);
        if (mDisplacement > PhoneHmiConstants.CONSTANT_ZERO) {
            mScrollBarFragment.initialize(itemHeight, mDisplacement, mFoundDeviceRecyclerView);
        } else {
            mScrollBarFragment.initialize(itemHeight, initialPosition, mFoundDeviceRecyclerView);
            mDisplacement = initialPosition;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to set scroll visibility  based on list count.
     */
    private void setScrollVisibility() {
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_SET_SCROLL_VISIBILITY_ENTRY);
        TraceLog.entryLog();
        if (mContext != null && mFoundDeviceList != null) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                setScrollUpAndDownVisibiltyEightPointFourVariant();
            } else {
                setScrollUpAndDownVisibiltySevenVariant();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to set scroll up and down visibility for 8.4,10.1"L & 10.1"P variants
     */
    private void setScrollUpAndDownVisibiltyEightPointFourVariant() {
        TraceLog.entryLog();
        if (mScrollBarFragment != null && mScrollBarFragment.isAdded()) {
            setScrollBarUpAndDownVisibilty();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_SCROLL_FRAGMENT_NULL,
                    "mScrollBarFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to change scroll up and down visibility for 8.4,10.1"L & 10.1"P variants
     */
    private void setScrollBarUpAndDownVisibilty() {
        TraceLog.entryLog();
        // For 10.1P variant, scroll up down button should be visible if found device list > 6
        boolean isScrollPossible = false;
        if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            isScrollPossible
                    = mFoundDeviceList.size() > PhoneHmiConstants.DEVICE_INQUIRY_LIST_COUNT_SIX;
        } else {
            isScrollPossible
                    = mFoundDeviceList.size() > PhoneHmiConstants.DEVICE_INQUIRY_LIST_COUNT_THREE;
        }
        mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(isScrollPossible);
        /*CACDF-39553 - Function enables and disables Scroll Up and scroll down buttons
        after setting the Scroll Up and scroll down button visibility*/
        mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                mDeviceInquiryListAdapter.getItemCount());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to set scroll up and down visibility for 7 & 10.25 variants
     */
    private void setScrollUpAndDownVisibiltySevenVariant() {
        TraceLog.entryLog();
        if (mListPageScrollerFragment != null && mListPageScrollerFragment.isAdded()
                && mDeviceInquiryListAdapter != null) {
            if (mFoundDeviceList.size() > PhoneHmiConstants.DEVICE_INQUIRY_LIST_COUNT_TWO) {
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
            } else {
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
            }
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mFoundDeviceRecyclerView
                            .getLayoutManager(), mDeviceInquiryListAdapter.getItemCount());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMEMNT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                    "mListPageScrollerFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            Context context = PhoneMainActivity.getAppContext();
            if (context != null) {
                PopupServicePresenter.getInstance(context).cancelAllPairingPopups();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Context is null:");
                sLogUtility.warn(PhoneHmiLogIds.DIF_STOP_PAIRING_STATUS_CONTEXT_NULL);
            }
            dismiss();
            stopDiscovery(true);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_DD_POPUP_CALLED);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing " + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is stop the discovery of current device
     * @param requestAutoConnection : Request AutoConnection
     */
    private void stopDiscovery(boolean requestAutoConnection) {
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.stopDiscoveryMode(requestAutoConnection);
        }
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
        mDeviceDetailsPresenter.cancelDiscovery();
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
            sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_ATTACH_VALID_CONTEXT);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mBaseActivityContext = context;
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_ATTACH_INVALID_CONTEXT);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
        }
    }

    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        try {
            dismiss();
        } catch (IllegalStateException e) {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION, e.getMessage());
        }
        // Fix for CACDF-73245
        // if popup is closed, discovery should be stopped.
        stopDiscovery(true);
    }

    /**
     * @brief This is an overridden function called to update the screen.
     * @param screenId : screen ID
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        // If driver distraction state is 1-RESTRICTED, then do not continue any actions related to pairing
        if (mDdJudgementState != PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            TraceLog.log(PhoneHmiConstants.TAG, "DIF_Discovery_DD_State_Not_Restricted");
            sLogUtility.info(PhoneHmiLogIds.DIF_DISCOVERY_FINISHED_DD_NOT_RESTRICTED);
            if (deviceDataList != null && !deviceDataList.isEmpty()) {
                TraceLog.log(PhoneHmiConstants.TAG, "Devices found - " + deviceDataList.toString());
                setDevicesFoundMode(true);
                mFoundDeviceList.clear();
                mFoundDeviceList.addAll(deviceDataList);
                TraceLog.log(PhoneHmiConstants.TAG, "mFoundDeviceList  " + mFoundDeviceList.toString());
                sLogUtility.info(PhoneHmiLogIds.DIF_DISCOVERY_FINISHED_FOUND_DEVICE_LIST,
                        mFoundDeviceList.toString());
                mListItemSelector = true;
                refreshRecyclerView();
            } else {
                TraceLog.log(PhoneHmiConstants.TAG, "Device list is null or empty");
                dismiss();
                mDeviceDetailsPresenter.startDiscoveryMode();
                mDeviceDetailsPresenter.enableDiscoveryMode();
            }
        } else {
            TraceLog.log(PhoneHmiConstants.TAG, "DIF_Discovery_DD_State_Restricted");
            sLogUtility.info(PhoneHmiLogIds.DIF_DISCOVERY_FINISHED_DD_RESTRICTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(@NonNull List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "Devices found - " + deviceDataList.toString());
        mFoundDeviceList.clear();
        sLogUtility.info(PhoneHmiLogIds.DIF_DEVICE_FOUND_DEVICE_DATA, deviceDataList.toString());
        mFoundDeviceList.addAll(deviceDataList);
        mListItemSelector = false;
        refreshRecyclerView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh Recycler view
     */
    private void refreshRecyclerView() {
        TraceLog.entryLog();
        mDeviceInquiryListAdapter = new DeviceInquiryListAdapter(mContext,
                mFoundDeviceList, mListItemSelector, this);
        mFoundDeviceRecyclerView.setAdapter(mDeviceInquiryListAdapter);
        mDeviceInquiryListAdapter.notifyDataSetChanged();
        //fix of CACDF-50534
        setScrollVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do nothing.
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do nothing.
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing.
    }

    /**
     * @brief Override method to notify the connected device AudioGateWay State change
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing.
    }

    /**
     * @brief Override method to notify the multi phone support status
     * @param status : status of multi phone support
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing.
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //Do nothing.
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do nothing.
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //Do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //Do nothing.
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType:Device Inquiry"
                + judgementType);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState:Device Inquiry "
                + mDdJudgementState);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_FRAGMENT_JUDGEMENT_TYPE_AND_STATE,
                new Integer[]{mDdJudgementState, judgementType});
        stopPairingStatus(mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Inquiry Fragment display bgnd ");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_DISPLAY_BG);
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
                    sLogUtility.warn(PhoneHmiLogIds.DIF_INCOMING_BGND_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_REMOVE_BG);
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
     * @brief Method used to dismiss Device inquiry Dialog Fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device inquiry dismissDialogFragment");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_INQUIRY_DIALOG_DISMISS);
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss inquiry
     */
    public void dismissInquiry() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DIF dismiss Invoked");
        sLogUtility.info(PhoneHmiLogIds.DIF_DISMISS_INVOKED);
        dismiss();
        TraceLog.exitLog();
    }
}
