/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HideRVCScreenHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const std::array<uint8_t, DIAG_COMMAND_SIZE> HIDE_RVC_SCREEN_COMMAND{{0x2F, 0x51, 0x00, 0x00}};

const std::vector<uint8_t> INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_HIDE{0x6F, 0x51, 0x00, 0x00};

HideRVCScreenHandler::HideRVCScreenHandler(std::weak_ptr<ICameraActorDisable> cameraActor,
                                           ICameraTypeProvider& cameraTypeProvider)
    : mEventWaiter{ECameraEvent::ECameraStopped, ECameraEvent::ECameraStarted,
                   "HideRVCScreenHandlerWaiter"}
    , mCameraActor(cameraActor)
    , mCameraTypeProvider(cameraTypeProvider)
{
}

const std::array<uint8_t, DIAG_COMMAND_SIZE>& HideRVCScreenHandler::getCommand() const
{
    return HIDE_RVC_SCREEN_COMMAND;
}

std::vector<uint8_t> HideRVCScreenHandler::process(const std::vector<uint8_t>& payload)
{
    MLOGD(LogFuncId::NRVC, LogId::HideRVCScreenHandler_process_entering);

    std::vector<uint8_t> response = INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE;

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
                    MLOGW(LogFuncId::NRVC, LogId::HideRVCScreenHandler_process_diag_actor_is_null);
                }
                return result;
            })) {
            MLOGW(LogFuncId::NRVC, LogId::HideRVCScreenHandler_process_failed_to_stop_camera);
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::HideRVCScreenHandler_process_camera_stopped);

        response = INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_HIDE;

    } while (false);

    return response;
}

void HideRVCScreenHandler::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera())
        mEventWaiter.signal(event.getEvent());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
