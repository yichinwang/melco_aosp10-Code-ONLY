/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdint>
#include <vector>

#include "IVidDataConvertor.h"
#include "InitialNotificationSender.h"

#include <CyclicNotification.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InitialNotificationSender::InitialNotificationSender(
    const IDataBrowse& dataBrowse,
    IChangeNotificationSender& changeNotificationSender,
    IVidDataConvertor& vidDataConvertor)
    : mIDataBrowse(dataBrowse)
    , mIChangeNotificationSender(changeNotificationSender)
    , mVidDataConvertor{vidDataConvertor}
{
}

//  Send initial data notification for new service that subscribing
void InitialNotificationSender::sendInitialNotification(int clientId,
                                                        const std::string& nameKey,
                                                        common::ParamType paramType)
{
    std::vector<uint8_t> data =
        mVidDataConvertor.convert(nameKey, mIDataBrowse.getValue(nameKey), paramType);
    //  Creating data-transfer structure
    common::CyclicNotification cyclicNotification{nameKey, data, paramType};
    mIChangeNotificationSender.sendNotification(clientId, cyclicNotification);
}

bool InitialNotificationSender::isKeyExist(const std::string& nameKey)
{
    return mIDataBrowse.isKeyExist(nameKey);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
