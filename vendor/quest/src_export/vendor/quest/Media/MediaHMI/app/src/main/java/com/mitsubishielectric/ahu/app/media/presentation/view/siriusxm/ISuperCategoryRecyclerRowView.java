/**
 * @file        ISuperCategoryRecyclerRowView.java
 * @brief       This file contains the super category presenter interface methods for recycler adapter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmBrowseSuperCategoryPresenterImpl;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseSuperCategoryPresenterImpl}.
 */
public interface ISuperCategoryRecyclerRowView {

    /**
     * @bried Method for setting the title name in superCategory list.
     * @param title : Name of the super category item.
     */
    void setTitle(String title);

    /**
     * @bried Method for setting the icon in superCategory list.
     * @param uri : Uri of the super category icon.
     */
    void setIcon(String uri);

    /**
     * @bried Method for setting the visibility for icon.
     * @param visibility : Int value for visibility.
     */
    void setIconVisibility(int visibility);

    /**
     * @bried Method for setting the for you icon in superCategory list.
     */
    void setForYouIcon();
}
