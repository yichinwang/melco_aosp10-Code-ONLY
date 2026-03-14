/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIDataCaptureCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import android.os.RemoteException;

/**
 * Data Capture Callback is an FFT Callback.
 *
 * Separated from Audio Callbacks so entities interested only in source changes do not need to
 * set up FFT parameters.
 */
public interface IFCAIDataCaptureCallback {

    /**
        * Method called when a new frequency capture is available.
        *
        * The capture provided with byte[] fft is an 8-bit magnitude FFT, the frequency range
        * covered being 0 (DC) to half of the sampling rate . The capture returns the real and
        * imaginary parts of a number of frequency points equal to half of the capture size plus one.
        * Note: only the real part is returned for the first point (DC) and the last point
        * (sampling frequency / 2).
        *
        * Data in the fft buffer is valid only within the scope of the callback.
        * Applications which needs access to the fft data after returning from the callback
        * should make a copy of the data instead of holding a reference.
        *
        * This call back returns changes to the visualizer associated with this IAudioManager.
        *
        * @param fft array of bytes containing the frequency representation.
        * @param samplingRate sampling rate of the audio visualized.
        */
    void onFftDataCaptureChange(byte[] fft, int samplingRate) throws RemoteException;
}
