/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VideoBufferHolder.h"
#include "DRM/DRMConstants.h"
#include "Log/LogConstants.h"
#include <qcarcam_types.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

VideoBufferHolder::VideoBufferHolder(std::weak_ptr<IDRMUnit> displayUnit,
                                     std::weak_ptr<IQCarCamUnit> cameraUnit,
                                     std::weak_ptr<IConfigProvider> configProvider)

    : mDRMDisplay{displayUnit}
    , mCameraUnit{cameraUnit}
    , mConfigProvider{configProvider}
{
}

bool VideoBufferHolder::initializeVideoBuffers()
{
    int result = false;

    do {
        auto configProvider = mConfigProvider.lock();

        if (!configProvider) {
            EarlyLogE("VideoBufferHolder::initializeVideoBuffers: config provider is nullptr");
            break;
        }

        auto clipping = configProvider->getClipping();
        auto displayAdj = configProvider->getDisplayAdj();
        auto resizeMode = configProvider->getResizeMode();
        Resolution16_t cameraResolution;
        qcarcam_color_fmt_t colorFormat = QCARCAM_FMT_MAX;

        auto cameraUnit = mCameraUnit.lock();

        if (!cameraUnit) {
            EarlyLogE("VideoBufferHolder::initializeVideoBuffers: qcarcam unit is nullptr");
            break;
        }

        auto drmDisplay = mDRMDisplay.lock();

        if (!drmDisplay) {
            EarlyLogE("VideoBufferHolder::initializeVideoBuffers: drm unit is nullptr");
            break;
        }

        if (cameraUnit->getInitBuffersInfo(cameraResolution, colorFormat)) {
            EarlyLogI("VideoBufferHolder::initializeVideoBuffers: Init video buffers width = %d, "
                      "height = %d, "
                      "color = %d",
                      cameraResolution.width, cameraResolution.height, colorFormat);

            mVideoBuffersInfo = std::make_unique<VideoBuffersInfo>(cameraResolution, colorFormat);
            if (drmDisplay->initVideoBuffers(*mVideoBuffersInfo, QCARCAM_FRAME_BUFFERS_NUM,
                                             clipping, displayAdj, resizeMode)) {
                result = provideVideoBuffers();
            }
        }

    } while (false);

    return result;
}

bool VideoBufferHolder::provideVideoBuffers()
{
    bool result{false};
    EarlyLogI("VideoBufferHolder::provideVideoBuffers: provide buffers");
    if (auto cameraUnit = mCameraUnit.lock()) {
        if (mVideoBuffersInfo) {
            result = cameraUnit->setBuffersInfo(*mVideoBuffersInfo);
        }
        else {
            EarlyLogE("VideoBufferHolder::provideVideoBuffers: buffers isn't initialized");
        }
    }

    return result;
}

void VideoBufferHolder::clearVideoBuffers()
{
    EarlyLogI("VideoBufferHolder::clearVideoBuffers: Reset video buffers");
    mVideoBuffersInfo.reset();
    EarlyLogI("VideoBufferHolder::clearVideoBuffers: Reset video buffers - complete");
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
