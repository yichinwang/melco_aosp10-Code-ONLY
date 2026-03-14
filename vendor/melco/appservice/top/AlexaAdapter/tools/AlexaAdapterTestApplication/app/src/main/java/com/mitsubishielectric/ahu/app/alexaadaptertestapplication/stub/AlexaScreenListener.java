/**
 * @file       AlexaScreenListener.java
 * @brief      AlexaScreenListener will handle callbacks methods from DVM.
 * @copyright  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Neethu Anand.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub;


import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaScreenCallback;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;

public class AlexaScreenListener extends IAlexaAdapterScreenListener.Stub {
    private IAlexaScreenCallback mAlexaScreenCallbacks = null;

    /**
     * @brief Method to register IAlexaScreenCallback to notify callbacks received from AlexaAdapter.
     * @param alexaScreenCallback : Object of IAlexaMediaCallback.
     */
    public void register(IAlexaScreenCallback alexaScreenCallback) {
        mAlexaScreenCallbacks = alexaScreenCallback;
    }

    @Override
    public void onDisplayCardStatusChanged(boolean status) {
        if (mAlexaScreenCallbacks != null) {
            mAlexaScreenCallbacks.onDisplayCardStatusChanged(status);
        }
    }
}
