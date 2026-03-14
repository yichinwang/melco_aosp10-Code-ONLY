

/**
 * @file        FavoriteContactsFragment.java
 * @brief       Class used to show Favorite Contacts Fragment SID:Favorite_Contacts_8.4
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.CreateShortcutActivity;
import com.mitsubishielectric.ahu.app.phone.FavoritiContactItemDecorator;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.FavoriteContactListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FavoriteScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This class is used to show Favorite Contacts Fragment
 */
public class FavoriteContactsFragment extends Fragment implements IBasePager,
        IFavoriteListItemListener, FavoriteContactListAdapter.IFavoriteMoveListener,
        IPhoneBookView, FavoriteScrollBarFragment.ScrollFragmentInteractionListener, ICallDetailsView,
        IHardControlsView, IMarketTypeChangeListener, ITopActivityChangeListener {

    /**
     * Integer constants represent the column count
     */
    public static final int COLUMN_COUNT = 4;

    /**
     * Request code for add favorite.
     */
    public static final int REQUEST_CODE_ADD_FAVORITE = 1000;

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of ItemTouchHelper.Callback
     */
    private FavoriteContactItemMoveCallBack mCallback;

    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Variable to store object of GridLayoutManager for recyclerview.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Device id of active phone
     */
    private String mDeviceId;

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Instance of ContactExpandableListAdapter class.
     */
    private FavoriteContactListAdapter mContactAdapter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Stores emergency number.
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of Fragment Log
     */
    private FragmentLog mFragmentLog;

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

    //CACDF-38326 - Adding instance of StatusBarManager for showing call details on favorite screen
    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = false;

    /**
     * Variable to store the active status.
     */
    private boolean mIsDialEnable = true;

    /**
     * Instance of FavoriteScrollBarFragment
     */
    private FavoriteScrollBarFragment mScrollBarFragment = new FavoriteScrollBarFragment();

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Hashmap holding deviceId and scroll position
     */
    private HashMap<String, Integer[]> mDeviceScrollPositionMap = new HashMap<>();

    /**
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;

    /**
     * @brief Instance of OnScrollListener
     */
    private final RecyclerView.OnScrollListener mScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
            super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding Listerners to recycle view for 8.4");
            mDisplacement = mScrollBarFragment.onScrollComplete(mContactListView);
            mScrollBarFragment.updateUpDownVisibility(mGridLayoutManager, mContactAdapter.getItemCount());
        }
    };


    /**
     * @brief Constructor used to set FavoriteContactsFragment values.
     */
    public FavoriteContactsFragment() {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, FavoriteContactsFragment.class.getSimpleName());
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mOnResumeHandler = new OnResumeHandler(this);
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                 fragment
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
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, FavoriteContactsFragment.class.getSimpleName());
        //CACDF-38326 - Get instance of StatusBarManager
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mFragmentLog.logOnCreateView();
        mContext = getContext();
        mPhoneBookPresenter.addView(this);
        mPhoneBookPresenter.addMarketTypeChangeListener(this);
        mCallDetailsPresenter.addView(this);
        mDeviceDetailsPresenter.addTopActivityChangeListener(this);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        setActiveStatus(true);
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            if (mEmergencyNumbers != null) {
                mPhoneBookPresenter.setUpdatedEmergencyNumber(mEmergencyNumbers.get(
                        PhoneConstants.EMERGENCY_NUMBER_INDEX));
                mPhoneBookPresenter.setUpdatedTowingNumber(mEmergencyNumbers.get(
                        PhoneConstants.TOWING_NUMBER_INDEX));
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
        }
        View view = inflater.inflate(R.layout.fragment_favorite_contact, container, false);
        showFavoriteContactsList(view);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Show the favorite contact list and implementing scroll listeners for the recyclerview.
     * @param view : Inflated parent view
     */
    private void showFavoriteContactsList(View view) {
        TraceLog.entryLog();
        mContactListView = view.findViewById(R.id.recycler_view_favorite_contact_list);
        mGridLayoutManager = new GridLayoutManager(mContext, COLUMN_COUNT);
        mContactListView.setLayoutManager(mGridLayoutManager);
        mContactListView.addItemDecoration(new FavoritiContactItemDecorator((int) mContext.getResources()
                .getDimension(R.dimen.favorite_contact_list_item_margin_bottom)));
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding ScrollFragment to the layout 8.4");
        getChildFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_device_settings_scroll_container,
                        mScrollBarFragment).commit();
        mContactListView.setFastScrollEnabled(false);
        mScrollBarFragment.addScrollFragmentInteractionListener(this);
        mContactListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mContactListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        mContactListView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                invalidateTuneKnobSelection();
                TraceLog.exitLog();
                return false;
            }
        });
        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        LinearLayout containerLayout = view.findViewById(R.id.linear_layout_contact_list_control_container);
        mContactListView.addOnScrollListener(mScrollListener);
        containerLayout.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                invalidateTuneKnobSelection();
                TraceLog.exitLog();
                return false;
            }
        });
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        if (null == mContactListView.getAdapter()) {
            mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID);
            if (mFavoriteContactsList != null) {
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_SHOW_FAV_DETAILS_LIST_SIZE_FCF,
                        mFavoriteContactsList.size());
            }
            mContactAdapter = new FavoriteContactListAdapter(mContext,
                    mFavoriteContactsList, this, this,
                    checkTowingAssistEnabled());
            TraceLog.log(Log.ERROR, PhoneHmiConstants.TAG, "adapter setting");
            mCallback = new FavoriteContactItemMoveCallBack(mFavoriteContactsList, mContactAdapter);
            ItemTouchHelper itemTouchHelper = new ItemTouchHelper(mCallback);
            itemTouchHelper.attachToRecyclerView(mContactListView);
            mContactListView.setAdapter(mContactAdapter);
            TraceLog.log(Log.ERROR, PhoneHmiConstants.TAG, "adapter done");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Overridden method during Fragment resume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        //CACDF-157767 : Checking for camera opened for maintaining the
        // last mode
        if (!mIsCameraOpened) {
            mDeviceScrollPositionMap.clear();
            mDisplacement = PhoneHmiConstants.START_POSITION;
            updateContactsList();
        }
        if (PhoneFragmentPresenter.getInstance().getLastViewedTab()
                == PhoneHmiConstants.TAB_ID_FAVORITES_EPF) {
            //Screen visible status set to true only when favorites tab is visible.
            setIsShowing(true);
        }
        if (mFavoriteContactsList != null) {
            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_SHOW_FAV_DETAILS_LIST_SIZE, mFavoriteContactsList.size());
        }
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
        }

        if (mFavoriteContactsList != null) {
            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_SHOW_FAV_DETAILS_LIST_SIZE, mFavoriteContactsList.size());
        }
        //CACDF-157767 : resetting camera value to default.
        mIsCameraOpened = false;
        TraceLog.exitLog();
    }

    /**
     * @brief : Overridden method during Fragment onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        setIsShowing(false);
        mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
        if (mContactAdapter != null) {
            mContactAdapter.disableTuneKnob();
        }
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
        setIsShowing(false);
        mCallDetailsPresenter.removeView(this);
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        mDeviceDetailsPresenter.removeTopActivityChangeListener(this);
        mPhoneBookPresenter.removeView(this);
        mPhoneBookPresenter.removeMarketTypeChangeListener(this);
        mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;
        if (mContactListView != null) {
            mContactListView.removeOnScrollListener(mScrollListener);
        }
        setActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to invalidate the tune knob selection on touch.
     */
    private void invalidateTuneKnobSelection() {
        TraceLog.entryLog();
        if (mContactAdapter != null) {
            int lastKnobPosition = mContactAdapter.getLastKnobPosition();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "FavoriteContactsFragment invalidateTuneKnobSelection:" + lastKnobPosition);
            sLogUtility.info(PhoneHmiLogIds.FAVOURITE_CONTACTS_FRAGMENT_ON_TOUCH_INVALIDATE_TUNE_KNOB_SELECTION,
                    lastKnobPosition);
            if (lastKnobPosition != PhoneHmiConstants.INVALID_POSITION) {
                mContactAdapter.disableTuneKnob();
                mContactAdapter.notifyItemChanged(lastKnobPosition); //Fix for CACDF-104048
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function when page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mDisplacement = PhoneHmiConstants.START_POSITION;
        mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
        mDeviceScrollPositionMap.clear();
        // To update favourite list based on
        // whether the favourite list for the particular device is already updated or not.
        // If its already updated, we ignore updating the list again in pageSelected callback
        String  deviceId = mDeviceDetailsPresenter.getActivePhone();
        if (deviceId != null && !deviceId.equals(mDeviceId)) {
            updateContactsList();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "FavConFrgmnt deviceIds mismatch, mDeviceId:" + mDeviceId
                            + ",current deviceId:" + deviceId);
            //Needs to add the Globallayout listener for the functionality of scrollbar while the page is swiped
            if (mContactListView != null) {
                mContactListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                        .OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        initializeScrollBar();
                        mContactListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                });
            }
        }

        setIsShowing(true);
        if (mContactListView != null) {
            mContactListView.scrollToPosition(PhoneHmiConstants.CONST_NUMBER_ZERO);
            invalidateTuneKnobSelection();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mContactListView is null");
        }


        //CACDF-38326 - Fix for displaying call details on favorite screen -start
        boolean activeStatus = getActiveStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected : " + activeStatus);
        sLogUtility.info(PhoneHmiLogIds.FAVOURITE_CONTACTS_FRAGMENT_ON_PAGE_SELECTED, activeStatus);
        if (activeStatus && mPhoneBookPresenter != null && mStatusBarManager != null) {
            mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_FAVORITE_CONTACT_INFO_PAGE);
            mStatusBarManager.setStatusBarVisibility();
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .FCF_OPS_SET_USR_VSBL_HINT_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
        }
        // CACDF-38326 - End
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page Unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        setIsShowing(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to load fragment on contact item click.
     * @param position : position in the list.
     */
    @Override
    public void onDropDownButtonClick(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactPosition " + position);
        if (mPhoneBookPresenter != null) {
            mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID);
            int contactId = mFavoriteContactsList.get(position).getContactId();
            int contactPosition = mPhoneBookPresenter.getContactEntryPositionFromContactId(mDeviceId, contactId);
            Bundle bundle = new Bundle();
            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mDeviceId);
            bundle.putInt(PhoneHmiConstants.KEY_BUNDLE_INDEX_POSITION, contactPosition);
            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                    PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entryType "
                    + PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY);
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ON_ITEM_CLICK_ENTRY_TYPE,
                    PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY, "EntryType: "
                            + PhoneHmiConstants.BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY);
            mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_CONTACT_INFO, bundle);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " onItemClicked mPhoneBookPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_CONST_SEARCH_ON_ITEM_CLICK_PRESENTER_IS_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.DEVICE_ID, mDeviceId, "device id ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id " + mDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for add favorite.
     */
    @Override
    public void onAddFavoriteButtonClick() {
        TraceLog.entryLog();
        setIsShowing(false);
        Intent activityIntent = new Intent(getActivity(), CreateShortcutActivity.class);
        activityIntent.setAction(PhoneHmiConstants.ACTION_ADD_FAVORITE);
        activityIntent.putExtra(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mDeviceId);
        startActivityForResult(activityIntent, REQUEST_CODE_ADD_FAVORITE);
        TraceLog.exitLog();
    }

    /**
     * @breif Listener method for favorite click.
     * @param phoneNumber : Number which is needed to set / reset as favorite.
     * @param position : Index position of contact number.
     */
    @Override
    public void onFavoriteContactItemClick(String phoneNumber, int position) {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            mCallDetailsPresenter.processDial(mContext, mDeviceId, phoneNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_NULL, "mCallDetailsPresenter is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Ontouch listener
     * @param position : Current position.
     */
    @Override
    public void onTouch(int position) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update DB  when favorite list is changed.
     * @param newPosition : New position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    @Override
    public void changeFavoriteContactListPosition(int newPosition, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null && favoriteContactData != null) {
            mPhoneBookPresenter.changeFavoriteContactListPosition(newPosition, favoriteContactData);
        } else {
            //Do nothing
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_OR_FAVORITE_CONTACT_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        String deviceId = mDeviceDetailsPresenter.getActivePhone();
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACTS_ON_PBAP_STATE_CHANGED_DEVICE_ID,
                    deviceId, "ActivePhone: " + deviceId);
            if (deviceData != null && deviceId.equals(deviceData.getDeviceId())) {
                //CACDF-151714: To update the contact list on hfp disconnection and reconnection.
                if (mPhoneBookPresenter != null && mContactAdapter != null) {
                    mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(deviceId,
                            PhoneHmiConstants.DEFAULT_PROFILE_ID);
                    mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
                    mContactAdapter.notifyDataSetChanged();
                } else {
                    sLogUtility.warn(PhoneHmiLogIds
                                    .FAVORITE_CONTACTS_ON_PBAP_STATE_CHANGED_CONTACT_ADAPTER_OBJRECT_IS_NULL,
                                "OnPBAP stateChanged ContactAdapter object is null");
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current deviceId is "
                        + "not equal to the deviceId got from deviceData ");
                sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_DATA_IS_NULL,
                        "FavoriteContactsFragment onPbapStateChanged activeDeviceData null");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null ");
            sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_ID_IS_NULL,
                    "FavoriteContactsFragment onPbapStateChanged deviceId null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when contacts status of the device is changed.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyContactsListChanged: "
                + deviceId + "" + contactListSize);
        sLogUtility.info(
                PhoneHmiLogIds.FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_LIST_CHANGED_DEVICE_ID,
                deviceId);
        sLogUtility.info(
                PhoneHmiLogIds.FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_LIST_CHANGED_LIST_SIZE,
                contactListSize);
        updateContactsList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when contacts download complete event obtained from service
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyContactsListDownloadComplete: "
                + deviceId + "" + contactListSize);
        sLogUtility.info(
                PhoneHmiLogIds.FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_DOWNLOAD_COMPLETE_DEVICE_ID,
                deviceId);
        sLogUtility.info(
                PhoneHmiLogIds.FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_DOWNLOAD_COMPLETE_LIST_SIZE,
                contactListSize);
        updateContactsList();
        TraceLog.exitLog();
    }

    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FCF_PREVIOUS_ACTIVE_DEVICE, mDeviceId);
        //Setting scroll position for previous active phone
        setScrollPosition(mDeviceId);
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        updateContactsList();
        //CACDF-150944: To displace the scroll bar to recycler position
        if (mScrollBarFragment != null) {
            int screenSize = PhoneUtilities.getScreenSize(mContext);
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                initializeScrollBar();
                int displacement = mScrollBarFragment.getThumbPosition(mContactListView);
                mScrollBarFragment.setProgressValue(displacement);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactList : List of updated favorites.
     */
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED, deviceId);
        if (favoriteContactList != null && mFavoriteContactsList != null && mContactAdapter != null) {
            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED_LIST,
                    "onFavoriteContactsChanged contactlist" + favoriteContactList.toString());
            mFavoriteContactsList.clear();
            mFavoriteContactsList.addAll(favoriteContactList);
            if (mCallback != null) {
                mCallback.setFavoriteContactsList(favoriteContactList);
            } else {
                sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ITEM_MOVE_CALLBACK_NULL);
            }
            mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
            mContactAdapter.notifyDataSetChanged();
            setIsShowing(true);
            if (mContactListView != null) {
                mContactListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                        .OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        initializeScrollBar();
                        if (mScrollBarFragment != null && mGridLayoutManager != null) {
                            mScrollBarFragment.updateUpDownVisibility(mGridLayoutManager,
                                    mContactAdapter.getItemCount());
                            mScrollBarFragment.setProgressValue(mScrollBarFragment.getThumbPosition(mContactListView));
                        }
                        mContactListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                });
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .CONTACT_LIST_FRAGMENT_ON_FAVOURITE_CONTACTS_CHANGED_OR_MCONTACT_ADAPTER_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "one of the list is empty : received " + favoriteContactList
                            + " mFavoriteContactsList " + mFavoriteContactsList);
        }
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
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : Bundle to store the information of contact.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for returning to Phone book Screen.
     * @param position : Index position in the list.
     * @param deviceId : Device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to transit to contacts list on search result item press.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_ID,
                deviceId);
        sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DOWNLOAD_STATE,
                downloadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " FavoriteContactsFragment notifyDownloadStateChanged : "
                + deviceId + " " + downloadState);
        if (mDeviceDetailsPresenter != null) {
            if (mContactAdapter != null) {
                mContactAdapter.notifyDataSetChanged();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONTACT_DOWNLOAD_STATE_CHANGED_CONTACT_ADAPTER_NULL,
                        "FavoriteContactsFragment notifyDownloadStateChanged contactAdapter Object is null");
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
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
            List<String> updatedEmergencyNumbers = new ArrayList<>(emergencyNumbers);
            mPhoneBookPresenter.setUpdatedEmergencyNumber(updatedEmergencyNumbers.get(
                    PhoneConstants.EMERGENCY_NUMBER_INDEX));
            mPhoneBookPresenter.setUpdatedTowingNumber(updatedEmergencyNumbers.get(
                    PhoneConstants.TOWING_NUMBER_INDEX));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : Represents the DND status.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : Represents the missed call count.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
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
        if ((mContactListView != null) && (mContactAdapter != null) && (mGridLayoutManager != null)) {
            mContactListView.stopScroll();
            mGridLayoutManager.scrollToPositionWithOffset(position, PhoneHmiConstants.CONST_NUMBER_ZERO);
            //CACDF-147727 : Some times scroll not invoking recycle view onscrolled callback
            // so update the scrollbar here to avoid miss behaviour.
            new Handler().postDelayed(() -> {
                mDisplacement = mScrollBarFragment.onScrollComplete(mContactListView);
                mScrollBarFragment.updateUpDownVisibility(mGridLayoutManager, mContactAdapter.getItemCount());
            }, 100);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when emergency item is clicked.
     */
    @Override
    public void onEmergencyClicked() {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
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
                sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_LIST_IS_EMPTY, "emergency number list is empty");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number is empty");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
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
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                    .EMERGENCY_NUMBER_INDEX, mDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when tow item is clicked.
     */
    @Override
    public void onTowClicked() {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
                String number = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
                if (number != null && !number.isEmpty()) {
                    mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                    mCallDetailsPresenter.dial(number, mDeviceId);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.TOW_NUMBER_IS_EMPTY,
                            "favoritecontactlistfragment tow number is empty");
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "favoritecontactlistfragment tow number is empty");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.EMERGANCY_NUMBER_LIST_IS_EMPTY,
                        "favoritecontactlistfragment emergency number list is empty");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number list is empty");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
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
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                    .TOWING_NUMBER_INDEX, mDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isDialEnable : " + mIsDialEnable
                                + " adapterDialStatus : " + adapterDialStatus);
                sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_CALL_STATUS_ENABLED, mIsDialEnable,
                        "isDialEnable : " + mIsDialEnable);
                sLogUtility.info(PhoneHmiLogIds.RECENT_LIST_FRAGMENT_ADAPTER_STATUS, adapterDialStatus,
                        " adapterDialStatus : " + adapterDialStatus);
                if (mIsDialEnable != adapterDialStatus) {
                    mContactAdapter.notifyDataSetChanged();
                } else {
                    // Do nothing
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callDataList or mContactAdapter value is null");
                sLogUtility.warn(PhoneHmiLogIds.FCF_CALLDATA_LIST_OR_MCNTCT_ADPTR_VALUE_NULL);
            }
        } else if (!mIsDialEnable) {
            mContactAdapter.notifyDataSetChanged();
            sLogUtility.info(PhoneHmiLogIds.FAV_CONTACTS_NOTIFIED_DATA_CHANGE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notified when call ends");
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
        //Do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        //Do nothing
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
        //Do nothing
    }

    /**
     * @brief Function used to handle onResume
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
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize :Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus() && getUserVisibleHint()
                && isResumed() && isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
            }
            updateTuneKnob(stepSize, false);
        } else {
            sLogUtility.info(PhoneHmiLogIds.FCF_TUNE_KNOB_LEFT_INVALID_STATE);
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
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus() && getUserVisibleHint()
                && isResumed() && isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_RIGHT;
            }
            updateTuneKnob(stepSize, true);
        } else {
            sLogUtility.info(PhoneHmiLogIds.FCF_TUNE_KNOB_RIGHT_INVALID_STATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean isShowing() {
        sLogUtility.info(PhoneHmiLogIds.IS_SHOWING, mIsShowing, "isShowing:");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FavoriteContactsFragment isShowing:"
                + mIsShowing);
        return mIsShowing;
    }

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        sLogUtility.info(PhoneHmiLogIds.SET_SHOWING, "FCF" + isShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FavoriteContactsFragment setIsShowing:"
                + isShowing);
        this.mIsShowing = isShowing;
        if (!isShowing) {
            mScrollRotation = PhoneHmiConstants.INVALID_POSITION;
            invalidateTuneKnobSelection();
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter press.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FAVOURITE_LIST_FRAGMENT_BROWSE_ENTER_TRIGGERED);
        //CACDF-174415: To avoid handling browse-enter event when DM or DND screen is showing.
        if (!mPhoneFragmentPresenter.getDmScreenActiveStatus()
                && !mDeviceDetailsPresenter.isDeviceListShowing()
                && !isDnDSettingsShowing() && !isDeviceSettingsShowing()
                && getUserVisibleHint() && isResumed() && mContactAdapter != null
                && mScrollRotation != PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
            int position = mContactAdapter.getLastKnobPosition();
            if (isShowing() && position != PhoneHmiConstants.INVALID_POSITION
                    && mContactListView != null) {
                RecyclerView.ViewHolder viewHolder
                        = mContactListView.findViewHolderForAdapterPosition(position);
                if (viewHolder != null && mContactAdapter.getAdapterDialStatus()) {
                    mContactAdapter.onContactItemClick(viewHolder.itemView, position);
                } else {
                    TraceLog.log(Log.INFO, PhoneConstants.TAG,
                            "FavoriteContactsFragment onBrowseEnter viewHolder is null");
                    sLogUtility.warn(
                            PhoneHmiLogIds.FAVOURITE_CONTACTS_FRAGMENT_BROWSE_ENTER_VIEW_HOLDER_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle tune knob
     * @param stepSize : step size of tune knob
     * @param isScrollright :boolean value for tune knob scroll direction
     */
    private void updateTuneKnob(int stepSize, boolean isScrollright) {
        TraceLog.entryLog();
        if (mContactListView != null) {
            mContactListView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    if (mContactAdapter != null) {
                        int position;
                        mContactAdapter.enableTuneKnob();
                        if (mContactAdapter.getLastKnobPosition() == PhoneHmiConstants.INVALID_POSITION) {
                            position = mGridLayoutManager.findFirstVisibleItemPosition();
                        } else {
                            if (isScrollright) {
                                position = mContactAdapter.getLastKnobPosition() + stepSize;
                            } else {
                                position = mContactAdapter.getLastKnobPosition() - stepSize;
                            }
                        }
                        if (PhoneHmiConstants.START_POSITION <= position && position
                                < mContactAdapter.getItemCount()) {
                            mContactAdapter.updateTuneKnobPosition(position);
                            mContactAdapter.notifyDataSetChanged();
                            if (mGridLayoutManager.findFirstCompletelyVisibleItemPosition()
                                    <= position && position
                                    <= mGridLayoutManager.findLastCompletelyVisibleItemPosition()) {
                                // when the item to be scrolled is visible to user then  no need to scroll
                                //to that position.
                                //Do nothing
                            } else {
                                // when item is not visible to user, scroll to that position.
                                mContactListView.scrollToPosition(position);
                            }
                            sLogUtility.info(
                                    PhoneHmiLogIds.FAVOURITE_CONTACTS_FRAGMENT_UPDATE_TUNE_KNOB_POSITION,
                                    position);
                            TraceLog.log(Log.INFO, PhoneConstants.TAG,
                                    "FavoriteContactsFragment updateTuneKnob" + position);
                        }

                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.FAVOURITE_LIST_ADAPTER_NULL,
                                 "FavoriteContactsFragment updateTuneKnob mContactAdapter value is null");
                    }
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set new market type notified from service.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeStatusChanged(int marketType) {
        TraceLog.entryLog();
        if (mContactAdapter != null) {
            mContactAdapter.setChangedMarketArea(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FCLF_SCMT_CNTCT_LIST_ADPTR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ContactListAdapter is null");
        }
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Favorite_contacts_fragment packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_FRAGMENT_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FCL_PACKAGE_NAME_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_FRAGMENT_CAMERA_OPENED_STATUS, mIsCameraOpened);
        TraceLog.exitLog();
    }


    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for FavoriteContactListFragment instance
         */
        private final WeakReference<FavoriteContactsFragment> mContactListFragment;

        /**
         * @brief Constructor of OnResumeHandler
         * @param favoriteContactsFragment : ContactListFragment instance
         */
        public OnResumeHandler(FavoriteContactsFragment favoriteContactsFragment) {
            mContactListFragment = new WeakReference<>(favoriteContactsFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : The retrieved message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            if (msg != null) {
                FavoriteContactsFragment contactListFragmentInstance = mContactListFragment.get();
                if (contactListFragmentInstance == null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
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
            } else {
                sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONTACTS_RECIEVED_MESSAGE_IS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        Runnable runnable = new FavoriteContactsFragment.TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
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
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_RUN_AFTER_RESUME_HANDLER_TIME_OUT);
            if (mPhoneBookPresenter != null) {
                mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_INSTANCE_NULL);
            }
            updateContactsList();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for updating contacts list.
     */
    private void updateContactsList() {
        TraceLog.entryLog();
        if (mContactAdapter != null) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_ADAPTER_NOT_NULL, "mContactAdapter not null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactAdapter not null");
            mDeviceId = mDeviceDetailsPresenter.getActivePhone();
            mFavoriteContactsList.clear();
            mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID);
            if (mFavoriteContactsList != null) {
                sLogUtility.info(PhoneHmiLogIds.FAV_CON_FRGMNT_UPDATE_CON_LIST, mFavoriteContactsList.size());
            }
            mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
            if (mCallback != null) {
                mCallback.setFavoriteContactsList(mFavoriteContactsList);
            } else {
                sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONTACT_ITEM_MOVE_CALLBACK_NULL);
            }
            mContactAdapter.notifyDataSetChanged();
            if (mContactListView != null) {
                if (mGridLayoutManager != null && mDeviceScrollPositionMap != null) {
                    sLogUtility.info(PhoneHmiLogIds.FCF_SCROLL_POSITION_SET_DEVICEID, mDeviceId);
                    if (mDeviceScrollPositionMap.containsKey(mDeviceId) && mDeviceScrollPositionMap
                            .get(mDeviceId) != null) {
                        int currentVisiblePosition = mDeviceScrollPositionMap
                                .get(mDeviceId)[PhoneHmiConstants.CONST_NUMBER_ZERO];
                        int offsetValue = mDeviceScrollPositionMap.get(mDeviceId)[PhoneHmiConstants.CONST_NUMBER_ONE];
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "scroll position"
                                + currentVisiblePosition + " " + offsetValue);
                        sLogUtility.info(PhoneHmiLogIds.FCF_SCROLL_POSITION_SET_POSITION_AND_OFFSET,
                                new Integer[] {currentVisiblePosition, offsetValue });
                        //Set the previous scroll position to contact list for the selected device
                        mGridLayoutManager.scrollToPositionWithOffset(currentVisiblePosition, offsetValue);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "scroll position 0");
                        sLogUtility.info(PhoneHmiLogIds.FCF_SET_SCROLL_POSITION_AS_DEFAULT);
                        mGridLayoutManager.scrollToPosition(PhoneHmiConstants.CONST_NUMBER_ZERO);
                    }
                }
                mContactListView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                        .OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        initializeScrollBar();
                        if (mScrollBarFragment != null && mGridLayoutManager != null) {
                            mScrollBarFragment.updateUpDownVisibility(mGridLayoutManager,
                                    mContactAdapter.getItemCount());
                            mScrollBarFragment.setProgressValue(mScrollBarFragment.getThumbPosition(mContactListView));
                        }
                        mContactListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                });
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CONTACT_ADAPTER_NULL, "mContactAdapter : is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants
                    .TAG, "mContactAdapter : is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check whether towing assistance is enabled or not.
     * @return boolean : Return true if towing assist is enabled.
     */
    private boolean checkTowingAssistEnabled() {
        TraceLog.entryLog();
        boolean isTowingEnabled = false;
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (towingNumber.isEmpty()) {
                isTowingEnabled = false;
            } else {
                isTowingEnabled = true;
            }
            sLogUtility.info(PhoneHmiLogIds
                            .PHONE_CONTACT_LIST_ADAPTER_TOWING_ASSIST_ENABLED, isTowingEnabled,
                    "towing assistance enabled " + isTowingEnabled);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "towing assistance enabled "
                    + isTowingEnabled);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency numbers null");
        }
        TraceLog.exitLog();
        return isTowingEnabled;
    }

    //CACDF-38326 - Fix for displaying call details on favorite screen -start
    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_FAVORITE_CONTACT_INFO_PAGE);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                        .FCF_SUVH_SET_USR_VSBL_HINT_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mPhoneBookPresenter/mStatusBarManager is null" + mIsActive);
            }
        }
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
        TraceLog.exitLog();
        return mIsActive;
    }
    //CACDF-38326 - End

    /**
     * @brief Method invoked during scroll bar initialization
     */
    public void initializeScrollBar() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Adding global Listerners to recycle view for 8.4");
        int initialPosition = mContactListView.computeVerticalScrollOffset();
        if (mContext != null && mContext.getResources() != null) {
            int itemHeight = (int) mContext.getResources()
                    .getDimension(R.dimen.favorite_contact_list_tow_add_item_height);
            if (mDisplacement > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mScrollBarFragment.initialize(itemHeight, mDisplacement, mContactListView);
            } else {
                mScrollBarFragment.initialize(itemHeight, initialPosition, mContactListView);
                mDisplacement = initialPosition;
            }
        }
        setScrollButtonsVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set visibility of up/down arrow buttons
     */
    private void setScrollButtonsVisibility() {
        TraceLog.entryLog();
        if (mScrollBarFragment.isAdded() && mContactListView != null) {
            FavoriteContactListAdapter favoriteContactListAdapter =
                    (FavoriteContactListAdapter) mContactListView.getAdapter();
            boolean visibility = (favoriteContactListAdapter != null
                    && (favoriteContactListAdapter.getItemCount()
                    > PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_FOUR));
            mScrollBarFragment.changeScrollUpAndDownButtonsVisibility(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear favourite list when phonebook data is deleted in device settings,only
     *        for 8.4 and 101L. variants.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void clearFavouriteList(String deviceId) {
        TraceLog.entryLog();
        if (mPhoneBookPresenter != null && mContactAdapter != null) {
            mFavoriteContactsList = mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID);
            mContactAdapter.setFavoriteContactsList(mFavoriteContactsList);
            mContactAdapter.notifyDataSetChanged();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteContactsList:"
                    + mFavoriteContactsList.toString() + " deviceId:" + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PBM_CLEAR_FAV_LIST_MAP_FAV_CONTACT_LIST, mFavoriteContactsList.toString());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBM_CLEAR_FAV_LIST_PRESENTER_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set scroll position of favorite list of each phone
     * @param deviceId : Represents the device id.
     */
    private void setScrollPosition(String deviceId) {
        TraceLog.entryLog();
        int currentVisiblePosition = PhoneHmiConstants.CONST_NUMBER_ZERO;
        int offsetValue = PhoneHmiConstants.CONST_NUMBER_ZERO;
        if (mGridLayoutManager != null && mContactListView != null) {
            View startView = mContactListView.getChildAt(PhoneHmiConstants.CONST_NUMBER_ZERO);
            sLogUtility.info(PhoneHmiLogIds.FCF_DEVICES_SCROLL_POSITION_LIST_BEFORE_UPDATE,
                    mDeviceScrollPositionMap.toString());
            currentVisiblePosition = mGridLayoutManager.findFirstVisibleItemPosition();
            offsetValue = (startView == null) ? PhoneHmiConstants.CONST_NUMBER_ZERO : (startView.getTop()
                    - mContactListView.getPaddingTop());
            Integer[] positionOffset = new Integer[]{currentVisiblePosition, offsetValue};
            mDeviceScrollPositionMap.put(deviceId, positionOffset);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "scroll position of " + deviceId + ":"
                    + currentVisiblePosition + " " + offsetValue);
            sLogUtility.info(PhoneHmiLogIds.FCF_DEVICES_SCROLL_POSITION_LIST_AFTER_UPDATE,
                    mDeviceScrollPositionMap.toString());
        }
        sLogUtility.info(PhoneHmiLogIds.FCF_SCROLL_POSITION_UPDATED_DEVICEID, deviceId);
        sLogUtility.info(PhoneHmiLogIds.FCF_SCROLL_POSITION_UPDATED_POSITION_AND_OFFSET,
                new Integer[]{currentVisiblePosition, offsetValue});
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
            sLogUtility.info(PhoneHmiLogIds.FCF_IS_DSS_DSF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.FCF_IS_DSS_SHOWING, isShowing);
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
            sLogUtility.info(PhoneHmiLogIds.FCF_IS_DNDSS_DNDSLF_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.FCF_IS_DNDS_SHOWING, isShowing);
        TraceLog.exitLog();
        return isShowing;
    }

}
