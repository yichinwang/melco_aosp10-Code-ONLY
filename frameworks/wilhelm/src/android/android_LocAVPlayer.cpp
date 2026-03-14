/*
 * Copyright (C) 2011 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

//#define USE_LOG SLAndroidLogLevel_Verbose

#include "sles_allinclusive.h"

#include <media/IMediaHTTPService.h>
#include <media/IMediaPlayerService.h>
#include <media/mediaplayer.h>

#include "android_LocAVPlayer.h"

#include "HTTPHelper.h"

#include "utils/String16.h"

namespace android {

//--------------------------------------------------------------------------------------------------
LocAVPlayer::LocAVPlayer(const AudioPlayback_Parameters* params, bool hasVideo) :
        GenericMediaPlayer(params, hasVideo)
{
    SL_LOGD("LocAVPlayer::LocAVPlayer()");

}


LocAVPlayer::~LocAVPlayer() {
    SL_LOGD("LocAVPlayer::~LocAVPlayer()");

}

audio_usage_t usageForStreamType(audio_stream_type_t streamType) {
    switch (streamType) {
    case AUDIO_STREAM_MUSIC:
        return AUDIO_USAGE_MEDIA;
    case AUDIO_STREAM_VOICE_CALL:
        return AUDIO_USAGE_VOICE_COMMUNICATION;
    case AUDIO_STREAM_SYSTEM:
        return AUDIO_USAGE_ASSISTANCE_SONIFICATION;
    case AUDIO_STREAM_RING:
        return AUDIO_USAGE_NOTIFICATION_TELEPHONY_RINGTONE;
    case AUDIO_STREAM_ALARM:
        return AUDIO_USAGE_ALARM;
    case AUDIO_STREAM_NOTIFICATION:
        return AUDIO_USAGE_NOTIFICATION;
    default:
        // shouldn't happen, stream types on AudioPlayer have been sanitized by now.
        SL_LOGE("invalid stream type %d when converting to usage", streamType);
        return usageForStreamType(ANDROID_DEFAULT_OUTPUT_STREAM_TYPE);
    }
}

SLresult tagsForStreamType(char* tags, audio_stream_type_t streamType) {
    SLresult result = SL_RESULT_SUCCESS;

    switch (streamType) {
    case AUDIO_STREAM_MUSIC:
        strcpy(tags,"addr=BUS00_ENT");
        break;
    case AUDIO_STREAM_VOICE_CALL:
        strcpy(tags,"addr=BUS08_INFO_TEL_48");
        break;
    case AUDIO_STREAM_RING:
    case AUDIO_STREAM_SYSTEM:
    case AUDIO_STREAM_ALARM:
    case AUDIO_STREAM_NOTIFICATION:
        strcpy(tags,"addr=BUS01_INFO_NAVI");
        break;
    default:
        SL_LOGE("invalid stream type %d when converting to tags", streamType);
        strcpy(tags,"addr=BUS00_ENT");
        break;
    }

    return result;
}

void LocAVPlayer::writeToParcelForAudioAttr(Parcel *parcel) {

    audio_usage_t attr_usage = usageForStreamType(mPlaybackParams.streamType);

    audio_attributes_t attributes = {
        .content_type = AUDIO_CONTENT_TYPE_MUSIC,
        .usage = attr_usage,
        .source = AUDIO_SOURCE_DEFAULT,
        .flags = 0,
        .tags = ""
    };

    tagsForStreamType(attributes.tags, mPlaybackParams.streamType);

    int32_t flatten_tags = 1;

    parcel->writeInt32(attributes.usage);
    parcel->writeInt32(attributes.content_type);
    parcel->writeInt32(attributes.source);
    parcel->writeInt32(attributes.flags);
    parcel->writeInt32(flatten_tags);
    parcel->writeString16(String16(attributes.tags));

}

//--------------------------------------------------
// Event handlers
void LocAVPlayer::onPrepare() {
    SL_LOGD("LocAVPlayer::onPrepare()");

    Parcel audioAttrParcel;

    sp<IMediaPlayerService> mediaPlayerService(getMediaPlayerService());
    if (mediaPlayerService != NULL) {
        switch (mDataLocatorType) {
        case kDataLocatorUri:
            mPlayer = mediaPlayerService->create(mPlayerClient /*IMediaPlayerClient*/,
                    mPlaybackParams.sessionId);
            if (mPlayer == NULL) {
                SL_LOGE("media player service failed to create player by URI");
            } else {
                sp <IMediaHTTPService> mediaHTTPService;
#ifndef __BRILLO__
                // As Brillo doesn't have a Java layer, we don't have to call this
                // function since it would return NULL anyways. Not having this
                // function call allows us to significantly reduce the size of the
                // Brillo checkout.
                mediaHTTPService = CreateHTTPServiceInCurrentJavaContext();
#endif
                writeToParcelForAudioAttr(&audioAttrParcel);
                mPlayer->setParameter(KEY_PARAMETER_AUDIO_ATTRIBUTES, audioAttrParcel);
                status_t status =  mPlayer->setDataSource(
                    mediaHTTPService, mDataLocator.uriRef, NULL /*headers*/);
                if (status != NO_ERROR) {
                    SL_LOGE("setDataSource failed");
                    mPlayer.clear();
                }
            }
            break;
        case kDataLocatorFd:
            mPlayer = mediaPlayerService->create(mPlayerClient /*IMediaPlayerClient*/,
                    mPlaybackParams.sessionId);
            if (mPlayer == NULL) {
                SL_LOGE("media player service failed to create player by FD");
            } else {
                writeToParcelForAudioAttr(&audioAttrParcel);
                mPlayer->setParameter(KEY_PARAMETER_AUDIO_ATTRIBUTES, audioAttrParcel);

                if (mPlayer->setDataSource(mDataLocator.fdi.fd, mDataLocator.fdi.offset,
                      mDataLocator.fdi.length) != NO_ERROR) {
                    SL_LOGE("setDataSource failed");
                    mPlayer.clear();
                }
            }
            // Binder dups the fd for use by mediaserver, so if we own the fd then OK to close now
            if (mDataLocator.fdi.mCloseAfterUse) {
                (void) ::close(mDataLocator.fdi.fd);
                mDataLocator.fdi.fd = -1;
                mDataLocator.fdi.mCloseAfterUse = false;
            }
            break;
        case kDataLocatorNone:
            SL_LOGE("no data locator for MediaPlayer object");
            break;
        default:
            SL_LOGE("unsupported data locator %d for MediaPlayer object", mDataLocatorType);
            break;
        }
    }
    if (mPlayer == NULL) {
        mStateFlags |= kFlagPreparedUnsuccessfully;
    }
    // blocks until mPlayer is prepared
    GenericMediaPlayer::onPrepare();
    SL_LOGD("LocAVPlayer::onPrepare() done");
}

} // namespace android
