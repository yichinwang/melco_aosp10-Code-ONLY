/**
 * @file        PhoneServiceData.java
 * @brief       This file is used get and set the callbacks related information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Intent;
import android.os.Bundle;

/**
 * @brief This class is used get and set the callbacks related information.
 */
public class PhoneServiceData {

    /**
     * Represents the Bundle.
     */
    private Bundle mBundle;

    /**
     * Represents the Intent.
     */
    private Intent mIntent;

    /**
     * Represents the StartId.
     */
    private int mStartId;

    /**
     * Represents the Start Command Flag.
     */
    private int mStartCommandFlag;

    /**
     * @brief Constructor of PhoneData class
     *
     */
    public PhoneServiceData() {
        //Empty Constructor.
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param implicitIntent : object of Intent
     * @param bundle : object of Bundle
     */
    public void setSendIntentToHmi(Intent implicitIntent, Bundle bundle) {
        mIntent = implicitIntent;
        mBundle = bundle;
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param intent : Contains the start command Intent
     * @param flags : Contains the start command flag
     * @param startId : Contains the start Id
     */
    public void setStartCommandValues(Intent intent, int flags, int startId) {
        mIntent = intent;
        mStartCommandFlag = flags;
        mStartId = startId;
    }

    /**
     * @brief Method used for getting the Intent.
     * @return Intent : Returns the intent.
     */
    public Intent getIntent() {
        return mIntent;
    }

    /**
     * @brief Method used for getting the bundle.
     * @return Bundle : Returns the Bundle.
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief Method used for getting the StartCommandFlag.
     * @return int : Returns the StartCommandFlag.
     */
    public int getStartCommandFlag() {
        return mStartCommandFlag;
    }

    /**
     * @brief Method used for getting the StartId.
     * @return int : Returns the StartId.
     */
    public int getStartId() {
        return mStartId;
    }

}
