/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public interface PageRepository {

    /**
     * Callback for listening to changes in repository
     */
    interface UpdateCallback {
        void onPagesUpdated(List<Page> pages);

        void onPagesUpdated(String pages);
    }

    /**
     * Starts observing changes to repository
     *
     * @param callback - changes observer
     */
    void subscribeUpdate(UpdateCallback callback);

    /**
     * Stops observing changes to repository
     *
     * @param callback - changes observer
     */
    void unsubscribeUpdate(UpdateCallback callback);

    /**
     * Stops observing account changes
     */
    void unsubscribeAccountUpdate();

    /**
     * Gets the list of pages from repository for active user
     *
     * @return list of pages
     */
    List<Page> getPages();

    /**
     * Saves the provided List of pages.
     *
     * @param pages page to save
     */
    void savePages(List<Page> pages);

    /**
     * Saves the provided Json String of pages.
     *
     * @param pages page to save
     */
    void savePages(String pages);
}
