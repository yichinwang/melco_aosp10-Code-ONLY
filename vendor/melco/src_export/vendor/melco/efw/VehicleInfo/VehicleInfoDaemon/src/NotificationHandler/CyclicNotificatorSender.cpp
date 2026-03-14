/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicNotificatorSender.h"
#include "IVidDataConvertor.h"
#include "VehicleInfoDaemonLog.h"
#include <ParamType.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicNotificatorSender::CyclicNotificatorSender(IChangeNotificationSender& cyclicNotificatorSender,
                                                 const IClientSubscription& clientSubscription,
                                                 IVidDataConvertor& vidDataConvertor)
    : mIChangeNotificationSender(cyclicNotificatorSender)
    , mIClientSubscription(clientSubscription)
    , mVidDataConvertor{vidDataConvertor}
{
}

//  Sending new data to subscribers by given key
void CyclicNotificatorSender::sendChange(const std::string& nameKey,
                                         const std::vector<uint8_t>& data)
{
    std::vector<SubscriptionInfo> subscribers = mIClientSubscription.getSubscribersList(nameKey);
    for (auto subscriber : subscribers) {
        //  Creating data-transfer structure
        auto convertedData{mVidDataConvertor.convert(nameKey, data, subscriber.mParamType)};

        if (convertedData.size() != 0) {
            common::CyclicNotification notification{nameKey, convertedData, subscriber.mParamType};

            mIChangeNotificationSender.sendNotification(subscriber.mClientId, notification);
        }
        else {
            MLOGW(LogFuncId::VID,
                  LogId::CyclicNotificatorSender_sendChange_converted_data_has_zero_size);
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
