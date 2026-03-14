/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.base;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;

import java.util.List;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public interface HomePagesChangeListener {

    /**
     * Add the page to the end
     *
     * @param layoutType
     */
    void onAddPage(PageLayoutType layoutType);

    /**
     * Remove the pages by provided indexes
     *
     * @param pageIndexes
     */
    void onRemovePages(List<Integer> pageIndexes);


    /**
     * Remove current page
     *
     */
    void onRemovePageCurrent();

    /**
     * Return removed page
     */
    void onUndoRemovePageCurrent();



    /**
     * Callback for moving pages to new indexes
     *
     *
     * @param newIndexes list of indexes mapping
     */
    void onReorderPages(List<Integer> newIndexes);
}