/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "fca_car_service_log.h"
#include "fca_car_service_support.h"
#include "Log.h"
#include "libFcaCar.h"
#include "SubscriptionData.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fcacarservice {

using namespace com::mitsubishielectric::ahu::common;
namespace fclib = com::mitsubishielectric::ahu::fcacarlib;


const int SIGNAL_IDX_DEFAULT = 0;


std::string& getSignalName(const int lidIdx, std::string& signalName)
{
    const char* const name = getSignalNameByEnum(lidIdx, SIGNAL_IDX_DEFAULT);
    if (name != nullptr) {
        signalName = name;
    } else {
        signalName = "NOT_FOUND:" + std::to_string(lidIdx);
    }
    signalName.resize(16, ' ');
    return signalName;
}

SubscriptionResponseStatusExt getUnspecifiedStatus()
{
    return SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED;
}

SubscriptionResponseStatusExt castStatus(vidcommon::SubscriptionResponseStatus status)
{
    if (static_cast<uint8_t>(status) >= static_cast<uint8_t>(
        SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED)) {
        return SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED;
    }

    return static_cast<SubscriptionResponseStatusExt>(status);
}

SubscriptionDataNode::SubscriptionDataNode() :
    mStatus(SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED)
{
}

bool SubscriptionDataNode::store(SubscriptionResponseStatusExt status)
{
    mStatus = status;
    return true;
}

SubscriptionResponseStatusExt SubscriptionDataNode::get() const
{
    return mStatus;
}

SubscriptionData::SubscriptionData() :
    mNodes(fclib::STRUCTLID_COUNT)
{
}

void SubscriptionData::storeStatus(int lidIdx, vidcommon::SubscriptionResponseStatus status)
{
    if (lidIdx < 0) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_LID_INDEX, lidIdx);
        return;
    }
    std::unique_lock<std::mutex> lock(mMutex);
    if (static_cast<size_t>(lidIdx) >= mNodes.size()) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_LID_INDEX, lidIdx);
        return;
    }
    SubscriptionDataNode &node = mNodes[lidIdx];
    node.store(castStatus(status));

    std::string signalName;
    signalName = getSignalName(lidIdx, signalName);
    MLOGD(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_SUBSCRIPTION_STORE_STATUS,
        signalName.c_str(), lidIdx, static_cast<uint8_t>(status));
    return;  // WA: to pass coverage of all branches
}

SubscriptionResponseStatusExt SubscriptionData::getStatus(int lidIdx)
{
    if (lidIdx < 0) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_LID_INDEX, lidIdx);
        return SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED;
    }
    std::unique_lock<std::mutex> lock(mMutex);
    if (static_cast<size_t>(lidIdx) >= mNodes.size()) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_LID_INDEX, lidIdx);
        return SubscriptionResponseStatusExt::CUSTOM_UNSPECIFIED;
    }
    const SubscriptionDataNode &node = mNodes[lidIdx];
    std::string signalName;
    signalName = getSignalName(lidIdx, signalName);
    MLOGD(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_SUBSCRIPTION_GET_STATUS,
        signalName.c_str(), lidIdx, static_cast<uint8_t>(node.get()));
    return node.get();
}

size_t SubscriptionData::size() const
{
    return mNodes.size();
}

}  // namespace fcacarservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
