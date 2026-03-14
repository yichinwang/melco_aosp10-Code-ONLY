/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResultNotifier.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void ResultNotifier::onCheckStartupResult(ECheckStartupResult result, bool isGetStatusSupported)
{
    const std::string resultStr = toString(result);
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onCheckStartupResult, resultStr.c_str());
        mCallback->onCheckStartupResult(result, isGetStatusSupported);
    }
    else {
        MLOGW(LogId::ResultNotifier_onCheckStartupResult_nullCallback, resultStr.c_str());
    }
}

void ResultNotifier::onStartAudioStreamResult(EStartStopStreamResult result)
{
    const auto resultStr = toString(result);
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onStartAudioStreamResult, resultStr);
        mCallback->onStartAudioStreamResult(result);
    }
    else {
        MLOGW(LogId::ResultNotifier_onStartAudioStreamResult_nullCallback, resultStr);
    }
}

void ResultNotifier::onStopAudioStreamResult(EStartStopStreamResult result)
{
    const auto resultStr = toString(result);
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onStopAudioStreamResult, resultStr);
        mCallback->onStopAudioStreamResult(result);
    }
    else {
        MLOGW(LogId::ResultNotifier_onStopAudioStreamResult_nullCallback, resultStr);
    }
}

void ResultNotifier::onUpdateResult(EUpdateResult updateResult)
{
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onUpdateResult, toString(updateResult).c_str());
        mCallback->onUpdateResult(updateResult);
    }
    else {
        MLOGW(LogId::ResultNotifier_onUpdateResult_nullCallback, toString(updateResult).c_str());
    }
}

void ResultNotifier::onVersionRequestResult(const FwVersion& fwVersion)
{
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onVersionRequestResult, toString(fwVersion).c_str());
        mCallback->onVersionRequestResult(fwVersion);
    }
    else {
        MLOGW(LogId::ResultNotifier_onVersionRequestResult_nullCallback,
              toString(fwVersion).c_str());
    }
}

void ResultNotifier::onLinkStatusChanged(bool result)
{
    const auto resultStr = result ? "true" : "false";
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onLinkStatusChanged, resultStr);
        mCallback->onLinkStatusChanged(result);
    }
    else {
        MLOGW(LogId::ResultNotifier_onLinkStatusChanged_nullCallback, resultStr);
    }
}

void ResultNotifier::onHwResetRequested()
{
    if (mCallback != nullptr) {
        MLOGI(LogId::ResultNotifier_onHwResetRequested);
        mCallback->onHwResetRequested();
    }
    else {
        MLOGW(LogId::ResultNotifier_onHwResetRequested_nullCallback);
    }
}

void ResultNotifier::setCallback(android::sp<IEpmdCallback> callback)
{
    if (callback != nullptr) {
        MLOGI(LogId::ResultNotifier_setCallback, callback.get());
    }
    else {
        MLOGW(LogId::ResultNotifier_setCallbackNull);
    }
    mCallback = callback;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
