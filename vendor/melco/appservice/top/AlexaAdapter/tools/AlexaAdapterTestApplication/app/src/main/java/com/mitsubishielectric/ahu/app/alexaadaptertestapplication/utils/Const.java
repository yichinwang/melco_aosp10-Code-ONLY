/**
 * @file        Const.java
 * Class used to write the constatnt calss audio buffer info.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;


/**
 * @brief   Implementation for Const.java class.
 *          This Fragment is to add multipane vertical media browse view.
 */

public class Const {
    public static final int RECORDER_SAMPLERATE = 16000;
    public static final int RECORDER_BPP = 16;
    public static final String AUDIO_RECORDER_FILE_EXT_WAV = ".wav";
    public static final String AUDIO_RECORDER_FOLDER = "AlexaAdapterTestApplication";
    public static final String AUDIO_RECORDER_TEMP_FILE = "record_temp.raw";

    //Audio buffer size to store 16000 samples in 1 sec  (16000 sample/sec * 2 bytes/sample)
    public static final int AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE = RECORDER_SAMPLERATE * 2;
    //Audio buffer size to store 20ms of data (32000 bytes/sec * 0.02 sec)
    public static final int AUDIO_BUFFER_MIN_SIZE_320_SAMPLE = (int) (AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE * 0.02);
    //Audio buffer size to store 10seconds of data in shared memory (32000 bytes/sec * 10 sec)
    public static final int SHM_AUDIO_BUFFER_SIZE = AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE * 10;
    //Shared memory size to store audio buffer + head index + tail index
    public static final int SHM_TOTAL_BUFFER_SIZE = SHM_AUDIO_BUFFER_SIZE + 8;
    //Key position of head index in shared memory buffer
    public static final int KEY_HEAD_INDEX = SHM_AUDIO_BUFFER_SIZE;
    //Key position of tail index in shared memory buffer
    public static final int KEY_TAIL_INDEX = SHM_AUDIO_BUFFER_SIZE + 4;
}
