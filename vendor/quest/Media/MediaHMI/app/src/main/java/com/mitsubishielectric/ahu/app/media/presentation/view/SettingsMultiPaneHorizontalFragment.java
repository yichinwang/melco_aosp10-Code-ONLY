/**
 * @file        SettingsFragment.java
 * @brief       This file contains the implementation of settings fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.RadioSettingsFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ManageNotificationTask;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmArtistSongEmptyNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmArtistSongNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmManageNotificationsCoachingPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SettingsCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SettingsFragment class.
 */
public class SettingsMultiPaneHorizontalFragment extends SettingsFragment implements ISettingsView, IBasePager,
        SiriusxmArtistSongNotificationFragment.IArtistSongListener, SettingsCallback {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store vehicle package name.
     */
    private static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Int to store sxm tab index to default value.
     */
    private static int sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store active category id.
     */
    private int mActiveCategoryId;

    /**
     * Interface for Media Source Selection fragment.
     */
    private ISettingPresenter mSettingPresenter;

    /**
     * Variable to keep object of BalanceFadeSettingsFragment.
     */
    private BalanceFadeSettingsFragment mBalanceFadeSettingsFragment;

    /**
     * Variable to keep object of EqualizerSettingsFragment.
     */
    private EqualizerSettingsFragment mEqualizerSettingsFragment;

    /**
     * Variable to keep object of SpeedAdjustedVolFragment.
     */
    private SpeedAdjustedVolFragment mSpeedAdjustedVolFragment;

    /**
     * Variable to keep object of SurroundSoundFragment.
     */
    private SurroundSoundFragment mSurroundSoundFragment;

    /**
     * Variable to keep object of AuxVolumeOffsetSettingsFragment.
     */
    private AuxVolumeOffsetSettingsFragment mAuxVolumeOffsetSettingsFragment;

    /**
     * Variable to keep object of AutoPlayFragment.
     */
    private AutoPlayFragment mAutoPlayFragment;

    /**
     * Variable to keep object of RadioOffWithDoorFragment.
     */
    private RadioOffWithDoorFragment mRadioOffWithDoorFragment;

    /**
     * Variable to keep object of AutoRadioOnFragment.
     */
    private AutoRadioOnFragment mAutoRadioOnFragment;

    /**
     * Variable to keep object of LoudnessFragment
     */
    private LoudnessFragment mLoudnessFragment;
    /**
     * Variable to keep object of VolumeAdjustmentFragment
     */
    private VolumeAdjustmentFragment mVolumeAdjustmentFragment;

    /**
     * Variable to store last scroll position.
     */
    private int mLastScrollPosition;

    /**
     * Variable to keep object of SiriusxmSettingsListFragment.
     */
    private SiriusxmSettingsListFragment mSiriusxmSettingsListFragment;

    /**
     * Variable to keep object of SiriusxmSportsNotificationFragment.
     */
    private SiriusxmSportsNotificationFragment mSiriusxmSportsNotificationFragment;

    /**
     * Variable to keep object of SiriusxmSportsNotificationFragment.
     */
    private SiriusxmArtistSongNotificationFragment mSiriusxmArtistSongNotificationFragment;

    /**
     * Variable to keep object of SiriusxmSongEmptyNotificationFragment for eight point four inch.
     */
    private SiriusxmArtistSongEmptyNotificationFragment mSiriusxmArtistSongEmptyNotificationFragment;

    /**
     * Variable to store SiriusxmHelpAndSupportFragment.
     */
    private SiriusxmHelpAndSupportFragment mSiriusxmHelpAndSupportFragment;

    /**
     * Variable to keep object of SiriusxmNotificationFragment.
     */
    private SiriusxmNotificationFragment mSiriusxmNotificationFragment;

    /**
     * Variable to store the vehicle transition status.
     */
    private boolean mIsVehicle = false;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Instance of ScreenResolution.
     */
    private ScreenResolution mScreenResolution;

    /**
     * Variable to store SiriusxmManageNotificationsCoachingPopup.
     */
    private SiriusxmManageNotificationsCoachingPopup mSiriusxmManageNotificationsCoachingPopup;

    /**
     * Variable to store array list of settings.
     */
    private ArrayList<String> mSettingsItems = new ArrayList<>();

    /**
     * Variable to store array of settings list items.
     */
    private List<SettingsListItem> mSettingsListItems = new ArrayList<>();

    /**
     * Parent listener object of type ISettingsView
     */
    @Nullable
    private ISettingsView mParentListener;

    /**
     * Variable to store object of BankScroller.
     */
    private BankScroller mBankScroller;

    /**
     * Frame layout for BankScroller container.
     */
    private FrameLayout mFrameLayoutSettingsList;

    /**
     * Variable to store the reference of guideline.
     */
    private Guideline mGuidelineListItemMarginStart;

    /**
     * Variable to store the reference of guideline.
     */
    private Guideline mGuidelineListItemMarginEnd;

    /**
     * Variable to store button click from page.
     */
    private int mClickFrom = MediaConstants.INVALID_POSITION;
    /**
     * Variable to store button click from page.
     */
    private int mActiveSelection = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store button click from SiriusXM Setting page.
     */
    private int mIsSxmSettings = MediaConstants.INVALID_POSITION;

    /**
     * Variable to check the bankscroller visibility.
     */
    private boolean mIsBankScrollerAdded = false;
    /**
     * Variable to keep the last index of Bank Scroller.
     */
    private  int mLastIndex = -1;
    /**
     * Variable to store button click from Vehicle page.
     */
    private int mIsVehicleTransit = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store the constant value for full width.
     */
    private float mFllWidthStartPercentage = 0.0F;

    /**
     * Variable to store the constant value for full width.
     */
    private float mFllWidthEndPercentage = 1.0F;

    /**
     * Variable to store the constant value for normal width.
     */
    private float mNormalwidthStartPercentage = 0.205F;

    /**
     * Variable to store the constant value for normal width.
     */
    private float mNormalwidthEndPercentage = 0.949F;

    /**
     * Variable for keeping instance of fragment load delay handler
     */
    private Handler mViewReloadDelayHandler = new Handler();

    /**
     * Variable to store block explicit popup is from sxm widget.
     */
    private boolean mIsFromWidget = false;

    /**
     * Variable to store sxm list index in bankscroller.
     */
    private int mSxmListIndex;

    /**
     * Variable to store top activity.
     */
    private String mTopActivity;

    /**
     * Broadcast receiver to receiver sxm settings screen transition.
     */
    private BroadcastReceiver mSxmNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "onReceive mSxmNotificationReceiver");
            mActiveSelection = MediaConstants.INVALID_POSITION;
            setTransitionFromVehicle(MediaConstants.CONST_ONE);
            switchTab(MediaConstants.TabIndex.SETTINGS);
            selectBankScrollerItem(mSxmListIndex);
        }
    };

    /**
     * @brief SettingsFragment constructor
     */
    public SettingsMultiPaneHorizontalFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SettingsMultiPaneHorizontalFragment.class.getSimpleName());
        mSettingPresenter = new SettingsPresenterImpl(this);
        initBaseFragment(mSettingPresenter);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param  inflater : object of LayoutInflater
     * @param  container : object of ViewGroup
     * @param  savedInstanceState : object of Bundle
     * @return View : Instance of View.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_ONCREATE_VIEW);
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_settings_multi_pane_horizontal_container, container, false);
        if (getContext() != null) {
            mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            mContext = getContext();
        }
        mFrameLayoutSettingsList = view.findViewById(R.id.linear_layout_settings_multi_pane_horizontal_container_left);
        mGuidelineListItemMarginStart = view.findViewById(R.id.guideline_list_item_margin_start);
        mGuidelineListItemMarginEnd = view.findViewById(R.id.guideline_list_item_margin_end);
        TraceLog.log(Log.WARN, TAG, "Handler onCreateView entry");
        new Handler().post(() -> {
            TraceLog.log(Log.WARN, TAG, "Handler onCreateView called");
            addSettingsListFragment();
        });
        TraceLog.log(Log.WARN, TAG, "Handler onCreateView Exit");
        checkSiriusxmNotificationStatus();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param  view : Instance of View.
     * @param  savedInstanceState : object of Bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mParentListener = this;
        addBankScroller();
        TraceLog.exitLog();
    }

    private void addBankScroller() {
        TraceLog.entryLog();
        if (!mIsBankScrollerAdded) {
            TraceLog.log(Log.WARN, TAG, "mIsBankScrollerAdded not added");
            mSettingsItems.clear();
            //Create adapter by passing setting item list
            mSettingsListItems = getSettingsListItems();
            setBankScrollerVisibility(MediaConstants.CONST_TRUE);
            setNormalScreenWidthOfSettingsList();
            mBankScroller = BankScroller.getInstance(mSettingsItems, "app_grp_vtl_arr_bt_bg",
                    "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg");
            //To display BankScroller with settings list
            FragmentTransaction bankScrollerFragmentTransaction = getChildFragmentManager().beginTransaction();
            bankScrollerFragmentTransaction.replace(R.id.linear_layout_settings_multi_pane_horizontal_container_left,
                    mBankScroller);
            bankScrollerFragmentTransaction.commitAllowingStateLoss();

            disableSettingsItem();
            mSxmListIndex = mSettingsItems.indexOf(Integer.toString(hmi.common.resources.R.string
                    .media_list_text_setting_list_item_sirius_xm_setup));
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_ADD_BANK_SCROLLER, mSxmListIndex);
            TraceLog.log(Log.WARN, MediaConstants.TAG, "listIndex: " + mSxmListIndex);

            mBankScroller.setBankScrollerAddListener(() -> {
                mIsBankScrollerAdded = true;
                TraceLog.log(Log.INFO, TAG, "setBankScrollerAddListener called ");
                disableSettingsItem();
            });

            mBankScroller.setClickListener(new BankScroller.ItemClickListener() {

                @Override
                public void onItemClick(String item) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "Bank scroller click item: " + item);
                    TraceLog.exitLog();

                }

                @Override
                public void onItemClick(String item, int index, boolean isDisabled) {
                    //Only called for disabled item click.
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "Bank scroller click item with isDisabled : item"
                            + item + " IsDisabled: " + isDisabled + " index: " + index);
                    if (mParentListener != null
                            && mSettingPresenter.getTopActivity() == Constants.ScreenName.MEDIA) {
                        mParentListener.playConfirmationTone(Constants.ConfirmationToneTypes
                                .CONFIRMATION_TONE_2);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SettingsFragment addBankScroller onItemClick mParentListener or not media");
                    }
                    TraceLog.exitLog();
                }

                @Override
                public void onItemClick(String item, int index) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "Bank scroller click item: " + item);
                    if (isAdded() && mParentListener != null) {
                        int listIndex = mSettingsItems.indexOf(item);
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_ITEM_ON_CLICK, mSxmListIndex);
                        if (listIndex != mLastIndex || mLastIndex == mSxmListIndex) {
                            mLastIndex = listIndex;
                            if (mSettingsItems.contains(item)) {
                                int position = mSettingsItems.indexOf(item);
                                List<SettingsListItem> settingsItemList
                                        = mParentListener.getAvailableSettingsListCategory();

                                int itemId = settingsItemList.get(position).getListItemId();
                                String itemClick = "itemId: " + itemId + "position: " + position;
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_MLTPNE_HRTL_FRAG_ITM_ON_CLK,
                                        itemClick);
                                int tabIndex = ServiceInterfaceManager.getInstance().getMediaHmiData().getTabIndex();
                                mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SettingsMultiplaneFrag "
                                        + "onItemClick tabIndex: " + tabIndex);
                                if (itemId != MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS
                                        && tabIndex == MediaConstants.TabIndex.SETTINGS) {
                                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SettingsFragment "
                                            + "onItemClick SETTINGS_FRAGMENT set");
                                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
                                }
                                int itemState = settingsItemList.get(position).getListItemState();
                                ServiceInterfaceManager.getInstance().getSiriusHmiData().setIsSelectedIndex(itemId);
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_MLTPNE_HRTL_FRAG_ITM_ON_CLK,
                                        "mActiveSelection" + mActiveSelection + "itemState" +itemState);
                                if (itemState == MediaConstants.SettingsListState.ENABLED
                                        && mActiveSelection != position) {
                                    mParentListener.switchToSettingItemFragment(itemId, mClickFrom,
                                            R.id.linear_layout_settings_multi_pane_horizontal_container_right);
                                    mClickFrom = MediaConstants.INVALID_POSITION;
                                    mActiveSelection = position;
                                    // Bug fix: For not showing sxm setting on "go to sxm settings" button press.
                                    // notifyTopActivityChange method is called on the flow after navigating to
                                    // sxm setting and then balance and fade is displayed.
                                    // So this itemId will prevent the disableSettingsItem call.
                                    if (mIsFromWidget) {
                                        mIsSxmSettings = itemId;
                                    }
                                } else {
                                    if (TextUtils.equals(mTopActivity, Constants.MEDIA_ACTIVITY_NAME)) {
                                        mParentListener.playConfirmationTone(Constants.ConfirmationToneTypes
                                                .CONFIRMATION_TONE_2);
                                    }
                                }
                            } else {
                                TraceLog.log(Log.WARN, TAG, "settings items not in the list");
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, "lastindex : " + mLastIndex);
                        }
                        showHideMediaTab(true);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "onItemClick Fragment is not added to activity");
                    }
                    TraceLog.exitLog();
                }
            });
        } else {
            TraceLog.log(Log.WARN, TAG, "mIsBankScrollerAdded already added");
        }
        setBankScrollerVisibility(MediaConstants.CONST_TRUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of items in the setting list
     * @return List : Array of type SettingsListItem
     */
    private List<SettingsListItem> getSettingsListItems() {
        TraceLog.entryLog();
        List<SettingsListItem> settingsItemList = null;
        if (isAdded() && mParentListener != null) {
            settingsItemList = mParentListener.getAvailableSettingsListCategory();
            if (settingsItemList != null && !settingsItemList.isEmpty()) {
                for (SettingsListItem item : settingsItemList) {
                    switch (item.getListItemId()) {
                        case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_textview_fragment_balance_fade_title));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_textview_fragment_balance_fade_title));
                            break;
                        case MediaConstants.SettingsCategoryId.EQUALIZER:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_equalizer));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_equalizer));
                            break;
                        case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_spd_adj_vol));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_spd_adj_vol));
                            break;
                        case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_surr_sound));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_surr_sound));
                            break;
                        case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_aux_vol_offset));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_aux_vol_offset));
                            break;
                        case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_auto_play));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_auto_play));
                            break;
                        case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .radio_amfm_textview_setting_list_item_radio_off_with_door));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .radio_amfm_textview_setting_list_item_radio_off_with_door));
                            break;
                        case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_setting_list_item_auto_on_radio));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_setting_list_item_auto_on_radio));
                            break;
                        case MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_sirius_xm_setup));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_sirius_xm_setup));
                            break;
                        case MediaConstants.SettingsCategoryId.RADIO_SETTINGS:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_radio_setup));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_radio_setup));
                            break;
                        case MediaConstants.SettingsCategoryId.LOUDNESS:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_loudness));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_list_item_loudness));
                            break;
                        case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .media_list_text_setting_volume_adjustment));
                            mSettingsItems.add(Integer.toString(hmi.common.resources.R.string
                                    .media_list_text_setting_volume_adjustment));
                            break;
                        default:
                            TraceLog.log(Log.WARN, TAG, "Invalid category");
                            mLogUtility.warn(MediaHmiLogIds
                                    .MEDIA_HMI_SETTINGS_LIST_FRAG_GET_SETTINGS_LIST_ITMS_INVALD_CATEGORY);
                            break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getSettingsListItems Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_GET_SETTINGS_LIST_ITMS);
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_ADD_SETTINGS_ITEM, settingsItemList.size());
        TraceLog.exitLog();
        return settingsItemList;
    }

    /**
     * @brief Method to update settings view
     */
    public void updateView(boolean isRefresh) {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ADDED_UPDATE_VIEW);
            TraceLog.log(Log.WARN, TAG, "Handler updateView entry");
            new Handler().post(() -> {
                if (isRefresh) {
                    mLastIndex = MediaConstants.INVALID_POSITION;
                    mActiveSelection = MediaConstants.INVALID_POSITION;
                    mSettingsListItems = getSettingsListItems();
                    disableSettingsItem();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Handler updateView called");
                    mIsBankScrollerAdded = false;
                    addSettingsListFragment();
                }
            });
            TraceLog.log(Log.WARN, TAG, "Handler updateView Exit");
        } else {
            TraceLog.log(Log.INFO, TAG, "SettingsFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the notification status of siriusxm.
     */
    private void checkSiriusxmNotificationStatus() {
        TraceLog.entryLog();
        if (mSettingPresenter.getServiceState() == SiriusxmConstants.ServiceState.READY) {
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_HMI_SETTING_MPHF_SERVICE_STATE_READY);
            mSettingPresenter.getArtistSongNotificationStatus();
            mSettingPresenter.getAllNotifications();
            mSettingPresenter.getTuneStart();
            mSettingPresenter.getBlockExplicit();
            mSettingPresenter.getArtistSongNotificationStatus();
            mSettingPresenter.getSportsNotificationStatus();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_HMI_SETTING_MPHF_SERVICE_STATE_READY_NOT_READY);
            TraceLog.log(Log.WARN, TAG, "Siriusxm service is not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        return mSettingPresenter.getCurrentSourceState();
    }

    @Override
    public ISettingPresenter getPresenter() {
        return mSettingPresenter;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        removeCoachingPopup();
        Bundle bundle = getArguments();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        if (bundle != null) {
            int position = bundle.getInt(MediaConstants.BUNDLE_TAB_POSITION);
            if (position == MediaConstants.TabIndex.SETTINGS) {
                if (getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    mIsVehicle = true;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Bundle is null");
        }
        TraceLog.log(Log.INFO, TAG, "sSxmSettingsIndex" + sSxmSettingsIndex);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_ON_RESUME, sSxmSettingsIndex);
        if (sSxmSettingsIndex != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            setTransitionFromVehicle(MediaConstants.CONST_ONE);
            selectBankScrollerItem(mSxmListIndex);
            mIsFromWidget = true;
            sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            if (isAdded() && getContext() != null) {
                ((MediaMainActivity) getContext()).updateAlbumArt(null);
            }
        }
        showHideMediaTab(true);
        mContext.registerReceiver(mSxmNotificationReceiver,
                new IntentFilter(SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN_SETTINGS));
        TraceLog.exitLog();
    }

    /**
     * @brief Settings page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageSelected");
        // Assigning current selected fragment as settings fragment
        if (ServiceInterfaceManager.getInstance().getSiriusHmiData().getIsSelectedIndex()
                != MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS) {
            mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
        }
        if (!isAdded()) {
            return;
        }

        //To stop the seek when switched to settings tab in radio
        if (mSettingPresenter.getSeekProgress()) {
            mSettingPresenter.stopSeek();
        }
        //To stop fast seek when switched to settings tab in radio
        if (mSettingPresenter.getFastSeekProgress()) {
            mSettingPresenter.stopTuneScan();
        }
        // Assigning current selected fragment as settings fragment
        TraceLog.log(Log.INFO, TAG, "getCurrentSourceState() "
                + mSettingPresenter.getCurrentSourceState());
        if (mSettingPresenter.getCurrentSourceState() != null) {
            MediaLiveModelImpl.getInstance()
                    .updateStatusBar(mSettingPresenter.getCurrentSourceState());
        }
        Fragment fragment = getChildFragmentManager().findFragmentById(
                R.id.linear_layout_settings_multi_pane_horizontal_container_right);
        if (fragment instanceof SiriusxmNotificationFragment
                || fragment instanceof SiriusxmHelpAndSupportFragment
                || fragment instanceof SiriusxmArtistSongEmptyNotificationFragment
                || fragment instanceof SiriusxmArtistSongNotificationFragment
                || fragment instanceof SiriusxmSportsNotificationFragment) {
            showHideMediaTab(false);
            setBankScrollerVisibility(MediaConstants.CONST_FALSE);
            setFullScreenWidthOfSettingsList();
        }
        String status = "onPageSelected sSxmSettingsIndex" + sSxmSettingsIndex
                + "mActiveCategoryId" + mActiveCategoryId + "mIsBankScrollerAdded" + mIsBankScrollerAdded
                + "mIsVehicleTransit" + mIsVehicleTransit;
        TraceLog.log(Log.INFO, TAG, "status" + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_SELECTED, status);
        TraceLog.log(Log.INFO, TAG, "settingsstatus" + status);
        if (sSxmSettingsIndex == MediaConstants.TabIndex.SETTINGS) {
            switchToSettingItemFragment(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS,
                    SiriusXmConstants.SIRIUSXM_INVALID_POSITION,
                    R.id.linear_layout_settings_multi_pane_horizontal_container_right);
            sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        } else if (mIsBankScrollerAdded && mIsVehicleTransit == MediaConstants.INVALID_POSITION) {
            mBankScroller.setBankButtonSelected(MediaConstants.INDEX_ZERO);
        } else {
            TraceLog.log(Log.INFO, TAG, " onPageSelected not handled");
        }
        if (mSiriusxmNotificationFragment != null && mSiriusxmNotificationFragment.isVisible()) {
            mSiriusxmNotificationFragment.onPageSelected();
        }

        if (mSiriusxmSportsNotificationFragment != null && mSiriusxmSportsNotificationFragment.isVisible()) {
            mSiriusxmSportsNotificationFragment.onPageSelected();
        }

        if (mSiriusxmHelpAndSupportFragment != null && mSiriusxmHelpAndSupportFragment.isVisible()) {
            mSiriusxmHelpAndSupportFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Settings page unselected call back.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mIsVehicle = false;
        mIsFromWidget = false;
        TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_UNSELECTED);
        if (isAdded()) {
            TraceLog.log(Log.WARN, TAG, "Handler onPageUnSelected entry");
            new Handler().post(() -> {
                TraceLog.log(Log.WARN, TAG, "Handler onPageUnSelected called");
                addSettingsListFragment();
            });
            TraceLog.log(Log.WARN, TAG, "Handler onPageUnSelected Exit");
        }

        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
            mSiriusxmSportsNotificationFragment.onPageUnSelected();
        }
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.onPageUnSelected();
        }

        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onPageUnSelected();
        }

        if (mSiriusxmArtistSongEmptyNotificationFragment != null) {
            mSiriusxmArtistSongEmptyNotificationFragment.onPageUnSelected();
        }

        if (mSiriusxmArtistSongNotificationFragment != null) {
            mSiriusxmArtistSongNotificationFragment.onPageUnSelected();
        }
        mIsVehicleTransit = MediaConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG);
        //Reload view with a delay on source change
        mViewReloadDelayHandler.removeCallbacksAndMessages(null);
        mViewReloadDelayHandler.postDelayed(() -> {
            if (isAdded()) {
                TraceLog.log(Log.INFO, TAG, "screen"
                        + mSettingPresenter.getSxmNotificationScreen());
                if (mSettingPresenter.getSxmNotificationScreen() != null
                        && mSettingPresenter.getSxmNotificationScreen()
                        .equals(SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION)) {
                    TraceLog.log(Log.INFO, TAG, "on Resume Settings");
                    switchToManageNotification(MediaConstants.ManageBtnClick.SPORTS);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                if (mSettingPresenter.getSxmNotificationScreen() != null
                        && mSettingPresenter.getSxmNotificationScreen()
                        .equals(SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION)) {
                    TraceLog.log(Log.INFO, TAG, "on Resume Settings");
                    switchToManageNotification(MediaConstants.ManageBtnClick.ARTIST);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                if (mSiriusxmSportsNotificationFragment != null
                        && mSiriusxmSportsNotificationFragment.isAdded()) {
                    TraceLog.log(Log.INFO, TAG, "Dismiss sports dialog");
                    mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
                }
                if (sourceStateInfo != null) {
                    int activeSourceType = sourceStateInfo.getSourceType();
                    TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                    TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange mActiveCategoryId : " + mActiveCategoryId);
                    mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE_CAT_ID,
                            new Integer[]{activeSourceType, mActiveCategoryId});
                    SourceStateInfo prevStateInfo = mSettingPresenter.getPreviousSourceInfo();
                    if (prevStateInfo != null && prevStateInfo.getSourceType() != activeSourceType) {
                        Runnable runnable = () -> populateFunctionListOnSourceChange(activeSourceType);
                        new Handler().postDelayed(runnable, MediaConstants.DELAY_TO_RELOAD_SETTING_LIST);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange prevSourceInfo is null ");
                    }
                } else {
                    TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "SettingsFragment onNotifySourceStateChange sourceStateInfo");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
            }
        }, MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.log(Log.INFO, TAG, "onTuneKnobBrowseEnter" + mSettingPresenter.getCurrentFragment());
    }

    /**
     * @brief Method to notify tune knob scrolled to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        boolean settingsFragmentActiveStatus = isSettingsFragmentActive();
        if (isAdded() && settingsFragmentActiveStatus) {
            SourceStateInfo sourceStateInfo = mSettingPresenter.getCurrentSourceState();
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                mSettingPresenter.skip(Constants.SkipDirection.PREV, stepSize);
            } else if (sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                mSettingPresenter.tuneChannelWithStep(SiriusxmConstants.HardKeyDirection.PREVIOUS, -(stepSize));
            } else if (sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_AM
                    || sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_FM) {
                StationInfo stationInfo = mSettingPresenter.getRadioStationInfo();
                mSettingPresenter.step(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL, stationInfo.getFrequency(), stepSize);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_LEFT,
                        "Source!=radio||media||sxm: " + sourceStateInfo.getSourceType());
            }
        }
        String tunescroll = "stepsize" + stepSize + "CurrentFragment" + mSettingPresenter.getCurrentFragment()
                + "SettingsFragmentActive: " + settingsFragmentActiveStatus;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_LEFT, tunescroll);
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */

    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        boolean settingsFragmentActiveStatus = isSettingsFragmentActive();
        if (isAdded() && settingsFragmentActiveStatus) {
            SourceStateInfo sourceStateInfo = mSettingPresenter.getCurrentSourceState();
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                mSettingPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
            } else if (sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                mSettingPresenter.tuneChannelWithStep(SiriusxmConstants.HardKeyDirection.NEXT, stepSize);
            } else if (sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_AM
                    || sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_FM) {
                StationInfo stationInfo = mSettingPresenter.getRadioStationInfo();
                mSettingPresenter.step(RadioConstants.Direction.DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL, stationInfo.getFrequency(), stepSize);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_RIGHT,
                        "Source!=radio||media||sxm: " + sourceStateInfo.getSourceType());
            }
        }
        String tunescroll = "stepsize" + stepSize + "CurrentFragment" + mSettingPresenter.getCurrentFragment()
                + "SettingsFragmentActive: " + settingsFragmentActiveStatus;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_RIGHT, tunescroll);
    }

    /**
     * @brief Method call to check if SettingsList fragment is active.
     */
    private boolean isSettingsFragmentActive() {
        return (mSettingPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SETTINGS_FRAGMENT
                && mSettingPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief Method to switch to desired setting screen on pressing setting list item.
     * @param itemId : Id of the settings screen to display.
     * @param clickFrom : Bundle value for sxm, it represent the navigate page is artist/sports.
     * @param layoutId : Id of the layout to set the fragment.
     */
    @Override
    public void switchToSettingItemFragment(int itemId, int clickFrom, int layoutId) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mActiveCategoryId = itemId;
        mSettingPresenter.setSettingsActiveCategoryId(mActiveCategoryId);
        TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment mActiveCategoryId : " + mActiveCategoryId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_ACTIVE_CAT_ID,
                mActiveCategoryId);
        TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment  : " + itemId);
        switch (itemId) {
            case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment  : "
                        + MediaConstants.SettingsCategoryId.BALANCE_FADE);
                mBalanceFadeSettingsFragment = new BalanceFadeSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mBalanceFadeSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.EQUALIZER:
                mEqualizerSettingsFragment = new EqualizerSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mEqualizerSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                mSpeedAdjustedVolFragment = new SpeedAdjustedVolFragment();
                fragmentTransaction.replace(layoutId,
                        mSpeedAdjustedVolFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                mSurroundSoundFragment = new SurroundSoundFragment();
                fragmentTransaction.replace(layoutId,
                        mSurroundSoundFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                mAuxVolumeOffsetSettingsFragment = new AuxVolumeOffsetSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mAuxVolumeOffsetSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                mAutoPlayFragment = new AutoPlayFragment();
                fragmentTransaction.replace(layoutId,
                        mAutoPlayFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                mRadioOffWithDoorFragment = new RadioOffWithDoorFragment();
                fragmentTransaction.replace(layoutId,
                        mRadioOffWithDoorFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                mAutoRadioOnFragment = new AutoRadioOnFragment();
                fragmentTransaction.replace(layoutId,
                        mAutoRadioOnFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS:
                mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_MULTIPANE_HORIZONTAL_FRAGMENT,
                        "clicked SiriusxmSettingsListFragment");
                mSiriusxmSettingsListFragment = new SiriusxmSettingsListFragment();
                mSiriusxmSettingsListFragment.onPageSelected();
                mSiriusxmSettingsListFragment.setCallBack(this);
                ManageNotificationTask manageNotificationTask
                        = new ManageNotificationTask(fragmentTransaction, layoutId, clickFrom,
                        mSiriusxmSettingsListFragment);
                manageNotificationTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                break;
            case MediaConstants.SettingsCategoryId.RADIO_SETTINGS:
                RadioSettingsFragment mRadioSettingsFragment = new RadioSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mRadioSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.LOUDNESS:
                mLoudnessFragment = new LoudnessFragment();
                fragmentTransaction.replace(layoutId,
                        mLoudnessFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                mVolumeAdjustmentFragment = new VolumeAdjustmentFragment();
                fragmentTransaction.replace(layoutId,
                        mVolumeAdjustmentFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "Invalid settings item selected");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_INVALD_ITM_SELECTED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide media tab.
     */
    private void showHideMediaTab() {
        showHideMediaTab(false);
    }

    /**
     * @brief Method to switch to previous screen when back button is selected.
     */
    @Override
    public void onBackButtonSelected() {
        TraceLog.entryLog();
        if (mIsVehicle && getActivity() != null) {
            PackageManager pm = getActivity().getPackageManager();
            Intent intent = pm.getLaunchIntentForPackage(VEHICLE_PACKAGE_NAME);
            if (intent != null) {
                startActivity(intent);
            }
            mIsVehicle = false;
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "onBackButtonSelected addSettingsListFragment");
            addSettingsListFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mFragmentLog.logOnPause();
        removeCoachingPopup();
        mIsVehicle = false;
        mIsFromWidget = false;
        if (getArguments() != null) {
            getArguments().clear();
        }
        mContext.unregisterReceiver(mSxmNotificationReceiver);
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
            mTopActivity = topActivity;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_MLTPNE_HRTL_FRAG_NTFY_TOP_ACTIVITY_CHNG, topActivity);
            if (!topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME)) {
                setLastSettingsScrollPosition(MediaConstants.CONST_ZERO);
                TraceLog.log(Log.INFO, TAG, "Handler notifyTopActivityChange entry " + topActivity);
                new Handler().post(() -> {
                    TraceLog.log(Log.WARN, TAG, "Handler notifyTopActivityChange called");
                    addSettingsListFragment();
                });
                TraceLog.log(Log.WARN, TAG, "Handler notifyTopActivityChange Exit");
                if (mIsVehicleTransit == MediaConstants.INVALID_POSITION
                        && mIsSxmSettings == MediaConstants.INVALID_POSITION) {
                    TraceLog.log(Log.INFO, TAG, "Disabling setting list item notifyTopActivityChange");
                    new Handler().post(this::disableSettingsItem);
                } else {
                    mIsSxmSettings = MediaConstants.INVALID_POSITION;
                    mIsVehicleTransit = MediaConstants.INVALID_POSITION;
                }
            } else if (topActivity.equals(Constants.MEDIA_ACTIVITY_NAME)) {
                updateCurrentSettingsView(mActiveCategoryId);
            } else {
                TraceLog.log(Log.WARN, TAG, "event not handled");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        mIsBankScrollerAdded = false;
        mIsFromWidget = false;
        TraceLog.log(Log.INFO, TAG, "onDestroy");
        TraceLog.exitLog();
    }

    /**
     * @param updateStatus : update status of personal account
     * @brief Personal Account data updated
     */
    @Override
    public void onNotifyPersonalAccountUpdated(int updateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated : " + updateStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_PA_UPDT,
                new Integer[]{updateStatus, mActiveCategoryId});
        if (isAdded()) {
            if (updateStatus == Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED
                    && mActiveCategoryId == MediaConstants.SettingsCategoryId.BALANCE_FADE) {
                new Handler().postDelayed(() -> updateCurrentSettingsView(mActiveCategoryId),
                        MediaConstants.REPEAT_HANDLER_DELAY);
            } else {
                updateCurrentSettingsView(mActiveCategoryId);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated Fragment is not attached");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SettingsMultiPaneHorizontalFragment onNotifyPersonalAccountUpdated isAdded() false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Balance/Fade value change.
     * @param balanceFadeData : Balance/Fade value
     */
    @Override
    public void onNotifyBalanceFadeChange(BalanceFadeValues balanceFadeData) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "onNotifyBalanceFadeChange not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Speed Adjusted Vol Setting change.
     * @param status : Speed Adjusted Vol Setting.
     */
    @Override
    public void onNotifySpeedAdjustedVolumeChange(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME
                    && mSpeedAdjustedVolFragment != null) {
                mSpeedAdjustedVolFragment.updateSpeedAdjustedVolSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "SPEED_ADJUSTED_VOLUME category is not active");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SPEED_ADJ_VOL_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySpeedAdjustedVolumeChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SPEED_ADJ_VOL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Surround Sound Setting change.
     * @param status : Surround Sound Setting.
     */
    @Override
    public void onNotifySurroundSoundChange(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SURROUND_SOUND
                    && mSurroundSoundFragment != null) {
                mSurroundSoundFragment.updateSurroundSoundSettingsStatus(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "SURROUND_SOUND category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SURROUND_SOUND_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySurroundSoundChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SURROUND_SOUND);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change for auto radio status.
     * @param status : change for auto radio status.
     */
    @Override
    public void onNotifyAutoRadioStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.AUTO_ON_RADIO
                    && mAutoRadioOnFragment != null) {
                mAutoRadioOnFragment.updateAutoRadioSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "AUTO_ON_RADIO category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTO_ON_RADIO_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change from radio off with door status.
     * @param status : radio off with door status.
     */
    @Override
    public void onNotifyRadioOffWithDoorStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR
                    && mRadioOffWithDoorFragment != null) {
                mRadioOffWithDoorFragment.updateRadioOffWithDoorSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "RADIO_OFF_WITH_DOOR category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_RADIO_OFF_WITH_DOOR_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyRadioOffWithDoorStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_RADIO_OFF_WITH_DOOR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change from auto play status.
     * @param autoPlayStatus : auto play status.
     */
    @Override
    public void onNotifyAutoPlayStatus(int autoPlayStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.AUTO_PLAY
                    && mAutoPlayFragment != null) {
                mAutoPlayFragment.updateAutoPlaySettings(autoPlayStatus);
            } else {
                TraceLog.log(Log.WARN, TAG, "AUTO_PLAY category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTOPLAY_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyAutoPlayStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_AUTOPLAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify Aux Volume Offset.
     * @param auxVolOffset : Aux Volume Offset.
     */
    @Override
    public void onNotifyAuxVolumeOffsetStatus(int auxVolOffset) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "onNotifyAuxVolumeOffsetStatus is not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify equalizer status.
     * @param equalizerVal : Equalizer details.
     */
    @Override
    public void onNotifyEqualizerStatus(EqualizerValues equalizerVal) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "onNotifyEqualizerStatus is not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_SWITCH_TAB);
        MediaFragment medFrag = (MediaFragment) getParentFragment();
        if (medFrag != null) {
            medFrag.switchTab(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    @Override
    public int getLastSettingsScrollPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mLastScrollPosition;
    }

    /**
     * @brief Method to set last scroll position
     * @param position : last scroll position
     */
    @Override
    public void setLastSettingsScrollPosition(int position) {
        TraceLog.entryLog();
        mLastScrollPosition = position;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to the desired fragment on item click.
     * @param itemId : Id of the corresponding list item.
     * @param screenNavigation : Screen name of sxm.
     */
    @Override
    public void switchToSiriusxmSettingsItemFragment(int itemId, int screenNavigation) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_MULTIPANE_HORIZONTAL_FRAGMENT,
                "switchToSiriusxmSettingsItemFragment is called");
        switch (itemId) {
            case SiriusXmConstants.SiriusxmSettingsList.MANAGE_NOTIFICATIONS:
                if (isAdded()) {
                    mSiriusxmNotificationFragment = new SiriusxmNotificationFragment();
                    Bundle bundle = new Bundle();
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "screenNavigation "
                            + screenNavigation + " itemId " + itemId);
                    bundle.putInt(SiriusXmConstants.BUNDLE_SXM_MANGE_NOTIFICATION, screenNavigation);
                    mSiriusxmNotificationFragment.setArguments(bundle);
                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
                    mSiriusxmNotificationFragment.onPageSelected();
                    final FragmentTransaction fragmentTransaction
                            = getChildFragmentManager().beginTransaction();

                    fragmentTransaction.add(R.id.linear_layout_settings_multi_pane_horizontal_container_right,
                            mSiriusxmNotificationFragment)
                            .addToBackStack(null)
                            .commitAllowingStateLoss();

                    Runnable runnable1 = () -> {
                        setBankScrollerVisibility(MediaConstants.CONST_FALSE);
                        setFullScreenWidthOfSettingsList();
                    };
                    new Handler().postDelayed(runnable1, 1);
                }
                break;

            case SiriusXmConstants.SiriusxmSettingsList.SIRIUSXM_HELP_SUPPORT:
                if (isAdded()) {
                    mSiriusxmHelpAndSupportFragment = new SiriusxmHelpAndSupportFragment();
                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_HELPSUPPORT_FRAGMENT);
                    FragmentTransaction fragmentTransaction
                            = getChildFragmentManager().beginTransaction();

                    fragmentTransaction.add(R.id.linear_layout_settings_multi_pane_horizontal_container_right,
                            mSiriusxmHelpAndSupportFragment)
                            .addToBackStack(null)
                            .commitAllowingStateLoss();

                    Runnable runnable1 = () -> {
                        setBankScrollerVisibility(MediaConstants.CONST_FALSE);
                        setFullScreenWidthOfSettingsList();
                    };
                    new Handler().postDelayed(runnable1, 2);
                }
                break;

            default:
                TraceLog.log(Log.WARN, MediaConstants.TAG, "inside default case");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the settings to corresponding notification view.
     * @param itemId : Id of the corresponding item.
     */
    @Override
    public void switchToSiriusxmNotificationItemFragment(final int itemId) {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        final FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        Fragment fragment = fragmentManager.findFragmentById(
                R.id.linear_layout_settings_multi_pane_horizontal_container_right);
        showHideMediaTab(false);
        boolean isAlreadyLoaded = false;
        mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_MULTIPANE_FRAGMENT_WWITCH_TO_SXM_NOTIFICATION_FRAGMENT, itemId);
        switch (itemId) {
            case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION:
                if (loadArtistNotificationFragment(fragmentTransaction, fragment)) {
                    isAlreadyLoaded = true;
                }
                break;

            case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION:
                isAlreadyLoaded = loadSportsNotificationFragment(fragmentTransaction,
                        fragment, isAlreadyLoaded);
                break;

            default:
                TraceLog.log(Log.WARN, MediaConstants.TAG, "inside default case");
                break;
        }

        if (isAlreadyLoaded) {
            return;
        }
        setFullScreenWidthOfSettingsList();
        setBankScrollerVisibility(MediaConstants.CONST_FALSE);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to load sxm sports notification fragment.
     * @param  fragmentTransaction : Instance of FragmentTransaction.
     * @param  fragment : Instance of currently loaded fragment.
     * @param  isAlreadyLoaded : Fragment already loaded or not.
     * @return boolean : Returns fragment is already added or not.
     */
    private boolean loadSportsNotificationFragment(FragmentTransaction fragmentTransaction,
                                                   Fragment fragment, boolean isAlreadyLoaded) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_MULTIPANE_HORIZONTAL_FRAGMENT,
                "loadSportsNotificationFragment");
        if (fragment instanceof SiriusxmSportsNotificationFragment) {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "fragment instance of SiriusxmSportsNotificationFragment");
            isAlreadyLoaded = true;
        } else {
            if (mSiriusxmSportsNotificationFragment == null
                    || (!mSiriusxmSportsNotificationFragment.isAdded())) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "SiriusxmSportsNotificationFragment is Added");
                mSiriusxmSportsNotificationFragment = new SiriusxmSportsNotificationFragment();
                mSettingPresenter.setCurrentFragment(MediaConstants
                        .FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
                mSiriusxmSportsNotificationFragment.onPageSelected();
                try {
                    fragmentTransaction.add(R.id.linear_layout_settings_multi_pane_horizontal_container_right,
                            mSiriusxmSportsNotificationFragment);
                    fragmentTransaction.addToBackStack(null);
                    fragmentTransaction.commitAllowingStateLoss();
                } catch (IllegalStateException exception) {
                    TraceLog.log(Log.WARN, MediaConstants.TAG,
                            "SiriusxmSportsNotificationFragment" + exception);
                }
            }
        }
        TraceLog.exitLog();
        return isAlreadyLoaded;
    }

    /**
     * @brief  Method to load sxm artist notification fragment.
     * @param  fragmentTransaction : Instance of FragmentTransaction.
     * @param  fragment : Instance of currently loaded fragment.
     * @return boolean : Returns fragment is already added or not.
     */
    private boolean loadArtistNotificationFragment(FragmentTransaction fragmentTransaction,
                                                   Fragment fragment) {
        TraceLog.entryLog();
        boolean isAlreadyLoaded = false;
        List<ArtistSongAlertInfo> artistSongAlertInfoList = mSettingPresenter
                .getArtistAndSongAlerts();
        if (artistSongAlertInfoList == null || artistSongAlertInfoList.isEmpty()) {
            if (fragment instanceof SiriusxmArtistSongEmptyNotificationFragment) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "fragment instance of SiriusxmArtistSongEmptyNotificationFragment");
                isAlreadyLoaded = true;
            } else {
                if (mSiriusxmArtistSongEmptyNotificationFragment == null
                        || (!mSiriusxmArtistSongEmptyNotificationFragment.isAdded())) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "SiriusxmArtistSongEmptyNotificationFragment Added");
                    mSiriusxmArtistSongEmptyNotificationFragment =
                            new SiriusxmArtistSongEmptyNotificationFragment();
                    try {
                        fragmentTransaction.add(R.id.linear_layout_settings_multi_pane_horizontal_container_right,
                                mSiriusxmArtistSongEmptyNotificationFragment);
                        fragmentTransaction.addToBackStack(null);
                        fragmentTransaction.commitAllowingStateLoss();
                    } catch (IllegalStateException exception) {
                        TraceLog.log(Log.WARN, MediaConstants.TAG,
                                "SiriusxmArtistSongNotificationFragment" + exception);
                    }
                }
            }

        } else {
            if (fragment instanceof SiriusxmArtistSongNotificationFragment) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "fragment instance of SiriusxmArtistSongNotificationFragment");
                isAlreadyLoaded = true;
            } else {
                if (mSiriusxmArtistSongNotificationFragment == null
                        || (!mSiriusxmArtistSongNotificationFragment.isAdded()
                    )) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "SiriusxmArtistSongNotification Added");
                    mSiriusxmArtistSongNotificationFragment =
                            new SiriusxmArtistSongNotificationFragment();
                    mSiriusxmArtistSongNotificationFragment.onPageSelected();
                    try {
                        fragmentTransaction.add(R.id.linear_layout_settings_multi_pane_horizontal_container_right,
                                mSiriusxmArtistSongNotificationFragment);
                        fragmentTransaction.addToBackStack(null);
                        fragmentTransaction.commitAllowingStateLoss();
                    } catch (IllegalStateException exception) {
                        TraceLog.log(Log.WARN, MediaConstants.TAG,
                                "SiriusxmArtistSongNotificationFragment" + exception);
                    }
                }
            }
        }
        TraceLog.exitLog();
        return isAlreadyLoaded;
    }

    /**
     * @brief Method to notify loudnesso status
     * @param status : change for loudness status
     */
    @Override
    public void onNotifyLoudnessStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.LOUDNESS
                    && mLoudnessFragment != null) {
                mLoudnessFragment.updateLoudnessSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "Loudness category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_LOUDNESS_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify volume change status.
     * @param volumeData : volume data
     */
    @Override
    public void notifyAllVolumeLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT
                    && mVolumeAdjustmentFragment != null) {
                mVolumeAdjustmentFragment.updateVolumeSettings(volumeData);
            } else {
                TraceLog.log(Log.WARN, TAG, "Volume Adjustment category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_LOUDNESS_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Setting List fragment.
     */
    private void addSettingsListFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ACTION_BACK_BUTTON, "addSettingsListFragment  multipane horizontal");
            setNormalScreenWidthOfSettingsList();
            addBankScroller();
            TraceLog.log(Log.WARN, MediaConstants.TAG, "disableSettingsItem addBankScroller");
            setMediaTabVisibility(MediaConstants.CONST_TRUE);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "Settings Fragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add siriusxm manage notifications coaching text.
     */
    private void addManageNotificationCoaching(String screenName) {
        TraceLog.entryLog();
        if (!mSettingPresenter.getManageNotificationPopupStatus()) {
            mSiriusxmManageNotificationsCoachingPopup = new
                    SiriusxmManageNotificationsCoachingPopup(getContext(), screenName);
            mSiriusxmManageNotificationsCoachingPopup.showPopup(null);
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Manage notification pop up is visible");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss the notification popup.
     */
    @Override
    public void removeCoachingPopup() {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "removeCoachingPopup");
        if (mSiriusxmManageNotificationsCoachingPopup != null) {
            mSiriusxmManageNotificationsCoachingPopup.dismissPopup();
        }
    }

    /**
     * @brief Method to add coaching popup to the screen.
     * @param screenName : Screen Name
     */
    @Override
    public void addCoachingPopup(String screenName) {
        addManageNotificationCoaching(screenName);
    }

    /**
     * @brief This method will notify the team list having sports alert.
     * @param list : list of team having sports alerts.
     */
    @Override
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_MULTIPANE_HORIZONTAL_FRAGMENT,
                    "onNotifyFavouriteSportsTeamList" + list.size());
            mSiriusxmSportsNotificationFragment.onNotifyFavouriteSportsTeamList(list);
        }
    }

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list
     * @param leagueId :Id of a league
     */
    @Override
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsTeamListForLeague(leagueId, list);
        }
    }

    /**
     * @brief This method will notify the list of leagues
     * @param list : Sports league list
     */
    @Override
    public void onNotifySportsLeagueList(List<LeagueInfo> list) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsLeagueList(list);
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isVisible()) {
            mSiriusxmSportsNotificationFragment.onNotifyLogoUpdateEvent(logoItemType);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mSiriusxmSportsNotificationFragment is null");
        }
    }

    /**
     * @brief Driver Distraction restriction state changed.
     * @param judgementType : Judgement Type
     * @param judgementState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyParkingStatus(int judgementType, int judgementState) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifyParkingStatus(judgementType, judgementState);
        }
        if (mSiriusxmArtistSongNotificationFragment != null) {
            mSiriusxmArtistSongNotificationFragment.onNotifyParkingStatus(judgementType, judgementState);
        }
    }

    /**
     * @brief This method will receive all notification event.
     * @param  notificationStatus : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllNotificationStatus(boolean notificationStatus) {
        TraceLog.entryLog();
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.onNotifyAllNotificationStatus(notificationStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the touch listner of siriusxm notification fragment.
     */
    @Override
    public void onTouch(int mSelectedItemPosition) {
        mSiriusxmNotificationFragment.onTouch(mSelectedItemPosition);
    }

    /**
     * @brief Method to get the block explicit notification status.
     * @param status : True or false.
     */
    @Override
    public void onNotifyFamilySafe(boolean status) {
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyFamilySafe(status);
        }
    }

    /**
     * @brief Method to set the tune start status.
     * @param status : True if success.
     */
    @Override
    public void onNotifyTuneStart(boolean status) {
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyTuneStart(status);
        }
    }

    /**
     * @brief This method is used to navigate manage artist and song or mange sports notification.
     * @param clickFrom : It represent the navigate page is artist/sports.
     */
    @Override
    public void switchToManageNotification(int clickFrom) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_SWITCH_MANAGE, mSxmListIndex);
        try {
            if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                FragmentManager fragmentManager = getFragmentManager();
                if (fragmentManager != null) {
                    getFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                }
                setClickFrom(clickFrom);
                mActiveSelection = MediaConstants.INVALID_POSITION;
                selectBankScrollerItem(mSxmListIndex);
            } else {
                switchToSettingItemFragment(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS, clickFrom,
                        R.id.linear_layout_settings_multi_pane_horizontal_container_right);
            }
        } catch (IllegalStateException e) {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "IllegalStateException is handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify sxm screen navigation event.
     * @param screen : Screen name.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        SourceStateInfo stateInfo = mSettingPresenter.getCurrentSourceState();
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
            case SiriusxmConstants.Screen.DIRECT_TUNER:
            case SiriusxmConstants.Screen.LINEAR_TUNER:
            case SiriusxmConstants.Screen.RECOMMENDED:
                dismissDialog();
                break;
            case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
                dismissDialog();
                if (stateInfo != null && stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    switchToManageNotification(MediaConstants.ManageBtnClick.SPORTS);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                break;
            case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                dismissDialog();
                if (stateInfo != null && stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    switchToManageNotification(MediaConstants.ManageBtnClick.ARTIST);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will dismiss dialog.
     */
    private void dismissDialog() {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "No Dialogs added");
        }
    }

    /**
     * @brief This method will receive all  artist and song notification event.
     * @param areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
        TraceLog.entryLog();
        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onNotifyAllArtistSongAlertStatus(areArtistSongAlertsEnabled);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will receive all sports notification event.
     * @param sportAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onNotifyAllSportsTeamAlertStatus(sportAlertsEnabled);
        }
    }

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    @Override
    public void onNotifyContactPhoneNumber(String value) {
        TraceLog.entryLog();
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.onNotifyContactPhoneNumber(value);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    @Override
    public void notifySupportWebAddress(String webAddress) {
        TraceLog.entryLog();
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifySupportWebAddress(webAddress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    @Override
    public void notifyCallStatusChanged(boolean callActive) {
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifyCallStatusChanged(callActive);
        }
    }

    /**
     * @brief Notify bluetooth profile status changed.
     * @param status : True if connected and false if disconnected.
     */
    @Override
    public void notifyProfileStatusChanged(boolean status) {
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifyProfileStatusChanged(status);
        }
    }

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    @Override
    public void onNotifyServiceStateReady(int state) {
        TraceLog.entryLog();
        if (state == SiriusxmConstants.ServiceState.READY && mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyItemChange();
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm Service state is stopped");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_STATUS_CHANGE, subscriptionStatus);
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.onNotifySubscriptionStatusChange(subscriptionStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the coaching pop up.
     */
    @Override
    public void removeCoachingPopupListener() {
        TraceLog.entryLog();
        removeCoachingPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify remove artist and song notification list change.
     */
    @Override
    public void notifyRemoveList() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusxmArtistSongEmptyNotificationFragment =
                new SiriusxmArtistSongEmptyNotificationFragment();
        fragmentTransaction.replace(R.id.linear_layout_settings_single_pane_container,
                mSiriusxmArtistSongEmptyNotificationFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    /**
     * @brief get screen size
     */
    private int getScreenSize() {
        TraceLog.entryLog();
        int screenSize = mScreenResolution.getScreenSize();
        TraceLog.log(Log.INFO, TAG, "screenSize : " + screenSize);
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief update current settings screen
     * @param activeCategoryId : current active Category Id
     */
    private void updateCurrentSettingsView(int activeCategoryId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateCurrentSettingsView mActiveCategoryId : " + activeCategoryId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW,
                activeCategoryId);
        switch (activeCategoryId) {
            case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                int topActivity = mSettingPresenter.getTopActivity();
                TraceLog.log(Log.INFO, TAG, "updateCurrentSettingsView topActivity : "
                        + topActivity);
                if (mBalanceFadeSettingsFragment != null
                        && topActivity == Constants.ScreenName.MEDIA) {
                    mBalanceFadeSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "BALANCE_FADE category is not active : " + topActivity);
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.EQUALIZER:
                if (mEqualizerSettingsFragment != null) {
                    mEqualizerSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "EQUALIZER category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                if (mSpeedAdjustedVolFragment != null) {
                    mSpeedAdjustedVolFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "SPEED_ADJUSTED_VOLUME category is not active");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                if (mSurroundSoundFragment != null) {
                    mSurroundSoundFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "SURROUND_SOUND category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                if (mAuxVolumeOffsetSettingsFragment != null) {
                    mAuxVolumeOffsetSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUX_VOLUME_OFFSET category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                if (mAutoPlayFragment != null) {
                    mAutoPlayFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUTO_PLAY category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                if (mRadioOffWithDoorFragment != null) {
                    mRadioOffWithDoorFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "RADIO_OFF_WITH_DOOR category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                if (mAutoRadioOnFragment != null) {
                    mAutoRadioOnFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUTO_ON_RADIO category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.LOUDNESS:
                if (mLoudnessFragment != null) {
                    mLoudnessFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Loudness category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                if (mVolumeAdjustmentFragment != null) {
                    mVolumeAdjustmentFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Volume Adjustment category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "Invalid settings category");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_INVALD_ITM_SELECTED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the siriusxm settings index.
     * @param sxmSettingsIndex : Index of siriusxm tab.
     */
    public void setSxmSettingsIndex(int sxmSettingsIndex) {
        sSxmSettingsIndex = sxmSettingsIndex;
    }

    /**
     * @brief Call back method for getting the status of onViewCreated for Sirius settings fragment.
     */
    @Override
    public void callback() {
        showHideMediaTab();
    }

    /**
     * @brief Method to handle Siriusxm click status.
     * @param sxmStatus : Click from SiriusXm.
     */
    @Override
    public void setFromSxmStatus(int sxmStatus) {
        mSiriusxmSettingsListFragment.setScrollPosition();
        showHideMediaTab(true);
    }

    /**
     * @brief Method to get Siriusxm status.
     * @return Int : sxm status
     */
    @Override
    public int getFromSxmStatus() {
        return MediaConstants.DEFAULT_SHOWING_STATUS;
    }

    /**
     * @brief Method to set SiriusXM Setting page on button click.
     */
    @Override
    public void addSettingFragment() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ACTION_BACK_BUTTON, "addSettingFragment entry");
        TraceLog.log(Log.WARN, TAG, "Handler addSettingFragment entry");
        new Handler().post(() -> {
            TraceLog.log(Log.WARN, TAG, "Handler addSettingFragment called");
            addSettingsListFragment();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ACTION_BACK_BUTTON, "addSettingFragment executed");
        });
        TraceLog.log(Log.WARN, TAG, "Handler addSettingFragment Exit");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the value from HMICommonResource.
     * @param resourceName : resource name
     * @return String : resource name
     */
    @NonNull
    private String getResourceString(int resourceName) {
        TraceLog.entryLog();
        String text = MediaConstants.EMPTY_STRING;
        try {
            text = MediaUtils.getStringResource(mContext, resourceName);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method to reload settings list
     * @param sourceType : source type
     */
    public void populateFunctionListOnSourceChange(int sourceType) {
        TraceLog.entryLog();
        if (isAdded()) {
            mSettingsItems = new ArrayList<>();
            mSettingsListItems = getSettingsListItems();
            if (mIsBankScrollerAdded) {
                mBankScroller.updateData(mSettingsItems, "app_grp_vtl_arr_bt_bg",
                        "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg");
            }
            disableSettingsItem();
        } else {
            TraceLog.log(Log.WARN, TAG, "populateFunctionListOnSourceChange Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to select bank scroller item.
     * @param itemId : Bank scroller item id.
     */
    public void selectBankScrollerItem(int itemId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "selectBankScrollerItem: " + itemId);
        mBankScroller.setBankButtonSelected(itemId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable settings item.
     */
    private void disableSettingsItem() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Disabling setting list item");
        if (mSettingsListItems != null && mParentListener != null) {
            ArrayList<Integer> enabledItems = new ArrayList<>();
            ArrayList<Integer> disabledItems = new ArrayList<>();
            for (int i = MediaConstants.INDEX_ZERO; i < mSettingsListItems.size(); i++) {
                if (mSettingsListItems.get(i).getListItemState()
                        == MediaConstants.SettingsListState.DISABLED) {
                    disabledItems.add(i);
                } else {
                    enabledItems.add(i);
                }
            }
            if (mIsBankScrollerAdded) {
                mBankScroller.setButtonEnableDisable(enabledItems, disabledItems);
                TraceLog.log(Log.INFO, TAG, "disableSettingsItem mIsBankScrollerAdded : "
                        + mIsBankScrollerAdded);
                if (!mIsFromWidget) {
                    mBankScroller.setBankButtonSelected(MediaConstants.INDEX_ZERO);
                } else {
                    TraceLog.log(Log.INFO, TAG, "mIsFromWidgetCalled :");
                    mIsFromWidget = false;
                }
            } else {
                mParentListener.switchToSettingItemFragment(mSettingsListItems.get(MediaConstants.INDEX_ZERO)
                                .getListItemId(), SiriusXmConstants.SIRIUSXM_INVALID_POSITION,
                        R.id.linear_layout_settings_multi_pane_horizontal_container_right);
                TraceLog.log(Log.INFO, TAG, "BankScroller not added yet...");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the click from manage notifications page to show bankscroller in settings.
     * @param clickFrom : Click from SiriusXm Settings page
     */
    public void setClickFrom(int clickFrom) {
        mClickFrom = clickFrom;
    }

    /**
     * @brief Method to set the status from Vehicle settings
     * @param isVehicle : Click form the vehicle page.
     */
    public void setTransitionFromVehicle(int isVehicle) {
        mIsVehicleTransit = isVehicle;
    }

    /**
     * @brief method to set transition from sxmsettings on back button click
     */
    public void setSxmSettings(int isSxmSettings) {
        if (mParentListener != null) {
            mParentListener.switchToSettingItemFragment(mSettingsListItems.get(
                    MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS).getListItemId(),
                    SiriusXmConstants.SIRIUSXM_INVALID_POSITION,
                    R.id.linear_layout_settings_multi_pane_horizontal_container_right);
            mIsSxmSettings = isSxmSettings;
        }
    }

    /**
     * @brief Method is used to set the visiblity of the bank scroller
     * @param isVisible : boolean value used to recognize visibility.
     */
    public void setBankScrollerVisibility(boolean isVisible) {
        TraceLog.entryLog();
        int visibility = (isVisible ? View.VISIBLE : View.GONE);
        mFrameLayoutSettingsList.setVisibility(visibility);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to re-arrange the screen width to full screen mode
     */
    public void setFullScreenWidthOfSettingsList() {
        ConstraintLayout.LayoutParams paramsStart = (ConstraintLayout.LayoutParams)
                mGuidelineListItemMarginStart.getLayoutParams();
        paramsStart.guidePercent = mFllWidthStartPercentage;
        mGuidelineListItemMarginStart.setLayoutParams(paramsStart);
        if (MediaUtils.isEightPointFour(mContext)) {
            ConstraintLayout.LayoutParams paramsEnd = (ConstraintLayout.LayoutParams)
                    mGuidelineListItemMarginEnd.getLayoutParams();
            paramsEnd.guidePercent = mFllWidthEndPercentage;
            mGuidelineListItemMarginEnd.setLayoutParams(paramsEnd);
        }
    }

    /**
     * @brief Method is used to restore the width of settings list
     */
    public void setNormalScreenWidthOfSettingsList() {
        TraceLog.entryLog();
        ConstraintLayout.LayoutParams paramsStart = (ConstraintLayout.LayoutParams)
                mGuidelineListItemMarginStart.getLayoutParams();
        if (MediaUtils.isEightPointFour(mContext)) {
            ConstraintLayout.LayoutParams paramsEnd = (ConstraintLayout.LayoutParams)
                    mGuidelineListItemMarginEnd.getLayoutParams();
            mNormalwidthStartPercentage = 0.2744F;
            paramsEnd.guidePercent = mNormalwidthEndPercentage;
            mGuidelineListItemMarginEnd.setLayoutParams(paramsEnd);
        } else if (MediaUtils.isTenPointOneL(mContext)) {
            mNormalwidthStartPercentage = 0.235F;
        } else if (MediaUtils.isTenPointTwoFive(mContext)) {
            mNormalwidthStartPercentage = 0.205F;
        } else {
            TraceLog.log(Log.INFO, TAG, "setNormalScreenWidthOfSettingsList invalid size");
        }
        paramsStart.guidePercent = mNormalwidthStartPercentage;
        mGuidelineListItemMarginStart.setLayoutParams(paramsStart);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify sports team alert status.
     * @param position      : Selected sports team position.
     * @param alertStatus   : Sports team alert status.
     */
    @Override
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isVisible()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsTeamAlertStatus(position, alertStatus);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mSiriusxmSportsNotificationFragment is null");
        }
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mParentListener = null;
        TraceLog.exitLog();
    }
}