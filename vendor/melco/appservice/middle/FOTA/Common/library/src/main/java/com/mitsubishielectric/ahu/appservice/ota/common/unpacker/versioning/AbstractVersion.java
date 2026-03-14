/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Abstract representation of the SW version
 */
public abstract class AbstractVersion implements Comparable<AbstractVersion>, Serializable {

    // Raw representation of the version, doesnt contain delimeter symbols (not dots)
    protected byte[] mVersion;
    // Length of the instantiated version in bytes
    protected int LENGTH;
    // Pad byte of the instantiated version
    protected byte PAD;
    // Last index in the version array
    protected int LAST;

    /**
     * Instantiate version using value using string
     *
     * No dots are allowed in passed string
     *
     * @param version String
     * @param len length of the object (in bytes)
     * @param pad padding byte for unused part of the version
     */
    public AbstractVersion(String version, int len, byte pad) {
        this(version.getBytes(), len, pad);
     }

    /**
     * Instantiate version object using value read from the vehicle configuration.
     *
     * @param version byte array to be copied to version object
     * @param len length of the instantiated version object (in bytes)
     * @param pad padding byte for unused part of the version
     */
    public AbstractVersion(byte[] version, int len, byte pad) {
        if (version == null) {
            throw new IllegalArgumentException("Null cant be set as version");
        }

        LENGTH = len;
        PAD    = pad;
        LAST   = LENGTH - 1;

        mVersion = new byte[LENGTH];

        /**
         * Fill <code>this</code> version array with pad symbol
         */
        Arrays.fill(mVersion, PAD);

        /**
         * Copy argument array to <code>this</code> version array
         */
        copyArray(version, Math.min(version.length, LENGTH));

    }

    private void copyArray(byte[] version, int length) {
        for (int i = 0; i < length; i++) {
            mVersion[i] = version[i];
        }
    }

    /**
     * Get displayable string of current SW version to show to user
     *
     * @return String version
     */
    public abstract String getDisplayableString();


    /**
     * Verify instantiated version to check if it meet design requirements
     *
     * @return
     */
    public abstract boolean verifyVersion();

    @Override
    public int compareTo(AbstractVersion v) {

        if (this.isDefault()) {
            return -1;
        } else if (v.isDefault()) {
            return +1;
        } else {
            String s1 = getComparableString();
            String s2 = v.getComparableString();

            return s1.compareTo(s2);
        }
    }

    /**
     * Get array of bytes that represents a version
     *
     * @return bytes array that is ready to wrote to the vehicle configuration
     */
    public byte[] getBytes() {
        return mVersion;
    }

    /**
     * Check whether <code>this</code> version has default value.
     * Default value means that version was never set.
     */
    public boolean isDefault() {
        return Arrays.equals(mVersion, getDefaultValue());
    }

    /**
     * Get default version value for <code>this</code> version.
     * Children could override this method for their own needs
     */
    public byte[] getDefaultValue() {
        byte[] b = new byte[LENGTH];
        // Default value for all version is {0xFF, 0xFF,...}
        Arrays.fill(b, (byte)0xFF);
        return b;
    }

    /**
     * Get comparable string to proceed with versions comparison
     *
     * @return String
     */
    public String getComparableString() {
        return getDisplayableString();
    }
}
