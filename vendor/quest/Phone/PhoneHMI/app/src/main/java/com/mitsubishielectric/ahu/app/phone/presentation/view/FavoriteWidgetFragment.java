/**
 * @file      FavoriteWidgetFragment.java
 * @brief     Favorite Widget class to populate favorite contact list in Phone widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.content.Intent;

import android.os.Bundle;
//import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneFavoriteWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.WidgetItemDecorator;
import com.mitsubishielectric.ahu.app.phone.WidgetSpacingDecorator;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.FavoriteWidgetAdapter;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * Favorite Widget class to populate favorite contact list in Phone widget.
 */
public class FavoriteWidgetFragment extends MeaaFragment implements IPhoneBookView,
        FavoriteWidgetAdapter.FavoriteWidgetAdapterItemClickListener, IRootUpdater {

    /**
     * Request code for add favorite.
     */
    private static final int REQUEST_CODE_ADD_FAVORITE = 1001;

    /**
     * Represents instance of RecyclerView.
     */
    private RecyclerView mRecyclerFavList;

    /**
     * Represents instance of blank layout.
     */
    private FrameLayout mBlankLayout;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of FavoriteWidgetAdapter.
     */
    private FavoriteWidgetAdapter mFavoriteWidgetAdapter;

    /**
     * Device address.
     */
    private String mDeviceId;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Item decorator
     */
    private WidgetItemDecorator mItemDecoration;

    /**
     * Instance of Item decorator
     */
    private WidgetSpacingDecorator mGridItemDecoration;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of integer to store parent width
     */
    private int mParentWidth = PhoneHmiConstants.CONSTANT_ZERO;

    /**
     * Instance of integer to store parent height
     */
    private int mParentHeight = PhoneHmiConstants.CONSTANT_ZERO;

    /**
     * @brief Default constructor.
     */
    public FavoriteWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                FavoriteWidgetFragment.class.getSimpleName());
    }

    /**
     * @brief Overridden method to handle fragment create event
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        super.onCreate(savedInstance);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        super.onDestroy();
        mPhoneBookPresenter = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater :           LayoutInflater object that can be used to inflate any views in the
     *                            fragment
     * @param container :          Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        mPhoneBookPresenter.addView(this);
        setActiveStatus(true);
        mScreenSize = PhoneUtilities.getScreenSize(getContext());
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneFavoriteWidgetFragment) {
            mParentHeight = ((PhoneFavoriteWidgetFragment) getParentFragment()).getParentHeight();
            mParentWidth = ((PhoneFavoriteWidgetFragment) parentFragment).getParentWidth();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "FavoriteWidget parent width, height, screenSize: "
                        + mParentWidth + ", " + mParentHeight + ", " + mScreenSize);
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_FAVORITE_FRAGMENT_SET_WIDTH_HEIGHT,
                new Integer[]{mParentWidth, mParentHeight, mScreenSize});
        View view = inflater.inflate(R.layout.fragment_favorite_widget, container,
                false);
        mRecyclerFavList = view.findViewById(R.id.recycler_view_widget_favorites);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mFavoriteWidgetAdapter = new FavoriteWidgetAdapter(getContext(),
                        mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                                PhoneHmiConstants.DEFAULT_PROFILE_ID), PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT,
                        this, R.layout.item_widget_favorite_list_one_forth);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
            } else {
                mFavoriteWidgetAdapter = new FavoriteWidgetAdapter(getContext(),
                        mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                                PhoneHmiConstants.DEFAULT_PROFILE_ID), PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL,
                        this, R.layout.item_widget_favorite_list);
            }
            mGridItemDecoration = new WidgetSpacingDecorator(PhoneHmiConstants
                    .FAVORITE_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE,
                    PhoneHmiConstants.FAVORITE_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE);
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mFavoriteWidgetAdapter = new FavoriteWidgetAdapter(getContext(),
                    mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                            PhoneHmiConstants.DEFAULT_PROFILE_ID), PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV,
                    this, R.layout.item_widget_favorite_list);
            mItemDecoration = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.FAV_SEPARATOR_WIDTH);
        } else {
            mFavoriteWidgetAdapter = new FavoriteWidgetAdapter(getContext(),
                    mPhoneBookPresenter.getFavoriteContactsList(mDeviceId,
                            PhoneHmiConstants.DEFAULT_PROFILE_ID), PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT,
                    this, R.layout.item_widget_favorite_list);
            if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
                mItemDecoration = new WidgetItemDecorator(getContext(),
                        PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                        PhoneHmiConstants.FAV_LIST_ITEM_DECORATOR_HEIGHT);
            } else {
                mItemDecoration = new WidgetItemDecorator(getContext(),
                        PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                        PhoneHmiConstants.FAV_SEPARATOR_WIDTH);
            }
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mRecyclerFavList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT_25_25,
                        GridLayoutManager.VERTICAL, false));
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
            } else {
                mRecyclerFavList.setLayoutManager(new GridLayoutManager(getContext(), PhoneHmiConstants.SPAN_COUNT,
                        GridLayoutManager.VERTICAL, false));
            }
            mRecyclerFavList.addItemDecoration(mGridItemDecoration);
        } else {
            mRecyclerFavList.setLayoutManager(new LinearLayoutManager(getContext(),
                    LinearLayoutManager.VERTICAL, false));
            mRecyclerFavList.addItemDecoration(mItemDecoration);
        }
        BounceViewHelper.addRecyclerView(mRecyclerFavList);
        mRecyclerFavList.setAdapter(mFavoriteWidgetAdapter);
        if (PhoneUtilities.isTenPointOneLVariant(getActivity())) {
            mBlankLayout = view.findViewById(R.id.blank_layout);
            hideView();
        }
        mRecyclerFavList.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
        return view;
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
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.removeView(this);
        }
        mFavoriteWidgetAdapter.resetItemClickListener();
        mRecyclerFavList.setAdapter(null);
        mRecyclerFavList = null;
        mBlankLayout = null;
        TraceLog.exitLog();
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + isActive);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_FAV_SET_ACTIVE_STATUS, isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_FRAGMENT_FAV_GET_ACTIVE_STATUS, mIsActive);
        return mIsActive;
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    private void hideView() {
        TraceLog.entryLog();
        //CACAQ-9640
        if (mParentWidth == PhoneHmiConstants.CONSTANT_ZERO) {
            //all views are hidden
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth zero views hidden ");
            mBlankLayout.setVisibility(View.VISIBLE);
        } else {
            //Single Call View visible
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth available views shown ");
            mBlankLayout.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to set the favorite contact list in the widget if any present.
     * @param favoriteContactDataList  : List of favorite contacts
     */
    private void setFavoriteContacts(List<FavoriteContactData> favoriteContactDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_SET_FAV_CONTACT_TRIGGERED);
        if (favoriteContactDataList != null && mRecyclerFavList != null) {
            mLogUtility.info(PhoneHmiLogIds.FAVOURITE_WIDGET_FRAGMENT_FAV_CONTACTS_CHANGED_LIST_SIZE,
                    favoriteContactDataList.size());
            if (mRecyclerFavList.getVisibility() != View.VISIBLE) {
                mRecyclerFavList.setVisibility(View.VISIBLE);
            }
            mRecyclerFavList.removeAllViews();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mRecyclerFavList.removeItemDecoration(mGridItemDecoration);
                mRecyclerFavList.addItemDecoration(mGridItemDecoration);
            } else {
                mRecyclerFavList.removeItemDecoration(mItemDecoration);
                mRecyclerFavList.addItemDecoration(mItemDecoration);
            }
            mFavoriteWidgetAdapter.setFavoriteContactsList(favoriteContactDataList);
            mFavoriteWidgetAdapter.notifyDataSetChanges();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.FWF_SFC_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method of view click listener.
     */
    @Override
    public void onAddFavoriteClicked() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_WIDGET_FRAGMENT_ON_CLICK);

        Bundle favoriteDetailsBundle = new Bundle();
        favoriteDetailsBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                PhoneHmiConstants.TAB_ID_PHONE_BOOK);
        favoriteDetailsBundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY);
        favoriteDetailsBundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mDeviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, favoriteDetailsBundle
                .getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                + favoriteDetailsBundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE));

        Intent activityIntent = new Intent(PhoneHmiConstants.ACTION_ADD_WIDGET_FAVORITE);
        activityIntent.putExtra(PhoneHmiConstants.EXTRA_WIDGET, favoriteDetailsBundle);
        startActivityForResult(activityIntent, REQUEST_CODE_ADD_FAVORITE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_PBAP_STATE_CHANGE_TRIGGERED);
        String activeDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        if (activeDeviceId != null && deviceData != null && deviceData.getDeviceId() != null
                && deviceData.getDeviceId().equals(activeDeviceId)) {
            Thread serviceAccessThread = new Thread(() -> {
                setFavoriteContacts(mPhoneBookPresenter.getFavoriteContactsList(deviceData.getDeviceId(),
                        PhoneHmiConstants.DEFAULT_PROFILE_ID));
                if (mFavoriteWidgetAdapter != null) {
                    mFavoriteWidgetAdapter.onPbapConnectionStatusChanged(deviceData.getDeviceId());
                }
            });
            serviceAccessThread.start();
            try {
                serviceAccessThread.join();
            } catch (InterruptedException exception) {
                mLogUtility.error(PhoneHmiLogIds.PF_WIDGET_NOTIFY_DOWNLOAD_STATE_THREAD_INTERRUPT_EXCEPTION,
                        "FavWidgetFrgmnt PBAP state chnged Thread Exception " + exception.getMessage());
                TraceLog.exceptionLog("FavWidgetFrgmnt PBAP state chnged Thread Exception", exception);
                Thread.currentThread().interrupt();
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        String activeDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        if (activeDeviceId != null && deviceId != null && deviceId.equals(activeDeviceId)) {
            setFavoriteContacts(mPhoneBookPresenter.getFavoriteContactsList(deviceId,
                    PhoneHmiConstants.DEFAULT_PROFILE_ID));
        }
        TraceLog.exitLog();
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
     * @brief This method will be invoked when active phone change is received from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_ACTIVE_PHONE_CHANGE_TRIGGERED);
        setFavoriteContacts(mPhoneBookPresenter.getFavoriteContactsList(deviceId,
                PhoneHmiConstants.DEFAULT_PROFILE_ID));
        if (mFavoriteWidgetAdapter != null) {
            mFavoriteWidgetAdapter.onActiveDeviceChange(deviceId);
        }
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_FAV_CONTACTS_CHANGE_TRIGGERED);
        setFavoriteContacts(favoriteContactDataList);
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
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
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
        //Do Nothing.
    }

    /**
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     * @brief Method used for notifying the keyboard search result.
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
        //Do nothing.
    }

    /**
     * @brief Method invoked when an item is clicked.
     * @param position : Item position in list
     */
    @Override
    public void onFavoriteItemClicked(int position) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_WIDGET_FRAGMENT_ON_FAVORITE_ITEM_CLICKED,
                "onFavoriteItemClicked position" + position);
        mDeviceId = DeviceDetailsPresenter.getInstance().getActivePhone();
        List<FavoriteContactData> favoriteContactDataList = mPhoneBookPresenter
                .getFavoriteContactsList(mDeviceId, PhoneHmiConstants.DEFAULT_PROFILE_ID);
        if (mPhoneBookPresenter.getContactsListCount(mDeviceId) != PhoneHmiConstants.NO_CONTACTS_COUNT) {
            if (favoriteContactDataList != null && favoriteContactDataList.get(position) != null) {
                String number = favoriteContactDataList.get(position).getContactNumber();
                ((PhoneFavoriteWidgetFragment) getParentFragment()).dialNumber(number);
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
        //Do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        //Do nothing.
    }

    /**
     * @param context : Instance of Context
     * @brief Fragment life cycle method
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_INVALID_CONTEXT);
        }
    }

    /**
     * @brief Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_ON_ROOT_VIEW_TRIGGERED);
        if (mFavoriteWidgetAdapter != null) {
            mFavoriteWidgetAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method to notify dnd status change.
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
     * @brief Method to refresh recent list
     */
    public void refreshFavList() {
        if (mFavoriteWidgetAdapter != null) {
            mFavoriteWidgetAdapter.notifyDataSetChanged();
        }
    }
}