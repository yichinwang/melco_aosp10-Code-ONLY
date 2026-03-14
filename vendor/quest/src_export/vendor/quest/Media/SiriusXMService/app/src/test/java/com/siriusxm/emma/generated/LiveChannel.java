package com.siriusxm.emma.generated;

import java.io.Serializable;
public class LiveChannel extends PlayableItem implements Serializable{
    private transient long swigCPtr;

    public LiveChannel(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(LiveChannel obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public LiveChannel() {

    }

    public LiveChannel(LiveChannel other) {
    }

    public PlayableItemType getItemType() {
        return null;
    }

    public AsyncStatus getAdditionalInfoAsync(LiveChannelAdditionalInfo additionalInfo) {
        return null;
    }

    public AsyncStatus getOnDemandShowsAsync(VectorShow show) {
        return null;
    }

    public String name() {
        return "";
    }

    public String shortName() {
        return "";
    }

    public String shortDescription() {
        return "";
    }

    public String mediumDescription() {
        return "";
    }

    public String longDescription() {
        return "";
    }

    public String websiteUrl() {
        return "";
    }

    public long channelNumber() {
        return 0L;
    }

    public long channelSid() {
        return 0L;
    }

    public long inactivityTimeOut() {
        return 0L;
    }

    public boolean isAvailable() {
        return false;
    }

    public boolean isMature() {
        return false;
    }

    public boolean canCustomize() {
        return false;
    }

    public boolean isCustomized() {
        return false;
    }

    public boolean hasSpanishContent() {
        return false;
    }

    public boolean hasEnglishContent() {
        return false;
    }

    public boolean isPlayByPlay() {
        return false;
    }

    public boolean isSatOnly() {
        return false;
    }

    public boolean isIPOnly() {
        return false;
    }

    public boolean isUpsell() {
        return false;
    }

    public boolean isLocked() {
        return false;
    }

    public boolean isSkipped() {
        return false;
    }

    public boolean isFreeToAir() {
        return false;
    }

    public boolean isSubscribed() {
        return false;
    }

    public long inactivityTimeout() {
        return 0L;
    }

    public String getCategoryName() {
        return "";
    }

    public boolean isFavorite() {
        return false;
    }

    public boolean isInPresets() {
        return false;
    }

    public String channelId() {
        return "";
    }

    public String channelGuid() {
        return "";
    }

    public String channelContentType() {
        return "";
    }

    public long onDemandShowCount() {
        return 0L;
    }

    public Status getPreviousChannelByNumber(LiveChannel previousChannel) {
        return null;
    }

    public Status getNextChannelByNumber(LiveChannel nextChannel) {
        return null;
    }

    public Status getLiveCut(Cut cut) {
        return null;
    }

    public Status getLiveVideo(LiveVideo liveVideo) {
        return null;
    }

    public Status getLiveEpisodeStartTime(DateTime time) {
        return null;
    }

    public Milliseconds liveEpisodeDuration() {
        return null;
    }

    public String liveShowName() {
        return "";
    }

    public long liveShowOnDemandEpisodeCount() {
        return 0L;
    }

    public Status getImageSet(ImageSet imageSet) {
        return null;
    }

    public Status getCategories(VectorCategory categories) {
        return null;
    }

    public Status getSuperCategory(SuperCategory superCategory) {
        return null;
    }

    public Status getConnectInfo(ConnectInfo connectInfo) {
        return null;
    }

    public Status getPhonetics(Phonetic phonetic) {
        return null;
    }

    public Status getPrimaryCategory(Category category) {
        return null;
    }

    public boolean isChannelAvailable() {
        return false;
    }

    public boolean isChannelHidden() {
        return false;
    }

    public Status getLookAheadCut(Cut cut) {
        return null;
    }

    public String contextualBanner() {
        return "";
    }

    public long getPreviousChannelNumber() {
        return 0L;
    }

    public long getNextChannelNumber() {
        return 0l;
    }

    public Status getPreviousChannelByNumberInfo(ChannelInfo previousChannelInfo) {
        return null;
    }

    public Status getNextChannelByNumberInfo(ChannelInfo nextChannelInfo) {
        return null;
    }

    public AsyncStatus getTeamAsync(SportsTeam team) {
        return null;
    }

    public boolean isSubscribedOrFreeToAir() {
        return false;
    }

    public boolean isMixChannel() {
        return false;
    }

    public boolean isInLineup() {
        return false;
    }

    public boolean satOnlyAvailable() {
        return false;
    }

    public boolean isNull() {
        return false;
    }

    public static final class FilterAttributes {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static LiveChannel.FilterAttributes swigToEnum(int swigValue) {
            return null;
        }

    }
}
