package com.siriusxm.emma.generated;

public class PlayableItem {

    private transient long swigCPtr;

    public PlayableItem(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(PlayableItem obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public PlayableItem() {

    }

    public PlayableItem(PlayableItem arg0) {
    }

    public boolean isCurrentlyPlaying() {
        return  false;
    }

    public boolean isTunable() {
        return false;
    }

    public int getRecommendationSortOrder() {
        return 0;
    }

    public PlayableItemType getItemType() {
        return null;
    }

    public SatIpIndicatorType satIpIndicator() {
        return null;
    }

    public boolean isMature() {
        return false;
    }

    public boolean isNull() {
        return false;
    }

    public static final class Type {

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static PlayableItem.Type swigToEnum(int swigValue) {
            return null;
        }

        private Type(String swigName) {
        }

        private Type(String swigName, int swigValue) {
        }

        private Type(String swigName, PlayableItem.Type swigEnum) {
        }

        static {
        }
    }
}
