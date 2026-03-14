/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "CanChangeProcessor.h"

#include "ICanSignalConfigProvider.h"
#include <ChangeRequestData.h>
#include <IChangeRequestStorage.h>
#include <IChangeSignalBuilder.h>

#include <cmath>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CanChangeProcessor::CanChangeProcessor(IChangeSignalBuilder& changeSignalBuilder,
                                       IChangeRequestStorage& changeRequestStorage,
                                       ICanSignalConfigProvider& canSignalConfigProvider)
    : mIChangeSignalBuilder(changeSignalBuilder)
    , mIChangeRequestStorage(changeRequestStorage)
    , mICanSignalConfigProvider(canSignalConfigProvider)
    , mMapCanSignalConfig(mICanSignalConfigProvider.getCanSignalConfig())
{
}

common::SetResponseStatus CanChangeProcessor::process(int clientId,
                                                      const common::SetRequest& setRequest)
{
    using common::SetResponseStatus;

    SetResponseStatus returnStatus = SetResponseStatus::OK;

    const auto searchConfig = mMapCanSignalConfig.find(setRequest.mKey);

    if (searchConfig == mMapCanSignalConfig.end()) {
        returnStatus = SetResponseStatus::KEY_NOT_FOUND;
    }
    else {
        auto dataSize = static_cast<unsigned long>(searchConfig->second.mSize);  // size in bits

        if (ceil(double(dataSize) / 8.0) != setRequest.mValue.size()) {
            returnStatus = SetResponseStatus::INVALID_DATA_SIZE;
        }
        else {
            auto signalId = static_cast<uint16_t>(searchConfig->second.mSignalId);
            auto signalData = mIChangeSignalBuilder.build(setRequest.mValue, signalId);

            ChangeRequestData changeRequestData{.mClientId = clientId,
                                                .mData = signalData,
                                                .mRequestId = setRequest.mRequestId,
                                                .mSignalId = signalId};

            mIChangeRequestStorage.add(changeRequestData);
        }
    }
    return returnStatus;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
