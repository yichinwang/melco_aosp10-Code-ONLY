/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WeaveHandler.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace {
constexpr uint16_t CHARACTER_FIELD = 104;
}

namespace com::mitsubishielectric::ahu::normalrvc {

using namespace android;

WeaveHandler::WeaveHandler(const EOptionCamType optionCamType,
                           const int32_t height,
                           const int32_t stride,
                           const int32_t displayWidth,
                           const int32_t displayHeight)
    : mOptionCamType(optionCamType)
    , mHeight(height)
    , mStride(stride)
    , mSize{}
    , mDisplayWidth(displayWidth)
    , mDisplayHeight(displayHeight)
    , mFirstFrame(true)
{
    if (mStride <= std::numeric_limits<uint32_t>::max() / mHeight) {
        mSize = (mStride * mHeight);
    }
    m60FPSBuffer = (std::make_unique<uint8_t[]>(mSize));
}

void WeaveHandler::applyVerticalMedianFiltering()
{
    uint16_t shift = (mOptionCamType == EOptionCamType::OC_TRAILER) ? CHARACTER_FIELD : 0;
    uint32_t i = 1 + mIsEvenField + shift;

    for (; i < mHeight - 1; i += 2) {
        for (uint32_t j = 1; j < mStride - 1; ++j) {
            if (m60FPSBuffer[j + i * mStride] >= m60FPSBuffer[j + (i - 1) * mStride]) {
                if (m60FPSBuffer[j + i * mStride] < m60FPSBuffer[j + (i + 1) * mStride])
                    continue;
                else if (m60FPSBuffer[j + (i - 1) * mStride] >= m60FPSBuffer[j + (i + 1) * mStride])
                    m60FPSBuffer[j + i * mStride] = m60FPSBuffer[j + (i - 1) * mStride];
                else
                    m60FPSBuffer[j + i * mStride] = m60FPSBuffer[j + (i + 1) * mStride];
            }
            else {
                if (m60FPSBuffer[j + i * mStride] >= m60FPSBuffer[j + (i + 1) * mStride])
                    continue;
                else if (m60FPSBuffer[j + (i - 1) * mStride] >= m60FPSBuffer[j + (i + 1) * mStride])
                    m60FPSBuffer[j + i * mStride] = m60FPSBuffer[j + (i + 1) * mStride];
                else
                    m60FPSBuffer[j + i * mStride] = m60FPSBuffer[j + (i - 1) * mStride];
            }
        }
    }
}

void WeaveHandler::firstFrameSequence(uint8_t* cameraBuffer)
{
    uint8_t* destination = m60FPSBuffer.get();
    const uint8_t* source = cameraBuffer;

    for (uint32_t i = 0; i < mHeight / 2; ++i) {
        // Copy the data for even position
        memcpy(destination, source, mStride);
        destination += mStride;

        // Copy the data for odd position
        memcpy(destination, source, mStride);
        destination += mStride;

        source += mStride;
    }
}

void WeaveHandler::processWeave(const native_handle_t* cameraBufferHandle,
                                qcarcam_field_t field_type)
{
    GraphicBufferMapper& mapper = GraphicBufferMapper::get();
    void* cameraBuffer = nullptr;
    mIsEvenField = field_type == QCARCAM_FIELD_EVEN;

    do {
        mapper.lock(cameraBufferHandle, GRALLOC_USAGE_SW_WRITE_OFTEN | GRALLOC_USAGE_SW_READ_OFTEN,
                    Rect(mDisplayWidth, mDisplayHeight), &cameraBuffer, nullptr, nullptr);
        if (!cameraBuffer) {
            MLOGW(LogFuncId::NRVC, LogId::WeaveHandler_processWeave_cameraBuffer_is_nullptr);
            break;
        }

        if (!mFirstFrame) {
            for (uint32_t i = 0; i < mHeight / 2; i++) {
                memcpy(m60FPSBuffer.get() + (2 * i + mIsEvenField) * mStride,
                       static_cast<uint8_t*>(cameraBuffer) + i * mStride, mStride);
            }
            applyVerticalMedianFiltering();
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::WeaveHandler_processWeave_process_first_frame);
            firstFrameSequence(static_cast<uint8_t*>(cameraBuffer));
            mFirstFrame = false;
        }

        memcpy(cameraBuffer, m60FPSBuffer.get(), mSize);
    } while (false);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
