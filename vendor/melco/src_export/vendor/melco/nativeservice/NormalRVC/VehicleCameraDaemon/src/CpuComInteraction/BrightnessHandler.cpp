/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BrightnessHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

BrightnessHandler::BrightnessHandler(ICpuComClient& cpuComClient, std::chrono::milliseconds timeout)
    : mIsEngModeOn{false}
    , mBrightness{DEFAULT_BRIGHTNESS}
    , mCpuComClient{cpuComClient}
    , mSynchronizer{timeout, "BrightnessHandler"}
{
}

namespace {
// Payloads to be sent with CpuCommand ENGMODE_BRIGHTNESS_NOTIFICATION:
const std::vector<uint8_t> ENGMODE_OFF_PAYLOAD{ENGMODE_OFF, DEINIT_BRIGHTNESS};
std::vector<uint8_t> ENGMODE_ON_PAYLOAD{ENGMODE_ON, 0};
}  // namespace

void BrightnessHandler::onEngineeringModeStateChange(const bool isEngModeOn)
{
    MLOGD(LogFuncId::NRVC, LogId::BrightnessHandler_onEngineeringModeStateChange_EngMode,
          isEngModeOn);
    mIsEngModeOn = isEngModeOn;

    if (mIsEngModeOn) {
        // Notify brightness to VCPU and wait for that async operation's status:
        setBrightness(mBrightness);
    }
    else {
        // Notify VCPU that EngMode is currently off and thus we don't care about brightness value:
        if (!mCpuComClient.sendCommand(ENGMODE_BRIGHTNESS_REQUEST, ENGMODE_OFF_PAYLOAD)) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    BrightnessHandler_onEngineeringModeStateChange_EngModeOff_FailedToSendBrightnessToCpuCom);
        }
    }
}

bool BrightnessHandler::setBrightness(const uint8_t brightness)
{
    bool ret{false};

    if (!mIsEngModeOn) {
        ret = true;  // ignore input values when not in EngMode
    }
    else if (MAX_BRIGHTNESS < brightness) {
        MLOGW(LogFuncId::NRVC, LogId::BrightnessHandler_setBrightness_ValueNotInRange, brightness);
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::BrightnessHandler_setBrightness_EngModeOn_BrightnessValue,
              brightness);
        ret = mSynchronizer.runTask(
            [this, brightness] {
                ENGMODE_ON_PAYLOAD[BRIGHTNESS_VALUE_INDEX] = brightness;
                bool brightnessSent =
                    mCpuComClient.sendCommand(ENGMODE_BRIGHTNESS_REQUEST, ENGMODE_ON_PAYLOAD);
                if (!brightnessSent) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::BrightnessHandler_setBrightness_EngModeOn_FailedToSendBrightness,
                          brightness);
                }
                return brightnessSent;
            },
            [brightness](const uint8_t& result) { return result == brightness; });

        if (!ret) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BrightnessHandler_setBrightness_EngModeOn_CpuComResponseTimeout);
        }
    }

    return ret;
}

bool BrightnessHandler::process(const std::vector<uint8_t>& payload)
{
    bool ret{true};

    if (ENGMODE_BRIGHTNESS_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::BrightnessHandler_process_WrongPayloadSize);
        ret = false;
    }
    else {
        switch (payload[ENGMODE_STATUS_INDEX]) {
        case ENGMODE_ON: {
            onBrightnessNotification(payload[BRIGHTNESS_VALUE_INDEX]);
            break;
        }
        case ENGMODE_OFF:
            // ignore brightness updates
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::BrightnessHandler_process_UnknownEngModeValue,
                  payload[ENGMODE_STATUS_INDEX]);
            ret = false;
            break;
        }
    }

    return ret;
}

void BrightnessHandler::onBrightnessNotification(const uint8_t brightness)
{
    MLOGD(LogFuncId::NRVC, LogId::BrightnessHandler_onBrightnessNotification_NewValueFromCpuCom,
          brightness);

    if (!mSynchronizer.notifyResult(brightness)) {
        MLOGW(LogFuncId::NRVC, LogId::BrightnessHandler_onBrightnessNotification_ValuesDontMatch);
    }
    else {
        mBrightness = brightness;
    }
}

const common::CpuCommand& BrightnessHandler::getCommand() const
{
    return ENGMODE_BRIGHTNESS_NOTIFICATION;
}

const common::CpuCommand& BrightnessHandler::getRequestCommand() const { return NA_REQUEST; }

bool BrightnessHandler::getBrightness(uint8_t& retBrightness) const
{
    retBrightness = mBrightness;
    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
