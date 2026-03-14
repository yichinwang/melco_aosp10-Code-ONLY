/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DosMeasurementDecorator.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using SetResponseStatus = common::SetResponseStatus;
using SetRequest = common::SetRequest;

namespace {
const int maxFrequency = 300;
}

DosMeasurementDecorator::DosMeasurementDecorator(ICanChangeProcessor& processor)
    : mProcessor{processor}
{
}

SetResponseStatus DosMeasurementDecorator::process(int clientId, const SetRequest& request)
{
    std::lock_guard<std::mutex> lock(mMutex);
    SetResponseStatus ret_val = SetResponseStatus::HIGH_FREQ_ERROR;

    auto value = mCounter[clientId];
    // Check that max counter is not reached
    if (!value.isBlocked && (++value.counter > maxFrequency)) {
        value.isBlocked = true;
        MLOGW(LogFuncId::VID, LogId::DosMeasurementDecorator_process_maxCounterReached, clientId,
              request.mKey.c_str());
    }

    mCounter[clientId] = value;

    if (!value.isBlocked) {
        ret_val = mProcessor.process(clientId, request);
    }

    return ret_val;
}

void DosMeasurementDecorator::notify()
{
    std::lock_guard<std::mutex> lock(mMutex);

    for (auto& item : mCounter) {
        if (!item.second.isBlocked) {
            item.second.counter = 0;
        }
    }
}

void DosMeasurementDecorator::onAppRestart()
{
    std::lock_guard<std::mutex> lock(mMutex);

    MLOGI(LogFuncId::VID, LogId::DosMeasurementDecorator_onAppRestart);

    clearCounter();
}

void DosMeasurementDecorator::onAppResume()
{
    std::lock_guard<std::mutex> lock(mMutex);

    MLOGI(LogFuncId::VID, LogId::DosMeasurementDecorator_onAppResume);

    clearCounter();
}

void DosMeasurementDecorator::onAppStartColdboot()
{
    MLOGW(LogFuncId::VID,
          LogId::DosMeasurementDecorator_onAppStartColdboot_method_is_not_implemented);
}

void DosMeasurementDecorator::onAppStartNa()
{
    MLOGW(LogFuncId::VID, LogId::DosMeasurementDecorator_onAppStartNa_method_is_not_implemented);
}

void DosMeasurementDecorator::onAppStop()
{
    MLOGW(LogFuncId::VID, LogId::DosMeasurementDecorator_onAppStop_method_is_not_implemented);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
