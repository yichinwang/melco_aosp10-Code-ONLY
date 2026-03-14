/**
 * @file        IPageLoaderListener.java
 * @brief       This Class provides Interface details of Climate Front Base Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

/**
 * Interface o update the child page loading status.
 */
public interface IPageLoaderListener {

    /**
     * @breif Method to load the child page loading status.
     * @param childPageId Current child page id.
     */
    void onChildPageLoaded(int childPageId);

    /**
     * @breif Method to load the child page loading status.
     * @param childPageId Current child page id.
     */
    void onChildPageRemoved(int childPageId);
}
