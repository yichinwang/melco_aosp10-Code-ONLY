/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeMessageBuilder.h"

#include "ChangeRequestMsg.h"
#include "ISequenceNumberGenerator.h"
#include "ISignalChangeDataProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ChangeMessageBuilder::ChangeMessageBuilder(ISignalChangeDataProvider& signalChangeDataProvider,
                                           ISequenceNumberGenerator& sequenceGenerator)
    : mSignalChangeDataProvider{signalChangeDataProvider}
    , mSequenceGenerator{sequenceGenerator}
{
}

auto ChangeMessageBuilder::build() -> std::unique_ptr<ChangeRequestMsg>
{
    std::unique_ptr<ChangeRequestMsg> msg;
    SequenceNumber sequenceNumber;

    sequenceNumber = mSequenceGenerator.allocateNumber();
    if (sequenceNumber.isValid()) {
        auto changeRequests = mSignalChangeDataProvider.getChangeMessageData();
        if (!changeRequests.empty()) {
            msg = std::make_unique<ChangeRequestMsg>(sequenceNumber, changeRequests);
        }
        else {
            mSequenceGenerator.releaseNumber(sequenceNumber);
        }
    }
    else {
        MLOGW(LogFuncId::VID, ChangeMessageBuilder_build_Cant_get_a_valid_sequenceNumber);
    }

    return msg;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
