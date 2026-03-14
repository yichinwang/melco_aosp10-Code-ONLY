/**
 * @file        PersonalAccountInfoDialogFragment.java
 * @brief       This Class loads of Profile Info Dialog Fragment Class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Ashil
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.PersonalAccountCloudInfoAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.cloudinfomenu.CloudInfoMenuManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.cloudinfomenu.CloudInfoModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;
import java.util.Objects;



/**
 * @brief PersonalAccountCloudInfoDialogFragment loads the Fragment Profile Cloud Info
 */
public class PersonalAccountCloudInfoDialogFragment extends PersonalAccountDialogFragment
        implements View.OnClickListener, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener {

    private boolean mIsCustomScrollbar = false;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement = UiConstants.DATA_VALUE_ZERO;

    /**
     * Info heading textview
     */
    private TextView mHeading;

    /**
     * RecyclerView for profile item display.
     */
    private FastScrollRecyclerView mCloudInfoRecyclerview;

    /**
     * Variable to store vehicle model
     */
    private int mVehicleModel;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store adapter.
     */
    private PersonalAccountCloudInfoAdapter mCloudInfoAdapter;

    /**
     * GridLayoutManager
     */
    private GridLayoutManager mGridLayoutManager;


    /**
     * Constructor of PersonalAccountInfoDialogFragment.
     */
    public PersonalAccountCloudInfoDialogFragment() {
        super();
        super.setCancelable(false);
    }

    /**
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     * @param inflater           :  The LayoutInflater object that can be used to inflate any views
     *                           in the fragment,
     * @param container          : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable
                                     Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_ON_CREATE_VIEW);
        View view = inflater.inflate(R.layout.fragment_dialog_cloud_info, container, false);

        View dialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        dialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        mContext = view.getContext();
        mHeading = view.findViewById(R.id.title_heading);
        setTitleText(mContext);
        LinearLayout closeButton = view.findViewById(R.id.image_close_btn_layout);
        closeButton.setOnClickListener(this);

        mCloudInfoRecyclerview = view.findViewById(R.id.account_recyclerview);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mGridLayoutManager = new GridLayoutManager(getContext(), 2);
        mCloudInfoRecyclerview.setLayoutManager(mGridLayoutManager);
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.cloud_grid_spacing);
        mCloudInfoRecyclerview.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
        setFullScreen(false);

        mIsCustomScrollbar = isCustomScrollBarEnabled();
        if (mIsCustomScrollbar) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.account_info_scroll_bar, mScroll).commit();
            mScroll.addScrollFragmentInteractionListener(this);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.account_info_scroll_bar, mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        initialiseScrollBar();
        initCloudAdapter();
        mCloudInfoRecyclerview.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;
                int itemsCount = mCloudInfoAdapter.getItemCount();
                if (mIsCustomScrollbar) {
                    mScroll.onScrollComplete(mCloudInfoRecyclerview);
                    mScroll.updateUpDownVisibility(mGridLayoutManager,
                            mCloudInfoAdapter.getItemCount());
                } else {
                    mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager, itemsCount);
                }
            }
        });
        return view;
    }

    /**
     * @brief Method to fill content with heading
     * @param context instance of Context
     */
    private void setTitleText(Context context) {
        String content = context.getString(hmi.common.resources.R.string.pa_cloud_info_title);
        String connectedText = mContext.getString(hmi.common.resources
                .R.string.pa_title_info_connected);
        String infoPageTitle = "";
        int vehicleModel = PersonalAccountServiceInterfaceManager.getInstance().getVehicleModel();
        if (vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            infoPageTitle = String.format(content, connectedText);
        } else {
            infoPageTitle = String.format(content, UiConstants.BRAND_NAME_FCA);

        }
        mHeading.setText(infoPageTitle);
    }

    /**
     * Method to check whether scrollbar enabled for the current screen variant.
     * @return Is scroll enabled fragment boolean
     */
    private boolean isCustomScrollBarEnabled() {
        boolean isScrollEnabled;
        int screenSize = mScreenResolution.getScreenSize();
        switch (screenSize) {
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                isScrollEnabled = true;
                break;
            default:
                isScrollEnabled = false;
                break;
        }
        return isScrollEnabled;
    }

    /**
     * @brief Method to fill adapter
     */
    private void initCloudAdapter() {
        mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_ADAPTER_INIT);
        CloudInfoMenuManager infoMenuManager = new CloudInfoMenuManager(mContext);
        List<CloudInfoModel> list = infoMenuManager.getInfoList();
        mCloudInfoAdapter = new PersonalAccountCloudInfoAdapter(mContext, list);
        mCloudInfoRecyclerview.setAdapter(mCloudInfoAdapter);
        mCloudInfoAdapter.notifyDataSetChanged();
    }

    /**
     * @brief Method to initialise scroll bar position
     */
    private void initialiseScrollBar() {
        mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_INITIALISE_SCROLL_BAR);
        // Vertical ScrollBar initialization.
        mCloudInfoRecyclerview.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (mIsCustomScrollbar) {
                    int initialPosition = 0;
                    int max = mCloudInfoRecyclerview.computeVerticalScrollRange()
                            - mCloudInfoRecyclerview.computeVerticalScrollExtent();
                    if (mDisplacement > 0) {
                        mScroll.initialize(max, mDisplacement, mCloudInfoRecyclerview);
                    } else {
                        mScroll.initialize(max, initialPosition, mCloudInfoRecyclerview);
                        mDisplacement = initialPosition;
                    }
                    mCloudInfoRecyclerview.getViewTreeObserver()
                            .removeOnGlobalLayoutListener(this);
                    mCloudInfoRecyclerview.setVerticalScrollBarEnabled(false);
                    mCloudInfoRecyclerview.setFastScrollEnabled(false);
                } else {
                    mListPageScrollerFragment.initialize(mCloudInfoRecyclerview.getHeight());
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                    mCloudInfoRecyclerview.setFastScrollEnabled(true);
                }
            }
        });
    }

    /**
     * @brief Overridden function called on scroll completed
     */
    @Override
    public void onScrollDone(int position) {
        if (mIsCustomScrollbar) {
            int lastItemPosition = mGridLayoutManager.findLastVisibleItemPosition();
            int fistItemPosition = mGridLayoutManager.findFirstVisibleItemPosition();
            int itemsCount = mCloudInfoRecyclerview.getAdapter().getItemCount() - 1;
            if (lastItemPosition - fistItemPosition == itemsCount) {
                mCloudInfoRecyclerview.smoothScrollToPosition(position);
            } else {
                mCloudInfoRecyclerview.scrollToPosition(position);
            }
            new Handler(Looper.getMainLooper()).postDelayed((Runnable) () -> {
                mScroll.onScrollComplete(mCloudInfoRecyclerview);
                mScroll.updateUpDownVisibility(mGridLayoutManager,
                        mCloudInfoAdapter.getItemCount());
            }, 50);
        } else {
            mCloudInfoRecyclerview.stopScroll();
            mCloudInfoRecyclerview.scrollBy(0, position);
        }
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        showMenuAndStatusBar();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method when view clicked.
     * @param view : Clicked view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_DIALOG_FRGMNT_VIEWID, viewId);
        if (viewId == R.id.image_close_btn_layout) {
            dismiss();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_DIALOG_FRGMNT_INVALID);
        }
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_CLOUD_INFO_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CLOUD_INFO_DIALOG_FRGMNT_ONATTACH_CONTEXT_IS_NOT_AN_INSTANCE_OF_PATHEME);
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_CLOUD_INFO_FRAGMENT);
        }
        super.onDestroyView();
    }


    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (getActivity() != null && mHeading != null) {
            setTitleText(getActivity().getApplicationContext());
        }
        if (mCloudInfoAdapter != null) {
            mCloudInfoAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CLOUD_INFO_DIALOG_FRGMNT_ONROOT_UPDATE_NULL_ADAPTER);
        }
    }

    /**
     * @breif Method for add space between grid layout
     */
    public class SpacesItemDecoration extends RecyclerView.ItemDecoration {

        /**
         * Variable to hold margin
         */
        private int mSpace;

        /**
         * Variable to hold span
         */
        private int mSpanCount = 2;

        public SpacesItemDecoration(int space) {
            this.mSpace = space;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            mLogUtility.info(LogUtilityConstants.PA_CLOUD_INFO_DIALOG_FRGMNT_SPACES_ITEM_DECORATION_POSITION, position);
            if (position % mSpanCount == 1) {
                outRect.left = mSpace;
            }
        }
    }
}
