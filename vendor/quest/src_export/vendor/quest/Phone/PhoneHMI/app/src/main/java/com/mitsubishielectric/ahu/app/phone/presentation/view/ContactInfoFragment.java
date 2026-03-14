/**
 * @file        ContactInfoFragment.java
 * @brief       Class used to display contact detailed information, SID : Expanded_Contact
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.app.Activity;
import android.app.Dialog;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.CallLog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactNumberListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;


/**
 *@brief Class used to display contact information.
 */
public class ContactInfoFragment extends DialogFragment implements IContactInfoListItemListener,
        View.OnClickListener, IPhoneBookView, IRecentsView, ICallDetailsView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater, IBackPressView, IHardControlsView,
        ScrollBarFragment.ScrollFragmentInteractionListener, CallBackgroundGrayOut.BackgroundChangeListener,
        IMarketTypeChangeListener, IProfileDetailsView, IDeviceDetailsView, IDialogDismissListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable used for showing contact's image
     */
    private ImageView mImgContactImage;

    /**
     * variable used for showing grayout
     */
    private FrameLayout mIncomingCallBackgroundGrayout;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of ContactEntry.
     */
    private ContactEntry mContactEntry;

    /**
     * Instance of RecyclerView for list view.
     */
    private FastScrollRecyclerView mContactNumberRecyclerView;

    /**
     * Variable to store ListPageScrollerFragment instance.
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
     * Instance of RecentData
     */
    private RecentData mRecentData;

    /**
     * Device id of active phone
     */
    private String mDeviceId;

    /**
     * Contact id of Contact;
     */
    private String mContactName = null;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * List to store all numbers of a specific contact.
     */
    private List<ContactNumber> mContactNumberList = new ArrayList<>();

    /**
     * variable to know the entry point(PhoneBook/Recent/Widget)
     */
    private String mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;

    /**
     * variable to store list position.
     */
    private int mListPosition;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of ContactNumberListAdapter.
     */
    private ContactNumberListAdapter mContactNumberListAdapter;

    /**
     * instance to store count of numbers for a specific ContactData / RecentData.
     */
    private int mListCount;

    /**
     * instance to store market Value.
     */
    private int mMarketType;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store the Default Id.
     */
    private String mDefaultId = PhoneHmiConstants.DEFAULT_PROFILE_ID;

    /**
     * Variable of store favorite list count.
     */
    private int mFavoriteListCount = PhoneHmiConstants.START_POSITION;

    /**
     * Variable for storing contact id.
     */
    private int mContactId;

    /**
     * Instance of IWidgetEntryActionListener.
     */
    private IWidgetEntryActionListener mWidgetEntryActionListener;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * variable to store if towing assistance is enabled or not.
     */
    private boolean mIsTowingEnabled;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of ConstraintLayout to hold scroll container
     */
    private ConstraintLayout mScrollBarContainer;

    /**
     * Variable to keep shortcut Id
     */
    private int mShortcutId;

    /**
     * Variable for camera opened status.
     */
    private boolean mIsCameraOpened = false;

    /**
     * Instance of IPhonePresenter
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of BaseActivityContext
     */
    private Context mBaseActivityContext;

    /**
     * Instance of OnScrollListener.
     */
    private final RecyclerView.OnScrollListener mScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
            super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                //Function to enable / disable the scrollbar up/down button
                if (mContactNumberListAdapter != null && mContactNumberRecyclerView != null) {
                    mDisplacement = mScrollBarFragment.onScrollComplete(mContactNumberRecyclerView);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrolled " + mDisplacement);
                    mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mContactNumberListAdapter.getItemCount());
                }
            } else {
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                        mContactNumberRecyclerView
                                .getLayoutManager(), mContactNumberListAdapter.getItemCount());
            }
            if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "fcvc  : "
                    + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition()
                    + " linearLayoutManager: " + mLinearLayoutManager.toString()
                    + "lcvc : " + mLinearLayoutManager.findLastCompletelyVisibleItemPosition());
            sLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition);
        }
    };

    /**
     * @brief Constructor used to set ContactInfoFragment object.
     */
    public ContactInfoFragment() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CONSTRUCT_ENTRY);
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, ContactInfoFragment.class.getSimpleName());
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to grayout screen in incoming call
     */
    @Override
    public void displayBackgroundGrayOut() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact info display bgnd");
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_DISPLAY_BG);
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
                    sLogUtility.warn(PhoneHmiLogIds.CID_INCOMING_BGND_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_REMOVE_BG);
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
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : Avrcp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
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
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        //Checking projection status to dismiss the screen
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            if ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                // Do nothing screen close action will perform in crete shortcut activity
                //do anything else, if necessary.
                TraceLog.log(Log.INFO, PhoneConstants.TAG,
                        "Projection status changed Fav/Widget entry");
                sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_PROJECTION_STATUS_CHANGED_ACTION_FOR,
                        "Fav/Widget entry");

            } else {
                TraceLog.log(Log.INFO, PhoneConstants.TAG,
                        "Projection status changed contact entry");
                sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_PROJECTION_STATUS_CHANGED_ACTION_FOR,
                        "Contact entry");
                performBackButtonAction();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss Contact Info Dialog Fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact info dismissDialogFragment");
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_DIALOG_DISMISS);
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {

        /**
         * @brief Constructor for the NotifyRunnable.
         */
        public NotifyRunnable() {
            // Empty Constructor
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_RUN_ENTRY);
            if (mContactNumberListAdapter != null) {
                mContactNumberListAdapter.notifyDataSetChanged();
            }
        }
    }

    /**
     * @brief This Overridden method is invoked when new contact info fragment is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mIsActive = true;
        mDeviceDetailsPresenter.addView(this);
        mCallDetailsPresenter.addView(this);
        mPhoneBookPresenter.addView(this);
        mPhoneBookPresenter.addMarketTypeChangeListener(this);
        mRecentsPresenter.addView(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mDeviceId = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID);
            mEntryType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
            mListPosition = bundle.getInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_ID, mDeviceId, "DeviceId");
            sLogUtility.info(PhoneHmiLogIds.ENTRY_TYPE, mEntryType, "EntryType");
            sLogUtility.info(PhoneHmiLogIds.LIST_POSITION, mListPosition, "ListPosition");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    mDeviceId + ":" + mEntryType + ":" + mListPosition);
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                    || (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                loadContactData(mListPosition, mDeviceId);
            } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                int callType = bundle.getInt(PhoneHmiConstants.KEY_BUNDLE_CALL_TYPE);
                loadRecentData(mListPosition, mDeviceId, callType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entry type else");
            }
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
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_CREATE_DIALOG_ENTRY);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        //handle menu bar or status bar visibility
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        return dialog;
    }

    /**
     * @brief Method to set IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    public void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SET_WIDGET_ENTRY_ACTION_LISTENER_ENTRY);
        this.mWidgetEntryActionListener = widgetEntryActionListener;
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_NOTIFY_DATA_CHANGES_ENTRY);
        NotifyRunnable updateListThread = new NotifyRunnable();
        mHandler.post(updateListThread);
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
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        View view = inflater.inflate(R.layout.fragment_contact_info, container, false);
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollBarFragment = new ScrollBarFragment();
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
        }
        initView(view);
        checkListSize();
        mContactNumberListAdapter = new ContactNumberListAdapter(mContext,
                mContactNumberList, getListCount(), mMarketType, this, mEntryType);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mContactNumberRecyclerView.setLayoutManager(mLinearLayoutManager);
        mContactNumberRecyclerView.setAdapter(mContactNumberListAdapter);
        BounceViewHelper.addRecyclerView(mContactNumberRecyclerView);
        initializeScrollBar();
        mContactNumberRecyclerView.scrollToPosition(PhoneHmiConstants.START_POSITION);
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mContactNumberRecyclerView.addOnScrollListener(mScrollListener);
        setActiveStatus(true);
        setIsShowing(true);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        CallBackgroundGrayOut.getInstance().registerListener(this);
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        checkTowingAssistEnabled();
        setContactImage();
        mPhoneFragmentPresenter.setDialogDismissListener(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method is to initialize views
     * @param view : view
     */
    private void initView(View view) {
        mContext = view.getContext();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        ImageView btnBack = view.findViewById(R.id.image_button_contact_info_phone_back);
        TextView txtContactName = view.findViewById(R.id.text_view_contact_info_name);
        mImgContactImage = view.findViewById(R.id.image_view_contact_info_image);
        mContactNumberRecyclerView = view.findViewById(R.id.recycler_view_contact_number_list);
        RelativeLayout relativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
        mScrollBarContainer = view.findViewById(R.id.scroll_bar_container);
        mIncomingCallBackgroundGrayout = view.findViewById(R.id.frame_layout_incoming_call_grayout);
        relativeLayoutBackButton.setOnClickListener(this);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            btnBack.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_BACK));
            mContactNumberRecyclerView.setFastScrollEnabled(false);
            mContactNumberRecyclerView.setVerticalScrollBarEnabled(false);
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_device_contact_info_container,
                            mScrollBarFragment)
                    .commit();
            mScrollBarFragment.addScrollFragmentInteractionListener(this);
        } else {
            btnBack.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.NavigationKey.IC_BACK));
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_device_contact_info_container,
                            mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        if ((mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH)
                && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ScreenSize SEVEN_INCH");
        }
        relativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
        if (relativeLayoutBackButton != null) {
            relativeLayoutBackButton.setOnClickListener(this);
        }
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            RelativeLayout relativeLayoutCloseButton = view.findViewById(R.id.relative_layout_close_button);
            if (relativeLayoutCloseButton != null) {
                relativeLayoutCloseButton.setOnClickListener(this);
            }
        }
        TextView txtContactInfoTitle = view.findViewById(R.id.text_view_contact_info_title);
        txtContactInfoTitle.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CONTACT_INFO));
        mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                PhoneHmiConstants.DEFAULT_PROFILE_ID);
        if (mContactName != null) {
            txtContactName.setText(PhoneUtilities.unicodeWrap(mContactName));
        }
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handleBackHkSubscription(false);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_DESTROY_VIEW_ENTRY);
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        setIsShowing(false);
        if (mBaseActivityContext != null) {
            ((BaseActivity) mBaseActivityContext).removeRootUpdater(this);
        }

        mDeviceDetailsPresenter.removeView(this);
        mPhoneBookPresenter.removeView(this);
        mPhoneBookPresenter.removeMarketTypeChangeListener(this);
        mRecentsPresenter.removeView(this);
        mCallDetailsPresenter.removeView(this);
        mDeviceDetailsPresenter.removeProfileDeviceView(this);
        mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        if (mContactNumberRecyclerView != null) {
            mContactNumberRecyclerView.clearOnScrollListeners();
        }
        if (mContactNumberListAdapter != null) {
            mContactNumberListAdapter.removeContactInfoListItemListener();
        }
        CallBackgroundGrayOut.getInstance().unRegisterListener(this);
        mPhoneFragmentPresenter.removeDialogDismissListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SET_USER_VISIBLE_HINT_ENTRY);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                        .CONTACT_INFO_FRAGMEMNT_SET_USER_VISIBILE_HINT_PHONEBOOK_PRESENTER_IS_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief function to handle back button press
     * @brief Method to perform back button press action
     */
    private void performBackButtonAction() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_PERFORM_BACK_BUTTON_ACTION);
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                || (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_EXIT_TO_PHONEBOOK);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Contact Info exit to PhoneBook");
            int position = getItemPosition();
            exitPhoneBookInfo(position, mDeviceId);
        } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_EXIT_TO_RECENT, "Contact Info exit to Recents");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Contact Info exit to Recents");
            exitRecentInfo(mListPosition, mDeviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Contact Info exit");
        }
        //CACDF-33371 : Scroll knob cursor highlight
        mContactNumberRecyclerView.setScrollBarPageCountInitStatus(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mIsFirstTimeScrolled = false;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();

    }

    /**
     * @brief Overridden function called when view in contact info screen is clicked.
     * @param viewItem : Instance of View object.
     */
    @Override
    public void onClick(View viewItem) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_CLICK_ENTRY);
        TraceLog.entryLog();
        int i = viewItem.getId();
        if (i == R.id.relative_layout_back_button) {
            performBackButtonAction();
        } else if (i == R.id.relative_layout_close_button) {
            onCloseButtonPressed();
            TraceLog.exitLog();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.NOT_CLICKED_ON_BACK_BUTTON, " Not Clicked on Back button");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Not Clicked on Back button");
        }
    }

    /**
     * @brief Method to perform close button press action
     */
    private void onCloseButtonPressed() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_ON_CLOSE_BUTTON_PRESSED);
        if ((PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            sLogUtility.info(PhoneHmiLogIds.PH_CONTACT_INFO_FRAGMENT_ON_CLOSE_BUTTON_CLICK,
                    "Close button clicked");
            mWidgetEntryActionListener.onHeaderClicked();
            dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_PBAP_STATE_CHANGED_ENTRY);
        TraceLog.entryLog();
        if (deviceData != null && deviceData.getDeviceId() != null) {
            HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
            if (deviceData.getDeviceId().equals(mDeviceId)
                    && profileStatusHashMap.get(PhoneHmiConstants.KEY_PBAP_PROFILE)
                    == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                        || (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                    exitPhoneBookInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                    exitRecentInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No entry type");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_ID_NULL, "Device not changed / device id is null");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device not changed / device id is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CURRENT_DEVICE_ID, mDeviceId);
        sLogUtility.info(PhoneHmiLogIds.NEW_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current device Id =" + mDeviceId
                + " :: New device Id = " + deviceId);
        if (deviceId != null && mDeviceId != null) {
            if (mDeviceId.equals(deviceId)) {
                sLogUtility.info(PhoneHmiLogIds.CONTACT_OF_ACTIVE_PHONE_ITSELF,
                        "contact of Active Phone itself");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact of Active Phone itself");
            } else {
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)) {
                    exitPhoneBookInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                    exitRecentInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Exit");
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id  null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId,
                                          List<FavoriteContactData> favoriteContactDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FAV_CNT_CHNGED_CURRENT_DEVICE_ID, mDeviceId);
        sLogUtility.info(PhoneHmiLogIds.FAV_CNT_CHNGED_NEW_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current device Id =" + mDeviceId
                + " :: New device Id = " + deviceId);
        if (deviceId != null && mDeviceId.equals(deviceId) && favoriteContactDataList != null) {
            notifyDatachanges();
            mFavoriteListCount = favoriteContactDataList.size();
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_COUNT, mFavoriteListCount);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favourite count:" + mFavoriteListCount);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id is Null-");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do Nothing.
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing.
    }

    /**
     *@brief Method used for returning to Recent Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        //DoNothing.
    }

    /**
     * @breif This is an overridden method called when the fragment resumes.
     */
    @Override
    public void onResume() {
        super.onResume();
        handleBackHkSubscription(true);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_RESUME_ENTRY);
        TraceLog.entryLog();
        handleOnResume();
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment start.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        Dialog dialog = getDialog();
        if (dialog != null && getActivity() != null && getActivity().getWindow() != null
                && getActivity().getWindow().getDecorView() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height;
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                height = ViewGroup.LayoutParams.MATCH_PARENT;
            } else {
                height = ViewGroup.LayoutParams.WRAP_CONTENT;
            }
            dialog.getWindow().setLayout(width, height);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE);
            WindowManager.LayoutParams p = getDialog().getWindow().getAttributes();
            p.x = mContext.getResources().getInteger(R.integer.contactinfo_dialog_fragment_xpos);
            p.y = mContext.getResources().getInteger(R.integer.contactinfo_dialog_fragment_ypos);
            getDialog().getWindow().setAttributes(p);
            setCancelable(false);
        } else {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_BACK_HK_PRESSED);
        performBackButtonAction();
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when the fragment pauses.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onPause");
    }

    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method used for loading search result screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying the keyboard search result
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do Nothing.
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify the screen change status.
     * @param screenId : id of the screen.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do Nothing.
    }

    /**
     * @brief Method invoked when device data status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     *@param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing.
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing.
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //Do Nothing.
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyPackageNameOnTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CIF packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.TOP_ACTIVITY_CHANGED_PACKAGE_NAME, packageName);
            if (!(packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)
                    || packageName.equals(PhoneHmiConstants.PHONE_PACKAGE))) {
                //To dismiss contact info screen when user navigates out of Phone module
                // without dismissing contact info screen
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                    exitRecentInfoForce();
                } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)) {
                    exitPhoneBookInfoForce();
                } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)) {
                    // CACDF-61451 - While switching to call tab via statusbar,
                    // need to close this info screen if it is loaded via favorite screen.
                    exitFavoriteInfoForce();
                } else {
                    //Do Nothing
                    //Currently widgets and shortcuts show full screen info screen ,
                    // so this case won't be applicable
                    sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ONPAUSE_INVALID_ENTRY_TYPE);
                }
                setIsShowing(false);
                //CACDF-33371 : Scroll knob cursor highlight
                mContactNumberRecyclerView.setScrollBarPageCountInitStatus(false);
                mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
                mIsFirstTimeScrolled = false;
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_TAC_PACKAGE_NAME_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        //Do nothingContact
    }

    /**
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeStatusChanged(int marketType) {
        TraceLog.entryLog();
        if (mContactNumberListAdapter != null) {
            mContactNumberListAdapter.setChangedMarketType(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CIF_NMTSC_MCNTCT_NMBR_LIST_ADPTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param deviceId : Represents the device id.
     * @brief This callback is notified when recent list count is zero.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CALL_STATE_CHANGED_ENTRY);
        TraceLog.entryLog();
        boolean isIncoming = false;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                    isIncoming = false;
                    if (callData.getDeviceId() != null && callData.getDeviceId().equals(mDeviceId)
                            && PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                        exitRecentInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                        break;
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_CALL_SATATUS_CHANGED_DEVICE_IS_IS_NULL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "ContactInfoFragment_callStatusChanged device id is null/not equal"
                                        + " or call status not incoming" + callData.getCallStatus());
                    }
                } else {
                    isIncoming = true;
                }
            }

            if (!isIncoming) {
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                    exitRecentInfoForce();
                } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                    exitPhoneBookInfoForce();
                } else {
                    dismiss();
                }
            }
            //If current active call count is changed or conference call status changed
            // then we need to enable or disable the dial feature
            if (mContactNumberListAdapter != null && mCallDetailsPresenter != null) {
                boolean isDialEnable = mCallDetailsPresenter.isDialFeatureEnable();
                boolean adapterDialStatus = mContactNumberListAdapter.getAdapterDialStatus();
                sLogUtility.info(PhoneHmiLogIds.IS_DIAL_ENABLE, isDialEnable, "isDialEnable : ");
                sLogUtility.info(PhoneHmiLogIds.ADAPTER_DIAL_STATUS, adapterDialStatus,
                        " adapterDialStatus : ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isDialEnable : " + isDialEnable
                                + " adapterDialStatus : " + adapterDialStatus);
                if (isDialEnable != adapterDialStatus) {
                    notifyDatachanges();
                } else {
                    // Do nothing
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_NUMBER_LIST_ADAPTER_NULL);
            }
        } else {
            notifyDatachanges();
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_CALL_STATUS_CHANGED_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration.
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        //Do Nothing.
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        //Do Nothing.
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do Nothing.
    }

    /**
     * @brief Overridden function used to close PU0047 Popup
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Method used to call a corresponding number in contacts list.
     * @param phoneNumber : number of corresponding call.
     * @param position : position in the adapter.
     */
    @Override
    public void onContactItemClick(String phoneNumber, int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneNumber = " + phoneNumber + "]");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Position = " + position + "]");
        if (mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
            createFavoriteForContact(phoneNumber, position);
        } else if (mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)) {
            int ddJudgementState = DriverDistractionPresenter.getInstance().getDdState();
            sLogUtility.info(PhoneHmiLogIds.DD_JUDGEMENT_STATE_CIF, ddJudgementState);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState_CIF" + ddJudgementState);
            if (ddJudgementState != PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                createShortcutForContact(phoneNumber, position);
            } else {
                //do nothing
            }
        } else {
            if (mCallDetailsPresenter != null) {
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                    mRecentsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
                }
                processDial(phoneNumber);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CALL_PRESENTER_NULL, "Call Presenter is Null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used create shortcut for the contact.
     * @param phoneNumber : number of corresponding call.
     * @param position : contact position.
     */
    private void createShortcutForContact(String phoneNumber, int position) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CREATE_SHORTCUT_FOR_CONTACT_ENTRY);
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        int contactType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        String name = PhoneHmiConstants.EMPTY_CONTACT_NAME;
        ContactEntry selectedContact = mPhoneBookPresenter
                .getContactEntry(mListPosition, mDeviceId);
        if (selectedContact != null) {
            String contactName = selectedContact.getContactName().getDisplayName();
            List<ContactNumber> contactNumber = selectedContact.getContactNumbers();
            if (contactName != null && contactName.isEmpty()) {
                contactName = selectedContact.getContactName().getGivenName() + " "
                        + selectedContact.getContactName().getFamilyName();
            } else {
                //Do Nothing
            }
            name = PhoneUtilities.getContactNameFromRegion(
                    mMarketType, contactName);
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                    && contactNumber != null && !contactNumber.isEmpty()
                    && contactNumber.get(position) != null) {
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                        contactNumber.get(position).getNumber());
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.NOT_FOUND_FOR, name + "Name not Found", Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "Name not found for " + name);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 * if a number comes in the place of contactname is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_HMI_CONTACT_INFO_CONTACT_NAME, name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "createShortcutForContact "
                            + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "name" + name);
            }
            favoriteContactData.setDisplayName(name);
            favoriteContactData.setContactId(selectedContact.getContactId());
            if (contactNumber != null
                    && contactNumber.size() > position
                    && contactNumber.get(position) != null) {
                contactType = contactNumber.get(position).getType();
                contactNumber.get(position).setShortcut(true);
            }
            mPhoneBookPresenter.setContactEntry(mListPosition, selectedContact, mDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.SELECTED_CONTACT_NULL, "Selected Contact is null");

        }
        int copiedContactType = contactType;
        Thread createShortcutThread = new Thread(() -> {
            setCallIcon(phoneNumber, position, favoriteContactData, copiedContactType);
        });
        createShortcutThread.start();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "name added as Shortcut" + name);
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to set call icon.
     * @param phoneNumber : phoneNumber
     * @param position : position
     * @param favoriteContactData : favoriteContactData
     * @param contactType : contactType
     */
    private void setCallIcon(String phoneNumber, int position,
                             FavoriteContactData favoriteContactData, int contactType) {
        TraceLog.entryLog();
        mShortcutId = getWidgetId();
        favoriteContactData.setContactNumber(phoneNumber);
        favoriteContactData.setContactType(contactType);
        favoriteContactData.setContactPosition(mListPosition);
        favoriteContactData.setProfileId(mDefaultId);
        favoriteContactData.setDeviceId(mDeviceId);
        favoriteContactData.setIsShortCut(true);
        favoriteContactData.setShortcutId(Integer.toString(mShortcutId));
        if (mContext != null && getActivity() != null && getActivity().getIntent() != null) {
            mPhoneBookPresenter.addFavoriteContact(favoriteContactData);
            /*
             * CACDF-86805 : Optimized this function to run on seperate thread.
             * But shortcut creation method uses some UI operations, that's why using UI thread
             */
            getActivity().runOnUiThread(() -> {
                PhoneShortcutManager.getInstance().createShortcut(favoriteContactData);
                exitPhoneBookInfo(position, mDeviceId);
            });
            setActivityResult();
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_INFO_FRAGMEMNT_CREATE_SHORTCUT_FOR_CONTACT_CONTEXT_OR_ACTIVITY_OR_INTENT_IS_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SUBSCRIBE_BACK_HK, doSubscribe);
        if (doSubscribe) {
            mPhoneBookPresenter.addBackPressListener(this);
            mPhoneBookPresenter.subscribeBackButtonHk();
        } else {
            mPhoneBookPresenter.removeBackPressListener(this);
            mPhoneBookPresenter.unSubscribeBackButtonHk();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used create favorite for the contact.
     * @param phoneNumber : number of corresponding call.
     * @param position : contact position.
     */
    private void createFavoriteForContact(String phoneNumber, int position) {
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CREATE_FAVOURITE_FOR_CONTACTS_PHONE_NUMBER,
                phoneNumber, Log.INFO);
        /* Fix for CACDF:101067 */
        if (getActivity() != null) {
            getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        } /* Fix for CACDF:101067 */
        int contactType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        ContactEntry selectedFavorite = mPhoneBookPresenter
                .getContactEntry(mListPosition, mDeviceId);
        if (selectedFavorite != null) {
            String displayName = selectedFavorite.getContactName().getDisplayName();
            favoriteContactData.setDisplayName(displayName == null
                    ? PhoneHmiConstants.EMPTY_CONTACT_NAME : displayName);
            favoriteContactData.setContactId(selectedFavorite.getContactId());
            if (selectedFavorite.getContactNumbers() != null
                    && selectedFavorite.getContactNumbers().size() > position) {
                contactType = selectedFavorite.getContactNumbers().get(position).getType();
                selectedFavorite.getContactNumbers().get(position).setFavorite(true);
            }
            mPhoneBookPresenter.setContactEntry(mListPosition, selectedFavorite, mDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.SELECTED_CONTACT_NULL, "Selected contact is Null");
        }
        favoriteContactData.setContactNumber(phoneNumber);
        favoriteContactData.setContactType(contactType);
        favoriteContactData.setContactPosition(mListPosition);
        favoriteContactData.setProfileId(mDefaultId);
        favoriteContactData.setDeviceId(mDeviceId);
        boolean isFavorite = mPhoneBookPresenter.addFavoriteContact(favoriteContactData);
        if (isFavorite) {
            mPhoneBookPresenter.showFavoriteConfirmationPopup(mContext, isFavorite, favoriteContactData);
        } else {
            //do nothing.
        }
        mRecentsPresenter.updateRecentData(favoriteContactData,
                mDeviceId, true);
        mPhoneBookPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onFavoriteAdded();
        }
        exitPhoneBookInfo(position, mDeviceId);
        if (getActivity() != null) {
            getActivity().setResult(Activity.RESULT_OK);
            getActivity().finish();
        }
    }

    /**
     * @brief This method invoked when the list has been scrolled in 7 and 10.25 screens
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollDone " + position);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_SCROLL_DONE_ENTRY_SEVEN, position);
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mContactNumberRecyclerView.stopScroll();
            mContactNumberRecyclerView.scrollBy(PhoneHmiConstants.START_POSITION, position);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method invoked when the list has been scrolled in 8.4 and 10.1 L screens
     * @param position : Position offset for vertical scroll.
     * @param isLongPress : indicate the long press on up/down button
     * @param isThumbDragging : indicated the dragging  of thumbnail
     */
    @Override
    public void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollDone pos: " + position
                + "islongpress : " + isLongPress + "isThumDragging: " + isThumbDragging);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_SCROLL_DONE_ENTRY, position);
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
            if ((mContactNumberRecyclerView != null) && (mContactNumberListAdapter != null)
                    && (mLinearLayoutManager != null)) {
                mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                        mContactNumberListAdapter.getItemCount());
                mContactNumberRecyclerView.stopScroll();
                mLinearLayoutManager.scrollToPositionWithOffset(position, PhoneHmiConstants.CONST_NUMBER_ZERO);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to set/ reset for a corresponding number.
     * @param phoneNumber : number which is needed to set / reset as favorite.
     * @param contactType : type of contact number.
     * @param position : index position of contact number.
     * @param view : view of the Image.
     */
    @Override
    public void onFavouriteItemClick(String phoneNumber, int contactType, int position, View view) {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_ENTRY,
                phoneNumber, Log.INFO);
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setContactNumber(phoneNumber);
        favoriteContactData.setContactType(contactType);
        favoriteContactData.setContactPosition(mListPosition);
        favoriteContactData.setProfileId(mDefaultId);
        favoriteContactData.setDeviceId(mDeviceId);
        favoriteContactData.setContactId(mContactId);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_ENTRY_TYPE, mEntryType);
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)) {
            ContactEntry selectedFavorite = mPhoneBookPresenter
                    .getContactEntry(mListPosition, mDeviceId);
            if (selectedFavorite != null) {
                String displayName = selectedFavorite.getContactName().getDisplayName();
                favoriteContactData.setDisplayName(displayName == null
                        ? PhoneHmiConstants.EMPTY_CONTACT_NAME : displayName);
                updateFavouriteContactDetails(mListPosition, position, favoriteContactData, view);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_DATA_NULL, "contactData is null");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,  "ContactData is null");
            }
        } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
            RecentData selectedFavorite = mRecentsPresenter.getRecentData(mListPosition, mDeviceId);
            if (selectedFavorite != null) {
                favoriteContactData.setDisplayName(selectedFavorite.getRecentContactName() == null
                        ? PhoneHmiConstants.EMPTY_CONTACT_NAME : selectedFavorite.getRecentContactName());
                if (selectedFavorite.getRecentContactId() != null) {
                    favoriteContactData.setContactId(Integer.parseInt(selectedFavorite
                            .getRecentContactId()));
                }
                updateFavouriteRecentsDetails(mListPosition, position, favoriteContactData, view);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RECENT_DATA_NULL, "RecentData is null");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,  "RecentData is Null");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,  "entryType" + mEntryType);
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
        sLogUtility.info(PhoneHmiLogIds.CALL_LIST_FRAGMENT_ON_TOUCH, "CIF onTouch position:" + position);
        mSelectedItemPosition = position;
        TraceLog.exitLog();
    }


    /**
     * @brief Method to return the mListCount.
     * @return int : returns the list count of mContactNumberList
     */
    public int getListCount() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECENT_DATA_NULL, mListCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "List Count = " + mListCount);
        TraceLog.exitLog();
        return mListCount;
    }

    /**
     * @brief Method to set mListcount.
     * @param listCount : list count of mContactNumberList
     */
    public void setListCount(int listCount) {
        TraceLog.entryLog();
        this.mListCount = listCount;
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when page selected if active.
     */
    public void loadContactInfoScreen() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_LOAD_CONTACT_INFO_SCREEN_ENTRY);
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            sLogUtility.info(PhoneHmiLogIds.LOAD_CONTACT_INFO_NEW_DEVICE_ID, deviceId);
            sLogUtility.info(PhoneHmiLogIds.LOAD_CONTACT_INFO_CURRENT_DEVICE_ID, mDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "New Device " + deviceId
                    + "Current device id " + mDeviceId);
            if (deviceId != null) {
                if (deviceId.equals(mDeviceId)) {
                    if (mContactNumberRecyclerView != null) {
                        mContactNumberRecyclerView.scrollToPosition(PhoneHmiConstants.START_POSITION);
                        notifyDatachanges();
                    }
                } else {
                    if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)) {
                        exitPhoneBookInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                    } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
                        exitRecentInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "exitRecentInfo");
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.IS_ACTIVE, mIsActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Function to initialize the scroll bar
     */
    private void initializeScrollBar() {
        TraceLog.entryLog();
        if (mContactNumberRecyclerView != null) {
            mContactNumberRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                    .OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_INITIALIZE_SCROLL_BAR_ENTRY);
                    if (isAdded() && mContactNumberRecyclerView.getAdapter() != null) {
                        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            int initialPosition = PhoneHmiConstants.DEFAULT_ZERO;
                            if (mContext != null && mContext.getResources() != null) {
                                int itemHeight =  (int) mContext.getResources().getDimension(
                                        R.dimen.contact_info_linear_layout_height);
                                if (mDisplacement > PhoneHmiConstants.CONST_NUMBER_ZERO) {
                                    mScrollBarFragment.initialize(itemHeight, mDisplacement,
                                            mContactNumberRecyclerView);
                                } else {
                                    mScrollBarFragment.initialize(itemHeight, initialPosition,
                                            mContactNumberRecyclerView);
                                    mDisplacement = initialPosition;
                                }
                            }
                        } else {
                            mListPageScrollerFragment.initialize(mContactNumberRecyclerView.getHeight());
                        }
                        mContactNumberRecyclerView.calculatePageCount(mContactNumberListAdapter);
                    }
                    mContactNumberRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    //Handled  up / down scroll arrow visibility for Different HU variants.
                    setScrollVisibility();
                }
            });
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_INFO_FRAGMENT_INITIALIZE_SCROLL_BAR_CONTACT_NUMBER_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief This method is used to check whether towing assistance is enabled or not.
     */
    private void checkTowingAssistEnabled() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CHECK_TOWING_ASSIST_ENABLED_ENTRY);
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()
                && mEmergencyNumbers.size() > PhoneConstants.TOWING_NUMBER_INDEX) {
            String towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (towingNumber.isEmpty()) {
                mIsTowingEnabled = false;
            } else {
                mIsTowingEnabled = true;
            }
            sLogUtility.info(PhoneHmiLogIds.TOWING_ASSISTANCE_ENABLED, mIsTowingEnabled,
                    "towing assistance enabled");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "towing assistance enabled "
                    + mIsTowingEnabled);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    private void setActiveStatus(boolean isActive) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SET_ACTIVE_STATUS_ENTRY);
        this.mIsActive = isActive;
    }

    /**
     * @brief Method used to get correct list position in list in the phone book list.
     * @return int : list position.
     */
    private int getItemPosition() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_GET_ITEM_POSITION_ENTRY);
        TraceLog.entryLog();
        int phoneBookDefaultCount = PhoneHmiConstants.START_POSITION;
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)
                || mScreenSize
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            phoneBookDefaultCount = mListPosition;
        } else {
            if (mFavoriteListCount == PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_ZERO
                    || mFavoriteListCount >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                phoneBookDefaultCount++;
            }
            boolean isTbmEnabled = mPhoneBookPresenter.getTbmConnectionStatus() == PhoneHmiConstants.DEFAULT_INDEX_ONE;
            phoneBookDefaultCount += mFavoriteListCount;
            //Ecall not implemented in ten point one portrait,need to do the same
            if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                if (!mIsTowingEnabled) {
                    phoneBookDefaultCount--;
                }
            } else {
                if (isTbmEnabled) {
                    //if tbm is enabled, then both emergency and towing will be hidden.
                    phoneBookDefaultCount -= PhoneHmiConstants.CONSTANT_TWO;
                } else {
                    //if tbm is not enabled, then towing status is checked to calculate item count
                    if (!mIsTowingEnabled) {
                        phoneBookDefaultCount--;
                    }
                }
            }
            phoneBookDefaultCount += mListPosition + PhoneHmiConstants.DEFAULT_LIST_ITEM_COUNT;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getItemPosition phoneBookDefaultCount:"
                + phoneBookDefaultCount);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_GET_ITEM_POSITION_COUNT, phoneBookDefaultCount);
        TraceLog.exitLog();
        return phoneBookDefaultCount;
    }

    /**
     * @brief Method used to close the contact info fragment without user interaction
     */
    public void exitPhoneBookInfoForce() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_CIF_EXIT_PHONEBOOK_INFO_ENTRY_WITHOUT_INTERACTION);
        exitPhoneBookInfo(getItemPosition(), mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close the contact info fragment when back button /
     *          Pbap status changed
     */
    private void exitPhoneBookInfo(int position, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.EXIT_PHONE_BOOK_INFO_PARAMS, position, deviceId);
        if (mPhoneBookPresenter != null) {
            setActiveStatus(false);
            setIsShowing(false);
            mPhoneBookPresenter.setContactListFragmentDisplayStatus(true);
            dismiss();
            mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NULL, "PhoneBookPresenter is null");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PhoneBookPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close the contact info fragment without user interaction
     */
    public void exitRecentInfoForce() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_CIF_EXIT_RECENT_INFO_ENTRY_WITHOUT_INTERACTION);
        exitRecentInfo(PhoneHmiConstants.START_POSITION, mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close the contact info fragment when back button /
     *          Pbap status changed
     * @param position : index of list.
     * @param deviceId : device id of phone in the contact info screen.
     */
    private void exitRecentInfo(int position, String deviceId) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_EXIT_RECENT_INFO_ENTRY);
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.EXIT_PHONE_BOOK_RECENTS_PARAMS, position, deviceId);
        if (mRecentsPresenter != null) {
            setActiveStatus(false);
            setIsShowing(false);
            mRecentsPresenter.setRecentListFragmentDisplayStatus(true);
            dismiss();
            mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_PRESENTER_NULL, "RecentsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close the contact info fragment without user interaction
     */
    public void exitFavoriteInfoForce() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_CIF_EXIT_FAVORITE_INFO_ENTRY_WITHOUT_INTERACTION);
        exitFavoriteInfo(getItemPosition(), mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close the contact info fragment when call screen load via status bar
     * @param position : index of list.
     * @param deviceId : device id of phone in the contact info screen.
     */
    private void exitFavoriteInfo(int position, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_EXIT_FAVORITE_PHONE_BOOK_INFO_ENTRY);
        if (mPhoneBookPresenter != null) {
            setActiveStatus(false);
            setIsShowing(false);
            dismiss();
            mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.EXIT_PHONE_BOOK_FAVORITE_PARAMS, position, deviceId);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to update favorite list of Recents List.
     * @param listPosition : index of the contact
     * @param numberPosition : index of number in the contact
     * @param favoriteContactData : Instance of FavoriteContactData.
     * @param view : view of the Image.
     */
    private void updateFavouriteRecentsDetails(int listPosition, int numberPosition,
                                               FavoriteContactData favoriteContactData, View view) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_RECENTS_DETAILS_ENTRY);
        TraceLog.entryLog();
        if (favoriteContactData != null && mRecentsPresenter != null) {
            boolean isFavorite = mRecentsPresenter.checkIsFavoriteContact(listPosition, numberPosition,
                    mDeviceId);
            sLogUtility.info(PhoneHmiLogIds.FAVORITE, isFavorite, "Favorite");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favorite :" + isFavorite);
            RecentData recentData = mRecentData;
            if (isFavorite) {
                mRecentsPresenter.removeFavoriteContact(favoriteContactData);
                ((ImageView) view).setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants
                                .Favorite.IC_FAVORITE_OUTLINE));
            } else {
                boolean status = mRecentsPresenter.addFavoriteContact(favoriteContactData);
                sLogUtility.info(PhoneHmiLogIds.FAVORITE, status, "Favorite :");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favorite :-" + status);
                if (status) {
                    ((ImageView) view).setImageDrawable(PhoneUtilities
                            .getDrawableResource(mContext, PhoneDrawableConstants.Favorite
                                    .IC_FAVORITE_SELECTED));
                } else {
                    isFavorite = !status;
                    mPhoneBookPresenter.showPopupForFavoriteLimit(mContext);
                }
            }
            if (recentData != null) {
                if (recentData.getContactNumbers().size() > numberPosition && recentData
                        .getContactNumbers().get(numberPosition) != null) {
                    recentData.getContactNumbers().get(numberPosition).setFavorite(!isFavorite);
                } else {
                    recentData.setIsFavorite(!isFavorite);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RECENT_DATA_NULL, "Recent data is null");
            }
            mRecentsPresenter.setRecentData(listPosition, recentData, mDeviceId);
            mPhoneBookPresenter.updatePhoneBookData(favoriteContactData,
                    mDeviceId, !isFavorite);
            notifyDatachanges();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_DATA_NULL, "Recents data is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update favorite list of PhoneBook list.
     * @param listPosition : index of the contact
     * @param numberPosition : index of number in the contact
     * @param favoriteContactData : Instance of FavoriteContactData.
     * @param view : view of the Image.
     */
    private void updateFavouriteContactDetails(int listPosition, int numberPosition,
                                               FavoriteContactData favoriteContactData, View view) {
        TraceLog.entryLog();
        if (favoriteContactData != null && mPhoneBookPresenter != null) {
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_CONTACT_DETAILS_ENTRY,
                    favoriteContactData.getContactNumber(), Log.INFO);
            boolean isFavorite = mPhoneBookPresenter.checkIsFavoriteContact(listPosition,
                    numberPosition, mDeviceId);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_CONTACT_IS_FAV, isFavorite);
            ContactEntry selectedFavorite = mContactEntry;
            if (selectedFavorite != null && selectedFavorite.getContactNumbers() != null
                    && selectedFavorite.getContactNumbers().size() > numberPosition) {
                selectedFavorite.getContactNumbers().get(numberPosition).setFavorite(!isFavorite);
                if (isFavorite) {
                    //if the contact is already added as
                    // favorite,initiate a remove call to the service
                    ArrayList<FavoriteContactData> removeFavList = new ArrayList<>();
                    mPhoneBookPresenter.removeFavoriteContact(favoriteContactData);
                    for (FavoriteContactData favoriteListData : mFavoriteContactsList) {
                        if (favoriteContactData.equals(favoriteListData)) {
                            removeFavList.add(favoriteListData);
                        }
                    }
                    if (!removeFavList.isEmpty()) {
                        mFavoriteContactsList.removeAll(removeFavList);
                    }
                    ((ImageView) view).setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Favorite.IC_FAVORITE_OUTLINE));
                } else {
                    boolean isDuplicate = false;
                    //loop to check if the contact already exist in the current list
                    for (FavoriteContactData favorite : mFavoriteContactsList) {
                        if (favorite != null && favorite.equals(favoriteContactData)) {
                            isDuplicate = true;
                        }
                    }
                    if (!isDuplicate) {
                        //if the contact is not duplicate initiate add call to the service
                        boolean status = mPhoneBookPresenter
                                .addFavoriteContact(favoriteContactData);
                        sLogUtility.info(PhoneHmiLogIds.UPDATE_FAVORITE_STATUS, status);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "updateFAv status: " + status);
                        if (status) {
                            mFavoriteContactsList.add(favoriteContactData);
                            ((ImageView) view).setImageDrawable(PhoneUtilities
                                    .getDrawableResource(mContext, PhoneDrawableConstants.Favorite
                                            .IC_FAVORITE_SELECTED));
                        } else {
                            selectedFavorite.getContactNumbers().get(numberPosition).setFavorite(status);
                            isFavorite = !status;
                            mPhoneBookPresenter.showPopupForFavoriteLimit(mContext);

                        }
                    }
                }
                mPhoneBookPresenter.setContactEntry(listPosition, selectedFavorite, mDeviceId);
                mRecentsPresenter.updateRecentData(favoriteContactData,
                        mDeviceId, !isFavorite);
                notifyDatachanges();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_DATA_NULL,
                        "PhoneBook / favouriteContactData  is null");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONTACT_NULL,
                    "PhoneBook presenter/ favouriteContactData  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to used to set scroll visibility  based on list count.
     */
    private void setScrollVisibility() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SET_SCROLL_VISIBILITY_ENTRY);
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (mScrollBarFragment != null && mScrollBarFragment.isAdded()
                    && mContactNumberList != null) {
                mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                        mContactNumberListAdapter.getItemCount());
                setScrollVisibilityEightPointFourOrTenPointOne();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_SCROLL_FRAGMENT_NULL,
                        "mScrollBarFragment is null");
            }
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            if (mScrollBarFragment != null && mScrollBarFragment.isAdded()
                    && mContactNumberList != null) {
                if (mContactNumberList.size() > PhoneHmiConstants.CONTACT_INFO_LIST_COUNT_TWO) {
                    mScrollBarContainer.setVisibility(View.VISIBLE);
                } else {
                    mScrollBarContainer.setVisibility(View.GONE);
                }
            }
            //CACAQ-9781, scrollbar visibility
            mScrollBarContainer.setVisibility(View.GONE);
        } else {
            if (mListPageScrollerFragment != null && mListPageScrollerFragment.isAdded()
                    && mContactNumberList != null) {
                if (mContactNumberList.size() > PhoneHmiConstants.CONTACT_INFO_LIST_COUNT_TWO) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                } else {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_LIST_PAGE_SCROLLER_FRAGMENT_NULL,
                        "mListPageScrollerFragment is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the maximum count of List.
     */
    private void checkListSize() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_CHECKLIST_SIZE_ENTRY);
        TraceLog.entryLog();
        if (mContactNumberList.size() <= PhoneHmiConstants.MAX_CONTACT_NUM) {
            setListCount(mContactNumberList.size());
        } else {
            setListCount(PhoneHmiConstants.MAX_CONTACT_NUM);
        }
        sLogUtility.info(PhoneHmiLogIds.LIST_COUNT, getListCount(), "ListCount : ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "listCount -: " + getListCount());
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load recent data from the recentsmodel;
     * @param listPosition : index position in list.
     * @param deviceId : device id of the current active phone.
     * @param callType : type of call
     */
    private void loadRecentData(int listPosition, String deviceId, int callType) {
        TraceLog.entryLog();
        if (mRecentsPresenter != null) {

            switch (callType) {
                case CallLog.Calls.INCOMING_TYPE:
                    mRecentData = mRecentsPresenter.getRecentIncomingCallData(listPosition, deviceId);
                    break;
                case CallLog.Calls.MISSED_TYPE:
                    mRecentData = mRecentsPresenter.getRecentMissedCallData(listPosition, deviceId);
                    break;

                case CallLog.Calls.OUTGOING_TYPE:
                    mRecentData = mRecentsPresenter.getRecentOutGoingCallData(listPosition, deviceId);
                    break;
                default:
                    mRecentData = mRecentsPresenter.getRecentData(listPosition, deviceId);
                    break;

            }
            if (mRecentData != null) {
                mMarketType = mRecentsPresenter.getMarketArea();
                String contactName = mRecentData.getRecentContactName();
                String recentContactName = PhoneUtilities.getContactNameFromRegion(
                        mMarketType, contactName);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.RECENT_CONTACT_NAME,
                        recentContactName, Log.INFO);
                String recentCallType = mRecentData.getRecentCallType();
                sLogUtility.info(PhoneHmiLogIds.RECENT_CALL_TYPE, recentCallType);
                String recentContactCount = mRecentData.getRecentCallLogCount();
                sLogUtility.info(PhoneHmiLogIds.RECENT_CONTACT_COUNT, recentContactCount);
                String recentContactId = mRecentData.getRecentContactId();
                sLogUtility.info(PhoneHmiLogIds.RECENT_CONTACT_ID, recentContactId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactId: " + recentContactId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentCallType: " + recentCallType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "recentContactCount: " + recentContactCount);

                mContactName = recentContactName;
                mContactNumberList = mRecentData.getContactNumbers();
                //CACDF-126552 : fix for Star icon not updating properly.
                mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                        PhoneHmiConstants.DEFAULT_PROFILE_ID);
                for (ContactNumber contactNumber : mContactNumberList) {
                    if (mFavoriteContactsList.size() != PhoneHmiConstants.CONSTANT_ZERO) {
                        for (FavoriteContactData favoriteContactData : mFavoriteContactsList) {
                            // Comparing recent data numbers with fav list
                            if (favoriteContactData.getContactNumber().equals(contactNumber.getNumber())
                                    && contactNumber.getType() == favoriteContactData.getContactType()
                                    && mRecentData.getContactId() == favoriteContactData.getContactId()) {
                                contactNumber.setFavorite(true);
                                sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAG_SET_FAV_STATUS_TRUE);
                                sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_RECENT_FAVORITE_DATA_NUMBER,
                                        String.valueOf(mContactNumberList.indexOf(contactNumber)));
                                break;
                            } else {
                                contactNumber.setFavorite(false);
                            }
                        }
                    } else {
                        contactNumber.setFavorite(false);
                    }
                }
                setListCount(mContactNumberList.size());
                mContactId = mRecentData.getContactId();
                sLogUtility.info(PhoneHmiLogIds.CONTACT_ID, mContactId, "mContactId-: ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId:- " + mContactId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RECENT_DATA_NULL, "Recent data null:");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load contact data
     * @param listPosition : index position in list.
     * @param deviceId : device id of the current active phone.
     */
    private void loadContactData(int listPosition, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_LOAD_CONTACT_DATA_ENTRY);
        if (mPhoneBookPresenter != null) {
            mContactEntry = mPhoneBookPresenter.getContactEntry(listPosition, deviceId);
            mFavoriteListCount  = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID).size();
            if (mContactEntry != null) {
                mMarketType = mPhoneBookPresenter.getMarketArea();
                String name = PhoneUtilities.getDisplayNameFromRegion(
                        mMarketType, mContactEntry.getContactName().getGivenName(),
                        mContactEntry.getContactName().getFamilyName());
                if (name != null) {
                    if (name.trim().length() == PhoneHmiConstants.START_POSITION
                            && !mContactEntry.getContactNumbers()
                            .isEmpty() && mContactEntry.getContactNumbers()
                            .get(PhoneHmiConstants.START_POSITION) != null) {
                        name = mContactEntry.getContactNumbers()
                                .get(PhoneHmiConstants.START_POSITION).getNumber();
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.NOT_FOUND_FOR,
                                name + "Name not found for ", Log.WARN);
                        TraceLog.log(PhoneHmiConstants.TAG, "Name not found for " + name);
                    }

                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CONTACT_NAME, name, Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact name: " + name);
                    mContactName = name;
                    mContactNumberList = mContactEntry.getContactNumbers();
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.LOAD_CONTACT_NUMBER_LIST,
                            "mContactNumberList : " + mContactNumberList.toString(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mContactNumberList : " + mContactNumberList.toString());
                    setListCount(mContactNumberList.size());
                }
                mContactId = mContactEntry.getContactId();
                sLogUtility.info(PhoneHmiLogIds.CONTACT_ID, mContactId, "mContactId-: ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId:- " + mContactId);

            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NULL, "mPhoneBookPresenter is null ");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneBookPresenter is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting contact image.
     */
    private void setContactImage() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_SET_CONTACT_IMAGE_ENTRY);
        TraceLog.entryLog();
        Bitmap bitmap;
        bitmap = PhoneUtilities.getContactImage(getContext(), mContactId);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_ID, mContactId, "mContactId--: ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactId:-- " + mContactId);

        if (bitmap != null) {
            mImgContactImage.setImageBitmap(bitmap);
        } else {
            mImgContactImage.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.CONTACT_INFO_IMAGE));
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_BITMAP_NULL,
                    " Bitmap value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to process dial.
     * @param dialNumber : dial number.
     */
    private void processDial(String dialNumber) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_PROCESS_DIAL_ENTRY);
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            mCallDetailsPresenter.processDial(mContext, mDeviceId, dialNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_NULL, "mCallDetailsPresenter is null");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mCallDetailsPresenter is null");
        }
        TraceLog.exitLog();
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
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_HANDLE_ON_RESUME_ENTRY);
        TraceLog.entryLog();
        Runnable runnable = new TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }


    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mFragmentLog.logOnAttach();
        if (context instanceof BaseActivity) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_ATTACH_VALID_CONTEXT);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mBaseActivityContext = context;
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_ATTACH_INVALID_CONTEXT);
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
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION, e.getMessage());
        }

    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for ContactInfoFragment instance
         */
        private final WeakReference<ContactInfoFragment> mContactInfoFragment;

        /**
         * @brief Constructor
         * @param contactInfoFragment : ContactInfoFragment instance
         */
        public OnResumeHandler(ContactInfoFragment contactInfoFragment) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ON_RESUME_HANDLER_ENTRY);
            mContactInfoFragment = new WeakReference<>(contactInfoFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_HANDLE_MESSAGE_ENTRY);
            TraceLog.entryLog();
            ContactInfoFragment contactInfoFragmentInstance = mContactInfoFragment.get();
            if (contactInfoFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "contactInfoFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMEMNT_HANDLE_MESSAGE_INSTANCE_IS_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                contactInfoFragmentInstance.handleOnResume();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_HANDLE_MESSAGE_UNHANDLED_TYPE);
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
            sLogUtility.info(PhoneHmiLogIds
                    .CONTACT_INFO_FRAGMENT_TIMER_HANDLER_ON_RESUME_RUN_TRIGGERED_AFTER_RESUME_HANDLER_TIME_OUT);
            if (mPhoneBookPresenter != null) {
                mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            }
            checkTowingAssistEnabled();
            if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                mEntryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
            }
            if (getUserVisibleHint() && isResumed()) {
                if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                    mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO);
                    mStatusBarManager.setStatusBarVisibility();
                } else {
                    sLogUtility.warn(PhoneHmiLogIds
                            .CONTACT_INFO_FRAGMEMNT_RUN_PHONE_BOOK_PRESENTER_OR_STATUS_BAR_MANAGER_IS_NULL);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
                }
                if (getFragmentManager() != null) {
                    Fragment dialogFragment = getFragmentManager()
                            .findFragmentByTag(PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                    if (dialogFragment != null) {
                        setIsShowing(true);
                        mPhoneBookPresenter.setContactListFragmentDisplayStatus(false);
                        mRecentsPresenter.setRecentListFragmentDisplayStatus(false);
                    }
                } else {
                    sLogUtility.warn(PhoneHmiLogIds
                            .CONTACT_INFO_FRAGMEMNT_RUN_GET_FRAGMENT_MANAGER_IS_NULL);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " getFragmentManager() is null");
                }
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize :Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds
                .CIF_CALL_LIST_FRAGMENT_ON_SCROLL_LEFT, "ContactInfo onScrollLeft stepSize: "
                + stepSize);
        if (isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            sLogUtility.warn(PhoneHmiLogIds.ONSCROLL_LEFT, stepSize, "onScrollLeft");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
            changeListItemPositionUp(stepSize);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactInfo not Active");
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
        sLogUtility.info(PhoneHmiLogIds
                .CIF_CALL_LIST_FRAGMENT_ON_SCROLL_RIGHT, "ContactInfo onScrollRight stepSize: "
                + stepSize);
        if (isShowing()) {
            sLogUtility.info(PhoneHmiLogIds.CIF_ONSCROLL_RIGHT, stepSize, "ContactInfo onScrollRight"
                    + stepSize);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CIFonScrollRight" + stepSize);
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
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactInfo not active:");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_BROWSE_ENTER_TRIGGERED);
        if (isShowing() && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            if (mContactNumberListAdapter != null && (mContactNumberListAdapter.getAdapterDialStatus()
                    || mContactNumberListAdapter.getEntryType()
                    .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY))) {
                View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
                mContactNumberListAdapter.onContactInfoItemClicked(itemView, mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CIF_OBE_MCNTCT_NMBR_LIST_ADPTR_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONTACT_NUMBER_LIST_ADAPTER_NULL,
                    "mContactNumberListAdapter Is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        sLogUtility.info(PhoneHmiLogIds.CIF_IS_SHOWING, mIsShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CIFisShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        sLogUtility.info(PhoneHmiLogIds.CIF_SET_SHOWING, isShowing, "setIsShowing:");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CIFsetIsShowing:" + isShowing);
        this.mIsShowing = isShowing;
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mContactNumberListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "current position");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position" + mSelectedItemPosition);
            mIsFirstTimeScrolled = true;
            mContactNumberRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mContactNumberRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mContactNumberListAdapter.updateSelectedListItemPosition(mSelectedItemPosition);
                }
            });
            sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "Current Position");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current position" + mSelectedItemPosition);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED, "List item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mContactNumberListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            mContactNumberRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mContactNumberRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mContactNumberListAdapter.updateSelectedListItemPosition(mSelectedItemPosition);
                }
            });
            sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "current position-:");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position-" + mSelectedItemPosition);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED, "list Item selection not updated");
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
            sLogUtility.warn(PhoneHmiLogIds.POSITION, mSelectedItemPosition, "Position");
        }
    }

    /**
     * @brief This is an Interface class used to set contact list display status.
     */
    public interface IContactListViewListener {

        /**
         * @brief Method to set contact list display status.
         * @param status : contact list display status.
         */
        void onDisplayContactList(boolean status);
    }

    /**
     * @brief This is an Interface class used to set recent list display status.
     */
    public interface IRecentListViewListener {

        /**
         * @brief Method to set recent list display status.
         * @param status : recent list display status.
         */
        void onDisplayRecentList(boolean status);
    }

    /**
     * @brief This method invoked when the list has been scrolled for eight point four and Ten Point One variant
     * */
    private void setScrollVisibilityEightPointFourOrTenPointOne() {
        TraceLog.entryLog();
        if (mScrollBarFragment != null && mScrollBarFragment.isAdded() && mContactNumberRecyclerView != null) {
            ContactNumberListAdapter contactNumberListAdapter = (ContactNumberListAdapter) mContactNumberRecyclerView
                    .getAdapter();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "firstComplVisile  : "
                    + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition()
                    + " LastComplVisile : "
                    + mLinearLayoutManager.findLastCompletelyVisibleItemPosition());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "adapterItemCount  : "
                    + contactNumberListAdapter.getItemCount()
                    + " linearLayoutManager: " + mLinearLayoutManager.toString());
            if ((mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() == PhoneHmiConstants.DEFAULT_ZERO)
                    && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                    == (contactNumberListAdapter.getItemCount() - PhoneHmiConstants.DEFAULT_ONE))) {
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST_NULL,
                        contactNumberListAdapter.getItemCount());
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(false);
            } else if ((mLinearLayoutManager.findFirstCompletelyVisibleItemPosition()
                    == PhoneHmiConstants.INVALID_POSITION)
                    && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                    == PhoneHmiConstants.INVALID_POSITION)) {
                //when there is no item in the list.
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(false);
            } else {
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(true);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to to get the widget Id
     * @return int : Widget Id retrieved through intent
     */
    private int getWidgetId() {
        TraceLog.entryLog();
        Bundle extras = this.getArguments();
        int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (extras != null) {
            shortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut Id is  : " + shortcutId);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_SHORTCUT_ID, shortcutId);
        TraceLog.exitLog();
        return shortcutId;
    }

    /**
     * @brief Method to set Activity result to launcher.
     */
    private void setActivityResult() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_SET_ACTIVITY_RESULT_CALLED);
        if (getActivity() != null) {
            Intent resultValue = new Intent();
            resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
            getActivity().setResult(Activity.RESULT_OK, resultValue);
            getActivity().finish();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_INFO_SET_ACTIVITY_RESULT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " getActivity returned null value");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     * @param dialog : The dialog that was dismissed will be passed into the method
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_LAST_ACTIVE_TAB_ON_DISMISS, mEntryType);
        /* CACDF-118200:Fix added to avoid showing empty contactInfo screen.Last active screen is set to
        contacts/recent/un-favorite when contactInfo screen is dismissed of corresponding screens*/
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY.equals(mEntryType)) {
            mRecentsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
        } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY.equals(mEntryType)) {
            mPhoneBookPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
        } else {
            //Do nothing
        }
    }
}
