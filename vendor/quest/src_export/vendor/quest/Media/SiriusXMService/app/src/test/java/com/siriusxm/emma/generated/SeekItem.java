package com.siriusxm.emma.generated;

import android.icu.text.ScientificNumberFormatter;

public class SeekItem extends  Object{
    private transient long swigCPtr;

    public SeekItem(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(SeekItem obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public SeekItem(SeekItem.RelativeItem relativeItem, Seconds timeOffsetSeconds) {
    }

    public SeekItem(SeekItem.RelativeItem relativeItem) {
    }

    public SeekItem(SeekableItem segment, Seconds timeOffsetSeconds) {
    }

    public SeekItem(SeekableItem segment) {

    }

    public SeekItem(PlayableAndSeekableItem segment, Seconds timeOffsetSeconds) {
    }

    public SeekItem(PlayableAndSeekableItem segment) {
    }

    public SeekItem(SeekItem other) {
    }

    public SeekItem.Type getSeekType() {
        return null;
    }

    public com.siriusxm.emma.generated.PlayableItem.Type getPlayableItemType() {
        return null;
    }

    public Seconds getTimeOffsetSeconds() {
        return null;
    }

    public Status getRelativeItem(RelativeItemType item) {
        return null;
    }

    public Status getSeekableItem(SeekableItem item) {
        return null;
    }

    public Status getPlayableAndSeekableItem(PlayableAndSeekableItem item) {
        return null;
    }

    public boolean isNull() {
        return false;
    }

    public static final class Type {
        public static final SeekItem.Type Unknown = new SeekItem.Type();
        public static final SeekItem.Type SeekFromRelative = new SeekItem.Type();
        public static final SeekItem.Type SeekFromSeekableItem = new SeekItem.Type();
        public static final SeekItem.Type SeekFromPlayableAndSeekableItem = new SeekItem.Type();
        private static SeekItem.Type[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static SeekItem.Type swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new SeekItem.Type[]{Unknown, SeekFromRelative, SeekFromSeekableItem, SeekFromPlayableAndSeekableItem};
            swigNext = 0;
        }
    }

    public static final class RelativeItem {
        public static final SeekItem.RelativeItem NextCut = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem PreviousCut = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem ReplayCut = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem Live = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem TimeOffsetFromCurrent = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem StartOver = new SeekItem.RelativeItem();
        public static final SeekItem.RelativeItem BeginningOfBuffer = new SeekItem.RelativeItem();
        private static SeekItem.RelativeItem[] swigValues;
        private static int swigNext;

        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static SeekItem.RelativeItem swigToEnum(int swigValue) {
            return null;
        }

        static {
            swigValues = new SeekItem.RelativeItem[]{NextCut, PreviousCut, ReplayCut, Live, TimeOffsetFromCurrent, StartOver, BeginningOfBuffer};
            swigNext = 0;
        }
    }
}
