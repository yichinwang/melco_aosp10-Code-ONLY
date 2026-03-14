/**
 * @file ContactListFragment.java
 * @brief Fragment class used to show contact list, SID:Add_favorite_contact
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sreekala K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.CreateShortcutActivity;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @brief Class used to show contact list.
 */
public class ContactListFragment extends Fragment implements
        IContactListItemListener, ContactListAdapter.IFavoriteClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IHardControlsView,
        IBasePager, IWidgetEntryActionListener, ICallDetailsView, IDriverDistractionView,
        IRootUpdater, View.OnClickListener, AbcJumpKeyboardDialogFragment.KeyboardChangeListener,
        AbcJumpKeyboardDialogFragment.KeyboardDialogDissmissListener,
        SearchFragment.SearchKeyboardDialogDissmissListener,
        IPhoneBookFragmentListener, IHiddenAbcJumpListener, ITopActivityChangeListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;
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
     * Variable to store the active status.
     */
    private boolean mIsDialEnable = true;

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
    private ContactListAdapter mContactAdapter;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;
    /**
     * Device id of active phone
     */
    private String mDeviceId;

    /**
     * Instance of ItemTouchHelper.Callback
     */
    private FavoriteItemMoveCallBack mCallback;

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
     * Variable to store object of ABC button
     */
    private Button mAbcButton;

    /**
     * Variable to store entry type.
     */
    private String mEntryType;

    /**
     * Instance of ListPageScrollerFragment.
     */
    private final ListPageScrollerFragment mListPageScrollerFragment = new ListPageScrollerFragment();

    /**
     * Integer variable for storing search list count.
     */
    private int mSearchResultCount;

    /**
     * integer Instance to store judgementState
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
     * Variable to store fast scroll status of recyclerview.
     */
    private boolean mIsFastScrollingStatus = false;

    /**
     * Flag for  abc button clicked.
     */
    private boolean mIsAbcClicked = false;

    /**
     * Flag for  search button clicked.
     */
    private boolean mIsSearchBtnClicked = false;

    /**
     * Variable to take only first hit on search dialog dismiss
     */
    private boolean mOnSearchDialogDismissHitExecutedOnce = false;

    /**
     * Variable to take only first hit on adc jump dialog dismiss
     */
    private boolean mOnAbcDialogDismissHitExecutedOnce = false;

    /**
     * Variable to store Instance of HiddenAbcJumpManager.
     */
    private HiddenAbcJumpManager mHiddenAbcJumpManager;

    /**
     * Instance of Handler to update contact list.
     */
    private Handler mUpdateContactListHandler;

    /**
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;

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
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                    mContactListView.getLayoutManager(), mContactAdapter.getItemCount());
            if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            }
            sLogUtility.info(PhoneHmiLogIds.PHONE_CONTACT_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition,
                    "ContactListFragment onScrolled mScrolledPosition");
            if (mIsFastScrollingStatus) {
                //if fastsrolling status is true showing letter popup.
                showLetterPopup(PhoneUtilities.getSectionName(mScrolledPosition, mContactAdapter));
            }
            // CACDF-123328 : checking 1st visible item and tune knob selected item for resetting any scroll
            // happen  rather than tune knob
            if (mLinearLayoutManager.findFirstVisibleItemPosition() != mSelectedItemPosition) {
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
                sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);
            }
        }
    };

    /**
     * @brief Constructor used to set ContactListFragment values.
     */
    public ContactListFragment() {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, ContactListFragment.class.getSimpleName());
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mOnResumeHandler = new OnResumeHandler(this);
        mHiddenAbcJumpManager = new HiddenAbcJumpManager(this);
        mUpdateContactListHandler = new Handler(Looper.getMainLooper());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact_List_Fragment packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLF_PACKAGE_NAME_NULL);
        }

        sLogUtility.info(PhoneHmiLogIds.PB_CAMERA_OPENED_STATUS, "Camera open status " + mIsCameraOpened);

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
            if (mContactAdapter != null) {
                mContactAdapter.notifyDataSetChanged();
            }
        }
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
        View view;
        mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants
                .KEY_BUNDLE_ENTRY_TYPE)) {
            mEntryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
        }
        mContext = getContext();
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
            view = inflater.inflate(R.layout.fragment_contact_list_full_screen, container, false);
            mContactListView = view.findViewById(R.id.recycler_view_contact_list);
            //CACAQ-5197
            setWidgetActionBarViews(view);
        } else {
            view = inflater.inflate(R.layout.fragment_contact_list, container, false);
            mContactListView = view.findViewById(R.id.recycler_view_contact_list);
        }
        mLinearLayoutManager = new LinearLayoutManager(mContext);
        mContactListView.setLayoutManager(mLinearLayoutManager);
        BounceViewListener bounceViewListener = BounceViewHelper.addRecyclerView(mContactListView, true);
        getChildFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_contact_list_scroll_container,
                        mListPageScrollerFragment).commit();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        /*set shortcut list to check shortcut added number in contact info */
        mPhoneBookPresenter.setShortcutContactList(mDeviceId);
        mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
        mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();

        mAbcButton = view.findViewById(R.id.button_abc_jump);
        mAbcButton.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_BOOK_ABC_JUMP));
        mAbcButton.setOnClickListener(this);
        if (null == mContactListView.getAdapter()) {
            mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID);
            mContactAdapter = new ContactListAdapter(getContext(), this,
                    mContactsCount, mFavoriteContactsList, this, mEntryType,
                    mScreenId);
            mCallback = new FavoriteItemMoveCallBack(mFavoriteContactsList, mContactAdapter, bounceViewListener);
            ItemTouchHelper itemTouchHelper = new ItemTouchHelper(mCallback);
            itemTouchHelper.attachToRecyclerView(mContactListView);
            mContactListView.setAdapter(mContactAdapter);
        }
        mPhoneBookPresenter.addContactListViewListener(new ContactInfoFragment.IContactListViewListener() {
            @Override
            public void onDisplayContactList(boolean status) {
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
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        initializeScrollBar();
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mContactListView.addOnScrollListener(mScrollListener);

        mDeviceDetailsPresenter.addTopActivityChangeListener(this);
        mCallDetailsPresenter.addView(this);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        if (mEmergencyNumbers != null) {
            mPhoneBookPresenter.setUpdatedEmergencyNumber(mEmergencyNumbers.get(
                    PhoneConstants.EMERGENCY_NUMBER_INDEX));
            mPhoneBookPresenter.setUpdatedTowingNumber(mEmergencyNumbers.get(
                    PhoneConstants.TOWING_NUMBER_INDEX));
            if (mContactAdapter != null) {
                mListCount = mContactAdapter.getItemCount();
                mContactAdapter.updateEmergencyTowNumbers(mEmergencyNumbers);
            }
        }
        handleAbcButtonVisibility();
        //inform to recyclerview for enable the letter popup.
        enableLetterPopUp(true);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to set widget action views.
     * @param view : Instance of view.
     */
    private void setWidgetActionBarViews(View view) {
        if (view != null) {
            String textEntry = PhoneHmiConstants.EMPTY_CONTACT_NAME;
            if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
                textEntry = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PhoneBookScreen.ADD_CONTACT);
            } else if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)) {
                textEntry = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.MakeACallShortcut.HEADER_TEXT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "textEntry");
            }
            //Initialize widget action bar
            ImageView widgetImageButtonBack = view.findViewById(R.id.image_button_widget_phone_back);
            TextView widgetTextHeaderViewName = view.findViewById(R.id.text_view_widget_phone_title);
            ConstraintLayout widgetBackButtonLayout = view.findViewById(R.id.constraint_layout_back_button);

            if (widgetTextHeaderViewName != null) {
                widgetTextHeaderViewName.setText(textEntry);
            }
            if (widgetBackButtonLayout != null) {
                widgetBackButtonLayout.setOnClickListener(this);
            }
            if (widgetImageButtonBack != null) {
                widgetImageButtonBack.setVisibility(View.VISIBLE);
            }

            ImageView widgetImageButtonClose = view.findViewById(R.id.image_button_widget_phone_close);
            ConstraintLayout widgetCloseButtonLayout = view.findViewById(R.id.constraint_layout_close_button);
            if (widgetImageButtonClose != null) {
                widgetImageButtonClose.setVisibility(View.VISIBLE);
            }
            if (widgetCloseButtonLayout != null) {
                widgetCloseButtonLayout.setOnClickListener(this);
            }
        }
    }

    /**
     * @brief Overridden function called when the fragment is resumed from pause.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();

        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_CAMERA_OPENED_STATUS,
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
                    || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
                setIsShowing(true);
            } else {
                if (getFragmentManager() != null) {
                    // flag for tune knob scroll is set to true only if the current tab is active.
                    Fragment fragment = getFragmentManager().findFragmentById(R.id.frame_layout_phone_book_details);
                    if (fragment != null && fragment.isVisible() && PhoneFragmentPresenter.getInstance()
                            .getLastViewedTab() == PhoneHmiConstants.TAB_ID_PHONE_BOOK) {
                        setIsShowing(true);
                    }
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.CLF_FM_NULL);
                }
            }
        }
        mIsCameraOpened = false;
    }

    /**
     * @brief Overridden function called when the view is clicked.
     * @param view : represents view.
     */
    @Override
    public void onClick(View view) {
        if (view != null) {
            if (view.getId() == R.id.button_abc_jump) {
                if (!mIsAbcClicked) {
                    handleAbcButtonClick();
                    mOnAbcDialogDismissHitExecutedOnce = false;
                    mIsAbcClicked = true;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_CLICK_IS_ABC_CLICKED);
                }
            } else if (view.getId() == R.id.constraint_layout_back_button
                    || view.getId() == R.id.constraint_layout_close_button) {
                if (view.getId() == R.id.constraint_layout_close_button
                        && getActivity() != null
                        && getActivity() instanceof CreateShortcutActivity) {
                    //CACDF-153922: mIsShortcutCloseIconClicked is set to close shortcut screen
                    //  and redirect to home instead of Select Shortcut screen
                    ((CreateShortcutActivity) getActivity()).setShortcutCloseIconClickStatus(true);
                }
                onHeaderClicked();
            } else if (view.getId() == R.id.relative_layout_search_list_item) { //Search button
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onSearchItemClicked clicked");
                if (mContactsCount != PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    mOnSearchDialogDismissHitExecutedOnce = false;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "invalid ID");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_CLICK_VIEW_IS_NULL);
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
     * @brief This method used to observe the fragment size variations.
     */
    private void addFragmentSizeChangeListener() {
        TraceLog.entryLog();
        View view = getView();
        mFragmentSizeChangeListener = () -> {
            if (view != null) {
                TraceLog.entryLog();
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_ON_GLOBAL_LAYOUT_TRIGGERED);
                mListPageScrollerFragment.initialize(mContactListView.getHeight());
                mContactListView.setScrollBarPageCountInitStatus(false);
                mContactListView.calculatePageCount(mContactAdapter);
                setScrollVisibility();
                removeFragmentSizeChangeListener();
                TraceLog.exitLog();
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
     * @brief Method to handle ABC button click.
     */
    private void handleAbcButtonClick() {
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
                    .CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_CLICK_PB_PRESENTER_IS_NULL);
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
        this.mWidgetEntryActionListener = widgetEntryActionListener;
    }


    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        sLogUtility.info(PhoneHmiLogIds.CLF_UPDATE_SCREEN_HANDLER);
        NotifyRunnable updateListThread = new NotifyRunnable();
        mHandler.post(updateListThread);
    }

    /**
     * @brief Method to handle search dialog dismiss
     */
    @Override
    public void onSearchDialogDismissHit() {
        TraceLog.entryLog();
        if (!mOnSearchDialogDismissHitExecutedOnce) {
            mOnSearchDialogDismissHitExecutedOnce = true;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTCT_LIST_FRGMNT_NOT_SRCH_DILOG_DISMIS_HIT);
        }
        mIsSearchBtnClicked = false;

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle abc dialog dismiss
     */
    @Override
    public void onAbcDialogDismissHit() {
        TraceLog.entryLog();
        if (!mOnAbcDialogDismissHitExecutedOnce) {
            mOnAbcDialogDismissHitExecutedOnce = true;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTCT_LIST_FRGMNT_NOT_ABC_DILOG_DISMIS_HIT);
        }
        mIsAbcClicked = false;
        TraceLog.exitLog();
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
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_PAGE_SELECTED_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        initializeScrollBar();
        mIsAbcClicked = false;
        mIsSearchBtnClicked = false;
        setIsShowing(true);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        mIsFirstTimeScrolled = false;
        mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_PAGE_UNSELECTED_TRIGGERED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        setIsShowing(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        // Fix to start the list screen from the first line, when user return to the
        // phonebook after switching to another screen while scrolling the phonebook
        if (mContactListView != null) {
            mContactListView.stopScroll();
        }
        //CACDF-33371 : Scroll knob cursor highlight issue.
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        if (mContactAdapter != null) {
            mContactAdapter.invalidateItemView();
        }
        setContactListPosition(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param marketType : market type.
     */
    @Override
    public void setChangedMarketType(int marketType) {
        TraceLog.entryLog();
        if (mContactAdapter != null) {
            mContactAdapter.setChangedMarketArea(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLF_SCMT_CNTCT_LIST_ADPTR_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactListAdapter is null");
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
        setIsShowing(false);
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE) != null
                && (getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)
                || getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY))) {
            getArguments().clear();
            mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
            mContactAdapter.setEntryType(mEntryType);
        }
        //fix for CACDF-33371
        if (getFragmentManager() != null) {
            // flag for tune knob scroll is set to true only if the current tab is active.
            Fragment fragment = getFragmentManager().findFragmentById(R.id.frame_layout_phone_book_details);
            if (fragment != null && fragment.isVisible() && PhoneFragmentPresenter.getInstance()
                    .getLastViewedTab() == PhoneHmiConstants.TAB_ID_PHONE_BOOK && mContactAdapter != null
                    && mSelectedItemPosition != PhoneHmiConstants.INVALID_POSITION) {
                mContactAdapter.invalidateItemView();
                mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
                mIsFirstTimeScrolled = false;
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_CONTACTS_FRAGMENT_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Fragment Manager Null");
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_FRAGNENT_MANAGER_NULL);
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
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_GET_CONTACT_DATA_TRIGGERED);
        TraceLog.exitLog();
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
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, deviceId);
        bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, position);
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                mEntryType);
        //adding shortcut id to bundle which is recieved through intent
        bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, getWidgetId());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entryType " + mEntryType);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_ITEM_CLICK_ENTRY_TYPE,
                mEntryType, "EntryType: " + mEntryType);
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO, bundle);
        }
        sLogUtility.info(PhoneHmiLogIds.DEVICE_ID, deviceId, "device id ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id " + deviceId);
        setIsShowing(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dial on favorite item click.
     * @param position : position in the list.
     */
    @Override
    public void onFavoriteItemClicked(int position) {
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_FAVORITE_ITEM_CLICKED, "onFavoriteItemClicked position: " + position);
        if (mFavoriteContactsList != null && position > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                && mFavoriteContactsList.size() > position
                && mFavoriteContactsList.get(position) != null) {
            FavoriteContactData favoriteContactData = mFavoriteContactsList.get(position);
            String dialNumber = favoriteContactData.getContactNumber();
            mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
            mCallDetailsPresenter.processDial(mContext, mDeviceId, dialNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_LIST_OR_FAVOURITE_OBJECT_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ContactListFragment_onFavoriteItemClicked List/favorite object is null");
        }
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
            if (!mPhoneBookPresenter.isAlreadyClicked() && !mIsSearchBtnClicked) {
                mIsSearchBtnClicked = true;
                mPhoneBookPresenter.setIsAlreadyClicked(true);
                SearchFragment newFragment = new SearchFragment();
                newFragment.setDialogDismissListener(this);
                getChildFragmentManager().beginTransaction().add(newFragment,
                        "keyboard_dialog_fragment").commit();
                //canceling the contact item highlight.
                mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
                if (mContactAdapter != null) {
                    mContactAdapter.invalidateItemView();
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "list " + listPosition + " contact "
                + contactPosition);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_SEARCH_RESULT_TRIGGERED);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_ON_SEARCH_ITEM_CLICKED, "onSearchResultItemClicked position: "
                + listPosition);
        //create bundle info for contact information fragment
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mDeviceId);
        bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, contactPosition);
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                mEntryType);
        //adding shortcut id to bundle which is recieved through intent
        bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, getWidgetId());
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.setContactInfoBundle(bundle);
            mPhoneBookPresenter.onSearchResultItemClicked(listPosition);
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
        sLogUtility.info(PhoneHmiLogIds.EMERGENCY_ITEM_CLICKED);
        if (!mEmergencyNumbers.isEmpty()) {
            String number = mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX);
            if (number != null && !number.isEmpty()) {
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.EMERGANCY_NUMBER,
                        number + "emergency number", Log.INFO);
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
        if (!mEmergencyNumbers.isEmpty()) {
            String number = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (number != null && !number.isEmpty()) {
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                mCallDetailsPresenter.dial(number, mDeviceId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.TOW_NUMBER_IS_EMPTY, "contactlistfragment tow number is empty");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_LIST_IS_EMPTY,
                    "contactlistfragment emergency number list is empty");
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
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_SEARCH_ITEM_VIEW, "contactlistfragment setSearchItemView contactListCount: "
                + contactListCount);
        this.mSearchRelativeLayout = searchItemView;
        mDdJudgementState = mDriverDistractionPresenter.getDdState();
        if (mDdJudgementState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                || contactListCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
            setViewSoundEffects(false, mSearchRelativeLayout);
        } else {
            setViewSoundEffects(true, mSearchRelativeLayout);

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
     * @brief Overridden function called when favorite icon in contacts is clicked
     * @param view                : Instance of View object.
     * @param favoriteContactData : Details of clicked contact data
     */
    @Override
    public void onFavoriteIconClicked(FavoriteContactData favoriteContactData, View view) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            favoriteContactData.setDeviceId(mDeviceId);
            int i = view.getId();
            if (i == R.id.constraint_layout_favorite_container) {
                handleFavoriteListIconClick(favoriteContactData);
            } else if (i == R.id.constraint_layout_favorite_contact_list_item) {
                if (mContactsCount != PhoneHmiConstants.NO_CONTACTS_COUNT && mPhoneBookPresenter
                        != null) {
                    String dialNumber = favoriteContactData.getContactNumber();
                    mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                    mCallDetailsPresenter.processDial(mContext, mDeviceId, dialNumber);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.UNHANDLED_VIEW_CLICK,
                        "onFavoriteIconClicked Unhandled View click");
            }
        }
    }

    /**
     * @brief Overridden function called when browse enter pressed for favorite contacts.
     * @param favoriteContactData : Details of clicked contact data
     * @param view                : Instance of View object.
     */
    @Override
    public void onFavoriteBrowseEnterClick(FavoriteContactData favoriteContactData, View view) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            favoriteContactData.setDeviceId(mDeviceId);
            int i = view.getId();
            if (i == R.id.constraint_layout_favorite_contact_list_item_parent) {
                if (mContactsCount != PhoneHmiConstants.NO_CONTACTS_COUNT && mPhoneBookPresenter
                        != null) {
                    String dialNUmber = favoriteContactData.getContactNumber();
                    mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                    mCallDetailsPresenter.dial(dialNUmber, mDeviceId);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.UNHANDLED_VIEW_CLICK,
                        "onFavoriteIconClicked Unhandled View click");
            }
        }
    }


    /**
     * @brief Method used to update DB  when favorite list is changed.
     * @param newPosition         : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    @Override
    public void changeFavoriteContactListPosition(int newPosition, FavoriteContactData
            favoriteContactData) {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null && favoriteContactData != null) {
            mPhoneBookPresenter.changeFavoriteContactListPosition(newPosition, favoriteContactData);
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
        sLogUtility.info(PhoneHmiLogIds
                .CALL_LIST_FRAGMENT_ON_SCROLL_DONE, "onScrollDone position: "
                + position);
        int lastPosition = PhoneHmiConstants.CONSTANT_ZERO;
        int contactAdapterItemCount = PhoneHmiConstants.CONSTANT_ZERO;
        if (mContactAdapter != null) {
            contactAdapterItemCount = mContactAdapter.getItemCount();
            lastPosition = contactAdapterItemCount - PhoneHmiConstants.CONSTANT_ONE;
        } else {
            //Do nothing
        }
        mContactListView.stopScroll();
        mContactListView.scrollBy(PhoneHmiConstants.START_POSITION, position);
        int firstCompletelyVisibleItemPosition = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition();
        int firstVisibleItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
        int lastVisibleItemPosition = mLinearLayoutManager.findLastVisibleItemPosition();
        int lastCompletelyVisibleItemPosition = mLinearLayoutManager.findLastCompletelyVisibleItemPosition();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollDone position : " + position
                + " lastPosition" + lastPosition + " size : " + mContactsCount
                + " firstCompletelyVisibleItemPosition : " + firstCompletelyVisibleItemPosition
                + " firstVisibleItemPosition : " + firstVisibleItemPosition
                + " lastVisibleItemPosition : " + lastVisibleItemPosition
                + " lastCompletelyVisibleItemPosition : " + lastCompletelyVisibleItemPosition);
        //This is done to avoid the cut off issue while scrolling using page up/down scroll.
        if (firstCompletelyVisibleItemPosition != firstVisibleItemPosition
                && lastCompletelyVisibleItemPosition != lastPosition) {
            mContactListView.scrollToPosition(firstVisibleItemPosition);
            mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                        mContactListView.getLayoutManager(), contactAdapterItemCount);
        } else {
            //Do nothing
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CLF Tune nobe turned to left : " + stepSize);
        sLogUtility.info(PhoneHmiLogIds
                .CLF_CALL_LIST_FRAGMENT_ON_SCROLL_LEFT, "onScrollLeft stepSize: "
                + stepSize);
        if (isShowing() && !mIsAbcClicked && !mIsSearchBtnClicked) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION
                        || (mContactAdapter != null
                        && mContactAdapter.getItemCount() > PhoneHmiConstants.CONSTANT_ZERO
                        && mContactAdapter.getLastHighlightedPosition() == PhoneHmiConstants.INVALID_POSITION)) {
                    mSelectedItemPosition = mLinearLayoutManager.findLastVisibleItemPosition()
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CLF Tune nobe turned to right : " + stepSize);
        sLogUtility.info(PhoneHmiLogIds.CLF_ONSCROLL_RIGHT, stepSize, "onScrollRight"
                + stepSize);
        if (isShowing() && !mIsAbcClicked && !mIsSearchBtnClicked) {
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsListCount" + contactsListCount);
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
        if (isShowing() && !mIsAbcClicked && !mIsSearchBtnClicked
                && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
            mContactAdapter.onContactItemClick(itemView, mSelectedItemPosition);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_NOT_ACTIVE, "ContactListFragment notactive");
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
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
            mEntryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
            mContactAdapter.setEntryType(mEntryType);
            updateContactsList();
        }  else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "  arguments are null");
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAG_ARGUMENTS_NULL);
        }

        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            setIsShowing(true);
        } else {
            if (getFragmentManager() != null) {
                // flag for tune knob scroll is set to true only if the current tab is active.
                Fragment fragment = getFragmentManager().findFragmentById(R.id.frame_layout_phone_book_details);
                if (fragment != null && fragment.isVisible() && PhoneFragmentPresenter.getInstance()
                        .getLastViewedTab() == PhoneHmiConstants.TAB_ID_PHONE_BOOK) {
                    setIsShowing(true);
                    scrollToStart(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                } else {
                    sLogUtility.warn(
                            PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_CONTACTS_FRAGMENT_NULL);

                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Fragment Manager Null");
                sLogUtility.warn(
                        PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_FRAGNENT_MANAGER_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating contacts list.
     */
    public void updateContactsList() {
        TraceLog.entryLog();
        if (null != mContactAdapter) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_ADAPTER_NOT_NULL, "mContactAdapter not null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactAdapter not null");
            /*Fix added as part of CACDF-119317:To handle ANR, favourite list fetched in background thread*/
            Thread updateContactListThread = new Thread(() -> {
                //Running in background thread
                mDeviceId = mDeviceDetailsPresenter.getActivePhone();
                sLogUtility.info(PhoneHmiLogIds.CLF_UPDATE_CONTACT_LIST_BACKGROUND_THREAD_NAME,
                        "Current thread:" + Thread.currentThread().getName() + "mDeviceId:" + mDeviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId:" + mDeviceId
                        + "Current thread:" + Thread.currentThread().getName());
                if (mScreenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                    mFavoriteContactsList.clear();
                    mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                            PhoneHmiConstants.DEFAULT_PROFILE_ID);
                    if (mCallback != null) {
                        mCallback.setFavoriteContactsList(mFavoriteContactsList);
                    }
                    mContactsCount = mPhoneBookPresenter.getContactsListCount(mDeviceId);
                    mContactAdapter.setContactCount(mContactsCount, mDeviceId, mScreenId);
                    mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
                } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT) {
                    mSearchResultCount = mPhoneBookPresenter.getSearchResultCount();
                    mContactAdapter.setSearchResultCount(mSearchResultCount, mScreenId);
                } else {
                    //do nothing.
                }
                /*Handler to update main thread after background process*/
                mUpdateContactListHandler.post(() -> {
                    mDeviceId = mDeviceDetailsPresenter.getActivePhone();
                    sLogUtility.info(PhoneHmiLogIds.CLF_UPDATE_CONTACT_LIST_MAIN_THREAD_DEVICE_ID, mDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId inside handler:"
                            + mDeviceId);
                    mContactAdapter.notifyDataSetChanged();
                    //To update fast scroll length after search clear result
                    if (mContactListView != null) {
                        mContactListView.setScrollBarPageCountInitStatus(false);
                        mContactListView.calculatePageCount(mContactAdapter);
                    }
                    mListCount = mContactAdapter.getItemCount();
                    sLogUtility.info(PhoneHmiLogIds.LIST_COUNT, mListCount, "mListCount :");
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mListCount :" + mListCount);
                    initializeScrollBar();
                    setScrollVisibility();
                    handleAbcButtonVisibility();
                });
            });
            updateContactListThread.start();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_ADAPTER_NULL, "mContactAdapter : is null");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants
                    .TAG, "mContactAdapter : is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the entryType when tabs are switched
     */
    public void resetEntryType() {
        mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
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
            int lastScrolledPosition = position;
            sLogUtility.info(PhoneHmiLogIds.M_LAST_SCROLLED_POSITION,
                    lastScrolledPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLastScrolledPosition " + lastScrolledPosition);
            setContactListPosition(position);
            mSelectedItemPosition = position;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_M_LAST_SCROLLED_POSITION_MCONTACT_LIST_VIEW_NULL);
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
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
    }

    /**
     * @brief Method to handle click on favorite icon in favorite list.
     * @param favoriteContactData : Instance of FavoriteContactData.
     */
    private void handleFavoriteListIconClick(FavoriteContactData favoriteContactData) {

        mPhoneBookPresenter.removeFavoriteContact(favoriteContactData);
        mFavoriteContactsList.remove(favoriteContactData);
        sLogUtility.info(PhoneHmiLogIds.FAV_C_POSITION, favoriteContactData.getContactPosition(),
                "FavCPosition ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FavCPosition " + favoriteContactData
                .getContactPosition());
        mPhoneBookPresenter.updatePhoneBookData(favoriteContactData, mDeviceId, false);
        mRecentsPresenter.updateRecentData(favoriteContactData, mDeviceId, false);
        notifyDatachanges();
    }

    /**
     * @brief This method invoked to check the scrollBar visibility.
     */
    private void setScrollVisibility() {
        TraceLog.entryLog();
        if (mListPageScrollerFragment.isAdded() && mContactAdapter != null) {
            if (mContactAdapter.getItemCount() >= PhoneHmiConstants.SCROLL_MIN_ITEM_COUNT) {
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
            } else {
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId            : Device id of the connected phone.
     * @param favoriteContactList : List of updated favorites.
     */
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED, deviceId);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED_LIST,
                "onFavoriteContactsChanged contactlist" + favoriteContactList, Log.INFO);
        if (favoriteContactList != null && mFavoriteContactsList != null && mContactAdapter != null) {
            int favrtListSize = mFavoriteContactsList.size();
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_LIST_SIZE, favrtListSize);
            mFavoriteContactsList.clear();
            mFavoriteContactsList.addAll(favoriteContactList);
            if (mCallback != null) {
                mCallback.setFavoriteContactsList(favoriteContactList);
            }
            mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
            mContactAdapter.notifyDataSetChanged();
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_ON_FAVOURITE_CONTACTS_CHANGED_OR_MCONTACT_ADAPTER_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "one of the list is empty : received " + favoriteContactList
                            + " mFavoriteContactsList " + mFavoriteContactsList);
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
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
                if (!mIsFirstTimeScrolled) {
                    onInitialScrollInWidget();
                }
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition,
                        "Current position");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position" + mSelectedItemPosition);
                mIsFirstTimeScrolled = true;
                updateSelectionHighLight();
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition,
                        "Current position-");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position-" + mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED, "List item selection not updated");
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "list Item selection not updated");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLWCS_TUNE_KNOB_SCROLL_ADAPTOR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  method used update the list element selection highlight.
     */
    private void updateSelectionHighLight() {
        mContactListView.post(() -> {
            setContactListPosition(mSelectedItemPosition);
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
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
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
                mIsFirstTimeScrolled = true;
                updateSelectionHighLight();
                sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION, mSelectedItemPosition,
                        "Current position-");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current Position-" + mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.LIST_ITEM_SELECTION_NOT_UPDATED,
                        "list item Selection not updated");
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
        Objects.requireNonNull(getActivity()).runOnUiThread(() ->
                mContactListView.notifyExternalFastScrollFinished(true));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to change the list position
     *        of tune knob scroll initially in widget.
     */
    private void onInitialScrollInWidget() {
        if (mEntryType != null && (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType))) {
            mSelectedItemPosition = PhoneHmiConstants.START_POSITION;
        }
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_INITIAL_SCROLL_IN_WIDGET_POSITION,
                mSelectedItemPosition);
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
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
        }
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        sLogUtility.info(PhoneHmiLogIds.CLF_IS_SHOWING, mIsShowing, "isShowing:");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CLFisShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        sLogUtility.info(PhoneHmiLogIds.CLF_SET_SHOWING, "CLF" + isShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CLFsetIsShowing:" + isShowing);
        this.mIsShowing = isShowing;
        if (!isShowing) {
            // if screen is not active then scrolling should not be possible.
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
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
                sLogUtility.info(PhoneHmiLogIds.ADAPTER_DIAL_STATUS, adapterDialStatus,
                        " adapterDialStatus : ");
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
            sLogUtility.info(PhoneHmiLogIds.CONTACTS_NOTIFIED_DATA_CHANGE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contacts:notified data change");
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

    /***
     * @brief This method is used to update  emergency number.
     * @param emergencyNumbers : emergency number list.
     */
    public void updateEmergencyNumbers(List<String> emergencyNumbers) {
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
            mPhoneBookPresenter.setUpdatedEmergencyNumber(mEmergencyNumbers.get(
                    PhoneConstants.EMERGENCY_NUMBER_INDEX));
            mPhoneBookPresenter.setUpdatedTowingNumber(mEmergencyNumbers.get(
                    PhoneConstants.TOWING_NUMBER_INDEX));
            if (mContactAdapter != null) {
                mContactAdapter.updateEmergencyTowNumbers(mEmergencyNumbers);
            }
        }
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
        if (mContactAdapter != null) {
            mContactAdapter.setDdState(state);
        }
    }

    /**
     * @brief Get Text from ABC keyboard
     * @param textData : key pressed from ABC keyboard
     */
    @Override
    public void onTextChange(String textData) {
        if (mAbcSectionIndexList != null && textData != null && !textData.isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ABC_JUMP_TO_STRING, textData);
            int setAdapterPosition = PhoneHmiConstants.START_POSITION;
            String upperCaseStringData = textData.toUpperCase(Locale.ENGLISH);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "upperCaseStringData "
                    + upperCaseStringData);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_FINAL_ABC_JUMP_TO_STRING, upperCaseStringData);
            if (textData.equals(PhoneStringConstants.ABCJUMP_KEY_123)) {
                setAdapterPosition = mPhoneBookPresenter.getItemPositionForAbcJump123Key(mDeviceId,
                        PhoneBaseModel.getInstance().getVariantCountryCode());
                if (setAdapterPosition != PhoneConstants.INVALID_TYPE) {
                    setContactListPosition(setAdapterPosition + getPhoneBookFavoritesCount());
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PHONEBOOK_INVALID_ABC_JUMP_DIGITS_POSITION);
                }
            } else {
                for (AbcSectionIndex abcSectionIndex : mAbcSectionIndexList) {
                    if (abcSectionIndex != null
                            && abcSectionIndex.getCharacter() != null
                            && abcSectionIndex.getCharacter().equals(upperCaseStringData)) {
                        int contactPosition = abcSectionIndex.getIndex();
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactPosition "
                                + contactPosition);
                        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_CONTACT_TO_POSITION, contactPosition);
                        setAdapterPosition += contactPosition + getPhoneBookFavoritesCount();
                        setContactListPosition(setAdapterPosition);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AdapterPosition "
                                + setAdapterPosition);
                        break;
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.CLF_ON_TEXT_CHANGE_COMPARISON_FAILED);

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
            layoutManager.scrollToPositionWithOffset(setAdapterPosition, PhoneHmiConstants.START_POSITION);
            mSelectedItemPosition = setAdapterPosition;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_CONTACT_LIST_POSITION_VIEW_IS_NULL);
        }
    }

    /**
     * @brief Method to get count of favorites + search item + emergency numbers
     * @return int : returns the count of items
     */
    private int getPhoneBookFavoritesCount() {
        int phoneBookDefaultCount = PhoneHmiConstants.START_POSITION;
        boolean isTbmEnabled = mPhoneBookPresenter.getTbmConnectionStatus()
                == PhoneHmiConstants.DEFAULT_INDEX_ONE;
        sLogUtility.info(PhoneHmiLogIds.CLF_PB_COUNT_TBM_STATUS, isTbmEnabled);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tbm Status : " + isTbmEnabled);
        if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)) {
            phoneBookDefaultCount = PhoneHmiConstants.START_POSITION;
        } else {
            int favListSize = PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_ZERO;
            if (mFavoriteContactsList != null) {
                favListSize = mFavoriteContactsList.size();
            }
            if (favListSize == PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_ZERO
                    || favListSize >= PhoneHmiConstants.MAX_FAV_CONTACTS) {
                //header added for max / min favorites.
                phoneBookDefaultCount++;
            }
            phoneBookDefaultCount += favListSize + PhoneHmiConstants.DEFAULT_LIST_ITEM_COUNT;
            if (isTbmEnabled) {
                //if tbm is enabled, then both emergency and towing will be hidden.
                phoneBookDefaultCount -= PhoneHmiConstants.CONSTANT_TWO;
            } else {
                //if tbm is not enabled, then towing status is checked to calculate item count
                if (!getTowingEnabledStatus()) {
                    phoneBookDefaultCount--;
                }
            }
        }
        sLogUtility.info(PhoneHmiLogIds
                        .PHONE_CONTACT_LIST_DEFAULT_ASSISTANCE_COUNT, phoneBookDefaultCount,
                "Towing assistance enabled " + phoneBookDefaultCount);
        return phoneBookDefaultCount;
    }

    /**
     * @brief Method to find towing enabled status
     * @return boolean : returns the true  if towing assistance is enabled.
     */
    private boolean getTowingEnabledStatus() {
        boolean towingEnabledStatus = false;
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()
                && mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX) != null) {
            String towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            towingEnabledStatus = !towingNumber.isEmpty();
            sLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_FRAGMENT_TOWING_ASSIST_ENABLED, towingEnabledStatus,
                    "Towing Assistance enabled " + towingEnabledStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Towing Assistance Enabled "
                    + towingEnabledStatus);
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_GET_TOWING_ENABLED_STATUS_EMERGENCEY_NUMBER_IS_NULL);
        }
        return  towingEnabledStatus;
    }

    /**
     * @brief Method to handle abc button visibility
     */
    private void handleAbcButtonVisibility() {
        //check if screen is not search result and contacts count is greater than zero.
        //ABC jump is not needed for Japan market
        if (mScreenId == PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT
                || mContactsCount <= PhoneHmiConstants.NO_CONTACTS_COUNT
                || mPhoneBookPresenter.getCountryCode() == PhoneHmiConstants.CountryCode.JAPAN) {
            mAbcButton.setVisibility(View.GONE);
        } else {
            mAbcButton.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for ContactListFragment instance
         */
        private final WeakReference<ContactListFragment> mContactListFragment;

        /**
         * @brief Constructor
         * @param contactListFragment : ContactListFragment instance
         */
        public OnResumeHandler(ContactListFragment contactListFragment) {
            mContactListFragment = new WeakReference<>(contactListFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            ContactListFragment contactListFragmentInstance = mContactListFragment.get();
            if (contactListFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "contactListFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE_INSTANCE_IS_NULL);
                return;
            }
            int type = msg.what;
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
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);

        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_INVALID_CONTEXT);
        }
    }

    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {

        notifyDatachanges();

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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut Id is  : " + shortcutId);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SHORTCUT_ID, shortcutId);
        TraceLog.exitLog();
        return shortcutId;
    }

    /**
     * @brief Method used to enable or disable the letter popup
     * @param  isEnable : boolean reperesent to the enable status
     */
    private void enableLetterPopUp(boolean isEnable) {
        TraceLog.entryLog();
        mContactListView.setLetterPopupEnabled(isEnable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Enable letter popup  : " + isEnable);
        sLogUtility.info(PhoneHmiLogIds.ENABLE_LETTER_POPUP, isEnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method intimate about the  FastScrolling event
     * @param  isFastScrolling : boolean indicate the status of fastscrolling
     *         TRUE – Fast scroll started , FALSE  - Fast scroll ended
     */
    @Override
    public void onFastScrollInitiated(boolean isFastScrolling) {
        TraceLog.entryLog();
        mIsFastScrollingStatus = isFastScrolling;
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FAST_SCROLLING_STATUS, mIsFastScrollingStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFastScrolling  : " + mIsFastScrollingStatus);
        //inform the recyclerview about the  fast scroll finished
        if (!isFastScrolling) {
            mContactListView.notifyExternalFastScrollFinished(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display letter pop-up
     * @param letterPopupText : letter pop-up text
     */
    private void showLetterPopup(String letterPopupText) {
        TraceLog.entryLog();
        if (mContactListView != null) {
            mContactListView.updateLetterPopup(letterPopupText);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Show letter popup" + letterPopupText);
            sLogUtility.info(PhoneHmiLogIds.SHOW_LETTER_POPUP, letterPopupText);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact list is null");
        }
        TraceLog.exitLog();
    }

}
