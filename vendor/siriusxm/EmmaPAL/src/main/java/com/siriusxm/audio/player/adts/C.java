package com.siriusxm.audio.player.adts;

import android.media.AudioFormat;

/**
 * This file has been modified to work with our specialized player
 */

/**
 * Defines constants that are generally useful throughout the library.
 */
public final class C {

    /**
     * Represents an unknown microsecond time or duration.
     */
    public static final long UNKNOWN_TIME_US = -1L;

    /**
     * Represents a microsecond duration whose exact value is unknown, but which should match the
     * longest of some other known durations.
     */
    public static final long MATCH_LONGEST_US = -2L;

    /**
     * The number of microseconds in one second.
     */
    public static final long MICROS_PER_SECOND = 1000000L;

    /**
     * @see AudioFormat#ENCODING_PCM_8BIT
     */
    public static final int ENCODING_PCM_8BIT = AudioFormat.ENCODING_PCM_8BIT;

    /**
     * @see AudioFormat#ENCODING_PCM_16BIT
     */
    public static final int ENCODING_PCM_16BIT = AudioFormat.ENCODING_PCM_16BIT;

    /**
     * PCM encoding with 24 bits per sample.
     */
    public static final int ENCODING_PCM_24BIT = 0x80000000;

    /**
     * PCM encoding with 32 bits per sample.
     */
    public static final int ENCODING_PCM_32BIT = 0x40000000;

    private C() {
    }
}
