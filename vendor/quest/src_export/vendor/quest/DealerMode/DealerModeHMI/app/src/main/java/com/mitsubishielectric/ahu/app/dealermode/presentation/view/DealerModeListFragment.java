/**
 * @file        DealerModeListFragment.java
 * @brief       DealerModeListFragment loads view for DealerMode List.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.dealermode.R;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeListPresenter;

import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief DealerModeListFragment loads view for main menu list.
 */

public class DealerModeListFragment extends Fragment implements IDealerModeListView,
        DealerModeListAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener {

    /**
     * Instance of external storage write request request code
     */
    private static final  int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE = 101;

    /**
     * Static variable for recycler view index
     */
    private static int sIndex = DealerModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX;

    /**
     * Static variable for recycler view top position
     */
    private static int sTopPosition = DealerModeHmiConstants.INITIAL_RECYCLERVIEW_TOP;

    /**
     * Instance of Recycler View where the DealerMode Item list are listed.
     */
    private FastScrollRecyclerView mRecyclerViewDealerModeList;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of DealerModeListPresenter.
     */
    private DealerModeListPresenter mDealerModeListPresenter =
            new DealerModeListPresenter(this);

    /**
     * Instance of the layout where the recycler view is displayed.
     */
    private FrameLayout mFrameLayoutDealerModeListView;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = DealerModeHmiConstants.DISPLACEMENT;

    /**
     * Instance of DealerModeDetailAdapter.
     */
    private DealerModeListAdapter mDealerModeListAdapter;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of SelectedPropId
     */
    private int mSelectedPropId;

    /**
     * Reference to ProgressBar.
     */
    private ProgressBar mProgressBar;

    /**
     * Variable to hold View change state.
     */
    private boolean mViewChange = false;

    /**
     * @brief Method invokes when view is created.
     * @param inflater           : LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return View : DealerModeListFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        // View to inflate the layout for this fragment
        View dealerModeListFragmentView = inflater.inflate(R.layout
                .fragment_dealermode_list, container, false);
        mFrameLayoutDealerModeListView = dealerModeListFragmentView.findViewById(R.id
                .dealer_mode_frame_layout_list
        );
        mScrollLayout = dealerModeListFragmentView.findViewById(R.id
                .dealer_mode_frame_layout_scroll_bar);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mDealerModeListPresenter.loadDealerModeList(getActivity());
        mProgressBar = dealerModeListFragmentView.findViewById(R.id.progressBar);
        mProgressBar.setVisibility(View.INVISIBLE);
        initializeScrollView();

        TraceLog.exitLog();
        return dealerModeListFragmentView;
    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();

        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.dealer_mode_frame_layout_scroll_bar,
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
        TraceLog.entryLog();
        mDealerModeListPresenter.startObserver();
        //To check whether recycler view index is initial(-1) or changed
        if (sIndex != DealerModeHmiConstants.INITIAL_RECYCLERVIEW_INDEX) {
            mLinearLayoutManager.scrollToPositionWithOffset(sIndex, sTopPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onPause method
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mDealerModeListPresenter.stopObserver();
        // To pick the latest first index while switching
        sIndex = mLinearLayoutManager.findFirstVisibleItemPosition();
        //To pick the view from the child at zero index
        View v = mRecyclerViewDealerModeList.getChildAt(
                DealerModeHmiConstants.RECYCLERVIEW_ZERO_INDEX);
        //To get the Top index of the Recycler view
        sTopPosition = (v == null) ? DealerModeHmiConstants.RECYCLERVIEW_ZERO_INDEX : (v.getTop()
                - mRecyclerViewDealerModeList.getPaddingTop());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to trigger after scroll.
     * @param verticalDisplacement : vertical displacement of scroll bar
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();
        mRecyclerViewDealerModeList.stopScroll();
        mRecyclerViewDealerModeList.scrollBy(mDisplacement, verticalDisplacement);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update DealerMode list items.
     * @param dealerModeListItems : List of DealerMode items.
     */
    @Override
    public void updateDealerModeList(ArrayList<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();

        mRecyclerViewDealerModeList = new FastScrollRecyclerView(getContext());

        mRecyclerViewDealerModeList.setPopupBgColor(ContextCompat.getColor(getContext(), R.color.color_selected));
        mRecyclerViewDealerModeList.setPopupTextColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewDealerModeList.setThumbColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewDealerModeList.setThumbInactiveColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mRecyclerViewDealerModeList.setTrackColor(ContextCompat.getColor(getContext(), R.color.color_divider));

        mFrameLayoutDealerModeListView.addView(mRecyclerViewDealerModeList);

        mRecyclerViewDealerModeList.setLayoutManager(mLinearLayoutManager);
        mDealerModeListAdapter = new DealerModeListAdapter(
                dealerModeListItems, this, true);
        mRecyclerViewDealerModeList.setAdapter(mDealerModeListAdapter);
        mRecyclerViewDealerModeList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mRecyclerViewDealerModeList

                                .getLayoutManager(),
                        mDealerModeListAdapter.getItemCount());
            }
        });

        mRecyclerViewDealerModeList.getViewTreeObserver()
                .addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (getContext() != null) {
                            mListPageScrollerFragment.initialize(mRecyclerViewDealerModeList.getHeight());
                        }
                    }
                });

        showScrollButton(dealerModeListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll button in Detail List in Dealer Mode Screen
     * @param dealerModeListItems : DealerModeListItem list.
     */
    private void showScrollButton(ArrayList<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();

        if (dealerModeListItems != null) {
            if (dealerModeListItems.size()
                    <= DealerModeHmiConstants.CURRENT_DEALER_MODE_LIST_VERTICAL_SPAN) {
                mScrollLayout.setVisibility(View.GONE);
            } else {
                RelativeLayout.LayoutParams recyclerViewParams = (RelativeLayout.LayoutParams)
                        mFrameLayoutDealerModeListView.getLayoutParams();
                recyclerViewParams.setMargins(
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_LEFT,
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_TOP,
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_RIGHT,
                        DealerModeHmiConstants.VIEW_ZERO_MARGIN);
                mFrameLayoutDealerModeListView.setLayoutParams(recyclerViewParams);
                mScrollLayout.setVisibility(View.VISIBLE);
            }

        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LIST_FR_SHOW_SCROLL_BUTTON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update dealer mode details list.
     * @param dealerModeListItems : Dealer mode list items.
     */
    @Override
    public void updateChangedDealerModeDetails(List<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();
        List<DealerModeListItem> dealerModeListItem;
        if (dealerModeListItems != null) {
            dealerModeListItem = new ArrayList<>(dealerModeListItems);
            mDealerModeListAdapter.setDealerModeList(dealerModeListItem);
            mDealerModeListAdapter.notifyDataSetChanged();
            mViewChange = !mViewChange;
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_FR_UPDATE_CHANGED_DETAILS);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief method used to notify total count of next data.
     * @param nextDataCount : Next Data Count.
     */
    @Override
    public void notifyResultCountToProgress(int nextDataCount) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param view :     View clicked view
     * @param position : Item Position position of item clicked.
     */
    @Override
    public void onListClick(View view, int position) {
        TraceLog.entryLog();
        mSelectedPropId = position;
        switch (position) {
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS:
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA:
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA:
                checkWritePermission();
                break;
            default:
                mDealerModeListPresenter.loadDealerModeDetails(position);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Check write permission.
     */
    private void checkWritePermission() {
        TraceLog.entryLog();
        if (ContextCompat.checkSelfPermission(getActivity(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);

        } else if (isUsbAvailable()) {
            mDealerModeListPresenter.sendDownloadCmd(mSelectedPropId);
        } else {
            Toast.makeText(getActivity(), DealerModeHmiConstants.NO_USB_DEVICE_CONNECTED_MEG,
                    Toast.LENGTH_SHORT).show();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        TraceLog.entryLog();
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (isUsbAvailable()) {
                    mDealerModeListPresenter.sendDownloadCmd(mSelectedPropId);
                } else {
                    Toast.makeText(getActivity(), DealerModeHmiConstants.NO_USB_DEVICE_CONNECTED_MEG,
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getActivity(), "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        } else {
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_REQ_CODE, requestCode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if USB device is attached
     * @return boolean  : isUsbAttached
     */
    private boolean isUsbAvailable() {

        boolean isUsbAttached = false;
        UsbManager usbManager = getActivity().getSystemService(UsbManager.class);
        if (usbManager != null) {
            HashMap<String, UsbDevice> devices = usbManager.getDeviceList();
            if (!devices.isEmpty()) {
                for (Map.Entry<String, UsbDevice> entry : devices.entrySet()) {
                    UsbDevice device = entry.getValue();
                    device.getDeviceClass();
                    UsbInterface usbInterface = device.getInterface(0);
                    mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_USB_INTERFACE_DATA,
                            new Integer[]{usbInterface.getInterfaceClass(), usbInterface.getInterfaceSubclass(),
                                    usbInterface.getInterfaceProtocol()});
                    if (usbInterface.getInterfaceClass() == UsbConstants.USB_CLASS_MASS_STORAGE
                            && usbInterface.getInterfaceSubclass() == DealerModeHmiConstants.USB_INTERFACE_SUBCLASS
                            && usbInterface.getInterfaceProtocol() == DealerModeHmiConstants.USB_INTERFACE_PROTOCOL) {
                        isUsbAttached = true;
                        break;
                    }
                }
            }
        }
        return isUsbAttached;
    }

    /**
     * @brief Method to Show progress Bar.
     */
    @Override
    public void showProgressBar() {
        TraceLog.entryLog();
        mProgressBar.setVisibility(View.VISIBLE);
        getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss progress Bar.
     * @param message : Toast Message
     */
    @Override
    public void dismissProgressBar(final String message) {
        TraceLog.entryLog();
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mProgressBar.setVisibility(View.INVISIBLE);
                getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
            }
        });
        TraceLog.exitLog();
    }

}
