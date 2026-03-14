/**
 * @file        ISiriusxmSetNotificationPresenter.java
 * @brief       This file contains the set notification presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;

/**
 * @brief This interface is for
 *        {@link SiriusxmSetNotificationPresenterImpl}.
 */
public interface ISiriusxmSetNotificationPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to add/remove siriusxm artist alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    int addArtistAlert(int addOrRemove);

    /**
     * @brief  Method to add/remove siriusxm song alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    int addSongAlert(int addOrRemove);

    /**
     * @brief Method to get current count of artist and song alert.
     * @return int : current artist and song alert count.
     */
    int getCurrentArtistSongAlertCount();

    /**
     * @brief Method to add sports team alert.
     * @param teamId : Sports team id.
     * @param leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    int addSportsTeamAlert(int teamId, int leagueId);

    /**
     * @brief Method to remove sports team alert.
     * @param teamId : Sports team id.
     * @param leagueId : Sports team leagueId.
     * @return int : Status of the api call.
     */
    int removeSportsTeamAlert(int teamId, int leagueId);

}
