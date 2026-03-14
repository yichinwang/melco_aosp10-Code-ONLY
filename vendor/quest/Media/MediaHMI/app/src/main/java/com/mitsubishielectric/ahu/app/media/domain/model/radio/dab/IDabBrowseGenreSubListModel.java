
/**
 * @file        IDabBrowseGenreSubListModel.java
 * @brief       Interface for Genre Sub List model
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
 *        {@link DabBrowseGenreSubListModelImpl}.
 */
public interface IDabBrowseGenreSubListModel extends IMediaBaseModel {

    /**
     * @brief  Method used for requesting station list.
     * @param  band     : Band Id.
     * @param  index    : index.
     * @param  size     : size.
     */
    void requestGetStationList(int band, int index, int size, int sortMode);

    /**
     * @brief  Method to set the station list of selected genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);


    /**
     * @brief Method to get the selected genre
     * @return : PtyInfo List
     */
    List<PtyInfo> getPtyListForStationList();

}
