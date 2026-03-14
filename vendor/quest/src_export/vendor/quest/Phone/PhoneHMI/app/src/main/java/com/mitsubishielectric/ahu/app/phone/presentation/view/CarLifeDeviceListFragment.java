/**
 * @file CarLifeDeviceListFragment.java
 * @brief Fragment class used to show carlife supported device list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Christin philip chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.ProjectionSwitchStatus.CAR_LIFE_ACTIVITY;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.RelativeLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchConnectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.CarLifeDeviceListAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


public class CarLifeDeviceListFragment extends Fragment implements ScrollBarFragment.ScrollFragmentInteractionListener,
        IHardControlsView, View.OnClickListener, CarLifeDeviceListAdapter.CarLifeDeviceItemClick,
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    /**
     * Member variable to store device list
     */
    private List<DeviceData> mListData = new ArrayList<>();
    /**
     * Instance of Scroll Fragment
     */
    private ScrollBarFragment mScroll = new ScrollBarFragment();
    /**
     * Member for the Recycler view to implement device list
     */
    private FastScrollRecyclerView mDeviceListRecyclerView;
    /**
     * Used for changing the scroll position.
     */
    private int mDisplacement = PhoneHmiConstants.START_POSITION;

    /**
     * Instance of CarLifeDeviceListAdapter.
     */
    private CarLifeDeviceListAdapter mCarLifeDeviceListAdapter;

    /**
     * Instance of IHardControlsPresenter.
     */
    private IHardControlsPresenter mHardControlsPresenter;

    /**
     * Variable to store whether screen is currently showing.
     */
    private boolean mIsShowing = true;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store scrolled item position.
     */
    private int mScrolledPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to store scroll rotation.
     */
    private int mScrollRotation = PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Variable to visible position.
     */
    private int mVisiblePosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Singleton instance of IProjectionDetailsModel.
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;
    /**
     * Presenter of DeviceDetails.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter of DeviceSettingsPresenter.
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Variable to store position.
     */
    private int mPosition = PhoneHmiConstants.INVALID_POSITION;

    /**
     * @brief : Constructor
     */
    public CarLifeDeviceListFragment() {
        TraceLog.entryLog();
        mHardControlsPresenter = HardControlsPresenter.getInstance();
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mHardControlsPresenter.removeHardControlsStateChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @param inflater           : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_select_device, container, false);
        RelativeLayout backButton = view.findViewById(R.id.relativeLayout_back);
        backButton.setOnClickListener(this);
        mDeviceListRecyclerView = view.findViewById(R.id.recycler_view);
        mListData = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        mCarLifeDeviceListAdapter = new CarLifeDeviceListAdapter(mListData, this);
        mDeviceListRecyclerView.setHasFixedSize(true);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mDeviceListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mDeviceListRecyclerView.setAdapter(mCarLifeDeviceListAdapter);
        mHardControlsPresenter.addHardControlsStateChangeListener(this);
        mVisiblePosition = PhoneHmiConstants.INVALID_POSITION;
        updateListScroll();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mDeviceListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update scroll of the device list
     */
    private void updateListScroll() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        if (fragmentManager != null) {
            fragmentManager.beginTransaction()
                    .replace(R.id.frame_layout_car_life_device_list_scroll_container,
                            mScroll).commit();
        }
        mDeviceListRecyclerView.setFastScrollEnabled(false);
        mScroll.addScrollFragmentInteractionListener(this);
        mDeviceListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                initializeScrollBar();
                mDeviceListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });

        //Listener to update the up/down arrow buttons on navigating to list top/bottom
        mDeviceListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int horizontalPosition, int verticalPosition) {
                super.onScrolled(recyclerView, horizontalPosition, verticalPosition);
                //Function to enable / disable the scrollbar up/down button
                if (mCarLifeDeviceListAdapter != null && mDeviceListRecyclerView != null && mScroll != null) {
                    mDisplacement = mScroll.onScrollComplete(mDeviceListRecyclerView);
                    mScroll.updateUpDownVisibility((LinearLayoutManager)
                            mDeviceListRecyclerView
                                    .getLayoutManager(), mCarLifeDeviceListAdapter.getItemCount());
                }
                if (mLinearLayoutManager != null) {
                    if (verticalPosition > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        mScrolledPosition = mLinearLayoutManager.findLastVisibleItemPosition();
                    } else {
                        mScrolledPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                    }
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during scroll bar initialization
     */
    private void initializeScrollBar() {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null && getContext() != null && mScroll != null) {
            int initialPosition = mDeviceListRecyclerView.computeVerticalScrollOffset();
            if (getContext().getResources() != null) {
                int itemHeight = (int) getContext().getResources()
                        .getDimension(R.dimen.car_life_device_list_item_height);
                if (mDisplacement > PhoneHmiConstants.CONSTANT_ZERO) {
                    mScroll.initialize(itemHeight, mDisplacement, mDeviceListRecyclerView);
                } else {
                    mScroll.initialize(itemHeight, initialPosition, mDeviceListRecyclerView);
                    mDisplacement = initialPosition;
                }
            }
        }
        setScrollVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when the list has been scrolled.
     */
    private void setScrollVisibility() {
        TraceLog.entryLog();
        if (mVisiblePosition == PhoneHmiConstants.INVALID_POSITION) {
            mVisiblePosition = mLinearLayoutManager
                    .findLastCompletelyVisibleItemPosition() + PhoneHmiConstants.FIRST_INDEX;
        }
        if (mScroll != null && mScroll.isAdded() && mDeviceListRecyclerView != null) {
            CarLifeDeviceListAdapter carlifeDeviceListAdapter = (CarLifeDeviceListAdapter) mDeviceListRecyclerView
                    .getAdapter();
            if (carlifeDeviceListAdapter != null) {
                sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_DEVICE_ITEM_COUNT,
                        carlifeDeviceListAdapter.getItemCount());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getItemCount : " + carlifeDeviceListAdapter
                        .getItemCount());
                if (carlifeDeviceListAdapter.getItemCount() > PhoneHmiConstants.DEVICE_LIST_COUNT_FOUR) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(true);
                } else {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                }
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @param position : position of scroll to be done
     * @brief This method invoked when the list has been scrolled
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mDeviceListRecyclerView != null && getContext() != null) {
            if (mLinearLayoutManager != null && mDeviceListRecyclerView.getAdapter() != null) {
                if ((mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition())
                        == (mDeviceListRecyclerView.getAdapter().getItemCount()
                        - PhoneHmiConstants.CONSTANT_ONE)) {
                    mDeviceListRecyclerView.smoothScrollToPosition(position);
                } else {
                    mDeviceListRecyclerView.scrollToPosition(position);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceListRecyclerView is null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_CAR_LIFE_DEVICE_LIST_FRAGMENT_DEVICE_LIST_RECYCLER_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize :Rotated step size of tune knob.
     * @brief Method to get the listener of tune knob scrolled left.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        if (isShowing()) {
            if (mScrollRotation == PhoneHmiConstants.ScrollType.INVALID_SCROLL_TYPE) {
                mScrollRotation = PhoneHmiConstants.ScrollType.TUNE_KNOB_SCROLL_LEFT;
                if (mSelectedItemPosition == PhoneHmiConstants.INVALID_POSITION) {
                    mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                } else {
                    mSelectedItemPosition = mScrolledPosition;
                }
            }
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_SCROLL_LEFT_STEP_SIZE,
                    stepSize);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollLeft : " + stepSize);
            changeListItemPositionUp(stepSize);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_CARLIFE_DEVICE_LIST_FRAGMENT_IS_NOT_ACTIVE,
                    "CarLifeDeviceListFragment not active");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLifeDeviceListFragment not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to change the selected list item position down.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (mCarLifeDeviceListAdapter != null
                && mCarLifeDeviceListAdapter.getItemCount() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            mDeviceListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mCarLifeDeviceListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_SCROLL_SELECTED_POSITION,
                    mSelectedItemPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @param position : current position.
     * @brief This method is used to validate and set list position.
     */
    private void validateAndSetListPosition(int position) {
        TraceLog.entryLog();
        if (isAdded() && isVisible() && getUserVisibleHint()) {
            if (mCarLifeDeviceListAdapter != null && mSelectedItemPosition > mCarLifeDeviceListAdapter.getItemCount()
                    - PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                mSelectedItemPosition = mCarLifeDeviceListAdapter.getItemCount() - PhoneHmiConstants.DEFAULT_INDEX_ONE;
            } else if (mSelectedItemPosition < PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                mSelectedItemPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            } else {
                mSelectedItemPosition = position;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Position:" + mSelectedItemPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @return boolean: Return the screen active status
     * @brief Get function for screen active status
     */
    public boolean isShowing() {
        return mIsShowing;
    }

    /**
     * @param isShowing : Contains whether the current screen is showing.
     * @brief Set function to current screen is showing.
     */
    public void setIsShowing(boolean isShowing) {
        this.mIsShowing = isShowing;
    }

    /**
     * @param stepSize :Rotated step size of tune knob.
     * @brief Method to get the listener of tune knob scrolled right.
     */
    @Override
    public void onScrollRight(int stepSize) {
        TraceLog.entryLog();
        if (isShowing()) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_SCROLL_RIGHT_STEP_SIZE,
                    stepSize);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollRight" + stepSize);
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
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to change the selected list item position down.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        if (mCarLifeDeviceListAdapter != null
                && mCarLifeDeviceListAdapter.getItemCount() != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            if (mIsFirstTimeScrolled) {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                validateAndSetListPosition(mSelectedItemPosition);
            }
            mIsFirstTimeScrolled = true;
            mDeviceListRecyclerView.post(new Runnable() {
                /**
                 * @brief Overridden method to update the position according to scrolling.
                 */
                @Override
                public void run() {
                    mDeviceListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mCarLifeDeviceListAdapter.updateSelectedListItem(mSelectedItemPosition);
                }
            });
            sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_SCROLL_SELECTED_ITEM_POSITION,
                    mSelectedItemPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current position" + mSelectedItemPosition);
        } else {
            // Do nothing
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
            if (mCarLifeDeviceListAdapter != null) {
                mCarLifeDeviceListAdapter.onDeviceListClick(itemView, mSelectedItemPosition);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListAdapter is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DeviceListFragment not active");
        }
        TraceLog.exitLog();

    }

    /**
     * @param view :view
     * @brief : Method to handle click
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int id = view.getId();
        if (id == R.id.relativeLayout_back && getActivity() != null) {
            getActivity().finish();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to update carlife device list
     */

    public void updateCarLifeList() {
        TraceLog.entryLog();
        mListData = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        if (mCarLifeDeviceListAdapter != null && mListData != null) {
            mCarLifeDeviceListAdapter.updateCarLifeList(mListData);
            sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_LIST_SIZE, mListData.size());
            mVisiblePosition = PhoneHmiConstants.INVALID_POSITION;
            //Need to update scroll bar visibility if device list is updated
            initializeScrollBar();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CLDLF_ADAPTER_OR_LIST_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mCarLifeDeviceListAdapter or mListData is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @param position : position
     * @brief : Method to handle item click
     */

    @Override
    public void onItemClick(int position) {
        TraceLog.entryLog();
        mPosition = position;
        sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_LIST_ITEM_CLICK_POSITION, mPosition);
        boolean isAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
        if (isAnyProjectionActive) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_IS_PROJECTION_ACTIVE, isAnyProjectionActive);
            ProjectionSwitchConnectionPopupHandler handler
                    = new ProjectionSwitchConnectionPopupHandler(getContext(), this);
            handler.setOkEventStatus(CAR_LIFE_ACTIVITY);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                    .PROJECTION_SWITCH_CONNECTION_POPUP);
            String profile = mDeviceDetailsPresenter.checkActiveProjectionProfile(getActivity());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile : " + profile);
            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                handler.showPopup(bundle);
            }
        } else {
            if (mListData != null && !mListData.isEmpty() && mProjectionDetailsPresenter != null) {
                mProjectionDetailsPresenter.startProjection(mListData.get(position),
                        DeviceConstants.PROFILE_CAR_LIFE);

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param status : status where the popup event need to be handled.
     */
    @Override
    public void onProjectionPopupOkEventTriggered(int status) {
        sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_STATUS, status);
        if (status == CAR_LIFE_ACTIVITY) {
            if (mListData != null && !mListData.isEmpty() && mProjectionDetailsPresenter != null) {
                mProjectionDetailsPresenter.startProjection(mListData.get(mPosition),
                        DeviceConstants.PROFILE_CAR_LIFE);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_LIST_DATA_NULL, "mListData is null");
            }
        }
    }

    /**
     * @brief Notifies rejection in popup to listeners
     * @param status : Info about next action
     */
    @Override
    public void onProjectionPopupNoEventTriggered(int status) {
        // Do nothing
    }

    /**
     * @brief Method used to update carlife list.
     */
    public void updateCarLifeListOnDeviceDataChanged() {
        TraceLog.entryLog();
        mListData = mDeviceDetailsPresenter.getCarLifeSupportedDevices();
        if (mCarLifeDeviceListAdapter != null && !mListData.isEmpty()) {
            mCarLifeDeviceListAdapter.updateCarLifeList(mListData);
            sLogUtility.info(PhoneHmiLogIds.PHONE_CAR_LIFE_LIST_SIZE, mListData.size());
            mVisiblePosition = PhoneHmiConstants.INVALID_POSITION;
            //Need to update scroll bar visibility if device list is updated
            initializeScrollBar();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "updateCarLifeListOnDeviceDataChanged :: CL list empty...");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_CAR_LIFE_LIST_EMPTY);
        }
        TraceLog.exitLog();
    }
}