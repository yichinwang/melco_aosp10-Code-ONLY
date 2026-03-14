/**
 * @file        SiriusxmSettingsModelImpl.java
 * @brief       This file contains the siriusxm setting model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISiriusxmSettingsPresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmSettingsModelImpl class.
 */
public class SiriusxmSettingsModelImpl extends MediaBaseModelImpl implements
        ISiriusxmSettingsModel {
    /**
     * Variable to store object of ISiriusxmSettingsPresenter
     */
    private ISiriusxmSettingsPresenter mSiriusxmSettingsPresenter;

    /**
     * @brief SiriusxmSettingsModelImpl constructor.
     * @param siriusxmSettingsPresenter : Object of ISiriusxmSettingsPresenter.
     */
    public SiriusxmSettingsModelImpl(ISiriusxmSettingsPresenter siriusxmSettingsPresenter) {
        mSiriusxmSettingsPresenter = siriusxmSettingsPresenter;
        initBaseModel(mSiriusxmSettingsPresenter);
    }

    /**
     * @brief  Method to get siriusxm setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    public List<SiriusxmSettingsListItem> getAvailableSiriusxmSettingsListCategory() {
        List<SiriusxmSettingsListItem> siriusxmSettingsListItems = new ArrayList<>();
        SourceStateInfo sourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
        if (sourceStateInfo != null) {
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.ACCOUNT_ALL_ACCESS, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS));
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.NOTIFICATIONS, MediaConstants.SettingsListState.ENABLED,
                    SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON));
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.MANAGE_NOTIFICATIONS, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL));
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.BLOCK_EXPLICIT, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON));
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.TUNE_START, MediaConstants.SettingsListState.ENABLED,
                    SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON));
            siriusxmSettingsListItems.add(new SiriusxmSettingsListItem(SiriusXmConstants
                    .SiriusxmSettingsList.SIRIUSXM_HELP_SUPPORT, MediaConstants.SettingsListState
                    .ENABLED, SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL));
        }
        return siriusxmSettingsListItems;
    }
}