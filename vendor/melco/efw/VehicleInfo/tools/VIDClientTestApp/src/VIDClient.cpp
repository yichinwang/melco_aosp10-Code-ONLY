/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "VIDClientTestApp"

#include "utils/Log.h"

#include "Formater.h"
#include "VIDClient.h"
#include "libVehicleInfoLog.h"

#include <stdio.h>
#include <utility>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

VIDClient::VIDClient()
    : mListenerRegistered(false)
    , mSignalNamesQuantity(3)
{
    vidlib::InitializeLibVehicleInfoLogMessages();
    mVehicleInfoClient = vidlib::IVehicleInfoClient::create();

    if (!mVehicleInfoClient) {
        printf("%s: Cannot create client\n", __func__);
    }
    else {
        printf("%s: Client created successfully.\n", __func__);
    }
}

VIDClient::~VIDClient() { vidlib::TerminateLibVehicleInfoLogMessages(); }

void VIDClient::notifyChange(const std::string& channelName,
                             const std::string& frameName,
                             const std::string& signalName,
                             const std::vector<uint8_t> value)
{
    printf("%s raw: Notification received from VID: channel: %s, frame: %s, signal: %s\n", __func__,
           channelName.c_str(), frameName.c_str(), signalName.c_str());
    std::string outstr = vidcommon::formatCollection<uint8_t>(value);
    printf("%s: value: %s\n", __func__, outstr.c_str());
}

void VIDClient::notifyChange(const std::string& channelName,
                             const std::string& frameName,
                             const std::string& signalName,
                             const int32_t value)
{
    printf("%s int: Notification received from VID: channel: %s, frame: %s, signal: %s\n", __func__,
           channelName.c_str(), frameName.c_str(), signalName.c_str());
    printf("%s: value: %d\n", __func__, value);
}

void VIDClient::notifyChange(const std::string& channelName,
                             const std::string& frameName,
                             const std::string& signalName,
                             const int64_t value)
{
    printf("%s int64: Notification received from VID: channel: %s, frame: %s, signal: %s\n",
           __func__, channelName.c_str(), frameName.c_str(), signalName.c_str());
    printf("%s: value: %jd\n", __func__, value);
}

void VIDClient::notifyChange(const std::string& channelName,
                             const std::string& frameName,
                             const std::string& signalName,
                             const float value)
{
    printf("%s float: Notification received from VID: channel: %s, frame: %s, signal: %s\n",
           __func__, channelName.c_str(), frameName.c_str(), signalName.c_str());
    printf("%s: value: %f\n", __func__, value);
}

vidcommon::SubscriptionResponseStatus VIDClient::subscribeRaw(const std::string& channelName,
                                                              const std::string& frameName,
                                                              const std::string& signalName)
{
    registerListener();

    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->subscribe(channelName, frameName, signalName);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::unsubscribeRaw(const std::string& channelName,
                                                                const std::string& frameName,
                                                                const std::string& signalName)
{
    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->unsubscribe(channelName, frameName, signalName);
    return response;
}

vidcommon::SetResponseStatus VIDClient::setRaw(const std::string& channelName,
                                               const std::string& frameName,
                                               const std::string& signalName,
                                               std::vector<uint8_t>& value)
{
    vidcommon::SetResponseStatus response =
        mVehicleInfoClient->set(channelName, frameName, signalName, value);
    return response;
}

vidcommon::GetResponseStatus VIDClient::getRaw(const std::string& channelName,
                                               const std::string& frameName,
                                               const std::string& signalName,
                                               std::vector<uint8_t>& outValue)
{
    vidcommon::GetResponseStatus response =
        mVehicleInfoClient->get(channelName, frameName, signalName, outValue);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::subscribeInt(const std::string& channelName,
                                                              const std::string& frameName,
                                                              const std::string& signalName)
{
    registerListener();

    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->subscribeInt(channelName, frameName, signalName);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::unsubscribeInt(const std::string& channelName,
                                                                const std::string& frameName,
                                                                const std::string& signalName)
{
    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->unsubscribeInt(channelName, frameName, signalName);
    return response;
}

vidcommon::SetResponseStatus VIDClient::setInt(const std::string& channelName,
                                               const std::string& frameName,
                                               const std::string& signalName,
                                               int32_t inValue)
{
    vidcommon::SetResponseStatus response =
        mVehicleInfoClient->set(channelName, frameName, signalName, inValue);
    return response;
}

vidcommon::GetResponseStatus VIDClient::getInt(const std::string& channelName,
                                               const std::string& frameName,
                                               const std::string& signalName,
                                               int32_t& outValue)
{
    vidcommon::GetResponseStatus response =
        mVehicleInfoClient->get(channelName, frameName, signalName, outValue);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::subscribeInt64(const std::string& channelName,
                                                                const std::string& frameName,
                                                                const std::string& signalName)
{
    registerListener();

    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->subscribeInt64(channelName, frameName, signalName);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::unsubscribeInt64(const std::string& channelName,
                                                                  const std::string& frameName,
                                                                  const std::string& signalName)
{
    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->unsubscribeInt64(channelName, frameName, signalName);
    return response;
}

vidcommon::SetResponseStatus VIDClient::setInt64(const std::string& channelName,
                                                 const std::string& frameName,
                                                 const std::string& signalName,
                                                 int64_t inValue)
{
    vidcommon::SetResponseStatus response =
        mVehicleInfoClient->set(channelName, frameName, signalName, inValue);
    return response;
}

vidcommon::GetResponseStatus VIDClient::getInt64(const std::string& channelName,
                                                 const std::string& frameName,
                                                 const std::string& signalName,
                                                 int64_t& outValue)
{
    vidcommon::GetResponseStatus response =
        mVehicleInfoClient->get(channelName, frameName, signalName, outValue);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::subscribeFloat(const std::string& channelName,
                                                                const std::string& frameName,
                                                                const std::string& signalName)
{
    registerListener();

    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->subscribeFloat(channelName, frameName, signalName);
    return response;
}

vidcommon::SubscriptionResponseStatus VIDClient::unsubscribeFloat(const std::string& channelName,
                                                                  const std::string& frameName,
                                                                  const std::string& signalName)
{
    vidcommon::SubscriptionResponseStatus response =
        mVehicleInfoClient->unsubscribeFloat(channelName, frameName, signalName);
    return response;
}

vidcommon::SetResponseStatus VIDClient::setFloat(const std::string& channelName,
                                                 const std::string& frameName,
                                                 const std::string& signalName,
                                                 float inValue)
{
    vidcommon::SetResponseStatus response =
        mVehicleInfoClient->set(channelName, frameName, signalName, inValue);
    return response;
}

vidcommon::GetResponseStatus VIDClient::getFloat(const std::string& channelName,
                                                 const std::string& frameName,
                                                 const std::string& signalName,
                                                 float& outValue)
{
    vidcommon::GetResponseStatus response =
        mVehicleInfoClient->get(channelName, frameName, signalName, outValue);
    return response;
}

void VIDClient::registerListener()
{
    if (!mListenerRegistered) {
        printf("%s: Adding listener...\n", __func__);
        mVehicleInfoClient->registerNotificationListener(shared_from_this());
        printf("%s: Listener added.\n", __func__);
        mListenerRegistered = true;
    }
}

uint8_t VIDClient::valueFromStrToInt(const std::string& inValue)
{
    uint8_t numVal;
    std::string strVal;
    std::istringstream inStrValues(inValue);
    std::getline(inStrValues, strVal, ' ');
    numVal = (uint8_t)std::stoi(strVal);
    return numVal;
}

std::vector<uint8_t> VIDClient::valuesFromStrToInt(const std::string& inValue)
{
    std::vector<uint8_t> numValues;
    std::istringstream inStrValues(inValue);
    for (std::string strVal; std::getline(inStrValues, strVal, ' ');) {
        int numVal = std::stoi(strVal);
        numValues.push_back(numVal);
    }
    return numValues;
}

std::vector<uint8_t> VIDClient::valuesFromStrToInt(const std::vector<std::string>& inValues,
                                                   const size_t firstIndex,
                                                   const size_t lastIndex)
{
    std::vector<uint8_t> numericValues;

    if (inValues.size() > lastIndex) {
        for (size_t i = firstIndex; i <= lastIndex; i++) {
            uint8_t numVal = static_cast<uint8_t>(std::stoi(inValues[i]));
            numericValues.push_back(numVal);
        }
    }
    return numericValues;
}

std::map<std::string, std::vector<uint8_t>> VIDClient::valuesFromStrToIntMap(
    const std::vector<std::string>& inValues,
    const size_t firstIndex,
    const size_t lastIndex)
{
    std::map<std::string, std::vector<uint8_t>> parametersMap;

    if (inValues.size() > lastIndex) {
        size_t i = firstIndex;
        std::string paramName;
        std::vector<uint8_t> numericValues;
        while (i <= lastIndex) {
            if (!verifyIntValues(inValues[i])) {
                if (paramName.empty()) {
                    paramName = inValues[i];
                    i += 1;
                    continue;
                }
                parametersMap[paramName] = numericValues;
                paramName.clear();
                numericValues.clear();
                // do not increase i !!!
                continue;
            }
            uint8_t numVal = static_cast<uint8_t>(std::stoi(inValues[i]));
            numericValues.push_back(numVal);
            i += 1;

            if (i > lastIndex) {
                // put the last parameter and its values to the map
                parametersMap[paramName] = numericValues;
            }
        }
    }
    return parametersMap;
}

std::map<std::vector<std::string>, std::vector<uint8_t>> VIDClient::valuesFromStrToMultiNameIntMap(
    const std::vector<std::string>& inValues,
    const size_t firstIndex,
    const size_t lastIndex)
{
    std::map<std::vector<std::string>, std::vector<uint8_t>> parametersMap;

    if (inValues.size() > lastIndex) {
        size_t i = firstIndex;
        std::vector<std::string> paramName;
        paramName.reserve(mSignalNamesQuantity);
        bool paramNameEmpty = true;
        std::vector<uint8_t> numericValues;
        while (i <= lastIndex) {
            if (!verifyIntValues(inValues[i])) {
                if (paramNameEmpty) {
                    paramName.push_back(inValues[i]);
                    i += 1;
                    continue;
                }
                parametersMap.insert(std::make_pair(paramName, numericValues));
                paramName.clear();
                numericValues.clear();
                paramNameEmpty = true;
                // do not increase i !!!
                continue;
            }
            paramNameEmpty = false;
            uint8_t numVal = static_cast<uint8_t>(std::stoi(inValues[i]));
            numericValues.push_back(numVal);
            i += 1;

            if (i > lastIndex) {
                // put the last parameter and its values to the map
                parametersMap.insert(std::make_pair(paramName, numericValues));
            }
        }
    }
    return parametersMap;
}

std::vector<std::pair<std::vector<std::string>, std::vector<uint8_t>>>
VIDClient::valuesFromStrToMultiNameIntPair(const std::vector<std::string>& inValues,
                                           const size_t firstIndex,
                                           const size_t lastIndex)
{
    std::vector<std::pair<std::vector<std::string>, std::vector<uint8_t>>> parametersVector;

    if (inValues.size() > lastIndex) {
        size_t i = firstIndex;
        std::vector<std::string> paramName;
        paramName.reserve(mSignalNamesQuantity);
        bool paramNameEmpty = true;
        std::vector<uint8_t> numericValues;
        while (i <= lastIndex) {
            if (!verifyIntValues(inValues[i])) {
                if (paramNameEmpty) {
                    paramName.push_back(inValues[i]);
                    i += 1;
                    continue;
                }
                parametersVector.push_back(std::make_pair(paramName, numericValues));
                paramName.clear();
                numericValues.clear();
                paramNameEmpty = true;
                // do not increase i !!!
                continue;
            }
            paramNameEmpty = false;
            uint8_t numVal = static_cast<uint8_t>(std::stoi(inValues[i]));
            numericValues.push_back(numVal);
            i += 1;

            if (i > lastIndex) {
                // put the last parameter and its values to the map
                parametersVector.push_back(std::make_pair(paramName, numericValues));
            }
        }
    }
    return parametersVector;
}

int32_t VIDClient::valueFromStrToInt32(const std::string& inValue)
{
    int32_t numValue;
    std::string strValue;
    std::istringstream inStrValues(inValue);
    std::getline(inStrValues, strValue, ' ');
    numValue = std::stoi(strValue);
    return numValue;
}

int64_t VIDClient::valueFromStrToInt64(const std::string& inValue)
{
    std::istringstream inStrValues(inValue);
    int64_t numValue{};
    inStrValues >> numValue;

    if (!inStrValues.fail()) {
        return numValue;
    }

    std::ostringstream errorMsg;
    errorMsg << "Can't convert \"" << inValue << "\" to int64_t";
    throw std::invalid_argument{errorMsg.str()};
}

float VIDClient::valueFromStrToFloat(const std::string& inValue)
{
    float numValue;
    std::string strValue;
    std::istringstream inStrValues(inValue);
    std::getline(inStrValues, strValue, ' ');
    numValue = std::stof(strValue);
    return numValue;
}

std::string VIDClient::subscriptionResponseStatusToString(
    vidcommon::SubscriptionResponseStatus inRes)
{
    switch (inRes) {
    case vidcommon::SubscriptionResponseStatus::OK:
        return "OK";
    case vidcommon::SubscriptionResponseStatus::KEY_NOT_FOUND:
        return "KEY_NOT_FOUND";
    case vidcommon::SubscriptionResponseStatus::INVALID_KEY_SIZE:
        return "INVALID_KEY_SIZE";
    case vidcommon::SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT:
        return "SUBSCRIBE_TIMEOUT";
    default:
        return std::to_string(static_cast<uint8_t>(inRes)) +
               " - Wrong response status. Add new response status if missed\n";
    }
}

std::string VIDClient::setResponseStatusToString(vidcommon::SetResponseStatus inRes)
{
    switch (inRes) {
    case vidcommon::SetResponseStatus::OK:
        return "OK";
    case vidcommon::SetResponseStatus::KEY_NOT_FOUND:
        return "KEY_NOT_FOUND";
    case vidcommon::SetResponseStatus::INVALID_KEY_SIZE:
        return "INVALID_KEY_SIZE";
    case vidcommon::SetResponseStatus::INVALID_DATA_SIZE:
        return "INVALID_DATA_SIZE";
    case vidcommon::SetResponseStatus::SET_RESPONSE_TIMEOUT:
        return "SET_RESPONSE_TIMEOUT";
    case vidcommon::SetResponseStatus::HIGH_FREQ_ERROR:
        return "HIGH_FREQ_ERROR";
    case vidcommon::SetResponseStatus::VCPU_RESPONSE_TIMEOUT:
        return "VCPU_RESPONSE_TIMEOUT";
    case vidcommon::SetResponseStatus::VCPU_FAILURE:
        return "VCPU_FAILURE";
    case vidcommon::SetResponseStatus::NO_FREE_SEQUENCE_NUMBER:
        return "NO_FREE_SEQUENCE_NUMBER";
    case vidcommon::SetResponseStatus::CONVERSION_ERROR:
        return "CONVERSION_ERROR";
    case vidcommon::SetResponseStatus::OUT_OF_RANGE:
        return "OUT_OF_RANGE";
    default:
        return std::to_string(static_cast<uint8_t>(inRes)) +
               " - Wrong response status. Add new response status if missed\n";
    }
}

std::string VIDClient::getResponseStatusToString(vidcommon::GetResponseStatus inRes)
{
    switch (inRes) {
    case vidcommon::GetResponseStatus::OK:
        return "OK";
    case vidcommon::GetResponseStatus::KEY_NOT_FOUND:
        return "KEY_NOT_FOUND";
    case vidcommon::GetResponseStatus::INVALID_KEY_SIZE:
        return "INVALID_KEY_SIZE";
    case vidcommon::GetResponseStatus::GET_RESPONSE_TIMEOUT:
        return "GET_RESPONSE_TIMEOUT";
    case vidcommon::GetResponseStatus::DATA_CONVERSION_ERROR:
        return "DATA_CONVERSION_ERROR";
    case vidcommon::GetResponseStatus::NO_VALID_DATA:
        return "NO_VALID_DATA";
    default:
        return std::to_string(static_cast<uint8_t>(inRes)) +
               " - Wrong response status. Add new response status if missed\n";
    }
}

bool VIDClient::verifyIntValues(const std::string& inValue)
{
    if (inValue.length() == 0) {
        return false;
    }

    std::istringstream inStrValues(inValue);
    for (std::string strVal; std::getline(inStrValues, strVal, ' ');) {
        if (!verifyIntValue(strVal)) {
            return false;
        }
    }
    return true;
}

bool VIDClient::verifyIntValues(const std::vector<std::string>& inValues,
                                const size_t firstIndex,
                                const size_t lastIndex)
{
    if (inValues.size() <= lastIndex) {
        return false;
    }

    for (size_t i = firstIndex; i <= lastIndex; i++) {
        if (!verifyIntValue(inValues[i])) {
            return false;
        }
    }
    return true;
}

bool VIDClient::verifyIntValue(const std::string& inValue)
{
    if (inValue.length() == 0) {
        return false;
    }

    size_t found = inValue.find_first_not_of("0123456789");
    if (found != std::string::npos) {
        return false;
    }
    uint32_t numVal = static_cast<uint32_t>(std::stoi(inValue));
    bool isUINT8_t = numVal <= std::numeric_limits<uint8_t>::max();
    if (!isUINT8_t) {
        return false;
    }

    return true;
}

bool VIDClient::verifyInt32Value(const std::string& inValue)
{
    bool passed = false;

    if (inValue.length() == 0) {
        return false;
    }

    int32_t i;
    std::istringstream ss(inValue);
    ss >> i;
    if (!ss.fail() && ss.eof()) {
        passed = true;
    }

    return passed;
}

bool VIDClient::verifyInt64Value(const std::string& inValue)
{
    std::istringstream ss(inValue);
    int64_t i;
    ss >> i;
    return !ss.fail() && ss.eof();
}

bool VIDClient::verifyFloatValue(const std::string& inValue)
{
    bool passed = false;

    if (inValue.length() == 0) {
        return false;
    }

    float f;
    std::istringstream ss(inValue);
    ss >> f;
    if (!ss.fail() && ss.eof()) {
        passed = true;
    }

    return passed;
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
