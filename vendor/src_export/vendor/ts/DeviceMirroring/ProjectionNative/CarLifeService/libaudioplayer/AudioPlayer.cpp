/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name: AudioPlayer.cpp
 *  File Descriptoin:
 *      Create procee threads of media, navi tts, vr tts.
 *      Offer interactions with CarlifeService for media, navi tts, vr tts.
 *
 *  Author: chucm0418
 *  Date: 2017.3.6
 *
 ******************************************************************/

#define LOG_NDEBUG 0
#define LOG_TAG "CarlifeAudioPlayer"
#include <utils/Log.h>
#include<pthread.h>

#include "ITrack.h"

#include "AudioPlayer.h"
#include "CarlifeLog.h"

using namespace android;

enum {
    REQUEST_AUDIO_FOCUS,
    ABONDOM_AUDIO_FOCUS,
};


sp<AudioPlayer> AudioPlayer::mInstance = NULL;

AudioPlayer::AudioPlayer() {
    CarlifeLog::d("CarlifeAudioPlayer::AudioPlayer");
    mIsAudioPlayerInit = false;
}

AudioPlayer::~AudioPlayer() {
    CarlifeLog::d("CarlifeAudioPlayer::~AudioPlayer");
    mIsAudioPlayerInit = false;
}

sp<AudioPlayer> AudioPlayer::getInstance() {
    if (mInstance == NULL) {
        mInstance = new AudioPlayer();
    }

    return mInstance;
}

void AudioPlayer::clearInstance() {
    mInstance = NULL;
}

void AudioPlayer::setListener(const sp<CarlifeListener>& listener) {
    mListener = listener;
}

status_t AudioPlayer::onAudioFocusChange(int type, int focusChange) {
    ITrack::getInstance(E_AUDIO_TYPE(type))->onAudioFocusChange(focusChange);
    return 0;
}

status_t AudioPlayer::onBTCallStateChange(int state) {
    CarlifeLog::d("CarlifeAudioPlayer::AuidoPlayer onBTCallStateChange state%d", state);
    return 0;
}

status_t AudioPlayer::setVolume(int type, int volume) {
    ITrack::getInstance(E_AUDIO_TYPE(type))->setVolume(volume);
    return 0;
}

uint32_t AudioPlayer::initAudioThreads() {
    uint32_t ret = 0;
    mIsAudioPlayerInit = true;

    ITrack::setAudioPlayerListener(mListener);

    ret += ITrack::getInstance(AUDIO_TYPE_MEDIA)->initThread();
    ret += ITrack::getInstance(AUDIO_TYPE_TTS)->initThread();
    ret += ITrack::getInstance(AUDIO_TYPE_VR)->initThread();

    return ret;
}

status_t AudioPlayer::disconnect() {
    CarlifeLog::d("CarlifeAudioPlayer::AuidoPlayer disconnect start");
    if (!mIsAudioPlayerInit) {
        CarlifeLog::d("CarlifeAudioPlayer::AudioPlayer AudioPlayer is not init!");
        return NO_ERROR;
    }
    mIsAudioPlayerInit = false;
    ITrack::getInstance(AUDIO_TYPE_MEDIA)->disconnect();
    ITrack::getInstance(AUDIO_TYPE_TTS)->disconnect();
    ITrack::getInstance(AUDIO_TYPE_VR)->disconnect();
    mInstance.clear();
    mInstance = NULL;
    CarlifeLog::d("CarlifeAudioPlayer::AuidoPlayer disconnect end");
    return 0;
}

void AudioPlayer::ModuleStateListener::onModuleStateChanged(int moduleID, int statusID) {
    ITrack::getInstance(AUDIO_TYPE_MEDIA)->onModuleStateChanged(moduleID, statusID);
    ITrack::getInstance(AUDIO_TYPE_TTS)->onModuleStateChanged(moduleID, statusID);
    ITrack::getInstance(AUDIO_TYPE_VR)->onModuleStateChanged(moduleID, statusID);
}
