/**
 * @file        AlexaScreenInterface
 * Class used to send data from handle alexa app.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Anand
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.RemoteException;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Class used to send data to handle DVM.
 */
public class AlexaScreenInterface  {
    /**
     * Variable to store the single ton object of app manager.
     */
    private static AlexaScreenInterface sInstance;
    /**
     * Variable to store the screen status name.
     */
    private boolean mStatus = false;
    /**
     * AlexaAdapterScreen event listeners.
     */
    @NonNull
    private final List<IAlexaAdapterScreenListener> mAlexaScreenAppListeners = new CopyOnWriteArrayList<>();

    /**
     * Member variable to store the instance of log utility.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Constructor for {@link AlexaScreenInterface}
     */
    public AlexaScreenInterface() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method used to add new alexa screen listener.
     * @param listener : listener object.
     */
    public void addScreenListener(IAlexaAdapterScreenListener listener) {
        synchronized (mAlexaScreenAppListeners) {
            if (listener != null) {
                mAlexaScreenAppListeners.add(listener);
                setDisplayCardStatus(mStatus);
            }
        }
    }

    /**
     * Returns AlexaScreenInterface instance.
     * @return AlexaScreenInterface instance
     */
    public static synchronized AlexaScreenInterface getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaScreenInterface();
        }
        return sInstance;
    }

    /**
     * send Display Card Status to DVM
     * @param status : status
     */
    public void setDisplayCardStatus(boolean status) {
        synchronized (mAlexaScreenAppListeners) {
            mStatus = status;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_DISPLAY_CARD_STATUS,
                    "AlexaScreenInterface =>  setDisplayCardStatus" + status);
            for (IAlexaAdapterScreenListener appScreenListener : mAlexaScreenAppListeners) {
                try {
                    appScreenListener.onDisplayCardStatusChanged(mStatus);
                } catch (RemoteException e) {
                    mLogUtility.warn(AlexaAdapterServiceLogId.AAS_EXCEPTION_LOG, "RemoteException: ", e);
                }
            }
        }
    }
}