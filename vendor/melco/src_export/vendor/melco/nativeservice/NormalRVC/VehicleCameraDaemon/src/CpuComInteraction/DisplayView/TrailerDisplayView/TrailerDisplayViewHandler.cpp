/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerDisplayViewHandler.h"
#include "CpuComInteraction/DisplayView/Data/VcpuCmdDataConverter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& TrailerDisplayViewHandler::getCommand() const
{
    return TRAILER_DISPLAY_VIEW_NOTIFICATION;
}

const common::CpuCommand& TrailerDisplayViewHandler::getRequestCommand() const
{
    return TRAILER_DISPLAY_VIEW_REQUEST;
}

bool TrailerDisplayViewHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{false};

    MLOGD(LogFuncId::NRVC,
          LogId::TrailerDisplayViewHandler_process_trailer_display_view_notification);

    do {
        if (sizeof(TrailerDisplayViewData) != payload.size()) {
            MLOGW(LogFuncId::NRVC, LogId::TrailerDisplayViewHandler_process_Data_size_is_wrong,
                  static_cast<uint32_t>(payload.size()));

            break;
        }

        if (!VcpuCmdDataConverter<TrailerDisplayViewData>::convert(payload,
                                                                   mTrailerDisplayViewData)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::TrailerDisplayViewHandler_process_trailer_display_view_convertation_failed);
            break;
        }

        if (!mTrailerDisplayDataValidator.validateTrailerViewData(mTrailerDisplayViewData)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerDisplayViewHandler_process_trailer_display_view_validation_failed);
            break;
        }

        using TrailerDisplayNotification =
            Notifier<void (ITrailerDisplayNotificationListener::*)(const TrailerDisplayViewData&)>;
        using TrailerInfoNotification =
            Notifier<void (ITrailerInfoNotificationListener::*)(const ETrailerInfo)>;

        TrailerDisplayNotification::notifyListeners<
            &ITrailerDisplayNotificationListener::onTrailerDisplayNotification>(
            mTrailerDisplayViewData);

        TrailerInfoNotification::notifyListeners<
            &ITrailerInfoNotificationListener::onTrailerInfoNotification>(
            mTrailerDisplayViewData.TrailerInfo);

        result = true;

    } while (false);

    return result;
}

void TrailerDisplayViewHandler::addTrailerDisplayNotificationListener(
    ITrailerDisplayNotificationListener& handler)
{
    addListener<ITrailerDisplayNotificationListener>(handler);
}

void TrailerDisplayViewHandler::removeTrailerDisplayNotificationListener(
    ITrailerDisplayNotificationListener& handler)
{
    removeListener<ITrailerDisplayNotificationListener>(handler);
}

void TrailerDisplayViewHandler::addTrailerInfoNotificationListener(
    ITrailerInfoNotificationListener& handler)
{
    addListener<ITrailerInfoNotificationListener>(handler);
}

void TrailerDisplayViewHandler::removeTrailerInfoNotificationListener(
    ITrailerInfoNotificationListener& handler)
{
    removeListener<ITrailerInfoNotificationListener>(handler);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
