/**
 * @file        SiriusxmSetNotificationPresenterImpl.java
 * @brief       This file contains the set notification presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSetNotificationModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmSetNotificationModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSetNotificationView;

/**
 * @brief Implementation of siriusxm Set notification Presenter class.
 *        This class contain implementation for siriusxm Set Notification presenter class.
 */
public class SiriusxmSetNotificationPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmSetNotificationPresenter {

    /**
     * variable store object of ISiriusxmSetNotificationModel.
     */
    private ISiriusxmSetNotificationModel mSiriusxmSetNotificationModel;

    /**
     * @brief SiriusxmSetNotificationPresenterImpl constructor.
     * @param siriusxmSetNotificationView : Object to hold ISiriusxmSetNotificationView
     */
    public SiriusxmSetNotificationPresenterImpl(ISiriusxmSetNotificationView siriusxmSetNotificationView) {
        mSiriusxmSetNotificationModel = new SiriusxmSetNotificationModelImpl(this);
    }

    /**
     * @brief  Method to add/remove siriusxm song alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addSongAlert(int addOrRemove) {
        return mSiriusxmSetNotificationModel.addSongAlert(addOrRemove);
    }

    /**
     * @brief  Method to add/remove siriusxm artist alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addArtistAlert(int addOrRemove) {
        return mSiriusxmSetNotificationModel.addArtistAlert(addOrRemove);
    }

    /**
     * @brief  Method to get current count of artist and song alert.
     * @return int : current artist and song alert count.
     */
    public int getCurrentArtistSongAlertCount() {
        return mSiriusxmSetNotificationModel.getCurrentArtistSongAlertCount();
    }

    /**
     * @brief Method to add sports team alert.
     * @param teamId : Sports team id.
     * @param leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    @Override
    public int addSportsTeamAlert(int teamId, int leagueId) {
        return mSiriusxmSetNotificationModel.addSportsTeamAlert(teamId, leagueId);
    }

    /**
     * @brief Method to remove sports team alert.
     * @param teamId : Sports team id.
     * @param leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    @Override
    public int removeSportsTeamAlert(int teamId, int leagueId) {
        return mSiriusxmSetNotificationModel.removeSportsTeamAlert(teamId, leagueId);
    }
}
