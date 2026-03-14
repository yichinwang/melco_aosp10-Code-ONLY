/**
 * @file       EngModeDetailsFragment.java
 * @brief      EngModeDetailsFragment loads view for EngMode detail.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.engmode.EngModeDisplayScreen;
import com.mitsubishielectric.ahu.app.engmode.EngModeProxiDetailsActivity;
import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.EngModeDetailPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief EngModeDetailsFragment loads view for EngMode detail.
 */
public class EngModeDetailsFragment extends Fragment implements IEngModeDetailView,
        EngModeDetailAdapter.ItemClickListener, ListPageScrollerFragment
                .ScrollFragmentInteractionListener, View.OnClickListener {

    /**
     * Static variable for recycler view index
     */
    private static int sIndex = EngModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX;

    /**
     * Static variable for recycler view top position
     */
    private static int sTop = EngModeHmiConstants.INITIAL_RECYCLERVIEW_TOP;

    /**
     * Reference to EngMode Detail List Items.
     */
    private List<EngModeListItem> mEngModeDetailListItems = new ArrayList<>();

    /**
     * Instance of EngModeDetailsFragment.
     */
    private EngModeDetailPresenter mEngModeDetailPresenter =
            new EngModeDetailPresenter(this);

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of Recycler View where the EngMode Details are listed.
     */
    private FastScrollRecyclerView mEngModeDetailsRecyclerView;

    /**
     * Instance of the layout where the recycler view is displayed.
     */
    private FrameLayout mFrameLayoutEngModeDetailView;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = EngModeHmiConstants.DISPLACEMENT;

    /**
     * Instance of EngModeDetailAdapter.
     */
    private EngModeDetailAdapter mEngModeDetailAdapter;

    /**
     * Instance of IUtil class.
     */
    private int mViewChange = 0;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Instance of ImageView for BackArrow.
     */
    private ImageView mImageViewBackArrow;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mPickedPosition = 0;

    /**
     * Reference to store Current Picked position.
     */
    private int mUpdatedPickedPosition = 0;

    /**
     * Reference to ProgressBar.
     */
    private ProgressBar mProgressBar;

    /**
     * Reference to TextView.
     */
    private TextView mProgressResult;

    /**
     * Variable to hold initial value for Progressbar.
     */
    private int mProgressInitialCount = 0;

    /**
     * Variable to hold resultant data count value for Progressbar.
     */
    private int mProgressResultCount = 0;

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return                   EngModeDetailsFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        // View to inflate the layout for this fragment.
        View engModeDetailsFragmentView = inflater.inflate(R.layout
                .fragment_engmode_detail, container, false);
        mFrameLayoutEngModeDetailView = engModeDetailsFragmentView.findViewById(R.id
                .frame_layout_settings_details_list);
        mScrollLayout = engModeDetailsFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_detail);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        initializeScrollView();
        mEngModeDetailPresenter.loadEngModeDetailList(getActivity());
        mImageViewBackArrow = getActivity().findViewById(R.id.image_back_arrow);
        mImageViewBackArrow.setOnClickListener(this);
        mProgressBar = engModeDetailsFragmentView.findViewById(R.id.progressBar);
        mProgressBar.setVisibility(View.INVISIBLE);
        mProgressResult = engModeDetailsFragmentView.findViewById(R.id.progressResult);
        mProgressResult.setVisibility(View.INVISIBLE);
        TraceLog.exitLog();
        return engModeDetailsFragmentView;
    }


    /**
     * @brief Method to Initialize Scroll View.
     */
    private void initializeScrollView() {
        mListPageScrollerFragment = new ListPageScrollerFragment();
        TraceLog.entryLog();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_detail,
                mListPageScrollerFragment).commit();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to listen Scroll.
     * @param verticalDisplacement : int vertical displacement
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();
        mEngModeDetailsRecyclerView.stopScroll();
        mEngModeDetailsRecyclerView.scrollBy(mDisplacement, verticalDisplacement);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Update EngMode Details list.
     * @param engModeListItems : int property Id.
     */
    @Override
    public void updateEngModeDetailList(List<EngModeListItem> engModeListItems) {
        TraceLog.entryLog();
        mEngModeDetailListItems.clear();
        this.mEngModeDetailListItems.addAll(engModeListItems);
        mEngModeDetailsRecyclerView = new FastScrollRecyclerView(getContext());


        mEngModeDetailsRecyclerView.setPopupBgColor(ContextCompat.getColor(getContext(), R.color.color_selected));
        mEngModeDetailsRecyclerView.setPopupTextColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mEngModeDetailsRecyclerView.setThumbColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mEngModeDetailsRecyclerView.setThumbInactiveColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mEngModeDetailsRecyclerView.setTrackColor(ContextCompat.getColor(getContext(), R.color.color_divider));
        mFrameLayoutEngModeDetailView.addView(mEngModeDetailsRecyclerView);
        mEngModeDetailsRecyclerView.setLayoutManager(mLinearLayoutManager);
        mEngModeDetailAdapter = new EngModeDetailAdapter(
                engModeListItems, this, true);
        mEngModeDetailsRecyclerView.setAdapter(mEngModeDetailAdapter);
        mEngModeDetailsRecyclerView.addOnScrollListener(new RecyclerView
                .OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mEngModeDetailsRecyclerView
                                .getLayoutManager(),
                        mEngModeDetailAdapter.getItemCount());
            }
        });

        mEngModeDetailsRecyclerView.getViewTreeObserver()
                .addOnGlobalLayoutListener(() -> {
                    if (getContext() != null) {
                        mListPageScrollerFragment.initialize(mEngModeDetailsRecyclerView.getHeight());

                    }
                });
        showScrollButton(engModeListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll button in Detail List in Engineering Mode Screen
     * @param engModeListItems : EngModeListItem list.
     */
    private void showScrollButton(List<EngModeListItem> engModeListItems) {
        TraceLog.entryLog();
        if (engModeListItems != null && !engModeListItems.isEmpty()) {
            if (engModeListItems.get(0) != null && engModeListItems.get(0).getPropertyId()
                    == EngModeHmiConstants.EngModeMainList.FLASH_STATUS_OF_MEMORY_MAJOR_PARTITION) {
                showScrollView();
            } else {
                if (engModeListItems.size() <= EngModeHmiConstants
                        .CURRENT_ENG_MODE_LIST_VERTICAL_SPAN) {
                    mScrollLayout.setVisibility(View.INVISIBLE);
                } else {
                    showScrollView();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show scroll button in Detail List in Engineering Mode Screen
     */
    private void showScrollView() {
        RelativeLayout.LayoutParams recyclerViewParams = (RelativeLayout.LayoutParams)
                mFrameLayoutEngModeDetailView.getLayoutParams();
        recyclerViewParams.setMargins(EngModeHmiConstants.EngModeDetailListParam.MARGIN_LEFT,
                EngModeHmiConstants.EngModeDetailListParam.MARGIN_TOP,
                EngModeHmiConstants.EngModeDetailListParam.MARGIN_RIGHT,
                EngModeHmiConstants.VIEW_ZERO_MARGIN);
        mFrameLayoutEngModeDetailView.setLayoutParams(recyclerViewParams);
        mScrollLayout.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to update eng mode details list when view changed.
     * @param engModeListItems : List of eng mode detail.
     */
    @Override
    public void updateChangedEngModeDetails(List<EngModeListItem> engModeListItems) {
        TraceLog.entryLog();
        List<EngModeListItem> engModeLocalList = null;
        if (engModeListItems != null && !engModeListItems.isEmpty()) {
            engModeLocalList = engModeListItems;
            mEngModeDetailListItems.clear();
            this.mEngModeDetailListItems.addAll(engModeLocalList);
            mEngModeDetailAdapter.setEngModeDetailList(engModeLocalList);
            mEngModeDetailAdapter.notifyDataSetChanged();
            showScrollButton(engModeLocalList);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_DETAILS_FRAGMENT_ENGMODE_DETAILADAPTER_NOT_INITIALIZED);
        }
        updateSelectedListItem(false);
        mPickedPosition = 0;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update eng mode details list.
     * @param engModeDetailList : List of eng mode detail.
     */
    @Override
    public void updateListDetails(List<EngModeListItem> engModeDetailList) {
        TraceLog.entryLog();
        if (engModeDetailList != null && sIndex != EngModeHmiConstants
                .INITIAL_RECYCLERVIEW_INDEX) {
            mEngModeDetailAdapter.setEngModeDetailList(engModeDetailList);
            mEngModeDetailListItems.clear();
            this.mEngModeDetailListItems.addAll(engModeDetailList);
            mEngModeDetailAdapter.notifyDataSetChanged();
            mLinearLayoutManager.scrollToPositionWithOffset(sIndex, sTop);
            sTop = EngModeHmiConstants.INITIAL_RECYCLERVIEW_TOP;
            sIndex = EngModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX;
            mViewChange++;
            mPickedPosition = mUpdatedPickedPosition;
            updateSelectedListItem(false);
        } else if (engModeDetailList != null) {
            // To pick the latest first index while switching
            sIndex = mLinearLayoutManager.findFirstVisibleItemPosition();

            //To pick the view from the child at zero index
            View v = mEngModeDetailsRecyclerView.getChildAt(EngModeHmiConstants.ZERO_INDEX);

            //To get the Top index of the Recycler view
            sTop = (v == null) ? EngModeHmiConstants.ZERO_INDEX : (v.getTop()
                    - mEngModeDetailsRecyclerView.getPaddingTop());
            mEngModeDetailAdapter.setEngModeDetailList(engModeDetailList);
            mEngModeDetailAdapter.notifyDataSetChanged();
            mViewChange++;
            mEngModeDetailListItems.clear();
            this.mEngModeDetailListItems.addAll(engModeDetailList);
            mUpdatedPickedPosition = mPickedPosition;
            mPickedPosition = 0;
            updateSelectedListItem(true);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_DETAILS_FRAGMENT_ENGMODE_DETAILADAPTER_NOT_INITIALIZED);
        }
        updateSelectedListItem(false);
        mPickedPosition = 0;
        if (engModeDetailList != null) {
            showScrollButton(engModeDetailList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param position : Item Position.
     */
    @Override
    public void onListClick(View v, int position) {
        if (position >= 0) {
            mPickedPosition = position;
            int propertyId = mEngModeDetailListItems.get(position).getPropertyId();
            switch (propertyId) {
                case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION:
                case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA:
                    checkGpsPermission();
                    break;
                case EngModeHmiConstants.EngModeMainList.HWINFO_DOWNLOAD_USER_DATA:
                case EngModeHmiConstants.EngModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA:
                case EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY:
                case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG:
                case EngModeHmiConstants.EngModeMainList.DOWNLOAD_SETTINGS:
                case EngModeHmiConstants.EngModeMainList.RESTORE_SETTINGS:
                case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_RESTORE_PROXY:
                    grantPermissionForReadOrWrite();
                    break;
                case EngModeHmiConstants.EngModeMainList.SETTINGS_USERDATA_DOWNLOAD_DEVLOG:
                    grantPermissionForReadOrWrite();
                    break;
                case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ANDROID_SETTINGS:
                    getContext().startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
                    getActivity().finish();
                    break;
                case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_PROXI_DETAILS:
                    getContext().startActivity(new Intent(getContext(), EngModeProxiDetailsActivity.class));
                    break;
                case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_BASELINE_RESET:
                    mEngModeDetailPresenter.showDialogAlert(EngModeHmiConstants.EngModeMainList
                                    .SYSTEM_RESET_BASELINE_RESET, "Execute Baseline Reset?");
                    break;
                case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_IVSM_RESET:
                    mEngModeDetailPresenter.showDialogAlert(EngModeHmiConstants.EngModeMainList
                            .SYSTEM_RESET_IVSM_RESET, "Execute IVSM Reset?");
                    break;
                case EngModeServiceInterfaceConstants.EngModeKindId.HU_RESET_START_REQUEST:
                    mEngModeDetailPresenter.showDialogAlert(EngModeServiceInterfaceConstants
                            .EngModeKindId.HU_RESET_START_REQUEST, "Execute HU Reset?");
                    break;
                default:
                    updateSelectedListItem(true);
                    mEngModeDetailPresenter.loadEngModeDetailSubList(position);
                    break;
            }
        }

    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param view :            Item Position.
     * @param adapterPosition : int current set value
     */
    @Override
    public void onSelectListClick(View view, int adapterPosition) {
        mPickedPosition = adapterPosition;
        updateSelectedListItem(true);
        mEngModeDetailPresenter.onEngModeViewChangedForSubListSelection(adapterPosition);
    }


    /**
     * @brief Method for onRadioListClick action of Recycler View.
     * @param view : View Id
     * @param position : Item Position.
     * @param radioButtonArrayList : radio group
     */
    @Override
    public void onRadioListClick(View view, int position, ArrayList<RadioButton> radioButtonArrayList) {
        mEngModeDetailPresenter.onRadioButtonChanged(position, radioButtonArrayList);
    }

    /**
     * @brief Method for onToggle Button Click.
     * @param position : Item Position.
     */
    @Override
    public void onToggleListClick(View view, int position, boolean isChecked) {
        mEngModeDetailPresenter.onToggleButtonClicked(position, isChecked);
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        mEngModeDetailPresenter.startObserver();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        mEngModeDetailPresenter.stopObserver();
    }

    /**
     * @brief Method to load detail list when back button pressed
     * @param view : view of onclick.
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.image_back_arrow) {
            handelBackPress();
        }
    }

    /**
     * @brief Method to handel back button press
     */
    private void handelBackPress() {
        if (mViewChange != 0) {
            mImageViewBackArrow.setVisibility(View.VISIBLE);
            mViewChange--;
            mEngModeDetailPresenter.loadPreviousLevel();
        } else {
            getFragmentManager().popBackStackImmediate();
            mImageViewBackArrow.setVisibility(View.INVISIBLE);
            mEngModeDetailPresenter.clearEngModeDetailsHistory();
        }
        if (EngModeHmiConstants.getAmSignalStrengthRequest()) {
            EngModeHmiConstants.setAmSignalStrengthRequest(false);
        }
        if (EngModeHmiConstants.getFmSignalStrengthRequest()) {
            EngModeHmiConstants.setFmSignalStrengthRequest(false);
        }
        if (EngModeHmiConstants.getDabTunerReq() && (!mEngModeDetailListItems.isEmpty()
                && mEngModeDetailListItems.get(0).getPropertyType()
                != EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER)) {
            EngModeHmiConstants.setDabTunerReq(false);
        }
        if ((!mEngModeDetailListItems.isEmpty()
                && mEngModeDetailListItems.get(0).getPropertyType()
                != EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER)) {
            SiriusxmServiceInterfaceManager.getInstance().stopEngMode();
        }
        if ((!mEngModeDetailListItems.isEmpty()
                && mEngModeDetailListItems.get(0).getPropertyType()
                != EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION)) {
            SiriusxmServiceInterfaceManager.getInstance().stopEngMode();
        }
    }

    /*
     * @brief Method to display Screen.
     * @param propertyId : propertyId for display screen.
     */
    @Override
    public void showScreen(int propertyId) {
        TraceLog.entryLog();
        Intent i = new Intent(getContext(), EngModeDisplayScreen.class);
        i.putExtra("propertyId", propertyId);
        String showScreen = "ShowScreen" + propertyId;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAILS_FRAGMENT_PROPERTY_ID, showScreen);
        Objects.requireNonNull(getActivity()).startActivity(i);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display toast message for download or restore status.
     * @param message : string value for download or restore.
     */
    @Override
    public void displayToast(final String message) {

        getActivity().runOnUiThread(() -> Toast.makeText(getContext(), message,
                Toast.LENGTH_SHORT).show());
    }

    /**
     * @brief method used to notify count value to progress bar.
     */
    @Override
    public void notifyResultCountToProgress(int broadcastCount) {
        TraceLog.entryLog();
        mProgressResultCount = broadcastCount;
        mProgressInitialCount = 0;
        TraceLog.exitLog();
    }

    /**
     * @brief method used to update count value to progress bar.
     */
    @Override
    public void updateProgress() {
        mProgressInitialCount++;
        getActivity().runOnUiThread(() -> {
            if (mProgressResult.getVisibility() == View.GONE
                    || mProgressResult.getVisibility() == View.INVISIBLE) {
                mProgressResult.setVisibility(View.VISIBLE);
            }
            mProgressResult.setText(mProgressInitialCount + "/" + mProgressResultCount);
        });

    }

    @Override
    public void onBackButtonPressed() {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_FR_EXT_BACK_BTN_PRESSED, mViewChange);
        handelBackPress();
    }

    /**
     * @brief Method to update the Selected Item using Hard Control.
     * @param scrollViewToPosition : boolean to check Recyclear view scroll.
     */
    private void updateSelectedListItem(boolean scrollViewToPosition) {
        TraceLog.entryLog();
        if (scrollViewToPosition) {
            mEngModeDetailsRecyclerView.scrollToPosition(mPickedPosition);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_N0_NEED_TOSCROLL_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to grant permission for Read or Write.
     */
    private void grantPermissionForReadOrWrite() {
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission
                .WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    EngModeHmiConstants.WRITE_EXTERNAL_STORAGE_REQUEST_CODE);
        } else {
            mEngModeDetailPresenter.downloadOrRestoreData(mPickedPosition);
        }
    }

    /**
     * @brief method used to show dialog/progress
     */
    @Override
    public void showProgressBar() {
        mProgressBar.setVisibility(View.VISIBLE);
        getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        TraceLog.exitLog();
    }

    /**
     * @brief method used to dismiss dialog/progress
     */
    @Override
    public void dismissProgressBar() {
        TraceLog.entryLog();

        getActivity().runOnUiThread(() -> {
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
            mProgressBar.setVisibility(View.GONE);
            mProgressResult.setVisibility(View.GONE);
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Check permission for GPS.
     */
    private void checkGpsPermission() {
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission
                .ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    EngModeHmiConstants.ACCESS_FINE_LOCATION_REQUEST_CODE);
        } else {
            updateSelectedListItem(true);
            mEngModeDetailPresenter.loadEngModeDetailSubList(mPickedPosition);
        }
    }

    /**
     * @brief Method to grant runtime permissions.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        switch (requestCode) {
            case EngModeHmiConstants.ACCESS_FINE_LOCATION_REQUEST_CODE:
                updateSelectedListItem(true);
                mEngModeDetailPresenter.loadEngModeDetailSubList(mPickedPosition);
                break;
            case EngModeHmiConstants.WRITE_EXTERNAL_STORAGE_REQUEST_CODE:
                updateSelectedListItem(true);
                mEngModeDetailPresenter.downloadOrRestoreData(mPickedPosition);
                break;
            default:
                break;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
