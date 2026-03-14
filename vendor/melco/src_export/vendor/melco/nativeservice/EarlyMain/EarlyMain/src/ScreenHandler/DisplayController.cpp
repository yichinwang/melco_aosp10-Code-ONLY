/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayController.h"
#include "Consts.h"
#include <EarlyLog.h>
#include <LogConstants.h>
#include <chrono>
#include <fcntl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

enum {
    ERROR_VALUE = -1,
    SUCCESS_OPERATION = 0,
};

DisplayController::DisplayController(IDrmDevice& drmDevice,
                                     IConnectorInformationHandler& ConnectorInformationHandler,
                                     ICrtcInfoProvider& crtcHandler,
                                     IFrameBufferHandler& frameBufferHandler,
                                     IDrawManager& drawManager)
    : mDrmDevice{drmDevice}
    , mConnectorInformationHandler{ConnectorInformationHandler}
    , mCrtcInfoProvider{crtcHandler}
    , mFrameBufferHandler{frameBufferHandler}
    , mDrawManager{drawManager}
    , mIsResourcesReleased{false}
{
}

DisplayController::~DisplayController() { freeDrmResources(); };

int DisplayController::init()
{
    int ret = mDrmDevice.open(common::CARD_PATH.c_str(), O_RDWR | O_CLOEXEC, 0);
    if (ret < 0) {
        common::EarlyLogE(EARLYMAIN_TAG, "DisplayController::init() init failed for %s",
                          common::CARD_PATH.c_str());
        return ERROR_VALUE;
    }

    /*get DRM resources*/
    drmModeRes* res = mDrmDevice.drmModeGetResources();
    if (!res) {
        common::EarlyLogE(EARLYMAIN_TAG, "DisplayController::init() cannot retrieve DRM resources");
        return ERROR_VALUE;
    }

    /* find connected connectors */
    auto connectors = mConnectorInformationHandler.getConnectedConnectors(res);
    const auto numberOfConnectors = connectors.size();

    if (!numberOfConnectors) {
        common::EarlyLogE(EARLYMAIN_TAG, "DisplayController::init() can not find connectors");
        mDrmDevice.drmModeFreeResources(res);
        return ERROR_VALUE;
    }

    for (uint32_t iConnector = 0; iConnector < numberOfConnectors; ++iConnector) {
        /* create a device structure */
        mSavedDeviceSetupInfos.push_back(SavedDeviceInfo(connectors[iConnector]->connector_id));
        mSavedDeviceSetupInfos.back().savedCrtc =
            mCrtcInfoProvider.getConnectorRelatedCrtc(*connectors[iConnector]);
        /* call helper function to prepare this connector */
        ret = modesetSetupDev(connectors[iConnector]);
        if (ret) {
            if (ret != -ENOENT) {
                common::EarlyLogE(
                    EARLYMAIN_TAG,
                    "DisplayController::init() cannot setup device for connector %u:%u", iConnector,
                    res->connectors[iConnector]);
            }
            mSavedDeviceSetupInfos.pop_back();
            continue;
        }
    }

    /* free connector data and link device into global list */
    mConnectorInformationHandler.freeConnectors(connectors);
    /* free resources */
    mDrmDevice.drmModeFreeResources(res);

    /* perform actual modesetting on each found connector+CRTC */
    auto atLeastOneSuccessfulCrtcSetup = 0;
    for (auto& createdDevice : mSavedDeviceSetupInfos) {
        FrameBuffer* buf = &createdDevice.bufs[createdDevice.frontBuf];
        ret = mDrmDevice.drmModeSetCrtc(createdDevice.crtcId, buf->fb, 0, 0,
                                        &createdDevice.connectorId, 1, &createdDevice.mode);
        if (ret) {
            common::EarlyLogE(EARLYMAIN_TAG,
                              "DisplayController::init() cannot set CRTC for connector %u",
                              createdDevice.connectorId);
        }
        else {
            ++atLeastOneSuccessfulCrtcSetup;
        }
    }

    if (atLeastOneSuccessfulCrtcSetup) {
        return SUCCESS_OPERATION;
    }
    else {
        return ERROR_VALUE;
    }
}

void DisplayController::prepareFrame(const IAnimation& animation, uint32_t iFrame)
{
    std::lock_guard<std::mutex> lock{mMutex};
    const auto& header = animation.getHeader();
    if (iFrame < header.numOfFrames) {
        modesetDrawDev(&mSavedDeviceSetupInfos[0], animation, iFrame);
    }
}

void DisplayController::freeDrmResources()
{
    std::lock_guard<std::mutex> lock{mMutex};
    mIsResourcesReleased = true;
    for (auto& createdDevice : mSavedDeviceSetupInfos) {
        if (createdDevice.savedCrtc) {
            if (mDrmDevice.drmModeSetCrtc(
                    createdDevice.savedCrtc->crtc_id, createdDevice.savedCrtc->buffer_id,
                    createdDevice.savedCrtc->x, createdDevice.savedCrtc->y,
                    &createdDevice.connectorId, 1, &createdDevice.savedCrtc->mode)) {
                common::EarlyLogE(
                    EARLYMAIN_TAG,
                    "DisplayController::freeDrmResources() failed to set crtc on exit.");
            }
            mDrmDevice.drmModeFreeCrtc(createdDevice.savedCrtc);
        }
        else {
            mDrmDevice.drmModeSetCrtc(createdDevice.crtcId, 0, 0, 0, nullptr, 0, nullptr);
        }
        /* destroy framebuffers */
        constexpr auto FIRST_BUFFER_INDX = 0;
        constexpr auto SECOND_BUFFER_INDX = 1;
        auto buf1 = &createdDevice.bufs[FIRST_BUFFER_INDX];
        auto buf2 = &createdDevice.bufs[SECOND_BUFFER_INDX];
        mFrameBufferHandler.modesetDestroyFB(buf1);
        mFrameBufferHandler.modesetDestroyFB(buf2);
        buf1->map = nullptr;
        buf2->map = nullptr;
    }

    mSavedDeviceSetupInfos.clear();

    mDrmDevice.close();
}

int DisplayController::modesetSetupDev(drmModeConnector* conn)
{
    /* copy the mode information into our device structure and into both
     * buffers */
    auto& device = mSavedDeviceSetupInfos.back();
    constexpr auto FIRST_MODE_INDEX = 0;
    memcpy(&device.mode, &conn->modes[FIRST_MODE_INDEX], sizeof(device.mode));
    constexpr auto FIRST_BUFFER_INDX = 0;
    constexpr auto SECOND_BUFFER_INDX = 1;
    device.bufs[FIRST_BUFFER_INDX].width = conn->modes[FIRST_MODE_INDEX].hdisplay;
    device.bufs[FIRST_BUFFER_INDX].height = conn->modes[FIRST_MODE_INDEX].vdisplay;
    device.bufs[SECOND_BUFFER_INDX].width = conn->modes[FIRST_MODE_INDEX].hdisplay;
    device.bufs[SECOND_BUFFER_INDX].height = conn->modes[FIRST_MODE_INDEX].vdisplay;
    mDrawManager.setScreenSize(device.bufs[FIRST_BUFFER_INDX].width,
                               device.bufs[FIRST_BUFFER_INDX].height);
    common::EarlyLogI(EARLYMAIN_TAG, "mode for connector %u is %ux%u", conn->connector_id,
                      device.bufs[FIRST_BUFFER_INDX].width, device.bufs[FIRST_BUFFER_INDX].height);

    /* find a crtc for this connector */
    const auto& crtcIds = getSavedCrtcIDs();
    device.crtcId = mCrtcInfoProvider.getCrtc(*conn, crtcIds);
    common::EarlyLogI(EARLYMAIN_TAG, "DisplayController::modesetSetupDev() connector%d crtc = %d",
                      conn->connector_id, device.crtcId);

    /* create framebuffer #1 for this CRTC */
    int ret = mFrameBufferHandler.modesetCreateFB(&device.bufs[FIRST_BUFFER_INDX]);
    if (ret) {
        common::EarlyLogE(EARLYMAIN_TAG, "cannot create framebuffer for connector %u",
                          conn->connector_id);
        return ret;
    }

    /* create framebuffer #2 for this CRTC */
    ret = mFrameBufferHandler.modesetCreateFB(&device.bufs[SECOND_BUFFER_INDX]);
    if (ret) {
        common::EarlyLogE(EARLYMAIN_TAG, "cannot create framebuffer for connector %u",
                          conn->connector_id);
        mFrameBufferHandler.modesetDestroyFB(&device.bufs[FIRST_BUFFER_INDX]);
        return ret;
    }

    return SUCCESS_OPERATION;
}

void DisplayController::modesetDrawDev(SavedDeviceInfo* device,
                                       const IAnimation& animation,
                                       uint32_t iFrame)
{
    if (!mIsResourcesReleased) {
        const auto backBufferIndx = device->frontBuf ^ 1;
        FrameBuffer* bufferPtr = &device->bufs[backBufferIndx];
        uint8_t* mapPtr = bufferPtr->map;

        const auto& frameHeader = animation.getHeader();
        const auto& frames = animation.getFrames();
        mDrawManager.fillBufferWithFrame(mapPtr, frameHeader, *frames[iFrame].get());
    }
    else {
        common::EarlyLogE(
            EARLYMAIN_TAG,
            "DisplayController::cannot setup draw device: resources are already released.");
    }
}

std::vector<uint32_t> DisplayController::getSavedCrtcIDs()
{
    std::vector<uint32_t> crtcIds;
    for (const auto& device : mSavedDeviceSetupInfos) {
        crtcIds.push_back(device.crtcId);
    }
    return crtcIds;
}  // LCOV_EXCL_LINE

void DisplayController::showBackBuffer()
{
    std::lock_guard<std::mutex> lock{mMutex};
    if (!mIsResourcesReleased) {
        constexpr auto FIRST_DEVICE = 0;
        auto& device = mSavedDeviceSetupInfos[FIRST_DEVICE];
        const auto backBufferIndx = device.frontBuf ^ 1U;
        FrameBuffer* bufferPtr = &device.bufs[backBufferIndx];
        constexpr auto ZERO_AXIS_POSITION = 0;
        constexpr auto NUMBER_OF_CONNECTORS_ID = 1;
        const int ret = mDrmDevice.drmModeSetCrtc(device.crtcId, bufferPtr->fb, ZERO_AXIS_POSITION,
                                                  ZERO_AXIS_POSITION, &device.connectorId,
                                                  NUMBER_OF_CONNECTORS_ID, &device.mode);
        if (ret) {
            if (ret == -EINVAL) {
                common::EarlyLogE(EARLYMAIN_TAG, "crtcId or fbId is invalid");
            }
            else {
                common::EarlyLogE(EARLYMAIN_TAG, "cannot flip CRTC for connector %u",
                                  device.connectorId);
            }
            return;
        }

        device.frontBuf ^= 1U;
    }
    else {
        common::EarlyLogE(
            EARLYMAIN_TAG,
            "DisplayController::cannot show back buffer: resources are already released.");
    }
}  // LCOV_EXCL_LINE

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
