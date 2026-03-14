/**
 * @file        PermissionManager.java
 * Class used to check permission for alexa adapter.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.Context;

/**
 * Class used to check permission for alexa adapter.
 */
public class PermissionManager {

    /**
     * Variable to store the object of permission manager.
     */
    private static PermissionManager sInstance;

    /**
     * Variable to store the object of context.
     */
    private Context mContext;

    /**
     * Variable to store the object of sam manager.
     */
    private final AlexaSamManager mSamManager;

    /**
     * Constructor of permission manager.
     */
    private PermissionManager() {
        mSamManager = AlexaSamManager.getInstance();
    }

    /**
     * Method to get the instance of permission manager.
     * @return instance of permission manager.
     */
    public static PermissionManager getInstance() {
        if (sInstance == null) {
            sInstance = new PermissionManager();
        }
        return sInstance;
    }

    /**
     * Method to init the permission manager.
     * @param context : context.
     */
    public void init(Context context) {
        mContext = context;
    }

    /**
     * Permission check for melco apps.
     */
    public void checkForMelcoPermission() {
        if (!mSamManager.getSamState()) {
            mContext.enforceCallingPermission(Constants.PERMISSION_ACCESS_MELCO_APPS,
                    Constants.PERMISSION_MESSAGE);
        }
    }

    /**
     * Permission check for alexa apps.
     */
    public void checkForAlexaAppPermission() {
        if (!mSamManager.getSamState()) {
            mContext.enforceCallingPermission(Constants.PERMISSION_FCA_PERMISSION_ALEXA_APPS,
                    Constants.PERMISSION_MESSAGE);
        }
    }
}
