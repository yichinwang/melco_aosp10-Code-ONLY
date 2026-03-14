/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalGetCheckingResultHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::array;
using std::lock_guard;
using std::mutex;
using std::unique_lock;
using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const unsigned TIMEOUT = 5;  // seconds

const array<uint8_t, DIAG_COMMAND_SIZE> SIGNAL_GET_CHECKING_COMMAND{{0x31, 0x03, 0x03, 0x12}};

const vector<uint8_t> CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_RESULTS{0x71, 0x03, 0x03, 0x12,
                                                                        0x01, 0x02, 0x02};
const vector<uint8_t> CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS{0x71, 0x03, 0x03, 0x12,
                                                                        0x00, 0x02, 0x02};
}  // namespace

SignalGetCheckingResultHandler::SignalGetCheckingResultHandler(
    std::weak_ptr<ICameraVideoInputChecker> videoInputChecker,
    ICameraTypeProvider& cameraTypeProvider)
    : mVideoInputChecker(videoInputChecker)
    , mCameraTypeProvider(cameraTypeProvider)
    , mVideoPreviewStarted(false)
{
}

void SignalGetCheckingResultHandler::onCameraEvent(InternalCameraEvent status)
{
    MLOGD(LogFuncId::NRVC, LogId::SignalGetCheckingResultHandler_onCameraEvent_entering,
          static_cast<int32_t>(status.getEvent()), static_cast<int32_t>(status.getCamera()));

    if (status.isMainCamera()) {
        if (status.getEvent() == ECameraEvent::ECameraImageShown) {
            mVideoPreviewStarted = true;
        }
        else if (status.getEvent() == ECameraEvent::ECameraImageHidden) {
            mVideoPreviewStarted = false;
        }

        if (ENotifier::ENotify == mNotify && ECameraEvent::ECameraImageShown == status.getEvent()) {
            lock_guard<mutex> lck(mMutex);
            mNotify = ENotifier::ENotified;
            mCondVar.notify_one();
        }
    }
}

const array<uint8_t, DIAG_COMMAND_SIZE>& SignalGetCheckingResultHandler::getCommand() const
{
    return SIGNAL_GET_CHECKING_COMMAND;
}

vector<uint8_t> SignalGetCheckingResultHandler::process(const vector<uint8_t>& payload)
{
    MLOGD(LogFuncId::NRVC, LogId::SignalGetCheckingResultHandler_process_entering);

    vector<uint8_t> response = CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_RESULTS;

    if (CamType::CT_NOCAM == mCameraTypeProvider.getCameraType()) {
        response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS;
    }
    else {
        auto inputChecker = mVideoInputChecker.lock();
        if (inputChecker && VideoInputStatus::AVAILABLE ==
                                inputChecker->getCameraVideoInputStatus(ECameraTarget::MainCam)) {
            unique_lock<mutex> lck(mMutex);
            mNotify = ENotifier::ENotify;

            if (!mVideoPreviewStarted) {
                if (mCondVar.wait_for(lck, std::chrono::seconds(TIMEOUT),
                                      [this] { return ENotifier::ENotified == mNotify; })) {
                    MLOGD(LogFuncId::NRVC,
                          LogId::SignalGetCheckingResultHandler_process_camera_started);
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::SignalGetCheckingResultHandler_process_timeout_camera_started);

                    response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS;
                }
            }

            mNotify = ENotifier::EDoNotNotify;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::SignalGetCheckingResultHandler_process_video_signal_not_available);

            response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS;
        }
    }

    return response;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
