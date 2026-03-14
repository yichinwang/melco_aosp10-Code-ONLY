package com.siriusxm.emma.generated;

public class IAudioPlayerService extends IService {

    private transient long swigCPtr;
    private transient boolean swigCMemOwnDerived;

    protected IAudioPlayerService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(IAudioPlayerService obj) {
        return 0L;
    }

    protected void swigSetCMemOwn(boolean own) {
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    protected void swigDirectorDisconnect() {
    }

    public void swigReleaseOwnership() {
    }

    public void swigTakeOwnership() {
    }

    public StatusCode tune(PlayableItem playableItem) {
        return null;
    }

    public StatusCode tunePreset(StringType presetKey) {
        return null;
    }

    public StatusCode tuneUsingAudioSource(PlayableItem playableItem, SatIpIndicatorType sourceType) {
        return null;
    }

    public StatusCode setAudioSource(SatIpIndicatorType sourceType) {
        return null;
    }
    public StatusCode getTuneRequest(PlayableItemInfo playableItemInfo) {
        return null;
    }
    public StatusCode setAutoPlayEnabled(boolean autoPlayEnabled) {
        return null;
    }

    public StatusCode isAutoPlayEnabled(Bool rBool) {
        return null;
    }

    public StatusCode stopPlay() {
        return null;
    }

    public StatusCode pause() {
        return null;
    }

    public StatusCode resume() {
        return null;
    }

    public Status setVolume(Double volume) {
        return null;
    }

    public double getVolume() {
        return 0D;
    }

    public StatusCode muted(SatIpIndicatorType satIpIndicator, Bool muted) {
        return null;
    }

    public StatusCode muteAudio(Bool arg0) {
        return null;
    }

    public StatusCode muteAudio(SatIpIndicatorType arg0, Bool arg1) {
        return null;
    }

    public StatusCode retuneAudio(Bool resumeToLivePoint) {
        return null;
    }

    public StatusCode soundState(SatIpIndicatorType type, SoundStateScalar soundState) {
        return null;
    }

    public boolean isReady(SatIpIndicator satIpIndicator) {
        return false;
    }

    public StatusCode seek(SeekItem seekItem) {
        return null;
    }

    public StatusCode canSeek(SeekItem seekItem, Bool canSeek) {
        return  null;
    }
    public StatusCode nowPlayingInformationType(NowPlayingInformationType nowPlayingInformationType) {
        return null;
    }

    public StatusCode getNowPlayingLiveChannelInformation(NowPlayingLiveChannelInformation nowPlayingInformation) {
        return null;
    }

    public StatusCode getNowPlayingEpisodeInformation(NowPlayingEpisodeInformation nowPlayingInformation) {
        return null;
    }

    public StatusCode getNowPlayingSportsChannelInformation(NowPlayingSportsChannelInformation nowPlayingInformation) {
        return null;
    }

    public StatusCode getNowPlayingArtistRadioInformation(NowPlayingArtistRadioInformation nowPlayingInformation) {
        return null;
    }

    public StatusCode getNowPlayingMixChannelInformation(NowPlayingMixChannelInformation nowPlayingInformation) {
        return null;
    }

    public StatusCode playState(PlayStateType playStateType) {
        return null;
    }
    public StatusCode audioMode(SatIpIndicatorType audioModeType) {
        return null;
    }

    public StatusCode antennaState(EmmaAntennaStateType antennaStateType) {
        return null;
    }

    public StatusCode audioTime(Milliseconds milliseconds) {
        return null;
    }

    public StatusCode setOnCurrentPositionChange(SWIGTYPE_p_std__functionT_void_fsxm__emma__Milliseconds_const_RF_t callback, Milliseconds periodMilliseconds) {
        return null;
    }

    public StatusCode signalStatus(SignalStateType signalStatus) {
        return null;
    }

    public StatusCode isSwitchToSATAvailable(Bool isSatAvail) {
        return null;
    }

    public StatusCode isSwitchToIPAvailable(Bool isIpAvail) {
        return null;
    }

    public StatusCode startWithExtraAudioAttributes(StringType extraData) {
        return null;
    }

    public StatusCode switchFeed() {
        return null;
    }

    public static String getServiceTypeName() {
        return "";
    }

    public ServiceStatus addServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus removeServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus startService() {
        return null;
    }

    public ServiceStatus stopService() {
        return null;
    }

    public ServiceStatus getServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus setServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus getServiceState(ServiceStateScalar state) {
        return null;
    }

    public String getServiceName() {
        return "";
    }

    public StdStringList getServiceInterfaces() {
        return null;
    }

    public ServiceVersion getServiceVersion() {
        return null;
    }

    public ServiceInfo getServiceInfo() {
        return null;
    }

    public ServiceId getServiceId() {
        return null;
    }

    public ServiceStatus forceUpdate() {
        return null;
    }

    public IAudioPlayerService() {
    }

    public static final class AudioPlayerEvent {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static IAudioPlayerService.AudioPlayerEvent swigToEnum(int swigValue) {
            return null;
        }

        private AudioPlayerEvent(String swigName) {

        }

        private AudioPlayerEvent(String swigName, int swigValue) {

        }

        private AudioPlayerEvent(String swigName, IAudioPlayerService.AudioPlayerEvent swigEnum) {

        }

        static {
        }
    }
}
