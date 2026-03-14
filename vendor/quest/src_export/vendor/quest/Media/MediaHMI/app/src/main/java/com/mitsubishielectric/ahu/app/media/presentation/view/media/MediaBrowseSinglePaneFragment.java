/**
 * @file        MediaBrowseSinglePaneFragment.java
 * @brief       This file contains the implementation of the media browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowseCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Stack;

/**
 * @brief Implementation for MediaBrowseSinglePaneFragment class.
 *        MediaBrowseSinglePaneFragment contains the implementations
 *        required to fulfill the fragments of MediaBrowse.
 */
public class MediaBrowseSinglePaneFragment extends MediaBrowseFragment implements IBrowseCategoryView,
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
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to keep the folder browsing level
     */
    private int mBrowseLevel;

    /**
     * Variable to keep BT browse list completion status.
     */
    private boolean mBtBrowseListCompletionStatus;

    /**
     * Variable to store IBrowseCategoryPresenter object.
     */
    private IBrowseCategoryPresenter mBrowseCategoryPresenter;

    /**
     * String to store search keyword.
     */
    @Nullable private String mSearchKeyword;

    /**
     * Variable to handle top activity name.
     */
    private int mTopActivity = Constants.INVALID_VALUE;

    /**
     * @brief MediaBrowseSinglePaneFragment constructor
     */
    public MediaBrowseSinglePaneFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaBrowseSinglePaneFragment.class.getSimpleName());
        mBtBrowseListCompletionStatus = MediaConstants.CONST_TRUE;
        mBrowseCategoryPresenter = new BrowseCategoryPresenterImpl(this);
        initBaseFragment(mBrowseCategoryPresenter);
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
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_media_browse_single_pane, container, false);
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
                            "MediaBrowseSinglePaneFragment backPressed selectedBrowseContext");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "selectedBrowseCategoryinfo is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseSinglePaneFragment backPressed selectedBrowseCategoryInfo");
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
        if (isAdded()) {
            addBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "backPressedFromPartitionList Fragment not attached");
        }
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
     */
    @Override
    public void setBtBrowseListCompletionStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds
                .MEDIA_HMI_MEDIA_BROWSE_SNGLE_FRAG_SET_BRW_CMP_STS, status);
        mBtBrowseListCompletionStatus = status;
        if (!mBtBrowseListCompletionStatus) {
            new Handler().post(() -> {
                addBrowseListView(Constants.CONST_TRUE);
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
                if (mActiveBrowseCategoryInfo != null
                        && mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                        != Constants.BrowseListType.BROWSE_SEARCH
                        && browseDirection == Constants.BrowsingType.BACKWARD_BROWSING) {
                    mBrowseLevel--;
                }
                //Set the new context as the active category browse info
                mActiveBrowseCategoryInfo = browseCategoryInfo;

                //Increment browse level and update breadcrumb only when browsing forward
                //Also reset the last scroll position when browsing forward
                if (browseDirection == Constants.BrowsingType.FORWARD_BROWSING) {
                    if (browseCategoryInfo.isBackTrackNeeded()
                            && mActiveBrowseCategoryInfo.getBrowseContext().getListType()
                                    != Constants.BrowseListType.BROWSE_SEARCH) {
                        mBrowseLevel++;
                        mActiveBrowseCategoryInfo.setBrowseLevel(mBrowseLevel);
                    }
                    mActiveBrowseCategoryInfo.setLastScrollPosition(MediaConstants.INDEX_ZERO);
                }

                //Updating browse level
                mActiveBrowseCategoryInfo.setBrowseLevel(mBrowseLevel);
                //Add browse list view for the newly selected category

                if (mActiveBrowseCategoryInfo.isBackTrackNeeded()) {
                    addBrowseListView(Constants.CONST_FALSE);
                } else {
                    mActiveBrowseCategoryInfo.setIsBackTrackNeeded(true);
                    TraceLog.log(Log.INFO, TAG, "setting back track info for clear search.");
                }

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseSinglePaneFragment selectCategory browseCategoryInfo");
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
        }
        TraceLog.exitLog();
        return lastScrollPosition;
    }

    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mFragmentLog.logOnPause();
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear bta browse and switch to playing tab when indexing progress is NOT_AVAILABLE.
     */
    public void clearBtaBrowse() {
        TraceLog.entryLog();
        if (isAdded()) {
            addBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "clearBtaBrowse Fragment not attached");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method update media browse view
     */
    private void updateView() {
        TraceLog.entryLog();
        addBrowseCategoryView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse category view
     */
    private void addBrowseCategoryView() {
        TraceLog.entryLog();
        //Invalid item received. Switch to parent category
        if (isAdded()) {
            mBrowseCategoryInfoStack.clear();
            mActiveBrowseCategoryInfo = null;
            mBrowseLevel = MediaConstants.CONST_ZERO;
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mBrowseCategoryFragment = new BrowseCategoryFragment();
            fragmentTransaction.replace(R.id.linear_layout_media_browse_single_pane_container,
                    mBrowseCategoryFragment).commitAllowingStateLoss();
            //visible tab
            if (mBrowseCategoryPresenter != null && mBrowseCategoryPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                    && mBrowseCategoryPresenter.getAppActiveStatus()
                    == MediaConstants.ActiveTag.ACTIVE) {
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse list view
     * @param isResubscribeBrowse : status for browse resubscribe
     */
    private void addBrowseListView(boolean isResubscribeBrowse) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "isResubscribeBrowse :" + isResubscribeBrowse);
            mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_MEDIA_SINGLE_PANE_BROWSE_FRAG_ADD_BROWSE_LST_VIEW,
                    isResubscribeBrowse);
            mMediaBrowseListFragment = new MediaBrowseListFragment();
            Bundle listArgBundle = new Bundle();
            listArgBundle.putBoolean(MediaConstants.BUNDLE_BROWSE_LIST_RESUBSCRIBE_STATUS,
                    isResubscribeBrowse);
            mMediaBrowseListFragment.setArguments(listArgBundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_media_browse_single_pane_container,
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
            fragmentTransaction.replace(R.id.linear_layout_media_browse_single_pane_container,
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
        TraceLog.log(Log.INFO, TAG, "MediaBrowseSinglePaneFragment onPageSelected");
        if (isAdded()) {
            if (mBrowseCategoryPresenter != null && !mBtBrowseListCompletionStatus
                    && mMediaBrowseListFragment != null) {
                mBtBrowseListCompletionStatus = MediaConstants.CONST_TRUE;
                SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
                if (sourceStateInfo != null && sourceStateInfo
                        .getSourceType() == Constants.SourceType.BTA) {
                    mMediaBrowseListFragment.updateBrowseList();
                }
            }
            if (mMediaBrowseListFragment != null) {
                mMediaBrowseListFragment.onPageSelected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseSinglePaneFragment onPageUnSelected");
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
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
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
    }

    /**
     * @brief Method to set search keyword.
     * @param searchKeyword : searched keyword.
     */
    @Override
    public void setSearchKeyword(String searchKeyword) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "BrowseSinglepane setSearchKeyword : " + searchKeyword);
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
            TraceLog.log(Log.INFO, TAG, "BrowseMultipane getSearchKeyword : fragment not attached");
        }
        TraceLog.log(Log.INFO, TAG, "BrowseSinglepane getSearchKeyword : " + searchKeyword);
        TraceLog.exitLog();
        return searchKeyword;
    }
}