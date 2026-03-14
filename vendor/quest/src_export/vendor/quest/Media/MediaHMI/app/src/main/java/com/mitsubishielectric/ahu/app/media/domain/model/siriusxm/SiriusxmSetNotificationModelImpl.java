/**
 * @file      SiriusxmSetNotificationModelImpl.java
 * @brief     This file contains the Set notification model implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSetNotificationPresenter;

/**
 * @brief Implementation for SiriusxmSetNotificationModelImpl class.
 *        SiriusxmSetNotificationModelImpl contains the implementations required SetNotification Model.
 */
public class SiriusxmSetNotificationModelImpl extends MediaBaseModelImpl implements ISiriusxmSetNotificationModel {

    /**
     * @brief SiriusxmMetadataModelImpl constructor.
     */
    public SiriusxmSetNotificationModelImpl(ISiriusxmSetNotificationPresenter siriusxmSetNotificationPresenter) {
    }

    /**
     * @brief  Method to add/remove siriusxm artist alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addArtistAlert(int addOrRemove) {
        return getSiriusxmHmiServiceInterface().addArtistAlert(addOrRemove);
    }

    /**
     * @brief  Method to add/remove siriusxm song alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addSongAlert(int addOrRemove) {
        return getSiriusxmHmiServiceInterface().addSongAlert(addOrRemove);
    }

    /**
     * @brief  Method to get current count of artist and song alert.
     * @return int : current artist and song alert count.
     */
    public int getCurrentArtistSongAlertCount() {
        return getSiriusxmHmiServiceInterface().getCurrentArtistSongAlertCount();
    }

    /**
     * @brief  Method to add sports team alert.
     * @param  teamId : Sports team id.
     * @param  leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    @Override
    public int addSportsTeamAlert(int teamId, int leagueId) {
        return getSiriusxmHmiServiceInterface().addSportsTeamAlert(teamId, leagueId, MediaConstants.INVALID_POSITION);
    }

    /**
     * @brief  Method to remove sports team alert.
     * @param  teamId : Sports team id.
     * @param  leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    @Override
    public int removeSportsTeamAlert(int teamId, int leagueId) {
        return getSiriusxmHmiServiceInterface().removeSportsTeamAlert(teamId, leagueId,
                MediaConstants.INVALID_POSITION);
    }
}
