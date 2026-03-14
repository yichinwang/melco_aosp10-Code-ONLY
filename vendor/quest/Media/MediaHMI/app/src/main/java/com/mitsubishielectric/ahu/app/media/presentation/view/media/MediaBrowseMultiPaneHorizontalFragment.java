/**
 * @file        MediaBrowseMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of the media browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jithin J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowseCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * @brief Implementation for MediaBrowseMultiPaneHorizontalFragment class.
 *        MediaBrowseMultiPaneHorizontalFragment contains the implementations
 *        required to fulfill the fragments of MediaBrowse.
 */
public class MediaBrowseMultiPaneHorizontalFragment extends MediaBrowseFragment implements IBrowseCategoryView,
        IBasePager {

    /**
     * String to store name of tag
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to keep the current active browse category context.
     */
    @Nullable
    private BrowseCategoryInfo mActiveBrowseCategoryInfo;

    /**
     * Variable to keep object of BrowseCategoryFragment
     */
    private BrowseCategoryFragment mBrowseCategoryFragment;

    /**
     * Variable to keep object of MediaBrowseListFragment
     */
    private MediaBrowseListFragment mMediaBrowseListFragment;

    /**
     * Holds the current browse category context list.
     */
    private Stack<BrowseCategoryInfo> mBrowseCategoryInfoStack = new Stack<>();

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep the folder browsing level
     */
    private int mBrowseLevel;

    /**
     * Variable to keep the last index of Bank Scroller
     */
    private int mLastIndex = MediaConstants.INVALID_POSITION;

    /**
     * Variable to check whether update for browse required or not.
     */
    private boolean mIsUpdateBrowse = MediaConstants.CONST_FALSE;

    /**
     * Variable to keep Context.
     */
    private Context mContext;

    /**
     * Variable to keep Bank Scroller instance.
     */
    private BankScroller mBankScrollerFragment;

    /**
     * Variable to store IBrowseCategoryPresenter object.
     */
    private IBrowseCategoryPresenter mBrowseCategoryPresenter;

    /**
     * Container for the BrowseCategoryView fragment.
     */
    private LinearLayout mBrowseBankScrollView;

    /**
     * Container for the ParentBrowseCategoryView fragment.
     */
    private LinearLayout mParentBrowseBankScrollView;

    /**
     * View for the top margin.
     */
    private View mView;

    /**
     * Variable to keep BT browse list completion status.
     */
    private boolean mBtBrowseListCompletionStatus;

    /**
     * String to store search keyword.
     */
    @Nullable private String mSearchKeyword;

    /**
     * Variable to handle top activity name.
     */
    private int mTopActivity = Constants.INVALID_VALUE;

    /**
     * @brief MediaBrowseMultiPaneHorizontalFragment constructor
     */
    public MediaBrowseMultiPaneHorizontalFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mBrowseCategoryPresenter = new BrowseCategoryPresenterImpl(this);
        initBaseFragment(mBrowseCategoryPresenter);
        mBtBrowseListCompletionStatus = MediaConstants.CONST_TRUE;
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater :           object of LayoutInflater
     * @param container :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ONCREATEVIEW);
        View view = inflater.inflate(R.layout.fragment_media_browse_multi_pane_horizontal, container, false);
        mContext = view.getContext();
        mBrowseBankScrollView  = view.findViewById(
                R.id.linear_layout_media_browse_multi_pane_horizontal_container_left);
        mParentBrowseBankScrollView = view.findViewById(
                R.id.parent_linear_layout_media_browse_multi_pane_horizontal_container_left);
        mView = view.findViewById(R.id.view_multipane);
        updateView();
        return view;
    }

    /**
     * @brief Function called when back button is clicked
     */
    @Override
    public void backPressed() {
        TraceLog.entryLog();
        if (mActiveBrowseCategoryInfo != null && isAdded()) {
            BrowseCategoryInfo selectedBrowseCategoryInfo = null;
            while (!mBrowseCategoryInfoStack.isEmpty()) {
                BrowseCategoryInfo browseCategoryInfo = mBrowseCategoryInfoStack.pop();
                if (browseCategoryInfo != null) {
                    selectedBrowseCategoryInfo = browseCategoryInfo;
                    break;
                }
            }
            if (selectedBrowseCategoryInfo != null) {
                TraceLog.log(Log.INFO, TAG, "selectedBrowseCategoryInfo : "
                        + selectedBrowseCategoryInfo.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_FRAG_BACK_PRESSED_SELECTED_BROWSE_CAT_INFO,
                        selectedBrowseCategoryInfo.getBrowseTitle());
                BrowseContext browseContext = selectedBrowseCategoryInfo.getBrowseContext();
                if (browseContext != null) {
                    browseContext.setBrowsingType(Constants.BrowsingType.BACKWARD_BROWSING);
                    selectCategory(selectedBrowseCategoryInfo,
                            Constants.BrowsingType.BACKWARD_BROWSING);
                } else {
                    TraceLog.log(Log.INFO, TAG, "selectedBrowseContext is null");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaBrowseMultiPaneHorizontalFragment backPressed selectedBrowseContext");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "selectedBrowseCategory info is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseMultiPaneHorizontalFragment backPressed selectedBrowseCategoryInfo");
                addBrowseCategoryView();
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "Select active category again");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called to clear bta search when back button is clicked.
     */
    @Override
    public void clearBtaSearch() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (!mBrowseCategoryInfoStack.isEmpty()) {
                mBrowseCategoryInfoStack.clear();
            }
            addBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "clearBtaSearch Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear bta browse during indexing event.
     * @param indexingEventTrigger : indexing event triggered from status
     */
    public void clearBtaBrowse(int indexingEventTrigger) {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_MULTI_HORI_FRAG_CLR_BTA_BRW,
                    indexingEventTrigger);
            if (mBrowseCategoryPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                    && mBrowseCategoryPresenter.getAppActiveStatus()
                    == MediaConstants.ActiveTag.ACTIVE) {
                if (indexingEventTrigger == Constants.IndexingEventTrigger.BT_UID_CHANGE) {
                    addBrowseCategoryView();
                } else {
                    switchTabToPlaying();
                }
            }
            if ((indexingEventTrigger != Constants.IndexingEventTrigger.BT_UID_CHANGE)
                    || (indexingEventTrigger == Constants.IndexingEventTrigger.BT_UID_CHANGE
                    && mBrowseCategoryPresenter.getCurrentFragment()
                    != MediaConstants.FragmentsTag.BROWSE_FRAGMENT)) {
                new Handler().post(new Runnable() {
                    @Override
                    public void run() {
                        setUpdateBrowseStatus(MediaConstants.CONST_TRUE);
                    }
                });
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "clearBtaBrowse Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load initial browse screen
     */
    public void loadBrowseInitialScreen() {
        TraceLog.entryLog();
        if (isAdded()) {
            addBrowseCategoryView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set UpdateBrowseStatus in case of BTA.
     * @param status : status of browse update.
     */
    public void setUpdateBrowseStatus(boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            mIsUpdateBrowse = status;
            BrowseCategoryInfo browseCategoryInfo = getActiveBrowseCategoryInfo();
            if (browseCategoryInfo != null) {
                browseCategoryInfo.setBrowseLevel(Constants.DEFAULT_INT_VALUE_ONE);
            }
            addBrowseListView(Constants.CONST_FALSE, Constants.CONST_FALSE);
            //Highlight folder category
            if (mBankScrollerFragment != null && mBankScrollerFragment.isAdded()) {
                mBankScrollerFragment.setBankButtonSelected(MediaConstants.INDEX_ZERO);
                mLastIndex = MediaConstants.INDEX_ZERO;
            }
            TraceLog.log(Log.INFO, TAG, "setUpdateBrowseStatus :" + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_SET_UPDATE_STATUS, status);
        } else {
            TraceLog.log(Log.INFO, TAG, "setUpdateBrowseStatus Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when back button is clicked.
     * @param partition : partition count
     */
    @Override
    public void backPressedFromTopFolder(int partition) {
        if (isAdded()) {
            showPartitionFolderList(partition);
        } else {
            TraceLog.log(Log.INFO, TAG, "backPressedFromTopFolder Fragment not attached");
        }
    }

    /**
     * @brief Function called when back button is clicked from partition list.
     */
    @Override
    public void backPressedFromPartitionList() {
        TraceLog.entryLog();
        if (isAdded()) {
            addBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "backPressedFromPartitionList Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display partition folder list
     * @param partitionCount : partition count
     */
    @Override
    public void showPartitionFolderList(int partitionCount) {
        TraceLog.entryLog();
        if (isAdded()) {
            addBrowsePartitionListView(partitionCount);
        } else {
            TraceLog.log(Log.INFO, TAG, "showPartitionFolderList Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display browse category view.
     */
    @Override
    public void showBrowseCategoryView() {
        TraceLog.entryLog();
        if (isAdded()) {
            addBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "showBrowseCategoryView Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set BT browse list completion status.
     * @param status : browse list completion status
     */
    @Override
    public void setBtBrowseListCompletionStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setBtBrowseListCompletionStatus " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_FRAG_SET_BRW_COMP_STS,
                status);
        mBtBrowseListCompletionStatus = status;
        if (!mBtBrowseListCompletionStatus) {
            new Handler().post(() -> {
                addBrowseListView(Constants.CONST_TRUE, Constants.CONST_FALSE);
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set a browse category
     * @param browseCategoryInfo : selected category browse info
     * @param browseDirection : browsing direction
     */
    @Override
    public void selectCategory(BrowseCategoryInfo browseCategoryInfo, int browseDirection) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (browseCategoryInfo != null) {
                TraceLog.log(Log.INFO, TAG, "browseCategoryInfo :"
                        + browseCategoryInfo.toString());
                TraceLog.log(Log.INFO, TAG, "browseDirection :" + browseDirection);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_FRAG_SELECT_CAT_BROWSE_CAT_INFO,
                        browseCategoryInfo.getBrowseTitle());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_FRAG_SELECT_CAT_BROWSE_DIRECTION,
                        browseDirection);
                //Push current active context to Category Browse Info stack
                if (mActiveBrowseCategoryInfo != null
                        && mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                        != Constants.BrowseListType.BROWSE_SEARCH
                        && browseDirection == Constants.BrowsingType.FORWARD_BROWSING) {
                    //CACDF-13431
                    if (browseCategoryInfo.isBackTrackNeeded()) {
                        mBrowseCategoryInfoStack.push(mActiveBrowseCategoryInfo);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "selectCategory:skipping activeBrowseInfo "
                                + "from pushing to mBrowseCategoryInfoStack");
                    }
                }

                //Decrement browse level
                int sourceType = mBrowseCategoryPresenter.getCurrentSourceState().getSourceType();
                if (mActiveBrowseCategoryInfo != null
                        && mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                        != Constants.BrowseListType.BROWSE_SEARCH
                        && browseDirection == Constants.BrowsingType.BACKWARD_BROWSING) {
                    mBrowseLevel--;
                }
                //Set the new context as the active category browse info
                mActiveBrowseCategoryInfo = browseCategoryInfo;

                //Increment browse level and update breadcrumb only when browsing forward
                if (mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                        != Constants.BrowseListType.BROWSE_SEARCH
                        && browseDirection == Constants.BrowsingType.FORWARD_BROWSING
                        && browseCategoryInfo.isBackTrackNeeded()) {
                    mBrowseLevel++;
                }

                //Reset the last scroll position when browsing forward
                if (browseDirection == Constants.BrowsingType.FORWARD_BROWSING
                        && browseCategoryInfo.isBackTrackNeeded()) {
                    mActiveBrowseCategoryInfo.setLastScrollPosition(MediaConstants.INDEX_ZERO);
                }

                //Updating browse level
                mActiveBrowseCategoryInfo.setBrowseLevel(mBrowseLevel);
                //Add browse list view for the newly selected category
                if (mActiveBrowseCategoryInfo.isBackTrackNeeded()) {
                    int usbDeviceType
                            = mBrowseCategoryPresenter.getConnectedDeviceType(sourceType);
                    boolean isExitBrowse = Constants.CONST_FALSE;
                    if ((mActiveBrowseCategoryInfo.getBrowseContext().getItemId()
                            == String.valueOf(MediaConstants.ITEM_INVALID))
                            && (mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                            != Constants.BrowseListType.BROWSE_SEARCH)) {
                        if ((sourceType == Constants.SourceType.BTA
                                && browseDirection == Constants.BrowsingType.FORWARD_BROWSING)
                                || (usbDeviceType == Constants.DeviceType.IPOD
                                || sourceType == Constants.SourceType.CP_PROJECTION)) {
                            isExitBrowse = Constants.CONST_TRUE;
                        }
                    }
                    addBrowseListView(Constants.CONST_FALSE, isExitBrowse);
                } else {
                    mActiveBrowseCategoryInfo.setIsBackTrackNeeded(true);
                    TraceLog.log(Log.INFO, TAG, "setting back track info for clear search.");
                }

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseMultiPaneHorizontalFragment selectCategory browseCategoryInfo");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_BROWSE_FRAG_NOT_ATTACHED_SELECT_CAT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active browse context
     * @return BrowseContext : Active browse context
     */
    @Nullable
    @Override
    public BrowseCategoryInfo getActiveBrowseCategoryInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mActiveBrowseCategoryInfo;
    }

    /**
     * @brief Method to get parent browse category type
     * @return int : Parent browse category type
     */
    @Override
    public int getParentBrowseCategoryType() {
        TraceLog.entryLog();
        int parentBrowseCategoryType = Constants.BrowseCategory.BROWSE_DEFAULT;
        if (isAdded() && mBrowseCategoryInfoStack != null
                && mBrowseCategoryInfoStack.size() != MediaConstants.CONST_ZERO) {
            parentBrowseCategoryType = mBrowseCategoryInfoStack.get(MediaConstants.INDEX_ZERO)
                    .getBrowseContext().getCategoryType();
        } else {
            TraceLog.log(Log.INFO, TAG, "getParentBrowseCategoryType Fragment not attached");
        }
        TraceLog.exitLog();
        return parentBrowseCategoryType;
    }

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    @Override
    public int getLastBrowseScrollPosition() {
        TraceLog.entryLog();
        int lastScrollPosition = MediaConstants.INDEX_ZERO;
        if (isAdded() && mActiveBrowseCategoryInfo != null) {
            lastScrollPosition = mActiveBrowseCategoryInfo.getLastScrollPosition();
        } else {
            TraceLog.log(Log.INFO, TAG, "getLastBrowseScrollPosition Fragment not attached");
        }
        TraceLog.exitLog();
        return lastScrollPosition;
    }

    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set last scroll position
     * @param position : last scroll position
     */
    @Override
    public void setLastBrowseScrollPosition(int position) {
        TraceLog.entryLog();
        if (isAdded() && mActiveBrowseCategoryInfo != null) {
            mActiveBrowseCategoryInfo.setLastScrollPosition(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch tab to playing screen after song selection
     */
    @Override
    public void switchTabToPlaying() {
        TraceLog.entryLog();
        if (isAdded()) {
            switchTab(MediaConstants.TabIndex.PLAYING);
            TraceLog.log(Log.INFO, TAG, "switchTabToPlaying");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_SWITCH_TO_PLAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "switchTabToPlaying Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update media browse view
     */
    private void updateView() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_UPDATEVIEW);
        addBrowseCategoryView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse category view
     */
    private void addBrowseCategoryView() {
        TraceLog.entryLog();
        mBrowseBankScrollView.setVisibility(View.VISIBLE);
        //Invalid item received. Switch to parent category
        mBrowseCategoryInfoStack.clear();
        mActiveBrowseCategoryInfo = null;
        //mBrowseLevel = MediaConstants.CONST_ZERO;
        List<Integer> browseCategoryList = mBrowseCategoryPresenter.getAvailableBrowsingCategory();
        FragmentManager fragmentManager = getChildFragmentManager();
        if (browseCategoryList != null && isAdded()) {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mBankScrollerFragment = BankScroller.getInstance(getCategoryList(
                    browseCategoryList), "app_grp_vtl_arr_bt_bg",
                    "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg");
            fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_horizontal_container_left,
                    mBankScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mBankScrollerFragment.setClickListener(new BankScroller.ItemClickListener() {
                @Override
                public void onItemClick(String item) {

                }

                @Override
                public void onItemClick(String item, int index) {
                    if (browseCategoryList != null && !mIsUpdateBrowse) {
                        if (browseCategoryList.size() > 0) {
                            int listIndex = browseCategoryList.get(index);
                            if (listIndex != mLastIndex
                                    || mActiveBrowseCategoryInfo == null
                                    || mBrowseCategoryInfoStack.isEmpty()) {
                                onBankScrollItemClick(listIndex);
                                mLastIndex = listIndex;
                            } else {
                                TraceLog.log(Log.INFO, TAG, "listIndex : " + mLastIndex + " listIndex"
                                        + "mActiveBrowseCategoryInfo : " + mActiveBrowseCategoryInfo
                                        + "mBrowseCategoryInfoStack : " + mBrowseCategoryInfoStack.isEmpty());
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, "selectedindex : " + index);
                        }
                    }
                }
            });
            TraceLog.log(Log.INFO, TAG, "mLastIndex :" + mLastIndex);
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ADD_BROWSE_CAT_LAST_INDEX, mLastIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse list view
     * @param isResubscribeBrowse : status for browse resubscribe
     * @param isExitBrowse : exitbrowse status
     */
    private void addBrowseListView(boolean isResubscribeBrowse, boolean isExitBrowse) {
        TraceLog.entryLog();
        //setDefaultActiveCategory();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "isResubscribeBrowse :" + isResubscribeBrowse
                    + "mIsUpdateBrowse" + mIsUpdateBrowse + "isExitBrowse :" + isExitBrowse);
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ADD_BROWSE_LST_VIEW,
                    "lstview:isResubscribeBrowse :" + isResubscribeBrowse
                            + "lstView:mIsUpdateBrowse" + mIsUpdateBrowse + "isExitBrowse :" + isExitBrowse);
            mMediaBrowseListFragment = new MediaBrowseListFragment();
            Bundle listArgBundle = new Bundle();
            listArgBundle.putBoolean(MediaConstants.BUNDLE_BROWSE_LIST_UPDATE_STATUS, mIsUpdateBrowse);
            listArgBundle.putBoolean(MediaConstants.BUNDLE_BROWSE_LIST_RESUBSCRIBE_STATUS, isResubscribeBrowse);
            listArgBundle.putBoolean(MediaConstants.BUNDLE_BROWSE_LIST_EXIT_BROWSE_STATUS, isExitBrowse);
            mMediaBrowseListFragment.setArguments(listArgBundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_horizontal_container_right,
                    mMediaBrowseListFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse list view
     * @param partitionCount : partition count
     */
    private void addBrowsePartitionListView(int partitionCount) {
        TraceLog.entryLog();
        if (isAdded()) {
            mBrowseLevel = MediaConstants.CONST_ZERO;
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.BUNDLE_PARTITION_COUNT, partitionCount);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            BrowsePartitionListFragment browsePartitionListFragment = new BrowsePartitionListFragment();
            browsePartitionListFragment.setArguments(bundle);
            fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_horizontal_container_right,
                    browsePartitionListFragment);
            fragmentTransaction.commitAllowingStateLoss();

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
            if (sourceStateInfo != null) {
                int sourceType = sourceStateInfo.getSourceType();
                if (mIsUpdateBrowse) {
                    mIsUpdateBrowse = false;
                    mBtBrowseListCompletionStatus = Constants.CONST_TRUE;
                    if (sourceType == Constants.SourceType.BTA) {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mLastIndex = MediaConstants.INVALID_POSITION;
                                mBrowseCategoryPresenter.exitBrowse();
                                addBrowseCategoryView();
                            }
                        }, MediaConstants.DELAY_TO_LOAD_BROWSE_LIST);
                    }
                } else if (!mBtBrowseListCompletionStatus && mMediaBrowseListFragment != null) {
                    mBtBrowseListCompletionStatus = MediaConstants.CONST_TRUE;
                    if (sourceType == Constants.SourceType.BTA) {
                        mMediaBrowseListFragment.updateBrowseList();
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment else case not handled");
                }
            }
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);

            if (mMediaBrowseListFragment != null) {
                mMediaBrowseListFragment.onPageSelected();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseMultiPaneHorizontalFragment onPageUnSelected");
        if (isAdded()) {
            if (mBrowseCategoryFragment != null) {
                mBrowseCategoryFragment.removeCursorVisibility();
            }
            if (mMediaBrowseListFragment != null) {
                mMediaBrowseListFragment.onPageUnSelected();
            }
        }
        if (isAdded() && mMediaBrowseListFragment != null) {
            mMediaBrowseListFragment.updateKeyboardVisibility();
        }
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mBrowseCategoryFragment != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.remove(mBrowseCategoryFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }
        if (mMediaBrowseListFragment != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.remove(mMediaBrowseListFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }

        mMediaBrowseListFragment = null;
        mBankScrollerFragment = null;


    }

    /**
     * @brief Method to get category list.
     * @param browseCategoryList : category list
     * @return category list : list of category
     */
    private ArrayList<String> getCategoryList(List<Integer> browseCategoryList) {
        ArrayList<String> categoryList = new ArrayList<String>();
        int size = browseCategoryList.size();
        for (int i = 0; i < size; i++) {
            categoryList.add(getBrowseCategoryText(browseCategoryList.get(i)));
        }
        return categoryList;
    }

    /**
     * @brief  Method to get browse Category text.
     * @param  browseCategory : BrowseCategory.
     * @return string : Browse category text.
     */
    private String getBrowseCategoryText(int browseCategory) {
        TraceLog.entryLog();
        String browseCategoryText;
        switch (browseCategory) {
            case Constants.BrowseCategory.BROWSE_TRACKS:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_tracks);
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_songs);
                break;
            case Constants.BrowseCategory.BROWSE_ARTIST:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_artist);
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_album);
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_genre);
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_folder);
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_playlist);
                break;
            case Constants.BrowseCategory.BROWSE_COMPOSER:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_composer);
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_audiobook);
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_podcast);
                break;
            case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                browseCategoryText = Integer.toString(hmi.common.resources.R.string
                        .media_textview_browse_category_musicradio);
                break;
            default:
                browseCategoryText = null;
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_ADAPTER_TEXT_INVALD_CAT);
                break;
        }
        TraceLog.exitLog();
        return browseCategoryText;
    }

    /**
     * @brief  Method to get browse Category text.
     * @param  browseCategory : BrowseCategory.
     * @return string : Browse category text.
     */
    private String getBrowseCategoryTitle(int browseCategory) {
        TraceLog.entryLog();
        String browseCategoryText;
        switch (browseCategory) {
            case Constants.BrowseCategory.BROWSE_TRACKS:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_tracks);
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_songs);
                break;
            case Constants.BrowseCategory.BROWSE_ARTIST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_artist);
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_album);
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_genre);
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_folder);
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_playlist);
                break;
            case Constants.BrowseCategory.BROWSE_COMPOSER:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_composer);
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_audiobook);
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_podcast);
                break;
            case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_musicradio);
                break;
            default:
                browseCategoryText = null;
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_ADAPTER_TEXT_INVALD_CAT);
                break;
        }
        TraceLog.exitLog();
        return browseCategoryText;
    }

    /**
     * @brief Method handles the browse category item click
     * @param categoryType : browse category type
     */
    private void onBankScrollItemClick(int categoryType) {
        TraceLog.entryLog();
        mBrowseCategoryInfoStack.clear();
        mActiveBrowseCategoryInfo = null;
        mBrowseLevel = MediaConstants.CONST_ZERO;
        SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            if (sourceType == Constants.SourceType.BTA) {
                mBrowseCategoryPresenter.exitBrowse();
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_SRC_TYPE, sourceType);
            if (sourceType == Constants.SourceType.USB1 || sourceType == Constants.SourceType.USB2
                    || sourceType == Constants.SourceType.BTA || sourceType == Constants.SourceType.CP_PROJECTION) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_CAT_TYPE, categoryType);
                if (mContext != null) {
                    if (mBrowseCategoryPresenter.getAvailableBrowsingCategory()
                            .contains(categoryType)) {
                        int partitionCount = mBrowseCategoryPresenter.getRootFolderListSize();
                        if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER
                                && partitionCount > MediaConstants.SIZE_ONE) {
                            showPartitionFolderList(partitionCount);
                        } else {
                            BrowseContext browseContext = new BrowseContext();
                            browseContext.setCategoryType(categoryType);
                            browseContext.setItemId(String.valueOf(MediaConstants.ITEM_INVALID));
                            browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
                            BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(browseContext);
                            browseCategoryInfo.setBrowseTitle(getBrowseCategoryTitle(categoryType));
                            browseCategoryInfo.setIsBackTrackNeeded(true);
                            selectCategory(browseCategoryInfo,
                                    Constants.BrowsingType.FORWARD_BROWSING);
                        }
                    } else {
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_INVALID_CATEGORY_TYPE,
                                categoryType);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "BrowseCategoryFragment onBrowseCategoryItemClick mMediaBrowseFragment");
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseCategoryFragment onBrowseCategoryItemClick SourceStateInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide BankscrollLayout
     * @param showHide : Flag to show/hide the layout
     */
    public void showHideBankScroll(boolean showHide) {
        TraceLog.entryLog();
        if (isAdded() && mParentBrowseBankScrollView != null) {
            int visibility = (showHide ? View.VISIBLE : View.GONE);
            mParentBrowseBankScrollView.setVisibility(visibility);
            if (mView != null) {
                mView.setVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity)  {
        TraceLog.entryLog();
        if (isAdded() && topActivity != null) {
            SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
            boolean isBtSource = Constants.CONST_FALSE;
            if (sourceStateInfo != null) {
                int sourceType = sourceStateInfo.getSourceType();
                isBtSource = sourceType == Constants.SourceType.BTA;
            }
            boolean isLastScreenMediaApp = ((mTopActivity == Constants.INVALID_VALUE)
                    || (mTopActivity == Constants.ScreenName.MEDIA
                    && mBrowseCategoryPresenter.getTopActivity() != mTopActivity));
            if (!topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME)
                    && (!isBtSource || isLastScreenMediaApp)) {
                addBrowseCategoryView();
            }
            mTopActivity = mBrowseCategoryPresenter.getTopActivity();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set search keyword.
     * @param searchKeyword : searched keyword.
     */
    @Override
    public void setSearchKeyword(String searchKeyword) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "BrowseMultipane setSearchKeyword : " + searchKeyword);
        if (isAdded()) {
            mSearchKeyword = searchKeyword;
        } else {
            TraceLog.log(Log.INFO, TAG, "BrowseMultipane setSearchKeyword : fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get search keyword.
     * @return searchKeyword : searched keyword.
     */
    @Override
    public String getSearchKeyword() {
        TraceLog.entryLog();
        String searchKeyword = null;
        if (isAdded()) {
            searchKeyword = mSearchKeyword;
        } else {
            TraceLog.log(Log.INFO, TAG, "BrowseMultipane setSearchKeyword : fragment not attached");
        }
        TraceLog.log(Log.INFO, TAG, "BrowseMultipane getSearchKeyword : " + searchKeyword);
        TraceLog.exitLog();
        return searchKeyword;
    }
}
