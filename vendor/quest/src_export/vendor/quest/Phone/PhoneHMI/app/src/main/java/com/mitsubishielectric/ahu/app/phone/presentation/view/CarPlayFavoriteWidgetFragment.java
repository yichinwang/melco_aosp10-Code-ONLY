/**
 * @file      CarPlayFavoriteWidgetFragment.java
 * @brief     Favorite Widget class to populate carplay favorite contact list in Phone widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Christin Chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.PhoneRecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.WidgetItemDecorator;
import com.mitsubishielectric.ahu.app.phone.WidgetSpacingDecorator;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.CarPlayFavoriteWidgetAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * Favorite Widget class to populate favorite contact list in Phone widget.
 */
public class CarPlayFavoriteWidgetFragment extends MeaaFragment implements IProfileDetailsView,
        CarPlayFavoriteWidgetAdapter.CarPlayFavoriteWidgetAdapterItemClickListener, IRootUpdater, ICpWidgetView {

    /**
     * Ui components
     */
    private RelativeLayout mTextViewNoFavoriteHolder;
    /**
     * Represents instance of RecyclerView.
     */
    private RecyclerView mRecyclerFavList;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of CarPlayFavoriteWidgetAdapter.
     */
    private CarPlayFavoriteWidgetAdapter mCarPlayFavoriteWidgetAdapter;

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
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of integer to store parent height
     */
    private int mParentHeight;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;


    /**
     * @brief Default constructor.
     */
    public CarPlayFavoriteWidgetFragment() {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                CarPlayFavoriteWidgetFragment.class.getSimpleName());
        TraceLog.exitLog();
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
        mScreenSize = PhoneUtilities.getScreenSize(getContext());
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
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        View view = inflater.inflate(R.layout.fragment_favorite_widget, container,
                false);
        mRecyclerFavList = view.findViewById(R.id.recycler_view_widget_favorites);
        mTextViewNoFavoriteHolder = view.findViewById(R.id.relative_layout_widget_no_favorite_message_holder);

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneRecentWidgetFragment) {
            mParentHeight = ((PhoneRecentWidgetFragment) getParentFragment()).getParentHeight();
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_FAVORITE_FRAGMENT_SET_WIDTH_HEIGHT,
                new Integer[]{PhoneHmiConstants.CONSTANT_ZERO, mParentHeight});
        TextView textViewNoFavorite = view.findViewById(R.id.text_view_widget_no_favorite_message);
        List<FavoriteContactData> favoriteContactDataList = mPhoneBookPresenter.getCpFavoriteList();
        int favCount = favoriteContactDataList.size();
        textViewNoFavorite.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneWidget.NO_FAVORITES));
        setActiveStatus(true);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is :"
                + mScreenSize);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CFWF onCreate mParentHeight -:" + mParentHeight);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mGridItemDecoration = new WidgetSpacingDecorator(PhoneHmiConstants
                    .FAVORITE_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE, PhoneHmiConstants
                    .FAVORITE_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE);
            // checking 10.1L variant
            if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                    && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                    && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
                mCarPlayFavoriteWidgetAdapter = new CarPlayFavoriteWidgetAdapter(getContext(),
                        favoriteContactDataList, favCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                        : favCount,
                        this, R.layout.item_widget_favorite_list_one_forth);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Inside the 25x25 condition: " + mParentHeight);
                mRecyclerFavList.setLayoutManager(new GridLayoutManager(getContext(),
                        PhoneHmiConstants.SPAN_COUNT_25_25,
                        GridLayoutManager.VERTICAL, false));
                mCarPlayFavoriteWidgetAdapter.setHeight(mParentHeight);
            } else {
                mCarPlayFavoriteWidgetAdapter = new CarPlayFavoriteWidgetAdapter(getContext(),
                        favoriteContactDataList, favCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_WL
                        : favCount,
                        this, R.layout.item_widget_favorite_list);
                mRecyclerFavList.setLayoutManager(new GridLayoutManager(getContext(), PhoneHmiConstants.SPAN_COUNT,
                        GridLayoutManager.VERTICAL, false));
                mCarPlayFavoriteWidgetAdapter.setHeight(mParentHeight);
            }
            mRecyclerFavList.addItemDecoration(mGridItemDecoration);
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCarPlayFavoriteWidgetAdapter = new CarPlayFavoriteWidgetAdapter(getContext(),
                    favoriteContactDataList, favCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT_BEV
                    : favCount,
                    this, R.layout.item_widget_favorite_list);
            mItemDecoration = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.FAV_SEPARATOR_WIDTH);
            mRecyclerFavList.setLayoutManager(new LinearLayoutManager(getContext(),
                    LinearLayoutManager.VERTICAL, false));
            mRecyclerFavList.addItemDecoration(mItemDecoration);
        } else {
            mCarPlayFavoriteWidgetAdapter = new CarPlayFavoriteWidgetAdapter(getContext(),
                    favoriteContactDataList, favCount > PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    ? PhoneHmiConstants.MAX_WIDGET_ITEM_COUNT
                    : favCount,
                    this, R.layout.item_widget_favorite_list);
            mItemDecoration = new WidgetItemDecorator(getContext(),
                    PhoneUtilities.getResourceColor(getContext(), hmi.common.resources.R.color.color_transparent),
                    PhoneHmiConstants.FAV_SEPARATOR_WIDTH);
            mRecyclerFavList.setLayoutManager(new LinearLayoutManager(getContext(),
                    LinearLayoutManager.VERTICAL, false));
            mRecyclerFavList.addItemDecoration(mItemDecoration);

        }
        BounceViewHelper.addRecyclerView(mRecyclerFavList);
        mRecyclerFavList.setAdapter(mCarPlayFavoriteWidgetAdapter);
        mRecyclerFavList.setVisibility(View.VISIBLE);
        mPhoneBookPresenter.addCpWidgetListener(this);
        setFavoriteContacts(favoriteContactDataList);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CFWF set isActive : " + isActive);
        this.mIsActive = isActive;
        TraceLog.exitLog();
    }


    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CFWF get isActive : " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        setActiveStatus(false);
        mPhoneBookPresenter.removeCpWidgetListener(this);
        mDeviceDetailsPresenter.removeProfileDeviceView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the favorite contact list in the widget if any present.
     * @param favoriteContactDataList  : List of favorite contacts
     */
    private void setFavoriteContacts(List<FavoriteContactData> favoriteContactDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_FRAGMENT_SET_FAV_CONTACT_TRIGGERED);
        if (favoriteContactDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteContactDataList"
                    + favoriteContactDataList.size());
            if (mRecyclerFavList != null) {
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
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mItemDecoration :");
                }
                mCarPlayFavoriteWidgetAdapter.setFavoriteContactsList(favoriteContactDataList);
                mCarPlayFavoriteWidgetAdapter.notifyDataSetChanges();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mFavoriteContactDataList size :"
                        + favoriteContactDataList.size());
                setFavoriteList(favoriteContactDataList);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CPFWF_SFC_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "favoriteContactDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.CPFWF_SFC_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the favorite list in the widget if any present.
     * @param favoriteContactDataList : Favorite contact list
     */
    private void setFavoriteList(List<FavoriteContactData> favoriteContactDataList) {
        TraceLog.entryLog();
        int favoriteCount = favoriteContactDataList.size();
        if (favoriteCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
            mRecyclerFavList.setVisibility(View.GONE);
            mTextViewNoFavoriteHolder.setVisibility(View.VISIBLE);
        } else {
            mRecyclerFavList.setVisibility(View.VISIBLE);
            mTextViewNoFavoriteHolder.setVisibility(View.GONE);
            mCarPlayFavoriteWidgetAdapter.setFavoriteListCount(favoriteCount);
            mCarPlayFavoriteWidgetAdapter.updateFavoriteList(favoriteContactDataList);
        }
        TraceLog.exitLog();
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
        if (mCarPlayFavoriteWidgetAdapter != null) {
            mCarPlayFavoriteWidgetAdapter.notifyDataSetChanged();
        }
    }


    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : Avrcp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //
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
        if (projectionType == DeviceConstants.PROFILE_CAR_PLAY
                && status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            setFavoriteContacts(mPhoneBookPresenter.getCpFavoriteList());
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method invoked when an item is clicked.
     * @param position : Item position in list
     */
    @Override
    public void onCarPlayFavoriteItemClicked(int position) {
        TraceLog.entryLog();
        // One for favorite  call
        int type = PhoneHmiConstants.CP_CALL_INDEX_ONE;
        int row = position + PhoneHmiConstants.CP_CALL_INDEX_ONE;
        mPhoneBookPresenter.startCpPhoneCallFromWidget(type, row);
        mLogUtility.info(PhoneHmiLogIds.CFWF_ITEM_CLICKED, "type-" + type + "row- " + row);
        TraceLog.exitLog();
    }

    @Override
    public void notifyCpFavoriteListChanged() {
        TraceLog.entryLog();
        setFavoriteContacts(mPhoneBookPresenter.getCpFavoriteList());
        mLogUtility.info(PhoneHmiLogIds.CFWF_NOTIFY_CP_FAVORITE);
        TraceLog.exitLog();
    }
}