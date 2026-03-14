/**
 * @file        BrowseFragment.java
 * @brief       This is the root fragment of browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for BrowseFragment class.
 *          BrowseFragment is the base class of browse single pane and multi-pane fragment classes.
 */
public abstract class BrowseFragment extends MediaBaseFragment implements IBasePager {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store page position.
     */
    private int mPagePosition;

    /**
     * @brief BrowseFragment constructor.
     */
    public BrowseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Abstract method to update browse view
     */
    public abstract void  updateView();

    /**
     * @bried Abstract method to get the browse presenter object.
     * @return IBrowsePresenter object.
     */
    public abstract IBrowsePresenter getPresenter();

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPagePosition = bundle.getInt(PAGE_POSITION);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ON_CREATE,
                BrowseFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof MediaFragment) {
                int tabIndex = ((MediaFragment) fragment).getCurrentTabIndex();
                if (tabIndex == MediaConstants.TabIndex.BROWSE) {
                    ((MediaFragment) fragment).showHideMediaTab(visibility);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setMediaTabVisibility: Parent fragment NULL");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SWITCH_TAB, position);
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).switchTab(position);
        } else {
            TraceLog.log(Log.WARN, TAG, "switchTab Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "switchTab: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect status.
     * @param deviceConnectInfo : device connection info.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        SourceStateInfo sourceStateInfo = getPresenter().getCurrentSourceState();
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_DEV_CONNECT);
        if (isAdded() && sourceStateInfo != null) {
            int connectionStatus = deviceConnectInfo.getConnectionStatus();
            int connectedSource = deviceConnectInfo.getSourceType();
            int currentSource = sourceStateInfo.getSourceType();
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                    && connectedSource == currentSource
                    && connectedSource == Constants.SourceType.BTA) {
                updateView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set tab position to reload fragment in view pager
     */
    @Override
    public void setPagePosition(int pagePosition) {
        TraceLog.entryLog();
        mPagePosition = pagePosition;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS,
                BrowseFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the browse page position.
     * @return Integer browse page position.
     */
    @Override
    public int getPagePosition() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS,
                BrowseFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
        return mPagePosition;
    }
}