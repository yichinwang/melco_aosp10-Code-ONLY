/**
 * @file      ContactListFragmentWithConstantSearch.java
 * @brief     Fragment class used to show contact list in 8.4' & 10.1' devices, SID : Phonebook_Data_8.4
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.HiddenAbcJumpManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapterWithConstantSearch;
import com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler.GenericClickData;
import com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler.GenericClickHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler.IClickHandlerInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;


/**
 * @brief Class used to show contact list in 8.4' & 10.1' devices.
 */
public class ContactListFragmentWithConstantSearch extends Fragment implements
        IContactListItemListener, ScrollBarFragment.ScrollFragmentInteractionListener, IHardControlsView,
        IBasePager, IWidgetEntryActionListener, ICallDetailsView, IDriverDistractionView,
        IRootUpdater, View.OnClickListener, AbcJumpKeyboardDialogFragment.KeyboardChangeListener,
        AbcJumpKeyboardDialogFragment.KeyboardDialogDissmissListener, IBackPressView,
        SearchFragment.SearchKeyboardDialogDissmissListener, IHiddenAbcJumpListener, IContactInfoCloseDialogue,
        IClickHandlerInterface<GenericClickData<Integer, String>>, ITopActivityChangeListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Integer constants to to hold back key subscription delay.
     */
    public static final int BACK_KEY_SUBSCRIPTION_DELAY = 100;

    /**
     * Variable for fragment tag
     */
    private static final String KEY_BOARD_DIALOG = "keyboard_dialog_fragment";

    /**
     * Constants for generic click handling
     */
    private static final int CLICK_LIST_ITEM = 100;
    private static final int CLICK_SEARCH_LIST_ITEM = 101;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Instance of ScrollBarFragment.
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Member for the Recycler view to implement contact list
     */
    private FastScrollRecyclerView mContactListView;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store the active status.
     */
    private boolean mIsDialEnable = true;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Integer variable for storing contacts count.
     */
    private int mContactsCount;

    /**
     * Instance of ContactExpandableListAdapter class.
     */
    private ContactListAdapterWithConstantSearch mContactAdapter;

    /**
     * Device id of active phone
     */
    private String mDeviceId;

    /**
     * Variable to store adapter item count.
     */
    private int mListCount;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store object of root relative layout of searchView.
     */
    private RelativeLayout mSearchRelativeLayout;

    /**
     * Variable to store object of ABC layout
     */
    private RelativeLayout mAbcParentLayout;

    /**
     * Variable to store object of SearchBar layout
     */
    private RelativeLayout mSearchBarLayout;

    /**
     * Variable to store object of no contacts layout
     */
    private LinearLayout mNoContactsParentLayout;

    /**
     * Variable to store object of No contacts text
     */
    private TextView mNoContactsTextview;

    /**
     * Variable to store entry type.
     */
    private String mEntryType;

    /**
     * Integer variable for storing search list count.
     */
    private int mSearchResultCount;

    /**
     * Integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Stores screen Id for identifying entry type.
     */
    private int mScreenId;

    /**
     * Stores emergency number.
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of IWidgetEntryActionListener.
     */
    private IWidgetEntryActionListener mWidgetEntryActionListener;

    /**
     * Instance of FragmentLog.
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Keep the abcChar list returned from service.
     */
    private List<AbcSectionIndex> mAbcSectionIndexList;

    /**
     * Instance of to hide SearchLayout.
     */
    private ConstraintLayout mSearchBarConstraintLayout;

    /**
     * Flag for  abc button clicked.
     */
    private boolean mIsAbcClicked = false;

    /**
     * Flag for  search button clicked.
     */
    private boolean mIsSearchBtnClicked = false;

    /**
     * Variable to store Instance of HiddenAbcJumpManager.
     */
    private HiddenAbcJumpManager mHiddenAbcJumpManager;

    /**
     * Variable to take only first hit on search dialog dismiss
     */
    private boolean mOnSearchDialogDismissHitExecutedOnce = false;

    /**
     * Variable to take only first hit on adc jump dialog dismiss
     */
    private boolean mOnAbcDialogDismissHitExecutedOnce = false;

    /**
     * Variable to check whether have back button or not
     */
    private boolean mIsContactListFragmentHaveBackButton = false;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Variable to store fast scroll status of recyclerview.
     */
    private boolean mIsFastScrollingStatus = false;

    /**
     * Variable to store fragment visible status
     */
    private boolean mIsFragmentVisible = true;

    /**
     * Instance of Handler.
     */
    private Handler mBackKeyHandler = new Handler();

    /**
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;

    /**
     * Instance of parent LayoutView.
     */
    private View mParentLayoutView;
    private ImageView mWidgetImageButtonBack;
    private TextView mWidgetTextHeaderViewName;
    private RelativeLayout mWidgetBackButtonLayout;

    /**
     * Variable to store #GenericClickHandler instance
     */
    private GenericClickHandler<GenericClickData<Integer, String>> mGenericClickHandler = new GenericClickHandler<>();

    /**
     * Instance of OnGlobalLayoutListener to observe the size change of the fragment.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mFragmentSizeChangeListener;

    /**
     * Instance of OnScrollListener.
     */
    private final RecyclerView.OnScrollListener mScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
            super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
            //CACDF-32620 - Function to update the up/down arrow buttons
            if (mContactAdapter != null) {
                //getting last visible item position to show letter popup
                mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrolled position:" + mScrolledPosition);
                sLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition);
                mDisplacement = mScrollBarFragment.onScrollComplete(mContactListView);
                mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager, mContactAdapter.getItemCount());
                if (mIsFastScrollingStatus) {
                    showLetterPopup(PhoneUtilities.getSectionName(mScrolledPosition, mContactAdapter));
                }
                // CACDF-115379 : checking 1st visible item and tune knob selected item for resetting any scroll
                // happen  rather than tune knob
                if (mLinearLayoutManager.findFirstVisibleItemPosition() != mSelectedItemPosition) {
                    mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                    mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
                    sLogUtility.info(PhoneHmiLogIds.CLFWSC_TUNE_KNOB_POSITION_RESET_TO_INVALID);
                }
            }
        }
    };

    /**
     * @brief Constructor used to set ContactListFragment values.
     */
    public ContactListFragmentWithConstantSearch() {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                ContactListFragmentWithConstantSearch.class.getSimpleName());
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(getContext());
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mOnResumeHandler = new OnResumeHandler(this);
        mHiddenAbcJumpManager = new HiddenAbcJumpManager(this);
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        TraceLog.exitLog();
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
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mContext = getContext();
        mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
        Bundle arguments = getArguments();
        if (arguments != null && arguments.containsKey(PhoneHmiConstants
                .KEY_BUNDLE_ENTRY_TYPE)) {
            mEntryType = arguments.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onCreateView entry" + mEntryType);

        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        /*set shortcut list to check shortcut added number in contact info */
        mPhoneBookPresenter.setShortcutContactList(mDeviceId);
        mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
            mParentLayoutView = inflater.inflate(R.layout.fragment_contact_list_full_screen, container, false);
            mContactListView = mParentLayoutView.findViewById(R.id
                    .recycler_view_contact_list);
            mIsContactListFragmentHaveBackButton = true;
            mWidgetImageButtonBack = mParentLayoutView.findViewById(R.id.image_button_widget_phone_back);
            mWidgetTextHeaderViewName = mParentLayoutView.findViewById(R.id.text_view_widget_phone_title);
            mWidgetBackButtonLayout = mParentLayoutView.findViewById(R.id.relative_layout_back_button);
            //CACAQ-5197
            setWidgetActionBarViews(mParentLayoutView);
            // Back hk impl
            handleBackHkSubscription(true);
            // CACDF-46635 : Obtaining deviceId passed through intent/bundle
            // and fetching contact count based on that device id,
            // if the contact list is launched from Add favourite page.
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)
                    && arguments != null && arguments.containsKey(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID)) {
                mDeviceId = arguments.getString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID);
                mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);

            }
        } else {
            mParentLayoutView = inflater.inflate(R.layout.fragment_contact_list_constant_search, container, false);
            mContactListView = mParentLayoutView.findViewById(R.id.recycler_view_contact_list);
            mIsContactListFragmentHaveBackButton = false;
        }
        mContext = mParentLayoutView.getContext();
        mLinearLayoutManager = new LinearLayoutManager(mContext);
        mContactListView.setLayoutManager(mLinearLayoutManager);
        RelativeLayout searchListLayout = mParentLayoutView.findViewById(R.id.relative_layout_search_list_item);
        TextView searchHintTextview = mParentLayoutView.findViewById(R.id.text_view_search_hint);
        if (searchListLayout != null) {
            searchListLayout.setOnClickListener(this);
            setSearchItemView(searchListLayout, mContactsCount);
        }
        if (searchHintTextview != null) {
            searchHintTextview.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PhoneBookScreen.SEARCH));
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_HINT_TEXT_VIEW_NULL);
        }
        mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();
        mAbcParentLayout = mParentLayoutView.findViewById(R.id.relative_layout_abc_jump);
        mSearchBarLayout = mParentLayoutView.findViewById(R.id.relative_layout_search_list_item);
        mNoContactsParentLayout = mParentLayoutView.findViewById(R.id.linear_layout_no_contacts);
        TextView abcTextview = mParentLayoutView.findViewById(R.id.text_view_abc_const);
        mNoContactsTextview = mParentLayoutView.findViewById(R.id.text_view_no_contacts);
        mSearchBarConstraintLayout = mParentLayoutView.findViewById(R.id.search_bar_main_parent);
        if (abcTextview != null) {
            abcTextview.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_BOOK_ABC_JUMP));
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_ABC_TEXT_VIEW_NULL);
        }
        if (mAbcParentLayout != null) {
            mAbcParentLayout.setOnClickListener(this);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_ABC_PARENT_LAYOUT_NULL);
        }
        mNoContactsTextview.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PhoneBookScreen.NO_CONTACTS_AVAILABLE));
        mNoContactsTextview.setVisibility(View.GONE);
        mNoContactsParentLayout.setVisibility(View.GONE);
        if (mContactsCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            mNoContactsParentLayout.setVisibility(View.VISIBLE);
            mNoContactsTextview.setVisibility(View.VISIBLE);
        } else {
            mNoContactsParentLayout.setVisibility(View.GONE);
        }
        if (null == mContactListView.getAdapter()) {
            mContactAdapter = new ContactListAdapterWithConstantSearch(getContext(),
                    this,
                    mContactsCount, mEntryType,
                    mScreenId);
            mContactListView.setAdapter(mContactAdapter);
        }
        mPhoneBookPresenter.addContactListViewListener(new ContactInfoFragment.IContactListViewListener() {
            @Override
            public void onDisplayContactList(boolean status) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onDisplayContactList : " + status);
                if (status) {
                    //CACDF-139371 Subscription issue fix
                    registerForBackKey(true);
                }
                setIsShowing(status);

            }
        });
        mRecentsPresenter.addRecentListViewListener(new ContactInfoFragment.IRecentListViewListener() {
            @Override
            public void onDisplayRecentList(boolean status) {
                setIsShowing(status);
            }
        });
        setActiveStatus(true);
        mScrollBarFragment = new ScrollBarFragment();
        getChildFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_contact_list_scroll_container,
                        mScrollBarFragment).commit();
        mDeviceDetailsPresenter.addTopActivityChangeListener(this);
        mScrollBarFragment.addScrollFragmentInteractionListener(this);
        mContactListView.setFastScrollEnabled(false);
        initializeScrollBar();
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mContactListView.addOnScrollListener(mScrollListener);
        mCallDetailsPresenter.addView(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        //CACDF-59377 This listener should be added in onCreateView otherwise tune knob scroll will
        // not work in case of widget/shortcut in 8.4/10.1L screens.
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        handleAbcButtonVisibility();
        handleSearchBarVisibility();
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
        return mParentLayoutView;
    }

    /**
     * @brief Mehod to handle back HK sub.
     * @param doRegister : true - subscribe
     *                    false - unSubscribe
     */
    private void registerForBackKey(boolean doRegister) {
        TraceLog.entryLog();
        if (mBackKeyHandler == null) {
            mBackKeyHandler = new Handler();
        }
        mBackKeyHandler.postDelayed(() -> handleBackHkSubscription(doRegister),
                BACK_KEY_SUBSCRIPTION_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Mehod to handle back HK sub and unSub
     * @param doSubscribe : true - subscribe
     *                    false - unSubscribe
     */
    private void handleBackHkSubscription(boolean doSubscribe) {
        TraceLog.entryLog();
        //CACDF-139371 Subscription issue fix
        if (mBackKeyHandler != null) {
            mBackKeyHandler.removeCallbacksAndMessages(null);
        }
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SUBSCRIBE_BACK_HK, doSubscribe);
        if (mIsContactListFragmentHaveBackButton) {
            if (doSubscribe) {
                mPhoneBookPresenter.addBackPressListener(this);
                mPhoneBookPresenter.subscribeBackButtonHk();
            } else {
                mPhoneBookPresenter.removeBackPressListener(this);
                mPhoneBookPresenter.unSubscribeBackButtonHk();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set visibility of up/down arrow buttons
     */
    private void setScrollButtonsVisibility() {
        TraceLog.entryLog();
        if (mScrollBarFragment != null && mScrollBarFragment.isAdded() && mContactListView != null) {
            ContactListAdapterWithConstantSearch contactListAdapterWithConstantSearch =
                    (ContactListAdapterWithConstantSearch) mContactListView.getAdapter();
            if (contactListAdapterWithConstantSearch != null
                    && contactListAdapterWithConstantSearch.getItemCount()
                    > PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_FOUR) {
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(true);
            } else {
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param view : Instance of view.
     * @brief Method to set widget action views.
     */
    private void setWidgetActionBarViews(View view) {
        if (view != null) {
            String textEntry = PhoneHmiConstants.EMPTY_CONTACT_NAME;
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
                textEntry = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_SELECT);
            } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)) {
                textEntry = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_SELECT);
            } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                textEntry = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.CONTACTS_SELECT);
            } else {
                //Do Nothing
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "objects  " + mWidgetBackButtonLayout
                    + " im " + mWidgetImageButtonBack + " header " + mWidgetTextHeaderViewName);
            if (mWidgetBackButtonLayout != null && mWidgetImageButtonBack != null
                    && mWidgetTextHeaderViewName != null) {
                mWidgetTextHeaderViewName.setText(textEntry);
                mWidgetBackButtonLayout.setOnClickListener(this);
                mWidgetImageButtonBack.setVisibility(View.VISIBLE);
                mWidgetBackButtonLayout.setVisibility(View.VISIBLE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "objects  null");
            }
        } else {
            TraceLog.qLog(Log.ERROR, PhoneHmiConstants.TAG, "view is null");
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_CONST_SEARCH_SET_ACTION_BAR_VIEW_IS_NULL);
        }
    }

    /**
     * @brief Overridden function called when the fragment is visibility changes
     * @param isVisibleToUser : visible status true - visible, false - not
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        mIsFragmentVisible = isVisibleToUser;
    }

    /**
     * @brief Overridden function called when the fragment is resumed from pause.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        mGenericClickHandler.registerClickHandlerInterface(this);

        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_CAMERA_OPENED_STATUS,
                mIsCameraOpened);

        if (!mIsCameraOpened) {
            /*Fix for CACDF-6634 Start*/
            mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
            /*Fix for CACDF-6634 End*/
            initializeScrollBar();
        } else {
            mIsAbcClicked = false;
            mIsSearchBtnClicked = false;
            if (mPhoneBookPresenter != null) {
                mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "  mPhoneBookPresenter is null");
            }
            if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                mEntryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
                mContactAdapter.setEntryType(mEntryType);
            }
            if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
                setIsShowing(true);
            } else {
                if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        == PhoneHmiConstants.TAB_ID_CONTACTS_EPF) {
                    // screen visible status set to true when phone book tab is visible.
                    setIsShowing(true);
                }
            }
        }

        mIsCameraOpened = false;
    }

    /**
     * @brief Overridden function called when the view is clicked.
     * @param view : Represents view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        //CACDF-120081 : forwarding click event to a generic class to
        // avoid overlapping screens on multiple touch.
        if (view != null) {
            mGenericClickHandler.clickHandler(view.getId(), null);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_CLICK_VIEW_IS_NULL);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to handle ABC button click.
     */
    private void handleAbcButtonClick() {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null) {
            //fix for CACDF-34434 : Driver distraction is not valid in case of ABC jump.
            mAbcSectionIndexList = mPhoneBookPresenter.getAbcSectionIndex(mDeviceId);
            if (mAbcSectionIndexList != null) {
                ArrayList<String> abcList = new ArrayList<>(mPhoneBookPresenter
                        .getAbcCharactersList(mDeviceId));
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isAbcJumpClicked :-" + mPhoneBookPresenter.isAbcJumpClicked());
                sLogUtility.warn(PhoneHmiLogIds
                                .CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_ICLICKED,
                        mPhoneBookPresenter.isAbcJumpClicked());
                displayAbcKeyBoard(abcList);
                //canceling the contact item highlight.
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                if (mContactAdapter != null) {
                    mContactAdapter.invalidateItemView();
                }
            } else {
                TraceLog.log(Log.ERROR, PhoneHmiConstants.TAG, "mAbcCharList is null");
                sLogUtility.warn(PhoneHmiLogIds
                        .CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_CLICK_SECTION_INDEX_LIST_IS_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_SEARCH_HANDLE_ABC_BUTTON_CLICK_PB_PRESENTER_IS_NULL);
        }
    }

    /**
     * @brief : Method to load ABC keyboardDialog
     * @param abcList : abcList
     */
    private void displayAbcKeyBoard(ArrayList<String> abcList) {
        if (!mPhoneBookPresenter.isAbcJumpClicked()) {
            AbcJumpKeyboardDialogFragment abcJumpKeyboardDialogFragment;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "isAbcJumpClicked -:" + mPhoneBookPresenter.isAbcJumpClicked());
            mPhoneBookPresenter.setAbcJumpClickStatus(true);
            abcJumpKeyboardDialogFragment = new AbcJumpKeyboardDialogFragment();
            abcJumpKeyboardDialogFragment.setKeyboardChangeListener(this);
            abcJumpKeyboardDialogFragment.setDialogDismissListener(this);
            Bundle abcDataBundle = new Bundle();
            abcDataBundle.putStringArrayList((PhoneHmiConstants
                    .PHONE_TEXTVIEW_ABC_CHAR_LIST_NAME), abcList);
            abcDataBundle.putString(PhoneHmiConstants.KEY_DEVICE_ID, mDeviceId);
            abcJumpKeyboardDialogFragment.setArguments(abcDataBundle);
            getChildFragmentManager().beginTransaction().add(abcJumpKeyboardDialogFragment,
                    "keyboard_dialog_fragment").commit();
        }

    }

    /**
     * @brief Method to set IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    public void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        TraceLog.entryLog();
        this.mWidgetEntryActionListener = widgetEntryActionListener;
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param marketType : market type.
     */
    public void setChangedMarketType(int marketType) {
        TraceLog.entryLog();
        if (mContactAdapter != null) {
            mContactAdapter.setChangedMarketType(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLFWCS_SCMT_MCTADAPTER_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CLFWCS is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_UPDATE_SCREEN_IN_HANDLER);
        NotifyRunnable updateListThread = new NotifyRunnable();
        mHandler.post(updateListThread);
        TraceLog.entryLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        setIsShowing(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mDeviceDetailsPresenter.removeTopActivityChangeListener(this);
        mCallDetailsPresenter.removeView(this);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.removeContactListViewListener();
        }
        if (mRecentsPresenter != null) {
            mRecentsPresenter.removeRecentListViewListener();
        }
        if (mContactListView != null) {
            mContactListView.clearOnScrollListeners();
        }
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.removeContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        //CACDF-110306 setting frgment visbility based on viewpager page select/unselect
        mIsFragmentVisible = true;
        initializeScrollBar();
        mIsAbcClicked = false;
        mIsSearchBtnClicked = false;
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_PAGE_SELECTED_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        setIsShowing(true);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        mIsFirstTimeScrolled = false;
        updateContactsList();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();

        //CACDF-110306 disabling fast scroll to avoid leter popup on page unselect
        mIsFastScrollingStatus = false;
        //CACDF-110306 setting frgment visbility based on viewpager page select/unselect
        mIsFragmentVisible = false;
        if (mScrollBarFragment != null) {
            mScrollBarFragment.hideLetterPopup(true);
        }
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_PAGE_UNSELECTED_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        setIsShowing(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        setContactListPosition(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        handleBackHkSubscription(false);
        mFragmentLog.logOnPause();
        setIsShowing(false);
        mGenericClickHandler.unRegisterClickHandlerInterface();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE) != null
                && (getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)
                || getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)
                || getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY))) {
            getArguments().clear();
            mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
            mContactAdapter.setEntryType(mEntryType);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the fragment is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactEntry(int index, String deviceId) {
        return mPhoneBookPresenter.getContactEntry(index, mDeviceId);
    }

    /**
     * @brief Method used for getting contact list count.
     * @return int : Returns the contact list count
     */
    @Override
    public int getContactsListCount() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_GET_CONTACT_LIST_COUNT_TRIGGERED);
        TraceLog.exitLog();
        return mPhoneBookPresenter.getContactsListCount(mDeviceId);
    }

    /**
     * @brief Method used to load fragment on contact item click.
     * @param position : position in the list.
     * @param deviceId : device id of the active phone.
     */
    @Override
    public void onItemClicked(int position, String deviceId) {
        TraceLog.entryLog();
        //CACDF-120081 : forwarding click event to a generic class to
        // avoid overlapping screens on multiple touch.
        GenericClickData<Integer, String> clickData = new GenericClickData<>(position, deviceId);
        mGenericClickHandler.clickHandler(CLICK_LIST_ITEM, clickData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dial on favorite item click.
     * @param position : position in the list.
     */
    @Override
    public void onFavoriteItemClicked(int position) {
        //Do Nothing
    }

    /**
     * @brief Method used to load fragment on search list item click.
     */
    @Override
    public void onSearchItemClicked(View view) {
        TraceLog.entryLog();
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        sLogUtility.info(PhoneHmiLogIds.DD_JUDGEMENT_STATE, mDdJudgementState, "mDdJudgementState_");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState_" + mDdJudgementState);
        if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            mDriverDistractionPresenter.playRejectionTone();
            showDdlLockoutPopup();
        } else {
            if (!mIsSearchBtnClicked) { //Multiple instance of fragment is being avoided here with the help of boolean
                mIsSearchBtnClicked = true;
                SearchFragment searchFragment = new SearchFragment();
                searchFragment.setDialogDismissListener(this);
                Fragment fragment = getChildFragmentManager().findFragmentByTag(KEY_BOARD_DIALOG);
                if (fragment == null) {
                    getChildFragmentManager().beginTransaction().add(searchFragment,
                            KEY_BOARD_DIALOG).commit();
                    //canceling the contact item highlight.
                    mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                    if (mContactAdapter != null) {
                        mContactAdapter.invalidateItemView();
                    }
                }

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show warning popup when user clicks on add device button .
     */
    private void showDdlLockoutPopup() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DriverDistractionLockPopupHandler showPopup");
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_DD_POPUP_SHOW);
        DriverDistractionLockPopupHandler ddlPopupHandler
                = new DriverDistractionLockPopupHandler(mContext);
        ddlPopupHandler.showPopup(null);
    }

    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getSearchData(int index) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_GET_SEARCH_DATA_TRIGGERED);
        TraceLog.exitLog();
        return mPhoneBookPresenter.getSearchData(index);
    }

    /**
     * @brief Method used to clear search results.
     */
    @Override
    public void onClearResultsButtonClicked() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_CLEAR_RESULT_TRIGGERED);
        mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     * @param contactPosition : Represents the contact entry position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition, int contactPosition) {
        TraceLog.entryLog();
        //CACDF-120081 : forwarding click event to a generic class to
        // avoid overlapping screens on multiple touch.
        GenericClickData<Integer, String> clickData = new GenericClickData<>(listPosition, null);
        mGenericClickHandler.clickHandler(CLICK_SEARCH_LIST_ITEM, clickData);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param position : current position.
     */
    @Override
    public void onTouch(int position) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_ON_TOUCH, "onTouch position: "
                + position);
        mSelectedItemPosition = position;
        TraceLog.entryLog();
    }

    /**
     * @brief This method is invoked when emergency item is clicked.
     */
    @Override
    public void onEmergencyClicked() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String number = mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX);
            if (number != null && !number.isEmpty()) {
                sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER, number, "emergency number");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number" + number);
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                mCallDetailsPresenter.dial(number, mDeviceId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_IS_EMPTY, "emergency number is empty");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_LIST_IS_EMPTY, "Emergency number list is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when emergency setting is clicked.
     */
    @Override
    public void onEmergencySettingsClicked() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_EMERGENCY_SETTINGS_TRIGGERED);
        mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                .EMERGENCY_NUMBER_INDEX, mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when tow item is clicked.
     */
    @Override
    public void onTowClicked() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String number = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (number != null && !number.isEmpty()) {
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                mCallDetailsPresenter.dial(number, mDeviceId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.TOW_NUMBER_IS_EMPTY, "contactlistfragment tow number is empty");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_LIST_IS_EMPTY,
                    "contactlistfragment Emergency Number List is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when tow setting is clicked.
     */
    @Override
    public void onTowSettingsClicked() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_SETTINGS_TRIGGERED);
        mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                .TOWING_NUMBER_INDEX, mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set searchItemView
     * @param searchItemView : search item view.
     *
     */
    @Override
    public void setSearchItemView(RelativeLayout searchItemView, int contactListCount) {
        this.mSearchRelativeLayout = searchItemView;
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        sLogUtility.info(PhoneHmiLogIds.CALL_LIST_FRAGMENT_SEARCH_ITEM_VIEW,
                new Integer[]{contactListCount, mDdJudgementState});
        if (mSearchRelativeLayout != null) {
            if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                    || contactListCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                setViewSoundEffects(false, mSearchRelativeLayout);
                mSearchRelativeLayout.setAlpha(PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.device_setting_text_disable_alpha_value));
            } else {
                setViewSoundEffects(true, mSearchRelativeLayout);
                mSearchRelativeLayout.setAlpha(PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.device_setting_text_enable_alpha_value));
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLFWCS_SEARCH_RELATIVE_LAYOUT_NULL,
                    "mSearchRelativeLayout is null");
        }
    }

    /**
     * @brief Method triggered when header item clicked.
     */
    @Override
    public void onHeaderItemClicked() {
        this.onHeaderClicked();
    }

    /**
     * @brief This method invoked when the list has been scrolled in 7 and 10.25 screens
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        // Do nothing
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
        sLogUtility.info(PhoneHmiLogIds.CALL_LIST_FRAGMENT_ON_SCROLL_DONE, "onScrollDone position: "
                + position);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_VISIBLE_STATUS, "mIsFragmentVisible: "
                + mIsFragmentVisible);
        if ((mScrollBarFragment != null) && (mContactListView != null) && (mContactListView.getAdapter() != null)
                && (mLinearLayoutManager != null) && mIsFragmentVisible) {
            mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager, mContactAdapter.getItemCount());
            mContactListView.stopScroll();
            mLinearLayoutManager.scrollToPositionWithOffset(position, PhoneHmiConstants.CONST_NUMBER_ZERO);
        } else {
            sLogUtility.info(PhoneHmiLogIds.CALL_LIST_FRAGMENT_ON_SCROLL_DONE_SCROLL_NOT_PERFORMED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize :Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tune nobe turned to left : " + stepSize);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_ON_SCROLL_LEFT, "onScrollLeft stepSize: "
                + stepSize);
        // Checking whether search/ABC jump active to restrict tune knob execution
        if (isShowing() && !mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && !mIsAbcClicked && !mIsSearchBtnClicked) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION
                        || (mContactAdapter != null
                        && mContactAdapter.getItemCount() > PhoneHmiConstants.CONSTANT_ZERO
                        && mContactAdapter.getLastHighlightedPosition() == PhoneHmiConstants.INVALID_POSITION)) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition()
                            + PhoneHmiConstants.CONSTANT_ONE;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current selected position : " + mSelectedItemPosition);
            int contactsListCount = PhoneHmiConstants.DEFAULT_ZERO;
            if (mContactAdapter != null) {
                contactsListCount = mContactAdapter.getItemCount();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "contact adapeter instance null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsListCount" + contactsListCount);
            if (mHiddenAbcJumpManager.isHiddenAbcJumpAvailable(mScreenId, mDeviceId, contactsListCount)
                    && mHiddenAbcJumpManager.isNeedToEnableAbcJumpMode(mSelectedItemPosition,
                    false, mDeviceId, getPhoneBookFavoritesCount())) {
                //if hidden abc jump mode activated then finding the final step size count for
                //hidden abc jump  or finding the normal execution steps for tune nobe scrolling.
                stepSize = mHiddenAbcJumpManager.getAbcJumpModeAppliedStepSize(stepSize, false,
                        mDeviceId, mSelectedItemPosition, getPhoneBookFavoritesCount());
            }
            if (stepSize > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                changeListItemPositionUp(stepSize);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactListFragment Not active");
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tune nobe turned to right : " + stepSize);
        sLogUtility.info(PhoneHmiLogIds.ONSCROLL_RIGHT, stepSize, "onScrollRight"
                + stepSize);
        // Checking whether search/ABC jump active to restrict tune knob execution
        if (isShowing() && !mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && !mIsAbcClicked && !mIsSearchBtnClicked) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_RIGHT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION
                        || (mContactAdapter != null
                        && mContactAdapter.getItemCount() > PhoneHmiConstants.CONSTANT_ZERO
                        && mContactAdapter.getLastHighlightedPosition() == PhoneHmiConstants.INVALID_POSITION)) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition()
                            - PhoneHmiConstants.CONSTANT_ONE;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Current selected position : " + mSelectedItemPosition);
            int contactsListCount = PhoneHmiConstants.DEFAULT_ZERO;
            if (mContactAdapter != null) {
                contactsListCount = mContactAdapter.getItemCount();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "contact adapeter instance null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsListCount : " + contactsListCount);
            if (mHiddenAbcJumpManager.isHiddenAbcJumpAvailable(mScreenId, mDeviceId, contactsListCount)
                    && mHiddenAbcJumpManager.isNeedToEnableAbcJumpMode(mSelectedItemPosition,
                    true, mDeviceId, getPhoneBookFavoritesCount())) {
                //if hidden abc jump mode activated then finding the final step size count for
                //hidden abc jump  or finding the normal execution steps for tune nobe scrolling.
                stepSize = mHiddenAbcJumpManager.getAbcJumpModeAppliedStepSize(stepSize, true,
                        mDeviceId, mSelectedItemPosition, getPhoneBookFavoritesCount());
            }
            if (stepSize > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                changeListItemPositionDown(stepSize);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactListFragment Not active");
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
        // Checking whether search/ABC jump active to restrict tune knob execution
        //CACDF-174415: To avoid handling browse-enter event when DM or DND screen is showing.
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && !mDeviceDetailsPresenter.isDeviceListShowing()
                && !isDnDSettingsShowing() && !isDeviceSettingsShowing()
                && !mIsAbcClicked && !mIsSearchBtnClicked
                && isResumed() && getUserVisibleHint() && isShowing()
                && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
            //CACDF-155446 Checking screen id to identify search and contact screen
            // to differentiate the click for both contact item and search item.
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                mContactAdapter.onContactSearchItemClick(itemView, mSelectedItemPosition);
            } else {
                mContactAdapter.onContactItemClick(itemView, mSelectedItemPosition);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactListFragment Not active:");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle onResume
     */
    public void loadorupdatePhonebook() {
        TraceLog.entryLog();
        mIsAbcClicked = false;
        mIsSearchBtnClicked = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Triggered after resume handler timeout");
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_RUN_AFTER_RESUME_HANDLER_TIME_OUT);
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "  mPhoneBookPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_CONST_SEARCH_HANDLER_PRESENTER_IS_NULL);
        }
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
            mEntryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
            mContactAdapter.setEntryType(mEntryType);
            updateContactsList();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "  arguments are null");
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAG_ARGUMENTS_NULL);
        }

        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
            setIsShowing(true);
        } else {
            if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                    == PhoneHmiConstants.TAB_ID_CONTACTS_EPF) {
                // screen visible status set to true when phone book tab is visible.
                setIsShowing(true);
                scrollToStart(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
            } else {
                sLogUtility.warn(
                        PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_CONTACTS_FRAGMENT_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating contacts list.
     */
    public void  updateContactsList() {
        TraceLog.entryLog();
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        if (null != mContactAdapter) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_ADAPTER_NOT_NULL, "mContactAdapter not null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCntactAdapter not null");
            //CACDF-119388 : clearing tune knob highlight after switching active phone
            mContactAdapter.updateSelectedListItem(mSelectedItemPosition);
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)
                    && getArguments() != null
                    && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID)) {
                mDeviceId = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID);
            } else {
                mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            }
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
                    setWidgetActionBarViews(mParentLayoutView);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view " + mParentLayoutView);
                }
                mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
                StringBuilder log = new StringBuilder();
                log.append(mContactsCount).append(",").append(mDeviceId).append(",").append(mScreenId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CLFWCS updateContactsList :" + log.toString());
                if (mContactsCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    if (mSearchRelativeLayout != null) {
                        mSearchRelativeLayout.setVisibility(View.GONE);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds
                                .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_SEARCH_RELATIVE_LAYOUT_NULL);
                    }
                    if (mAbcParentLayout != null) {
                        mAbcParentLayout.setVisibility(View.GONE);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds
                                .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_UPDATE_CONTACT_LIST_ABC_PARENT_LAYOUT_NULL);
                    }
                    mNoContactsParentLayout.setVisibility(View.VISIBLE);
                    mContactAdapter.setContactCount(mContactsCount, mDeviceId, mScreenId);
                } else {
                    mNoContactsParentLayout.setVisibility(View.GONE);
                    mContactAdapter.setContactCount(mContactsCount, mDeviceId, mScreenId);

                    //CACDF-133119: fix for search bar disabled case
                    setSearchItemView(mSearchBarLayout, mContactsCount);
                }
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();
                mContactAdapter.setSearchResultCount(mSearchResultCount, mScreenId);
                mDisplacement = PhoneHmiConstants.START_POSITION;
            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED) {
                //Need to implement grey out contacts when disabled
            } else {
                //do nothing.
            }
            mContactAdapter.notifyDataSetChanged();
            mListCount = mContactAdapter.getItemCount();
            sLogUtility.info(PhoneHmiLogIds.LIST_COUNT, mListCount, "mListCount :");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mListCount :" + mListCount);
            initializeScrollBar();
            handleSearchBarVisibility();
            handleAbcButtonVisibility();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_ADAPTER_NULL, "mContactAdapter : is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the entryType when tabs are switched
     */
    public void resetEntryType() {
        mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetEntryType :" + mIsSearchBtnClicked);
        if (mContactAdapter != null) {
            mContactAdapter.setEntryType(mEntryType);
        }
    }

    /**
     * @brief Method to reset the entryType when tabs are switched
     */
    public void setEntryType(String entryType) {
        mEntryType = entryType;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setEntryType :" + entryType);
        if (mContactAdapter != null) {
            mContactAdapter.setEntryType(mEntryType);
        }
    }


    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.IS_ACTIVE, mIsActive, "mIsActive ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
    }

    /**
     * @brief Method used for updating tune knob scroll position.
     */
    public void updateScrollPosition() {
        TraceLog.entryLog();
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating scroll position of contacts list.
     * @param position : position in the list.
     */
    public void scrollToStart(int position) {
        TraceLog.entryLog();
        if (null != mContactListView) {
            if (position == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mDisplacement = position;
            }
            sLogUtility.info(PhoneHmiLogIds.M_LAST_SCROLLED_POSITION,
                    position);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "lastScrolledPosition "
                    + position);
            setContactListPosition(position);
            mSelectedItemPosition = position;
            mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
            if (mNoContactsParentLayout != null && mNoContactsTextview != null) {
                if (mContactsCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    mNoContactsParentLayout.setVisibility(View.VISIBLE);
                    mNoContactsTextview.setVisibility(View.VISIBLE);
                } else {
                    mNoContactsParentLayout.setVisibility(View.GONE);
                    mNoContactsTextview.setVisibility(View.GONE);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_M_LAST_SCROLLED_POSITION_MCONTACT_LIST_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set the screen id.
     * @param screenId  : Contains the screen Id.
     */
    public void setScreenId(int screenId) {
        mScreenId = screenId;
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        //CACDF-141170 fix for tune knob ot working after cold boot
        if (mContactAdapter != null) {
            mListCount = mContactAdapter.getItemCount();
            if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (mHiddenAbcJumpManager.getHiddenAbcJumpStatus()) {
                    mSelectedItemPosition = mHiddenAbcJumpManager.getHiddenAbcJumpIndex(false,
                            stepSize, mDeviceId, getPhoneBookFavoritesCount(), mSelectedItemPosition, mContactAdapter);
                } else {
                    mSelectedItemPosition = mSelectedItemPosition - stepSize;
                }
                validateAndSetListPosition(mSelectedItemPosition);
                //Fix CACDF-117947 : Checking selected item position and setting to 1 because in
                // search result screen have search area along with recycle view in position 0
                // so contact will start from position 1
                if (mSelectedItemPosition == PhoneHmiConstants.CONSTANT_ZERO
                        && mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                    mSelectedItemPosition = PhoneHmiConstants.CONSTANT_ONE;
                    sLogUtility.info(PhoneHmiLogIds.CSLFWCS_RESETING_SLECTED_ITEM_TO_1_FOR_TUNE_KNOB);

                }
                if (!mIsFirstTimeScrolled) {
                    onInitialScrollInWidget();
                }
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "Current position");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position" + mSelectedItemPosition);
                mIsFirstTimeScrolled = true;
                updateSelectionHighLight();
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "Current position-");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position-" + mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED, "List item selection not updated");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLWCS_TUNE_KNOB_SCROLL_ADAPTOR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        //CACDF-141170 fix for tune knob ot working after cold boot
        if (mContactAdapter != null) {
            mListCount = mContactAdapter.getItemCount();
            if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (mHiddenAbcJumpManager.getHiddenAbcJumpStatus()) {
                    mSelectedItemPosition = mHiddenAbcJumpManager.getHiddenAbcJumpIndex(true,
                            stepSize, mDeviceId, getPhoneBookFavoritesCount(), mSelectedItemPosition, mContactAdapter);
                } else {
                    mSelectedItemPosition = mSelectedItemPosition + stepSize;
                }
                validateAndSetListPosition(mSelectedItemPosition);
                if (!mIsFirstTimeScrolled) {
                    onInitialScrollInWidget();
                }
                //Fix CACDF-117947 : Checking selected item position and setting to 1 because in
                // search result screen have search area along with recycle view in position 0
                // so contact will start from position 1
                if (mSelectedItemPosition == PhoneHmiConstants.CONSTANT_ZERO
                        && mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                    mSelectedItemPosition = PhoneHmiConstants.CONSTANT_ONE;
                    sLogUtility.info(PhoneHmiLogIds.CSLFWCS_RESETING_SLECTED_ITEM_TO_1_FOR_TUNE_KNOB);

                }
                mIsFirstTimeScrolled = true;
                updateSelectionHighLight();
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition, "Current position-");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position-" + mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED, "list item Selection not updated");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLWCS_TUNE_KNOB_SCROLL_ADAPTOR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to intimate about the fastscroll status.
     */
    @Override
    public void notifyFastScrollFinished() {
        TraceLog.entryLog();
        if (mScrollBarFragment != null) {
            Objects.requireNonNull(getActivity()).runOnUiThread(() ->
                    mScrollBarFragment.hideLetterPopup(false));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to change the list position
     *        of tune knob scroll initially in widget.
     */
    private void onInitialScrollInWidget() {
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType))) {
            mSelectedItemPosition = PhoneHmiConstants.START_POSITION;
        }
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_INITIAL_SCROLL_IN_WIDGET_POSITION,
                mSelectedItemPosition);
    }

    /**
     * @brief This method is used to validate and set list position.
     * @param position : Current position.
     */
    private void validateAndSetListPosition(int position) {
        int itemCount;
        //Checking for search screen and setting item ount based on that to
        // avoid tune knob highlight going out of view on scroll right CACDF-117947
        if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
            //Adding one to search result bcz search header also counting as RV item.
            itemCount = mSearchResultCount + PhoneHmiConstants.DEFAULT_INDEX_ONE;
        } else {
            itemCount = mListCount;
        }
        if (isAdded() && isVisible() && getUserVisibleHint()) {
            if (mSelectedItemPosition > itemCount - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = itemCount - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            sLogUtility.warn(PhoneHmiLogIds.POSITION, mSelectedItemPosition, "Position");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
        }
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        sLogUtility.info(PhoneHmiLogIds.IS_SHOWING_CLFWCS, mIsShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CLFWCS isShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        sLogUtility.info(PhoneHmiLogIds.SET_SHOWING_CLFWCS, isShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CLFWCS setIsShowing:" + isShowing);
        this.mIsShowing = isShowing;
        if (!isShowing) {

            if (mContactListView != null) {
                //CACDF-110306 stopping if any active scroll.
                mContactListView.stopScroll();
            }
            mIsFastScrollingStatus = false;
            //CACDF-110306 setting frgment visbility based on viewpager page select/unselect
            mIsFragmentVisible = false;

            // if screen is not active then scrolling should not be possible.
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            if (mContactAdapter != null) {
                mContactAdapter.invalidateItemView();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.SET_IS_SHOWING_CONTACT_LIST_ADAPTER_NULL);
            }
        } else {
            //CACDF-110306 setting frgment visbility based on viewpager page select/unselect
            mIsFragmentVisible = true;
        }
    }

    /**
     * @brief Method initiated when favorite is added.
     */
    @Override
    public void onFavoriteAdded() {
        TraceLog.entryLog();
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onFavoriteAdded();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when header is clicked.
     */
    @Override
    public void onHeaderClicked() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_ON_HEADER_CLICKED);
        if (!PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
            mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
            if (mContactAdapter != null) {
                mContactAdapter.setEntryType(mEntryType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onHeaderClicked mContactAdapter is null");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_HEADER_CLICKED_CONTACT_ADAPTER_IS_NULL);
            }
        }
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        }
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onHeaderClicked();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null && !callDataList.isEmpty()) {
            //If current active call count is changed or conference call status changed
            // then we need to enable or disable the dial feature
            if (mContactAdapter != null) {
                mIsDialEnable = mCallDetailsPresenter.isDialFeatureEnable();
                boolean adapterDialStatus = mContactAdapter.getAdapterDialStatus();
                sLogUtility.info(PhoneHmiLogIds.IS_DIAL_ENABLE, mIsDialEnable, "isDialEnable");
                sLogUtility.info(PhoneHmiLogIds.ADAPTER_DIAL_STATUS, adapterDialStatus, " adapterDialStatus : ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isDialEnable : " + mIsDialEnable
                                + " adapterDialStatus : " + adapterDialStatus);
                if (mIsDialEnable != adapterDialStatus) {
                    notifyDatachanges();
                } else {
                    // Do nothing
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_ADAPTER_NULL,
                        "callDataList or mContactAdapter value is null");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "callDataList or mContactAdapter value is null");
            }
        } else if (!mIsDialEnable) {
            notifyDatachanges();
            sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_CONTACTS_NOTIFIED_DATA_CHANGE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Phonebook:notified when call ends");
        } else {
            //do nothing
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
     * @brief This method is used to close PU0047Popup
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
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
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
     * @brief Method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            setViewSoundEffects(false, mSearchRelativeLayout);
        } else {
            setViewSoundEffects(true, mSearchRelativeLayout);
        }
        // Update the search icon and searchbar when Driver Distraction state changed
        setSearchItemView(mSearchRelativeLayout, mContactsCount);
    }

    /**
     * @brief Get Text from ABC keyboard
     * @param textData : key pressed from ABC keyboard
     */
    @Override
    public void onTextChange(String textData) {
        if (mAbcSectionIndexList != null && textData != null && !textData.isEmpty()) {
            mDisplacement = PhoneHmiConstants.START_POSITION;
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ABC_JUMP_TO_STRING, textData);
            int setAdapterPosition = PhoneHmiConstants.START_POSITION;
            String upperCaseStringData = textData.toUpperCase(Locale.ENGLISH);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "upperCaseStringData "
                    + upperCaseStringData);
            sLogUtility.info(PhoneHmiLogIds.CLFWCS_FINAL_ABC_JUMP_TO_STRING, upperCaseStringData);
            if (textData.equals(PhoneStringConstants.ABCJUMP_KEY_123)) {
                setAdapterPosition = mPhoneBookPresenter.getItemPositionForAbcJump123Key(mDeviceId,
                        PhoneBaseModel.getInstance().getVariantCountryCode());
                if (setAdapterPosition != PhoneConstants.INVALID_TYPE) {
                    setContactListPosition(setAdapterPosition);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONEBOOK_INVALID_ABC_JUMP_DIGITS_POSITION);
                }
            } else {
                for (AbcSectionIndex abcSectionIndex : mAbcSectionIndexList) {
                    if (abcSectionIndex != null
                            && abcSectionIndex.getCharacter() != null
                            && abcSectionIndex.getCharacter().equals(upperCaseStringData)) {
                        int contactPosition = abcSectionIndex.getIndex();
                        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_CONTACT_TO_POSITION, contactPosition);
                        setAdapterPosition += contactPosition;
                        setContactListPosition(setAdapterPosition);
                        break;
                    }
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_TEXT_CHANGE_TEXT_DATA_IS_NULL_OR_EMPTY);
        }
    }

    /**
     * @brief Method to set the sound effect of a view.
     * @param isEnable : sound effect value.
     * @param view : sound effects changing view.
     */
    public void setViewSoundEffects(Boolean isEnable, View view) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_SOUND_EFFECT_TRIGGERED);
        if (view != null) {
            view.setSoundEffectsEnabled(isEnable);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_VIEW_SOUND_EFFECTS_VIEW_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set contact list position to a specified position
     * @param setAdapterPosition : represents the list index
     */
    private void setContactListPosition(int setAdapterPosition) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_CONTACT_LIST_POSITION_TO, setAdapterPosition);
        if (mContactListView != null) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mContactListView.getLayoutManager();
            if (layoutManager != null) {
                mContactListView.stopScroll();
                layoutManager.scrollToPositionWithOffset(setAdapterPosition, PhoneHmiConstants.START_POSITION);
            }
            mSelectedItemPosition = setAdapterPosition;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_CONTACT_LIST_POSITION_VIEW_IS_NULL);
        }
    }

    /**
     * @brief Method to handle abc button visibility
     */
    private void handleAbcButtonVisibility() {
        //check if screen is search result or contacts count is equal to zero or Country code is Japan.
        if (mAbcParentLayout != null) {
            if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT
                    || mContactsCount <= PhoneHmiConstants.NO_CONTACTS_COUNT
                    || mPhoneBookPresenter.getCountryCode() == PhoneHmiConstants.CountryCode.JAPAN) {
                mAbcParentLayout.setVisibility(View.GONE);
            } else {
                mAbcParentLayout.setVisibility(View.VISIBLE);
            }
            handleSearchBarVisibility();
        } else {
            sLogUtility.warn(
                    PhoneHmiLogIds
                            .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_HANDLE_ABC_BUTTON_VISIBILITY_LAYOUT_NULL);
        }
    }

    /**
     * @brief Method to handle abc button visibility
     */
    private void handleSearchBarVisibility() {
        //check if screen is not search result and contacts count is greater than zero.
        TraceLog.entryLog();
        if (mSearchBarLayout != null) {
            if (mScreenId != PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT
                    && mContactsCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                mSearchBarLayout.setVisibility(View.VISIBLE);
                mSearchBarConstraintLayout.setVisibility(View.VISIBLE);
            } else {
                mSearchBarLayout.setVisibility(View.GONE);
                mSearchBarConstraintLayout.setVisibility(View.GONE);
            }
        } else {
            sLogUtility.warn(
                    PhoneHmiLogIds
                            .CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_HANDLE_ABC_BUTTON_VISIBILITY_LAYOUT_NULL);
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
        TraceLog.entryLog();
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_INVALID_CONTEXT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        notifyDatachanges();
    }

    /**
     * @brief Method to handle remove ContactListFragmentWithConstantSearch when in call
     */
    @Override
    public void removeContactListFragmentWithConstantSearch() {
        onHeaderClicked();
    }

    /**
     * @brief Method invokes when click is triggered
     * @param viewType : Type of view clicked
     * @param genericClickData : Generic click data
     */
    @Override
    public void onClickTriggered(int viewType, @Nullable GenericClickData<Integer, String> genericClickData) {
        TraceLog.entryLog();
        //ABC jump button
        if (viewType == R.id.relative_layout_abc_jump) {
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onABCJumpItemClicked");
            if (!mIsAbcClicked) {
                // checking whether any click happen to contact to avoid keyboard over lapping
                handleAbcButtonClick();
                handleBackHkSubscription(false);
                mOnAbcDialogDismissHitExecutedOnce = false;
                mIsAbcClicked = true;
            }
        } else if (viewType == R.id.relative_layout_back_button) { //Back button
            onHeaderClicked();
        } else if (viewType == R.id.relative_layout_search_list_item) { //Search button
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onSearchItemClicked");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onSearchItemClicked clicked");
            if (mContactsCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                mDeviceDetailsPresenter.playRejectionTone();
            } else {
                // checking whether any click happen to contact to avoid keyboard over lapping
                handleBackHkSubscription(false);
                onSearchItemClicked(null);
                mOnSearchDialogDismissHitExecutedOnce = false;
            }
        } else if (viewType == R.id.clear_button_layout) { // clear button
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM, "onClearResultsButtonClicked");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onClearResultsButtonClicked clicked");
            onClearResultsButtonClicked();
        } else if (viewType == CLICK_LIST_ITEM) { // list item
            handleBackHkSubscription(false);
            if (genericClickData != null) {
                Bundle bundle = new Bundle();
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, genericClickData.getSecondArgument());
                bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, genericClickData.getFirstArgument());
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                        mEntryType);
                //adding shortcut id to bundle which is recieved through intent
                bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, getWidgetId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entryType " + mEntryType);
                sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_ITEM_CLICK_ENTRY_TYPE,
                        mEntryType, "EntryType: " + mEntryType);
                if (mPhoneBookPresenter != null) {
                    mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO, bundle);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " onItemClicked mPhoneBookPresenter is null");
                    sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_CONST_SEARCH_ON_ITEM_CLICK_PRESENTER_IS_NULL);
                }
                sLogUtility.info(PhoneHmiLogIds.DEVICE_ID, genericClickData.getSecondArgument(), "device id ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id " + genericClickData.getSecondArgument());
            } else {
                sLogUtility.info(PhoneHmiLogIds.CLFWCS_GENERIC_CLICK_DATA_NULL, "List item click");
            }
            setIsShowing(false);
        } else if (viewType == CLICK_SEARCH_LIST_ITEM) { // Clear search item
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_SEARCH_RESULT_TRIGGERED);
            if (genericClickData != null) {
                sLogUtility.info(PhoneHmiLogIds
                        .CALL_LIST_FRAGMENT_ON_SEARCH_ITEM_CLICKED, "onSearchResultItemClicked position: "
                        + genericClickData.getFirstArgument());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "list " + genericClickData.getFirstArgument());
                Bundle bundle = new Bundle();
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mDeviceId);
                bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, genericClickData.getFirstArgument());
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                        mEntryType);
                //adding shortcut id to bundle which is recieved through intent
                bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, getWidgetId());
                if (mPhoneBookPresenter != null) {
                    mPhoneBookPresenter.setContactInfoBundle(bundle);
                    mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO, bundle);
                }
            } else {
                sLogUtility.info(PhoneHmiLogIds.CLFWCS_GENERIC_CLICK_DATA_NULL, "Search item click");
            }
            setIsShowing(false);
        } else {
            //Do nothing
        }
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Contact_List_Fragment_With_Constant_Search packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLFWCS_PACKAGE_NAME_NULL);
        }

        sLogUtility.info(PhoneHmiLogIds.PB_CAMERA_OPENED_STATUS, "Camera open status " + mIsCameraOpened);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {
        /**
         * WeakReference for ContactListFragment instance
         */
        private final WeakReference<ContactListFragmentWithConstantSearch> mContactListFragment;

        /**
         * @brief Constructor
         * @param contactListFragment : ContactListFragment instance
         */
        public OnResumeHandler(ContactListFragmentWithConstantSearch contactListFragment) {
            mContactListFragment = new WeakReference<>(contactListFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            ContactListFragmentWithConstantSearch contactListFragmentInstance = mContactListFragment.get();
            if (contactListFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "contactListFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE_INSTANCE_IS_NULL);
                return;
            }
            int type = PhoneHmiConstants.INVALID_TYPE;
            if (msg != null) {
                type = msg.what;
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_HANDLER_MESSAGE_IS_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE_TYPE, "type"
                    + type);
            if (type == ON_RESUME) {
                contactListFragmentInstance.handleOnResume();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unhandled type");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE,
                        " contact list fragment handleMessage type" + type);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {
        /**
         * Constructor for the NotifyRunnable.
         */
        public NotifyRunnable() {
            // Empty Constructor
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            if (mContactAdapter != null) {
                mContactAdapter.notifyDataSetChanged();
            }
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
            //CACDF-133119: Implemented as public fuction
            loadorupdatePhonebook();
        }
    }


    /**
     * @brief Method is invoked when Scrollbar needed initialisation.
     */
    public void initializeScrollBar() {
        TraceLog.entryLog();
        //firstly remove the fragment size changelister, if already added.
        removeFragmentSizeChangeListener();
        addFragmentSizeChangeListener();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle abc dialog dismiss
     */
    @Override
    public void onAbcDialogDismissHit() {
        TraceLog.entryLog();
        if (!mOnAbcDialogDismissHitExecutedOnce) {
            //CACDF-139371 Subscription issue fix
            registerForBackKey(true);
            mOnAbcDialogDismissHitExecutedOnce = true;
        }
        mIsAbcClicked = false;
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle search dialog dismiss
     */
    @Override
    public void onSearchDialogDismissHit() {
        TraceLog.entryLog();
        if (!mOnSearchDialogDismissHitExecutedOnce) {
            //CACDF-139371 Subscription issue fix
            registerForBackKey(true);
            mOnSearchDialogDismissHitExecutedOnce = true;
        }
        mIsSearchBtnClicked = false;

        TraceLog.exitLog();
    }

    /**
     * @brief Method to to get the widget Id
     * @return shortcutId : Widget Id generated
     */
    private int getWidgetId() {
        TraceLog.entryLog();
        Bundle extras = getArguments();
        int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (extras != null) {
            shortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut Id is : " + shortcutId);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_CONSTATNT_SEARCH_SHORTCUT_ID, shortcutId);
        TraceLog.exitLog();
        return shortcutId;
    }

    /**
     * @brief Method to display letter pop-up
     * @param letterPopupText : letter pop-up text
     */
    private void showLetterPopup(String letterPopupText) {
        TraceLog.entryLog();
        if (mScrollBarFragment != null) {
            mScrollBarFragment.updateLetterPopUp(letterPopupText);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Show letter popup" + letterPopupText);
            sLogUtility.info(PhoneHmiLogIds.SHOW_LETTER_POPUP, letterPopupText);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get count of favorites + search item + emergency numbers
     * @return int : returns the count of items
     */
    private int getPhoneBookFavoritesCount() {
        TraceLog.entryLog();
        int phoneBookDefaultCount = PhoneHmiConstants.START_POSITION;
        TraceLog.exitLog();
        return phoneBookDefaultCount;
    }

    /**
     * @brief Method used to enable or disable the letter popup
     * @param  isEnable : boolean reperesent to the enable status
     */
    private void enableLetterPopUp(boolean isEnable) {
        TraceLog.entryLog();
        if (mScrollBarFragment != null) {
            mScrollBarFragment.enableLetterPopup(isEnable);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Enable letter popup  : " + isEnable);
            sLogUtility.info(PhoneHmiLogIds.ENABLE_LETTER_POPUP_FOR_CONSTANT_SEARCH, isEnable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method intimate about the  FastScrolling event
     * @param  isFastScrolling : boolean indicate the status of fastscrolling
     *         TRUE – Fast scroll started , FALSE  - Fast scroll ended
     */
    @Override
    public void onFastScrollInitiatedFromScrollBar(boolean isFastScrolling) {
        TraceLog.entryLog();
        mIsFastScrollingStatus = isFastScrolling;
        if ((mScrollBarFragment != null) && !isFastScrolling) {
            Objects.requireNonNull(getActivity()).runOnUiThread(() ->
                    mScrollBarFragment.hideLetterPopup(false));
        }
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FAST_SCROLLING_STATUS, mIsFastScrollingStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFastScrolling  : " + mIsFastScrollingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief method used update the list element selection highlight.
     */
    private void updateSelectionHighLight() {
        mContactListView.post(() -> {
            setContactListPosition(mSelectedItemPosition);
            // CACDF-115167 : updating scroll bar bcz  tune knob RV movement
            // sometimes wont trigger the RV onScrolled method
            if (mScrollBarFragment != null) {
                mScrollBarFragment.onScrollComplete(mContactListView);
                mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                        mContactAdapter.getItemCount());
            }
            if (mContactAdapter != null) {
                mContactAdapter.updateSelectedListItemPosition(mSelectedItemPosition);
                if (mHiddenAbcJumpManager.getHiddenAbcJumpStatus()) {
                    showLetterPopup(PhoneUtilities.getSectionName(mSelectedItemPosition, mContactAdapter));
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_ADAPTER_NULL,
                        "changeListItemPositionDown >> mContactAdapter value is null");
            }
        });
    }

    /**
     * @brief This method used to observe the fragment size variations.
     */
    private void addFragmentSizeChangeListener() {
        TraceLog.entryLog();
        View view = getView();
        mFragmentSizeChangeListener = () -> {
            if (view != null) {
                sLogUtility.info(PhoneHmiLogIds.CLF_CONSTANT_SEARCH_ON_GLONAL_LAYOUT, mDisplacement);
                int initialPosition = mContactListView.computeVerticalScrollOffset();
                setScrollButtonsVisibility();
                if (mContext != null && mContext.getResources() != null) {
                    int itemHeight = (int)
                            mContext.getResources().getDimension(R.dimen.contact_list_item_relative_layout_height);
                    if (mDisplacement > PhoneHmiConstants.DEFAULT_ZERO) {
                        //Based on the displacement value scroll bar initialize valueare declared
                        mScrollBarFragment.initialize(itemHeight, mDisplacement, mContactListView);
                    } else {
                        mScrollBarFragment.initialize(itemHeight, initialPosition, mContactListView);
                        mDisplacement = initialPosition;
                    }
                    if (mLinearLayoutManager != null && mContactAdapter != null) {
                        mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mContactAdapter.getItemCount());
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adapter Count  : "
                                + mContactAdapter.getItemCount());
                    }
                    mContactListView.calculatePageCount(mContactAdapter);
                    //inform to ScrollBarFragment for enable the letter popup.
                    enableLetterPopUp(true);
                    removeFragmentSizeChangeListener();
                }
            }
        };
        if (mContactListView != null) {
            mContactListView.getViewTreeObserver().addOnGlobalLayoutListener(mFragmentSizeChangeListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to remove the fragment size change listener from observing size variation.
     */
    void removeFragmentSizeChangeListener() {
        TraceLog.entryLog();
        if (mContactListView != null && mFragmentSizeChangeListener != null) {
            mContactListView.getViewTreeObserver().removeOnGlobalLayoutListener(mFragmentSizeChangeListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_BACK_HK_PRESSED);
        onHeaderClicked();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether Device settings is showing.
     * @return boolean : returns the screen showing status
     */
    private boolean isDeviceSettingsShowing() {
        TraceLog.entryLog();
        boolean isShowing = false;
        if (mDeviceDetailsPresenter.getSettingDialogPopupStatus() != null) {
            isShowing = mDeviceDetailsPresenter.getSettingDialogPopupStatus().isShowing();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DeviceSettingsFragment instance  null");
            sLogUtility.info(PhoneHmiLogIds.CLFWCS_IS_DSS_DSF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.CLFWCS_IS_DSS_SHOWING, isShowing);
        TraceLog.exitLog();
        return isShowing;
    }

    /**
     * @brief Method to check whether DND settings is showing.
     * @return boolean : returns the screen showing status
     */
    private boolean isDnDSettingsShowing() {
        TraceLog.entryLog();
        boolean isShowing = false;
        if (mDeviceDetailsPresenter.getDndDialogPopupStatus() != null) {
            isShowing = mDeviceDetailsPresenter.getDndDialogPopupStatus().isShowing();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DnDSettingsListFragment instance  null");
            sLogUtility.info(PhoneHmiLogIds.CLFWCS_IS_DNDSS_DNDSLF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.CLFWCS_IS_DNDS_SHOWING, isShowing);
        TraceLog.exitLog();
        return isShowing;
    }

}