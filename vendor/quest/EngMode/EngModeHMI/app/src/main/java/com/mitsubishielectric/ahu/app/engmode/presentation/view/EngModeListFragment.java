/**
 * @file       EngModeListFragment.java
 * @brief      EngModeListFragment loads view for EngMode List.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.getRegisterUsbReciever;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.engmode.EngModeCameraActivity;
import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.EngModeListPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief EngModeListFragment loads view for main menu list.
 */
public class EngModeListFragment extends Fragment implements IEngModeListView,
        EngModeListAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener {

    /**
     * Static variable for recycler view index
     */
    private static int sIndex = EngModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX;

    /**
     * Static variable for recycler view top position
     */
    private static int sTopPosition = EngModeHmiConstants.INITIAL_RECYCLERVIEW_TOP;

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mPickedPosition = 0;

    /**
     * Reference to ProgressBar.
     */
    private ProgressBar mProgressBar;

    /**
     * Instance of EngModeListPresenter.
     */
    private EngModeListPresenter mEngModeListPresenter;

    /**
     * Instance of Recycler View where the EngMode Item list are listed.
     */
    private FastScrollRecyclerView mRecyclerViewEngModeList;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of the layout where the recycler view is displayed.
     */
    private FrameLayout mFrameLayoutEngModeListView;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = EngModeHmiConstants.DISPLACEMENT;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Reference to EngMode Detail List Items.
     */
    private List<EngModeListItem> mEngModeListItems = new ArrayList<>();

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return : EngModeListFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModeListPresenter = new EngModeListPresenter(this, getActivity());
        // View to inflate the layout for this fragment
        View engModeListFragmentView = inflater.inflate(R.layout
                .fragment_engmode_list, container, false);
        mFrameLayoutEngModeListView = engModeListFragmentView.findViewById(R.id
                .frame_layout_settings_list
        );
        mScrollLayout = engModeListFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_detail);
        mProgressBar = engModeListFragmentView.findViewById(R.id.progressBar1);
        mProgressBar.setVisibility(View.INVISIBLE);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mEngModeListPresenter.loadEngModeList();
        initializeScrollView();
        TraceLog.exitLog();
        return engModeListFragmentView;
    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_detail,
                mListPageScrollerFragment).commit();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onResume method
     */
    @Override
    public void onResume() {
        super.onResume();
        mEngModeListPresenter.startObserver();
        //To check whether recycler view index is initial(-1) or changed
        if (sIndex != EngModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX) {
            mLinearLayoutManager.scrollToPositionWithOffset(sIndex, sTopPosition);
        }
    }

    /**
     * @brief Invokes the onPause method
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mEngModeListPresenter.stopObserver();
        // To pick the latest first index while switching
        sIndex = mLinearLayoutManager.findFirstVisibleItemPosition();
        //To pick the view from the child at zero index
        View v = mRecyclerViewEngModeList.getChildAt(EngModeHmiConstants.RECYCLERVIEW_ZERO_INDEX);
        //To get the Top index of the Recycler view
        sTopPosition = (v == null) ? EngModeHmiConstants.RECYCLERVIEW_ZERO_INDEX : (v.getTop()
                - mRecyclerViewEngModeList.getPaddingTop());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to trigger after scroll.
     * @param verticalDisplacement : vertical displacement of scroll bar
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();

        mRecyclerViewEngModeList.stopScroll();
        mRecyclerViewEngModeList.scrollBy(mDisplacement, verticalDisplacement);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update EngMode list items.
     * @param engModeListItems : List of EngMode items.
     */
    @Override
    public void updateEngModeList(List<EngModeListItem> engModeListItems) {
        TraceLog.entryLog();
        mEngModeListItems.clear();
        mEngModeListItems.addAll(engModeListItems);
        mRecyclerViewEngModeList = new FastScrollRecyclerView(getContext());

        mRecyclerViewEngModeList.setPopupBgColor(ContextCompat.getColor(getContext(), R.color.color_selected));
        mRecyclerViewEngModeList.setPopupTextColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewEngModeList.setThumbColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewEngModeList.setThumbInactiveColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewEngModeList.setTrackColor(ContextCompat.getColor(getContext(), R.color.color_divider));
        mFrameLayoutEngModeListView.addView(mRecyclerViewEngModeList);

        mRecyclerViewEngModeList.setLayoutManager(mLinearLayoutManager);
        EngModeListAdapter engModeListAdapter = new EngModeListAdapter(engModeListItems,
                this, true);
        mRecyclerViewEngModeList.setAdapter(engModeListAdapter);
        mRecyclerViewEngModeList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;

                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mRecyclerViewEngModeList
                                .getLayoutManager(),
                        engModeListAdapter.getItemCount());


            }
        });

        mRecyclerViewEngModeList.getViewTreeObserver()
                .addOnGlobalLayoutListener(() -> {
                    if (getContext() != null) {
                        mListPageScrollerFragment.initialize(mRecyclerViewEngModeList.getHeight());

                    }
                });

        showScrollButton(engModeListItems);
        TraceLog.exitLog();
    }

    @Override
    public void loadCameraScreen(int selectedId) {
        TraceLog.entryLog();
        Intent i = new Intent(getContext(), EngModeCameraActivity.class);
        i.putExtra("propertyId", selectedId);
        String showScreen = "ShowScreen" + selectedId;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAILS_FRAGMENT_PROPERTY_ID, showScreen);
        Objects.requireNonNull(getActivity()).startActivity(i);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll button in Detail List in Engineering Mode Screen
     * @param engModeListItems : EngModeListItem list.
     */
    private void showScrollButton(List<EngModeListItem> engModeListItems) {
        TraceLog.entryLog();

        if (engModeListItems.size() > EngModeHmiConstants.CURRENT_ENG_MODE_LIST_VERTICAL_SPAN) {
            RelativeLayout.LayoutParams recyclerViewParams = (RelativeLayout.LayoutParams)
                    mFrameLayoutEngModeListView.getLayoutParams();
            recyclerViewParams.setMargins(EngModeHmiConstants.EngModeDetailListParam.MARGIN_LEFT,
                    EngModeHmiConstants.EngModeDetailListParam.MARGIN_TOP,
                    EngModeHmiConstants.EngModeDetailListParam.MARGIN_RIGHT,
                    EngModeHmiConstants.VIEW_ZERO_MARGIN);
            mFrameLayoutEngModeListView.setLayoutParams(recyclerViewParams);
            mScrollLayout.setVisibility(View.VISIBLE);

        } else {
            mScrollLayout.setVisibility(View.GONE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param view : View clicked view
     * @param position : property Id of item clicked.
     */
    @Override
    public void onListClick(View view, int position) {
        TraceLog.entryLog();
        if (position >= 0) {
            mPickedPosition = position;
            int propertyId = mEngModeListItems.get(position).getPropertyId();
            switch (propertyId) {
                case EngModeHmiConstants.EngModeMainList.USB_INFORMATION:
                    mEngModeListPresenter.registerUsbReciever();
                    mEngModeListPresenter.loadEngModeDetails(propertyId);
                    break;
                case EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA:
                case EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA:
                    grantPermissionForReadOrWrite();
                    break;
                default:
                    mEngModeListPresenter.loadEngModeDetails(propertyId);
                    break;
            }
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
            mEngModeListPresenter.downloadOrRestoreData(mPickedPosition);
        }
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
        });
        TraceLog.exitLog();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (getRegisterUsbReciever()) {
            mEngModeListPresenter.unregisterUsbReciever();
        }
    }

}