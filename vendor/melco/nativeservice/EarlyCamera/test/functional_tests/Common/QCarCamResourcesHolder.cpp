/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamResourcesHolder.h"

#include <algorithm>
#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

qcarcam_input_desc_t QCarCamResourcesHolder::camTypeToDesc(ECamType camType)
{
    qcarcam_input_desc_t desc{QCARCAM_INPUT_MAX};
    switch (camType) {
    case ECamType::ARVC:
        desc = QCARCAM_INPUT_TYPE_ANALOG_MEDIA;
        break;
    case ECamType::SVC:
    case ECamType::FFC:
    case ECamType::DRVC:
        desc = QCARCAM_INPUT_TYPE_EXT_REAR;
        break;
    default:
        break;
    }

    return desc;
}

QCarCamResourcesHolder::QCarCamResourcesHolder()
    : mHandle{reinterpret_cast<qcarcam_hndl_t>(sizeof(qcarcam_hndl_t))}
    , mInputNum{1}
    , mCallBack{nullptr}
{
    // ------------------------------------------------
    qcarcam_input_t analogInput;
    analogInput.color_fmt[0] = QCARCAM_FMT_UYVY_8;
    strcpy(analogInput.name, "analog camera");
    analogInput.desc = QCARCAM_INPUT_TYPE_ANALOG_MEDIA;
    analogInput.res[0] = {1024, 767, 30.};
    analogInput.num_res = 0;
    mInputs.push_back(analogInput);
    // ------------------------------------------------

    qcarcam_input_t digitalInput;
    digitalInput.color_fmt[0] = QCARCAM_FMT_UYVY_8;
    strcpy(digitalInput.name, "digital camera");
    digitalInput.desc = QCARCAM_INPUT_TYPE_EXT_REAR;
    digitalInput.res[0] = {1024, 767, 30.};
    digitalInput.num_res = 0;
    mInputs.push_back(digitalInput);
    // ------------------------------------------------

    mMaskEvents.uint_value =
        QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR;
    mFrameInfo.idx = 1;
}

void QCarCamResourcesHolder::calculateVideoBufferInfo()
{
    auto it = std::find_if(mInputs.begin(), mInputs.end(),
                           [this](auto input) { return mDescriptor == input.desc; });

    Resolution16_t resolution{static_cast<uint16_t>(it->res[0].width),
                              static_cast<uint16_t>(it->res[0].height)};
    qcarcam_color_fmt_t colorFormat{it->color_fmt[0]};

    mBuffers = std::make_unique<VideoBuffersInfo>(resolution, colorFormat);
}

QCarCamResourcesHolder& QCarCamResourcesHolder::getInstance()
{
    static QCarCamResourcesHolder instance;
    return instance;
}

qcarcam_hndl_t QCarCamResourcesHolder::getHandle() { return mHandle; }

size_t QCarCamResourcesHolder::getCameraBuffersSize() { return mBuffers->getCalculatedSize(); }

qcarcam_input_t* QCarCamResourcesHolder::getInput()
{
    auto it = std::find_if(mInputs.begin(), mInputs.end(),
                           [this](auto input) { return mDescriptor == input.desc; });

    return it != mInputs.end() ? &(*it) : nullptr;
}

qcarcam_input_desc_t QCarCamResourcesHolder::getDescriptor() { return mDescriptor; }

uint32_t QCarCamResourcesHolder::getInputNum() { return mInputNum; }

qcarcam_param_value_t* QCarCamResourcesHolder::getCallBack() { return &mCallBack; }

qcarcam_event_payload_t QCarCamResourcesHolder::getPayload() { return mPayload; }

qcarcam_frame_info_t QCarCamResourcesHolder::getFrameInfo() { return mFrameInfo; }

qcarcam_param_value_t QCarCamResourcesHolder::getEventMaskValue() { return mMaskEvents; }

void QCarCamResourcesHolder::setCameraType(ECamType cameraType)
{
    mDescriptor = camTypeToDesc(cameraType);
    calculateVideoBufferInfo();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
