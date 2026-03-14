package com.siriusxm.emma.generated;

import java.io.Serializable;

public class Category extends Object implements Serializable {

    private transient long swigCPtr;

    public Category(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(Category obj) {
        return 0L;
    }

    public synchronized void delete() {
    }

    public Category() {
    }

    public Category(Category other) {
    }

    public String key() {
        return "";
    }

    public String name() {
        return "";
    }

    public String shortName() {
        return "";
    }

    public String superCategoryKey() {
        return "";
    }

    public String superCategoryName() {
        return "";
    }

    public Status getChannels(VectorLiveChannel channels) {
        return null;
    }

    public Status getChannels(VectorLiveChannel channels, LiveChannelFilter channelListFilter) {
        return null;
    }

    public Status getImageSet(ImageSet imageSet) {
        return null;
    }

    public long onDemandShowCount() {
        return  0L;
    }

    public AsyncStatus onDemandShowCountAsync(AsyncUInt count) {
        return null;
    }

    public String guid() {
        return null;
    }

    public AsyncStatus getAodShowsPageAsync(ShowPage out, UInt pageNum, UInt showsOnPage) {
        return null;
    }

    public AsyncStatus getAodShowsPageAsync(ShowPage out, UInt pageNum, UInt showsOnPage, Bool excludeEpisodes) {
        return null;
    }

    public AsyncStatus getVodShowsPageAsync(ShowPage out, UInt pageNum, UInt showsOnPage) {
        return null;
    }

    public AsyncStatus getVodOnDemandShowsAsync(VectorShow shows) {
        return null;
    }

    public AsyncStatus refreshVodOnDemandShowsAsync(VectorShow shows) {
        return null;
    }

    public AsyncStatus getAodOnDemandShowsAsync(VectorShow shows) {
        return null;
    }

    public AsyncStatus refreshAodOnDemandShowsAsync(VectorShow shows) {
        return null;
    }

    public void markOnDemandShowsStale() {
    }

    public Status getPhonetics(Phonetic phonetic) {
        return null;
    }

    public boolean containsOnlyExplicitContent() {
        return true;
    }

    public boolean isNull() {
        return true;
    }
}
