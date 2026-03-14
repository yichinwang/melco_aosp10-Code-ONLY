
/**
 * @file        IDabBrowseGenreListPresenter.java
 * @brief       This file contains the Genre List Dab presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabGenrePtyData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseGenreListPresenterImp}.
 */
public interface IDabBrowseGenreListPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method used for get Genre List.
     * @param  band     : Band Id.
     * @param genreList :Genre String array.
     * @return List     : Genre list.
     */
    List<DabGenrePtyData> getGenreList(int band, String[] genreList);

    /**
     * @brief  Getting Genre of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);


}