/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicReceiveCallback.h"

#include <VehicleInfoDaemonLog.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicReceiveCallback::CyclicReceiveCallback(const ILdtConfigProvider& ldtConfigProvider)
    : mLdtConfigProvider{ldtConfigProvider}
{
}

void CyclicReceiveCallback::operator()(std::vector<uint8_t> data,
                                       CyclicReceiveCallback::CyclicReceiveCallbackStatus status)
{
    switch (status) {
    case CyclicReceiveCallbackStatus::Stopped:
        MLOGI(LogFuncId::VID, LogId::CyclicReceiveCallback_operatorCall_receiverStatusStopped);
        if (mLdtEventListener) {
            mLdtEventListener->onCancelEvent();
        }

        break;

    case CyclicReceiveCallbackStatus::Failed:
        MLOGW(LogFuncId::VID, LogId::CyclicReceiveCallback_operatorCall_receiverStatusFailed);
        if (mLdtEventListener) {
            mLdtEventListener->onFailEvent();
        }

        break;

    case CyclicReceiveCallbackStatus::Succeeded:
        if (mCyclicDataReceivers.empty()) {
            MLOGW(LogFuncId::VID, LogId::CyclicReceiveCallback_operatorCall_receiverIsNull);
        }
        else {
            const auto configuredDataSize{getConfiguredDataSize()};

            if (data.size() != configuredDataSize) {
                MLOGW(LogFuncId::VID, LogId::CyclicReceiveCallback_operatorCall_dataSizeInvalid,
                      configuredDataSize, data.size());
            }

            mLdtEventListener->onCyclicDataReceive();

            const bool isDataZerosOnly = std::all_of(
                data.begin(), data.end(), [](const uint8_t byte) { return byte == 0x00U; });

            if (!isDataZerosOnly) {
                std::for_each(mCyclicDataReceivers.begin(), mCyclicDataReceivers.end(),
                              [&data](ICyclicDataReceiver* receiver) {
                                  receiver->stateChangeNotification(data);
                              });
            }
            else {
                MLOGW(LogFuncId::VID,
                      LogId::CyclicReceiveCallback_operatorCall_zeroOnlyIncomingData);
            }
        }
        break;
    }
}

void CyclicReceiveCallback::subscribeCyclicHandler(ICyclicDataReceiver* cyclicDataReceiver)
{
    if (!cyclicDataReceiver) {
        MLOGW(LogFuncId::VID, LogId::CyclicReceiveCallback_subscribe_cantSubscribe_receiverIsNull);
    }
    else {
        const bool receiverAlreadyExists{
            std::find(mCyclicDataReceivers.cbegin(), mCyclicDataReceivers.cend(),
                      cyclicDataReceiver) != mCyclicDataReceivers.cend()};

        if (!receiverAlreadyExists) {
            mCyclicDataReceivers.push_back(cyclicDataReceiver);
            MLOGI(LogFuncId::VID, LogId::CyclicReceiveCallback_subscribe, cyclicDataReceiver);
        }
    }
}

void CyclicReceiveCallback::unsubscribeCyclicHandler(ICyclicDataReceiver* cyclicDataReceiver)
{
    auto subscribedReceiver =
        std::find(mCyclicDataReceivers.begin(), mCyclicDataReceivers.end(), cyclicDataReceiver);

    if (subscribedReceiver != mCyclicDataReceivers.end()) {
        mCyclicDataReceivers.erase(subscribedReceiver);
        MLOGI(LogFuncId::VID, LogId::CyclicReceiveCallback_unsubscribe);
    }
}

void CyclicReceiveCallback::subscribe(ILdtEventListener& listener)
{
    MLOGI(LogFuncId::VID, LogId::CyclicReceiveCallback_subscribeEventListener);
    mLdtEventListener = &listener;
}

void CyclicReceiveCallback::unsubscribe(ILdtEventListener&)
{
    MLOGI(LogFuncId::VID, LogId::CyclicReceiveCallback_unsubscribeEventListener);
    mLdtEventListener = nullptr;
}

size_t CyclicReceiveCallback::getConfiguredDataSize() const
{
    size_t dataSize{(mLdtConfigProvider.getCyclicDataSize() > 0)
                        ? (static_cast<size_t>(mLdtConfigProvider.getCyclicDataSize()))
                        : (0)};
    return dataSize;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
