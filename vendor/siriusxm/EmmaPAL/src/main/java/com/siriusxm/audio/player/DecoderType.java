package com.siriusxm.audio.player;

public enum DecoderType {
    UNKNOWN,
    AAC,
    MP4;

    public static DecoderType fromInt(int value) {
        for (DecoderType type : values()) {
            if (type.ordinal() == value) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
