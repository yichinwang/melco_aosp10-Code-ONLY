/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoClient.h"
#include "SignalNameConverter.h"
#include "VehicleInfoClientImpl.h"
#include "VimLibComponentHolder.h"

#include <libVehicleInfoLog.h>

#include <Socket.h>

#include <memory>

using namespace com::mitsubishielectric::ahu::vehicleinfo;
using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using Socket = com::mitsubishielectric::ahu::common::Socket;

VehicleInfoClient::VehicleInfoClient(std::unique_ptr<Socket> socket)
    : mSocket{std::move(socket)}
    , mSocketClient{*mSocket.get(), mMessageReceiver}
    , mRequestSender{*mSocket.get()}
    , mVimLibComponentHolder{mRequestSender, mMessageReceiver}
{
    mImpl.reset(new (std::nothrow) VehicleInfoClientImpl{mVimLibComponentHolder});

    mSocketClient.start();
}

VehicleInfoClient::~VehicleInfoClient() { mSocketClient.stop(); }

auto VehicleInfoClient::get(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            std::vector<uint8_t>& data) -> GetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_get_As_byte_array, name.c_str());
    return mImpl->get(name, data);
}

auto VehicleInfoClient::get(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            int32_t& data) -> GetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_get_As_int32_t, name.c_str());
    return mImpl->get(name, data);
}

auto VehicleInfoClient::get(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            int64_t& data) -> GetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_get_As_int64_t, name.c_str());
    return mImpl->get(name, data);
}

auto VehicleInfoClient::get(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            float& data) -> GetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_get_As_float, name.c_str());
    return mImpl->get(name, data);
}

auto VehicleInfoClient::set(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            const std::vector<uint8_t>& data) -> SetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_set_As_byte_array, name.c_str());
    return mImpl->set(name, data);
}

auto VehicleInfoClient::set(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            const int32_t data) -> SetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_set_As_int32_t, name.c_str());
    return mImpl->set(name, data);
}

auto VehicleInfoClient::set(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            const int64_t data) -> SetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_set_As_int64_t, name.c_str());
    return mImpl->set(name, data);
}

auto VehicleInfoClient::set(const std::string& channelName,
                            const std::string& frameName,
                            const std::string& signalName,
                            const float data) -> SetResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_set_As_float, name.c_str());
    return mImpl->set(name, data);
}

auto VehicleInfoClient::registerNotificationListener(std::weak_ptr<IVehicleInfoListener> listener)
    -> void
{
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_registerNotificationListener);
    mImpl->registerNotificationlistener(listener);
}

auto VehicleInfoClient::subscribe(const std::string& channelName,
                                  const std::string& frameName,
                                  const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_subscribe_As_byte_array, name.c_str());
    return mImpl->subscribe(name);
}

auto VehicleInfoClient::subscribeInt(const std::string& channelName,
                                     const std::string& frameName,
                                     const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_subscribe_As_int32_t, name.c_str());
    return mImpl->subscribeInt(name);
}

auto VehicleInfoClient::subscribeInt64(const std::string& channelName,
                                       const std::string& frameName,
                                       const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_subscribe_As_int64_t, name.c_str());
    return mImpl->subscribeInt64(name);
}

auto VehicleInfoClient::subscribeFloat(const std::string& channelName,
                                       const std::string& frameName,
                                       const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_subscribe_As_float, name.c_str());
    return mImpl->subscribeFloat(name);
}

auto VehicleInfoClient::unsubscribe(const std::string& channelName,
                                    const std::string& frameName,
                                    const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_unsubscribe_As_byte_array, name.c_str());
    return mImpl->unsubscribe(name);
}

auto VehicleInfoClient::unsubscribeInt(const std::string& channelName,
                                       const std::string& frameName,
                                       const std::string& signalName) -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_unsubscribe_As_int32_t, name.c_str());
    return mImpl->unsubscribeInt(name);
}

auto VehicleInfoClient::unsubscribeInt64(const std::string& channelName,
                                         const std::string& frameName,
                                         const std::string& signalName)
    -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_unsubscribe_As_int64_t, name.c_str());
    return mImpl->unsubscribeInt64(name);
}

auto VehicleInfoClient::unsubscribeFloat(const std::string& channelName,
                                         const std::string& frameName,
                                         const std::string& signalName)
    -> SubscriptionResponseStatus
{
    const auto name{SignalNameConverter::assembleFullName(channelName, frameName, signalName)};
    MLOGI(LogFuncId::VIL, LogId::VehicleInfoClient_unsubscribe_As_float, name.c_str());
    return mImpl->unsubscribeFloat(name);
}
