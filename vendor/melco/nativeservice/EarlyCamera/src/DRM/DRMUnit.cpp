/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMUnit.h"

#include "DRMConstants.h"
#include "LogConstants.h"

#include <string.h>

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

DRMUnit::DRMUnit(std::unique_ptr<IInternalEventPusher> internalEventPusher)
    : mDRMDevice(EDRM_DEVICE, DRM_COLOR_FORMAT)
    , mClientVideoBuffers{std::make_shared<VideoBuffersHolder<IonBufferMemObject>>()}
    , mClientAllocator{mClientVideoBuffers}
    , mUnitMainState{0}
    , mInternalEventPusher{std::move(internalEventPusher)}
    , mScreenStatus{false}
{
}

DRMUnit::~DRMUnit()
{
    if (mUnitMainState.test(EDRMUnitInitDoneBit))
        deinit();
}

void DRMUnit::initDisplayThread()
{
    if (!mDisplayThread) {
        mDisplayThread = std::make_unique<DisplayThread<DisplayTasks, uint8_t>>();

        mDisplayThread->addCallback(DisplayTasks::EProcessFrame, *this);

        mDisplayThread->addCallback(DisplayTasks::EBlueScreen, *this);
    }
}

bool DRMUnit::init(const Resolution16_t& defaultDisplayResolution)
{
    EarlyLogI("DRMUnit::init()");

    bool result = false;

    if (!mUnitMainState.test(EDRMUnitInitDoneBit)) {
        do {
            if (!mC2DRenderer.initDriver()) {
                EarlyLogW("DRMUnit::init: Failed to init c2d driver");
                break;
            }

            if (!mDRMDevice.initDRM(defaultDisplayResolution)) {
                EarlyLogW("DRMUnit::init: Failed to init device");
                break;
            }

            if (!mC2DRenderer.initDisplayContext(mDRMDevice.getBuffers(),
                                                 mDRMDevice.getColorFormat())) {
                EarlyLogW("DRMUnit::init: Failed to init c2d display context");
                break;
            }

            initDisplayThread();

            mUnitMainState.set(EDRMUnitInitDoneBit);
            result = true;

            EarlyLogI("DRMUnit::init: DONE");
        } while (false);

        if (!result) {
            EarlyLogE("DRMUnit::init: FAILED");
            deinit();
        }
    }
    else {
        EarlyLogW("DRMUnit::init: Was already performed");
    }

    return result;
}

void DRMUnit::freeVideoBuffers()
{
    EarlyLogI("DRMUnit::freeVideoBuffers: Free buffers");
    mClientAllocator.freeBuffers();
    mUnitMainState.reset(EDRMUnitInitBuffersDoneBit);
}

void DRMUnit::deinitPreviewThread()
{
    EarlyLogI("DRMUnit::deinitPreviewThread: Reset Display thread");
    mDisplayThread.reset();
    EarlyLogI("DRMUnit::deinitPreviewThread: Reset Display thread - completed");
}

bool DRMUnit::deinit()
{
    mUnitMainState.reset(EDRMUnitInitDoneBit);

    EarlyLogI("DRMUnit::deinit: Free resources");
    deinitPreviewThread();

    EarlyLogI("DRMUnit::deinit: Deinit C2DRenderer");
    mC2DRenderer.deinit();

    EarlyLogI("DRMUnit::deinit: Free video buffers");
    freeVideoBuffers();

    EarlyLogI("DRMUnit::deinit: Free devices");
    mDRMDevice.freeDevice();

    EarlyLogI("DRMUnit::deinit: Reset mUnitMainState");
    mUnitMainState.reset();

    EarlyLogI("DRMUnit::deinit: completed");

    return true;
}

bool DRMUnit::initVideoBuffers(VideoBuffersInfo& videoBuffers,
                               uint8_t buffersNum,
                               const ClippingRect& clipping,
                               const ClippingRect& displayAdj,
                               const EResizeMode resizeMode)
{
    size_t allocSize = videoBuffers.getCalculatedSize();
    bool result = false;

    do {
        if (mUnitMainState.test(EDRMUnitInitBuffersDoneBit)) {
            EarlyLogW("DRMUnit::initVideoBuffers: buffers were already allocated");
            break;
        }

        if (allocSize == 0) {
            EarlyLogW("DRMUnit::initVideoBuffers: can't allocate buffers of zero size");
            break;
        }

        if (buffersNum > ION_MAX_ALLOWED_VIDEO_BUFFERS) {
            EarlyLogW("DRMUnit::initVideoBuffers: ION_MAX_ALLOWED_VIDEO_BUFFERS exceeded");
            break;
        }

        if (!mClientVideoBuffers) {
            EarlyLogW("DRMUnit::initVideoBuffers: no mClientVideoBuffers holder");
            break;
        }

        EarlyLogI("DRMUnit::initVideoBuffers: Init %u video buffers [%d,%d] with "
                  "color_format %u, %zu",
                  buffersNum, videoBuffers.getWidth(), videoBuffers.getHeight(),
                  videoBuffers.getColorFormat(), allocSize);

        if (mClientAllocator.allocateBuffers(
                videoBuffers.getColorFormaInfo(),
                Resolution16_t(videoBuffers.getWidth(), videoBuffers.getHeight()), buffersNum)) {
            std::vector<IonBufferMemObject> buffers = mClientVideoBuffers->getBuffers();

            // fill client data
            for (unsigned int i = 0; i < buffers.size(); i++) {
                videoBuffers.addBuffer(buffers[i].getIonMapFD());
            }

            mC2DRenderer.initCameraContext(mClientVideoBuffers->getBuffers(),
                                           videoBuffers.getColorFormat(), clipping, displayAdj,
                                           resizeMode);

            result = true;
            mUnitMainState.set(EDRMUnitInitBuffersDoneBit);
        }
        else {
            EarlyLogW("DRMUnit::initVideoBuffers: failed to allocate buffers");
        }
    } while (false);

    return result;
}

bool DRMUnit::displayVideoBuffer(const uint8_t idx)
{
    bool result = false;
    if (mUnitMainState.test(EDRMUnitPlaybackStartedBit)) {
        mUnitMainState.reset(EDRMUnitBlueScreenBit);

        if (mDisplayThread && (idx < mClientVideoBuffers->getSize())) {
            mDisplayThread->doTask(DisplayTasks::EProcessFrame, idx);
            result = true;
        }
        else {
            EarlyLogW("DRMUnit::displayVideoBuffer: Wrong video buffer index");
        }
    }
    else {
        EarlyLogW("DRMUnit::displayVideoBuffer: No playback started");
    }

    return result;
}

bool DRMUnit::showBlueScreen()
{
    EarlyLogI("DRMUnit::showBlueScreen()");
    bool result = false;

    do {
        if (!mUnitMainState.test(EDRMUnitPlaybackStartedBit)) {
            EarlyLogW("DRMUnit::showBlueScreen: No playback started");
            break;
        }

        // Start thread for playback
        if (!mDisplayThread) {
            EarlyLogW("DRMUnit::showBlueScreen: No display thread. Init was not done.");
            break;
        }

        // Set task to show blue screen
        mDisplayThread->doTask(DisplayTasks::EBlueScreen, 0);
        mUnitMainState.set(EDRMUnitBlueScreenBit);
        result = true;
    } while (false);
    return result;
}

bool DRMUnit::startPlayback()
{
    bool result = false;
    EarlyLogI("DRMUnit::startPlayback:");

    do {
        if (!mUnitMainState.test(EDRMUnitInitDoneBit)) {
            EarlyLogW("DRMUnit::startPlayback: Init was not done");
            break;
        }

        if (mUnitMainState.test(EDRMUnitPlaybackStartedBit)) {
            EarlyLogW("DRMUnit::startPlayback: Playback was already started");
            result = true;
            break;
        }

        if (!mDisplayThread) {
            EarlyLogW("DRMUnit::startPlayback: DisplayThread is not created");
            break;
        }

        // Start thread for playback
        mDisplayThread->start();
        mUnitMainState.set(EDRMUnitPlaybackStartedBit);
        result = true;
    } while (false);

    return result;
}

bool DRMUnit::stopPlayback()
{
    bool result = true;

    if (mUnitMainState.test(EDRMUnitPlaybackStartedBit)) {
        EarlyLogI("DRMUnit::stopPlayback:");
        if (mDisplayThread) {
            mUnitMainState.reset(EDRMUnitPlaybackStartedBit);
            mDisplayThread->stop();

            displayCleanScreen();
            mUnitMainState.reset(EDRMUnitBlueScreenBit);
        }
        else {
            result = false;
            EarlyLogW("DRMUnit::stopPlayback: No display thread. Init was not done.");
        }
    }
    else {
        EarlyLogW("DRMUnit::stopPlayback: No playback started");
    }

    return result;
}

void DRMUnit::displayCleanScreen()
{
    EarlyLogI("DRMUnit::displayCleanScreen");

    mDRMDevice.clearDisplay();

    notifyScreenStatus(false);
}

void DRMUnit::notifyScreenStatus(const bool status)
{
    if (mScreenStatus != status) {
        mScreenStatus = status;

        mInternalEventPusher->pushEvent(mScreenStatus ? EInternalEvent::ScreenOn
                                                      : EInternalEvent::ScreenOff);
    }
}

void DRMUnit::onCallback(const DisplayTasks task, uint8_t frameidx)
{
    switch (task) {
    case DisplayTasks::EProcessFrame:
        displayFrameTaskCallback(task, frameidx);
        break;
    case DisplayTasks::EBlueScreen:
        displayBlueScreenTaskCallback(task);
        break;
    default:
        EarlyLogW("DRMUnit::onCallback: failure. Unsupported task");
    };
}

void DRMUnit::displayFrameTaskCallback(__attribute__((unused)) const DisplayTasks task,
                                       uint8_t frameidx)
{
    do {
        auto to_buffer = mDRMDevice.getNextBuffer();

        if (!to_buffer.has_value()) {
            EarlyLogW("DRMUnit::displayFrameTaskCallback: display buffer index is wrong");
            break;
        }

        if (!mClientVideoBuffers) {
            EarlyLogW("DRMUnit::displayFrameTaskCallback: mClientVideoBuffers null");
            break;
        }

        auto buffers = mClientVideoBuffers->getBuffers();
        if (frameidx >= buffers.size()) {
            EarlyLogW("DRMUnit::displayFrameTaskCallback: frame index is wrong");
            break;
        }

        auto from_buffer = buffers[frameidx];

        mC2DRenderer.drawBuffer(from_buffer, to_buffer.value());

        mDRMDevice.displayFrame(to_buffer.value());

        notifyScreenStatus(true);

    } while (false);
}

void DRMUnit::displayBlueScreenTaskCallback(const DisplayTasks task)
{
    EarlyLogI("DRMUnit::displayBlueScreenTaskCallback: %u", static_cast<uint8_t>(task));

    mDRMDevice.fillWithColor(DRM_COLOR_ARGB_BLUE, true);

    notifyScreenStatus(true);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
