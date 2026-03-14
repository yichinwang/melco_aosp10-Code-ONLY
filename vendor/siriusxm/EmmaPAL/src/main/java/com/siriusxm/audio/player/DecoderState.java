package com.siriusxm.audio.player;

public class DecoderState {
    public static final int UNKNOWN = -1;
    public static final int WAITING_FOR_DATA = 0;
    public static final int DECODING = 1;
    public static final int UNDERRUN = 2;
    public static final int PAUSED = 3;
    public static final int FINISHED = 4;
    public static final int DECODER_ERROR = 5;

    private final int mVal;
    private final String mName;
    private final boolean mIsLastChunk;

    public DecoderState(int val) {
        mVal = val;
        mIsLastChunk = false;
        mName = getName();
    }

    public DecoderState(int val, boolean isLastChunk) {
        mVal = val;
        mIsLastChunk = isLastChunk;
        mName = getName();
    }

    public String name() {
        return mName;
    }

    public int val() {
        return mVal;
    }

    public boolean isLastChunk() {
        return mIsLastChunk;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        DecoderState that = (DecoderState) o;

        return mVal == that.val();
    }

    @Override
    public int hashCode() {
        return mVal;
    }

    private String getName() {
        switch (mVal) {
            case WAITING_FOR_DATA:
                return "WAITING_FOR_DATA";
            case DECODING:
                return "DECODING";
            case UNDERRUN:
                return "UNDERRUN";
            case PAUSED:
                return "PAUSED";
            case FINISHED:
                return "FINISHED";
            case DECODER_ERROR:
                return "DECODER_ERROR";
            default:
                return "UNKNOWN";
        }
    }
}
