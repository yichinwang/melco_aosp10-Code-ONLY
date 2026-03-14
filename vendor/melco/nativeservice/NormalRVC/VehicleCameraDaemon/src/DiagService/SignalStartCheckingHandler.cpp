/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalStartCheckingHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const unsigned REAR_CAMERA_INDEX = 0;
const uint8_t REAR_CAMERA_VIDEO_TEST = 0x04;
}  // namespace

const std::array<uint8_t, DIAG_COMMAND_SIZE> SIGNAL_START_CHECKING_COMMAND{
    {0x31, 0x01, 0x03, 0x12}};
const std::vector<uint8_t> CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_START{0x71, 0x01, 0x03, 0x12};
const std::vector<uint8_t> CAMERA_SIGNAL_DETECTION_OUT_OF_RANGE_NEGATIVE_RESPONSE{0x7F, 0x31, 0x31};

SignalStartCheckingHandler::SignalStartCheckingHandler(
    std::weak_ptr<ICameraActorEnable> cameraActor,
    ICameraTypeProvider& cameraTypeProvider)
    : mEventWaiter{ECameraEvent::ECameraStarted, ECameraEvent::ECameraStopped,
                   "SignalStartCheckingHandlerWaiter"}
    , mCameraActor(cameraActor)
    , mCameraTypeProvider(cameraTypeProvider)
{
}

const std::array<uint8_t, DIAG_COMMAND_SIZE>& SignalStartCheckingHandler::getCommand() const
{
    return SIGNAL_START_CHECKING_COMMAND;
}

std::vector<uint8_t> SignalStartCheckingHandler::process(const std::vector<uint8_t>& payload)
{
    MLOGD(LogFuncId::NRVC, LogId::SignalStartCheckingHandler_process_entering);

    std::vector<uint8_t> response = CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_START;

    if (CamType::CT_NOCAM == mCameraTypeProvider.getCameraType()) {
        response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE;
    }
    else if (payload.empty()) {
        MLOGW(LogFuncId::NRVC, LogId::SignalStartCheckingHandler_process_payload_is_empty);

        response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE;
    }
    else if (payload[REAR_CAMERA_INDEX] == REAR_CAMERA_VIDEO_TEST) {
        if (mEventWaiter.execute([& actor = mCameraActor] {
                bool result{false};
                if (auto diagActor = actor.lock()) {
                    result = diagActor->enable();
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::SignalStartCheckingHandler_process_diag_actor_is_null);
                }
                return result;
            })) {
            MLOGD(LogFuncId::NRVC, LogId::SignalStartCheckingHandler_process_camera_started);
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::SignalStartCheckingHandler_process_failed_to_start_camera);
            response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::SignalStartCheckingHandler_process_wrong_type_of_camera);

        response = CAMERA_SIGNAL_DETECTION_OUT_OF_RANGE_NEGATIVE_RESPONSE;
    }

    return response;
}

void SignalStartCheckingHandler::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera())
        mEventWaiter.signal(event.getEvent());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
