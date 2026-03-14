/**
 * @file        IDabBrowseGenreListModel.java
 * @brief       Interface for Genre List model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseGenreListModelImpl}.
 */
public interface IDabBrowseGenreListModel extends IMediaBaseModel {

    /**
     * @brief Get the Genre items from service.
     * @return List : Genre list.
     */
    List<PtyInfo> getGenreList(int band);

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);
}