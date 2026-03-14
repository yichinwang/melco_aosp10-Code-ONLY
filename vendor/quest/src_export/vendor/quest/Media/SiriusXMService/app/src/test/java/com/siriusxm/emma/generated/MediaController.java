package com.siriusxm.emma.generated;

public class MediaController extends Object {

    private transient long swigCPtr;

    public MediaController(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(MediaController obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public MediaController() {
    }

    public Status assignExtraAudioAttributes(StringType extraData) {
        return null;
    }

    public Status tune(PlayableItem playableItem) {
        return null;
    }

    public AsyncStatus tunePreset(StringType presetKey) {
        return null;
    }

    public Status tuneToVideo(String url) {
        return null;
    }

    public Status tuneUsingAudioSource(PlayableItem playableItem, SatIpIndicatorType sourceType) {
        return null;
    }

    public Status getTuneRequest(PlayableItemInfo playableItemInfo) {
        return null;
    }

    public Status setAutoPlayEnabled(boolean value) {
        return null;
    }

    public Status setAudioOutDestination(MediaController.AudioOutDestination audioOutDestination) {
        return null;
    }

    public boolean isAutoPlayEnabled() {
        return false;
    }

    public Status stopPlay() {
        return null;
    }

    public Status retuneAudio(Bool resumeToLivePoint) {
        return null;
    }

    public Status pause() {
        return null;
    }

    public Status resume() {
        return null;
    }

    public Status seek(SeekItem seekItem) {
        return null;
    }

    public boolean canSeek(SeekItem seekItem) {
        return false;
    }

    public NowPlayingInformationType nowPlayingInformationType() {
        return new NowPlayingInformationType(sxmapiJNI.MediaController_nowPlayingInformationType(this.swigCPtr, this), true);
    }

    public Status getNowPlayingLiveChannelInformation(NowPlayingLiveChannelInformation nowPlayingInformation) {
        return null;
    }

    public Status getNowPlayingEpisodeInformation(NowPlayingEpisodeInformation nowPlayingInformation) {
        return null;
    }

    public Status getNowPlayingSportsChannelInformation(NowPlayingSportsChannelInformation nowPlayingInformation) {
        return null;
    }

    public Status getNowPlayingArtistRadioInformation(NowPlayingArtistRadioInformation nowPlayingInformation) {
        return null;
    }

    public Status getNowPlayingMixChannelInformation(NowPlayingMixChannelInformation nowPlayingInformation) {
        return null;
    }

    public PlayStateType playState() {
        return null;
    }

    public SatIpIndicatorType satIpIndicator() {
        return null;
    }

    public EmmaAntennaStateType antennaState() {
        return null;
    }

    public Milliseconds audioTime() {
        return null;
    }

    public AudioAvailabilityStateType audioAvailabilityState() {
        return null;
    }

    public boolean muted(SatIpIndicatorType satIpIndicator) {
        return false;
    }

    public Status muteAudio(SatIpIndicatorType satIpIndicator, Bool mute) {
        return null;
    }

    public Milliseconds livePointTime() {
        return null;
    }

    public Milliseconds timeToLive() {
        return null;
    }

    public Status setAudioSource(SatIpIndicatorType sourceType) {
        return null;
    }

    public boolean isSwitchToSATAvailable() {
        return false;
    }

    public boolean isSwitchToIPAvailable() {
        return false;
    }

    public Status isChromecasting(Bool chromecasting) {
        return null;
    }

    public SoundStateScalar soundState(SatIpIndicatorType type) {
        return null;
    }

    public SignalStateType signalStatus() {
        return null;
    }

    public Status setVolume(Double vol) {
        return null;
    }

    public double getVolume() {
        return 0.0;
    }

    public boolean showVideo() {
        return false;
    }

    public boolean hideVideo() {
        return false;
    }

    public Status switchFeed() {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class AudioAvailabilityState {
        public static final MediaController.AudioAvailabilityState None = new MediaController.AudioAvailabilityState();
        public static final MediaController.AudioAvailabilityState IP = new MediaController.AudioAvailabilityState();
        public static final MediaController.AudioAvailabilityState SAT = new MediaController.AudioAvailabilityState();
        private static MediaController.AudioAvailabilityState[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.AudioAvailabilityState swigToEnum(int swigValue) {
            return null;
        }



        static {
            swigValues = new MediaController.AudioAvailabilityState[]{None, IP, SAT};
            swigNext = 0;
        }
    }

    public static final class NetworkStatus {
        public static final MediaController.NetworkStatus Available = new MediaController.NetworkStatus();
        public static final MediaController.NetworkStatus Unavailable = new MediaController.NetworkStatus();
        private static MediaController.NetworkStatus[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.NetworkStatus swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new MediaController.NetworkStatus[]{Available, Unavailable};
            swigNext = 0;
        }
    }

    public static final class SignalState {
        public static final MediaController.SignalState Unknown = new MediaController.SignalState();
        public static final MediaController.SignalState SignalAvailable = new MediaController.SignalState();
        public static final MediaController.SignalState SignalNotAvailable = new MediaController.SignalState();
        private static MediaController.SignalState[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.SignalState swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new MediaController.SignalState[]{Unknown, SignalAvailable, SignalNotAvailable};
            swigNext = 0;
        }
    }

    public static final class NowPlayingInformation {
        public static final MediaController.NowPlayingInformation None = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation LiveChannel = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation AudioEpisode = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation SportsChannel = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation VideoEpisode = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation TuneMix = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation LiveVideo = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation ArtistRadioChannel = new MediaController.NowPlayingInformation();
        public static final MediaController.NowPlayingInformation MixChannel = new MediaController.NowPlayingInformation();
        private static MediaController.NowPlayingInformation[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.NowPlayingInformation swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new MediaController.NowPlayingInformation[]{None, LiveChannel, AudioEpisode, SportsChannel, VideoEpisode, TuneMix, LiveVideo, ArtistRadioChannel, MixChannel};
            swigNext = 0;
        }
    }

    public static final class SoundState {
        public static final MediaController.SoundState Unknown = new MediaController.SoundState();
        public static final MediaController.SoundState Sound = new MediaController.SoundState();
        public static final MediaController.SoundState Silence = new MediaController.SoundState();
        private static MediaController.SoundState[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.SoundState swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new MediaController.SoundState[]{Unknown, Sound, Silence};
            swigNext = 0;
        }
    }

    public static final class AudioOutDestination {
        public static final MediaController.AudioOutDestination Speaker = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination AuxIn = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination BlueTooth = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination USB = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination AirPlay = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination DLNA = new MediaController.AudioOutDestination();
        public static final MediaController.AudioOutDestination CarPlay = new MediaController.AudioOutDestination();
        private static MediaController.AudioOutDestination[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.AudioOutDestination swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new MediaController.AudioOutDestination[]{Speaker, AuxIn, BlueTooth, USB, AirPlay, DLNA, CarPlay};
            swigNext = 0;
        }
    }

    public static final class PlayState {
        public static final MediaController.PlayState Initializing = new MediaController.PlayState();
        public static final MediaController.PlayState Playing = new MediaController.PlayState();
        public static final MediaController.PlayState Paused = new MediaController.PlayState();
        public static final MediaController.PlayState Stopped = new MediaController.PlayState();
        public static final MediaController.PlayState Replay = new MediaController.PlayState();
        public static final MediaController.PlayState Next = new MediaController.PlayState();
        public static final MediaController.PlayState Previous = new MediaController.PlayState();
        public static final MediaController.PlayState Seek = new MediaController.PlayState();
        public static final MediaController.PlayState Live = new MediaController.PlayState();
        public static final MediaController.PlayState StartOver = new MediaController.PlayState();
        public static final MediaController.PlayState BeginningOfBuffer = new MediaController.PlayState();
        public static final MediaController.PlayState EndOfStreamEncountered = new MediaController.PlayState();
        public static final MediaController.PlayState SkipToMarker = new MediaController.PlayState();
        public static final MediaController.PlayState Initialized = new MediaController.PlayState();
        public static final MediaController.PlayState Error = new MediaController.PlayState();
        private static MediaController.PlayState[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static MediaController.PlayState swigToEnum(int swigValue) {
            return null;
        }


        static {
            swigValues = new MediaController.PlayState[]{Initializing, Playing, Paused, Stopped, Replay, Next, Previous, Seek, Live, StartOver, BeginningOfBuffer, EndOfStreamEncountered, SkipToMarker, Initialized, Error};
            swigNext = 0;
        }
    }
}
