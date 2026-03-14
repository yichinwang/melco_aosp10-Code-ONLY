/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareUpdateHandler.h"

#include "CpuComInteraction/CpuComInteractionConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t RECEIVE_STATUS_BIT{7};
const uint8_t END_OF_SINGLE_FRAME{0x7f};
const uint8_t END_OF_MULTIPLE_FRAME{0xff};
const uint8_t END_OF_DATA_TRANSMITTION{0x7f};
const uint8_t CAMERA_TARGET_ECU{0};
const uint8_t END_OF_FRAME_POSITION{1};
}  // namespace

const common::CpuCommand FIRMWARE_UPDATE_NOTIFICATION{0xd2, 0x0a};
const common::CpuCommand FIRMWARE_UPDATE_RECEIVE_NOTIFICATION{0xd2, 0x8b};

FirmwareUpdateHandler::FirmwareUpdateHandler(ICpuComClient& cpuComClient)
    : mCpuComClient{cpuComClient}
{
}

const common::CpuCommand& FirmwareUpdateHandler::getCommand() const
{
    return FIRMWARE_UPDATE_NOTIFICATION;
}

const common::CpuCommand& FirmwareUpdateHandler::getRequestCommand() const { return NA_REQUEST; }

bool FirmwareUpdateHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.empty()) {
        status = false;
    }
    else if (payload.size() > END_OF_FRAME_POSITION) {
        notifyListeners<&IFirmwareRequestHandlerListener::onFirmwareUpdateRequest>(payload);
        sendReceiveNotification(payload, false);
    }
    else {
        sendReceiveNotification(payload, true);
    }

    return status;
}

bool FirmwareUpdateHandler::sendReceiveNotification(const std::vector<uint8_t>& data,
                                                    bool isSetNAKFlag)
{
    bool status{false};

    if (!data.empty()) {
        uint8_t result{0};
        if (data.size() > END_OF_FRAME_POSITION) {
            uint8_t payloadItem = data.at(END_OF_FRAME_POSITION);
            if (payloadItem == END_OF_SINGLE_FRAME || payloadItem == END_OF_MULTIPLE_FRAME) {
                result = END_OF_DATA_TRANSMITTION;
            }
            else {
                result = payloadItem;
            }
        }

        if (isSetNAKFlag) {
            result |= 1 << RECEIVE_STATUS_BIT;
        }
        else {
            result &= ~(1 << RECEIVE_STATUS_BIT);
        }

        status = mCpuComClient.sendCommand(FIRMWARE_UPDATE_RECEIVE_NOTIFICATION,
                                           {CAMERA_TARGET_ECU, result});
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
