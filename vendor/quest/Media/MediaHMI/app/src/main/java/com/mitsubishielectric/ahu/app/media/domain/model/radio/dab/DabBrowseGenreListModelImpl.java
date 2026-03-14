
/**
 * @file        DabBrowseGenreListModelImpl.java
 * @brief       This file contains the Genre List model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;

import java.util.List;

/**
 * @brief Implementation for DabBrowseGenreListModelImpl class.
 *        It contains the implementations required Genre List Model.
 */
public class DabBrowseGenreListModelImpl extends MediaBaseModelImpl
        implements IDabBrowseGenreListModel {

    /**
     * @brief Get the Genre items from service.
     * @return List : Genre list.
     */
    @Override
    public List<PtyInfo> getGenreList(int band) {
        return getRadioHmiServiceInterface().getGenreList(band);
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        getRadioHmiData().setPtyListForGenre(ptyList);
        return getRadioHmiServiceInterface().setFilteredStationListByPty(band, ptyList);
    }
}
