package com.siriusxm.emma.platform.audio;

public interface IAudioPlayer {

    void init(long nativePtr, int decoderType);

    void setCallback(long nativePtr);

    void reset(long position);

    void play();

    void pause();

    void close();

    void cleanup();

    void setVolume(double volume);

    double getVolume();

    void setPosition(long position);

    long getPosition();

    void setPlayPositionMarker(long positionMarker);

    void flush();
}
