/**
 * @file      RecentsListFragment.java
 * @brief     Fragment class used to show recent list, SID:Recents_Contact_8.4.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.CallLog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.RecentsListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.OnFastScrollStateChangeListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;


/**
 * @brief Class used to show recent list along with expand view.
 */
public class RecentsListFragment extends Fragment implements
        IRecentListItemListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        IHardControlsView, IBasePager, ICallDetailsView, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener, IPhoneBookView,
        OnFastScrollStateChangeListener, ITopActivityChangeListener {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Presenter instance of active call.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Presenter instance of active device
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of ListPageScrollerFragment
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Member for the RecyclerView to implement recent list
     */
    private FastScrollRecyclerView mRecentListView;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentPresenter;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * Instance of RecentsListAdapter.
     */
    private RecentsListAdapter mRecentsListAdapter;

    /**
     * Device address.
     */
    private String mDeviceId;

    /**
     * Variable to store adapter item count.
     */
    private int mListCount;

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
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable used for storing recents list count.
     */
    private int mRecentsListCount;

    /**
     * Variable used for storing view.
     */
    private View mView;

    /**
     * Variable used for current list type .
     */
    private int mCurrentRecentListType = 0;

    /**
     * Variable used to give the intimation for update the UI after the scroll completion
     * of Recyclerview.
     */
    private boolean mIsUpdateViewOnScrollComplete;

    /**
     * Variable used to store the current scroll status of RecyclerView.
     */
    private boolean mIsScrolling;

    /**
     * Instance of Scroll Fragment
     */
    private ScrollBarFragment mScrollBarFragment;

    /**
     * Instance of BankScroller
     */
    private BankScroller mBankScroller;

    /**
     * ArrayList of callType
     */
    private ArrayList<String> mCallType;

    /**
     * Variable for store active status of fragment
     */
    private boolean mFragmentActive = false;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;

    /**
     * Instance of OnScrollListener
     */
    private final RecyclerView.OnScrollListener mScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
            super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Adding Listerners to recycle view for 8.4 & 10.1P");
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                //CACDF-32620 - Function to update the up/down arrow button
                if (mRecentsListAdapter != null) {
                    mDisplacement = mScrollBarFragment.onScrollComplete(mRecentListView);
                    mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager, mRecentsListAdapter.getItemCount());
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to 7 & 10.25 recycle view");
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                        mRecentListView.getLayoutManager(), mRecentsListAdapter.getItemCount());
            }

            if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            }

            sLogUtility.info(PhoneHmiLogIds.PHONE_RECENTS_LIST_FRAGMENT_ON_SCROLLED_POSITION, mScrolledPosition,
                    "RecentsListFragment onScrolled mScrolledPosition" + mScrolledPosition);
        }

        // Callback method to be invoked when RecyclerView's scroll state changes.
        @Override
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            // CACDF-126553 : checking 1st visible item and tune knob selected item for resetting any scroll
            // happen  rather than tune knob
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);

            switch (newState) {

                case RecyclerView.SCROLL_STATE_SETTLING:
                    mIsScrolling = true;
                    break;

                case RecyclerView.SCROLL_STATE_IDLE:
                    mIsScrolling = false;
                    //if there is any need of UI updation pending due
                    // to switch tab performing here
                    if (mIsUpdateViewOnScrollComplete) {
                        mIsUpdateViewOnScrollComplete = false;
                        changeCallList();
                    }
                    break;

                case RecyclerView.SCROLL_STATE_DRAGGING:
                    mIsScrolling = true;
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "on ScrollstateChanged , deafult triggered");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_RECENTS_LIST_FRAGMENT_SCROLL_STATE_DEFAULT,
                            "default triggered");
                    break;
            }
        }
    };

    /**
     * @brief Constructor used to set RecentsListFragment values.
     */
    public RecentsListFragment() {
        TraceLog.entryLog();
        mRecentPresenter = RecentsPresenter.getInstance(mContext);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                RecentsListFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its UI view.
     * @param inflater : LayoutInflater object that can be used to inflate any
     *                             views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mView = inflater.inflate(R.layout.fragment_recents_list, container, false);
        mContext = mView.getContext();
        setUiInit();
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mRecentListView.setLayoutManager(mLinearLayoutManager);
        BounceViewHelper.addRecyclerView(mRecentListView);
        mRecentListView.setStateChangeListener(this);
        if (mDeviceDetailsPresenter != null && mRecentPresenter != null) {
            mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            mRecentsListCount = mRecentPresenter.getRecentsListCount(mDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId = " + mDeviceId
                    + "_mRecentsListCount_" + mRecentsListCount);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_LIST_FRAGMENT_ON_CREATE_RECENTS_COUNT, mRecentsListCount);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_DEVICE_ID, mDeviceId,
                    "mDeviceId = " + mDeviceId);
            mRecentListView.getRecycledViewPool().clear();
            mRecentsListAdapter = new
                    RecentsListAdapter(getContext(), this, mRecentsListCount);
            mRecentListView.setAdapter(mRecentsListAdapter);
            notifyDatachanges();
            setActiveStatus(true);
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 8.4");
                mScrollBarFragment = new ScrollBarFragment();
                getChildFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout_recent_list_scroll_container,
                                mScrollBarFragment).commit();
                mRecentListView.setFastScrollEnabled(false);
                mScrollBarFragment.addScrollFragmentInteractionListener(this);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 7 & 10.25");
                mListPageScrollerFragment = new ListPageScrollerFragment();
                getChildFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout_recent_list_scroll_container,
                                mListPageScrollerFragment).commit();
                mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
            }

            mRecentListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                    .OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    initializeScrollBar();
                    mRecentListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            });
            mRecentPresenter.addRecentListViewListener(new ContactInfoFragment.IRecentListViewListener() {
                @Override
                public void onDisplayRecentList(boolean status) {
                    sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_EXIT_RECENT_LIST, status);
                    setIsShowing(status);
                }
            });
            //Listener to update the up/down arrow buttons on navigating to list top/bottom
            mRecentListView.addOnScrollListener(mScrollListener);
            mCallDetailsPresenter.addView(this);
            mDeviceDetailsPresenter.addTopActivityChangeListener(this);
            mPhoneBookPresenter.addView(this);
            mHardControlsPresenter.addHardControlsStateChangeListener(this);
            mListCount = mRecentsListAdapter.getItemCount();
            mEmergencyNumbers = mRecentPresenter.getEmergencyNumbers();
        }
        TraceLog.exitLog();
        return mView;
    }


    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        setIsShowing(false);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        mFragmentActive = false;
        mCallDetailsPresenter.removeView(this);
        mDeviceDetailsPresenter.removeTopActivityChangeListener(this);
        mPhoneBookPresenter.removeView(this);
        if (mRecentListView != null) {
            mRecentListView.removeOnScrollListener(mScrollListener);
        }
        if (mRecentPresenter != null) {
            mRecentPresenter.removeRecentListViewListener();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_RLF_ON_PAGE_SELECTED);
        mIsFirstTimeScrolled = false;
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
        /*if (mRecentsListAdapter != null) {
            mRecentsListAdapter.updateSelectedListItem(mSelectedItemPosition);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "RecentListFragmentListFragment onPageSelected mRecentsListAdapter is null");
            sLogUtility.warn(PhoneHmiLogIds.RLF_OPS_MRCNTS_LIST_ADPTR_NULL);
        }*/
        setIsShowing(true);

        //CACDF-149251 : Fix for scroll bar stuck on exit from dm screen
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext) && mRecentListView != null) {
            mRecentListView.scrollToPosition(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        }

        //Needs to add the Globallayout listener for the functionality of scrollbar while the page is swiped
        if (mRecentListView != null) {
            mRecentListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                    .OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    initializeScrollBar();
                    mRecentListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_RLF_ON_PAGE_UNSELECTED);
        mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        setContactListPosition(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        // Fix to start the list screen from the first line, when user return to the
        // phonebook after switching to another screen while scrolling the phonebook
        if (mRecentListView != null) {
            mRecentListView.stopScroll();
        }
        if (mRecentsListAdapter != null) {
            mRecentsListAdapter.invalidateItemView();
        }
        setIsShowing(false);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        TraceLog.exitLog();
    }

    @Override
    public void onTabClicked(boolean status) {

    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        Fragment fragment = null;
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mFragmentLog.logOnResume();
        if (getFragmentManager() != null) {
            fragment = getFragmentManager().findFragmentById(R.id.frame_layout_recents);
        }
        if (fragment != null && fragment.isVisible()) {
            //scroll active status is set according to the vehicle variants.
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        == PhoneHmiConstants.TAB_ID_RECENTS_EPF) {
                    setIsShowing(true);
                }
            } else {
                if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        == PhoneHmiConstants.TAB_ID_RECENTS) {
                    setIsShowing(true);
                } else {
                    sLogUtility.warn(
                            PhoneHmiLogIds.RECENT_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_RECENTS_FRAGMENT_NULL);
                }
            }
        }
        /*Fix for CACDF-6634 Start*/
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/
        mRecentListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mRecentListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        Fragment fragment = null;
        mFragmentLog.logOnPause();
        //fix for CACDF-33371
        if (getFragmentManager() != null) {
            fragment = getFragmentManager().findFragmentById(R.id.frame_layout_recents);
        }
        if (fragment != null && fragment.isVisible() && PhoneFragmentPresenter.getInstance().getLastViewedTab()
                == PhoneHmiConstants.TAB_ID_RECENTS && mRecentsListAdapter != null) {
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            mIsFirstTimeScrolled = false;
            mRecentsListAdapter.invalidateItemView();
        } else {
            sLogUtility.warn(
                    PhoneHmiLogIds
                            .RECENT_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_RECENTS_FRAGMENT_NULL);
        }
        setIsShowing(false);
        mFragmentLog.logOnPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update Recent list.
     */
    public void updateRecentsList() {
        TraceLog.entryLog();
        if (null != mRecentsListAdapter && mRecentPresenter != null) {
            mRecentListView.setScrollBarPageCountInitStatus(false);
            mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                //before taking recent list count,need to inform presenter about the current
                //selected call type other wise presenter will return list count for default all call type
                mRecentPresenter.setRecentListType(mCurrentRecentListType);
            } else {
                //do nothing
            }
            mRecentsListCount = mRecentPresenter.getRecentsListCount(mDeviceId);
            sLogUtility.info(PhoneHmiLogIds.RECENTS_LIST_FRAGMENT_UPDATE_RECENTS_COUNT, mRecentsListCount);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_ADAPTER, "mRecentsListAdapter not null");
            mRecentsListAdapter.setRecentsCount(mRecentsListCount, mDeviceId);
            notifyDatachanges();
            mListCount = mRecentsListAdapter.getItemCount();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mListCount :" + mListCount);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_COUNT, mListCount,
                    "mListCount :" + mListCount);
            setScrollVisibility();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update Recent list.
     */
    public void setUiInit() {
        TraceLog.entryLog();
        mRecentListView = mView.findViewById(R.id.recycler_view_recents_list);
        FrameLayout recentCallTypeLayout = mView.findViewById(R.id.frame_layout_call_type);
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            recentCallTypeLayout.setVisibility(View.GONE);
        } else {
            recentCallTypeLayout.setVisibility(View.VISIBLE);
            mCallType = new ArrayList<>();
            mCallType.add("phone_recents_all_calls");
            mCallType.add("phone_recents_incoming_calls");
            mCallType.add("phone_recents_outgoing_calls");
            mCallType.add("phone_recents_missed_calls");
            mBankScroller = BankScroller.getInstance(mCallType, "app_grp_vtl_arr_bt_bg",
                    "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg", mRecentPresenter.getRecentListType());
            FragmentTransaction bankScrollerFragmentTransaction = getChildFragmentManager().beginTransaction();
            bankScrollerFragmentTransaction.replace(R.id.frame_layout_call_type, mBankScroller);
            bankScrollerFragmentTransaction.commitAllowingStateLoss();
            mBankScroller.setIsStringId(true);
            mBankScroller.setClickListener(new BankScroller.ItemClickListener() {
                @Override
                public void onItemClick(String item) {

                }

                @Override
                public void onItemClick(String item, int index) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onItemClickIndex = "
                            + index);
                    if (index == PhoneHmiConstants.INCOMING_INDEX
                            && mRecentsListAdapter != null) {
                        mCurrentRecentListType = CallLog.Calls.INCOMING_TYPE;
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "incoming");
                    } else if (index == PhoneHmiConstants.OUTGOING_INDEX
                            && mRecentsListAdapter != null) {
                        mCurrentRecentListType = CallLog.Calls.OUTGOING_TYPE;
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "outgoing");
                    } else if (index == PhoneHmiConstants.MISSED_INDEX
                            && mRecentsListAdapter != null) {
                        mCurrentRecentListType = CallLog.Calls.MISSED_TYPE;
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "missed");
                    } else {
                        mCurrentRecentListType = PhoneHmiConstants.NO_CONTACTS_COUNT;
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "all");
                    }
                    sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_FLAG_STATUS, mIsScrolling);
                    if (mIsScrolling) {
                        //Recycler view is currently scrolling.Once it settle down
                        // to idle need to update the UI
                        mIsUpdateViewOnScrollComplete = true;
                        mRecentListView.stopScroll();
                    } else {
                        //Recycler view is currently idle state.Updating UI
                        mIsUpdateViewOnScrollComplete = false;
                        changeCallList();
                    }
                    setScrollVisibility();
                    TraceLog.exitLog();

                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        if (mRecentsListAdapter != null) {
            // CACDF-30317 : To handle IndexOutofBounds Exception
            // caused due to inconsistant updation of list while scrolling.
            mRecentListView.getRecycledViewPool().clear();
            mRecentsListAdapter.notifyDataSetChanged();
        }
    }


    /**
     * @brief Method used for updating scroll position of recents list.
     */
    public void scrollToStart(int position) {
        TraceLog.entryLog();
        if (null != mRecentListView) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Scroll position = " + position);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_SCROLL_POSITION, position,
                    "Scroll position = " + position);
            //CACDF-157767 : Checking for camera opened for maintaining the
            // last mode
            if (!mIsCameraOpened) {
                setContactListPosition(position);
                mSelectedItemPosition = position;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set contact list position to a specified position
     * @param setAdapterPosition : represents the list index
     */
    private void setContactListPosition(int setAdapterPosition) {
        sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_SET_RECENT_LIST_POSITION_TO,
                setAdapterPosition);
        if (mRecentListView != null) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mRecentListView.getLayoutManager();
            layoutManager.scrollToPositionWithOffset(setAdapterPosition, PhoneHmiConstants.START_POSITION);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RLF_SCLP_MRCNT_LIST_VIEW_NULL);
        }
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
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentsData : Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsData(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentPresenter.getRecentData(index, mDeviceId);
    }

    /**
     * @brief Method used for fetching the single  missed contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentsData : Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsMissedCallData(int index, String deviceId) {
        return mRecentPresenter.getRecentMissedCallData(index, mDeviceId);
    }

    /**
     * @brief Method used for fetching the single  outgoing contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentsData : Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsOutGoingCallData(int index, String deviceId) {
        return mRecentPresenter.getRecentOutGoingCallData(index, mDeviceId);
    }

    /**
     * @brief Method used for fetching the single  incoming contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     * @return RecentsData : Instance of RecentsData.
     */
    @Override
    public RecentData getRecentsInComingCallData(int index, String deviceId) {
        return mRecentPresenter.getRecentIncomingCallData(index, mDeviceId);
    }

    /**
     * @brief Method used for getting recents list count.
     * @return int : Returns the recent list count.
     */
    @Override
    public int getRecentsListCount() {
        return mRecentPresenter.getRecentsListCount(mDeviceId);
    }

    /**
     * @brief Method used to load fragment on recent item click.
     * @param index : Index of the list item.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void onRecentItemClicked(int index, String deviceId) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, deviceId);
        bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, index);
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY);
        bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_CALL_TYPE,
                mCurrentRecentListType);
        if (mRecentPresenter != null) {
            mRecentPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO, bundle);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RLF_ORIC_RCNTS_PRSNTR_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_RECENT_DEVICE_ID, deviceId,
                "device id " + deviceId);
        setIsShowing(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of RecyclerView item.
     * @param position : current position.
     */
    @Override
    public void onTouch(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        TraceLog.entryLog();
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_ACTIVE_STATUS, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        sLogUtility.info(PhoneHmiLogIds.RLF_IS_SHOWING, mIsShowing, "isShowing:");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RLF isShowing:" + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setIsShowing:" + isShowing);
        sLogUtility.info(PhoneHmiLogIds.RLF_SET_SHOWING, "RLF" + isShowing);
        this.mIsShowing = isShowing;
        if (!isShowing) {
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            if (mRecentsListAdapter != null) {
                mRecentsListAdapter.invalidateItemView();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.SET_IS_SHOWING_RECENT_LIST_ADAPTER_NULL);
            }
        }
    }

    /**
     * @brief This method invoked when the list has been scrolled in 7 and 10.25 screens
     * @param position : position of scroll to be done
     */
    @Override
    public void onScrollDone(int position) {
        if (PhoneUtilities.isTenPointTwoFiveOrSevenVariant(mContext)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollDone : " + position);
            sLogUtility.info(PhoneHmiLogIds.RLF_ON_SCROLL_DONE_SEVEN, position);
            mRecentListView.stopScroll();
            mRecentListView.scrollBy(PhoneHmiConstants.START_POSITION, position);

            // CACDF-126553 : checking 1st visible item and tune knob selected item for resetting any scroll
            // happen  rather than tune knob
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);
        }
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollDone 8.4 pos: " + position
                + "islongpress : " + isLongPress + "isThumDragging: " + isThumbDragging);
        sLogUtility.info(PhoneHmiLogIds.RLF_ON_SCROLL_DONE_EIGHT_POINT_FOUR, position);

        // CACDF-126553 : checking 1st visible item and tune knob selected item for resetting any scroll
        // happen  rather than tune knob
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);

        if ((mRecentListView != null) && (mContext != null)) {
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    || PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                if (mRecentListView.getAdapter() != null && mLinearLayoutManager != null) {
                    mRecentListView.stopScroll();
                    mLinearLayoutManager.scrollToPositionWithOffset(position, PhoneHmiConstants.CONST_NUMBER_ZERO);
                    mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mRecentListView.getAdapter().getItemCount());
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to check the scrollBar visibility.
     */
    private void setScrollVisibility() {
        TraceLog.entryLog();
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            //for variants other than 8.4 and 10.1L
            if (mListPageScrollerFragment.isAdded()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentsListCount:" + mRecentsListCount);
                boolean scrollVisibility = (mRecentsListCount >= PhoneHmiConstants.SCROLL_MIN_ITEM_COUNT);
                mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(scrollVisibility);
            } else {
                sLogUtility.info(PhoneHmiLogIds.RLF_SET_SCROLL_VISIBILITY_LIST_PAGE_FRAGMENT_NOT_ADDED);
            }
        } else {
            if (mScrollBarFragment.isAdded()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "8.4/10.1L mRecentsListCount:" + mRecentsListCount);
                boolean scrollVisibility = (mRecentsListCount >= PhoneHmiConstants
                        .SCROLL_MIN_ITEM_COUNT_EIGHT_POINT_FOUR);
                mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(scrollVisibility);
            } else {
                sLogUtility.info(PhoneHmiLogIds.RLF_SET_SCROLL_VISIBILITY_SCROLL_BAR_FRAGMENT_NOT_ADDED);
            }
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
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && isResumed() && getUserVisibleHint() && isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_SCROLL_LEFT,
                    "mScrollRotation " + mScrollRotation
                            + " stepSize : " + stepSize
                            + " mSelectedItemPosition : " + mSelectedItemPosition);
            changeListItemPositionUp(stepSize);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CONTACT_LIST_FRAGMENT_INVALID,
                    "ContactListFragment not active");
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
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && isResumed() && getUserVisibleHint() && isShowing()) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "onScrollRight" + stepSize);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_SCROLL_RIGHT,
                    "stepSize " + stepSize + " mSelectedItemPosition " + mSelectedItemPosition);
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_RIGHT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
                sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_SCROLL_RIGHT_ROTATION,
                        "mScrollRotation " + mScrollRotation
                                + " mSelectedItemPosition " + mSelectedItemPosition);
            }
            changeListItemPositionDown(stepSize);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CONTACT_LIST_FRAGMENT_INACTIVE,
                    "ContactListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        //CACDF-174415: To avoid handling browse-enter event when DM or DND screen is showing.
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && !mDeviceDetailsPresenter.isDeviceListShowing()
                && !isDnDSettingsShowing() && !isDeviceSettingsShowing()
                && isResumed() && getUserVisibleHint() && isShowing()
                && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            if (mRecentsListAdapter != null && mRecentsListAdapter.getAdapterDialStatus()) {
                mRecentsListAdapter.onRecentContactClicked(mSelectedItemPosition);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RLF_OBE_MRCNTS_LIST_ADPTR_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RLF_NOT_ACTIVE);
        }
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
            if (mRecentsListAdapter != null) {
                boolean isDialEnable = mCallDetailsPresenter.isDialFeatureEnable();
                boolean adapterDialStatus = mRecentsListAdapter.getAdapterDialStatus();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isDialEnable : " + isDialEnable
                                + " adapterDialStatus : " + adapterDialStatus);
                sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CALL_STATUS_ENABLED, isDialEnable,
                        "isDialEnable : " + isDialEnable);
                sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_ADAPTER_STATUS, adapterDialStatus,
                        " adapterDialStatus : " + adapterDialStatus);
                if (isDialEnable != adapterDialStatus) {
                    notifyDatachanges();
                } else {
                    // Do nothing
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RLF_CSC_CALLDATA_LIST_OR_MCNTCT_ADPTR_VALUE_NULL);
            }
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
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mRecentsListAdapter != null) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_ITEM_POSITION,
                    "current position " + mSelectedItemPosition
                            + " mIsFirstTimeScrolled " + mIsFirstTimeScrolled);

            mIsFirstTimeScrolled = true;
            mRecentListView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mRecentListView.scrollToPosition(mSelectedItemPosition);
                    mRecentListView.getRecycledViewPool().clear();
                    mRecentsListAdapter.updateSelectedListItemPosition(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_ITEM_POSITION, mSelectedItemPosition,
                    "current position" + mSelectedItemPosition);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_ITEM_POSITION_INVALID, mSelectedItemPosition,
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
        if (mListCount != PhoneHmiConstants.DEFAULT_INDEX_ZERO && mRecentsListAdapter != null) {
            sLogUtility.info(PhoneHmiLogIds.RLF_CHANGE_ITEM_POSITION,
                    "SelectedItemPosition " + mSelectedItemPosition
                            + " mIsFirstTimeScrolled " + mIsFirstTimeScrolled);
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            mRecentListView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mRecentListView.scrollToPosition(mSelectedItemPosition);
                    mRecentsListAdapter.updateSelectedListItemPosition(mSelectedItemPosition);
                }
            });
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "changeListItemPositionDown "
                    + mSelectedItemPosition);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_CURRENT_POSITION, mSelectedItemPosition,
                    "current position" + mSelectedItemPosition);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_CURRENT_POSITION_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to validate and set list position.
     * @param position : current position.
     */
    private void validateAndSetListPosition(int position) {
        if (isAdded() && isVisible() && getUserVisibleHint()) {
            if (mSelectedItemPosition > mRecentsListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = mRecentsListCount - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "validateAndSetListPosition:"
                    + mSelectedItemPosition + " mListCount " + mListCount
                    + " mRecentsListCount " + mRecentsListCount);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_POSITION,
                    "Position:" + mSelectedItemPosition + " mListCount " + mListCount
                            + " mRecentsListCount " + mRecentsListCount);
        }
    }

    /**
     * @brief This method is used to set mIsCameraOpened
     * @param isCameraOpened : camera opened status
     */
    public void setIsCameraOpened(boolean isCameraOpened) {
        this.mIsCameraOpened = isCameraOpened;
    }

    /**
     * @brief This method is used to get the actual enabled position when scrolled right.
     * @param position : current position.
     * @return int : Return the actual position when scrolled right.
     */
    private int getActualPositionOnScrollRight(int position) {
        int actualPosition;
        for (actualPosition = position; actualPosition < mListCount; actualPosition++) {
            RecentData recentData = mRecentPresenter.getRecentData(actualPosition, mDeviceId);
            if (recentData.isItemEnabled()) {
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actual position:" + actualPosition);
        sLogUtility.info(PhoneHmiLogIds
                        .PHONE_RECENTS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT, actualPosition,
                "actual position:" + actualPosition);
        return actualPosition;
    }


    /**
     * @brief This method is used to get the actual enabled position when scrolled left.
     * @param position : current position.
     * @return int : Return the actual position when scrolled left.
     */
    private int getActualPositionOnScrollLeft(int position) {
        int actualPosition;
        for (actualPosition = position; actualPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO;
             actualPosition--) {
            RecentData recentData = mRecentPresenter.getRecentData(actualPosition, mDeviceId);

            if (recentData.isItemEnabled()) {
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actual position:" + actualPosition);
        sLogUtility.info(PhoneHmiLogIds
                        .PHONE_RECENTS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT, actualPosition,
                "actual position:" + actualPosition);
        return actualPosition;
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
     * @brief Overridden function used to close PU0047 popup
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
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        //Do Nothing
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactDataList) {
        //Do Nothing
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName,
                                         String searchResultNumber, String searchText, int searchResultCount) {
        //Do Nothing
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing
    }

    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do Nothing
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do Nothing
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothing
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing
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
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && mRecentsListAdapter != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
            mRecentsListAdapter.updateEmergencyNumbers(mEmergencyNumbers);
            mRecentsListAdapter.notifyDataSetChanged();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_EMERGENCY_NUMBER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Notifies fast scroll start dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStart() {
        // CACDF-126553 : checking 1st visible item and tune knob selected item for resetting any scroll
        // happen  rather than tune knob
        mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID);

    }

    /**
     * @brief Notifies fast scroll end dragging thumb in recycle view
     */
    @Override
    public void onFastScrollStop() {
        // Do nothing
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
                    "Favorite_contacts_fragment packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                mIsCameraOpened = false;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_PACKAGE_NAME_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CAMERA_OPENED_STATUS, mIsCameraOpened);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for RecentsListFragment instance
         */
        private final WeakReference<RecentsListFragment> mRecentsListFragment;

        /**
         * @brief Constructor
         * @param recentsListFragment : RecentsListFragment instance
         */
        public OnResumeHandler(RecentsListFragment recentsListFragment) {
            mRecentsListFragment = new WeakReference<>(recentsListFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            RecentsListFragment recentsListFragmentInstance = mRecentsListFragment.get();
            if (recentsListFragmentInstance == null) {
                sLogUtility.warn(PhoneHmiLogIds.RLF_HM_RLF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                recentsListFragmentInstance.handleOnResume();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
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
            mEmergencyNumbers = mRecentPresenter.getEmergencyNumbers();
            if (mEmergencyNumbers != null) {
                mRecentsListAdapter.updateEmergencyNumbers(mEmergencyNumbers);
            }
            //CACDF-157767 : resetting camera value to default.
            mIsCameraOpened = false;
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mFragmentActive = true;
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
        }
    }

    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        if (mFragmentActive && mContext != null && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                && mBankScroller != null) {
            mBankScroller.notifyLanguageChange();
        }
        notifyDatachanges();
    }

    /**
     * @brief Method invoked during scroll bar initialization
     */
    public void initializeScrollBar() {
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mListPageScrollerFragment.initialize(mRecentListView.getHeight());
            mRecentListView.calculatePageCount(mRecentsListAdapter);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners "
                    + "to recycle view for 8.4");
            int initialPosition = mRecentListView.computeVerticalScrollOffset();
            if (mContext != null && mContext.getResources() != null) {
                int itemHeight = (int) mContext.getResources().getDimension(R.dimen.recent_item_list_height);
                if (mDisplacement > PhoneHmiConstants.DEFAULT_ZERO) {
                    mScrollBarFragment.initialize(itemHeight, mDisplacement, mRecentListView);
                } else {
                    mScrollBarFragment.initialize(itemHeight, initialPosition, mRecentListView);
                    mDisplacement = initialPosition;
                }
                // updating up/down SK buttons in scroll bar
                if (mLinearLayoutManager != null && mRecentsListAdapter != null) {
                    mScrollBarFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mRecentsListAdapter.getItemCount());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adapter Count  : "
                            + mRecentsListAdapter.getItemCount());
                }
            }
        }
        setScrollVisibility();
    }

    /**
     * @brief Method invoked during switching call tabs for updating UI with corresponding call logs
     */
    private void changeCallList() {
        TraceLog.entryLog();
        if (mRecentPresenter != null && mRecentsListAdapter != null && !mIsScrolling && mRecentListView != null
                && mLinearLayoutManager != null) {
            mRecentListView.getRecycledViewPool().clear();
            mLinearLayoutManager.removeAllViews();
            mRecentPresenter.setRecentListType(mCurrentRecentListType);
            mRecentsListCount = mRecentPresenter.getRecentsListCount(mDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentsListCount on "
                    + "clicking : " + mRecentsListCount + " mCurrentRecentListType "
                    + mCurrentRecentListType);
            sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CHANGE_CALL_LIST,
                    new Integer[]{mRecentsListCount, mCurrentRecentListType});
            mRecentsListAdapter.setRecentsCount(mRecentsListCount, mDeviceId);
            mRecentsListAdapter.setCallType(mCurrentRecentListType);
            mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;
            mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_LIST_NULL,
                    "recentsListView instance is null");
        }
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
            sLogUtility.info(PhoneHmiLogIds.RLF_IS_DSS_DSF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.RLF_IS_DSS_SHOWING, isShowing);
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
            sLogUtility.info(PhoneHmiLogIds.RLF_IS_DNDSS_DNDSLF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.RLF_IS_DNDS_SHOWING, isShowing);
        TraceLog.exitLog();
        return isShowing;
    }

}
