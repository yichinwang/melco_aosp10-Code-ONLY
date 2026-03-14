/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedHandlerHolder.h"

#include "VehicleSpeedHandler.h"
#include "VehicleSpeedHandlerGen3.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleSpeedHandlerHolder::VehicleSpeedHandlerHolder(
    ICmdStorage<common::CpuCommand, ICpuComHandler>& cmdStorage,
    CarlineType carline)
    : mSpeedNotifier{nullptr}
    , mListenersStack{}
{
    mSpeedNotifier = initSpeedHandler(cmdStorage, carline);
}

std::unique_ptr<ListenersContainer<IVcpuSpeedEventListener>>
VehicleSpeedHandlerHolder::initSpeedHandler(
    ICmdStorage<common::CpuCommand, ICpuComHandler>& cmdStorage,
    CarlineType carline)
{
    std::unique_ptr<ListenersContainer<IVcpuSpeedEventListener>> result{nullptr};

    switch (carline) {
    case CarlineType::CL_WL:
    case CarlineType::CL_DT25: {
        auto speedHolder = std::make_unique<VehicleSpeedHandler>();
        if (speedHolder) {
            std::list<std::reference_wrapper<ICpuComHandler>> cmdStorageListeners{*speedHolder};
            mListenersStack.registerVCpuListeners(cmdStorage, cmdStorageListeners);
            result = std::move(speedHolder);
        }
        break;
    }
    case CarlineType::CL_DS:
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DT:
    case CarlineType::CL_RU: {
        auto speedHolder = std::make_unique<VehicleSpeedHandlerGen3>();
        if (speedHolder) {
            std::list<std::reference_wrapper<ICpuComHandler>> cmdStorageListeners{*speedHolder};
            mListenersStack.registerVCpuListeners(cmdStorage, cmdStorageListeners);
            result = std::move(speedHolder);
        }
        break;
    }
    case CarlineType::CL_UNDEFINED:
    default:
        break;
    }

    return result;
}

void VehicleSpeedHandlerHolder::registerListener(IVcpuSpeedEventListener& speed)
{
    if (mSpeedNotifier) {
        mListenersStack.registerListener(*mSpeedNotifier, speed);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
