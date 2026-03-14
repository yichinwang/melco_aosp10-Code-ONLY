package android.media;

import java.io.IOException;

public class MediaPlayer {
    private static boolean doThrowIOException = false;
    private static boolean doThrowRuntimeException = false;

    public static void doThrowIOExceptionOnSetDataSource(boolean doThrow) {
        doThrowIOException = doThrow;
    }

    public static void doThrowRuntimeExceptionOnStart(boolean doThrow) {
        doThrowRuntimeException = doThrow;
    }

    public interface OnCompletionListener {
        void onCompletion(MediaPlayer mediaPlayer);
    }

    OnCompletionListener mListener;

    public void setAudioAttributes(AudioAttributes attributes) {

    }

    public void setDataSource(String path)
            throws IOException, IllegalArgumentException, SecurityException, IllegalStateException {
        if (path.contains("KeypressInvalid")) {
            throw new IOException();
        }
        if (doThrowIOException) {
            doThrowIOException = false;
            throw new IOException();
        }
    }

    public void setOnCompletionListener(OnCompletionListener listener) {
        mListener = listener;
    }

    public void prepare() {

    }

    public void start() throws IOException {
        if (doThrowRuntimeException) {
            doThrowRuntimeException = false;
            throw new RuntimeException();
        }
        mListener.onCompletion(MediaPlayer.this);
    }

    public void stop() {

    }

    public void release() {

    }

    public boolean isPlaying(){
        return true;
    }

}
