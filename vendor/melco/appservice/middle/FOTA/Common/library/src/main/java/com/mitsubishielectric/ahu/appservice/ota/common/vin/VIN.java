/*
 * COPYRIGHT (C) 2020  MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.vin;

import java.util.Arrays;

/**
 *
 * VIN representation class
 *
 * According to VCPU design:
 *
 * When V-CPU does not receive any signal from CAN network at initialization
 * when CAN signal receiving stop. Default value is set.
 */
public class VIN {
    // Byte representation of default VIN - 17 bytes of 0xFF
    public static byte[] UNDEFINED_VIN_BYTES;
    // Character representation of default VIN - 17 symbols of '?'
    public static char[] UNDEFINED_VIN_CHARS;
    // String representation of default VIN - 17 symbols of '?'
    public static String UNDEFINED_VIN_STRING;
    // Length of VIN number in bytes
    public static int VIN_LEN = 17;

    private final byte[] mVIN;

    public VIN(byte[] b) {
        mVIN = b;
        UNDEFINED_VIN_BYTES = new byte[VIN_LEN];
        UNDEFINED_VIN_CHARS = new char[VIN_LEN];
        Arrays.fill(UNDEFINED_VIN_BYTES, (byte)0xFF);
        Arrays.fill(UNDEFINED_VIN_CHARS, '?');
        UNDEFINED_VIN_STRING = new String(UNDEFINED_VIN_CHARS);
    }

    public byte[] bytes() {
        if (isValid()) {
            return mVIN;
        } else {
            return UNDEFINED_VIN_BYTES;
        }
    }

    public String string() {
        if (isValid()) {
            return new String(mVIN);
        } else {
            return UNDEFINED_VIN_STRING;
        }
    }

    public boolean isValid() {
        return mVIN != null
                && !Arrays.equals(mVIN, UNDEFINED_VIN_BYTES);
    }
}
