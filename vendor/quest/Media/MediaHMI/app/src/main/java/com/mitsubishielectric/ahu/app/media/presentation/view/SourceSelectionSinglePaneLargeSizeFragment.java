/**
 * @file        SourceSelectionSinglePaneLargeSizeFragment.java
 * @brief       This file contains the implementation of source selection fragment for 8.4"
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Kunjumon
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SourceSelectionPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.SourceAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @brief Implementation for SourceSelectionSinglePaneSmallSizeFragment class.
 *        SourceSinglePaneSmallSizeFragment class contains the implementations for switching media source and it
 *        also extends MediaBaseFragment class.
 */
public class SourceSelectionSinglePaneLargeSizeFragment extends SourceSelectionFragment implements
        View.OnLongClickListener, View.OnDragListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IBasePager,
        IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * integer to hold the null drawable value
     */
    private static final int NO_DRAWABLE = 0;
    /**
     * String to store the trace tag string.
     */
    private static final String TAG_FAV_BAR = "FAV_BAR_VISIBILITY";
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Variable to store current application context.
     */
    private Context mContext;
    /**
     * Interface for Media Source Selection presenter.
     */
    private ISourceSelectionPresenter mSourceSelectionPresenter;
    /**
     * The order of the source items currently in View.
     */
    private List<Integer> mCurrentSourceOrder;
    /**
     * Layout that contains the source items.
     */
    private FastScrollRecyclerView mSourceRecyclerView;
    /**
     * The total count of source items recieved from service.
     */
    private int mSourceCount;
    /**
     * The position of the source item that is dragged.
     */
    private int mDraggedViewPosition = MediaConstants.ITEM_INVALID;
    /**
     * List of Source items that can be rearranged in view as per need.
     */
    private List<Integer> mCurrentFavOrder;
    /**
     * RelativeLayout for for linear source object.
     */
    private RelativeLayout mLinearLayoutSourceSelection;
    /**
     * LinearLayout for for linear source object.
     */
    private LinearLayout mFavBarLayoutParent;
    /**
     * Layout for favorite item one.
     */
    private LinearLayout mFavBarLayout1;
    /**
     * Layout for favorite item two.
     */
    private LinearLayout mFavBarLayout2;
    /**
     * Layout for favorite item three.
     */
    private LinearLayout mFavBarLayout3;
    /**
     * Layout for favorite item three.
     */
    private LinearLayout mFavBarLayout4;
    /**
     * ImageView for favorite source one.
     */
    private ImageView mImgFav1;
    /**
     * ImageView for favorite source two.
     */
    private ImageView mImgFav2;
    /**
     * ImageView for favorite source three.
     */
    private ImageView mImgFav3;
    /**
     * ImageView for favorite source four.
     */
    private ImageView mImgFav4;
    /**
     * TextView for drag and drop info.
     */
    private TextView mDragInfoText;
    /**
     * Holds value whether or not favorite needs to be removed.
     */
    private boolean mShouldRemoveFavorite = true;

    /**
     * Holds value auth state
     */
    private boolean mAuthState = false;

    /**
     * Layout for collapsed favorites view.
     */
    private LinearLayout mFavLayoutCollapsed;
    /**
     * Layout for holding indication of expanded favorites view.
     */
    private LinearLayout mFavBtnExpanded;
    /**
     * Holds the view for shadow of favorite items.
     */
    private ImageView mFavoriteShadow;
    /**
     * Layout for scroll bar.
     */
    private LinearLayout mLinearLayoutScrollBar;
    /**
     * To indicate source switch request send to service
     */
    private boolean mIsSourceSwitchRequested = false;
    /**
     * Indicates whether drag completed or not.
     */
    private boolean mIsDragCompleted = true;
    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;
    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;
    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;
    /**
     * To indicate whether drag and drop should be enabled or not.
     */
    private boolean mIsDdStateRestricted;
    /**
     * Variable to cancel drag event handler.
     */
    private Handler mDragCancelHandler = new Handler();
    /**
     * Variable to store the dragged view id.
     */
    private View mDraggedView;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * To store image view of favorites
     */
    private ImageView[] mFavImgArray;

    /**
     * To store layouts of favorite items in 8.4 and 10.1.
     */
    private LinearLayout[] mFavArray;

    /**
     * Variable to action to be performed to remove drag action.
     */
    private Runnable mDragCancelAction = new Runnable() {
        @Override
        public void run() {
            if (mDraggedView != null) {
                mDraggedView.setVisibility(View.VISIBLE);
                if (mDraggedView instanceof LinearLayout) {
                    ImageView draggedImgView = (ImageView) ((LinearLayout) mDraggedView)
                            .getChildAt(MediaConstants.CONST_ZERO);
                    draggedImgView.setVisibility(View.VISIBLE);
                }
                ((MediaMainActivity) mContext).showDragBackground(MediaConstants.CONST_FALSE);
            }
        }
    };

    /**
     * Variable to action to be performed to exit drag action.
     */
    private Runnable mDragExitAction = new Runnable() {
        @Override
        public void run() {
            if (mDraggedView != null) {
                mDraggedView.setVisibility(View.INVISIBLE);
                if (mDraggedView instanceof LinearLayout) {
                    ImageView draggedImgView = (ImageView) ((LinearLayout) mDraggedView)
                            .getChildAt(MediaConstants.CONST_ZERO);
                    draggedImgView.setVisibility(View.INVISIBLE);
                }
                mDraggedView.cancelDragAndDrop();
                ((MediaMainActivity) mContext).showDragBackground(MediaConstants.CONST_FALSE);
            }
        }
    };

    /**
     * Favorite bar click listener to switch the selected source
     */
    private View.OnClickListener mFavoriteOnClickHandler = (View view) -> {
        TraceLog.entryLog();
        if (isAdded()) {
            view.setSoundEffectsEnabled(false);
            int selectedButtonId = view.getId();
            TraceLog.log(Log.INFO, TAG, "selectedButtonId " + selectedButtonId);
            int selectedSource = Constants.SourceType.NONE;
            int connectionStatus = getSourcePresenter().getConnectionStatus(selectedSource);
            if (selectedButtonId == R.id.linear_layout_favbar_one) {
                selectedSource = mCurrentFavOrder.get(MediaConstants.FavoriteBarIndex.ZERO);
            } else if (selectedButtonId == R.id.linear_layout_favbar_two) {
                selectedSource = mCurrentFavOrder.get(MediaConstants.FavoriteBarIndex.ONE);
            } else if (selectedButtonId == R.id.linear_layout_favbar_three) {
                selectedSource = mCurrentFavOrder.get(MediaConstants.FavoriteBarIndex.TWO);
            } else if (selectedButtonId == R.id.linear_layout_favbar_four) {
                selectedSource = mCurrentFavOrder.get(MediaConstants.FavoriteBarIndex.THREE);
            } else {
                TraceLog.log(Log.WARN, TAG, "mFavoriteOnClickHandler Click not handled");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_NOT_HANDLED);
            }
            if (selectedSource != Constants.SourceType.NONE
                    && (mEmergencyCallStatus != Constants.EPhoneCallStatus.STARTED
                    || (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED
                    && selectedSource != Constants.SourceType.BTA))) {
                Drawable drawable = MediaUtils.getImageResource(mContext, hmi.common.resources
                        .R.drawable.common_image_selector);
                view.setForeground(drawable);
                view.setSoundEffectsEnabled(shouldEnableSoundEffects(selectedSource, connectionStatus));
            } else {
                view.setForeground(null);
                view.setClickable(false);
            }
            TraceLog.log(Log.INFO, TAG, "mFavoriteOnClickHandler selectedSource : " + selectedSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SELECTED_SRC, selectedSource);
            handleSourceSwitch(selectedSource);
        } else {
            TraceLog.log(Log.INFO, TAG, "mFavoriteOnClickHandler Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_CLICK);
        }
        TraceLog.exitLog();
    };

    /**
     * Variable to store source adapter
     */
    private SourceAdapter mSourceAdapter;

    /**
     * Variable to store dag n drop shadow builder object
     */
    private View.DragShadowBuilder mShadowBuilder;

    /**
     * Variable to store source selection pause state
     */
    private boolean mIsSourceSelectionOnPause = false;

    /**
     * Layout manager for source list recycler view.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Variable to store object of Intent.
     */
    private Intent mIntent;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;
    /**
     * Variable to store the OnScrollListener.
     */
    private RecyclerView.OnScrollListener mOnScrollListener;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * @brief Constructor for SourceSelection fragment.
     */
    public SourceSelectionSinglePaneLargeSizeFragment() {
        mSourceSelectionPresenter = new SourceSelectionPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSourceSelectionPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           :           object of LayoutInflater.
     * @param container          :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return view : curent view instance.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_source_selection_single_pane_large_size_contaner, container,
                false);

        mSourceRecyclerView = view.findViewById(R.id.grid_layout_src_content_grid);
        mFavBarLayoutParent = view.findViewById(R.id.container_favorite_bar_expanded);
        mFavBarLayout1 = view.findViewById(R.id.linear_layout_favbar_one);
        mFavBarLayout2 = view.findViewById(R.id.linear_layout_favbar_two);
        mFavBarLayout3 = view.findViewById(R.id.linear_layout_favbar_three);
        mFavBarLayout4 = view.findViewById(R.id.linear_layout_favbar_four);
        mLinearLayoutSourceSelection = view.findViewById(R.id.linear_layout_source_selection);
        mImgFav1 = view.findViewById(R.id.img_fav_1);
        mImgFav2 = view.findViewById(R.id.img_fav_2);
        mImgFav3 = view.findViewById(R.id.img_fav_3);
        mImgFav4 = view.findViewById(R.id.img_fav_4);
        mFavLayoutCollapsed = view.findViewById(R.id.linear_layout_container_fav_bar_collapsed);
        mFavBtnExpanded = view.findViewById(R.id.linear_layout_container_fav_btn_expanded);
        mLinearLayoutScrollBar = view.findViewById(R.id.linear_layout_scroll_view_container);
        mFavoriteShadow = view.findViewById(R.id.img_favorite_shadow);
        mContext = view.getContext();
        TextView textShow = view.findViewById(R.id.text_show);
        textShow.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_fav_bar_show_text));
        TextView textHide = view.findViewById(R.id.text_hide);
        textHide.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_fav_bar_hide_text));
        TextView textDragTitle = view.findViewById(R.id.text_drag_title);
        textDragTitle.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_fav_info_text));
        textDragTitle.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_fg_text_color_1));
        mDragInfoText = view.findViewById(R.id.text_drag_info);
        mDragInfoText.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_source_large_pane_fav_drag_info_text));

        mFavBtnExpanded.setOnClickListener(this::onFavoriteShowHide);
        mFavLayoutCollapsed.setOnClickListener(this::onFavoriteShowHide);
        mFavBarLayout1.setOnDragListener(this);
        mFavBarLayout2.setOnDragListener(this);
        mFavBarLayout3.setOnDragListener(this);
        mFavBarLayout4.setOnDragListener(this);
        mFavBarLayoutParent.setOnDragListener(this);
        mFavBarLayout1.setOnLongClickListener(this);
        mFavBarLayout2.setOnLongClickListener(this);
        mFavBarLayout3.setOnLongClickListener(this);
        mFavBarLayout4.setOnLongClickListener(this);
        mFavBarLayout1.setOnClickListener(mFavoriteOnClickHandler);
        mFavBarLayout2.setOnClickListener(mFavoriteOnClickHandler);
        mFavBarLayout3.setOnClickListener(mFavoriteOnClickHandler);
        mFavBarLayout4.setOnClickListener(mFavoriteOnClickHandler);
        mFavBtnExpanded.setSelected(MediaConstants.CONST_TRUE);
        mFavLayoutCollapsed.setSelected(MediaConstants.CONST_FALSE);
        mFavImgArray = new ImageView[]{
            mImgFav1,
            mImgFav2,
            mImgFav3,
            mImgFav4,
        };
        mFavArray = new LinearLayout[]{
            mFavBarLayout1,
            mFavBarLayout2,
            mFavBarLayout3,
            mFavBarLayout4,
        };

        mSourceRecyclerView.setOnDragListener(this);
        //Update the source selection view
        updateView();

        //Common control Scroll bar implementation
        mScroll = new ScrollBarFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                .commitAllowingStateLoss();
        mScroll.addScrollFragmentInteractionListener(this);

        mSourceRecyclerView.setFastScrollEnabled(false);
        mOnScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (isAdded() && mScroll != null && mScroll.isAdded()) {
                    mDisplacement = mScroll.onScrollComplete(mSourceRecyclerView);
                    mScroll.updateUpDownVisibility(mGridLayoutManager,
                            mSourceAdapter.getItemCount());
                }
            }

        };
        mSourceRecyclerView.addOnScrollListener(mOnScrollListener);

        // Vertical ScrollBar initialization.
        mOnGlobalLayoutListener = () -> {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_GLBL_LAYOUT_LSNR);
            int initialPosition = mSourceRecyclerView.computeVerticalScrollOffset();
            if (mDisplacement > 0) {
                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, mDisplacement,
                        mSourceRecyclerView);
            } else {
                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, initialPosition,
                        mSourceRecyclerView);
                mDisplacement = initialPosition;
            }
            unRegisterGlobalLayoutListener();
        };
        registerGlobalLayoutListener();
        mSourceRecyclerView.setVerticalScrollBarEnabled(false);
        mSourceRecyclerView.setPopupBgColor(getColor(hmi.common.resources.R.color.color_selected));
        mSourceRecyclerView.setPopupTextColor(getColor(hmi.common.resources.R.color.color_base));
        mSourceRecyclerView.setThumbColor(getColor(hmi.common.resources.R.color.color_base));
        mSourceRecyclerView.setThumbInactiveColor(getColor(hmi.common.resources.R.color.color_base));
        mSourceRecyclerView.setTrackColor(getColor(hmi.common.resources.R.color.color_divider));

        BounceViewHelper.addRecyclerView(mSourceRecyclerView);

        mSourceRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                TraceLog.entryLog();
                if (mScroll != null) {
                    mScroll.updateUpDownVisibility(mGridLayoutManager,
                            mSourceAdapter.getItemCount());
                }
                TraceLog.exitLog();
            }
        });

        mJudgementType = mSourceSelectionPresenter.getJudgementType();
        //get judgement status from DDControl according to judgement type.
        int state = mSourceSelectionPresenter.getJudgementState(mJudgementType);
        TraceLog.log(Log.INFO, TAG, "getJudgementState : " + state);
        mIsDdStateRestricted = (state == Constants.JudgmentState.RESTRICTED);
        showHideFavoriteBarConfiguration(mSourceSelectionPresenter.getFavoriteBarVisibility());
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mIsSourceSelectionOnPause = false;
        registerGlobalLayoutListener();
        if (getActivity() != null && getActivity().getIntent() != null) {
            mIntent = getActivity().getIntent();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source selection presenter.
     * @return ISourceSelectionPresenter : object.
     */
    @Override
    public ISourceSelectionPresenter getSourcePresenter() {
        return mSourceSelectionPresenter;
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param scrollValue : Indicates the amount of scroll to be done.
     */
    @Override
    public void onScrollDone(int scrollValue) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mGridLayoutManager.findLastVisibleItemPosition()
                    - mGridLayoutManager.findFirstVisibleItemPosition()
                    == mSourceRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                mSourceRecyclerView.smoothScrollToPosition(scrollValue);
            } else {
                mSourceRecyclerView.scrollToPosition(scrollValue);
            }
            TraceLog.log(Log.INFO, TAG, "onScrollDone : scrollValue=" + scrollValue);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_SCROLL_DONE_SCROLL_VALUE, scrollValue);
        } else {
            TraceLog.log(Log.INFO, TAG, "onScrollDone Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_SCROLL_DONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mSourceRecyclerView != null) {
            mSourceRecyclerView.setAdapter(null);
            if (mOnScrollListener != null) {
                mSourceRecyclerView.removeOnScrollListener(mOnScrollListener);
            }
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief To change selected source as active source
     * @param sourceType : Selected source either from source grid or fav bar
     */
    @Override
    public void handleSourceSwitch(int sourceType) {
        SourceStateInfo sourceState = mSourceSelectionPresenter.getCurrentSourceState();
        if (sourceType != Constants.SourceType.NONE && sourceState != null) {
            //Request source change only if selected source is not current source.
            //Otherwise only switch the tab to playing
            int currentSource = sourceState.getSourceType();
            int projectionType = mSourceSelectionPresenter.getProjectionType(sourceType);
            TraceLog.log(Log.INFO, TAG, "projection Type : " + projectionType);
            if (mSourceSelectionPresenter.isProjectionSupportedSource(sourceType)
                    && projectionType != Constants.ProjectionType.NONE) {
                TraceLog.log(Log.INFO, TAG, "Invoke showProjection");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SHOW_PROJECTION,
                        sourceType);
                performProjectionSourceActions(sourceType, currentSource);
            } else {
                updatePlayingTab(true);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                TraceLog.log(Log.INFO, TAG, "selectedSource : " + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_CRNT_AND_SELECTED_SRC,
                        new Integer[]{currentSource, sourceType});
                if (sourceType == Constants.SourceType.BTA && mEmergencyCallStatus
                        == Constants.EPhoneCallStatus.STARTED) {
                    mSourceSelectionPresenter.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
                } else if (sourceType != currentSource) {
                    mSourceSelectionPresenter.switchSource(sourceType);
                    mIsSourceSwitchRequested = true;
                } else {
                    performActiveSourceActions(sourceType);
                }
                //To play tone,if the device is unconnected.
                playConfirmationTone(sourceType);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SourceSelectionSinglePaneSmallSizeFragment onClick sourceState");
        }
    }

    /**
     * @brief Method to perform already selected source actions.
     * @param sourceType : source type.
     */
    @Override
    public void performActiveSourceActions(int sourceType) {
        TraceLog.log(Log.INFO, TAG, "Selected source and current source same");
        mLogUtility.info(MediaHmiLogIds
                .MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SAME_CRNT_AND_SELECTED_SRC);

        if (!mSourceAdapter.isSelected(sourceType)) {
            if (mSourceSelectionPresenter.isLastProjectionSource(sourceType)
                    && !mSourceSelectionPresenter.isLastProjectionSourceActive()) {
                mSourceSelectionPresenter.switchSource(sourceType);
            }
            mSourceAdapter.setSelectedSource(sourceType);
        }
        MediaLiveModelImpl.getInstance().handleProjectionSourcePopup(sourceType);
        checkAndSwitchTab(sourceType);
        if (sourceType == Constants.SourceType.BTA) {
            int btConnStatus = mSourceSelectionPresenter.getConnectionStatus(
                    Constants.SourceType.BTA);
            int currentActivity = mSourceSelectionPresenter.getTopActivity();
            TraceLog.log(Log.INFO, TAG, "bt1ConnStatus" + btConnStatus + "currentActivity"
                    + currentActivity + "mIsSourceSelectionOnPause" + mIsSourceSelectionOnPause);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_ACN_STATE,
                    mIsSourceSelectionOnPause);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_BT_CONN_STATUS,
                    new Integer[] {btConnStatus, currentActivity});
            if (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                mSourceSelectionPresenter.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
            } else if (!mIsSourceSelectionOnPause && currentActivity == Constants.ScreenName.MEDIA
                    && btConnStatus == Constants.ConnectionStatus.DISCONNECTED
                    && getSourcePresenter().isBtPairedDeviceAvailable()) {
                MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
            } else if (!mIsDdStateRestricted) {
                handleBtConnection(btConnStatus, currentActivity);
            } else {
                int state = mSourceSelectionPresenter.getJudgementState(mJudgementType);
                if (state != Constants.JudgmentState.RESTRICTED) {
                    TraceLog.log(Log.ERROR, TAG,
                            "Error!! State not recognised");
                    mLogUtility.warn(MediaHmiLogIds
                            .MEDIA_HMI_SRC_SELECTN_FRGMNT_STATE_ON_CLICK_NOT_RECOGNIZED);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Source is not BT");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SRC_NOT_BT);
        }
    }

    /**
     * @brief Setting click listener for Favorite bar widgets.
     * @param view : object of View.
     */
    private void onFavoriteShowHide(View view) {
        TraceLog.entryLog();
        if (isAdded()) {
            int viewId = view.getId();
            if (viewId == R.id.linear_layout_container_fav_btn_expanded && !mFavBtnExpanded.isSelected()) {
                showHideFavoriteBarConfiguration(true);

            } else if (viewId == R.id.linear_layout_container_fav_bar_collapsed
                    && !mFavLayoutCollapsed.isSelected()) {
                showHideFavoriteBarConfiguration(false);

            } else {
                TraceLog.log(Log.WARN, TAG, "onFavoriteShowHide Click not handled");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_FAV_SHOW_HIDE_CLICK_NOT_HANDLED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onFavoriteShowHide Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_FAV_SHOW_HIDE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles long click of the source container items and the favorite bar items.
     * @param view : view in which long click was carried out.
     * @return boolean : status of on long click.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        boolean canDragItem = true;
        // If vehicle is in motion the mIsDdStateRestricted boolean would be false,
        // and user should be prevented from drag and drop gesture
        if (mIsDdStateRestricted) {
            int state = mSourceSelectionPresenter.getJudgementState(mJudgementType);
            if (state == Constants.JudgmentState.RESTRICTED) {
                mSourceSelectionPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
                showDdPopup(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
            } else {
                TraceLog.log(Log.WARN, TAG, "Error : restrictionState" + state);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_LONG_CLICK_DD_NOT_RESTRICTED);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
            }
        } else {
            // Handles the long click on favorite item or source bar item so that it will be
            // made available for drag and drop.
            ClipData data = ClipData.newPlainText("", "");
            // Creates a shadow image so as to get a visual effect of drag.
            // If we do not use this, drag-end event will be called multiple times for each
            // drag listener attached. As a result multiple DB calls will take place.
            mIsDragCompleted = false;
            if (confirmItemAsFavorite(view.getId())) {
                // While dragging a favorite item we have 2 cases. It can be dropped outside
                // to remove it or it can be dropped to rearrange .
                if (mCurrentFavOrder.get(getFavBtnIndex(view.getId()))
                        == Constants.SourceType.NONE) {
                    // If no favorite is available, no need to perform drag and drop on that
                    // item.
                    canDragItem = false;
                } else {
                    // Save the flag that we dragged a favorite item since dropping outside, we
                    // will not receive any drop event, in that case we need to remove the
                    // favorite item using this flag.
                    mShouldRemoveFavorite = true;
                    // Creates the shadow image corresponding to the Favorite item.
                    int draggedSource = mCurrentFavOrder.get(getFavBtnIndex(view.getId()));
                    int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(draggedSource);
                    int projection = mSourceSelectionPresenter.getProjectionType(draggedSource);
                    int connectionStatus = mSourceSelectionPresenter.getConnectionStatus(draggedSource);
                    boolean isAlexaLinked = mSourceSelectionPresenter.isAlexaLinked();
                    int connectedStatusValue = MediaUtils.getConnectedStatusValue(draggedSource, deviceType,
                            connectionStatus, projection, isAlexaLinked);
                    MediaUtils.setFavSourceImageIcon(draggedSource,
                            connectedStatusValue, deviceType,
                            mSourceSelectionPresenter.getCurrentSourceState().getSourceType(), getActivity(),
                            mEmergencyCallStatus, mFavoriteShadow);
                    if (draggedSource == mSourceSelectionPresenter.getCurrentSourceState().getSourceType()) {
                        mFavoriteShadow.setSelected(true);
                    } else {
                        mFavoriteShadow.setSelected(false);
                    }
                }
                mShadowBuilder = new View.DragShadowBuilder(mFavoriteShadow);
            } else {
                mShouldRemoveFavorite = false;
                // Creates the shadow image corresponding to the view, so that it can be dragged.
                mShadowBuilder = new View.DragShadowBuilder(view);
            }

            if (canDragItem) {
                int dragFlag = 0;
                if (mShadowBuilder.getView() != mFavoriteShadow) {
                    dragFlag = View.DRAG_FLAG_OPAQUE;
                    ((MediaMainActivity) mContext).showDragBackground(MediaConstants.CONST_TRUE);
                }
                view.startDragAndDrop(data, mShadowBuilder, view, dragFlag);
                int viewId = view.getId();
                // Checks whether a source item is dragged.
                if (mCurrentSourceOrder.contains(viewId)) {
                    // This is used in case of dropping in between 2 source items.
                    // We need to rearrange the rest of the source items.
                    mDraggedViewPosition = mCurrentSourceOrder.indexOf(viewId);
                }
                TraceLog.log(Log.INFO, TAG, "DraggedViewPosition:" + mDraggedViewPosition);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_LONG_CLICK_DRAGGED_VIEW_POSITION,
                        mDraggedViewPosition);
                mDraggedView = view;
                mDragCancelHandler.removeCallbacks(mDragCancelAction);
                mDragCancelHandler.postDelayed(mDragCancelAction,
                        MediaConstants.MEDIA_DRAG_N_DROP_CANCEL_DELAY);
            }
        }
        TraceLog.exitLog();
        return canDragItem;
    }

    /**
     * @brief to show Driver distraction popup
     * @param message     : message for popup
     */
    private void showDdPopup(String message) {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupMessage(message);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(
                mContext, hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "onPopupTimeout POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "onButtonSelected POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_BUTTON_SELECTED,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.DRIVER_DISTRACTION) {
                    MediaPopupManager.getInstance().hidePopup(
                            MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_OK_BUTTON_PRESSED);
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Drag event handler
     * @param draggedItem : view in which drag was carried out.
     * @param event       : drag event.
     * @return boolean : status of drag operation.
     */
    @Override
    public boolean onDrag(View draggedItem, DragEvent event) {
        TraceLog.entryLog();
        mDragCancelHandler.removeCallbacks(mDragCancelAction);
        boolean dragStatus = true;
        int action = event.getAction();
        switch (action) {
            case DragEvent.ACTION_DROP:
                dragStatus = handleViewDropEvent(draggedItem, event);
                break;
            case DragEvent.ACTION_DRAG_ENDED:
                if (!mIsDragCompleted) {
                    handleViewDragEndEvent(event);
                }
                break;
            case DragEvent.ACTION_DRAG_STARTED:
            case DragEvent.ACTION_DRAG_ENTERED:
            case DragEvent.ACTION_DRAG_EXITED:
                updateDropShadow(draggedItem);
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return dragStatus;
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType    : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */

    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged judgementType : "
                + judgementType);
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged state : " + restrictionState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_NOTIFY_DB_STATE_CHANGED,
                new Integer[]{judgementType, restrictionState});
        if (judgementType == mJudgementType) {
            mIsDdStateRestricted = (restrictionState == Constants.JudgmentState.RESTRICTED);
            if (restrictionState == Constants.JudgmentState.NOT_RESTRICTED) {
                TraceLog.log(Log.INFO, TAG, "RestrictionState : " + restrictionState);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_DD_NOTIFY_NOT_RESTRICTED);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
            } else {
                hideBtPopup();
                cancelDragAndDrop();
                if (!mIsDragCompleted) {
                    showDdPopup(MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Judgement type is other than 1 and 4");
        }
        showHideDragInfoText(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify screen off status.
     * @param isScreenOn : isScreenOn
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off " + isScreenOn);
        if (!isScreenOn) {
            mDragCancelHandler.removeCallbacks(mDragCancelAction);
            mDragCancelHandler.postDelayed(mDragExitAction,
                    MediaConstants.MEDIA_DRAG_N_DROP_CANCEL_DELAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "screen on");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide BTA popup while vehicle is in motion.
     */
    private void hideBtPopup() {
        TraceLog.entryLog();
        boolean isVisiblePopup = MediaPopupManager.getInstance()
                .isPopupVisible(MediaConstants.MediaPopupId.BTA_CONNECTION);
        TraceLog.log(Log.INFO, TAG, "BT Popup Visible " + isVisiblePopup);
        if (isVisiblePopup) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
        } else {
            TraceLog.log(Log.INFO, TAG, "BTA Popup not visible");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Personal Account data updated
     * @param updateStatus : update status of personal account
     */
    @Override
    public void onNotifyPersonalAccountUpdated(int updateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated "
                + "SourceSelectionSinglePaneLargeSizeFragment: " + updateStatus);
        if (updateStatus != Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED) {
            updateView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the visibility of drag drop info text depending on the vehicle movement
     */
    private void showHideDragInfoText(boolean isDragInfoVisibility) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "is vehicle moving : " + mIsDdStateRestricted);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_HIDE_DRAG_INFO_TEXT_IS_VEHICLE_MOVING,
                mIsDdStateRestricted);
        if (mIsDdStateRestricted) {
            mDragInfoText.setVisibility(View.INVISIBLE);
        } else {
            if (isDragInfoVisibility && mFavBtnExpanded.isSelected()) {
                mDragInfoText.setVisibility(View.VISIBLE);
            } else {
                mDragInfoText.setVisibility(View.INVISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            mSourceSelectionPresenter.requestRadioMuteState();
            if (sourceStateInfo != null) {
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    handleSourceChange(sourceStateInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Active source is not Radio");
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_NOT_RADIO);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onWaveBandChanged Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source state change.
     * @param sourceStateInfo : source state information.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo prevSourceInfo = mSourceSelectionPresenter.getPreviousSourceInfo();
            if (prevSourceInfo != null && sourceStateInfo != null) {
                if (prevSourceInfo.getSourceType() != sourceStateInfo.getSourceType()) {
                    //Callback for sxm source switch is also same as Media.
                    if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                            || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                        handleSourceChange(sourceStateInfo);
                    } else {
                        TraceLog.log(Log.ERROR, TAG, "Active source is not media");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_IS_NOT_MEDIA);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange prevSourceInfo is null ");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify device connect.
     * @param deviceConnectionInfo : device connection information.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        int connectedSource = deviceConnectionInfo.getSourceType();
        int connectionStatus = deviceConnectionInfo.getConnectionStatus();
        SourceStateInfo sourceState = mSourceSelectionPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                    && connectedSource == currentSource) {
                TraceLog.log(TAG, " sourceState :" + sourceState.getSourceType()
                        + " deviceCon :" + deviceConnectionInfo);
                // for last mode Connecting each devices (media).
                switchTab(MediaConstants.TabIndex.PLAYING);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Source state is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SourceSelectionSinglePaneSmallSizeFragment onNotifyDeviceConnection sourceState");
        }
        if (isAdded()) {
            handleDeviceConnect(connectedSource, connectionStatus);
            loadFavoriteBar();
            showScrollButton();
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_NOTIFY_DEV_CONN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify auth state change.
     * @param authState : authState info.
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mAuthState = authState;
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange" + authState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_AUTH_STATE_CHANGE, authState);
        if (isAdded() && mSourceAdapter != null) {
            int sourceType = Constants.SourceType.ALEXA;
            int deviceType = Constants.DeviceType.NONE;
            mSourceAdapter.enableSource(sourceType, deviceType, authState);
        }
        loadFavoriteBar();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus-->" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        mEmergencyCallStatus = emergencyCallStatus;
        if (isAdded() && mSourceAdapter != null) {
            mSourceAdapter.updateEmergencyCallStatus(emergencyCallStatus);
        }
        handleBtFavoriteOnEmergencyCall(emergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify dab presence changed
     */
    @Override
    public void notifyDabPresenceChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged : ");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_FRGMNT_NFY_DAB_PRE_CHND);
        updateView();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notifyAlexaPresenceChange
     */
    @Override
    public void onNotifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyAlexaPresenceChange : " + alexaPresence);
        mLogUtility.info(MediaHmiLogIds
                .MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_NOTIFY_ALEXA_PRESENCE_CHANGED, alexaPresence);
        updateView();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.entryLog();
        SourceStateInfo stateInfo = mSourceSelectionPresenter.getCurrentSourceState();
        int sourceType = stateInfo.getSourceType();
        if (mSourceSelectionPresenter.isProjection(sourceType) && activeStatus) {
            mSourceAdapter.setSelectedSource(sourceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting the instance of ISourceSelectionPresenter.
     * @return ISourceSelectionPresenter : object of ISourceSelectionPresenter.
     */
    public ISourceSelectionPresenter getSourceSelectionPresenter() {
        return mSourceSelectionPresenter;
    }

    /**
     * @brief Method for cancel drag and drop.
     */
    public void cancelDragAndDrop() {
        TraceLog.entryLog();
        if (isAdded()) {
            mSourceRecyclerView.cancelDragAndDrop();
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_CANCEL_DRAG_DROP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset button for projection device.
     * @param source         : source
     * @param projectionType : projection type
     *
     */
    private void resetSourceItemForProjection(int source, int projectionType, int activeSource) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "Projection type: " + projectionType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_RESET_SRC_ITM_FOR_PROJ_TYPE, projectionType);
            int connectionStatus = mSourceSelectionPresenter.getConnectionStatus(source);
            mSourceAdapter.updateProjection(source, projectionType,
                    connectionStatus);
            mSourceAdapter.setSelectedSource(activeSource);
        } else {
            TraceLog.log(Log.ERROR, TAG, "Component not added");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_RESET_SRC_ITM_FOR_PROJ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update source selection view.
     */
    @Override
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            int[] sourceList = mSourceSelectionPresenter.getSourceOrder();
            int[] favSourceList = mSourceSelectionPresenter.getFavoriteBarContent();
            mEmergencyCallStatus = mSourceSelectionPresenter.getEmergencyCallStatus();
            mCurrentFavOrder = Arrays.stream(favSourceList).boxed().collect(Collectors.toList());
            mCurrentSourceOrder = Arrays.stream(sourceList).boxed().collect(Collectors.toList());
            TraceLog.log(TAG, "updateView: " + Arrays.toString(sourceList));
            mSourceCount = mCurrentSourceOrder.size();
            loadSourcePageContent(mCurrentSourceOrder);
            if (mCurrentFavOrder.size() == MediaConstants.FavoriteBarIndex.THREE) {
                TraceLog.log(Log.INFO, TAG, "mCurrentFavOrder doesn't have fourth Fav");
                mCurrentFavOrder.add(Constants.SourceType.NONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "mCurrentFavOrder has fourth Fav");
            }
            loadFavoriteBar();
            updateSourceAdapterFavorites();
        } else {
            TraceLog.log(Log.INFO, TAG, "updateView Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Contains the logic for rearrangement of favorite bar items.
     * @param container : The container in which the item was dropped.
     * @param view      : The item that was dropped.
     *
     */
    private void rearrangeFavoriteBar(LinearLayout container, View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANGE_FAV_BAR);
        int sourceId = view.getId();
        int projection;
        int connectionStatus;
        int connectedStatusValue;
        if (mCurrentSourceOrder.contains(sourceId) && !mCurrentFavOrder.contains(sourceId)) {
            // Dropped a source item to be added as favorite.
            TraceLog.log(Log.INFO, TAG, "Dropped a source item to be added as favorite.");
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_DROPPD_SRC_ITM_ADDED_AS_FAV);
            projection = mSourceSelectionPresenter.getProjectionType(sourceId);
            connectionStatus = mSourceSelectionPresenter.getConnectionStatus(sourceId);
            int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(sourceId);
            boolean isAlexaLinked = mSourceSelectionPresenter.isAlexaLinked();
            connectedStatusValue = MediaUtils.getConnectedStatusValue(sourceId, deviceType,
                    connectionStatus, projection, isAlexaLinked);
            getFavLayoutColor(container.getId(),
                    sourceId, mSourceSelectionPresenter.getCurrentSourceState().getSourceType());
            ImageView favBtn = (ImageView) container.getChildAt(MediaConstants.CONST_ZERO);
            MediaUtils.setFavSourceImageIcon(sourceId, connectedStatusValue,
                    deviceType,
                    mSourceSelectionPresenter.getCurrentSourceState().getSourceType(), mContext,
                    mEmergencyCallStatus, favBtn);
            if (mSourceSelectionPresenter.getCurrentSourceState().getSourceType()
                    == Constants.SourceType.SIRIUS_XM) {
                ((LinearLayout) favBtn.getParent()).setBackground(
                        MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.media_sxm_shortcut_icon_bt_bg));
            } else {
                ((LinearLayout) favBtn.getParent()).setBackground(
                        MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.media_source_shortcut_bt_bg));
            }
            int favIndex = getFavBtnIndex(container.getId());
            if (mCurrentFavOrder.size() > MediaConstants.FavoriteBarIndex.THREE) {
                mCurrentFavOrder.remove(favIndex);
            } else {
                TraceLog.log(Log.ERROR, TAG, "mCurrentFavOrder is out of bound");
            }
            mCurrentFavOrder.add(favIndex, sourceId);
            setSoundEffect(container, sourceId);
        } else if (confirmItemAsFavorite(sourceId)) {
            // Rearrange of Favorite items.
            TraceLog.log(Log.INFO, TAG, "Dropped a favorite items to be rearranged");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_DROPPED_FAV_ITM_REARRANGD);
            int droppedDestinationIndex = getFavBtnIndex(container.getId());
            int droppedItemIndex = getFavBtnIndex(view.getId());
            if (mCurrentFavOrder.get(droppedDestinationIndex) == Constants.SourceType.NONE) {
                ImageView draggedItem = (ImageView) ((LinearLayout) view).getChildAt(MediaConstants.CONST_ZERO);
                draggedItem.setImageDrawable(null);
                ((LinearLayout) draggedItem.getParent()).setBackground(
                        MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.media_source_shortcut_empty_bt_bg));
                ((LinearLayout) draggedItem.getParent()).setClickable(false);
                ((LinearLayout) draggedItem.getParent()).setSoundEffectsEnabled(false);
                int droppedFavSource = mCurrentFavOrder.get(droppedItemIndex);

                projection = mSourceSelectionPresenter.getProjectionType(droppedFavSource);
                connectionStatus = mSourceSelectionPresenter.getConnectionStatus(droppedFavSource);
                int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(droppedFavSource);
                boolean isAlexaLinked = mSourceSelectionPresenter.isAlexaLinked();
                connectedStatusValue = MediaUtils.getConnectedStatusValue(droppedFavSource, deviceType,
                        connectionStatus, projection, isAlexaLinked);
                ImageView droppedItem = (ImageView) container.getChildAt(MediaConstants.CONST_ZERO);
                getFavLayoutColor(container.getId(),
                        droppedFavSource, mSourceSelectionPresenter.getCurrentSourceState().getSourceType());
                MediaUtils.setFavSourceImageIcon(droppedFavSource, connectedStatusValue,
                        deviceType,
                        mSourceSelectionPresenter.getCurrentSourceState().getSourceType(), getActivity(),
                        mEmergencyCallStatus, droppedItem);
                if (mSourceSelectionPresenter.getCurrentSourceState().getSourceType()
                        == Constants.SourceType.SIRIUS_XM) {
                    ((LinearLayout) droppedItem.getParent()).setBackground(
                            MediaUtils.getImageResource(mContext,
                                    hmi.common.resources.R.drawable.media_sxm_shortcut_icon_bt_bg));
                } else {
                    ((LinearLayout) droppedItem.getParent()).setBackground(
                            MediaUtils.getImageResource(mContext,
                                    hmi.common.resources.R.drawable.media_source_shortcut_bt_bg));
                }
                mCurrentFavOrder.remove(droppedItemIndex);
                mCurrentFavOrder.add(droppedItemIndex, Constants.SourceType.NONE);
                mCurrentFavOrder.remove(droppedDestinationIndex);
                mCurrentFavOrder.add(droppedDestinationIndex, droppedFavSource);
                TraceLog.log(Log.INFO, TAG, "Added a favorite to empty favorite space");
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_ADDED_FAV_TO_EMPTY_FAV_SPACE);
            } else {
                // Swap favorite item.
                ImageView draggedItem = (ImageView) ((LinearLayout) view).getChildAt(MediaConstants.CONST_ZERO);
                LinearLayout draggedItemParentLayout = ((LinearLayout) draggedItem.getParent());
                draggedItemParentLayout.setClickable(true);
                draggedItemParentLayout.setSoundEffectsEnabled(true);
                int favSourceInDroppedPoint = mCurrentFavOrder.get(droppedDestinationIndex);
                projection = mSourceSelectionPresenter.getProjectionType(favSourceInDroppedPoint);
                connectionStatus = mSourceSelectionPresenter.getConnectionStatus(favSourceInDroppedPoint);
                int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(favSourceInDroppedPoint);
                boolean isAlexaLinked = mSourceSelectionPresenter.isAlexaLinked();
                connectedStatusValue = MediaUtils.getConnectedStatusValue(favSourceInDroppedPoint, deviceType,
                        connectionStatus, projection, isAlexaLinked);
                MediaUtils.setFavSourceImageIcon(favSourceInDroppedPoint, connectedStatusValue,
                        deviceType,
                        mSourceSelectionPresenter.getCurrentSourceState().getSourceType(), getActivity(),
                        mEmergencyCallStatus, draggedItem);
                getFavLayoutColor(draggedItemParentLayout.getId(), favSourceInDroppedPoint,
                        mSourceSelectionPresenter.getCurrentSourceState().getSourceType());
                setSoundEffect(draggedItemParentLayout, favSourceInDroppedPoint);
                int droppedFavSource = mCurrentFavOrder.get(droppedItemIndex);
                deviceType = mSourceSelectionPresenter.getConnectedDeviceType(droppedFavSource);
                projection = mSourceSelectionPresenter.getProjectionType(droppedFavSource);
                connectionStatus = mSourceSelectionPresenter.getConnectionStatus(droppedFavSource);
                connectedStatusValue = MediaUtils.getConnectedStatusValue(droppedFavSource, deviceType,
                        connectionStatus, projection, isAlexaLinked);
                getFavLayoutColor(container.getId(), droppedFavSource,
                        mSourceSelectionPresenter.getCurrentSourceState().getSourceType());
                ImageView droppedItem = (ImageView) container.getChildAt(MediaConstants.CONST_ZERO);
                MediaUtils.setFavSourceImageIcon(droppedFavSource, connectedStatusValue,
                        deviceType,
                        mSourceSelectionPresenter.getCurrentSourceState().getSourceType(), getActivity(),
                        mEmergencyCallStatus, droppedItem);
                LinearLayout droppedItemParentLayout = ((LinearLayout) droppedItem.getParent());
                setSoundEffect(droppedItemParentLayout, droppedFavSource);
                mCurrentFavOrder.remove(droppedItemIndex);
                mCurrentFavOrder.add(droppedItemIndex, favSourceInDroppedPoint);
                mCurrentFavOrder.remove(droppedDestinationIndex);
                mCurrentFavOrder.add(droppedDestinationIndex, droppedFavSource);
                TraceLog.log(Log.INFO, TAG, "Swapped a favorite item.");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_SWAPPED_FAV_ITM);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "FavoriteBar not rearranged");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Contains the logic for rearrangement of source bank items.
     * @param container : The container in which the item was dropped.
     * @param view      :The item that was dropped.
     */
    private void rearrangeSourceBank(LinearLayout container, View view) {
        TraceLog.entryLog();
        int destinationId = view.getId();
        View shadowBuilderView = mShadowBuilder.getView();
        if (shadowBuilderView != null && shadowBuilderView != mFavoriteShadow) {
            shadowBuilderView.getBackground().setAlpha(MediaConstants.DRAG_N_DROP_SHADOW_OPAQUE);
            ((MediaMainActivity) mContext).showDragBackground(MediaConstants.CONST_FALSE);
        }
        if (mCurrentSourceOrder.contains(destinationId)) {
            mShouldRemoveFavorite = false;
            int childToAlterIndex = mCurrentSourceOrder.indexOf(container.getId());
            int viewIndex = mCurrentSourceOrder.indexOf(view.getId());
            Collections.swap(mCurrentSourceOrder, childToAlterIndex, viewIndex);
            mSourceAdapter.swapListItem(container.getId(), view.getId(),
                    new ArrayList<>(mCurrentSourceOrder));
            TraceLog.log(Log.INFO, TAG, "CurrentSourceOrder :"
                    + mCurrentSourceOrder.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_CRNT_SRC_ORDER,
                    mCurrentSourceOrder.toString());
        } else if (confirmItemAsFavorite(destinationId)) {
            mShouldRemoveFavorite = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "SourceBank not rearranged");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the source update.
     * @param sourceStateInfo : source state information.
     */
    private void handleSourceChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        int activeSourceType = sourceStateInfo.getSourceType();
        TraceLog.log(Log.INFO, TAG, "activeSourceType  : " + activeSourceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_ACTIVE_SRC_TYPE,
                activeSourceType);
        updateSelectedSource(activeSourceType);
        loadFavoriteBar();
        if (mIsSourceSwitchRequested) {
            if (activeSourceType == Constants.SourceType.BTA) {
                int btConnStatus = mSourceSelectionPresenter.getConnectionStatus(
                        Constants.SourceType.BTA);
                int currentActivity = mSourceSelectionPresenter.getTopActivity();
                TraceLog.log(Log.INFO, TAG, "bt1ConnStatus" + btConnStatus + "currentActivity"
                        + currentActivity + "mIsSourceSelectionOnPause" + mIsSourceSelectionOnPause);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_STATE,
                        mIsSourceSelectionOnPause);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_BT_CONN_STATUS,
                        new Integer[] {btConnStatus, currentActivity});
                if (!mIsSourceSelectionOnPause && btConnStatus == Constants.ConnectionStatus.DISCONNECTED
                        && currentActivity == Constants.ScreenName.MEDIA
                        && getSourcePresenter().isBtPairedDeviceAvailable()) {
                    MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
                } else if (!mIsDdStateRestricted) {
                    handleBtConnection(btConnStatus, currentActivity);
                } else {
                    int state = mSourceSelectionPresenter.getJudgementState(mJudgementType);
                    if (state != Constants.JudgmentState.RESTRICTED) {
                        TraceLog.log(Log.ERROR, TAG, "Error!! State not recognised");
                        mLogUtility.warn(MediaHmiLogIds
                                .MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_STATE_NOT_RECOGNIZED);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleSourceChange Source is not BT");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_SRC_NOT_BT);
            }
            mIsSourceSwitchRequested = false;
        } else {
            TraceLog.log(Log.INFO, TAG, "source not selected from source list");
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_SRC_NOT_SELECTD_FROM_SRC_LIST);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the BT connection and disconnection trigger.
     * @param connectionStatus : Connection status.
     * @param currentActivity : currentActivity
     */
    private void handleBtConnection(int connectionStatus, int currentActivity) {
        TraceLog.entryLog();
        if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED && !mIsSourceSelectionOnPause
                && currentActivity == Constants.ScreenName.MEDIA) {
            setBtConnectionPopup(mContext);
        } else if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
        } else {
            TraceLog.log(Log.INFO, TAG, "No change");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_BT_CONN_NO_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the usb connection update.
     * @param sourceType    :    source type.
     * @param connectStatus : connection status.
     */
    private void handleDeviceConnect(int sourceType, int connectStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(TAG, "sourceType : " + sourceType);
            TraceLog.log(TAG, "connectStatus : " + connectStatus);
            int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_DEV_TYPE, sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_STATUS, connectStatus);
            mSourceAdapter.enableSource(sourceType, deviceType,
                    Constants.ConnectionStatus.CONNECTED == connectStatus);
            if (sourceType == Constants.SourceType.BTA && connectStatus == Constants
                    .ConnectionStatus.CONNECTED) {
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
            } else {
                TraceLog.log(Log.INFO, TAG, "handleDeviceConnect Source is not BT");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_SRC_NOT_BT);
            }
            if (mSourceSelectionPresenter.isProjectionSupportedSource(sourceType)) {
                int projectionType = mSourceSelectionPresenter.getProjectionType(sourceType);
                SourceStateInfo sourceStateInfo = mSourceSelectionPresenter.getCurrentSourceState();
                int activeSource = sourceStateInfo.getSourceType();
                resetSourceItemForProjection(sourceType,
                        projectionType, activeSource);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "handleDeviceConnect Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_HANDLE_DEV_CONN);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            if (isAdded() && mScroll != null
                    && mSourceAdapter != null
                    && mGridLayoutManager != null) {
                TraceLog.log(TAG, "showScrollButton() first"
                        + mGridLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mGridLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mSourceAdapter.getItemCount());
                if (mSourceAdapter.getItemCount() <= MediaConstants.DEF_SRC_ITEMS_COUNT_EPF) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                } else {
                    mScroll.changeScrollUpAndDownButtonsVisibility(true);
                }
            }
        };
        new Handler().postDelayed(runnable, MediaConstants.DELAY_TO_SHOW_SCROLL_ARROW);
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the drag end event.
     * @param event : Drag end event object.
     */
    private void handleViewDragEndEvent(DragEvent event) {
        TraceLog.entryLog();
        if (mShadowBuilder != null) {
            View shadowBuilderView = mShadowBuilder.getView();
            if (shadowBuilderView != null && shadowBuilderView != mFavoriteShadow) {
                shadowBuilderView.getBackground().setAlpha(MediaConstants.DRAG_N_DROP_SHADOW_OPAQUE);
            }
            View draggedView = (View) event.getLocalState();
            Drawable drawable;
            TraceLog.log(Log.INFO, TAG, "Drag ended");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED);
            // Removes a favorite item from the list if it is dropped outside.
            if (mShouldRemoveFavorite && confirmItemAsFavorite(draggedView.getId())
                    && mCurrentFavOrder != null) {
                ViewGroup parentLayout = (ViewGroup) draggedView;
                int favIndex = getFavBtnIndex(draggedView.getId());
                ImageView view = (ImageView) ((LinearLayout) draggedView).getChildAt(MediaConstants.CONST_ZERO);
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.media_source_shortcut_empty_bt_bg);
                if (drawable != null) {
                    parentLayout.setBackground(drawable);
                    parentLayout.setClickable(false);
                    parentLayout.setSoundEffectsEnabled(false);
                }
                view.setImageDrawable(null);
                try {
                    mCurrentFavOrder.remove(favIndex);
                    mCurrentFavOrder.add(favIndex, Constants.SourceType.NONE);
                    int[] favOrder = mCurrentFavOrder.stream().mapToInt(i -> i).toArray();
                    mSourceSelectionPresenter.updateFavoriteBarSources(favOrder);
                    updateSourceAdapterFavorites();
                    TraceLog.log(Log.INFO, TAG, "Favorite removed, favorite order :"
                            + mCurrentFavOrder.toString());
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_ORDER,
                            mCurrentFavOrder.toString());
                } catch (IndexOutOfBoundsException exception) {
                    TraceLog.log(Log.ERROR, TAG, "Favorite remove failed :" + exception);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_REMOVE_FAILED);
                }
            }
            new Handler().postDelayed(() -> {
                draggedView.setVisibility(View.VISIBLE);
                if (draggedView instanceof  LinearLayout) {
                    ImageView draggedImgView = (ImageView) ((LinearLayout) draggedView)
                            .getChildAt(MediaConstants.CONST_ZERO);
                    draggedImgView.setVisibility(View.VISIBLE);
                }
                ((MediaMainActivity) mContext).showDragBackground(MediaConstants.CONST_FALSE);
            }, 50);
            // Once drag-end is executed for a particular drag operation, it should not execute this
            // function, this avoid multiple DB update requests.
            mIsDragCompleted = true;
        } else {
            TraceLog.log(Log.WARN, TAG, "mShadowBuilder is null");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_SHADW_BULDR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the drop event.
     * @param draggedItem : Object of the dropped item.
     * @param event       : Drop event object.
     * @return boolean : Status of the drop event. Whether a drop was expected and handled.
     */
    private boolean handleViewDropEvent(View draggedItem, DragEvent event) {
        TraceLog.entryLog();
        boolean dropStatus = true;
        if (draggedItem != null) {
            // Checks whether drop happened on a source bank item or a favorite item.
            if (draggedItem instanceof LinearLayout) {
                LinearLayout container = (LinearLayout) draggedItem;
                View view = (View) event.getLocalState();
                // Checks whether a drop happened on the Favorites bar.
                if ((container.getId() == mFavBarLayout3.getId()
                        || container.getId() == mFavBarLayout2.getId()
                        || container.getId() == mFavBarLayout1.getId())
                        || container.getId() == mFavBarLayout4.getId()) {
                    //Rearrange sources in the favorite bar.
                    mShouldRemoveFavorite = false;
                    rearrangeFavoriteBar(container, view);
                    if (mCurrentFavOrder != null) {
                        updateSourceAdapterFavorites();
                        int[] favOrder = mCurrentFavOrder.stream().mapToInt(i -> i).toArray();
                        TraceLog.log(Log.INFO, TAG, "Favorite order, mCurrentFavOrder"
                                + mCurrentFavOrder.toString());
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_FAV_ORDER,
                                mCurrentFavOrder.toString());
                        mSourceSelectionPresenter.updateFavoriteBarSources(favOrder);
                    } else {
                        TraceLog.log(Log.ERROR, TAG, "Favorite order is null");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SourceSelectionSinglePaneSmallSizeFragment handleViewDropEvent mCurrentFavOrder");
                    }

                } else if (container.getId() == mFavBarLayoutParent.getId()) {
                    //Drop happened in the parent layout of fav bar icons layout
                    //and not in fav icons linear layout, so that is in-between fav bar icons
                    mShouldRemoveFavorite = false;
                } else {
                    // Rearrange of the sources in the source bank.
                    rearrangeSourceBank(container, view);
                }
            } else {
                // When a drop happens in between 2 source bank items.
                View view = (View) event.getLocalState();
                if (confirmItemAsFavorite(view.getId())) {
                    // A favorite item was dropped for removing
                    mShouldRemoveFavorite = true;
                } else {
                    mShouldRemoveFavorite = false;
                    // Insert a source item in between two items.
                    int dropPosition = getDropPosition((int) event.getX(), (int) event.getY());
                    if (dropPosition < 0 || dropPosition >= mSourceCount) {
                        TraceLog.log(Log.INFO, TAG, "In valid drop position");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_INVALD_DROP_POSITION);
                        dropStatus = false;
                    } else {
                        if (mDraggedViewPosition == dropPosition) {
                            TraceLog.log(Log.INFO, TAG, "Drag and drop position same");
                            mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_SAME_DRAG_AND_DROP_POS);
                            dropStatus = false;
                        } else if (mDraggedViewPosition > dropPosition) {
                            // If a drag was happened from a position greater than drop position,
                            // we need to insert the dropped item to the right of drop point. So
                            // we need to increase the drop position by 1.
                            dropPosition++;
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Dragged view position is less than dropPosition");
                        }
                        if (dropStatus) {
                            // Remove the dragged view so that the rest of the view will get
                            // rearranged it self in layout. Then we need to insert the view in
                            // between the 2 source items where we dropped it.
                            ViewGroup owner = (ViewGroup) view.getParent();
                            if (owner instanceof LinearLayout) {
                                Collections.swap(mCurrentSourceOrder, view.getId(), dropPosition);
                                mSourceAdapter.swapListItem(view.getId(), dropPosition,
                                        new ArrayList<>(mCurrentSourceOrder));
                                TraceLog.log(Log.INFO, TAG, "CurrentSourceOrder:"
                                        + mCurrentSourceOrder.toString());
                                mLogUtility.info(MediaHmiLogIds
                                                .MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_CRNT_SRC_ORDER,
                                        mCurrentSourceOrder.toString());
                            }
                        }
                    }
                }
            }
            // Sent update request to service with latest source order, to be updated in DB.
            int[] sourceOrder = mCurrentSourceOrder.stream().mapToInt(i -> i).toArray();
            TraceLog.log(Log.INFO, TAG, "source order :"
                    + mCurrentSourceOrder.toString());
            //TODO remove condition for checking source item count when
            // rearranging logic is implemented
            mSourceSelectionPresenter.updateSourceOrder(sourceOrder);
        } else {
            dropStatus = false;
        }
        TraceLog.exitLog();
        return dropStatus;
    }

    /**
     * @brief Method to notify source adapter for disabling and enabling favorite sources inside source adapter.
     */
    private void updateSourceAdapterFavorites() {
        TraceLog.entryLog();
        if (mSourceAdapter != null && mCurrentFavOrder != null) {
            mSourceAdapter.updateFavorites(new ArrayList<>(mCurrentFavOrder));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the transparency of drag view from grid list once reached drop position.
     * @param draggedItem : Object of the dropped item.
     */
    private void updateDropShadow(View draggedItem) {
        TraceLog.entryLog();
        if (mShadowBuilder != null) {
            View shadowView = mShadowBuilder.getView();
            //checks the current shadow view is from the grid or not
            if (shadowView != null && shadowView != mFavoriteShadow) {
                Drawable background = shadowView.getBackground();
                int alpha = MediaConstants.DRAG_N_DROP_SHADOW_SEMI_TRANSPARENT;
                if (draggedItem.getId() != mFavBarLayout1.getId()
                        && draggedItem.getId() != mFavBarLayout2.getId()
                        && draggedItem.getId() != mFavBarLayout3.getId()
                        && draggedItem.getId() != mFavBarLayout4.getId()) {
                    alpha = MediaConstants.DRAG_N_DROP_SHADOW_TRANSPARENT;
                }
                //checks whether alpha value is different.
                if (background.getAlpha() != alpha) {
                    background.setAlpha(alpha);
                    //notify to update the shadow builder for alpha change
                    try {
                        draggedItem.updateDragShadow(mShadowBuilder);
                    } catch (IllegalArgumentException e) {
                        TraceLog.exceptionLog("can't update shadow", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_DROP_SHADOW_EXCEPN,
                                e.getMessage());
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mShadowBuilder is null");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_DROP_SHADOW_SHADW_BULDR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load source page.
     * @param activeSource : active source.
     */
    private void loadSourcePage(int activeSource) {
        TraceLog.entryLog();
        //Update visual feedback of active and inactive sources
        TraceLog.log(Log.INFO, TAG, "activeSource " + activeSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ACTIVE_SRC, activeSource);

        updateSelectedSource(activeSource);
        loadFavoriteBar();
        //Update visual feedback of connected and disconnected sources
        int usb1ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB1);
        handleDeviceConnect(Constants.SourceType.USB1, usb1ConnectStatus);
        int usb2ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB2);
        handleDeviceConnect(Constants.SourceType.USB2, usb2ConnectStatus);
        int btOneConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.BTA);
        handleDeviceConnect(Constants.SourceType.BTA, btOneConnectStatus);
        //handleDeviceConnect(Constants.SourceType.BT2, Constants.ConnectionStatus.DISCONNECTED);
        int auxConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.AUX);
        handleDeviceConnect(Constants.SourceType.AUX, auxConnectStatus);
        boolean alexaAuthState = mSourceSelectionPresenter.isAlexaLinked();
        if (mSourceAdapter != null) {
            mSourceAdapter.enableSource(Constants.SourceType.ALEXA, Constants.DeviceType.NONE, alexaAuthState);
        }
        showScrollButton();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update selected source in sourceAdapter.
     * @param activeSource : selected source
     */
    private void updateSelectedSource(int activeSource) {
        if (isAdded()) {
            mSourceAdapter.setSelectedSource(activeSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_SELECTED_SOURCE,
                    activeSource);
        } else {
            TraceLog.log(Log.ERROR, TAG, "Component not added");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_LOAD_SRC_PAGE);
        }
    }

    /**
     * @brief Function to check and switch tab
     * @param sourceType : source type
     */
    private void checkAndSwitchTab(int sourceType) {
        TraceLog.entryLog();
        if (mEmergencyCallStatus != Constants.EPhoneCallStatus.STARTED
                || (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED
                && sourceType != Constants.SourceType.BTA)) {
            switchTab(MediaConstants.TabIndex.PLAYING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Dynamically loads the source bank items.
     * @param sourceList : Available source items.
     */
    private void loadSourcePageContent(List<Integer> sourceList) {
        TraceLog.entryLog();
        mSourceAdapter = new SourceAdapter(mContext, sourceList, mEmergencyCallStatus,
                this, this, this, mSourceSelectionPresenter);
        updateProjectionDevices();
        SourceStateInfo currentSourceState = mSourceSelectionPresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int currentSource = currentSourceState.getSourceType();
            loadSourcePage(currentSource);
        }
        mGridLayoutManager = new GridLayoutManager(getActivity(),
                MediaConstants.SOURCE_COLUMN_COUNT);
        mSourceRecyclerView.setLayoutManager(mGridLayoutManager);
        mSourceRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mSourceRecyclerView.setAdapter(mSourceAdapter);
        showScrollButton();
        TraceLog.exitLog();
    }

    /**
     * Function to handle bt favorite bar during emergency call
     * @param emergencyCallStatus : emergencyCallStatus
     */
    private void handleBtFavoriteOnEmergencyCall(int emergencyCallStatus) {
        TraceLog.entryLog();
        if (isAdded() && mCurrentFavOrder != null && !mCurrentFavOrder.isEmpty()) {
            Drawable sourceBtImage = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_source_shortcut_bluetooth_selector);
            for (int favoriteIndex = 0; favoriteIndex < mCurrentFavOrder.size(); favoriteIndex++) {
                int sourceType = mCurrentFavOrder.get(favoriteIndex);
                if (sourceType == Constants.SourceType.BTA && mFavImgArray != null
                        && mFavImgArray.length > favoriteIndex) {
                    ImageView btFavoriteImgView = mFavImgArray[favoriteIndex];
                    LinearLayout btFavoriteLayout = mFavArray[favoriteIndex];
                    btFavoriteImgView.setImageDrawable(sourceBtImage);
                    if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                        btFavoriteImgView.setSelected(false);
                        btFavoriteImgView.setEnabled(false);
                        btFavoriteLayout.setSoundEffectsEnabled(false);
                    } else {
                        btFavoriteImgView.setSelected(false);
                        btFavoriteImgView.setEnabled(true);
                        btFavoriteLayout.setSoundEffectsEnabled(true);
                    }
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the drop position if dropped in between two sources.
     * @param x : Dropped x axis value.
     * @param y : Dropped y axis value.
     * @return int : Position in which drop take place.
     */
    private int getDropPosition(int x, int y) {
        TraceLog.entryLog();
        int horizontalPoint = x / (int) getResources().getDimension(R.dimen.layout_width_source_button);
        int position;
        int verticalPoint;
        int sourceItemHeight = (int) getResources()
                .getDimension(R.dimen.layout_height_source_button);
        // If a drop happened in between 2 source items we need to find the drop position so that,
        // we can insert the dragged source item in between those 2 items. We find the column number
        // first(verticalPoint) using the x,y value of drop event and
        // then drop position is calculated
        // using the row count which we have already got by dividing x value with width of item.
        if (y / sourceItemHeight != MediaConstants.CONST_ZERO
                && y % sourceItemHeight > MediaConstants.CONST_ZERO
                && y % sourceItemHeight < 2 * (int) getResources()
                .getDimension(R.dimen.layout_margin_source_button_top)) {
            position = MediaConstants.ITEM_INVALID;
        } else {
            verticalPoint = y / sourceItemHeight;
            horizontalPoint = horizontalPoint - MediaConstants.CONST_ONE;
            position = horizontalPoint + (verticalPoint * MediaConstants.SOURCE_COLUMN_COUNT);
        }
        TraceLog.log(Log.INFO, TAG, "Dropped Position:" + position);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_DROP_POS_INVALD, position);
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Finds the index of the favorite item.
     * @param id : Id of the button.
     * @return int : Index of the favorite button.
     */
    public int getFavBtnIndex(int id) {
        TraceLog.entryLog();
        int favIndex = MediaConstants.ITEM_INVALID;
        if (id == R.id.linear_layout_favbar_one) {
            favIndex = MediaConstants.FavoriteBarIndex.ZERO;
        } else if (id == R.id.linear_layout_favbar_two) {
            favIndex = MediaConstants.FavoriteBarIndex.ONE;
        } else if (id == R.id.linear_layout_favbar_three) {
            favIndex = MediaConstants.FavoriteBarIndex.TWO;
        } else if (id == R.id.linear_layout_favbar_four) {
            favIndex = MediaConstants.FavoriteBarIndex.THREE;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Invalid Id");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_FAV_BTN_INDEX_INVALD_ID);
        }
        TraceLog.log(Log.INFO, TAG, "favIndex  : " + favIndex);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_FAV_BTN_INDEX, favIndex);
        TraceLog.exitLog();
        return favIndex;
    }

    /**
     * @brief Loads the favorite bar items.
     */
    private void loadFavoriteBar() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mCurrentFavOrder :" + mCurrentFavOrder.toString());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_LOAD_FAV_BAR_CRNT_FAV_ORDER,
                mCurrentFavOrder.toString());
        SourceStateInfo stateInfo = mSourceSelectionPresenter.getCurrentSourceState();
        for (int i = MediaConstants.INDEX_ZERO; i < mCurrentFavOrder.size(); i++) {
            int favoriteItem = mCurrentFavOrder.get(i);
            int deviceType = mSourceSelectionPresenter.getConnectedDeviceType(favoriteItem);
            int projectionType = Constants.ProjectionType.NONE;
            int currentSource = stateInfo.getSourceType();
            int connectionStatus = mSourceSelectionPresenter.getConnectionStatus(favoriteItem);
            boolean isAlexaLinked = mSourceSelectionPresenter.isAlexaLinked();
            boolean soundEnable = MediaConstants.CONST_FALSE;
            int connectedStatusValue = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            if (favoriteItem != MediaConstants.ITEM_INVALID) {
                if (mSourceSelectionPresenter.isProjectionSupportedSource(favoriteItem)) {
                    projectionType = mSourceSelectionPresenter
                            .getProjectionType(favoriteItem);
                }
                connectedStatusValue = MediaUtils.getConnectedStatusValue(favoriteItem, deviceType,
                        connectionStatus, projectionType, isAlexaLinked);
                getFavLayoutColor(favoriteItem, favoriteItem,
                        currentSource);
                if (favoriteItem != Constants.SourceType.BTA) {
                    soundEnable = shouldEnableSoundEffects(favoriteItem,
                            connectionStatus);
                } else {
                    int usb1A2dpStatus = mSourceSelectionPresenter
                            .getA2dpConnectionStatus(Constants.SourceType.USB1);
                    int usb2A2dpStatus = mSourceSelectionPresenter
                            .getA2dpConnectionStatus(Constants.SourceType.USB2);
                    soundEnable = configureBtnTone(connectionStatus, usb1A2dpStatus, usb2A2dpStatus);
                }
            }
            switch (i) {
                case MediaConstants.FavoriteBarIndex.ZERO:
                    MediaUtils.setFavSourceImageIcon(favoriteItem,
                            connectedStatusValue, deviceType,
                            currentSource, mContext, mEmergencyCallStatus, mImgFav1);
                    getFavLayoutColor(mFavBarLayout1.getId(), favoriteItem, currentSource);
                    setFavoriteButtonStyle(mFavBarLayout1, mImgFav1.getDrawable(), soundEnable);
                    if (favoriteItem == MediaConstants.ITEM_INVALID) {
                        setImageViewNull(mImgFav1);
                    }
                    break;
                case MediaConstants.FavoriteBarIndex.ONE:
                    MediaUtils.setFavSourceImageIcon(favoriteItem,
                            connectedStatusValue, deviceType,
                            currentSource, mContext, mEmergencyCallStatus, mImgFav2);
                    getFavLayoutColor(mFavBarLayout2.getId(), favoriteItem, currentSource);
                    setFavoriteButtonStyle(mFavBarLayout2, mImgFav2.getDrawable(), soundEnable);
                    if (favoriteItem == MediaConstants.ITEM_INVALID) {
                        setImageViewNull(mImgFav2);
                    }
                    break;
                case MediaConstants.FavoriteBarIndex.TWO:
                    MediaUtils.setFavSourceImageIcon(favoriteItem,
                            connectedStatusValue, deviceType,
                            currentSource, mContext, mEmergencyCallStatus, mImgFav3);
                    getFavLayoutColor(mFavBarLayout3.getId(), favoriteItem, currentSource);
                    setFavoriteButtonStyle(mFavBarLayout3, mImgFav3.getDrawable(), soundEnable);
                    if (favoriteItem == MediaConstants.ITEM_INVALID) {
                        setImageViewNull(mImgFav3);
                    }
                    break;
                case MediaConstants.FavoriteBarIndex.THREE:
                    MediaUtils.setFavSourceImageIcon(favoriteItem,
                            connectedStatusValue, deviceType,
                            currentSource, mContext, mEmergencyCallStatus, mImgFav4);
                    getFavLayoutColor(mFavBarLayout4.getId(), favoriteItem, currentSource);
                    setFavoriteButtonStyle(mFavBarLayout4, mImgFav4.getDrawable(), soundEnable);
                    if (favoriteItem == MediaConstants.ITEM_INVALID) {
                        setImageViewNull(mImgFav4);
                    }
                    break;
                default:
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the display settings of the favorite bar.
     * @param shouldExpand : Flag to check whether to expand or collapse.
     */
    private void showHideFavoriteBarConfiguration(boolean shouldExpand) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " shouldExpand :" + shouldExpand);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_HIDE_FAV_BAR_CONFIG, shouldExpand);
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideFavoritesBar(shouldExpand);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getActivity() is null");
        }
        if (shouldExpand) {
            mFavLayoutCollapsed.setVisibility(View.VISIBLE);
            mFavBtnExpanded.setVisibility(View.VISIBLE);
            mFavBtnExpanded.setSelected(MediaConstants.CONST_TRUE);
            mFavLayoutCollapsed.setSelected(MediaConstants.CONST_FALSE);
        } else {
            mFavLayoutCollapsed.setVisibility(View.VISIBLE);
            mFavBtnExpanded.setVisibility(View.VISIBLE);
            mFavLayoutCollapsed.setSelected(MediaConstants.CONST_TRUE);
            mFavBtnExpanded.setSelected(MediaConstants.CONST_FALSE);
        }
        updateVisibilityOfFavouriteControls(shouldExpand, mFavBarLayout1, mFavBarLayout2,
                mFavBarLayout3, mFavBarLayout4);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to control the visibility of favourite icons and hide button.
     * @param shouldExpand : visibilty of controls.
     * @param views : favourite bar views.
     */
    private void updateVisibilityOfFavouriteControls(boolean shouldExpand, @NonNull View... views) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_FAV_CONTROLS, shouldExpand);
        TraceLog.log(Log.INFO, TAG, " shouldExpand :" + shouldExpand);
        showHideDragInfoText(shouldExpand);
        for (View view : views) {
            if (shouldExpand) {
                view.setVisibility(View.VISIBLE);
                view.setSoundEffectsEnabled(false);
                view.setForeground(null);
            } else {
                view.setVisibility(View.GONE);
                view.setSoundEffectsEnabled(true);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Confirms whether an item is favorite or not.
     * @param favoriteButtonId : Id of the favorite Button.
     * @return boolean : Whether favorite item or not.
     */
    private boolean confirmItemAsFavorite(int favoriteButtonId) {
        TraceLog.entryLog();
        boolean isFavoriteDragged = false;
        if (favoriteButtonId == mFavBarLayout1.getId()
                || favoriteButtonId == mFavBarLayout2.getId()
                || favoriteButtonId == mFavBarLayout3.getId()
                || favoriteButtonId == mFavBarLayout4.getId()) {
            isFavoriteDragged = true;
        }
        TraceLog.log(Log.INFO, TAG, "Favorite item :" + isFavoriteDragged);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_CONFIRM_ITM_AS_FAV, isFavoriteDragged);
        TraceLog.exitLog();
        return isFavoriteDragged;
    }

    /**
     * @brief Sets the style of the favorite button.
     * @param layout  : Layout that contains the favorite item.
     * @param favDrawable : Drawable that needs to be updated in favorite item.
     */
    private void setFavoriteButtonStyle(LinearLayout layout, Drawable favDrawable,
                                        boolean soundEnable) {
        TraceLog.entryLog();
        Drawable drawable = null;
        if (favDrawable == null) {
            drawable = MediaUtils.getImageResource(mContext, hmi.common.resources
                    .R.drawable.media_source_shortcut_empty_bt_bg);
            TraceLog.log(Log.INFO, TAG, "Background set as dashed_border");
            layout.setClickable(false);
            layout.setSoundEffectsEnabled(false);
            layout.setForeground(null);
        } else {
            if (mSourceSelectionPresenter.getCurrentSourceState().getSourceType() == Constants.SourceType.SIRIUS_XM) {
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources
                        .R.drawable.media_sxm_shortcut_icon_bt_bg);
            } else {
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources
                        .R.drawable.media_source_shortcut_bt_bg);
            }
            layout.setSoundEffectsEnabled(soundEnable);
            layout.setClickable(true);
            layout.setForeground(MediaUtils.getCommonImageSelector(mContext));
        }
        if (drawable != null) {
            layout.setBackground(drawable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the image view null.
     * @param imageFav  : favorite bar iamge view.
     */
    private void setImageViewNull(ImageView imageFav) {
        TraceLog.entryLog();
        imageFav.setImageDrawable(null);
        imageFav.setBackgroundResource(MediaConstants.CONST_ZERO);
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to get string Id.
     * @param  stringId : resource id.
     * @return String : resource name.
     */
    @NonNull
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, stringId);
        } catch (NoSuchFieldError suchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, suchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Source selection page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        //To stop the seek when switched to source tab in radio
        if (mSourceSelectionPresenter.getSeekProgress()) {
            mSourceSelectionPresenter.stopSeek();
            mSourceSelectionPresenter.setSeekProgress(false);
        }
        //To stop fast seek when switched to source tab in radio
        if (mSourceSelectionPresenter.getFastSeekProgress()) {
            mSourceSelectionPresenter.stopTuneScan();
            mSourceSelectionPresenter.setFastSeekProgress(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Source selection page unselected callback.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the projection active icon for usb and bt
     **/
    private void updateProjectionDevices() {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = mSourceSelectionPresenter.getCurrentSourceState();
        int activeSource = sourceStateInfo.getSourceType();
        int usb1ProjectionType = mSourceSelectionPresenter
                .getProjectionType(Constants.SourceType.USB1);
        if (usb1ProjectionType != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB1, usb1ProjectionType,
                    activeSource);
        }
        int usb2ProjectionType = mSourceSelectionPresenter
                .getProjectionType(Constants.SourceType.USB2);
        if (usb2ProjectionType != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB2, usb2ProjectionType,
                    activeSource);
        }
        resetSourceItemForProjection(Constants.SourceType.CP_PROJECTION,
                Constants.ProjectionType.APPLE_CARPLAY, activeSource);
        resetSourceItemForProjection(Constants.SourceType.AA_PROJECTION,
                Constants.ProjectionType.ANDROID_AUTO, activeSource);
        resetSourceItemForProjection(Constants.SourceType.CL_PROJECTION,
                Constants.ProjectionType.BAIDU_CARLIFE, activeSource);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
    }

    /**
     * @brief Method to notify tune knob scrolled to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SourceSelection Tune left");
        if (isAdded() && isSourceSelectionFragmentActive()) {
            SourceStateInfo sourceStateInfo = mSourceSelectionPresenter.getCurrentSourceState();
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                mSourceSelectionPresenter.skip(Constants.SkipDirection.PREV, stepSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SourceSelection Tune Right");
        if (isAdded() && isSourceSelectionFragmentActive()) {
            SourceStateInfo sourceStateInfo = mSourceSelectionPresenter.getCurrentSourceState();
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                mSourceSelectionPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to check if SourceSelectionSinglePaneSmallSizeFragment is active
     */
    private boolean isSourceSelectionFragmentActive() {
        return (mSourceSelectionPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SOURCE_FRAGMENT
                && mSourceSelectionPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief  Method to get color Id.
     * @param  colorId : resource id.
     * @return int : resource color value.
     */
    private int getColor(int colorId) {
        TraceLog.exitLog();
        int color = 0;
        try {
            color = MediaUtils.getColorResource(mContext,
                    colorId);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return  color;
    }

    /**
     * @brief Method to update the resources and adapter of Views.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mSourceAdapter != null) {
                mSourceAdapter.notifyDataSetChanged();
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mIsSourceSelectionOnPause = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onSaveInstanceState to save recent fav bar visibility.
     * @param outState : object of Bundle
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        boolean canShow = false;
        if (mFavBtnExpanded.isSelected()) {
            canShow = true;
        }
        outState.putBoolean(TAG_FAV_BAR, canShow);
        super.onSaveInstanceState(outState);
    }

    /**
     * @brief Fragment life cycle method onActivityCreated to get last fav bar visibility.
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (savedInstanceState != null) {
            boolean canShow = savedInstanceState.getBoolean(TAG_FAV_BAR);
            if (!canShow) {
                showHideFavoriteBarConfiguration(false);
            }
        }
    }

    /**
     * @brief Method to update background color of selected source layout
     */
    public void getFavLayoutColor(int id, int favSourceType, int currentSource) {
        TraceLog.entryLog();
        LinearLayout[] mFavArray = {
            mFavBarLayout1,
            mFavBarLayout2,
            mFavBarLayout3,
            mFavBarLayout4,
        };
        for (int fav = 0; fav < mFavArray.length; fav++) {
            if (id == mFavArray[fav].getId()) {
                if (currentSource == favSourceType) {
                    mFavArray[fav].setSelected(true);
                } else {
                    mFavArray[fav].setSelected(false);
                    mFavArray[fav].setEnabled(true);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set sound effect
     * @param container : layout to set soundeffect
     * @param source : source type
     */
    private void setSoundEffect(LinearLayout container, int source) {
        if (source != Constants.SourceType.BTA) {
            container.setSoundEffectsEnabled(shouldEnableSoundEffects(source,
                    mSourceSelectionPresenter.getConnectionStatus(source)));
        } else {
            int usb1A2dpStatus = mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB1);
            int usb2A2dpStatus = mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB2);
            container.setSoundEffectsEnabled(configureBtnTone(mSourceSelectionPresenter
                    .getConnectionStatus(source), usb1A2dpStatus, usb2A2dpStatus));
        }
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "registerGlobalLayoutListener"  + mIsGlobalListenerRegistered);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mOnGlobalLayoutListener != null && mSourceRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mSourceRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SrcSltFrag:registerGlobalLayoutListener is_null");
            TraceLog.log(Log.WARN, TAG, "registerGlobalLayoutListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnGlobalLayoutListener != null && mSourceRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mSourceRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SrcSltFrag:unregisterGlobalLayoutListener is_null");
            TraceLog.log(Log.WARN, TAG, "unRegisterGlobalLayoutListener is null");
        }
        TraceLog.exitLog();
    }
}