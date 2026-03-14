/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:com_thundersoft_carlife_CarlifeManager.cpp
 *
 *  Author:
 *      hanlang0802
 *  Date:
 *      2017/03/15
 *
 ******************************************************************/
#define LOG_NDEBUG 0
#define LOG_TAG "CarlifeManagerJNI"

#include <utils/Log.h>
#include <assert.h>
#include <utils/Errors.h>
#include <utils/String8.h>
#include <gui/Surface.h>

#include "jni.h"
#include "nativehelper/JNIHelp.h"

#include "android_runtime/AndroidRuntime.h"
#include "android_runtime/android_view_Surface.h"

#include "CarlifeLog.h"
#include "CarlifeVehicle.h"
#include "CarlifeService.h"
#include "VideoPlayer.h"
#include "AudioPlayer.h"
#include "ICarlifeListener.h"
#include "AudioRecorder.h"

using namespace android;

struct fields_t {
    sp<CarlifeService> mCarlifeService;
    sp<CarlifeVehicle> mCarlifeVehicle;
    sp<CarlifeListener> mListener;
    sp<VideoPlayer> mVideoPlayer;
    sp<AudioPlayer> mAudioPlayer;
    sp<AudioRecorder> mAudioRecorder;
    jmethodID mConnectSuccess;
    jmethodID mConnectFailure;
    jmethodID mConnectException;
    jmethodID mDisconnect;
    jmethodID mAppGoBackground;
    jmethodID mAppGoForeground;
    jmethodID mGoToDesktop;
    jmethodID mModuleStateChanged;
    jmethodID mBtIdentifyResultInd;
    jmethodID mFeatureConfigureFinish;
    jmethodID mStartBtAutoPairRequest;
    jmethodID mMdBtPairInfo;
    jmethodID mBtHfpRequest;
    jmethodID mBtHfpStatusRequest;
    jmethodID mTelState;
    jmethodID mRequestAudioFocus;
    jmethodID mAbondomAudioFocus;
    jmethodID mMediaPlayStatusChanged;
    jmethodID mRequestMicFocus;
    jmethodID mAbondomMicFocus;
    jmethodID mInputStreamCheck;
    jmethodID mCarlifeServerDied;
    jmethodID mMDDisplay;
    jmethodID mVideoDataReceiveTimeout;
    jmethodID mVideoDataCached;
    jmethodID mOnMediaProgressChanged;
    jmethodID mOnMediaInfoChanged;
    jmethodID mOnMdInfo;
    jmethodID mOnTbtInfoChanged;
};

static fields_t fields;


static const char* const kClassPathName =
        "com/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/CarLifeManager";
static const char* const MediaInfoClassPathName =
        "com/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/MediaInfo";
static const char* const TbtInfoClassPathName =
        "com/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/TbtInfo";
static jclass mediaInfoClass;
static jclass tbtInfoClass;

class JNICarlifeListener: public CarlifeListener {
public:
    JNICarlifeListener(JNIEnv* env, jobject thiz);
    virtual ~JNICarlifeListener();
    virtual void onConnectSuccess();
    virtual void onConnectFailure();
    virtual void onConnectException(int exception);
    virtual void onDisconnect();
    virtual void onAppGoBackground();
    virtual void onAppGoForeground();
    virtual void onGoToDesktop();
    virtual void onModuleStateChanged(int module, int state);
    virtual void onBtIdentifyResultInd(int status, String8& address);
    virtual void onFeatureConfigureFinish();
    virtual void onStartBtAutoPairRequest(int ostype, String8& mdaddress);
    // virtual void onMdBtPairInfo(String8& address, String8& passKey, String8& hash,
    //                             String8& randomizer, String8& uuid, String8& name, int status);
    virtual void onBtHfpRequest(int command, String8& phoneNum, int dtmfCode);
    virtual void onBtHfpStatusRequest(int type);
    virtual void onTelState(int state);
    virtual int onRequestAudioFocus(int type);
    virtual int onAbondomAudioFocus(int type);
    virtual void onMediaPlayStatusChanged(int status);
    virtual status_t onRequestMicResource();
    virtual status_t onAbandonMicResource();
    virtual int onInputStreamCheck();
    virtual void onCarlifeServerDied();
    virtual void onMdDisplay(int width, int height, int framerate);
    virtual void onVideoDataReceiveTimeout();
    virtual void onVideoDataCached();

    virtual void onMediaProgressChanged(int progress);
    virtual void onMediaInfoChanged(String8& source,
                                    String8& song,
                                    String8& artist,
                                    String8& album,
                                    String8& albumArt,
                                    String8& songId,
                                    int duration,
                                    int playlistNum,
                                    int mode);
    virtual void onMdInfo(String8& mdBtAddr);
    virtual void onTbtInfoChanged(String8& roadName,
                                int action,
                                int nextTurn,
                                int totalDistance,
                                int remainDistance,
                                int time);

private:
    static JNIEnv* getJNIEnv(bool* needsDetach);
    static void detachJNI();
    jclass mClazz;
};

JNICarlifeListener::JNICarlifeListener(JNIEnv* env, jobject thiz) {
    mClazz = NULL;
    jclass clazz = env->GetObjectClass(thiz);
    if (clazz == NULL) {
        CarlifeLog::e("CarlifeJNI::Can't find com/thundersoft/carlife/CarlifeManager");
        jniThrowException(env, "java/lang/Exception", NULL);
        return;
    }

    mClazz = (jclass)env->NewGlobalRef(clazz);
}

JNIEnv *JNICarlifeListener::getJNIEnv(bool *needsDetach) {
    *needsDetach = false;
    JNIEnv *env = AndroidRuntime::getJNIEnv();
    if (env == NULL) {
        JavaVMAttachArgs args = {JNI_VERSION_1_4, NULL, NULL};
        JavaVM *vm = AndroidRuntime::getJavaVM();
        int result = vm->AttachCurrentThread(&env, reinterpret_cast<void *>(&args));
        if (result != JNI_OK) {
            CarlifeLog::e("CarlifeJNI::thread attach failed: %#x", result);
            return NULL;
        }
        *needsDetach = true;
    }

    return env;
}

void JNICarlifeListener::detachJNI() {
    JavaVM* vm = AndroidRuntime::getJavaVM();
    int result = vm->DetachCurrentThread();
    if (result != JNI_OK) {
        CarlifeLog::e("CarlifeJNI::thread detach failed: %#x", result);
    }
}

JNICarlifeListener::~JNICarlifeListener() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        env->DeleteGlobalRef(mClazz);
    } else {
        CarlifeLog::w("CarlifeJNI::leaking JNI object references");
    }

    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onConnectSuccess() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mConnectSuccess == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onConnectSuccess", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mConnectSuccess = mid;
        }

        env->CallStaticVoidMethod(mClazz, fields.mConnectSuccess);
    } else {
        CarlifeLog::w("CarlifeJNI::onConnectSuccess event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onConnectFailure() {
    CarlifeLog::d("CarlifeJNI::JNICarlifeListener::onConnectFailure");
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mConnectFailure == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onConnectFailure", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mConnectFailure = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mConnectFailure);
    } else {
        CarlifeLog::w("CarlifeJNI::onConnectFailure event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onConnectException(int exception) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mConnectException == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onConnectException", "(I)V");
            if (mid == NULL) {
                return;
            }
            fields.mConnectException = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mConnectException, exception);
    } else {
        CarlifeLog::w("CarlifeJNI::onConnectException event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onDisconnect() {
    CarlifeLog::d("CarlifeJNI::onDisconnect");
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mDisconnect == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onDisconnect", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mDisconnect = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mDisconnect);
    } else {
        CarlifeLog::w("CarlifeJNI::onDisconnect event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onAppGoBackground() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mAppGoBackground == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onAppGoBackground", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mAppGoBackground = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mAppGoBackground);
    } else {
        CarlifeLog::w("CarlifeJNI::onAppGoBackground event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onAppGoForeground() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mAppGoForeground == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onAppGoForeground", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mAppGoForeground = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mAppGoForeground);
    } else {
        CarlifeLog::w("CarlifeJNI::onAppGoForeground event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onGoToDesktop() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mGoToDesktop == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onGoToDesktop", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mGoToDesktop = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mGoToDesktop);
    } else {
        CarlifeLog::w("CarlifeJNI::onGoToDesktop event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onModuleStateChanged(int module, int state) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mModuleStateChanged == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onModuleStateChanged", "(II)V");
            if (mid == NULL) {
                return;
            }
            fields.mModuleStateChanged = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mModuleStateChanged, module, state);
    } else {
        CarlifeLog::w("CarlifeJNI::onModuleStateChanged event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onBtIdentifyResultInd(int status, String8& address) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mBtIdentifyResultInd == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz,
                                                   "onBtIdentifyResultInd",
                                                   "(ILjava/lang/String;)V");
            if (mid == NULL) {
                return;
            }
            fields.mBtIdentifyResultInd = mid;
        }
        jstring jaddress = env->NewStringUTF(address.string());

        env->CallStaticVoidMethod(mClazz, fields.mBtIdentifyResultInd, status, jaddress);

        env->DeleteLocalRef(jaddress);
        jaddress = NULL;
    } else {
        CarlifeLog::w("CarlifeJNI::onBtIdentifyResultInd event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}
void JNICarlifeListener::onFeatureConfigureFinish() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mFeatureConfigureFinish == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onFeatureConfigureFinish", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mFeatureConfigureFinish = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mFeatureConfigureFinish);
    } else {
        CarlifeLog::w("CarlifeJNI::onFeatureConfigureFinish event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onStartBtAutoPairRequest(int ostype, String8& mdaddress) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mStartBtAutoPairRequest == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz,
                                                   "onStartBtAutoPairRequest",
                                                   "(ILjava/lang/String;)V");
            if (mid == NULL) {
                return;
            }
            fields.mStartBtAutoPairRequest = mid;
        }
        jstring jmdaddress = env->NewStringUTF(mdaddress.string());

        env->CallStaticVoidMethod(mClazz, fields.mStartBtAutoPairRequest, ostype, jmdaddress);

        env->DeleteLocalRef(jmdaddress);
        jmdaddress = NULL;
    } else {
        CarlifeLog::w("CarlifeJNI::onStartBtAutoPairRequest event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

// void JNICarlifeListener::onMdBtPairInfo(String8& address, String8& passKey, String8& hash,
//                                         String8& randomizer, String8& uuid, String8& name,
//                                         int status) {
//     bool needsDetach = false;
//     JNIEnv* env = getJNIEnv(&needsDetach);
//     if (env != NULL) {
//         if (fields.mMdBtPairInfo == NULL) {
//             jmethodID mid = env->GetStaticMethodID(mClazz, "onMdBtPairInfo",
//                                                    "(Ljava/lang/String;Ljava/lang/String;"
//                                                    "Ljava/lang/String;Ljava/lang/String;"
//                                                    "Ljava/lang/String;Ljava/lang/String;I)V");
//             if (mid == NULL) {
//                 return;
//             }
//             fields.mMdBtPairInfo = mid;
//         }
//         jstring jaddress = env->NewStringUTF(address.string());
//         jstring jpassKey = env->NewStringUTF(passKey.string());
//         jstring jhash = env->NewStringUTF(hash.string());
//         jstring jrandomizer = env->NewStringUTF(randomizer.string());
//         jstring juuid = env->NewStringUTF(uuid.string());
//         jstring jname = env->NewStringUTF(name.string());

//         env->CallStaticVoidMethod(mClazz, fields.mMdBtPairInfo, jaddress,
//                                   jpassKey, jhash, jrandomizer, juuid, jname, status);

//         env->DeleteLocalRef(jaddress);
//         env->DeleteLocalRef(jpassKey);
//         env->DeleteLocalRef(jhash);
//         env->DeleteLocalRef(jrandomizer);
//         env->DeleteLocalRef(juuid);
//         env->DeleteLocalRef(jname);
//         jaddress = NULL;
//         jpassKey = NULL;
//         jhash = NULL;
//         jrandomizer = NULL;
//         juuid = NULL;
//         jname = NULL;
//     } else {
//         CarlifeLog::w("CarlifeJNI::onMdBtPairInfo event will not posted");
//     }
//     if (needsDetach) {
//         detachJNI();
//     }
// }

void JNICarlifeListener::onMediaProgressChanged(int progress) {
    bool needsDetach = false;
    JNIEnv *env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mOnMediaProgressChanged == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz,
                                                   "onMediaProgressChanged",
                                                   "(I)V");
            if (mid == NULL) {
                return;
            }
            fields.mOnMediaProgressChanged = mid;
        }

        env->CallStaticVoidMethod(mClazz,
                                  fields.mOnMediaProgressChanged,
                                  progress);
    } else {
        CarlifeLog::d("CarlifeJNI::onMediaProgressChanged event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onMediaInfoChanged(
    String8 &source,
    String8 &song,
    String8 &artist,
    String8 &album,
    String8 &albumArt,
    String8 &songId,
    int duration,
    int playlistNum,
    int mode
) {
    bool needsDetach = false;
    JNIEnv *env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mOnMediaInfoChanged == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onMediaInfoChanged",
                "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/MediaInfo;)V");
            if (mid == NULL) {
                CarlifeLog::d("CarlifeJNI::mid is NULL return");
                return;
            }
            fields.mOnMediaInfoChanged = mid;
        }

        jfieldID sourceField =
            env->GetFieldID(mediaInfoClass, "source", "Ljava/lang/String;");
        jfieldID songField =
            env->GetFieldID(mediaInfoClass, "song", "Ljava/lang/String;");
        jfieldID artistField =
            env->GetFieldID(mediaInfoClass, "artist", "Ljava/lang/String;");
        jfieldID albumField =
            env->GetFieldID(mediaInfoClass, "album", "Ljava/lang/String;");
        jfieldID albumArtField =
            env->GetFieldID(mediaInfoClass, "albumArt", "[B");
        jfieldID songIdField =
            env->GetFieldID(mediaInfoClass, "songId", "Ljava/lang/String;");
        jfieldID durationField =
            env->GetFieldID(mediaInfoClass, "duration", "I");
        jfieldID playlistNumField =
            env->GetFieldID(mediaInfoClass, "playlistNum", "I");
        jfieldID modeField = env->GetFieldID(mediaInfoClass, "mode", "I");

        jobject mediaInfoObj = env->AllocObject(mediaInfoClass);

        jstring jsource = env->NewStringUTF(source.string());
        jstring jsong = env->NewStringUTF(song.string());
        jstring jartist = env->NewStringUTF(artist.string());
        jstring jalbum = env->NewStringUTF(album.string());
        size_t length = albumArt.length();
        jbyteArray jalbumArt = env->NewByteArray(length);
        env->SetByteArrayRegion(
                jalbumArt, 0, length, reinterpret_cast<const jbyte *>(albumArt.c_str()));
        jstring jsongId = env->NewStringUTF(songId.string());

        env->SetObjectField(mediaInfoObj, sourceField, jsource);
        env->SetObjectField(mediaInfoObj, songField, jsong);
        env->SetObjectField(mediaInfoObj, artistField, jartist);
        env->SetObjectField(mediaInfoObj, albumField, jalbum);
        env->SetObjectField(mediaInfoObj, albumArtField, jalbumArt);
        env->SetObjectField(mediaInfoObj, songIdField, jsongId);
        env->SetIntField(mediaInfoObj, durationField, duration);
        env->SetIntField(mediaInfoObj, playlistNumField, playlistNum);
        env->SetIntField(mediaInfoObj, modeField, mode);

        env->CallStaticVoidMethod(mClazz,
                                  fields.mOnMediaInfoChanged,
                                  mediaInfoObj);

        env->DeleteLocalRef(jsource);
        env->DeleteLocalRef(jsong);
        env->DeleteLocalRef(jartist);
        env->DeleteLocalRef(jalbum);
        env->DeleteLocalRef(jalbumArt);
        env->DeleteLocalRef(jsongId);

        jsource = NULL;
        jsong = NULL;
        jartist = NULL;
        jalbum = NULL;
        jalbumArt = NULL;
        jsongId = NULL;
        mediaInfoObj = NULL;
    } else {
        CarlifeLog::d("CarlifeJNI::onMediaInfoChanged event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onTbtInfoChanged(
    String8& roadName,
    int action,
    int nextTurn,
    int totalDistance,
    int remainDistance,
    int time) {
    bool needsDetach = false;
    JNIEnv *env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mOnTbtInfoChanged == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onTbtInfoChanged",
                "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/TbtInfo;)V");
            if (mid == NULL) {
                CarlifeLog::d("CarlifeJNI::mid is NULL return");
                return;
            }
            fields.mOnTbtInfoChanged = mid;
        }

        jfieldID roadNameField = env->GetFieldID(tbtInfoClass, "roadName", "Ljava/lang/String;");
        jfieldID actionField = env->GetFieldID(tbtInfoClass, "action", "I");
        jfieldID nextTurnField = env->GetFieldID(tbtInfoClass, "nextTurn", "I");
        jfieldID totalDistanceField = env->GetFieldID(tbtInfoClass, "totalDistance", "I");
        jfieldID remainDistanceField = env->GetFieldID(tbtInfoClass, "remainDistance", "I");
        jfieldID timeField = env->GetFieldID(tbtInfoClass, "time", "I");

        jobject tbtInfoObj = env->AllocObject(tbtInfoClass);

        jstring jroadName = env->NewStringUTF(roadName.string());

        env->SetObjectField(tbtInfoObj, roadNameField, jroadName);
        env->SetIntField(tbtInfoObj, actionField, action);
        env->SetIntField(tbtInfoObj, nextTurnField, nextTurn);
        env->SetIntField(tbtInfoObj, totalDistanceField, totalDistance);
        env->SetIntField(tbtInfoObj, remainDistanceField, remainDistance);
        env->SetIntField(tbtInfoObj, timeField, time);

        env->CallStaticVoidMethod(mClazz, fields.mOnTbtInfoChanged, tbtInfoObj);

        env->DeleteLocalRef(tbtInfoObj);
        env->DeleteLocalRef(jroadName);

        jroadName = NULL;
        tbtInfoObj = NULL;
    } else {
        CarlifeLog::d("CarlifeJNI::onTbtInfoChanged event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onMdInfo(String8 &mdBtAddr) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mOnMdInfo == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onMdInfo", "(Ljava/lang/String;)V");
            if (mid == NULL) {
                return;
            }
            fields.mOnMdInfo = mid;
        }
        jstring jmdbtAddr = env->NewStringUTF(mdBtAddr.string());

        env->CallStaticVoidMethod(mClazz, fields.mOnMdInfo, jmdbtAddr);

        env->DeleteLocalRef(jmdbtAddr);
        jmdbtAddr = NULL;
    } else {
        CarlifeLog::w("CarlifeJNI::onMdInfo event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onBtHfpRequest(int command, String8& phoneNum, int dtmfCode) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mBtHfpRequest == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onBtHfpRequest",
                                                   "(ILjava/lang/String;I)V");
            if (mid == NULL) {
                return;
            }
            fields.mBtHfpRequest = mid;
        }
        jstring jphoneNum = env->NewStringUTF(phoneNum.string());

        env->CallStaticVoidMethod(mClazz, fields.mBtHfpRequest, command, jphoneNum, dtmfCode);

        env->DeleteLocalRef(jphoneNum);
        jphoneNum = NULL;
    } else {
        CarlifeLog::w("CarlifeJNI::onBtHfpRequest event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onBtHfpStatusRequest(int type) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mBtHfpStatusRequest == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onBtHfpStatusRequest", "(I)V");
            if (mid == NULL) {
                return;
            }
            fields.mBtHfpStatusRequest = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mBtHfpStatusRequest, type);
    } else {
        CarlifeLog::w("CarlifeJNI::onBtHfpStatusRequest event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onTelState(int state) {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mTelState == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onTelState", "(I)V");
            if (mid == NULL) {
                return;
            }
            fields.mTelState = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mTelState, state);
    } else {
        CarlifeLog::w("CarlifeJNI::onTelState event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

int JNICarlifeListener::onRequestAudioFocus(int type) {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mRequestAudioFocus == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onRequestAudioFocus", "(I)I");
            if (mid == NULL) {
                return ret;
            }
            fields.mRequestAudioFocus = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mRequestAudioFocus, type);
        CarlifeLog::d("CarlifeJNI::onRequestAudioFocus, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onRequestAudioFocus event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
    return ret;
}

int JNICarlifeListener::onAbondomAudioFocus(int type) {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mAbondomAudioFocus == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onAbondomAudioFocus", "(I)I");
            if (mid == NULL) {
                return ret;
            }
            fields.mAbondomAudioFocus = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mAbondomAudioFocus, type);
        CarlifeLog::d("CarlifeJNI::onAbondomAudioFocus, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onAbondomAudioFocus event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
    return ret;
}

int JNICarlifeListener::onInputStreamCheck() {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mInputStreamCheck == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onInputStreamCheck", "()I");
            if (mid == NULL) {
                return ret;
            }
            fields.mInputStreamCheck = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mInputStreamCheck);
        CarlifeLog::d("CarlifeJNI::onInputStreamCheck, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onInputStreamCheck event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
    return ret;
}

void JNICarlifeListener::onMediaPlayStatusChanged(int status) {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mMediaPlayStatusChanged == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onMediaPlayStatusChanged", "(I)V");
            if (mid == NULL) {
                return;
            }
            fields.mMediaPlayStatusChanged = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mMediaPlayStatusChanged, status);
        CarlifeLog::d("CarlifeJNI::onMediaPlayStatusChanged, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onMediaPlayStatusChanged event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
    return;
}

status_t JNICarlifeListener::onRequestMicResource() {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mRequestMicFocus == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onRequestMicResource", "()I");
            if (mid == NULL) {
                return ret;
            }
            fields.mRequestMicFocus = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mRequestMicFocus);
        CarlifeLog::d("CarlifeJNI::onRequestMicResource, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onRequestMicFocus event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }

    return ret;
}

status_t JNICarlifeListener::onAbandonMicResource() {
    bool needsDetach = false;
    int ret = -1;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mAbondomMicFocus == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onAbandonMicResource", "()I");
            if (mid == NULL) {
                return ret;
            }
            fields.mAbondomMicFocus = mid;
        }
        ret = env->CallStaticIntMethod(mClazz, fields.mAbondomMicFocus);
        CarlifeLog::d("CarlifeJNI::onAbandonMicResource, ret:%d", ret);
    } else {
        CarlifeLog::w("CarlifeJNI::onAbondomMicFocus event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }

    return ret;
}

void JNICarlifeListener::onCarlifeServerDied() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mCarlifeServerDied == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onCarlifeServerDied", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mCarlifeServerDied = mid;
        }
        env->CallStaticVoidMethod(mClazz, fields.mCarlifeServerDied);
    } else {
        CarlifeLog::w("CarlifeJNI::onCarlifeServerDied event will not posted");
    }
    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onMdDisplay(int width, int height, int framerate) {
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->carLifeDataSubscribe();
    }
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mMDDisplay == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onMdDisplay", "(III)V");
            if (mid == NULL) {
                return;
            }
            fields.mMDDisplay = mid;
        }

        env->CallStaticVoidMethod(mClazz, fields.mMDDisplay, width, height, framerate);
    } else {
        CarlifeLog::w("CarlifeJNI::onMdDisplay event will not posted");
    }

    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onVideoDataReceiveTimeout() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mVideoDataReceiveTimeout == NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onVideoDataReceiveTimeout", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mVideoDataReceiveTimeout = mid;
        }

        env->CallStaticVoidMethod(mClazz, fields.mVideoDataReceiveTimeout);
    } else {
        CarlifeLog::w("CarlifeJNI::onVideoDataReceiveTimeout event will not posted");
    }

    if (needsDetach) {
        detachJNI();
    }
}

void JNICarlifeListener::onVideoDataCached() {
    bool needsDetach = false;
    JNIEnv* env = getJNIEnv(&needsDetach);
    if (env != NULL) {
        if (fields.mVideoDataCached== NULL) {
            jmethodID mid = env->GetStaticMethodID(mClazz, "onVideoDataCached", "()V");
            if (mid == NULL) {
                return;
            }
            fields.mVideoDataCached = mid;
        }

        env->CallStaticVoidMethod(mClazz, fields.mVideoDataCached);
    } else {
        CarlifeLog::w("CarlifeJNI::onVideoDataCached event will not posted");
    }

    if (needsDetach) {
        detachJNI();
    }
}

// --------------------------------------------------------------------

static void CarlifeManager_native_init(JNIEnv *env) {
    jclass clazz;
    CarlifeLog::d("CarlifeJNI::native_init");
    clazz = env->FindClass(kClassPathName);
    if (clazz == NULL) {
        return;
    }

    jclass cls = env->FindClass(MediaInfoClassPathName);
    if (mediaInfoClass != NULL) {
        env->DeleteGlobalRef(mediaInfoClass);
    }
    mediaInfoClass = (jclass)env->NewGlobalRef(cls);

    jclass cls_tbt = env->FindClass(TbtInfoClassPathName);
    if (tbtInfoClass != NULL) {
        env->DeleteGlobalRef(tbtInfoClass);
    }
    tbtInfoClass = (jclass)env->NewGlobalRef(cls_tbt);

    fields.mConnectSuccess = env->GetStaticMethodID(clazz, "onConnectSuccess", "()V");
    fields.mConnectFailure = env->GetStaticMethodID(clazz, "onConnectFailure", "()V");
    fields.mConnectException = env->GetStaticMethodID(clazz, "onConnectException", "(I)V");
    fields.mDisconnect      = env->GetStaticMethodID(clazz, "onDisconnect", "()V");
    fields.mAppGoBackground = env->GetStaticMethodID(clazz, "onAppGoBackground", "()V");
    fields.mAppGoForeground = env->GetStaticMethodID(clazz, "onAppGoForeground", "()V");
    fields.mGoToDesktop  = env->GetStaticMethodID(clazz, "onGoToDesktop", "()V");
    fields.mModuleStateChanged = env->GetStaticMethodID(clazz, "onModuleStateChanged", "(II)V");
    fields.mBtIdentifyResultInd = env->GetStaticMethodID(clazz,
        "onBtIdentifyResultInd", "(ILjava/lang/String;)V");
    fields.mFeatureConfigureFinish = env->GetStaticMethodID(clazz,
        "onFeatureConfigureFinish", "()V");
    fields.mStartBtAutoPairRequest = env->GetStaticMethodID(clazz,
        "onStartBtAutoPairRequest", "(ILjava/lang/String;)V");
    // fields.mMdBtPairInfo = env->GetStaticMethodID(clazz,
    //     "onMdBtPairInfo", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;"
    //                       "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V");
    fields.mBtHfpRequest = env->GetStaticMethodID(clazz,
        "onBtHfpRequest", "(ILjava/lang/String;I)V");
    fields.mBtHfpStatusRequest = env->GetStaticMethodID(clazz, "onBtHfpStatusRequest", "(I)V");
    fields.mTelState = env->GetStaticMethodID(clazz, "onTelState", "(I)V");
    fields.mRequestAudioFocus = env->GetStaticMethodID(clazz, "onRequestAudioFocus", "(I)I");
    fields.mAbondomAudioFocus = env->GetStaticMethodID(clazz, "onAbondomAudioFocus", "(I)I");
    fields.mInputStreamCheck = env->GetStaticMethodID(clazz, "onInputStreamCheck", "()I");
    fields.mMediaPlayStatusChanged = env->GetStaticMethodID(clazz, "onMediaPlayStatusChanged",
                                     "(I)V");
    fields.mRequestMicFocus = env->GetStaticMethodID(clazz, "onRequestMicResource", "()I");
    fields.mAbondomMicFocus = env->GetStaticMethodID(clazz, "onAbandonMicResource", "()I");
    fields.mCarlifeServerDied = env->GetStaticMethodID(clazz, "onCarlifeServerDied", "()V");
    fields.mMDDisplay = env->GetStaticMethodID(clazz, "onMdDisplay", "(III)V");
    fields.mVideoDataReceiveTimeout = env->GetStaticMethodID(clazz,
        "onVideoDataReceiveTimeout", "()V");
    fields.mVideoDataCached = env->GetStaticMethodID(clazz, "onVideoDataCached", "()V");
    fields.mOnMediaProgressChanged = env->GetStaticMethodID(clazz, "onMediaProgressChanged",
                                     "(I)V");
    fields.mOnMediaInfoChanged = env->GetStaticMethodID(clazz, "onMediaInfoChanged",
     "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/MediaInfo;)V");
    fields.mOnMdInfo = env->GetStaticMethodID(clazz, "onMdInfo", "(Ljava/lang/String;)V");
    fields.mOnTbtInfoChanged = env->GetStaticMethodID(clazz, "onTbtInfoChanged",
     "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/TbtInfo;)V");
}

static void CarlifeManager_native_setup(JNIEnv *env, jobject thiz) {
    CarlifeLog::d("CarlifeJNI::native_setup");
}

static void CarlifeManger_native_finalize(JNIEnv *env, jobject thiz) {
    CarlifeLog::d("CarlifeJNI::native_finalize");

    sp<CarlifeVehicle> clVehicle = fields.mCarlifeVehicle;
    if (clVehicle != NULL) {
        clVehicle->disconnect();
        clVehicle->setListener(NULL);
    }
    fields.mCarlifeService.clear();
    fields.mCarlifeService = NULL;

    fields.mCarlifeVehicle.clear();
    fields.mCarlifeVehicle = NULL;

    fields.mVideoPlayer.clear();
    fields.mVideoPlayer = NULL;

    fields.mAudioRecorder.clear();
    fields.mAudioRecorder = NULL;

    fields.mAudioPlayer.clear();
    fields.mAudioPlayer = NULL;

    fields.mListener.clear();
    fields.mListener = NULL;
}

static void CarlifeManager_native_createChannelsSocket(JNIEnv *env, jobject thiz) {
}

static void CarlifeManager_native_destroyChannelsSocket(JNIEnv *env, jobject thiz) {
}

static void CarlifeManager_native_resetUsbDevice(JNIEnv *env, jobject thiz, jstring deviceName) {
    CarlifeLog::d("CarlifeJNI::native_resetUsbDevice enter");

    const char *filename = env->GetStringUTFChars(deviceName, NULL);
    String8 mName(filename != NULL ? filename : "");
    env->ReleaseStringUTFChars(deviceName, filename);
    filename = NULL;


    CarlifeLog::d("CarlifeJNI::native_resetUsbDevice called resetUsbDevice");
    CarlifeVehicle::getInstance()->resetUsbDevice(mName);
    CarlifeLog::d("CarlifeJNI::native_resetUsbDevice exit");
}

static void CarlifeManager_native_launch_mode(JNIEnv *env, jobject thiz,
                                              jint mode) {
    CarlifeLog::d("CarlifeJNI::CarlifeManager_native_launch_mode mode[%d]", mode);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->launchMode(mode);
    }
}

static void CarlifeManager_native_setHuInfo(JNIEnv *env, jobject thiz,
                                            jstring manufacturer,
                                            jstring model, jstring release) {
    CarlifeLog::d("CarlifeJNI::CarlifeManager_native_setHuInfo manufacturer:%p model:%p release:%p",
                   manufacturer, model, release);
    const char *tmp = env->GetStringUTFChars(manufacturer, NULL);
    String8 mManufacturerStr(tmp != NULL ? tmp : "");
    env->ReleaseStringUTFChars(manufacturer, tmp);

    tmp = env->GetStringUTFChars(model, NULL);
    String8 mModelStr(tmp != NULL ? tmp : "");
    env->ReleaseStringUTFChars(model, tmp);

    tmp = env->GetStringUTFChars(release, NULL);
    String8 mReleaseStr(tmp != NULL ? tmp : "");
    env->ReleaseStringUTFChars(release, tmp);

    tmp = NULL;
    CarlifeVehicle::getInstance()->setHuInfo(mManufacturerStr, mModelStr, mReleaseStr);
}

static void CarlifeManager_native_notifyDisconnectErrorCode(JNIEnv *env, jobject thiz, int errorCode) {
    // CarlifeLog::d("CarlifeJNI::CarlifeManager_native_notifyDisconnectErrorCode, errorCode:%d", errorCode);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->notifyDisconnectErrorCode(errorCode);
    }
}

static status_t CarlifeManager_native_connect(JNIEnv *env, jobject thiz,
                                              jstring mIp, jstring cuid) {
    CarlifeLog::d("CarlifeJNI::native_connect, mIp:%p cuid:%p", mIp, cuid);

    sp<JNICarlifeListener> listener = new JNICarlifeListener(env, thiz);

    CarlifeVehicle::getInstance()->setListener(listener);
    VideoPlayer::getInstance()->setListener(listener);
    AudioPlayer::getInstance()->setListener(listener);
    AudioRecorder::getInstance()->setListener(listener);

    fields.mCarlifeService  = CarlifeService::getInstance();
    fields.mCarlifeVehicle  = CarlifeVehicle::getInstance();
    fields.mVideoPlayer     = VideoPlayer::getInstance();
    fields.mAudioPlayer     = AudioPlayer::getInstance();
    fields.mAudioRecorder   = AudioRecorder::getInstance();
    fields.mListener        = listener;

    const char *tmp = env->GetStringUTFChars(mIp, NULL);
    String8 mIpStr(tmp != NULL ? tmp : "");
    env->ReleaseStringUTFChars(mIp, tmp);

    tmp = env->GetStringUTFChars(cuid, NULL);
    String8 cuidStr(tmp != NULL ? tmp : "");
    env->ReleaseStringUTFChars(cuid, tmp);

    tmp = NULL;

    status_t ret = fields.mCarlifeService->connect(mIpStr, cuidStr);
    CarlifeLog::d("CarlifeJNI::connect end ret:%d", ret);
    return ret;
}

static void CarlifeManager_native_disconnect(JNIEnv *env, jobject thiz) {
    CarlifeLog::d("CarlifeJNI::disconnect start");

    sp<CarlifeService> clService = fields.mCarlifeService;
    if (clService != NULL) {
        clService->disconnect();
    }
    fields.mCarlifeService.clear();
    fields.mCarlifeService = NULL;

    fields.mCarlifeVehicle.clear();
    fields.mCarlifeVehicle = NULL;

    fields.mAudioRecorder.clear();
    fields.mAudioRecorder = NULL;

    fields.mAudioPlayer.clear();
    fields.mAudioPlayer = NULL;

    fields.mVideoPlayer.clear();
    fields.mVideoPlayer = NULL;

    fields.mListener.clear();
    fields.mListener = NULL;
    CarlifeLog::d("CarlifeJNI::disconnect end");
}

static void CarlifeManager_native_videoShow(JNIEnv *env, jobject thiz,
                                            jobject jsurface, int width, int height) {
    CarlifeLog::d("CarlifeJNI::CarlifeManager_native_videoShow");
    if (fields.mVideoPlayer == NULL) {
        CarlifeLog::w("CarlifeJNI::VideoPlayerProxy is NULL, we should do nothing");
        return;
    }
    if (jsurface) {
        sp<Surface> surface(android_view_Surface_getSurface(env, jsurface));
        CarlifeLog::d("CarlifeJNI::Video show JNI width %d, Height %d", width, height);
        if (fields.mVideoPlayer != NULL) {
            fields.mVideoPlayer->videoShow(width, height, surface);
        }
    }
}

static void CarlifeManager_native_videoHide(JNIEnv *env, jobject thiz) {
    if (fields.mVideoPlayer != NULL) {
        fields.mVideoPlayer->videoHide();
    }
}

static void CarlifeManager_native_onAudioFocusChange(JNIEnv *env, jobject thiz,
                                                     int type, int focusChange) {
    if (fields.mAudioPlayer != NULL) {
        CarlifeLog::d("CarlifeJNI::CarlifeManager_native_onAudioFocusChange type:%d, focusChange:%d",
              type, focusChange);
        fields.mAudioPlayer->onAudioFocusChange(type, focusChange);
    }
}

static void CarlifeManager_native_onBtCallStateChange(JNIEnv *env, jobject thiz, int state) {
    if (fields.mAudioPlayer != NULL) {
        CarlifeLog::d("CarlifeJNI::CarlifeManager_native_onBtCallStateChange state:%d", state);
        fields.mAudioPlayer->onBTCallStateChange(state);
    }
}

static void CarlifeManager_native_stopCarlifeNavi(JNIEnv *env, jobject thiz, int state) {
    if (fields.mCarlifeVehicle != NULL) {
        CarlifeLog::d("CarlifeJNI::CarlifeManager_native_stopCarlifeNavi state:%d", state);
        fields.mCarlifeVehicle->stopCarlifeNavi(state);
    }
}

static void CarlifeManager_native_sendTouchEvent(JNIEnv *env, jobject thiz,
                                                 int action, int x, int y) {
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendTouchEvent(action, x, y);
    }
}

static void CarlifeManager_native_sendKeyEvent(JNIEnv *env, jobject thiz, int keyCode) {
    CarlifeLog::d("CarlifeJNI::native_sendKeyEvent, keyCode:0x%08x", keyCode);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendKeyEvent(keyCode);
    }
}

static void CarlifeManager_native_sendVehicleGear(JNIEnv *env, jobject thiz, int gear) {
    // CarlifeLog::d("CarlifeJNI::native_sendVehicleGear, gear:%d", gear);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendVehicleGear(gear);
    }
}

static void CarlifeManager_native_cmdGoToForeground(JNIEnv *env, jobject thiz) {
    CarlifeLog::d("CarlifeJNI::native_cmdGoToForeground");
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->cmdGoToForeground();
    }
}

static void CarlifeManager_native_sendVehicleGPS(
    JNIEnv *env,
    jobject thiz,
    jobject locationInfo
) {
    jclass clazz = env->GetObjectClass(locationInfo);
    jfieldID antennaStateField = env->GetFieldID(clazz, "antennaState", "I");
    jfieldID latitudeField = env->GetFieldID(clazz, "latitude", "I");
    jfieldID longitudeField = env->GetFieldID(clazz, "longitude", "I");
    jfieldID altitudeField = env->GetFieldID(clazz, "altitude", "I");
    jfieldID speedField = env->GetFieldID(clazz, "speed", "I");
    jfieldID headingField = env->GetFieldID(clazz, "heading", "I");
    jfieldID pdopField = env->GetFieldID(clazz, "pdop", "I");
    jfieldID satsUsedField = env->GetFieldID(clazz, "satsUsed", "I");
    jfieldID statsVisibleField = env->GetFieldID(clazz, "statsVisible", "I");

    jint antennaState = env->GetIntField(locationInfo, antennaStateField);
    jint latitude = env->GetIntField(locationInfo, latitudeField);
    jint longitude = env->GetIntField(locationInfo, longitudeField);
    jint altitude = env->GetIntField(locationInfo, altitudeField);
    jint speed = env->GetIntField(locationInfo, speedField);
    jint heading = env->GetIntField(locationInfo, headingField);
    jint pdop = env->GetIntField(locationInfo, pdopField);
    jint satsUsed = env->GetIntField(locationInfo, satsUsedField);
    jint statsVisible = env->GetIntField(locationInfo, statsVisibleField);
    // CarlifeLog::d("CarlifeJNI::CarlifeManager_native_sendVehicleGPS\n" \
    //       "antennaState[%d]\n" \
    //       "latitude[%d]\n" \
    //       "longitude[%d]\n" \
    //       "altitude[%d]\n" \
    //       "speed[%d]\n" \
    //       "heading[%d]\n" \
    //       "pdop[%d]\n" \
    //       "satsUsed[%d]\n" \
    //       "statsVisible[%d]\n",
    //       antennaState,
    //       latitude,
    //       longitude,
    //       altitude,
    //       speed,
    //       heading,
    //       pdop,
    //       satsUsed,
    //       statsVisible);

    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendVehicleGPS(antennaState,
                                                latitude,
                                                longitude,
                                                altitude,
                                                speed,
                                                heading,
                                                pdop,
                                                satsUsed,
                                                statsVisible);
    } else {
        CarlifeLog::d("CarlifeJNI::fields.mCarlifeVehicle is NULL");
    }

    clazz = NULL;
    antennaStateField = NULL;
    latitudeField = NULL;
    longitudeField = NULL;
    altitudeField = NULL;
    speedField = NULL;
    headingField = NULL;
    pdopField = NULL;
    satsUsedField = NULL;
    statsVisibleField = NULL;
}

static void CarlifeManager_native_sendVehicleVelocity(JNIEnv *env, jobject thiz, int velocity) {
    // CarlifeLog::d("CarlifeJNI::CarlifeManager_native_sendVehicleVelocity, velocity:%d", velocity);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendVehicleVelocity(velocity);
    }
}

static void CarlifeManager_native_sendVehicleAcceleration(
    JNIEnv *env,
    jobject thiz,
    float accelerationX,
    float accelerationY,
    float accelerationZ) {

    // CarlifeLog::d("CarlifeJNI::CarlifeManager_native_sendVehicleAcceleration\n" \
    //       "accelerationX[%f]\n" \
    //       "accelerationY[%f]\n" \
    //       "accelerationZ[%f]\n",
    //       accelerationX,
    //       accelerationY,
    //       accelerationZ);

    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendVehicleAcceleration(
            accelerationX,
            accelerationY,
            accelerationZ);
    }
}

static void CarlifeManager_native_sendVehicleGyroscope(
    JNIEnv *env,
    jobject thiz,
    int gyroType,
    float gyroX,
    float gyroY,
    float gyroZ) {

    // CarlifeLog::d("CarlifeJNI::CarlifeManager_native_sendVehicleGyroscope\n" \
    //       "gyroType[%d]\n" \
    //       "gyroX[%f]\n" \
    //       "gyroY[%f]\n" \
    //       "gyroZ[%f]\n",
    //       gyroType,
    //       gyroX,
    //       gyroY,
    //       gyroZ);

    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendVehicleGyroscope(
            gyroType,
            gyroX,
            gyroY,
            gyroZ);
    }
}

static void CarlifeManager_native_sendModuleControl(JNIEnv *env, jobject thiz,
                                                    int moduleId, int statusID) {
    CarlifeLog::d("CarlifeJNI::native_sendModuleControl, moduleId:%d statusID:%d", moduleId, statusID);
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendModuleControl(moduleId, statusID);
    }
}

static void CarlifeManager_native_sendBtIdentifyRequest(JNIEnv *env, jobject thiz,
                                                        jstring address, jstring name) {
    if (fields.mCarlifeVehicle != NULL) {
        const char *jaddress = env->GetStringUTFChars(address, NULL);
        String8 mAddress(jaddress != NULL ? jaddress : "");
        env->ReleaseStringUTFChars(address, jaddress);
        jaddress = NULL;

        const char *jname = env->GetStringUTFChars(name, NULL);
        String8 mName(jname != NULL ? jname : "");
        env->ReleaseStringUTFChars(name, jname);
        jname = NULL;
        CarlifeLog::d("CarlifeJNI::sendBtIdentifyRequest, mAddress:%s, mName:%s", mAddress.string(), mName.string());
        fields.mCarlifeVehicle->sendBtIdentifyReq(mAddress, mName);
    }
}

static void CarlifeManager_native_sendHuBtPairInfo(JNIEnv *env, jobject thiz,
                                                   jstring Address, jstring Uuid,
                                                   jstring Name, int Status) {
}

static void CarlifeManager_native_sendBtHfpConnection(JNIEnv *env, jobject thiz,
                                                      int state, jstring Address,
                                                      jstring Name) {
    if (fields.mCarlifeVehicle != NULL) {
        const char *jaddress = env->GetStringUTFChars(Address, NULL);
        String8 mAddress(jaddress != NULL ? jaddress : "");
        env->ReleaseStringUTFChars(Address, jaddress);
        jaddress = NULL;

        const char *jname = env->GetStringUTFChars(Name, NULL);
        String8 mName(jname != NULL ? jname : "");
        env->ReleaseStringUTFChars(Name, jname);
        jname = NULL;
        fields.mCarlifeVehicle->sendBtHfpConnection(state, mAddress, mName);
    }
}

static void CarlifeManager_natvie_sendBtHfpResponse(JNIEnv *env, jobject thiz,
                                                    int status, int command, int dtmfCode) {
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendBtHfpResponse(status, command, dtmfCode);
    }
}

static void CarlifeManager_native_sendBtHfpIndication(JNIEnv *env, jobject thiz,
                                                      int state, jstring phoneNum,
                                                      jstring phoneName, jstring address) {
    CarlifeLog::d("CarlifeJNI::native_sendBtHfpIndication, state:%d, phoneNum:%p, phoneName:%p, address:%p",
          state, phoneNum, phoneName, address);
    if (fields.mCarlifeVehicle != NULL) {
        const char *jphoneNum = env->GetStringUTFChars(phoneNum, NULL);
        String8 mPhoneNum(jphoneNum != NULL ? jphoneNum : "");
        env->ReleaseStringUTFChars(phoneNum, jphoneNum);
        jphoneNum = NULL;

        const char *jphoneName = env->GetStringUTFChars(phoneName, NULL);
        String8 mPhoneName(jphoneName != NULL ? jphoneName : "");
        env->ReleaseStringUTFChars(phoneName, jphoneName);
        jphoneName = NULL;

        const char *jaddress = env->GetStringUTFChars(address, NULL);
        String8 mAddress(jaddress != NULL ? jaddress : "");
        env->ReleaseStringUTFChars(address, jaddress);
        jaddress = NULL;

        CarlifeLog::d("CarlifeJNI::sendBtHfpIndication, state:%d, mPhoneNum:%s, mPhoneName:%s, mAddress:%s",
              state, mPhoneNum.string(), mPhoneName.string(), mAddress.string());
        fields.mCarlifeVehicle->sendBtHfpIndication(state, mPhoneNum, mPhoneName, mAddress);
    }
}

static void CarlifeManager_native_sendBtHfpStatusRespone(JNIEnv *env, jobject thiz,
                                                         int status, int type) {
    if (fields.mCarlifeVehicle != NULL) {
        fields.mCarlifeVehicle->sendBtHfpStatusRespone(status, type);
    }
}

static void CarlifeManager_native_detectUsbDisconnect(JNIEnv *env, jobject thiz) {
    if (fields.mVideoPlayer != NULL) {
        fields.mVideoPlayer->detectUsbDisconnect();
    }
}

static int CarlifeManager_native_getCarLifeState(JNIEnv *env, jobject thiz) {
    CarlifeLog::d("CarlifeJNI::native_getCarLifeState");

    int ret = fields.mCarlifeVehicle->getCarLifeState();
    CarlifeLog::d("CarlifeJNI::native_getCarLifeState end ret:%d", ret);
    return ret;
}

// ---------------------------------------------------------------------

static JNINativeMethod gMethods[] = {
    {"native_init",      "()V",
     reinterpret_cast<void *>(CarlifeManager_native_init)},
    {"native_setup",     "()V",
     reinterpret_cast<void *>(CarlifeManager_native_setup)},
    {"native_finalize",  "()V",
     reinterpret_cast<void *>(CarlifeManger_native_finalize)},
    {"native_resetUsbDevice",      "(Ljava/lang/String;)V",
     reinterpret_cast<void *>(CarlifeManager_native_resetUsbDevice)},
    {"native_createChannelsSocket",     "()V",
     reinterpret_cast<void *>(CarlifeManager_native_createChannelsSocket)},
    {"native_destroyChannelsSocket",    "()V",
     reinterpret_cast<void *>(CarlifeManager_native_destroyChannelsSocket)},
    {"native_connect",      "(Ljava/lang/String;Ljava/lang/String;)I",
     reinterpret_cast<void *>(CarlifeManager_native_connect)},
    {"native_disconnect",   "()V",
     reinterpret_cast<void *>(CarlifeManager_native_disconnect)},
    {"native_videoShow",    "(Landroid/view/Surface;II)V",
     reinterpret_cast<void *>(CarlifeManager_native_videoShow)},
    {"native_videoHide",    "()V",
     reinterpret_cast<void *>(CarlifeManager_native_videoHide)},
    {"native_onAudioFocusChange",    "(II)V",
     reinterpret_cast<void *>(CarlifeManager_native_onAudioFocusChange)},
    {"native_onBtCallStateChange",    "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_onBtCallStateChange)},
    {"native_stopCarlifeNavi",        "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_stopCarlifeNavi)},
    {"native_sendTouchEvent", "(III)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendTouchEvent)},
    {"native_sendKeyEvent", "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendKeyEvent)},
    {"native_sendModuleControl", "(II)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendModuleControl)},
    {"native_sendBtIdentifyRequest", "(Ljava/lang/String;Ljava/lang/String;)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendBtIdentifyRequest)},
    {"native_sendHuBtPairInfo", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendHuBtPairInfo)},
    {"native_sendBtHfpConnection", "(ILjava/lang/String;Ljava/lang/String;)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendBtHfpConnection)},
    {"natvie_sendBtHfpResponse", "(III)V",
     reinterpret_cast<void *>(CarlifeManager_natvie_sendBtHfpResponse)},
    {"native_sendBtHfpIndication", "(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendBtHfpIndication)},
    {"native_sendBtHfpStatusRespone", "(II)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendBtHfpStatusRespone)},
    {"native_cmdGoToForeground", "()V",
     reinterpret_cast<void *>(CarlifeManager_native_cmdGoToForeground)},
    {"native_detectUsbDisconnect",    "()V",
     reinterpret_cast<void *>(CarlifeManager_native_detectUsbDisconnect)},
    {"native_getCarLifeState",    "()I",
     reinterpret_cast<void *>(CarlifeManager_native_getCarLifeState)},
    {"native_sendVehicleGear", "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendVehicleGear)},
    {"native_sendVehicleGps",
    "(Lcom/mitsubishielectric/ahu/appservice/smartprojection/carlife/connectivity/adapter/LocationInfo;)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendVehicleGPS)},
    {"native_sendVehicleVelocity", "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendVehicleVelocity)},
    {"native_sendVehicleAcceleration", "(FFF)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendVehicleAcceleration)},
    {"native_sendVehicleGyroscope", "(IFFF)V",
     reinterpret_cast<void *>(CarlifeManager_native_sendVehicleGyroscope)},
    {"native_launchMode",    "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_launch_mode)},
    {"native_setHuInfo",      "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
     reinterpret_cast<void *>(CarlifeManager_native_setHuInfo)},
    {"native_notifyDisconnectErrorCode", "(I)V",
     reinterpret_cast<void *>(CarlifeManager_native_notifyDisconnectErrorCode)},
};

// This function only registers the native methods
static int register_com_thundersoft_carlife_CarlifeManager(JNIEnv *env) {
    return AndroidRuntime::registerNativeMethods(env,
                kClassPathName, gMethods, NELEM(gMethods));
}

jint JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env = NULL;
    jint result = -1;

    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_4) != JNI_OK) {
        CarlifeLog::e("CarlifeJNI::ERROR: GetEnv failed\n");
        goto bail;
    }

    assert(env != NULL);

    if (register_com_thundersoft_carlife_CarlifeManager(env) < 0) {
        CarlifeLog::e("CarlifeJNI::ERROR: CarlifeManager native registration failed\n");
        goto bail;
    }

    /* success -- return valid version number */
    result = JNI_VERSION_1_4;

bail:
    return result;
}
