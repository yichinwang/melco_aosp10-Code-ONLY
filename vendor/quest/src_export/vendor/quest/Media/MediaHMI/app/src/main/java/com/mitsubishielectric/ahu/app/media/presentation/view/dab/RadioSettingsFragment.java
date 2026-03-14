/**
 * @file        RadioSettingsFragment.java
 * @brief       This file contains the implementation of the DAB browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.RadioSettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioSettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsListItemClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for RadioSettingsFragment class.
 *        It contains the implementations required to fulfill Radio settings.
 */
public class RadioSettingsFragment extends MediaBaseFragment implements
        ISettingsListItemClickListener, IRadioSettingsView {

    /**
     * Variable to store object of RadioSettingsListFragment.
     */
    private RadioSettingsListFragment mRadioSettingsListFragment;

    /**
     * Variable to store object of DabAnnouncementSettingsFragment
     */
    private DabAnnouncementSettingsFragment mDabAnnouncementSettingsFragment;

    /**
     * Variable to store alternative frequency status
     */
    private int mAfStatus;

    /**
     * Variable to store Regional status
     */
    private int mRegionalStatus;

    /**
     * Variable to store Radio settings list items
     */
    private List<SettingsListItem> mRadioSettingsItemList = new ArrayList<>();

    /**
     * Variable to store DAB announcement settings items
     */
    private List<SettingsListItem> mDabSettingsItemList = new ArrayList<>();

    /**
     * Variable to store enabled dab announcement types
     */
    private final List<Integer> mAnnouncementType = new ArrayList<>();

    /**
     * Variable to store the object of RadioSettingsFragment
     */
    private RadioSettingsPresenterImpl mRadioSettingPresenter;

    /**
     * Instance of ISettingsView
     */
    private ISettingsView mParentListener;

    /**
     * Variable to store value of Dab announcement category click event
     */
    private boolean mClickDabAnnouncementCategory;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;


    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;


    /**
     * @brief RadioSettingsFragment constructor.
     */
    public RadioSettingsFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioSettingPresenter = new RadioSettingsPresenterImpl(this);
        mRadioSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.DAB_SETTINGS_FRAGMENT);
        initBaseFragment(mRadioSettingPresenter);
        mAfStatus = mRadioSettingPresenter.getAfStatus();
        mRegionalStatus = mRadioSettingPresenter.getServiceFollowing();
        List<AnnouncementSettingInfo> mAnnouncementSettingInfoList = mRadioSettingPresenter.getAnnouncementType();
        for (AnnouncementSettingInfo announcementSettingInfo : mAnnouncementSettingInfoList) {
            mAnnouncementType.add(announcementSettingInfo.getType());
        }
        mLogUtility.info(DabHmiLogIds.DAB_SETTINGS_DATA,
                "mAnnouncementType size " + mAnnouncementType.size()
                        + " mAfStatus" + mAfStatus + " mRegionalStatus" + mRegionalStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : return view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        View view;
        view = inflater.inflate(R.layout.fragment_radio_settings, container, false);
        replaceRadioSetupFragment();
        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onCreate.
     * @param savedInstanceState : object of Bundle.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getParentFragment() instanceof ISettingsView) {
            mParentListener = (ISettingsView) getParentFragment();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Parent is not ISettingsView");
        }
    }

    /**
     * Getter method for mDabSettingsItemList
     * @return mDabSettingsItemList : Dab settings list
     */
    public List<SettingsListItem> getDabSettingsItemList() {
        mLogUtility.info(DabHmiLogIds.DAB_GET_SETTING_LIST,
                mDabSettingsItemList.toString());
        return ((List) ((ArrayList) mDabSettingsItemList).clone());
    }

    /**
     * Getter method for mRadioSettingsItemList
     * @return mRadioSettingsItemList : Radio settings list
     */
    public List<SettingsListItem> getRadioSettingsItemList() {
        mLogUtility.info(DabHmiLogIds.DAB_GET_RADIO_LIST,
                mRadioSettingsItemList.toString());
        return ((List) ((ArrayList) mRadioSettingsItemList).clone());
    }

    /**
     * @brief Method to handle setting list function icon clicks. On clicking the settings item,
     *        it will be informed to the RadioSettings fragment to update the screen.
     *
     * @param settingListItemIndex : Index of selected setting list item
     */
    @Override
    public void onClickSettingList(int settingListItemIndex) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Click position :" + settingListItemIndex);
        mLogUtility.info(DabHmiLogIds.DAB_ON_SETTING_LIST,
                settingListItemIndex);
        mClickDabAnnouncementCategory = true;
        replaceDabAnnouncementSettingsFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        if (mRadioSettingsListFragment != null && mRadioSettingsListFragment.isVisible()) {
            mRadioSettingsListFragment.enterBrowse();
        } else if (mDabAnnouncementSettingsFragment != null && mDabAnnouncementSettingsFragment.isVisible()) {
            mDabAnnouncementSettingsFragment.enterBrowse();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unhandled fragment instance");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        if (mRadioSettingsListFragment != null && mRadioSettingsListFragment.isVisible()) {
            mRadioSettingsListFragment.cursorMoveDownList(stepSize);
        } else if (mDabAnnouncementSettingsFragment != null && mDabAnnouncementSettingsFragment.isVisible()) {
            mDabAnnouncementSettingsFragment.cursorMoveDownList(stepSize);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unhandled fragments");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune nobe scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        if (mRadioSettingsListFragment != null && mRadioSettingsListFragment.isVisible()) {
            mRadioSettingsListFragment.cursorMoveUpList(stepSize);
        } else if (mDabAnnouncementSettingsFragment != null && mDabAnnouncementSettingsFragment.isVisible()) {
            mDabAnnouncementSettingsFragment.cursorMoveUpList(stepSize);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unhandled ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to previous screen when back button is selected
     * @param type : type of back pressed
     */
    @Override
    public void onBackButtonSelected(List<SettingsListItem> items, boolean type) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_ON_BACK_BUTTON_SELECTED,
                items.toString());
        if (getActivity() != null) {
            mRadioSettingsItemList.clear();
            mDabSettingsItemList.clear();
            Fragment instance =
                    getChildFragmentManager().findFragmentById(R.id.frame_layout_settings_container);
            updateRadioSettingsListChanges(instance, items, type);
            if (instance instanceof RadioSettingsListFragment) {
                mParentListener.onBackButtonSelected();
            } else if (instance instanceof DabAnnouncementSettingsFragment) {
                replaceRadioSetupFragment();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid Fragment");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to play sound on list item click.
     */
    @Override
    public void onClickDisableItem() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
    }

    /**
     * @breif Method used to send Responce to service
     * @param items  : List item to send
     * @param type   : type of event
     */
    @Override
    public void sendServiceResponse(List<SettingsListItem> items, boolean type) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SERVICE_RESPONCE_SIZE,
                items.size());
        if (getActivity() != null) {
            androidx.fragment.app.Fragment instance =
                    getChildFragmentManager().findFragmentById(R.id.frame_layout_settings_container);
            if (type && items.get(MediaConstants.INDEX_ZERO).getListItemState() == MediaConstants
                    .SettingsListState.ENABLED) {
                mAnnouncementType.add(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "TYPE_RDS_TRAFFIC is ENABLED");
            }
            updateRadioSettingsListChanges(instance, items, type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list.
     */
    @Override
    public void setAnnouncementUpdateOnDisable(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_ANNOUNCEMENT_DISABLE,
                announcementSettingInfoList.toString());
        TraceLog.log(Log.INFO, TAG, "setAnnouncementUpdateOnDisable type :"
                + announcementSettingInfoList);
        TraceLog.log(Log.INFO, TAG, "mDabSettingsItemList SIZE :" + mDabSettingsItemList.size());
        List<Integer> announcementList = new ArrayList<>();
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfoList) {
            announcementList.add(announcementSettingInfo.getType());
        }
        if (mAnnouncementType.contains(RadioConstants.AnnouncementType
                .TYPE_RDS_TRAFFIC) && !announcementList.contains(RadioConstants.AnnouncementType
                .TYPE_RDS_TRAFFIC)) {
            if (mRadioSettingsListFragment != null) {
                mRadioSettingsListFragment.setAnnouncementUpdateOnDisable(announcementSettingInfoList);
            }
        } else {
            if (mDabAnnouncementSettingsFragment != null) {
                mDabAnnouncementSettingsFragment.setDabAnnouncementUpdateOnDisable(announcementList);
            }
        }
        updateListOnAnnouncementUpdate(announcementSettingInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the List when announcement disable button is clicked
     * @param announcementSettingInfoList : Announcement list
     */
    public void updateListOnAnnouncementUpdate(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateListOnAnnouncementUpdate type :"
                + announcementSettingInfoList.toString());
        mAnnouncementType.clear();
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfoList) {
            mAnnouncementType.add(announcementSettingInfo.getType());
        }

        TraceLog.log(Log.INFO, TAG, "mAnnouncementType  size : " + mAnnouncementType.size());
        TraceLog.log(Log.INFO, TAG, "mAnnouncementTypes " + mAnnouncementType);
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update radio settings list changes to service
     * @param instance          : current fragment instance
     * @param settingsListItems : settings list items
     */
    private void updateRadioSettingsListChanges(Fragment instance, List<SettingsListItem> settingsListItems,
                                                boolean value) {
        TraceLog.entryLog();
        if (instance != null && instance.isAdded()) {
            mLogUtility.info(DabHmiLogIds.DAB_SETTINGS_INSTANCE_NAME,
                    instance.getChildFragmentManager().getFragments().getClass().getSimpleName());
        }
        mLogUtility.info(DabHmiLogIds.DAB_ON_UPDATE_SETTING_LIST_CHANGE,
                settingsListItems.toString());
        List<AnnouncementSettingInfo> announcementSettingInfoList = new ArrayList<>();

        if (instance instanceof RadioSettingsListFragment || mClickDabAnnouncementCategory) {
            mClickDabAnnouncementCategory = false;
            if (settingsListItems.size() != RadioConstants.ZERO_VALUE) {

                if (ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
                    updateSettingsWithDabPresence(settingsListItems, value, announcementSettingInfoList);
                } else {
                    // code for Region for NO Dab Presence Region
                    updateSettingsWithOutDabPresence(settingsListItems, value, announcementSettingInfoList);
                }
            }
        } else if (instance instanceof DabAnnouncementSettingsFragment) {
            for (int i = MediaConstants.CONST_ZERO; i < settingsListItems.size(); i++) {
                if (settingsListItems.get(i).getListItemState() == MediaConstants.SettingsListState.ENABLED) {
                    AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
                    switch (i) {
                        case MediaConstants.INDEX_ZERO:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
                            break;
                        case MediaConstants.INDEX_ONE:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS);
                            break;
                        case MediaConstants.INDEX_TWO:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT);
                            break;
                        case MediaConstants.INDEX_THREE:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH);
                            break;
                        case MediaConstants.INDEX_FOUR:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION);
                            break;
                        case MediaConstants.INDEX_FIVE:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH);
                            break;
                        case MediaConstants.INDEX_SIX:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT);
                            break;
                        case MediaConstants.INDEX_SEVEN:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT);
                            break;
                        case MediaConstants.INDEX_EIGHT:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH);
                            break;
                        case MediaConstants.INDEX_NINE:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE);
                            break;
                        case MediaConstants.INDEX_TEN:
                            announcementSettingInfo.setType(
                                    RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH);
                            break;
                        default:
                            break;

                    }
                    announcementSettingInfoList.add(announcementSettingInfo);
                }
            }
            AnnouncementSettingInfo announcementSettingPtyAlarm = new AnnouncementSettingInfo();
            announcementSettingPtyAlarm.setType(
                    RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM);
            announcementSettingInfoList.add(announcementSettingPtyAlarm);

            mAfStatus = mRadioSettingPresenter.getAfStatus();
            mRegionalStatus = mRadioSettingPresenter.getServiceFollowing();
            mRadioSettingPresenter.setAnnouncementType(announcementSettingInfoList);
            mRadioSettingPresenter.setServiceFollowingType(mRegionalStatus);
            mRadioSettingPresenter.setAfType(mAfStatus);
            List<AnnouncementSettingInfo> mAnnouncementSettingInfoList = mRadioSettingPresenter.getAnnouncementType();
            mAnnouncementType.clear();
            for (AnnouncementSettingInfo announcementSettingInfoo : mAnnouncementSettingInfoList) {
                mAnnouncementType.add(announcementSettingInfoo.getType());
            }
            mLogUtility.info(DabHmiLogIds.DAB_SETTINGS_DATA,
                    "mAnnouncementType size " + mAnnouncementType.size()
                            + " mAfStatus" + mAfStatus + " mRegionalStatus" + mRegionalStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Unhandled case");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update setting without dab presence to FW
     * @param settingsListItems             : settings list
     * @param value                         : status for back button click
     * @param announcementSettingInfoList   : Announcement list
     */
    private void updateSettingsWithOutDabPresence(List<SettingsListItem> settingsListItems, boolean value,
                                                  List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_DAB_PRESENCE_TYPE,
                "WITHOUT DAB PRESENCE");
        AnnouncementSettingInfo announcementRdsInfo = new AnnouncementSettingInfo();
        announcementRdsInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        if (settingsListItems.get(MediaConstants.INDEX_ZERO).getListItemState()
                == MediaConstants.SettingsListState.ENABLED) {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "HMI  ENABLED");
            announcementRdsInfo.setPriority(RadioConstants.TRAFFIC_ENABLE);
            mRadioSettingPresenter.setTaStatus(true);
        } else if (settingsListItems.get(MediaConstants.INDEX_ZERO).getListItemState()
                == MediaConstants.SettingsListState.DISABLED) {
            announcementRdsInfo.setPriority(RadioConstants.TRAFFIC_DISABLE);
            mRadioSettingPresenter.setTaStatus(false);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "case not handled");
        }
        announcementSettingInfoList.add(announcementRdsInfo);
        AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
        announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
        if (value) {
            mLogUtility.info(DabHmiLogIds.DAB_ANNOUNCEMENT_DISABLE_TYPE,
                    "DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON");
            announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ANNOUNCEMENT_DISABLE_TYPE,
                    "DAB_ANNOUNCEMENT_DISABLE");
            announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE);
        }
        announcementSettingInfoList.add(announcementSettingInfo);
        mRadioSettingPresenter.setAnnouncementType(announcementSettingInfoList);
        mRadioSettingPresenter.setServiceFollowingType(settingsListItems
                .get(MediaConstants.INDEX_TWO).getListItemState());
        mRadioSettingPresenter.setAfType(settingsListItems.get(MediaConstants.INDEX_ONE).getListItemState());
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update setting with dab presence to FW
     * @param settingsListItems             : settings list
     * @param value                         : status for back button click
     * @param announcementSettingInfoList   : Announcement list
     */
    private void updateSettingsWithDabPresence(List<SettingsListItem> settingsListItems, boolean value,
                                               List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_DAB_PRESENCE_TYPE,
                "WITH DAB PRESENCE");
        AnnouncementSettingInfo announcementRdsInfo = new AnnouncementSettingInfo();
        announcementRdsInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        if (settingsListItems.get(MediaConstants.INDEX_ZERO).getListItemState()
                == MediaConstants.SettingsListState.ENABLED) {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "HMI  ENABLED");
            announcementRdsInfo.setPriority(RadioConstants.TRAFFIC_ENABLE);
            mRadioSettingPresenter.setTaStatus(true);
        } else if (settingsListItems.get(MediaConstants.INDEX_ZERO).getListItemState()
                == MediaConstants.SettingsListState.DISABLED) {
            announcementRdsInfo.setPriority(RadioConstants.TRAFFIC_DISABLE);
            mRadioSettingPresenter.setTaStatus(false);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "case not handled");
        }
        announcementSettingInfoList.add(announcementRdsInfo);
        if (settingsListItems.get(MediaConstants.INDEX_ONE).getListItemState()
                == MediaConstants.SettingsListState.ENABLED) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
            if (value) {
                announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON);
            } else {
                announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_ENABLE);
            }
            announcementSettingInfoList.add(announcementSettingInfo);
            mLogUtility.info(DabHmiLogIds.DAB_ANNOUNCEMENT_ENABLE,
                    "DAB_ANNOUNCEMENT_ENABLE value" + value);
        } else if (settingsListItems.get(MediaConstants.INDEX_ONE).getListItemState()
                == MediaConstants.SettingsListState.DISABLED) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
            if (value) {
                mLogUtility.info(DabHmiLogIds.DAB_ANNOUNCEMENT_DISABLE_TYPE,
                        "DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON");
                announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ANNOUNCEMENT_DISABLE_TYPE,
                        "DAB_ANNOUNCEMENT_DISABLE");
                announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE);
            }
            announcementSettingInfoList.add(announcementSettingInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unHandled case");
        }
        mRadioSettingPresenter.setAnnouncementType(announcementSettingInfoList);
        mRadioSettingPresenter.setServiceFollowingType(settingsListItems
                .get(MediaConstants.INDEX_FOUR).getListItemState());
        mRadioSettingPresenter.setAfType(settingsListItems.get(MediaConstants.INDEX_THREE).getListItemState());
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to add RadioSettingsListFragment to view.
     */
    private void replaceRadioSetupFragment() {
        TraceLog.entryLog();
        getRadioSettingsListItems();
        FragmentTransaction fragmentTransaction = getChildFragmentManager()
                .beginTransaction();
        mRadioSettingsListFragment = new RadioSettingsListFragment(this);
        mRadioSettingsListFragment.setDabAnnouncementSettingsClickListner(this);
        fragmentTransaction.replace(R.id.frame_layout_settings_container, mRadioSettingsListFragment,
                RadioSettingsListFragment.class.getSimpleName()).commit();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DabAnnouncementSettingsFragment to view.
     */
    private void replaceDabAnnouncementSettingsFragment() {
        TraceLog.entryLog();
        getDabSettingsListItems();
        FragmentTransaction fragmentTransaction = getChildFragmentManager()
                .beginTransaction();
        mDabAnnouncementSettingsFragment = new DabAnnouncementSettingsFragment(this);
        fragmentTransaction.replace(R.id.frame_layout_settings_container,
                mDabAnnouncementSettingsFragment, DabAnnouncementSettingsFragment.class.getName())
                .commit();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of radio settings list items
     */
    private void getRadioSettingsListItems() {
        TraceLog.entryLog();
        String[] radioSettingsList = DabUtilities.getRadioSettingsListFromResource(getContext());
        mLogUtility.info(DabHmiLogIds.RADIO_SETUP_LIST_SIZE,
                "radioSettingsList" + radioSettingsList.length);
        for (int i = MediaConstants.CONST_ZERO; i < radioSettingsList.length; i++) {
            SettingsListItem settingsListItem = new SettingsListItem(i, MediaConstants.SettingsListState.DISABLED);
            settingsListItem.setListItemName(radioSettingsList[i]);
            mRadioSettingsItemList.add(settingsListItem);
        }
        if (ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
            mRadioSettingsItemList.get(MediaConstants.INDEX_ZERO).setListItemState(
                    mAnnouncementType.contains(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC)
                            ? MediaConstants.SettingsListState.ENABLED :
                            MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_ONE).setListItemState(
                    mAnnouncementType.contains(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT)
                            ? MediaConstants.SettingsListState.ENABLED :
                            MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_TWO).setListItemState(
                    mAnnouncementType.contains(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT)
                            ? MediaConstants.SettingsListState.ENABLED :
                            MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_THREE).setListItemState(mAfStatus
                    == MediaConstants.SettingsListState.ENABLED ? MediaConstants.SettingsListState.ENABLED :
                    MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_FOUR).setListItemState(mRegionalStatus
                    == MediaConstants.SettingsListState.ENABLED ? MediaConstants.SettingsListState.ENABLED :
                    MediaConstants.SettingsListState.DISABLED);
        } else {
            mRadioSettingsItemList.get(MediaConstants.INDEX_ZERO).setListItemState(
                    mAnnouncementType.contains(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC)
                            ? MediaConstants.SettingsListState.ENABLED :
                            MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_ONE).setListItemState(mAfStatus
                    == MediaConstants.SettingsListState.ENABLED ? MediaConstants.SettingsListState.ENABLED :
                    MediaConstants.SettingsListState.DISABLED);
            mRadioSettingsItemList.get(MediaConstants.INDEX_TWO).setListItemState(mRegionalStatus
                    == MediaConstants.SettingsListState.ENABLED ? MediaConstants.SettingsListState.ENABLED :
                    MediaConstants.SettingsListState.DISABLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of dab announcement settings list items
     */
    private void getDabSettingsListItems() {
        TraceLog.entryLog();
        String[] radioSettingsList = DabUtilities.getDabAnnouncementSettingsListFromResource(getContext());
        for (int i = MediaConstants.CONST_ZERO; i < radioSettingsList.length; i++) {
            SettingsListItem settingsListItem = new SettingsListItem(i,
                    MediaConstants.SettingsListState.DISABLED);
            settingsListItem.setListItemName(radioSettingsList[i]);
            mDabSettingsItemList.add(settingsListItem);
        }
        TraceLog.log(Log.INFO, TAG, "getDabSettingsListItems  :  size:" + mAnnouncementType.size());
        mDabSettingsItemList.get(MediaConstants.INDEX_ZERO).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_ALARM)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_ONE).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_EVENT_ANNOUNCEMENTS)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_TWO).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_FIANANCIAL_REPORT)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_THREE).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_NEWS_FLASH)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_FOUR).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_PROGRAM_INFORMATION)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_FIVE).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_ROAD_TRAFFIC_FLASH)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_SIX).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_SPECIAL_EVENT)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_SEVEN).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_SPORT_REPORT)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_EIGHT).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_TRANSPORT_FLASH)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_NINE).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_WARNING_AND_SERVICE)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsItemList.get(MediaConstants.INDEX_TEN).setListItemState(
                mAnnouncementType.contains(RadioConstants.AnnouncementType
                        .TYPE_DAB_AREA_WEATHER_FLASH)
                        ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        TraceLog.exitLog();
    }
}
