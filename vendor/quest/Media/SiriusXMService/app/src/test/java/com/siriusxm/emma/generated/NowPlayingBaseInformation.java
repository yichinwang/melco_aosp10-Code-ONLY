package com.siriusxm.emma.generated;

public class NowPlayingBaseInformation extends Object{
    private transient long swigCPtr;

    public NowPlayingBaseInformation(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(NowPlayingBaseInformation obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public NowPlayingBaseInformation() {

    }

    public TransportSourceType transportSource() {
        return null;
    }

    public AudioResourceType audioResourceType() {
        return null;
    }

    public ContentType contentType() {
        return null;
    }

    public Status getPlaybackRestrictions(PlaybackRestrictions playbackRestrictions) {
        return null;
    }

    public int availableForwardSkips() {
        return 0;
    }

    public int availableBackwardSkips() {
        return 0;
    }

    public int totalAvailableSkips() {
        return 0;
    }

    public AsyncStatus getRelatedRecommendationAsync(Recommendations relatedRecommendation) {
        return null;
    }

    public AsyncStatus getRecommendationFromChannelAsync(Recommendations relatedRecommendation) {
        return null;
    }

    public Status getNextSkipAvailableTime(DateTime nextAvailableTime) {
        return null;
    }

    public boolean isBackwardSkipAllowed() {
        return false;
    }

    public boolean isForwardSkipAllowed() {
        return false;
    }

    public AsyncStatus isPlaceholderShowAsync(AsyncBool isPlaceHolderShow) {
        return null;
    }

    public boolean isLiveVideoEligible() {
        return false;
    }

    public Status getDelayedSportsEvent(SportsEvent out) {
        return null;
    }

    public boolean isNull() {
        return false;
    }
}
