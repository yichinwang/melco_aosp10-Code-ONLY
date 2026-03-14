/**
 * @file ConnectionThread.java
 * @brief ConnectionThread is a runnable class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * Runnable class extended by child class for doing background tasks.
 */
public abstract class ConnectionThread implements Runnable {

    /**
     * Port address to which Socket communication done.
     */
    public static final int PORT = 59159;

    /**
     * Total length of byte array received for progress popup.
     */
    public static final int UDP_PACKET_MIN_LENGTH = 3;

    /**
     * Position of progress value in UDP packet.
     */
    public static final int UDP_PACKET_PROGRESS_POS = 0;

    /**
     * Position of remaining time value in UDP packet.
     */
    public static final int UDP_PACKET_REMAIN_TIME_POS = 1;

    /**
     * Position of estimated time value in UDP packet.
     */
    public static final int UDP_PACKET_ESTIMATED_TIME_POS = 2;

    /**
     * Variable contains reference of LogUtility.
     */
    public static final LogUtility MY_LOGGER_INSTANCE =
            LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);

    /**
     * Override method of class {@link Runnable}
     */
    @Override
    public abstract void run();

    /**
     * Abstract method which is reused in child class.
     */
    abstract void openSocket();

    /**
     * Abstract method which is reused in child class for closing socket.
     */
    abstract void closeSocket();
}
