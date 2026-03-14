/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayViewHandler.h"
#include "CpuComInteraction/DisplayView/Data/VcpuCmdDataConverter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
constexpr uint8_t CAMERA_DISPLAY_VIEW_NOTIFICATION_MIN_SIZE{2};
}  // namespace

const common::CpuCommand& CameraDisplayViewHandler::getCommand() const
{
    return CAMERA_DISPLAY_VIEW_NOTIFICATION;
}

const common::CpuCommand& CameraDisplayViewHandler::getRequestCommand() const
{
    return CAMERA_DISPLAY_VIEW_REQUEST;
}

bool CameraDisplayViewHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{false};
    std::vector<uint8_t> payloadWithPadding(payload);

    MLOGD(LogFuncId::NRVC,
          LogId::CameraDisplayViewHandler_process_camera_display_view_notification);

    do {
        if (payloadWithPadding.size() < CAMERA_DISPLAY_VIEW_NOTIFICATION_MIN_SIZE) {
            MLOGW(LogFuncId::NRVC, LogId::CameraDisplayViewHandler_process_Data_size_is_wrong,
                  static_cast<uint32_t>(payloadWithPadding.size()));

            break;
        }
        else if (payloadWithPadding.size() > sizeof(CameraDisplayViewData)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraDisplayViewHandler_process_Data_size_is_wrong,
                  static_cast<uint32_t>(payloadWithPadding.size()));

            break;
        }
        else {
            payloadWithPadding.resize(sizeof(CameraDisplayViewData));
        }

        if (!VcpuCmdDataConverter<CameraDisplayViewData>::convert(payloadWithPadding,
                                                                  mCameraDisplayViewData)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraDisplayViewHandler_process_camera_display_view_convertation_failed);
            break;
        }

        if (!mCameraDisplayDataValidator.validateDisplayViewData(mCameraDisplayViewData)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraDisplayViewHandler_process_camera_display_view_validation_failed);
            break;
        }

        notifyListeners<&ICameraDisplayNotificationListener::onCameraDisplayNotification>(
            mCameraDisplayViewData);

        result = true;

    } while (false);

    return result;
}

const CameraDisplayViewData& CameraDisplayViewHandler::getCameraDisplayViewData() const
{
    return mCameraDisplayViewData;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
