/**
 * @file        SiriusxmSettingsPresenterImpl.java
 * @brief       This file contains the siriusxm settings presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.model.ISiriusxmSettingsModel;
import com.mitsubishielectric.ahu.app.media.domain.model.SiriusxmSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISiriusxmSettingsView;

import java.util.List;

/**
 * @brief Implementation of SiriusxmSettingsPresenterImpl class.
 */
public class SiriusxmSettingsPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmSettingsPresenter {
    /**
     * variable store object of ISiriusxmSettingsView
     */
    private ISiriusxmSettingsView mSiriusxmSettingsView;

    /**
     * variable store object of ISiriusxmSettingsModel.
     */
    private ISiriusxmSettingsModel mSiriusxmSettingsModel;

    /**
     * @brief SiriusxmSettingsPresenterImpl constructor.
     * @param siriusxmSettingsView : object of ISiriusxmSettingsView.
     */
    public SiriusxmSettingsPresenterImpl(ISiriusxmSettingsView siriusxmSettingsView) {
        mSiriusxmSettingsView = siriusxmSettingsView;
        mSiriusxmSettingsModel = new SiriusxmSettingsModelImpl(this);
        initBasePresenter(mSiriusxmSettingsView, mSiriusxmSettingsModel);
    }

    /**
     * @brief  Method to get available siriusxm list items.
     * @return {@List of SiriusxmSettingsListItem} : Array list of type SiriusxmSettingsListItem.
     */
    @Override
    public List<SiriusxmSettingsListItem> getAvailableSiriusxmSettingsListCategory() {
        return mSiriusxmSettingsModel.getAvailableSiriusxmSettingsListCategory();
    }
}
