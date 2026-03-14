package com.siriusxm.emma.generated;

import static org.powermock.api.mockito.PowerMockito.mock;

public class NowPlayingEpisodeInformation extends NowPlayingBaseInformation {
    private transient long swigCPtr;

    public NowPlayingEpisodeInformation(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(NowPlayingEpisodeInformation obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public NowPlayingEpisodeInformation() {
    }

    public Status getCut(Cut cut) {
        return mock(Status.class);
    }

    public AsyncStatus getArtistBioAsync(ArtistBio bio) {
        return null;
    }

    public Status getSegment(EpisodeSegment segment) {
        return null;
    }

    public Status getEpisode(Episode episode) {
        return null;
    }

    public Status getShow(Show show) {
        return null;
    }

    public Status getLiveVideo(LiveVideo liveVideo) {
        return null;
    }

    public Status getChannel(LiveChannel channel) {
        return null;
    }

    public Status getChannel(LiveChannel channel, LiveChannelFilter liveChannelFilter) {
        return null;
    }

    public Status getAvailableSegments(VectorEpisodeSegment availableSegments) {
        return null;
    }

    public Status getCutHistory(VectorCut cutHistory) {
        return null;
    }

    public String getShowName() {
        return "";
    }

    public Milliseconds episodeStartTime() {
        return null;
    }

    public Milliseconds episodeDuration() {
        return null;
    }

    public String channelName() {
        return "";
    }

    public Status getCutForTime(Cut cut, Milliseconds timeStamp) {
        return null;
    }

    public Status getCuts(VectorCut cuts) {
        return null;
    }

    public Status getCutsTimes(VectorDateTime times) {
        return null;
    }

    public Status getCutsForSegment(VectorCut cuts, StringType segmentGUID) {
        return null;
    }

    public Status getLiveVideoSegments(VectorLiveVideo liveVideo) {
        return null;
    }

    public Status getLiveVideoForSegment(VectorLiveVideo liveVideo, StringType segmentGUID) {
        return null;
    }

    public boolean isDownloadedContent() {
        return false;
    }

    public boolean isNull() {
        return false;
    }
}
