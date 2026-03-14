/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location;

/**
 * NMEA GGA message constants.
 *
 * <p>NMEA Message Format GGA, (Global Positioning System Fix Data) provides
 * essential fix data which includes 3D location and accuracy data.</p>
 */
public interface NmeaGga {
    /**
     * Fix quality: Fix not available or invalid.
     *
     * @see Location#EXTRA_NMEA_GGA_FIX_QUALITY
     */
    public static final int FIX_QUALITY_INVALID = -1;

    /**
     * Fix quality: GPS SPS mode, fix valid.
     *
     * @see Location#EXTRA_NMEA_GGA_FIX_QUALITY
     */
    public static final int FIX_QUALITY_GPS = 1;

    /**
     * Fix quality: Differential GPS, SPS mode, fix valid.
     *
     * @see Location#EXTRA_NMEA_GGA_FIX_QUALITY
     */
    public static final int FIX_QUALITY_DGPS = 2;

    /**
     * Fix quality: Estimated (dead reckoning) mode, fix valid.
     *
     * @see Location#EXTRA_NMEA_GGA_FIX_QUALITY
     */
    public static final int FIX_QUALITY_ESTIMATED = 6;
}
