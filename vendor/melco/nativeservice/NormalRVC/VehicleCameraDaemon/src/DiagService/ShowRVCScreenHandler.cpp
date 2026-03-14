/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowRVCScreenHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const unsigned CAMERA_COMMAND_INDEX = 0;
const uint8_t CAMERA_COMMAND_ON = 0x01;
}  // namespace

const std::array<uint8_t, DIAG_COMMAND_SIZE> SHOW_RVC_SCREEN_COMMAND{{0x2F, 0x51, 0x00, 0x03}};

const std::vector<uint8_t> INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW{0x6F, 0x51, 0x00, 0x03,
                                                                       0x01};

ShowRVCScreenHandler::ShowRVCScreenHandler(std::weak_ptr<ICameraActorEnable> cameraActor,
                                           ICameraTypeProvider& cameraTypeProvider)
    : mEventWaiter{ECameraEvent::ECameraStarted, ECameraEvent::ECameraStopped,
                   "ShowRVCScreenHandlerWaiter"}

    , mCameraActor(cameraActor)
    , mCameraTypeProvider(cameraTypeProvider)
{
}

const std::array<uint8_t, DIAG_COMMAND_SIZE>& ShowRVCScreenHandler::getCommand() const
{
    return SHOW_RVC_SCREEN_COMMAND;
}

std::vector<uint8_t> ShowRVCScreenHandler::process(const std::vector<uint8_t>& payload)
{
    MLOGD(LogFuncId::NRVC, LogId::ShowRVCScreenHandler_process_entering);

    std::vector<uint8_t> response = INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE;

    do {
        if (CamType::CT_NOCAM == mCameraTypeProvider.getCameraType()) {
            break;
        }

        if (payload.empty()) {
            MLOGW(LogFuncId::NRVC, LogId::ShowRVCScreenHandler_process_payload_is_empty);
            break;
        }

        if (CAMERA_COMMAND_ON != payload[CAMERA_COMMAND_INDEX]) {
            break;
        }
        if (!mEventWaiter.execute([& actor = mCameraActor] {
                bool result{false};
                if (auto diagActor = actor.lock()) {
                    result = diagActor->enable();
                }
                else {
                    MLOGW(LogFuncId::NRVC, LogId::ShowRVCScreenHandler_process_diag_actor_is_null);
                }
                return result;
            })) {
            MLOGW(LogFuncId::NRVC, LogId::ShowRVCScreenHandler_process_failed_to_start_camera);
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::ShowRVCScreenHandler_process_camera_started);

        response = INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW;

    } while (false);

    return response;
}

void ShowRVCScreenHandler::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera())
        mEventWaiter.signal(event.getEvent());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
