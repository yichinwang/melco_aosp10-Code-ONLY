/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalStopCheckingHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const std::array<uint8_t, DIAG_COMMAND_SIZE> SIGNAL_STOP_CHECKING_COMMAND{{0x31, 0x02, 0x03, 0x12}};
const std::vector<uint8_t> CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_STOP{0x71, 0x02, 0x03, 0x12};

SignalStopCheckingHandler::SignalStopCheckingHandler(std::weak_ptr<ICameraActorDisable> cameraActor,
                                                     ICameraTypeProvider& cameraTypeProvider)
    : mEventWaiter{ECameraEvent::ECameraStopped, ECameraEvent::ECameraStarted,
                   "SignalStopCheckingHandlerWaiter"}
    , mCameraActor(cameraActor)
    , mCameraTypeProvider(cameraTypeProvider)
{
}

const std::array<uint8_t, DIAG_COMMAND_SIZE>& SignalStopCheckingHandler::getCommand() const
{
    return SIGNAL_STOP_CHECKING_COMMAND;
}

std::vector<uint8_t> SignalStopCheckingHandler::process(const std::vector<uint8_t>& payload)
{
    MLOGD(LogFuncId::NRVC, LogId::SignalStopCheckingHandler_process_entering);

    std::vector<uint8_t> response = CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE;

    do {
        if (CamType::CT_NOCAM == mCameraTypeProvider.getCameraType()) {
            break;
        }
        if (!mEventWaiter.execute([& actor = mCameraActor] {
                bool result{false};
                if (auto diagActor = actor.lock()) {
                    result = diagActor->disable();
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::SignalStopCheckingHandler_process_diag_actor_is_null);
                }
                return result;
            })) {
            MLOGW(LogFuncId::NRVC, LogId::SignalStopCheckingHandler_process_failed_to_stop_camera);
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::SignalStopCheckingHandler_process_camera_stopped);

        response = CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_STOP;

    } while (false);

    return response;
}

void SignalStopCheckingHandler::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera()) {
        mEventWaiter.signal(event.getEvent());
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
