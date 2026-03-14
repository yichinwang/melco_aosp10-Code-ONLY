/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoClientImpl.h"

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;
using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;

VehicleInfoClientImpl::VehicleInfoClientImpl(IVehicleInfoLibServiceLocator& locator)
    : mListenerHolder{locator.getListenerHandler()}
    , mSubscriptionManager{locator.getSubscriptionManager()}
    , mGetRequestHandler{locator.getRequestHandler()}
    , mSetRequestHandler{locator.setRequestHandler()}
{
}

GetResponseStatus VehicleInfoClientImpl::get(const std::string& name, std::vector<uint8_t>& data)
{
    return mGetRequestHandler.get(name, data);
}

GetResponseStatus VehicleInfoClientImpl::get(const std::string& name, int32_t& data)
{
    return mGetRequestHandler.get(name, data);
}

GetResponseStatus VehicleInfoClientImpl::get(const std::string& name, int64_t& data)
{
    return mGetRequestHandler.get(name, data);
}

GetResponseStatus VehicleInfoClientImpl::get(const std::string& name, float& data)
{
    return mGetRequestHandler.get(name, data);
}

void VehicleInfoClientImpl::registerNotificationlistener(
    std::weak_ptr<IVehicleInfoListener> listener)
{
    mListenerHolder.setListener(listener);
}

SetResponseStatus VehicleInfoClientImpl::set(const std::string& name,
                                             const std::vector<uint8_t>& data)
{
    return mSetRequestHandler.set(name, data);
}

SetResponseStatus VehicleInfoClientImpl::set(const std::string& name, const int32_t data)
{
    return mSetRequestHandler.set(name, data);
}

SetResponseStatus VehicleInfoClientImpl::set(const std::string& name, const int64_t data)
{
    return mSetRequestHandler.set(name, data);
}

SetResponseStatus VehicleInfoClientImpl::set(const std::string& name, const float data)
{
    return mSetRequestHandler.set(name, data);
}

SubscriptionResponseStatus VehicleInfoClientImpl::subscribe(const std::string& name)
{
    return mSubscriptionManager.subscribe(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::subscribeInt(const std::string& name)
{
    return mSubscriptionManager.subscribeInt(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::subscribeInt64(const std::string& name)
{
    return mSubscriptionManager.subscribeInt64(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::subscribeFloat(const std::string& name)
{
    return mSubscriptionManager.subscribeFloat(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::unsubscribe(const std::string& name)
{
    return mSubscriptionManager.unsubscribe(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::unsubscribeInt(const std::string& name)
{
    return mSubscriptionManager.unsubscribeInt(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::unsubscribeInt64(const std::string& name)
{
    return mSubscriptionManager.unsubscribeInt64(name);
}

SubscriptionResponseStatus VehicleInfoClientImpl::unsubscribeFloat(const std::string& name)
{
    return mSubscriptionManager.unsubscribeFloat(name);
}
