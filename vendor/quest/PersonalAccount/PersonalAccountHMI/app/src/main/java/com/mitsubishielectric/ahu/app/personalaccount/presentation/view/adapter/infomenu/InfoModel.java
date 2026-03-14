/**
 * @file        InfoModel.java
 * @brief       Model class for info item.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen M.
 */


package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu;

import java.util.ArrayList;
import java.util.List;

/**
 * The type Info model.
 */
public class InfoModel {


    /**
     * The constant INVALID_DATA.
     */
    public static final int INVALID_DATA = 0;

    /**
     * The Info title.
     */
    private int mInfoTitle;
    /**
     * The Info drawable.
     */
    private int mInfoDrawable = INVALID_DATA;
    /**
     * The Info items.
     */
    private List<Integer> mInfoItems = new ArrayList<>();

    /**
     * Getter for property 'mInfoTitle'.
     *
     * @return Value for property 'mInfoTitle'.
     */
    public int getInfoTitle() {
        return mInfoTitle;
    }

    /**
     * Setter for property 'mInfoTitle'.
     *
     * @param infoTitle Value to set for property 'mInfoTitle'.
     */
    void setInfoTitle(int infoTitle) {
        this.mInfoTitle = infoTitle;
    }

    /**
     * Getter for property 'infoDrawable'.
     *
     * @return Value for property 'infoDrawable'.
     */
    public int getInfoDrawable() {
        return mInfoDrawable;
    }

    /**
     * Setter for property 'infoDrawable'.
     *
     * @param infoDrawable Value to set for property 'infoDrawable'.
     */
    void setInfoDrawable(int infoDrawable) {
        this.mInfoDrawable = infoDrawable;
    }

    /**
     * Getter for property 'infoItems'.
     *
     * @return Value for property 'infoItems'.
     */
    public List<Integer> getInfoItems() {
        return (List<Integer>) mInfoItems;
    }

    /**
     * Sets info items.
     *
     * @param infoItems the info items
     */
    void setInfoItems(List<Integer> infoItems) {
        this.mInfoItems = (List<Integer>) infoItems;
    }
}
