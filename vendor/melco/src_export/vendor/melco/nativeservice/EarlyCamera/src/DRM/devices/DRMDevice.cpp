/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMDevice.h"

#include "Log/LogConstants.h"

#include <errno.h>
#include <fcntl.h>
#include <string.h>
#include <unistd.h>

#include "DRM/DRMConstants.h"
#include "DRM/helpers/EPlaneAlpha.h"

#include "DRM/helpers/DRMWrappers/DRMModePlaneWrapper.h"
#include "DRM/helpers/DRMWrappers/DRMModePropertyWrapper.h"
#include "DRM/helpers/DRMWrappers/DRMObjectPropertiesWrapper.h"
#include "DRM/helpers/DRMWrappers/DRMPlaneResourcesWrapper.h"

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const uint64_t PROPERTY_ENABLED{1};
const uint64_t PROPERTY_DISABLED{0};

const int EMPTY_CURSOR{0};
}  // namespace

DRMDevice::DRMDevice(const char* _path, uint32_t drmColorFormatDefault)
    : mDevicePath(_path)
    , mResolution{}
    , mDrmColorFormatDefault{drmColorFormatDefault}
    , mResources{nullptr}
    , mAtomicRec{nullptr}
    , mDisplayVideoBuffers{std::make_shared<VideoBuffersHolder<IonBufferDRMObject>>()}
    , mDisplayAllocator{mDisplayVideoBuffers}
    , mDisplayIdx{0}
{
}

DRMDevice::~DRMDevice() { DRMDevice::freeDevice(); }

bool DRMDevice::initDRM(const Resolution16_t& defaultDisplayResolution)
{
    EarlyLogI("DRMDevice::initDRM: Init DRMDevice with default resolution %u:%u\n",
              defaultDisplayResolution.width, defaultDisplayResolution.height);
    mResolution = defaultDisplayResolution;

    return openDevice() && initClientCap() && initDisplaySetup() && allocateBuffers() &&
           setupConnector();
}

bool DRMDevice::freeDevice()
{
    EarlyLogI("DRMDevice::freeDevice: UnInit DRMDevice");

    freeConnector();
    mDisplayAllocator.freeBuffers();

    if (mAtomicRec) {
        drmModeAtomicFree(mAtomicRec);
        mAtomicRec = nullptr;
    }

    mResources.reset();
    mConnectorConfig.reset();
    mPlaneConfig.reset();
    LinuxDeviceBase::Close();

    return true;
}

bool DRMDevice::allocateBuffers()
{
    bool result = false;
    do {
        if (getDescriptor() < 0) {
            EarlyLogW("DRMDevice::AllocateBuffers: Failed. Device is not opened");
            break;
        }

        if (mDrmColorFormatDefault.getCalculatedSize(mResolution) > 0) {
            mDisplayAllocator.setDeviceData(getDescriptor());

            if (!mDisplayAllocator.allocateBuffers(mDrmColorFormatDefault, mResolution,
                                                   DRM_FRAME_BUFFERS_NUM)) {
                EarlyLogW("DRMDevice::AllocateBuffers: Failed to allocate buffers");
                break;
            }

            result = true;
        }
        else {
            EarlyLogW("DRMDevice::AllocateBuffers: Failed to calculate buffer size");
            break;
        }

    } while (false);
    return result;
}

std::vector<IonBufferDRMObject> DRMDevice::getBuffers()
{
    std::vector<IonBufferDRMObject> result;

    if (mDisplayVideoBuffers)
        result = mDisplayVideoBuffers->getBuffers();

    return result;
}

std::optional<IonBufferDRMObject> DRMDevice::getNextBuffer()
{
    auto drmBuffers = getBuffers();
    if (mDisplayIdx == drmBuffers.size()) {
        mDisplayIdx = 0;
    }
    return {drmBuffers[mDisplayIdx++]};
}

bool DRMDevice::setupConnector()
{
    int ret = 0;
    uint32_t blob_id = 0;
    bool result = false;

    do {
        // init atomic commit
        mAtomicRec = drmModeAtomicAlloc();
        if (!mAtomicRec) {
            EarlyLogW("DRMDevice::SetupConnector: drmModeAtomicAlloc failed");
            break;
        }

        if (!mConnectorConfig) {
            EarlyLogW("DRMDevice::SetupConnector: Connector config was not initialized");
            break;
        }

        if (!mConnectorConfig->mCrtc) {
            EarlyLogW("DRMDevice::SetupConnector: Crtc config was not initialized");
            break;
        }

        if (!mConnectorConfig->mMode) {
            EarlyLogW("DRMDevice::SetupConnector: Connector mode was not initialized");
            break;
        }
        // set mode
        if (drmModeCreatePropertyBlob(getDescriptor(),
                                      static_cast<const void*>(mConnectorConfig->mMode.get()),
                                      sizeof(drmModeModeInfo), &blob_id)) {
            EarlyLogW("DRMDevice::SetupConnector: Failed to create mode blob");
            break;
        }

        mConnectorConfig->mCrtc->setPropertyValueAndUpdate(mAtomicRec, "MODE_ID", blob_id);
        mConnectorConfig->mCrtc->setPropertyValueAndUpdate(mAtomicRec, "ACTIVE", PROPERTY_ENABLED);

        mConnectorConfig->setPropertyValueAndUpdate(mAtomicRec, "CRTC_ID",
                                                    mConnectorConfig->mCrtc->getID());

        // init commit
        ret = drmModeAtomicCommit(getDescriptor(), mAtomicRec, DRM_MODE_ATOMIC_ALLOW_MODESET,
                                  nullptr);
        if (ret) {
            EarlyLogW("DRMDevice::SetupConnector: DRMDevice::SetupConnector: init commit "
                      "failed[%d]: %s",
                      ret, strerror(errno));
            break;
        }

        // clear previous commit
        drmModeAtomicSetCursor(mAtomicRec, EMPTY_CURSOR);
        EarlyLogI("DRMDevice::SetupConnector DONE");
        result = true;
    } while (false);

    return result;
}

bool DRMDevice::freeConnector()
{
    int ret = 0;
    bool result = false;
    do {
        if (!mAtomicRec) {
            break;
        }
        EarlyLogI("DRMDevice::freeConnector");

        if (mPlaneConfig) {
            mPlaneConfig->setPropertyValueAndUpdate(mAtomicRec, "FB_ID", 0);
            mPlaneConfig->setPropertyValueAndUpdate(mAtomicRec, "CRTC_ID", 0);
        }
        else {
            EarlyLogW("DRMDevice::freeConnector: Plane is not available");
        }

        if (!mConnectorConfig) {
            EarlyLogW("DRMDevice::freeConnector: Connector config was not initialized \n");
            break;
        }

        if (!mConnectorConfig->mCrtc) {
            EarlyLogW("DRMDevice::SetupConnector: Crtc config was not initialized \n");
            break;
        }

        mConnectorConfig->mCrtc->setPropertyValueAndUpdate(mAtomicRec, "MODE_ID", 0);
        mConnectorConfig->mCrtc->setPropertyValueAndUpdate(mAtomicRec, "ACTIVE", PROPERTY_DISABLED);

        mConnectorConfig->setPropertyValueAndUpdate(mAtomicRec, "CRTC_ID", 0);

        // init commit
        ret = drmModeAtomicCommit(getDescriptor(), mAtomicRec, DRM_MODE_ATOMIC_ALLOW_MODESET,
                                  nullptr);
        if (ret) {
            EarlyLogW("DRMDevice::freeConnector: DRMDevice::SetupConnector: init commit "
                      "failed[%d]: %s\n",
                      ret, strerror(errno));
            break;
        }
        // clear previous commit
        drmModeAtomicSetCursor(mAtomicRec, EMPTY_CURSOR);
        EarlyLogI("DRMDevice::freeConnector DONE\n");
        result = true;
    } while (false);
    return result;
}

bool DRMDevice::clearDisplay()
{
    int ret = 0;
    bool result = true;

    do {
        fillWithColor(DRM_COLOR_ARGB_NONE, false);

        if (!mPlaneConfig) {
            EarlyLogI("DRMDevice::clearDisplay: Plane config was not defined");
            break;
        }

        if (mAtomicRec == nullptr) {
            EarlyLogI("DRMDevice::clearDisplay: mAtomicRec was not set");
            break;
        }

        EarlyLogI("DRMDevice::clearDisplay:");

        mPlaneConfig->setPropertyValue("alpha", static_cast<uint64_t>(EPlaneAlpha::Unvisible));
        mPlaneConfig->updateDRMProperties(mAtomicRec);

        mPlaneConfig->mShouldDoInitSetup = true;

        ret = drmModeAtomicCommit(getDescriptor(), mAtomicRec,
                                  DRM_MODE_ATOMIC_ALLOW_MODESET | DRM_MODE_ATOMIC_NONBLOCK, 0);
        if (ret) {
            EarlyLogW("DRMDevice::clearDisplay: commit failed[%d]: %s\n", ret, strerror(errno));
            updatePossibleCrtcs();
            result = false;
        }
    } while (false);

    // clear previous commit
    drmModeAtomicSetCursor(mAtomicRec, EMPTY_CURSOR);

    return result;
}

void DRMDevice::fillWithColor(const uint32_t colorARGB, bool sendToDisplay)
{
    auto drmBuffers = getBuffers();
    for (auto& buffer : drmBuffers) {
        buffer.fillWithColor(colorARGB);
        if (sendToDisplay)
            displayFrame(buffer);
    }
}

bool DRMDevice::displayFrame(const IonBufferMemObject& buffer)
{
    int ret = 0;
    bool result = true;

    updateFrameBuffer(buffer.getIndex());

    ret = drmModeAtomicCommit(getDescriptor(), mAtomicRec,
                              DRM_MODE_ATOMIC_ALLOW_MODESET | DRM_MODE_ATOMIC_NONBLOCK, 0);
    if (ret) {
        EarlyLogW("DRMDevice::DisplayFrame: commit failed[%d]: %s\n", ret, strerror(errno));
        updatePossibleCrtcs();
        result = false;
    }

    // clear previous commit
    drmModeAtomicSetCursor(mAtomicRec, EMPTY_CURSOR);

    return result;
}

bool DRMDevice::openDevice()
{
    bool result = false;
    uint64_t has_dumb;
    do {
        if (!LinuxDeviceBase::Open(mDevicePath, O_RDWR | O_CLOEXEC)) {
            EarlyLogW("DRMDevice::openDevice: Cannot open '%s': %m\n", mDevicePath);
            break;
        }

        if (drmGetCap(getDescriptor(), DRM_CAP_DUMB_BUFFER, &has_dumb) < 0 || !has_dumb) {
            EarlyLogW("DRMDevice::openDevice: Drm device '%s' does not support dumb buffers\n",
                      mDevicePath);
            break;
        }

        result = true;
    } while (false);

    return result;
}

bool DRMDevice::initClientCap()
{
    int ret = -1;

    ret = drmSetClientCap(getDescriptor(), DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1);
    if (ret) {
        EarlyLogW("DRMDevice::initClientCap: failed to set client cap\n");
    }

    ret = drmSetClientCap(getDescriptor(), DRM_CLIENT_CAP_ATOMIC, 1);
    if (ret) {
        EarlyLogW("DRMDevice::initClientCap: Failed to set atomic cap %d", ret);
    }

    return true;
}

bool DRMDevice::initDisplaySetup()
{
    return getResources() && getConnector() && getCrtc() && getPlanes();
}

bool DRMDevice::getResources()
{
    bool ret = false;
    do {
        mResources = std::make_unique<DRMModeResourcesWrapper>(getDescriptor());
        if (!mResources->isValid()) {
            EarlyLogW("DRMDevice::getResources: Cannot retrieve DRM resources\n");
            break;
        }

        ret = true;
    } while (false);

    return ret;
}

bool DRMDevice::getConnector()
{
    bool ret = false;

    do {
        if (mResources == nullptr) {
            EarlyLogE("DRMDevice::getConnector: Resources are empty\n");
            break;
        }

        mConnectorConfig = mResources->getValidConnector();

        if (!mConnectorConfig) {
            EarlyLogE("DRMDevice::getConnector: Failed to retrieve connector\n");
            break;
        }

        // ---- store connector data ----
        if (mConnectorConfig->mMode && mConnectorConfig->mMode->hdisplay &&
            mConnectorConfig->mMode->vdisplay) {
            mResolution.width = mConnectorConfig->mMode->hdisplay;
            mResolution.height = mConnectorConfig->mMode->vdisplay;

            EarlyLogI("DRMDevice::getConnector: Init display resolution [%u:%u]\n",
                      mResolution.width, mResolution.height);
        }  // else use defaut resolution passed in constructor

        ret = true;

    } while (false);

    return ret;
}

bool DRMDevice::getCrtc()
{
    bool ret = false;
    do {
        if (!mConnectorConfig) {
            EarlyLogW("DRMDevice::getCrtc: Connector config was not initialized\n");
            break;
        }

        if (!mResources) {
            EarlyLogW("DRMDevice::getCrtc: Resources were not initialized\n");
            break;
        }

        mConnectorConfig->mCrtc = mResources->getValidCRTC(mConnectorConfig->getID());
        if (mConnectorConfig->mCrtc)
            ret = true;

    } while (false);

    return ret;
}

bool DRMDevice::getPlanes()
{
    bool ret = false;
    mPlaneConfig.reset();

    do {
        DRMPlaneResourcesWrapper planeRes = DRMPlaneResourcesWrapper(getDescriptor());
        if (!planeRes.isValid()) {
            EarlyLogW("DRMDevice::getPlanes: drmModeGetPlaneResources failed to return plane "
                      "resources");
            break;
        }

        mPlaneConfig = planeRes.getValidPlaneConfig();
        if (!mPlaneConfig) {
            EarlyLogW("DRMDevice::getPlanes: failed to get valid DRM plane");
            break;
        }

        // Selecting CrtcId
        for (uint32_t k = 0; k < mResources->countCRTCs(); k++) {
            if (mPlaneConfig->mPossibleCrtcs & (1 << k) && mResources->hasCRTCs()) {
                mPlaneConfig->mSelectedPossibeCrtcId = mResources->getCRTCIdAt(k);
                break;
            }
        }

        mPlaneConfig->setPropertyValue("zpos", 0);
        mPlaneConfig->setPropertyValue("CRTC_ID", mPlaneConfig->mSelectedPossibeCrtcId);
        mPlaneConfig->setPropertyValue("CRTC_X", mPlaneConfig->mX);
        mPlaneConfig->setPropertyValue("CRTC_Y", mPlaneConfig->mY);
        mPlaneConfig->setPropertyValue("CRTC_W", mResolution.width);
        mPlaneConfig->setPropertyValue("CRTC_H", mResolution.height);
        mPlaneConfig->setPropertyValue("SRC_X", 0);
        mPlaneConfig->setPropertyValue("SRC_Y", 0);
        mPlaneConfig->setPropertyValue("SRC_W", static_cast<uint64_t>(mResolution.width << 16));
        mPlaneConfig->setPropertyValue("SRC_H", static_cast<uint64_t>(mResolution.height << 16));

        ret = true;

    } while (false);

    return ret;
}

bool DRMDevice::updateFrameBuffer(const uint8_t FBIdx)
{
    bool result = false;
    do {
        std::vector<IonBufferDRMObject> buffers = mDisplayVideoBuffers->getBuffers();
        if (FBIdx >= static_cast<uint32_t>(buffers.size())) {
            EarlyLogW("DRMDevice::updateFrameBuffer: invalid frame index %d for buffers num %u",
                      FBIdx, static_cast<uint32_t>(buffers.size()));
            break;
        }

        if (!mPlaneConfig) {
            EarlyLogW("DRMDevice::updateFrameBuffer: mPlaneConfig was not defined");
            break;
        }

        if (mAtomicRec == nullptr) {
            EarlyLogI("DRMDevice::updateFrameBuffer: mAtomicRec was not set");
            break;
        }

        // first run
        if (mPlaneConfig->mShouldDoInitSetup) {
            EarlyLogI("DRMDevice::updateFrameBuffer: DoInitSetup");

            mPlaneConfig->setPropertyValue("alpha", static_cast<uint64_t>(EPlaneAlpha::Visible));
            mPlaneConfig->updateDRMProperties(mAtomicRec);

            mPlaneConfig->mShouldDoInitSetup = false;
        }

        mPlaneConfig->setPropertyValueAndUpdate(mAtomicRec, "FB_ID",
                                                buffers[FBIdx].getFrameBufferId());

        result = true;
    } while (false);

    return result;
}

bool DRMDevice::updatePossibleCrtcs()
{
    // update possible_crtcs on errors
    if (mPlaneConfig) {
        DRMModePlaneWrapper plane = DRMModePlaneWrapper(getDescriptor(), mPlaneConfig->getID());

        if (plane.isValid() && (mPlaneConfig->mPossibleCrtcs != plane.getPossibleCrtcs())) {
            EarlyLogW("DRMDevice::updatePossibleCrtcs: plane%d possible_crtcs 0x%x => 0x%x\n",
                      mPlaneConfig->getID(), mPlaneConfig->mPossibleCrtcs,
                      plane.getPossibleCrtcs());
            mPlaneConfig->mPossibleCrtcs = plane.getPossibleCrtcs();
            mPlaneConfig->mShouldDoInitSetup = true;
        }
    }

    return true;
}

Resolution16_t DRMDevice::getResolution() const { return mResolution; }

uint32_t DRMDevice::getColorFormat() const { return mDrmColorFormatDefault.getColorFormat(); }

}  // namespace com::mitsubishielectric::ahu::earlycamera
