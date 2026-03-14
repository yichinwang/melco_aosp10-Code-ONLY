/**
 * @file        MediaWidgetSourceSelectionFragment.java
 * @brief       This file for handling widget source list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets;

import static androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.BUNDLE_WIDGET_SOURCE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.WidgetPage.PAGE_NOWPLAY;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.MediaWidgetFragment;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SourceSelectionPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISourceSelectionView;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.decorator.GridItemDecoration;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.decorator.VerticalSpaceItemDecoration;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @brief   Implementation for MediaWidgetSourceSelectionFragment class.
 */
public class MediaWidgetSourceSelectionFragment extends MeaaFragment implements IPlayingView,
        ISourceSelectionView, IWidgetSourceSwitch, IRadioPlaybackControlView, IRootUpdater, IMetadataView {

    /**
     * Integer to store recycler column count.
     */
    private static final int COLUMN_COUNT = 2;

    /**
     * Integer to store recycler row count.
     */
    private static final int ROW_COUNT = 1;

    /**
     * Integer to store scrolling list page count
     */
    private static final int LIST_COUNT = 5;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * Variable to store object of IPlayingPresenter
     */
    private IPlayingPresenter mPlayingPresenter;

    /**
     * Variable to store object of IPlayingPresenter
     */
    private ISourceSelectionPresenter mSourceSelectionPresenter;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * Interface for metadata presenter implementation.
     */
    private IMetadataPresenter mMetadataPresenter;

    /**
     * The order of the source items currently in View.
     */
    private List<Integer> mCurrentSourceOrder = new ArrayList<>();

    /**
     * The order of the source items currently in View.
     */
    private List<Integer> mSourceOrder = new ArrayList<>();

    /**
     * The order of the source items currently in View with scroll filter.
     */
    private List<Integer> mFilteredCurrentSourceOrder = new ArrayList<>();

    /**
     * Holds the view element corresponding to the sources.
     */
    private Set<Button> mSourceItemList = new HashSet<>();

    /**
     * Recycler view object for display source list
     */
    private RecyclerView mWidgetRecyclerView;

    /**
     * Recycler view object for display source list
     */
    private RecyclerView mRecyclerSourceBackground;

    /**
     * Recycler view adapter object
     */
    private WidgetSourceListAdapter mWidgetSourceListAdapter;

    /**
     * Recycler view adapter object
     */
    private WidgetBackgroundAdapter mWidgetBackgroundAdapter;

    /**
     * GridLayoutManager object
     */
    private GridLayoutManager mGridLayoutManager;
    /**
     * Linear Layout for scroll source list next page icon
     */

    private LinearLayout mScrollSourceListNextPage;

    /**
     * ImageView for scroll source list
     */
    private ImageView mScrollSourceList;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Boolean value for switching between source list and widget nowplay
     */
    private boolean mSwitchSource = true;

    /**
     * Boolean value for source change
     */
    private boolean mSourceChange = false;

    /**
     * Variable to store auth state.
     */
    private boolean mAuthState = false;

    /**
     * Variable to store current application context.
     */
    private Context mContext;

    /**
     * Variable to store widget width.
     */
    private int mWidth;

    /**
     * Variable to store widget height.
     */
    private int mHeight;

    /**
     * Variable to store page count.
     */
    private int mSourcePageCount = MediaConstants.CONST_ZERO;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to store the screen size of 10.1P.
     */
    private boolean mScreensizeTpOSmall = false;

    /**
     * Variable to check next page available.
     */
    private  boolean mIsNextPage = false;

    /**
     * @brief WidgetNowPlayFragment constructor
     */
    public MediaWidgetSourceSelectionFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mRadioPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
        mSourceSelectionPresenter = new SourceSelectionPresenterImpl(this);
        mMetadataPresenter = new MetadataPresenterImpl(this);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstance : object of Bundle
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        TraceLog.entryLog();
        super.onCreate(savedInstance);
        mPlayingPresenter.start();
        mSourceSelectionPresenter.start();
        if (mRadioPlaybackControlPresenter != null) {
            mRadioPlaybackControlPresenter.start();
        }
        mMetadataPresenter.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        setAllViewsInitialized(false);
        mPlayingPresenter.stop();
        mSourceSelectionPresenter.stop();
        mMetadataPresenter.stop();
        if (mRadioPlaybackControlPresenter != null) {
            mRadioPlaybackControlPresenter.stop();
            mRadioPlaybackControlPresenter.releaseModelResource();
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
     * @brief onCreateView
     * @param inflater : layoutInflater
     * @param container : viewGroup
     * @return View  : view object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        View view;
        //Checking whether widget is 50*50 or 33*33.
        MediaWidgetFragment mediaWidgetFragment = (MediaWidgetFragment) getParentFragment();
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        if (mediaWidgetFragment != null) {
            int width = mediaWidgetFragment.getWidth();
            int height = mediaWidgetFragment.getHeight();
            mWidth = width;
            mHeight = height;
            TraceLog.log(Log.INFO, TAG, "mediaSourceWidgetFragment.getwidth() " + width);
            TraceLog.log(Log.INFO, TAG, "mediaSourceWidgetFragment.getheight() " + height);
            if (MediaUtils.isTenPointTwoFive(getActivity()) && (width > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN
                    && width < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX)) {
                view = inflater.inflate(R.layout.fragment_widget_source_selection_one_third, container, false);
                TraceLog.log(Log.INFO, TAG, "33*33 widget is displayed");
            } else if (MediaUtils.isTenPointOneP(getActivity()) && width == MediaConstants.WIDGET_HALF) {
                view = inflater.inflate(R.layout.fragment_widget_source_selection_half, container, false);
            } else if (MediaUtils.isTenPointOneL(getActivity()) && height < MediaConstants.WIDGET_SMALL) {
                view = inflater.inflate(R.layout.fragment_widget_source_selection_small, container, false);
            } else {
                view = inflater.inflate(R.layout.fragment_widget_source_selection, container, false);
            }
            mScreensizeTpOSmall = MediaUtils.isTenPointOneL(getActivity()) && height < MediaConstants.WIDGET_SMALL;
        } else {
            view = inflater.inflate(R.layout.fragment_widget_source_selection, container, false);
            TraceLog.log(Log.INFO, TAG, "MediaWidgetFragment is null");
        }
        mContext = view.getContext();
        mWidgetRecyclerView = view.findViewById(R.id.recycler_source_list);
        mRecyclerSourceBackground = view.findViewById(R.id.recycler_source_background);
        mScrollSourceListNextPage = view.findViewById(R.id.source_list_next_page);
        mScrollSourceList = view.findViewById(R.id.scroll_source);
        setAllViewsInitialized(true);
        Drawable drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_arrow_right_64);
        mScrollSourceList.setImageDrawable(drawable);
        int[] sourceList = mSourceSelectionPresenter.getSourceOrder();
        mEmergencyCallStatus = mSourceSelectionPresenter.getEmergencyCallStatus();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_ON_CREATE);
        mCurrentSourceOrder = updateSourceOrder(Arrays.stream(sourceList).boxed().collect(Collectors.toList()));
        mSourceOrder = updateSourceOrder(Arrays.stream(sourceList).boxed().collect(Collectors.toList()));
        TraceLog.log(Log.INFO, TAG, "CurrentSourceOrder size : " + mCurrentSourceOrder.size());
        if (mWidgetSourceListAdapter == null) {
            mWidgetSourceListAdapter = new WidgetSourceListAdapter(mContext, mFilteredCurrentSourceOrder,
                    mEmergencyCallStatus, this, mSourceSelectionPresenter, mWidth, mHeight);
        }
        if (mWidgetBackgroundAdapter == null) {
            mWidgetBackgroundAdapter = new WidgetBackgroundAdapter(mContext, mFilteredCurrentSourceOrder,
                    mIsNextPage, mWidth, mHeight);
        }
        mWidgetSourceListAdapter.setCurrentSource(getCurrentSource());
        int deviceTypeOne = mMetadataPresenter.getConnectedDeviceType(Constants.SourceType.USB1);
        int deviceTypeTwo = mMetadataPresenter.getConnectedDeviceType(Constants.SourceType.USB2);
        mWidgetSourceListAdapter.setDeviceTypeOne(deviceTypeOne);
        mWidgetSourceListAdapter.setDeviceTypeTwo(deviceTypeTwo);
        mRecyclerSourceBackground.setVerticalScrollBarEnabled(MediaConstants.CONST_FALSE);
        if (!mScreensizeTpOSmall) {
            mGridLayoutManager = new GridLayoutManager(getContext(), COLUMN_COUNT);
            mRecyclerSourceBackground.setLayoutManager(linearLayoutManager);
        } else {
            mGridLayoutManager = new GridLayoutManager(getContext(), ROW_COUNT,
                    HORIZONTAL, MediaConstants.CONST_FALSE);
            mWidgetRecyclerView.setHorizontalScrollBarEnabled(MediaConstants.CONST_FALSE);
            mRecyclerSourceBackground.setLayoutManager(linearLayoutManager);
        }
        mWidgetRecyclerView.setLayoutManager(mGridLayoutManager);
        mRecyclerSourceBackground.setAdapter(mWidgetBackgroundAdapter);
        mWidgetRecyclerView.setAdapter(mWidgetSourceListAdapter);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            int verticalDivider = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.source_list_item_divider_right);
            int horizontalDivider = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.source_list_item_divider_top);
            if (mScreensizeTpOSmall) {
                verticalDivider = mContext.getResources()
                        .getDimensionPixelSize(R.dimen.source_list_item_divider_right_small);
                horizontalDivider = mContext.getResources()
                        .getDimensionPixelSize(R.dimen.source_list_item_divider_top_small);
            }
            if (!MediaUtils.isTenPointOneP(mContext)) {
                mWidgetRecyclerView.addItemDecoration(
                        new GridItemDecoration(MediaConstants.CONST_TWO,
                                verticalDivider, horizontalDivider, false));
            }
            if (!mScreensizeTpOSmall) {
                mRecyclerSourceBackground.addItemDecoration(new VerticalSpaceItemDecoration(verticalDivider));
            }
        }
        if (!mScreensizeTpOSmall) {
            scrollSourceArray();
        } else {
            mSourcePageCount = MediaConstants.CONST_ZERO;
            scrollSmallSourceArray();
        }
        updateProjectionDevices();
        mScrollSourceListNextPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!mScreensizeTpOSmall) {
                    scrollSourceArray();
                } else {
                    scrollSmallSourceArray();
                }
            }
        });
        return view;
    }

    /**
     * @brief Method for notify source change from radio service.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (sourceStateInfo != null) {
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mWidgetSourceListAdapter.setCurrentSource(getCurrentSource());
                    mWidgetSourceListAdapter.notifyDataSetChanged();
                } else {
                    TraceLog.log(Log.INFO, TAG, "Active source is not Radio");
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onWaveBandChanged Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        //onTuneKnobBrowseEnter API is not implemented
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        //onTuneKnobScrolledRight API is not implemented
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        //onTuneKnobScrolledLeft API is not implemented
    }

    /**
     * @brief Method for notify source state change.
     * @param sourceStateInfo : source state information.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (sourceStateInfo != null) {
                setDeviceType();
                if (mSourceChange) {
                    MediaWidgetFragment fragment = (MediaWidgetFragment) getParentFragment();
                    fragment.switchPage(PAGE_NOWPLAY);
                    mSourceChange = false;
                }
                //Callback for sxm source is also same as media.
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                        || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    mWidgetSourceListAdapter.setCurrentSource(getCurrentSource());
                    mWidgetSourceListAdapter.notifyDataSetChanged();
                } else {
                    TraceLog.log(Log.INFO, TAG, "Active source is not media");
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify device connection.
     * @param deviceConnectInfo : Device projection
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        if (deviceConnectInfo != null) {
            int connectionStatus = deviceConnectInfo.getConnectionStatus();
            int sourceType = deviceConnectInfo.getSourceType();
            if (mMetadataPresenter.isProjectionSupportedSource(sourceType)) {
                setDeviceType();
                int projectionType = mPlayingPresenter.getProjectionType(sourceType);
                resetSourceItemForProjection(sourceType,
                        projectionType, connectionStatus);
            }
            updateSourceState(sourceType, connectionStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "deviceConnectInfo is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetSourceSelectionFragment onNotifyDeviceConnection deviceConnectInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify auth state status
     * @param authState : authState
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mAuthState = authState;
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange" + authState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_WIDGET_FRGMNT_AUTH_STATE_CHANGE, authState);
        if (mWidgetSourceListAdapter != null) {
            int sourceType = Constants.SourceType.ALEXA;
            mWidgetSourceListAdapter.enableSource(sourceType, authState);
        }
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        mEmergencyCallStatus = emergencyCallStatus;
        if (isAllViewsInitialized() && mWidgetSourceListAdapter != null) {
            mWidgetSourceListAdapter.setEmergencyCallStatus(emergencyCallStatus);
            mWidgetSourceListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check source presence
     */
    public void reloadPageOnSourcePresenceChanged() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            int[] sourceList = mSourceSelectionPresenter.getSourceOrder();
            if (sourceList != null && sourceList.length > Constants.INDEX_ZERO) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_RELOAD_SRC_PAGE);
                mCurrentSourceOrder
                        = updateSourceOrder(Arrays.stream(sourceList).boxed().collect(Collectors.toList()));
                mSourceOrder = updateSourceOrder(Arrays.stream(sourceList).boxed().collect(Collectors.toList()));
                TraceLog.log(Log.INFO, TAG, "reloadPageOnSourcePresenceChanged srder size : "
                        + mCurrentSourceOrder.size());
                if (!mScreensizeTpOSmall) {
                    scrollSourceArray();
                } else {
                    mSourcePageCount = MediaConstants.CONST_ZERO;
                    scrollSmallSourceArray();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "reloadPageOnSourcePresenceChanged sourceList");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify dab presence changed
     */
    @Override
    public void notifyDabPresenceChanged() {
        TraceLog.exitLog();
        reloadPageOnSourcePresenceChanged();
        TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged: ");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_NFY_DAB_PRE_CHND);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Alexa Presence Change
     */
    @Override
    public void onNotifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyAlexaPresenceChange : " + alexaPresence);
        mLogUtility.info(MediaHmiLogIds
                .MEDIA_HMI_SRC_SELECTN_WIDGET_FRGMNT_ALEXA_PRESENCE_CHANGE, alexaPresence);
        reloadPageOnSourcePresenceChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set the Device type as per the source type
     */
    private void setDeviceType() {
        mWidgetSourceListAdapter.setDeviceTypeOne(mMetadataPresenter
                .getConnectedDeviceType(Constants.SourceType.USB1));
        mWidgetSourceListAdapter.setDeviceTypeTwo(mMetadataPresenter
                .getConnectedDeviceType(Constants.SourceType.USB2));
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        SourceStateInfo stateInfo = mMetadataPresenter.getCurrentSourceState();
        int sourceType = stateInfo.getSourceType();
        if (mPlayingPresenter.isProjection(sourceType) && mWidgetSourceListAdapter != null) {
            mWidgetSourceListAdapter.setCurrentSource(sourceType);
        }
    }

    /**
     * @brief Method for handling scrolling source array.
     */
    public void scrollSourceArray() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "CurrentSourceOrder size : " + mCurrentSourceOrder.size());
        if (mCurrentSourceOrder.size() <= LIST_COUNT) {
            mScrollSourceListNextPage.setVisibility(View.INVISIBLE);
            mIsNextPage = false;
        } else {
            mScrollSourceListNextPage.setVisibility(View.VISIBLE);
            mIsNextPage = true;
        }
        mFilteredCurrentSourceOrder.clear();
        if (mSwitchSource) {
            for (int i = MediaConstants.CONST_ZERO; i < LIST_COUNT && i < mCurrentSourceOrder.size(); i++) {
                mFilteredCurrentSourceOrder.add(mCurrentSourceOrder.get(i));

            }
            mScrollSourceListNextPage.setBackground(null);
            mSwitchSource = false;
        } else {
            for (int i = LIST_COUNT; i < mCurrentSourceOrder.size(); i++) {
                mFilteredCurrentSourceOrder.add(mCurrentSourceOrder.get(i));
            }
            if (mFilteredCurrentSourceOrder.isEmpty() && !mCurrentSourceOrder.isEmpty()) {
                scrollSourceArray();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mFilteredCurrentSourceOrder : " + mFilteredCurrentSourceOrder.size()
                                + " mCurrentSourceOrder : " + mCurrentSourceOrder.size());
            }
            mScrollSourceListNextPage.setBackground(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.source_widget_item_bg));
            mSwitchSource = true;
        }

        if (mWidgetSourceListAdapter == null) {
            mWidgetSourceListAdapter = new WidgetSourceListAdapter(mContext, mFilteredCurrentSourceOrder,
                    mEmergencyCallStatus, this, mSourceSelectionPresenter, mWidth, mHeight);
            mWidgetRecyclerView.setAdapter(mWidgetSourceListAdapter);
        } else {
            mWidgetSourceListAdapter.setSourceItems(mFilteredCurrentSourceOrder);
        }
        if (mWidgetBackgroundAdapter == null) {
            mWidgetBackgroundAdapter = new WidgetBackgroundAdapter(mContext, mFilteredCurrentSourceOrder,
                    mIsNextPage, mWidth, mHeight);
            mRecyclerSourceBackground.setAdapter(mWidgetBackgroundAdapter);
        } else {
            mWidgetBackgroundAdapter.setSourceItems(mFilteredCurrentSourceOrder, mIsNextPage);
        }
        updateConnectionStatus();
        mWidgetSourceListAdapter.setCurrentSource(getCurrentSource());
        mWidgetSourceListAdapter.notifyDataSetChanged();
        mWidgetBackgroundAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling scrolling small source array.
     */
    public void scrollSmallSourceArray() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "scrollSmallSourceArray CurrentSourceOrder size : " + mCurrentSourceOrder.size());
        mScrollSourceListNextPage.setVisibility(View.VISIBLE);
        mFilteredCurrentSourceOrder.clear();
        int i;
        for (i = mSourcePageCount; i < mSourcePageCount
                + MediaConstants.CONST_TWO && i < mCurrentSourceOrder.size(); i++) {
            mFilteredCurrentSourceOrder.add(mCurrentSourceOrder.get(i));
        }
        if (i >= mCurrentSourceOrder.size()) {
            mSourcePageCount = MediaConstants.CONST_ZERO;
            if (i % MediaConstants.CONST_TWO != MediaConstants.CONST_ZERO) {
                mScrollSourceListNextPage.setBackground(MediaUtils
                        .getImageResource(mContext, hmi.common.resources.R.drawable.source_widget_item_bg));
            }
        } else {
            mSourcePageCount = i;
            mScrollSourceListNextPage.setBackground(null);
        }
        TraceLog.log(Log.INFO, TAG,
                "scrollSmallSourceArray mSourcePageCount @end : " + mSourcePageCount);
        if (mWidgetSourceListAdapter == null) {
            mWidgetSourceListAdapter = new WidgetSourceListAdapter(mContext, mFilteredCurrentSourceOrder,
                    mEmergencyCallStatus, this, mSourceSelectionPresenter, mWidth, mHeight);
            mWidgetRecyclerView.setAdapter(mWidgetSourceListAdapter);
        } else {
            mWidgetSourceListAdapter.setSourceItems(mFilteredCurrentSourceOrder);
        }
        if (mWidgetBackgroundAdapter == null) {
            mWidgetBackgroundAdapter = new WidgetBackgroundAdapter(mContext, mFilteredCurrentSourceOrder,
                    true, mWidth, mHeight);
            mRecyclerSourceBackground.setAdapter(mWidgetBackgroundAdapter);
        } else {
            mWidgetBackgroundAdapter.setSourceItems(mFilteredCurrentSourceOrder, true);
        }
        updateConnectionStatus();
        mWidgetSourceListAdapter.setCurrentSource(getCurrentSource());
        mWidgetSourceListAdapter.notifyDataSetChanged();
        mWidgetBackgroundAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current source.
     * @return currentSource : Current source.
     */
    public int getCurrentSource() {
        TraceLog.entryLog();
        int currentSource = Constants.SourceType.RADIO_FM;
        if (isAllViewsInitialized()) {
            SourceStateInfo sourceState = mSourceSelectionPresenter.getCurrentSourceState();
            if (sourceState != null) {
                currentSource = sourceState.getSourceType();
                int activeSource = sourceState.getSourceType();
                if (mSourceSelectionPresenter.isLastProjectionSource(activeSource)) {
                    if (mSourceSelectionPresenter.getConnectionStatus(activeSource)
                            == Constants.ConnectionStatus.DISCONNECTED) {
                        currentSource = Constants.SourceType.NONE;
                    }
                }
                loadSourcePage(currentSource);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetSourceSelectionFragment getCurrentSource sourceState");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getCurrentSource Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_GET_CRNT_SRC);
        }
        TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
        TraceLog.exitLog();
        return currentSource;
    }

    /**
     * @brief Method to update source selection view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            SourceStateInfo sourceState = mSourceSelectionPresenter.getCurrentSourceState();
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                loadSourcePage(currentSource);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetSourceSelectionFragment updateView sourceState");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateView Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_UPDATE_VIEW);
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
        resetSourceItemBackground();
        TraceLog.log(Log.INFO, TAG, "activeSource " + activeSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_LOAD_SRC_PAGE, activeSource);
        if (isAllViewsInitialized()) {
            Button activeBtnSource = mSourceItemList.stream()
                    .filter((source) -> source.getId() == activeSource)
                    .findFirst()
                    .orElse(null);
            if (activeBtnSource != null) {
                activeBtnSource.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_bt_selected_fg_text_color_1));
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_LOAD_SRC_PAGE);
        }
        //Update visual feedback of connected and disconnected sources
        int usb1ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB1);
        handleDeviceConnect(Constants.SourceType.USB1, usb1ConnectStatus, activeSource);
        int usb2ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB2);
        handleDeviceConnect(Constants.SourceType.USB2, usb2ConnectStatus, activeSource);
        int btOneConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.BTA);
        handleDeviceConnect(Constants.SourceType.BTA, btOneConnectStatus, activeSource);
        //handleDeviceConnect(Constants.SourceType.BT2, Constants.ConnectionStatus.DISCONNECTED);
        int auxConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.AUX);
        handleDeviceConnect(Constants.SourceType.AUX, auxConnectStatus, activeSource);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the usb connection update.
     * @param sourceType : source type.
     * @param connectStatus : connection status.
     */
    private void handleDeviceConnect(int sourceType, int connectStatus, int activeSource) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            TraceLog.log(Log.DEBUG, TAG, "sourceType : " + sourceType + "connectStatus : " + connectStatus);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_HANDLE_DEV_CONN_DEV_TYPE_CONN_STATUS,
                    new Integer[]{sourceType, connectStatus});
            int colorId = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_silver);
            // BT source always enabled even if source is not connected
            if (sourceType == Constants.SourceType.BTA) {
                colorId = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_base);
            }
            if (activeSource == sourceType) {
                colorId = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_selected);
            }

            Button activeBtnSource = mSourceItemList.stream()
                    .filter((source) -> source.getId() == sourceType)
                    .findFirst()
                    .orElse(null);

            if (activeBtnSource != null) {
                if (mSourceSelectionPresenter.isLastProjectionSource(activeSource)) {
                    if (mSourceSelectionPresenter.getConnectionStatus(activeSource)
                            == Constants.ConnectionStatus.CONNECTED) {
                        activeBtnSource.setBackgroundColor(MediaUtils.getColorResource(getContext(),
                                hmi.common.resources.R.color.color_selected));
                    }
                } else {
                    activeBtnSource.setTextColor(getContext().getResources().getColor(colorId, null));
                }
                if (Constants.SourceType.NONE == sourceType) {
                    activeBtnSource.setEnabled(false);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetSourceSelectionFragment handleDeviceConnect activeBtnSource");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_HANDLE_DEV_CONNECT);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset button background.
     */
    private void resetSourceItemBackground() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            for (Button button : mSourceItemList) {
                int colorId = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_silver);
                // BT source always enabled even if source is not connected
                if (button.getId() == Constants.SourceType.BTA) {
                    colorId = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_base);
                }

                button.setTextColor(colorId);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_RESET_SRC_ITM_BG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Recycler view onclick listener.
     * @param position : Selected item position.
     */
    @Override
    public void onWidgetSourceChange(int position) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            int selectedButtonId = position;
            int selectedSource = Constants.SourceType.NONE;
            switch (selectedButtonId) {
                case Constants.SourceType.RADIO_FM:
                    selectedSource = Constants.SourceType.RADIO_FM;
                    break;
                case Constants.SourceType.RADIO_AM:
                    selectedSource = Constants.SourceType.RADIO_AM;
                    break;
                case Constants.SourceType.DAB:
                    selectedSource = Constants.SourceType.DAB;
                    break;
                case Constants.SourceType.USB1:
                    selectedSource = Constants.SourceType.USB1;
                    break;
                case Constants.SourceType.USB2:
                    selectedSource = Constants.SourceType.USB2;
                    break;
                case Constants.SourceType.BTA:
                    selectedSource = Constants.SourceType.BTA;
                    break;
                case Constants.SourceType.AUX:
                    selectedSource = Constants.SourceType.AUX;
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    selectedSource = Constants.SourceType.SIRIUS_XM;
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    selectedSource = Constants.SourceType.CP_PROJECTION;
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    selectedSource = Constants.SourceType.AA_PROJECTION;
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    selectedSource = Constants.SourceType.CL_PROJECTION;
                    break;
                case Constants.SourceType.ALEXA:
                    selectedSource = Constants.SourceType.ALEXA;
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Click not handled");
                    break;
            }
            TraceLog.log(Log.INFO, TAG, "selectedSource : " + selectedSource);

            if (selectedSource != Constants.SourceType.NONE) {
                //Request source change only if selected source is not current source.
                //Otherwise only switch the tab to playing
                if (selectedSource == Constants.SourceType.BTA && mEmergencyCallStatus
                        == Constants.EPhoneCallStatus.STARTED) {
                    mSourceSelectionPresenter.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
                } else {
                    SourceStateInfo sourceState = mSourceSelectionPresenter.getCurrentSourceState();
                    if (sourceState != null) {
                        updatePlayingTab(true);
                        int currentSource = sourceState.getSourceType();
                        TraceLog.log(Log.DEBUG, TAG, "currentSource : " + currentSource
                                + "selectedSource : " + selectedSource);
                        mLogUtility.info(MediaHmiLogIds
                                        .MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ON_SRC_CHNG_CRNT_SRC_SELECTD_SRC,
                                new Integer[]{currentSource, selectedSource});
                        if (mRadioPlaybackControlPresenter.getSeekProgress()) {
                            mRadioPlaybackControlPresenter.cancelSeek();
                            mSourceSelectionPresenter.setSeekProgress(false);
                        }
                        if (selectedSource != currentSource) {
                            int connectionStatus = mSourceSelectionPresenter.getConnectionStatus(selectedSource);
                            int projectionType = mSourceSelectionPresenter.getProjectionType(selectedSource);
                            if ((selectedSource == Constants.SourceType.USB1
                                    || selectedSource == Constants.SourceType.USB2)
                                    && connectionStatus == Constants.ConnectionStatus.CONNECTED
                                    && projectionType != Constants.ProjectionType.NONE) {
                                sendFunctionNotAvailablePopupMessage(selectedSource);
                            } else {
                                if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                        != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                                    mSourceChange = true;
                                    mSourceSelectionPresenter.switchSource(selectedSource);
                                } else {
                                    mSourceSelectionPresenter.showKeySenseEntertainmentMutePopup();
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Selected source and current source same");
                            if (mSourceSelectionPresenter.isLastProjectionSource(selectedSource)) {
                                if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                        != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                                    mSourceSelectionPresenter.switchSource(selectedSource);
                                } else {
                                    mSourceSelectionPresenter.showKeySenseEntertainmentMutePopup();
                                }
                            }
                            MediaWidgetFragment fragment = (MediaWidgetFragment)
                                    getParentFragment();
                            fragment.switchPage(PAGE_NOWPLAY);
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaWidgetSourceSelectionFragment onWidgetSourceChange sourceState");
                    }
                }
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "onWidgetSourceChange Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_WIDGET_SOURCE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send projection function not available popup.
     * @param selectedSource : selected source.
     */
    private void sendFunctionNotAvailablePopupMessage(int selectedSource) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(BUNDLE_WIDGET_SOURCE, selectedSource);
        MediaUtils.getWidgetProjectionPopup(getContext(), bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of playing TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            MediaWidgetFragment sourceFragment = (MediaWidgetFragment) getParentFragment();
            if (sourceFragment != null) {
                sourceFragment.updatePlayingTab(enablePlayingTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "SourceFragment not initialized");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetSourceSelectionFragment updatePlayingTab sourceFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updatePlayingTab Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_UPDATE_PYING_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to update the mWidgetSourceListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (mWidgetSourceListAdapter != null && isAllViewsInitialized()) {
            mWidgetSourceListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized: " + mIsAllViewsInitialized);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return boolean to check whether view is created or not.
     * @return boolean : status of view creation
     */
    private boolean isAllViewsInitialized() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isAdded(): " + isAdded());
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized(): " + mIsAllViewsInitialized);
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }

    /**
     * @brief Method to reset button for projection device.
     * @param source : source
     * @param projectionType : projection type
     */
    private void resetSourceItemForProjection(int source, int projectionType, int connectionStatus) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            TraceLog.log(Log.INFO, TAG, "Connection type: " + projectionType);
            TraceLog.log(Log.INFO, TAG, "Source : " + source);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_RESET_SRC_ITM_FOR_PROJ_TYPE_SRC,
                    new Integer[]{projectionType, source});
            if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                updateDisconnectedProjectionSource(source);
            } else if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                addConnectedProjectionSource(source);
            } else {
                TraceLog.log(Log.INFO, TAG, "resetSourceItemForProjection invalid connectionStatus");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_RESET_SRC_ITM_FOR_PROJ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update projection connection state in adapter.
     * @param source : source.
     */
    private void addConnectedProjectionSource(int source) {
        TraceLog.entryLog();
        if (source == Constants.SourceType.USB1
            || source == Constants.SourceType.USB2) {
            mWidgetSourceListAdapter.notifyDataSetChanged();
        } else if ((source == Constants.SourceType.CP_PROJECTION
                || source == Constants.SourceType.AA_PROJECTION
                || source == Constants.SourceType.CL_PROJECTION)
                && !mCurrentSourceOrder.contains(source)) {
            int index = Constants.INDEX_ZERO;
            if (source != Constants.SourceType.CP_PROJECTION) {
                index = MediaUtils.getProjectionSourceIndex(source,
                        new ArrayList<>(mCurrentSourceOrder), new ArrayList<>(mSourceOrder));
                if (index > mCurrentSourceOrder.size() || index < Constants.INDEX_ZERO) {
                    index = mCurrentSourceOrder.size() - MediaConstants.DIGIT_ONE;
                }
            }
            mCurrentSourceOrder.add(index, source);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_ADD_PRJ_SRC,
                    "addProjectionSource:index" + index + "sources:" + mCurrentSourceOrder.toArray().toString());
            mSwitchSource = true;
            if (!mScreensizeTpOSmall) {
                scrollSourceArray();
            } else {
                mSourcePageCount = MediaConstants.CONST_ZERO;
                scrollSmallSourceArray();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "addConnectedProjectionSource Event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update disconnected source information.
     * @param source : source.
     */
    private void updateDisconnectedProjectionSource(int source) {
        TraceLog.entryLog();
        updatePlayingTab(true);
        if (source == Constants.SourceType.CP_PROJECTION
            || source == Constants.SourceType.AA_PROJECTION
            || source == Constants.SourceType.CL_PROJECTION) {
            TraceLog.log(TAG, "mCurrentSourceOrder: " + mCurrentSourceOrder.toString());
            if (mCurrentSourceOrder.contains(source)) {
                int pos = mCurrentSourceOrder.indexOf(source);
                mCurrentSourceOrder.remove(pos);
                mSwitchSource = !mSwitchSource;
                if (!mScreensizeTpOSmall) {
                    scrollSourceArray();
                } else {
                    mSourcePageCount = MediaConstants.CONST_ZERO;
                    scrollSmallSourceArray();
                }
            }
        } else if (source == Constants.SourceType.USB1
                || source == Constants.SourceType.USB2) {
            mWidgetSourceListAdapter.notifyDataSetChanged();
        } else {
            TraceLog.log(Log.INFO, TAG, "updateDisconnectedProjectionSource: source not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the projection active icon for usb and bt
     **/
    private void updateProjectionDevices() {
        TraceLog.entryLog();
        int usb1ProjectionType = mSourceSelectionPresenter
                .getProjectionType(Constants.SourceType.USB1);
        if (usb1ProjectionType != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB1, usb1ProjectionType,
                    mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB1));
        }
        int usb2ProjectionType = mSourceSelectionPresenter
                .getProjectionType(Constants.SourceType.USB2);
        if (usb2ProjectionType != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB2, usb2ProjectionType,
                    mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB2));
        }
        resetSourceItemForProjection(Constants.SourceType.CP_PROJECTION, Constants.ProjectionType.APPLE_CARPLAY,
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.CP_PROJECTION));
        resetSourceItemForProjection(Constants.SourceType.AA_PROJECTION, Constants.ProjectionType.ANDROID_AUTO,
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.AA_PROJECTION));
        resetSourceItemForProjection(Constants.SourceType.CL_PROJECTION, Constants.ProjectionType.BAIDU_CARLIFE,
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.CL_PROJECTION));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the connection status of sources.
     **/
    private void updateConnectionStatus() {
        TraceLog.entryLog();

        int usb1ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB1);
        updateSourceState(Constants.SourceType.USB1, usb1ConnectStatus);

        int usb2ConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.USB2);
        updateSourceState(Constants.SourceType.USB2, usb2ConnectStatus);

        int auxConnectStatus =
                mSourceSelectionPresenter.getConnectionStatus(Constants.SourceType.AUX);
        updateSourceState(Constants.SourceType.AUX, auxConnectStatus);
        boolean alexaAuthState = mSourceSelectionPresenter.isAlexaLinked();
        if (mWidgetSourceListAdapter != null) {
            mWidgetSourceListAdapter.enableSource(Constants.SourceType.ALEXA, alexaAuthState);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the connection status of sources to adapter.
     * @param sourceType : Source type of the connected device.
     * @param connectionStatus : Connection status of the connected source.
     */
    private void updateSourceState(int sourceType, int connectionStatus) {

        if (mWidgetSourceListAdapter != null) {
            mWidgetSourceListAdapter.enableSource(sourceType,
                    Constants.ConnectionStatus.CONNECTED == connectionStatus);
        }
    }

    /**
     * @brief Function to notify dab presence changed
     * @param currentSourceOrder : original source order in media
     * @return List Integer : updated source order after checking CP source
     */
    private List<Integer> updateSourceOrder(List<Integer> currentSourceOrder) {
        TraceLog.entryLog();
        if (currentSourceOrder != null && currentSourceOrder.contains(Constants.SourceType.CP_PROJECTION)) {
            int pos = currentSourceOrder.indexOf(Constants.SourceType.CP_PROJECTION);
            if (pos != Constants.INDEX_ZERO) {
                currentSourceOrder.remove(pos);
                currentSourceOrder.add(Constants.INDEX_ZERO, Constants.SourceType.CP_PROJECTION);
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_UPDT_SRC_ORDER, "updateSourceOrder pos:"
                    + pos + "sources:" + currentSourceOrder.toArray().toString());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "updateSourceOrder currentSourceOrder is null or there is no CP source");
        }
        TraceLog.exitLog();
        return currentSourceOrder;
    }
}
