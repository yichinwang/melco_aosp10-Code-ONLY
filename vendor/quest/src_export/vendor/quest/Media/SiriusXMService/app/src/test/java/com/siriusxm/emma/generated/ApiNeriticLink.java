package com.siriusxm.emma.generated;

public class ApiNeriticLink extends PlayableItem{

    private transient long swigCPtr;

    public ApiNeriticLink(long cPtr, boolean cMemoryOwn) {

    }

    public static long getCPtr(ApiNeriticLink obj) {
        return 1;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public PlayableItemType getItemType() {
        return null;
    }

    public ApiNeriticLink() {

    }

    public ApiNeriticLink(ApiNeriticLink.LinkContentType type, StringType channelId, StringType episodeGuid, Milliseconds timestamp, StringType showGuid) {
    }

    public ApiNeriticLink(ApiNeriticLink.LinkContentType type, StringType channelId, StringType episodeGuid, Milliseconds timestamp) {
    }

    public ApiNeriticLink(ApiNeriticLink.LinkContentType type, StringType channelId, StringType episodeGuid) {
    }

    public ApiNeriticLink(ApiNeriticLink.LinkContentType type, StringType channelId) {
    }

    public ApiNeriticLink(ApiNeriticLink arg0) {
    }

    public NeriticLinkContentType getContentType() {
        return null;
    }

    public String getChannelId() {
        return "";
    }

    public String getEpisodeGuid() {
        return "";
    }

    public String getShowGuid() {
        return "";
    }

    public Milliseconds getTimestamp() {
        return null;
    }

    public String getLiveEventGuid() {
        return "";
    }

    public boolean isNull() {
        return false;
    }

    public static final class LinkContentType {
        public static final ApiNeriticLink.LinkContentType Unknown = new ApiNeriticLink.LinkContentType("Unknown", 0);
        public static final ApiNeriticLink.LinkContentType LiveAudio = new ApiNeriticLink.LinkContentType("LiveAudio", 1);
        public static final ApiNeriticLink.LinkContentType LiveVideo = new ApiNeriticLink.LinkContentType("LiveVideo", 2);
        public static final ApiNeriticLink.LinkContentType Aod = new ApiNeriticLink.LinkContentType("Aod", 3);
        public static final ApiNeriticLink.LinkContentType Vod = new ApiNeriticLink.LinkContentType("Vod", 4);
        public static final ApiNeriticLink.LinkContentType Custom = new ApiNeriticLink.LinkContentType("Custom", 5);
        public static final ApiNeriticLink.LinkContentType SatLiveAudio = new ApiNeriticLink.LinkContentType("SatLiveAudio", 6);
        public static final ApiNeriticLink.LinkContentType MixChannel = new ApiNeriticLink.LinkContentType("MixChannel", 7);
        public static final ApiNeriticLink.LinkContentType SeededRadio = new ApiNeriticLink.LinkContentType("SeededRadio", 8);
        private static ApiNeriticLink.LinkContentType[] swigValues;
        private static int swigNext;
//        private final int swigValue;
//        private final String swigName;

        public final int swigValue() {
            return 1;
        }

        public String toString() {
            return "";
        }

        public static ApiNeriticLink.LinkContentType swigToEnum(int swigValue) {
            return null;
        }

        private LinkContentType(String swigName) {

        }

        private LinkContentType(String swigName, int swigValue) {

        }

        private LinkContentType(String swigName, ApiNeriticLink.LinkContentType swigEnum) {

        }

        static {

        }
    }
}
