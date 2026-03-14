#include "BroadcastRadioAudio.h"
#include <com/mitsubishielectric/RadioAudio/RadioAudioDaemon/1.0/types.h>

namespace com {
namespace mitsubishielectric {
namespace RadioAudio {
namespace RadioAudioDaemon {
namespace V1_0 {

using namespace com::mitsubishielectric::ahu::nativeservice::broadcastRadioAudio;

BroadcastRadioAudio::BroadcastRadioAudio()
{
    mRadioAudioBridge = new RadioAudioBridge();
    mFMStreamBridge = new FMStreamBridge();
    mpRadioCyclicLog = new RadioCyclicLog();
}

BroadcastRadioAudio::~BroadcastRadioAudio()
{
    delete mRadioAudioBridge;
    mRadioAudioBridge = nullptr;
    delete mFMStreamBridge;
    mFMStreamBridge = nullptr;
    delete mpRadioCyclicLog;
    mpRadioCyclicLog = nullptr;
}

// Methods from IBroadcastRadioAudio follow.
Return<e_MeResult> BroadcastRadioAudio::initialize(int32_t frameNum, int32_t frameSize) {
    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->audioBridgeInitialize(frameNum, frameSize);
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::deInitialize() {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->audioBridgeDeInitialize();
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::open(e_AudioFormat format, int32_t samplingRate, int32_t channelCount) {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->openAudioBridgeOutputModule(format, samplingRate, channelCount);
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::close() {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->closeAudioBridgeOutputModule();
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::start() {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->startAudioBridgeOutput();
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::stop() {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->stopAudioBridgeOutput();
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::flush() {

    e_MeResult eResult = e_MeResult::E_ME_OK;

    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->flushAudioBridgeOutput();
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

    return eResult;
}

Return<e_MeResult> BroadcastRadioAudio::changeReadWriteSize(int32_t frameSize) {
	e_MeResult result = e_MeResult::E_ME_OK;
    if (nullptr != mRadioAudioBridge) {
        mRadioAudioBridge->changeReadWriteSize(frameSize);
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

	return result;
}

Return<void> BroadcastRadioAudio::getAudioFrontHandle(getAudioFrontHandle_cb _hidl_cb) {

   e_MeResult eResult = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mRadioAudioBridge) {
        fd = mRadioAudioBridge->getAudioBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_FRONT);
        if (fd < 0) {
            eResult = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(eResult, handle);

    return Void();
}

Return<void> BroadcastRadioAudio::getAudioRearHandle(getAudioRearHandle_cb _hidl_cb) {

   e_MeResult eResult = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mRadioAudioBridge) {
        fd = mRadioAudioBridge->getAudioBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_REAR);
        if (fd < 0) {
            eResult = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(eResult, handle);

    return Void();
}

Return<void> BroadcastRadioAudio::getAudioDataHandle(getAudioDataHandle_cb _hidl_cb) {

   e_MeResult eResult = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mRadioAudioBridge) {
        fd = mRadioAudioBridge->getAudioBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_DATA);
        if (fd < 0) {
            eResult = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(eResult, handle);

    return Void();
}

Return<e_MeResult> BroadcastRadioAudio::initializeFMStream(int32_t frameNum, int32_t frameSize) {
    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->Initialize(frameNum, frameSize);
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::deInitializeFMStream() {

    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->DeInitialize();
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::openFMStream(e_AudioFormat format, int32_t samplingRate, int32_t channelCount) {

    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        int initRet = mFMStreamBridge->openStreamInputModule(format, samplingRate, channelCount);
        if (0 > initRet) {
        	result = e_MeResult::E_ME_INVALID_STATE;
        }
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::closeFMStream() {

    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->closeStreamInputModule();
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::startFMStream() {

    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->startStreamInput();
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::stopFMStream() {

    e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->stopStreamInput();
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

    return result;
}

Return<e_MeResult> BroadcastRadioAudio::changeReadWriteSizeFMStream(int32_t frameSize) {
	e_MeResult result = e_MeResult::E_ME_OK;

    if (nullptr != mFMStreamBridge) {
        mFMStreamBridge->changeReadWriteSize(frameSize);
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

	return result;
}

Return<void> BroadcastRadioAudio::getFMStreamFrontHandle(getAudioFrontHandle_cb _hidl_cb) {

   e_MeResult result = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mFMStreamBridge) {
        fd = mFMStreamBridge->getFMStreamBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_FRONT);
        if (fd < 0) {
            result = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(result, handle);

    return Void();
}

Return<void> BroadcastRadioAudio::getFMStreamRearHandle(getAudioRearHandle_cb _hidl_cb) {

   e_MeResult eResult = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mFMStreamBridge) {
        fd = mFMStreamBridge->getFMStreamBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_REAR);
        if (fd < 0) {
            eResult = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        eResult = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(eResult, handle);

    return Void();
}

Return<void> BroadcastRadioAudio::getFMStreamDataHandle(getAudioDataHandle_cb _hidl_cb) {

   e_MeResult result = e_MeResult::E_ME_OK;
   int fd = -1;

   native_handle_t* nh = native_handle_create(1, 0);

    if (nullptr != mFMStreamBridge) {
        fd = mFMStreamBridge->getFMStreamBridgeHandle(RadioAudioBridge::C_SHAREDMEMORY_TYPE_DATA);
        if (fd < 0) {
            result = e_MeResult::E_ME_INTERNAL_ERROR;
        }
    } else {
        result = e_MeResult::E_ME_INVALID_STATE;
    }

	nh->data[0] = fd;
	hidl_handle handle = hidl_handle(nh);
	
	_hidl_cb(result, handle);

    return Void();
}

// Methods from ::android::hidl::base::V1_0::IBase follow.

//IBroadcastRadioAudio* HIDL_FETCH_IBroadcastRadioAudio(const char* /* name */) {
//    return new BroadcastRadioAudio();
//}

}  // namespace V1_0
}  // namespace RadioAudioDaemon
}  // namespace RadioAudio
}  // namespace mitsubishielectric
}  // namespace com
