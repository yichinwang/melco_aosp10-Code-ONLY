/**
 * @file IRovEthernet.java
 * @brief IRovEthernet is an interface.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;


/**
 * Interface for {@link RovEthernetManager}
 */
public interface IRovEthernet {

    /**
     * Interface callback method called from {@link RovUdpSocketConnectionThread}
     *
     * @param per     -> Percentage value
     * @param remTime -> Remaining time value
     * @param estTime -> Estimated time value
     */
    void onUdpPacketReceived(int per, int remTime, int estTime);

    /**
     * Interface callback method called from {@link RovTcpSocketConnectionThread}
     *
     * @param message -> Whats new popup message
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     */
    void onTcpPacketReceived(String message, boolean shouldCombineMessage);

    /**
     * Method called from {@link com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService}
     */
    void registerToSgwNetwork();

    /**
     * Method called from {@link com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService}
     */
    void unRegisterFromSgwNetwork();

    /**
     * save update status in shared preference
     */
    void saveUpdateStatusInPreference();

    /**
     * read update status from shared preference
     */
    boolean getUpdateStatusFromPreference();

    /**
     * clear update status from shared preference
     */
    void clearSharedPreference();

    /**
     * close running udp thread
     */
    void closeUdpSocketCommunication();

    /**
     * close running TCP thread
     */
    void closeTcpSocketCommunication();

    /**
     * Get What's new message from Preference
     */
    String getWhatsNewMessageFromPreference();

    /**
     * Save Whats new message to Preference
     * @param message : whats new message
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     */
    void saveWhatsNewMessageInPreference(String message, boolean shouldCombineMessage);

    /**
     * Get TCP and UDP thread alive
     * @return boolean: true if thread is alive else false
     */
    boolean isSocketThreadNotAlive();
}
