
/**
 * @file        DabGenrePtyData.java
 * @brief       This file contains the Genre List model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

/**
 * @brief Implementation for DabGenrePtyData class.
 *        It contains the implementations required Genre List Model.
 */
public class DabGenrePtyData {
    /**
     * Variable used to store Pty id.
     */
    private int mPtyId;

    /**
     * Variable used to store Genre name.
     */
    private String mGenreName;

    /**
     * Variable to store Genre code.
     */
    private int mGenre;

    /**
     *  Constructor to initialize class variables
     * @param ptyId      : Pty id.
     * @param genreName  : Genre name.
     * @param genreId    : Genre Id.
     */
    public DabGenrePtyData(int ptyId, String genreName, int genreId) {
        mPtyId = ptyId;
        mGenreName = genreName;
        mGenre = genreId;
    }

    /**
     * @brief  Method to get Genre code.
     * @return Int : Genre id.
     */
    public int getmGenre() {
        return mGenre;
    }

    /**
     * @brief  Method to get Pty id.
     * @return Int : Pty id.
     */
    public int getmPtyId() {
        return mPtyId;
    }

    /**
     * @brief  Method to get Genre name.
     * @return String : Genre name.
     */
    public String getmGenreName() {
        return mGenreName;
    }
}
