package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

/**
 * @file        IDabReplaceMethods.java
 * @brief       This file contains the DabReplaceMethods interface methods
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */
public interface IDabReplaceMethods {

    /**
     * @brief This function will be used to set the genre childFragment
     * @param position  : position
     * @param name      : name
     */
    default void replaceGenreChildListFragment(int position, String name) {

    }

    /**
     * @brief This function will be used to set the Ensemble childFragment
     * @param position  : position
     * @param name      : name
     */
    default void replaceEnsambleSubListFragment(int position,
                                                String name) {

    }

}
