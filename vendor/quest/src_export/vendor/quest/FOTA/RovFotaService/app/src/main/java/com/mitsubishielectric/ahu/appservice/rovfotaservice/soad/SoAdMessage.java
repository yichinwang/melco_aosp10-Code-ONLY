package com.mitsubishielectric.ahu.appservice.rovfotaservice.soad;

/**
 * Interface for {@link RovWhatsNew}, {@link RovDisplayStatus}
 */
public interface SoAdMessage {

    // Get SoAd message PDU ID
    int getPduId();

    // Get SoAd message length
    int getDataPacketLength();

    // Get SoAd message payload
    byte[] getPayload();
}