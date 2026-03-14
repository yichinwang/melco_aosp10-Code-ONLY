package com.siriusxm.emma.platform.micaudiocapture;

public interface IMicAudioCapture {

    void setListener(long nativePtr);
    boolean startAudioCapture();
    void stopAudioCapture();
    boolean isSilenceDetectionEnabled();
    void teardown();

    enum MicAudioCaptureEvent {
        STARTED(1),    /**< Audio capture has been started. */
        COMPLETED(2),  /**< Audio capture has completed successfully. */
        STOPPED(3),    /**< Audio capture has been stopped. */
        ABORTED(4),    /**< Audio capture has been aborted */
        LAST_SAMPLE(5),  /**< Event indicates that silence has been detected with the previous sample. */
        ERROR(6),       /**< Generic audio capture error event */
        OVERFLOW_ERROR(7),  /**< Audio Capture Buffer overflow/overrun error */
        WORD_ONSET_DETECTED(8);  /**< Only sent once after the first word has been detected and
                                   only if ClientPlatform Silence Detection is enabled. */

        private final int mEventId;
        MicAudioCaptureEvent(int eventId) {
            mEventId = eventId;
        }

        public int get() {
            return mEventId;
        }
   }
}

