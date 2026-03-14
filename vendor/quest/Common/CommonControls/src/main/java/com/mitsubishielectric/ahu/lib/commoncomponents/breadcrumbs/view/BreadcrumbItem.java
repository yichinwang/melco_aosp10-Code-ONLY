/**
 * @file        BreadcrumbItem.java
 * @brief       This class creates a BreadcrumbItem for using in BreadcrumbsView
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.breadcrumbs.view;

import android.os.Bundle;

/**
 * @brief Class that stores name and associated data for single breadcrumbs item.
 */
public final class BreadcrumbItem {

    /**
     * Displayed name in Breadcrumbs view.
     */
    private String mBreadcrumbTitle;

    /**
     * Unique identifier for breadcrumbs item
     */
    private int mItemIdentifier;

    /**
     * Data Associated with Breadcrumb Item.
     */
    private Bundle mItemData;

    /**
     * @brief Constructor for BreadcrumbItem
     * @param breadcrumbTitle : Name displayed in Breadcrumbs view
     * @param identifier : Unique identifier for Breadcrumbs item.
     */
    public BreadcrumbItem(String breadcrumbTitle, int identifier) {
        this.mBreadcrumbTitle = breadcrumbTitle;
        this.mItemIdentifier = identifier;
    }

    /**
     * @brief Constructor for BreadcrumbItem
     * @param name : Name displayed in Breadcrumbs view
     * @param identifier : Unique identifier for Breadcrumbs item.
     * @param data : Data Associated with Breadcrumb item.
     */
    public BreadcrumbItem(String name, int identifier, Bundle data) {
        this.mBreadcrumbTitle = name;
        this.mItemIdentifier = identifier;
        this.mItemData = data;
    }

    /**
     * @brief Function for getting breadcrumbs name
     * @return String : Name displayed in Breadcrumbs view
     */
    public String getName() {
        return mBreadcrumbTitle;
    }

    /**
     * @brief Function for getting breadcrumbs data
     * @return Bundle : Data Associated with Breadcrumb item.
     */
    public Bundle getData() {
        return mItemData;
    }

    /**
     * @brief Function for getting breadcrumbs identifier
     * @return int : Identifier Associated with Breadcrumb item.
     */
    public int getIdentifier() {
        return mItemIdentifier;
    }
}