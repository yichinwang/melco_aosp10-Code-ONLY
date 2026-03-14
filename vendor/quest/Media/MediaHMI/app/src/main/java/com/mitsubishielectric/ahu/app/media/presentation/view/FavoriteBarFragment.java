/**
 * @file        FavoriteBarFragment.java
 * @brief       This file contains the implementation of Favorite bar fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.FavoriteBarPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IFavoriteBarPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;



/**
 * @brief Implementation for FavoriteBarFragment class.
 *        FavoriteBarFragment class contains the implementations for switching
 *        media source from shortcut and it also extends MediaBaseFragment class.
 */
public class FavoriteBarFragment extends MediaBaseFragment implements IFavoriteBarView,
        View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Holds the current favorites list.
     */
    private List<Integer> mCurrentFavorites;
    /**
     * Linear layout of the favorite image one.
     */
    private LinearLayout mFavoriteOneLinearLayout;
    /**
     * Linear layout of the favorite image two.
     */
    private LinearLayout mFavoriteTwoLinearLayout;
    /**
     * Linear layout of the favorite image three.
     */
    private LinearLayout mFavoriteThreeLinearLayout;
    /**
     * Linear layout of the favorite image four.
     */
    private LinearLayout mFavoriteFourLinearLayout;
    /**
     * View of the favorite image one.
     */
    private ImageView mFavoriteOneImg;
    /**
     * View of the favorite image two.
     */
    private ImageView mFavoriteTwoImg;
    /**
     * View of the favorite image three.
     */
    private ImageView mFavoriteThreeImg;
    /**
     * View of the favorite image three.
     */
    private ImageView mFavoriteFourImg;

    /**
     * Interface for Media Favorite bar presenter
     */
    private IFavoriteBarPresenter mFavoriteBarPresenter;
    /**
     * Variable to hold current context.
     */
    private Context mContext;

    /**
     * To indicate source switch request send to service
     */
    private boolean mIsSourceSwitchRequested = false;

    /**
     * Variable to hold select source band.
     */
    private int mSelectedSource;

    /**
     * Variable to hold the fast seek stop status.
     */
    private boolean mIsFastSeekStop = false;

    /**
     * Variable to hold the favorite bar click status.
     */
    private boolean mIsFavoriteBarSelected = false;

    /**
     * Variable to store source selection pause state
     */
    private boolean mIsFavoriteBarOnPause = false;

    /**
     * Holds value auth state
     */
    private boolean mAuthState = false;

    /**
     * To indicate whether drag and drop should be enabled or not.
     */
    private boolean mIsDdStateRestricted;
    /**
     * To store layouts of favorite items in 8.4 and 10.1.
     */
    private LinearLayout[] mFavArray;

    /**
     * To store image view of favorites
     */
    private ImageView[] mFavImgArray;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable to store the Emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to store keysense mute.
     */
    private int mKeySenseMuteStatus = Constants.MuteState.OFF;

    /**
     * @brief Constructor for FavoriteBar fragment
     */
    public FavoriteBarFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                FavoriteBarFragment.class.getSimpleName());
        mFavoriteBarPresenter = new FavoriteBarPresenterImpl(this);
        initBaseFragment(mFavoriteBarPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater :           object of LayoutInflater
     * @param container :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_favorite_bar, container, false);
        mContext = view.getContext();
        int[] favOrder = mFavoriteBarPresenter.getFavoriteBarContent();
        mCurrentFavorites = Arrays.stream(favOrder).boxed().collect(Collectors.toList());
        mFavoriteOneLinearLayout = view.findViewById(R.id.linear_layout_image_fav_item1);
        mFavoriteOneLinearLayout.setOnClickListener(this);
        mFavoriteOneImg = view.findViewById(R.id.image_fav_item1);
        mFavoriteTwoLinearLayout = view.findViewById(R.id.linear_layout_image_fav_item2);
        mFavoriteTwoLinearLayout.setOnClickListener(this);
        mFavoriteTwoImg = view.findViewById(R.id.image_fav_item2);
        mFavoriteThreeLinearLayout = view.findViewById(R.id.linear_layout_image_fav_item3);
        mFavoriteThreeLinearLayout.setOnClickListener(this);
        mFavoriteThreeImg = view.findViewById(R.id.image_fav_item3);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mFavoriteFourLinearLayout = view.findViewById(R.id.linear_layout_image_fav_item4);
            mFavoriteFourLinearLayout.setOnClickListener(this);
            mFavoriteFourImg = view.findViewById(R.id.image_fav_item4);
            mFavArray = new LinearLayout[]{
                mFavoriteOneLinearLayout,
                mFavoriteTwoLinearLayout,
                mFavoriteThreeLinearLayout,
                mFavoriteFourLinearLayout,
            };
            mFavImgArray = new ImageView[]{
                mFavoriteOneImg,
                mFavoriteTwoImg,
                mFavoriteThreeImg,
                mFavoriteFourImg,
            };
        } else if (MediaUtils.isTenPointTwoFive(mContext) || MediaUtils.isSeven(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mFavArray = new LinearLayout[]{
                mFavoriteOneLinearLayout,
                mFavoriteTwoLinearLayout,
                mFavoriteThreeLinearLayout,
            };
            mFavImgArray = new ImageView[]{
                mFavoriteOneImg,
                mFavoriteTwoImg,
                mFavoriteThreeImg,
            };
        } else {
            TraceLog.log(Log.WARN, TAG, "onCreateView screenSize is not eight point four");
        }
        mContext = view.getContext();
        mEmergencyCallStatus = mFavoriteBarPresenter.getEmergencyCallStatus();
        SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
        if (MediaUtils.isSeven(mContext)) {
            mKeySenseMuteStatus = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
            TraceLog.log(Log.INFO, TAG, "FBF onCreateView mKeySenseMuteStatus: " + mKeySenseMuteStatus);
        }
        loadFavoriteBar(sourceState);

        mJudgementType = mFavoriteBarPresenter.getJudgementType();
        //get judgement status from DDControl according to judgement type.
        int state = mFavoriteBarPresenter.getJudgementState(mJudgementType);
        mIsDdStateRestricted = (state == Constants.JudgmentState.RESTRICTED);

        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting Onclick listener for widgets
     * @param view : object of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();

        int selectedButtonId = view.getId();
        int selectedSource = Constants.SourceType.NONE;
        if (selectedButtonId == R.id.linear_layout_image_fav_item1) {
            selectedSource = getSourceType(mCurrentFavorites.get(
                    MediaConstants.FavoriteBarIndex.ZERO));
        } else if (selectedButtonId == R.id.linear_layout_image_fav_item2) {
            selectedSource = getSourceType(mCurrentFavorites.get(
                    MediaConstants.FavoriteBarIndex.ONE));

        } else if (selectedButtonId == R.id.linear_layout_image_fav_item3) {
            selectedSource = getSourceType(mCurrentFavorites.get(
                    MediaConstants.FavoriteBarIndex.TWO));
        } else {
            TraceLog.log(Log.ERROR, TAG, "Click not handled");
        }
        if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))
                && selectedButtonId == R.id.linear_layout_image_fav_item4) {
            if (mCurrentFavorites.size() > MediaConstants.FavoriteBarIndex.THREE) {
                selectedSource = getSourceType(mCurrentFavorites.get(
                        MediaConstants.FavoriteBarIndex.THREE));
            } else {
                TraceLog.log(Log.ERROR, TAG, "mCurrentFavorites size is out of bound");
            }

        } else {
            TraceLog.log(Log.WARN, TAG, "onClick screenSize is not eight point four");
        }

        TraceLog.log(Log.INFO, TAG, "selectedSource :" + selectedSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_SELECTED_SRC, selectedSource);
        mFavoriteBarPresenter.setSelectedSource(selectedSource);
        if (selectedSource != Constants.SourceType.NONE) {
            if (mKeySenseMuteStatus == Constants.MuteState.ON) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                mFavoriteBarPresenter.setLowestIndexPreset(true);
                mIsFavoriteBarSelected = true;
                if (mFavoriteBarPresenter.getSeekProgress()) {
                    mIsFastSeekStop = false;
                    mFavoriteBarPresenter.cancelSeek();
                } else if (mFavoriteBarPresenter.getFastSeekScrollStatus()) {
                    mIsFastSeekStop = true;
                    mFavoriteBarPresenter.cancelTuneScan();
                } else {
                    TraceLog.log(Log.ERROR, TAG, "Seek or Fast seek not performed.");
                }
                //Request source change only if selected source is not current source.
                //Otherwise only switch the tab to playing
                SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
                if (sourceState != null) {
                    int currentSource = sourceState.getSourceType();
                    TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_CRNT_SRC, currentSource);
                    int projectionType = mFavoriteBarPresenter.getProjectionType(selectedSource);
                    TraceLog.log(Log.INFO, TAG, "projection Type : " + projectionType);
                    boolean isProjectionSource = mFavoriteBarPresenter.isProjectionSupportedSource(selectedSource);
                    if (isProjectionSource
                            && projectionType != Constants.ProjectionType.NONE) {
                        TraceLog.log(Log.INFO, TAG, "Invoke showProjection");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SHOW_PROJECTION,
                                selectedSource);
                        performProjectionSourceAction(selectedSource, currentSource);
                    } else if (selectedSource != currentSource) {
                        if (selectedSource == Constants.SourceType.BTA && mEmergencyCallStatus
                                == Constants.EPhoneCallStatus.STARTED) {
                            mFavoriteBarPresenter.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
                        } else {
                            mFavoriteBarPresenter.switchSource(selectedSource);
                            mIsSourceSwitchRequested = true;
                        }
                    } else {
                        performSelectedSourceAction(selectedSource, isProjectionSource);
                    }
                    playConfirmationTone(selectedSource);
                } else {
                    TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "FavoriteBarFragment onClick sourceState");
                }
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "Empty Source click on view :" + view);
            mFavoriteBarPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                    .CONFIRMATION_TONE_2);
            TraceLog.log(Log.INFO, TAG, "Empty Source CONFIRMATION_TONE_2");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform selected source action.
     * @param selectedSource : selected source.
     * @param currentSource : current source.
     */
    private void performProjectionSourceAction(int selectedSource, int currentSource) {
        TraceLog.entryLog();
        int connectionStatus = mFavoriteBarPresenter.getConnectionStatus(selectedSource);
        int projectionType = mFavoriteBarPresenter.getProjectionType(selectedSource);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                && (selectedSource != Constants.SourceType.USB1
                && selectedSource != Constants.SourceType.USB2)) {
            if (projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                mFavoriteBarPresenter.showProjection();
            } else if (selectedSource == currentSource) {
                performSelectedSourceAction(selectedSource, MediaConstants.CONST_TRUE);
            } else {
                mFavoriteBarPresenter.switchSource(selectedSource);
            }
        } else if (selectedSource != currentSource) {
            if ((selectedSource == Constants.SourceType.USB1
                    || selectedSource == Constants.SourceType.USB2)
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED
                    && projectionType
                    != Constants.ProjectionType.NONE) {
                MediaLiveModelImpl.getInstance().handleFunctionNotAvailablePopup(selectedSource);
                mFavoriteBarPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            } else if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED)  {
                mFavoriteBarPresenter.changeAudioSource(selectedSource);
            } else {
                TraceLog.log(Log.WARN, TAG, "performActiveSourceActions : Event not handled");
            }
        } else {
            performSelectedSourceAction(selectedSource, MediaConstants.CONST_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform already selected source actions.
     * @param selectedSource : selected source.
     * @param isProjectionSource : condition to check if projection source.
     */
    private void performSelectedSourceAction(int selectedSource, boolean isProjectionSource) {
        MediaLiveModelImpl.getInstance().handleProjectionSourcePopup(selectedSource);
        if (selectedSource == Constants.SourceType.BTA) {
            int btConnStatus = mFavoriteBarPresenter.getConnectionStatus(
                    Constants.SourceType.BTA);
            int currentActivity = mFavoriteBarPresenter.getTopActivity();
            TraceLog.log(Log.INFO, TAG, "btConnStatus" + btConnStatus
                    + "mCurrentActivity" + currentActivity + "mIsFavoriteBarOnPause" + mIsFavoriteBarOnPause);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CONNECTION_STATUS,
                    new Integer[] {btConnStatus, currentActivity});
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CURRENT_FAV_BAR_PAUSE,
                    mIsFavoriteBarOnPause);
            if (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                mFavoriteBarPresenter.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
            } else if (!mIsFavoriteBarOnPause && currentActivity == Constants.ScreenName.MEDIA
                    && btConnStatus == Constants.ConnectionStatus.DISCONNECTED
                    && mFavoriteBarPresenter.isBtPairedDeviceAvailable()) {
                MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
            } else if (!mIsDdStateRestricted) {
                handleBtConnection(btConnStatus, currentActivity);
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsDdStateRestricted-->" + mIsDdStateRestricted
                        + "mEmergencyCallStatus-->" + mEmergencyCallStatus);
            }
        } else {
            if (isProjectionSource
                    && mFavoriteBarPresenter.isLastProjectionSource(selectedSource)) {
                TraceLog.log(Log.INFO, TAG, "performSelectedSourceAction : Switching to Source : " + selectedSource);
                mFavoriteBarPresenter.switchSource(selectedSource);
            }
            TraceLog.log(Log.INFO, TAG, "performSelectedSourceAction : Source is not BT");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_SRC_NOT_BT);
        }
        mIsFavoriteBarSelected = false;
    }

    /**
     * @brief Method for notify source change
     * @param sourceStateInfo : source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded() && sourceStateInfo != null) {
            new Handler().post(() -> {
                loadFavoriteBar(sourceStateInfo);
            });
            if (mIsSourceSwitchRequested || MediaMainActivity.getSourceSwitchIntentReceived()) {
                if ((sourceStateInfo.getSourceType()
                        == Constants.SourceType.BTA)) {
                    int btConnStatus = mFavoriteBarPresenter.getConnectionStatus(
                            Constants.SourceType.BTA);
                    int currentActivity = mFavoriteBarPresenter.getTopActivity();
                    TraceLog.log(Log.INFO, TAG, "btConnStatus" + btConnStatus + "mIsDdStateRestricted"
                            + mIsDdStateRestricted + "mCurrentActivity" + currentActivity
                            + "mIsFavoriteBarOnPause" + mIsFavoriteBarOnPause);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CONNECTION_STATUS,
                            new Integer[]{btConnStatus, currentActivity});
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CURRENT_FAV_BAR_PAUSE,
                            mIsFavoriteBarOnPause);
                    if (!mIsFavoriteBarOnPause && currentActivity == Constants.ScreenName.MEDIA
                            && btConnStatus == Constants.ConnectionStatus.DISCONNECTED
                            && mFavoriteBarPresenter.isBtPairedDeviceAvailable()) {
                        MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
                    } else if (!mIsDdStateRestricted) {
                        handleBtConnection(btConnStatus, currentActivity);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange bt else case not handled");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Source is not BT");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_SRC_STATE_CHNG_SRC_NOT_BT);
                }
                mIsSourceSwitchRequested = false;
                MediaMainActivity.setSourceSwitchIntentReceived(MediaConstants.CONST_FALSE);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "onNotifySourceStateChange : Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */

    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged judgementType : "
                + judgementType);
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged state : " + restrictionState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_DD_STATE_CHNGD_JUDGMENT_TYPE_RESTRICT_STATE,
                new Integer[]{judgementType, restrictionState});
        if (judgementType == mJudgementType) {
            mIsDdStateRestricted = (restrictionState == Constants.JudgmentState.RESTRICTED);
            if (mIsDdStateRestricted) {
                hideBtPopup();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Judgement type is other than 1 and 4");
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
        if (updateStatus != Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED) {
            int[] favOrder = mFavoriteBarPresenter.getFavoriteBarContent();
            mCurrentFavorites = Arrays.stream(favOrder).boxed().collect(Collectors.toList());
            SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
            loadFavoriteBar(sourceState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status
     * @param sourceStateInfo : object of SourceStateInfo
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify favorite change
     * @param favoriteOrder : Favorite order
     */
    @Override
    public void onNotifyFavoriteChange(int[] favoriteOrder) {
        TraceLog.entryLog();
        if (isAdded()) {
            mCurrentFavorites = Arrays.stream(favoriteOrder).boxed().collect(Collectors.toList());
            SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
            loadFavoriteBar(sourceState);
        } else {
            TraceLog.log(Log.ERROR, TAG, "Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_FAV_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify device connect
     * @param deviceConnectInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
            if (deviceConnectInfo != null && sourceState != null) {
                int connectedSourceType = deviceConnectInfo.getSourceType();
                int connectionStatus = deviceConnectInfo.getConnectionStatus();
                int currentSource = sourceState.getSourceType();
                handleDeviceConnectionChange(connectedSourceType, connectionStatus, currentSource);
                if (currentSource == Constants.SourceType.BTA && connectionStatus == Constants
                        .ConnectionStatus.CONNECTED) {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                } else {
                    TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection Source is not BT");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_DEV_CONN_SRC_NOT_BT);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "sourceState or deviceConnectInfo is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "FavoriteBarFragment onNotifyDeviceConnection deviceConnectInfo,sourceState");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_DEV_CONN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify keySense mute change.
     * @param muteStatus : muteStatus.
     */
    @Override
    public void onNotifyKeySenseMuteChanged(int muteStatus) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            TraceLog.log(Log.INFO, TAG, "FBF onNotifyKeySenseMuteChanged: " + muteStatus);
            mKeySenseMuteStatus = muteStatus;
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Handles the device connection status change event.
     * @param sourceType : Device whose connection status changed.
     * @param status : Status of the device.
     * @param currentSource : Current active source.
     */
    public void handleDeviceConnectionChange(int sourceType, int status, int currentSource) {
        TraceLog.entryLog();
        if (isAdded()) {
            int id;
            int favIndex = mCurrentFavorites.indexOf(sourceType);
            if (favIndex != MediaConstants.INVALID_POSITION) {
                switch (favIndex) {
                    case MediaConstants.CONST_ZERO:
                        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                                || MediaUtils.isTenPointOneP(mContext)) {
                            id = mFavoriteOneLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteOneImg);
                        } else if (MediaUtils.isEightPointFour(mContext)
                                || MediaUtils.isTenPointOneL(mContext)) {
                            id = mFavoriteOneLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteOneImg,
                                    mFavoriteOneLinearLayout);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "handleDeviceConnectionChange "
                                    + "FAV_INDEX_ZERO unexpected screen size");
                        }
                        break;
                    case MediaConstants.CONST_ONE:
                        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                                || MediaUtils.isTenPointOneP(mContext)) {
                            id = mFavoriteTwoLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteTwoImg);
                        } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                            id = mFavoriteTwoLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteTwoImg,
                                    mFavoriteTwoLinearLayout);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "handleDeviceConnectionChange "
                                    + "FAV_INDEX_ONE unexpected screen size");
                        }
                        break;
                    case MediaConstants.CONST_TWO:
                        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                                || MediaUtils.isTenPointOneP(mContext)) {
                            id = mFavoriteThreeLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteThreeImg);
                        } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                            id = mFavoriteThreeLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteThreeImg,
                                    mFavoriteThreeLinearLayout);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "handleDeviceConnectionChange "
                                    + "FAV_INDEX_TWO unexpected screen size");
                        }
                        break;
                    case MediaConstants.CONST_THREE:
                        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                            id = mFavoriteFourLinearLayout.getId();
                            loadFavoriteBarItems(id, sourceType, currentSource, mFavoriteFourImg,
                                    mFavoriteFourLinearLayout);
                        }
                        break;
                    default:
                        TraceLog.log(Log.ERROR, TAG, "Invalid source index");
                        break;
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the BT connection and disconnection trigger.
     */
    private void handleBtConnection(int connectionStatus, int currentActivity) {
        TraceLog.entryLog();
        if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED && !mIsFavoriteBarOnPause
                && currentActivity == Constants.ScreenName.MEDIA) {
            setBtConnectionPopup();
        } else if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
        } else {
            TraceLog.log(Log.INFO, TAG, "No change");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Loads the favorite bar shortcut layout.
     * @param sourceState : Current source state.
     */
    private void loadFavoriteBar(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        if (sourceState != null) {
            int favBarItem1 = mCurrentFavorites.get(MediaConstants.FavoriteBarIndex.ZERO);
            int favBarItem2 = mCurrentFavorites.get(MediaConstants.FavoriteBarIndex.ONE);
            int favBarItem3 = mCurrentFavorites.get(MediaConstants.FavoriteBarIndex.TWO);
            int currentSource = sourceState.getSourceType();
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                int id1 = mFavoriteOneLinearLayout.getId();
                int id2 = mFavoriteTwoLinearLayout.getId();
                int id3 = mFavoriteThreeLinearLayout.getId();
                loadFavoriteBarItems(id1, favBarItem1, currentSource, mFavoriteOneImg);
                loadFavoriteBarItems(id2, favBarItem2, currentSource, mFavoriteTwoImg);
                loadFavoriteBarItems(id3, favBarItem3, currentSource, mFavoriteThreeImg);
            }
            if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                int id4 = mFavoriteFourLinearLayout.getId();
                int favBarItem4 = Constants.SourceType.NONE;
                if (mCurrentFavorites.size() > MediaConstants.FavoriteBarIndex.THREE) {
                    favBarItem4 = mCurrentFavorites.get(MediaConstants.FavoriteBarIndex.THREE);
                } else {
                    TraceLog.log(Log.WARN, TAG, "mCurrentFavorites is out of bound");
                }
                loadFavoriteBarItems(id4, favBarItem4, currentSource, mFavoriteFourImg, mFavoriteFourLinearLayout);
                int id1 = mFavoriteOneLinearLayout.getId();
                int id2 = mFavoriteTwoLinearLayout.getId();
                int id3 = mFavoriteThreeLinearLayout.getId();
                loadFavoriteBarItems(id1, favBarItem1, currentSource, mFavoriteOneImg, mFavoriteOneLinearLayout);
                loadFavoriteBarItems(id2, favBarItem2, currentSource, mFavoriteTwoImg, mFavoriteTwoLinearLayout);
                loadFavoriteBarItems(id3, favBarItem3, currentSource, mFavoriteThreeImg, mFavoriteThreeLinearLayout);
            } else {
                TraceLog.log(Log.ERROR, TAG, "loadFavoriteBar screenSize is not eight point four");
            }
            mFavoriteBarPresenter.setSelectedSource(currentSource);
            TraceLog.log(Log.INFO, TAG, "mCurrentFavorites:" + mCurrentFavorites.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_LOAD_CRNT_FAVORITES, mCurrentFavorites.toString());
            if (currentSource == Constants.SourceType.RADIO_AM
                    || currentSource == Constants.SourceType.RADIO_FM) {
                mIsFastSeekStop = false;
            } else {
                mIsFastSeekStop = true;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "SourceStateInfo is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FavoriteBarFragment loadFavoriteBar sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Loads the favorite bar shortcut items.
     * @param favoriteSource : Source in the favorite item.
     * @param currentSource :  Current active source.
     * @param imageFavorite :    View of the favorite item.
     */
    private void loadFavoriteBarItems(int id, int favoriteSource, int currentSource, ImageView imageFavorite) {
        TraceLog.entryLog();
        if (imageFavorite != null) {
            if (favoriteSource != MediaConstants.ITEM_INVALID) {
                ((LinearLayout) imageFavorite.getParent()).setClickable(true);
                int deviceType = mFavoriteBarPresenter.getConnectedDeviceType(favoriteSource);
                currentSource = mFavoriteBarPresenter.getCurrentSourceState().getSourceType();
                int connectionStatus = mFavoriteBarPresenter.getConnectionStatus(favoriteSource);
                int projectionType = Constants.ProjectionType.NONE;
                boolean isAlexaLinked = mFavoriteBarPresenter.isAlexaLinked();
                if (mFavoriteBarPresenter.isProjectionSupportedSource(favoriteSource)) {
                    projectionType = mFavoriteBarPresenter.getProjectionType(favoriteSource);
                }
                int connectedStatusValue = MediaUtils.getConnectedStatusValue(favoriteSource, deviceType,
                        connectionStatus, projectionType, isAlexaLinked);
                MediaUtils.setPlayingFavSourceImageIcon(favoriteSource,
                        connectedStatusValue, deviceType, currentSource,
                        mContext, mEmergencyCallStatus, imageFavorite);
                getFavLayoutColor(id, favoriteSource, currentSource, imageFavorite);
                imageFavorite.setVisibility(View.VISIBLE);
                configureConfirmationTone(favoriteSource);
                if (favoriteSource == Constants.SourceType.SIRIUS_XM) {
                    ((LinearLayout) imageFavorite.getParent()).setBackground(MediaUtils
                            .getImageResource(mContext,
                                    hmi.common.resources.R.drawable.media_sxm_playing_shortcut_icon_bt_bg));
                } else {
                    ((LinearLayout) imageFavorite.getParent()).setBackground(MediaUtils
                            .getImageResource(mContext, hmi.common.resources.R.drawable.media_shortcut_bt_bg));
                }
            } else {
                ((LinearLayout) imageFavorite.getParent()).setClickable(false);
                ((LinearLayout) imageFavorite.getParent()).setBackground(null);
                imageFavorite.setImageDrawable(null);
                imageFavorite.setBackgroundResource(MediaConstants.CONST_ZERO);
            }
            TraceLog.log(Log.INFO, TAG, "FavoriteSource:" + favoriteSource
                    + ", CurrentSource:" + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_LOAD_FAV_BAR_ITEM,
                    new Integer[]{favoriteSource, currentSource});
        } else {
            TraceLog.log(Log.ERROR, TAG, "Favorite item view(btnFavorite) is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FavoriteBarFragment loadFavoriteBarItems btnFavorite");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Loads the favorite bar shortcut items for 8.4 and 10.1.
     * @param favoriteSource : Source in the favorite item.
     * @param currentSource :  Current active source.
     * @param imageFavorite :    View of the favorite item.
     */
    private void loadFavoriteBarItems(int id, int favoriteSource, int currentSource,
                                      ImageView imageFavorite, LinearLayout parent) {
        TraceLog.entryLog();
        if (imageFavorite != null) {
            if (favoriteSource != MediaConstants.ITEM_INVALID) {
                parent.setClickable(true);
                currentSource = mFavoriteBarPresenter.getCurrentSourceState().getSourceType();
                int deviceType = mFavoriteBarPresenter.getConnectedDeviceType(favoriteSource);
                int connectionStatus = mFavoriteBarPresenter.getConnectionStatus(favoriteSource);
                int projectionType = Constants.ProjectionType.NONE;
                boolean isAlexaLinked = mFavoriteBarPresenter.isAlexaLinked();
                if (mFavoriteBarPresenter.isProjectionSupportedSource(favoriteSource)) {
                    projectionType = mFavoriteBarPresenter.getProjectionType(favoriteSource);
                }
                int connectedStatusValue = MediaUtils.getConnectedStatusValue(favoriteSource, deviceType,
                        connectionStatus, projectionType, isAlexaLinked);
                MediaUtils.setPlayingFavSourceImageIcon(favoriteSource,
                        connectedStatusValue, deviceType, currentSource, mContext, mEmergencyCallStatus,
                        imageFavorite);
                getFavLayoutColor(id, favoriteSource, currentSource, imageFavorite);
                imageFavorite.setVisibility(View.VISIBLE);
                parent.setSoundEffectsEnabled(shouldEnableSoundEffects(favoriteSource,
                        connectionStatus));
                parent.setBackground(MediaUtils
                        .getImageResource(mContext, hmi.common.resources.R.drawable.media_shortcut_bt_bg));
                if (favoriteSource == Constants.SourceType.SIRIUS_XM) {
                    parent.setBackground(MediaUtils.getImageResource(mContext, hmi.common
                            .resources.R.drawable.media_sxm_playing_shortcut_icon_bt_bg));
                } else {
                    parent.setBackground(MediaUtils
                            .getImageResource(mContext, hmi.common.resources.R.drawable.media_shortcut_bt_bg));
                }
            } else {
                imageFavorite.setImageDrawable(null);
                removeFavLayoutColor(id);
                imageFavorite.setBackgroundResource(MediaConstants.CONST_ZERO);
                parent.setClickable(false);
                parent.setBackground(null);
            }
            TraceLog.log(Log.INFO, TAG, "FavoriteSource:" + favoriteSource
                    + ", CurrentSource:" + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_LOAD_FAV_BAR_ITEM,
                    new Integer[]{favoriteSource, currentSource});
        } else {
            TraceLog.log(Log.ERROR, TAG, "Favorite item view(btnFavorite) is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FavoriteBarFragment loadFavoriteBarItems btnFavorite");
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
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange " + authState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FAV_BAR_AUTH_STATE_CHANGE, authState);
        SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
        if (isAdded() && sourceState != null) {
            int sourceType = Constants.SourceType.ALEXA;
            int currentSource = sourceState.getSourceType();
            int connectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;
            if (authState) {
                connectionStatus = Constants.ConnectionStatus.CONNECTED;
            }
            handleDeviceConnectionChange(sourceType, connectionStatus, currentSource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get favorite source image.
     * @param sourceType : source type.
     *@return DrawableRes : source image.
     */
    @Nullable
    private Drawable getSourceImage(int sourceType) {
        TraceLog.entryLog();
        Drawable sourceImage = null;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_usb_64);
                break;
            case Constants.SourceType.BTA:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_bluetooth_64);
                break;
            case Constants.SourceType.AUX:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_auxiliary_64);
                break;
            case Constants.SourceType.RADIO_AM:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_am_64);
                break;
            case Constants.SourceType.RADIO_FM:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_fm_64);
                break;
            case Constants.SourceType.SIRIUS_XM:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_fm_64);
                break;
            case Constants.SourceType.DAB:
                sourceImage = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_dab_64);
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "favorite source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "favorite sourceImage : " + sourceImage);
        TraceLog.exitLog();
        return sourceImage;
    }

    /**
     * @brief This method is called to play confirmation tone.
     * @param selectedSource : source which is selected.
     */
    private void playConfirmationTone(int selectedSource) {
        TraceLog.entryLog();
        int connStatus = mFavoriteBarPresenter.getConnectionStatus(selectedSource);
        TraceLog.log(Log.INFO, TAG, "connection status: " + connStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_PL_CONFIRMATION_TONE_CONN_STATUS, connStatus);
        if (selectedSource == Constants.SourceType.BTA && connStatus == Constants.ConnectionStatus.CONNECTED) {
            if (mFavoriteBarPresenter.getA2dpConnectionStatus(Constants.SourceType.USB1)
                    == Constants.IpodA2DpConnectionStatus.CONNECTED
                    || mFavoriteBarPresenter.getA2dpConnectionStatus(Constants.SourceType.USB2)
                    == Constants.IpodA2DpConnectionStatus.CONNECTED
                    || mFavoriteBarPresenter.getEmergencyCallStatus()
                    == Constants.EPhoneCallStatus.STARTED) {
                mFavoriteBarPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            }
        } else {
            if (connStatus == Constants.ConnectionStatus.DISCONNECTED
                    || (selectedSource == Constants.SourceType.ALEXA
                    && !mFavoriteBarPresenter.isAlexaLinked())) {
                //If source is greyed out/disconnected, then confirmation tone is played
                mFavoriteBarPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            } else {
                TraceLog.log(Log.INFO, TAG, "Source has been connected... ");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_PL_CONFIRMATION_TONE_SRC_CONNECTED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the source type from ID.
     * @param sourceId : source id
     * @return int : Source type.
     */
    private int getSourceType(int sourceId) {
        TraceLog.log(Log.INFO, TAG, "getSourceType :" + sourceId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_GET_SRC_TYPE, sourceId);
        int selectedSource = Constants.SourceType.NONE;
        switch (sourceId) {
            case Constants.SourceType.RADIO_FM:
                mFavoriteBarPresenter.setTouchedPresetItemPosition(MediaConstants.INVALID_POSITION);
                selectedSource = Constants.SourceType.RADIO_FM;
                break;
            case Constants.SourceType.RADIO_AM:
                mFavoriteBarPresenter.setTouchedPresetItemPosition(MediaConstants.INVALID_POSITION);
                selectedSource = Constants.SourceType.RADIO_AM;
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
            case Constants.SourceType.DAB:
                selectedSource = Constants.SourceType.DAB;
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
                TraceLog.log(Log.ERROR, TAG, "Click not handled");
                break;
        }
        return selectedSource;
    }

    /**
     * @brief to set Bt connection popup
     */
    private void setBtConnectionPopup() {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BTA_CONNECTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_no_bt_connected));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_pair_bt));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_yes),
                MediaUtils.getStringResource(getContext(), hmi.common.resources.R.string.media_text_popup_no)});
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP_TIMEOUT, popupId);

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
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP_BUTTON_SELECTED,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.BTA_CONNECTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.BUTTON1) {
                        MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
                    } else {
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                    }
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : Seek status success or cancelled.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
            mFavoriteBarPresenter.setSeekProgress(false);
            TraceLog.log(Log.INFO, TAG, "result : " + result);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_ON_SEEK_COMPLETE_RESULT, result);
        }
    }

    /**
     * @brief Event to notify mixed preset tuning completed.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null && !mIsFastSeekStop) {
            mSelectedSource = mFavoriteBarPresenter.getSelectedSource();
            if (mSelectedSource != stationInfo.getBandMode()) {
                mFavoriteBarPresenter.switchSource(mSelectedSource);
            }
            mIsFavoriteBarSelected = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when the fast seek is cancelled or stopped.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        if ((result == RadioConstants.SeekResult.SEEK_RESULT_STOP || result == RadioConstants
                .SeekResult.SEEK_RESULT_CANCEL)) {
            mIsFastSeekStop = true;
            TraceLog.log(Log.INFO, TAG, "Result : " + result);
        }
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus-->" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_FAV_BAR_FRAG_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        mEmergencyCallStatus = emergencyCallStatus;
        if (isAdded() && mCurrentFavorites != null && !mCurrentFavorites.isEmpty()) {
            for (int favoriteIndex = 0; favoriteIndex < mCurrentFavorites.size(); favoriteIndex++) {
                int selectedSource = getSourceType(mCurrentFavorites.get(favoriteIndex));
                if (selectedSource == Constants.SourceType.BTA && mFavArray != null && mFavImgArray != null
                        && mFavArray.length > favoriteIndex && mFavImgArray.length > favoriteIndex) {
                    ImageView btFavoriteImgView = mFavImgArray[favoriteIndex];
                    LinearLayout btFavoriteLayout = mFavArray[favoriteIndex];
                    handleBtFavoriteOnEmergencyCall(emergencyCallStatus, btFavoriteImgView, btFavoriteLayout);
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        mIsFavoriteBarOnPause = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        mIsFavoriteBarOnPause = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Used to set colour for layout of selected source.
     * @param id : ID of layout.
     * @param favSourceType : Favorite source type.
     * @param currentSource : Current source.
     * @param imageFavorite : Favorite image drawable.
     */
    public void getFavLayoutColor(int id, int favSourceType, int currentSource, ImageView imageFavorite) {
        TraceLog.entryLog();
        for (int fav = 0; fav < mFavArray.length; fav++) {
            if (id == mFavArray[fav].getId()) {
                if (currentSource == favSourceType) {
                    if (mEmergencyCallStatus == Constants.EPhoneCallStatus.STARTED
                            && currentSource == Constants.SourceType.BTA) {
                        mFavArray[fav].setEnabled(true);
                        mFavArray[fav].setSelected(false);
                    } else {
                        mFavArray[fav].setSelected(true);
                    }
                } else {
                    mFavArray[fav].setSelected(false);
                    mFavArray[fav].setEnabled(true);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To remove layout color if no item inside particular favorite.
     * @param id : ID of layout.
     */
    public void removeFavLayoutColor(int id) {
        TraceLog.entryLog();
        for (int fav = 0; fav < mFavArray.length; fav++) {
            if (id == mFavArray[fav].getId()) {
                mFavArray[fav].setBackground(MediaUtils
                        .getImageResource(mContext, hmi.common.resources.R.drawable.media_shortcut_bt_bg));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method to set CONF2 tone for Favourite Bar items.
     * @param favoriteSource : Source item in the favourite bar.
     */
    private void configureConfirmationTone(int favoriteSource) {
        int index = MediaConstants.ITEM_INVALID;
        if (!mCurrentFavorites.isEmpty()) {
            index = mCurrentFavorites.indexOf(favoriteSource);
        }
        switch (index) {
            case MediaConstants.FavoriteBarIndex.ZERO:
                mFavoriteOneLinearLayout.setSoundEffectsEnabled(shouldEnableSoundEffects(favoriteSource,
                        mFavoriteBarPresenter.getConnectionStatus(favoriteSource)));
                break;
            case MediaConstants.FavoriteBarIndex.ONE:
                mFavoriteTwoLinearLayout.setSoundEffectsEnabled(shouldEnableSoundEffects(favoriteSource,
                        mFavoriteBarPresenter.getConnectionStatus(favoriteSource)));
                break;
            case MediaConstants.FavoriteBarIndex.TWO:
                mFavoriteThreeLinearLayout.setSoundEffectsEnabled(shouldEnableSoundEffects(favoriteSource,
                        mFavoriteBarPresenter.getConnectionStatus(favoriteSource)));
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "index not matching");
                break;
        }
    }

    /**
     * Function to handle bt favorite bar during emergency call
     * @param emergencyCallStatus : emergencyCallStatus
     * @param btFavoriteImgView : bt favotite image view
     * @param btFavoriteLayout : bt favorite layout
     */
    private void handleBtFavoriteOnEmergencyCall(int emergencyCallStatus,
                                                 ImageView btFavoriteImgView, LinearLayout btFavoriteLayout) {
        TraceLog.entryLog();
        Drawable sourceBtImage = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_source_shortcut_bluetooth_selector);
        btFavoriteImgView.setImageDrawable(sourceBtImage);
        btFavoriteImgView.setSelected(false);
        if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
            if (MediaPopupManager.getInstance()
                    .isPopupVisible(MediaConstants.MediaPopupId.BTA_CONNECTION)) {
                MediaPopupManager.getInstance()
                        .hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
            }
            btFavoriteImgView.setEnabled(false);
            btFavoriteLayout.setSelected(false);
            btFavoriteLayout.setSoundEffectsEnabled(false);
        } else {
            btFavoriteImgView.setEnabled(true);
            SourceStateInfo sourceState = mFavoriteBarPresenter.getCurrentSourceState();
            if (sourceState != null && sourceState.getSourceType() == Constants.SourceType.BTA) {
                btFavoriteLayout.setSelected(true);
            }
            btFavoriteLayout.setSoundEffectsEnabled(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to determine whether custom sound effects to be enabled or not.
     * @param favoriteSource : Source in the favorite item.
     * @param connectionStatus : Connection status of the source in favourite item
     * @return boolean : boolean indicating custom sound to be enabled or not.
     */
    private boolean shouldEnableSoundEffects(int favoriteSource, int connectionStatus) {
        boolean shouldEnableDefaultSound = MediaConstants.CONST_TRUE;
        switch (favoriteSource) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                shouldEnableDefaultSound = configToneForProjSource(favoriteSource, connectionStatus);
                break;
            case Constants.SourceType.AUX:
                shouldEnableDefaultSound = (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        ? MediaConstants.CONST_TRUE : MediaConstants.CONST_FALSE);
                break;
            case Constants.SourceType.BTA:
                shouldEnableDefaultSound = configureBtnTone(connectionStatus);
                break;
            case Constants.SourceType.ALEXA:
                shouldEnableDefaultSound = (mFavoriteBarPresenter.isAlexaLinked()
                        ? MediaConstants.CONST_TRUE : MediaConstants.CONST_FALSE);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "default case not handled!");
                break;
        }
        return shouldEnableDefaultSound;
    }

    /**
     * @brief Method to set CONF 2 tone based on button state and error.
     * @param connectionStatus : Connection status of the source
     */
    private boolean configureBtnTone(int connectionStatus) {
        TraceLog.entryLog();
        boolean canEnableSound;
        if (mFavoriteBarPresenter.getA2dpConnectionStatus(Constants.SourceType.USB1)
                == Constants.IpodA2DpConnectionStatus.CONNECTED
                || mFavoriteBarPresenter.getA2dpConnectionStatus(Constants.SourceType.USB2)
                == Constants.IpodA2DpConnectionStatus.CONNECTED
                || mFavoriteBarPresenter.getEmergencyCallStatus()
                == Constants.EPhoneCallStatus.STARTED) {
            canEnableSound = MediaConstants.CONST_FALSE;
        } else {
            canEnableSound = MediaConstants.CONST_TRUE;
        }
        TraceLog.exitLog();
        return canEnableSound;
    }

    /**
     * @brief Method to set CONF 2 tone based on button state and error.
     * @param selectedSource : selected projection source
     * @param connectionStatus : Connection status of the source
     */
    private boolean configToneForProjSource(int selectedSource, int connectionStatus) {
        TraceLog.entryLog();
        boolean canEnableSound;
        int projectionType = mFavoriteBarPresenter.getProjectionType(selectedSource);
        int deviceType = mFavoriteBarPresenter.getConnectedDeviceType(selectedSource);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (projectionType != Constants.ProjectionType.NONE
                    && (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL
                    || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                    || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA)) {
                canEnableSound = MediaConstants.CONST_FALSE;
            } else {
                canEnableSound = MediaConstants.CONST_TRUE;
            }
        } else {
            canEnableSound = MediaConstants.CONST_FALSE;
        }
        TraceLog.exitLog();
        return canEnableSound;
    }
}
