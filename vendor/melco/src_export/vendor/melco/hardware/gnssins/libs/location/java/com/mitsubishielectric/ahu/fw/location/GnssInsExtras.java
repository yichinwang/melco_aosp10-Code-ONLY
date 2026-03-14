/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location;

/**
 * MelcoLocationProvider, fused location provider overlay, extra bundle keys.
 *
 * <p>android.location.Location#getExtras bundle key definitions.</p>
 */
public interface GnssInsExtras {
    /**
     * Bundle key for the vehicle heading float value in degrees East of true North.
     *
     * <p>It is guaranteed to be in the range (0.0f, 360.0f].
     * {N, E, S, W} = {360.0f, 90.0f, 180.0f, 270.0f}</p>
     *
     * <pre>
     * Bundle extras = location.getExtras();
     * float heading = extras.getFloat(GnssInsExtras.EXTRA_VEHICLE_HEADING_DEGREES);
     * </pre>
     *
     * @see android.location.Location#getExtras
     */
    public static final String EXTRA_VEHICLE_HEADING_DEGREES = "com.mitsubishielectric.location.vehicle:heading_degrees";

    /**
     * Bundle key for the fix quality integer value compatible with NMEA GGA.
     *
     * <pre>
     * Bundle extras = location.getExtras();
     * int fixQuality = extras.getInt(GnssInsExtras.EXTRA_NMEA_GGA_FIX_QUALITY);
     * </pre>
     *
     * @see android.location.Location#getExtras
     * @see NmeaGga
     */
    public static final String EXTRA_NMEA_GGA_FIX_QUALITY = "com.mitsubishielectric.location.nmeagga:fix_quality";

    /**
     * Bundle key for the status integer value compatible with NMEA RMC.
     *
     * <pre>
     * Bundle extras = location.getExtras();
     * int status = extras.getInt(GnssInsExtras.EXTRA_NMEA_RMC_STATUS);
     * </pre>
     *
     * @see android.location.Location#getExtras
     * @see NmeaRmc
     */
    public static final String EXTRA_NMEA_RMC_STATUS = "com.mitsubishielectric.location.nmearmc:status";

    /**
     * Bundle key for the convergence levels of automatic calibration for
     * inertial measurement sensors in the range [0, 100].
     *
     * <pre>
     * Bundle extras = location.getExtras();
     * InsCalibrationLevel calLevel = extras.getParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_LEVEL);
     * </pre>
     *
     * @see android.location.LocationManager#sendExtraCommand
     * @see android.Manifest.permission.ACCESS_LOCATION_EXTRA_COMMANDS
     * @see android.location.Location#getExtras
     * @see InsCalibrationLevel
     */
    public static final String EXTRA_INS_CALIBRATION_LEVEL = "com.mitsubishielectric.location.ins:calibration_level";

    /**
     * Bundle key for the status of automatic calibration for inertial
     * measurement sensors.
     *
     * <pre>
     * Bundle extras = location.getExtras();
     * InsCalibrationStatus calStatus = extras.getParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_STATUS);
     * </pre>
     *
     * @see android.location.LocationManager#sendExtraCommand
     * @see android.Manifest.permission.ACCESS_LOCATION_EXTRA_COMMANDS
     * @see android.location.Location#getExtras
     * @see InsCalibrationStatus
     */
    public static final String EXTRA_INS_CALIBRATION_STATUS = "com.mitsubishielectric.location.ins:calibration_status";
}
