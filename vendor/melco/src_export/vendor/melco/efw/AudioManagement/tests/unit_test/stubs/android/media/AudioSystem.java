package android.media;

public class AudioSystem {
    private static String state = "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false";

    public static String getParameters(String str) {
        return state;
    }

    public static void setParameters(String str) {
        state = str;
    }

    public static void reset() {
        state = "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false";
    }
}
