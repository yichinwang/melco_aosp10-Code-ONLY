/**
 * @file        BroadCastReceiverUtility.java
 * @brief       BroadCastReceiverUtility used to handle loading popup and welcome popup
 *              registering and unregistering of broadcastreceiver..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Ashil
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.components;

import android.content.BroadcastReceiver;
import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * BroadCastReceiverUtility used to handle broadcast receivers unregistering.
 */
public class BroadCastReceiverUtility {

    /**
     * Static instance of BroadCastReceiverUtility
     */
    private static BroadCastReceiverUtility sInstance = null;

    /**
     *  List to store broadcast receivers
     */
    private static List<BroadcastReceiver> sReceivers = new ArrayList<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Method to get current instance of BroadCastReceiverUtility.
     * @return current instance.
     */
    public static BroadCastReceiverUtility getInstance() {
        if (sInstance == null) {
            sInstance = new BroadCastReceiverUtility();
        }
        return sInstance;
    }

    /**
     * Method to add receivers in the list
     * @param receiver receivers of another class
     */
    public void addReceivers(BroadcastReceiver receiver) {
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_UTILITY, "addReceivers " + receiver);
        if (receiver != null) {
            sReceivers.add(receiver);
        }
    }

    /**
     * Method to unregister receiver
     * @param receiver receiver
     * @param context context
     */
    public void unregisterReceiver(BroadcastReceiver receiver, Context context) {
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_UTILITY, "unregisterReceiver");
        if (sReceivers.contains(receiver)) {
            unregisterCustomReceivers(receiver, context);
            sReceivers.remove(receiver);
        }
    }

    /**
     * Method to unregister all receivers in the list
     * @param context context
     */
    public void unregisterAll(Context context) {
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_UTILITY,
                "unregisterAll size : " + sReceivers.size());
        ListIterator<BroadcastReceiver> iterator = sReceivers.listIterator();
        while (iterator.hasNext()) {
            unregisterCustomReceivers(iterator.next(), context);
        }
        sReceivers.clear();
    }

    /**
     * Method to unregister receivers
     * @param receiver receivers.
     * @param context context
     */
    private void unregisterCustomReceivers(BroadcastReceiver receiver, Context context) {
        try {
            mLogUtility.info(LogUtilityConstants.PA_BROADCAST_UTILITY,
                    "unregisterCustomReceivers receiver :" + receiver + " cntxt : " + context);
            context.unregisterReceiver(receiver);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            mLogUtility.info(LogUtilityConstants.PA_BROADCAST_UTILITY,
                    "exception : " + exception.getMessage());
        }
    }
}
