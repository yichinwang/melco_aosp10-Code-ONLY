/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location;

/**
 * NMEA RMC message constants.
 *
 * <p>NMEA Message Format RMC, (Recommended Minimum) provides fix information,
 * speed over ground and Magnetic Variance information.</p>
 */
public interface NmeaRmc {
    /**
     * Status V=Void.
     *
     * @see Location#EXTRA_NMEA_RMC_STATUS
     */
    public static final int STATUS_V = -1;

    /**
     * Status A=active.
     *
     * @see Location#EXTRA_NMEA_RMC_STATUS
     */
    public static final int STATUS_A = 1;
}
