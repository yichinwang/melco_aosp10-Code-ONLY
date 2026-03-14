
/**
 * @file        IDabBrowseGenreListView.java
 * @brief       This file contains the Genre List view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabGenreManagerFragment}.
 */
public interface IDabBrowseGenreListView extends IMediaBaseView {

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);
}
