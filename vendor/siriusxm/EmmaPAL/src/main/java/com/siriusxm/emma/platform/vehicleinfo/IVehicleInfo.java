package com.siriusxm.emma.platform.vehicleinfo;

import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;

public abstract class IVehicleInfo {
    public static final long INVALID_PTR = -1L;

    native void eventCallback(long eventPtr, long event);

    /**
     * Geolocation struct of the vehicle.
     *
     * @return CPtr of the Location struct
     */
    public abstract long position();

    /**
     * Odometer struct of the vehicle's current odometer readings.
     *
     * @return CPtr of the Odometer struct
     */
    public abstract long odometer();

    /**
     * The VIN (Vehicle Identification Number).
     *
     * @return The VIN as a string (bytes)
     */
    public abstract byte[] vin();

    /**
     * The current audio state, as a struct of information.
     *
     * @return CPtr of the audio state information
     */
    public abstract long iviAudioState();

    /**
     * The current vehicle lockout state enum. Lock out state is defined by NHTSA Guidelines
     *
     * @return The lockout state as a long (from enum)
     */
    public abstract long vehicleLockoutState();

    /**
     * Gets the country code of the vehicle
     *
     * @return Country code of the vehicle as a string (bytes)
     */
    public abstract byte[] countryCode();

    /**
     * Gets the presets of the vehicle, the presets are set by user and contain position information
     *
     * @return presets as an array of PresetInfo structures
     */
    public abstract PresetInfo[] presets();


    private boolean isEventValid() {
        return this.eventPtr != INVALID_PTR;
    }

    public void sendEvent(long event) {
        if (isEventValid()) {
            eventCallback(eventPtr(), event);
        }
    }

    void assignEventPtr(long eventPtr) {
        this.eventPtr = eventPtr;
    }

    long eventPtr() {
        return this.eventPtr;
    }

    private long eventPtr = INVALID_PTR;

    protected static long UNSUPPORTED_LONG = -2;    // Nothing is unsupported right now
    protected static long UNKNOWN_LONG = -3;
    protected static byte[] UNKNOWN_BYTES = "".getBytes();
}