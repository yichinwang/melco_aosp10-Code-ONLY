/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareResponseMsg.h"

#include "Log/VehicleCameraDaemonLog.h"

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint16_t LVDS_I2C_READ_SIZE{255};
const uint8_t LVDS_I2C_READ_COUNT_MAX{50};
const uint8_t LVDS_TP_HEADER_SIZE{2};
const uint8_t LVDS_TP_PCI0_INDEX{0};
const uint8_t LVDS_TP_PCI1_INDEX{1};
const uint8_t LVDS_TP_PCI0_SINGLE_FRAME{0};
const uint8_t UDS_WAIT_RESPONSE_PENDING{40};
const uint8_t UDS_SID_INDEX{0};
const uint8_t UDS_SID_NEGATIVE_RESPONSE{0x7f};
const uint8_t UDS_NRC_INDEX{2};
const uint8_t UDS_NRC_RESPONSE_PENDING{0x78};
const uint8_t UDS_NRC_NO_RESPONSE_FROM_SUBNET_COMPONENT{0x25};
const uint8_t UDS_NRC_RESPONSE_TOO_LONG{0x14};

const common::CpuCommand FIRMWARE_RESPONSE_MSG_NOTIFICATION{0xd2, 0x8a};
const uint8_t FIRMWARE_RESPONSE_MSG_TARGET_ECU_CAMERA{0x00};
const uint8_t FIRMWARE_RESPONSE_MSG_END_OF_DATA_TRANSMISSION{0x7F};
const uint16_t FIRMWARE_RESPONSE_MSG_UDS_LENGTH_MAX{246};

const std::chrono::microseconds INTERVAL{50ms};
}  // namespace

uint8_t FirmwareResponseMsg::mResendMsgCounter{0};
uint8_t FirmwareResponseMsg::mResponsePendingWaitCounter{0};

FirmwareResponseMsg::FirmwareResponseMsg(ILvdsMsgSender& sender,
                                         ILvdsMsgReceiver& receiver,
                                         ICpuComClient& cpuComClient,
                                         IFirmwareResponseMsgHandler& firmwareResponseMsgHandler,
                                         IFirmwareUpdateStateHandler& firmwareUpdateStateHandler,
                                         uint8_t requestServiceId)
    : FirmwareMsg{sender, ELvdsMsgIds::FirmwareResponse, {}, INTERVAL}
    , mLvdsMsgReceiver{receiver}
    , mCpuComClient{cpuComClient}
    , mFirmwareResponseMsgHandler{firmwareResponseMsgHandler}
    , mFirmwareUpdateStateHandler{firmwareUpdateStateHandler}
    , mRequestServiceId{requestServiceId}
{
}

bool FirmwareResponseMsg::process()
{
    bool status{true};

    do {
        std::vector<uint8_t> readData;
        readData.resize(LVDS_I2C_READ_SIZE);

        if (mResponsePendingWaitCounter > 0) {
            mFirmwareResponseMsgHandler.resendFirmwareResponseMessage();
            mResponsePendingWaitCounter -= 1;
            break;
        }

        status =
            mLvdsMsgReceiver.receiveMessageWithPayload(ELvdsMsgIds::FirmwareResponse, readData);
        if (!status) {
            MLOGW(LogFuncId::NRVC, LogId::FirmwareResponseMsg_send_couldntReceivedFirmwareMsg);
            if (mResendMsgCounter < LVDS_I2C_READ_COUNT_MAX) {
                mResendMsgCounter += 1;
                mFirmwareResponseMsgHandler.resendFirmwareResponseMessage();
                break;
            }
            else {
                mResendMsgCounter = 0;

                sendCpuComNotification(UDS_NRC_NO_RESPONSE_FROM_SUBNET_COMPONENT);
                break;
            }
        }
        else {
            mResendMsgCounter = 0;
        }

        if (readData.size() > LVDS_TP_HEADER_SIZE) {
            uint8_t lvdsTpPci0 = readData.at(LVDS_TP_PCI0_INDEX);
            uint8_t frameType = (lvdsTpPci0 & 0xF0) >> 4;

            if (frameType == LVDS_TP_PCI0_SINGLE_FRAME) {
                uint16_t udsMessageSize = lvdsTpPci0 & 0x0F;
                udsMessageSize <<= 8;
                udsMessageSize |= readData.at(LVDS_TP_PCI1_INDEX);
                if (udsMessageSize > 0 && udsMessageSize <= FIRMWARE_RESPONSE_MSG_UDS_LENGTH_MAX) {
                    std::vector<uint8_t> udsMessage;
                    udsMessage.insert(std::begin(udsMessage),
                                      std::begin(readData) + LVDS_TP_HEADER_SIZE,
                                      std::begin(readData) + LVDS_TP_HEADER_SIZE + udsMessageSize);

                    uint8_t responseSid = udsMessage.at(UDS_SID_INDEX);

                    // Check “ResponsePending”(7Fxx78)
                    if (responseSid == UDS_SID_NEGATIVE_RESPONSE) {
                        uint8_t negativeResponseCode = udsMessage.at(UDS_NRC_INDEX);
                        if (negativeResponseCode == UDS_NRC_RESPONSE_PENDING) {
                            mResponsePendingWaitCounter = UDS_WAIT_RESPONSE_PENDING;
                            mFirmwareResponseMsgHandler.resendFirmwareResponseMessage();
                            break;
                        }
                    }

                    // the response is Not “ResponsePending”
                    std::vector<uint8_t> cmdPayload;
                    cmdPayload.push_back(0x00);
                    cmdPayload.push_back(0x7F);
                    cmdPayload.insert(std::end(cmdPayload), std::begin(udsMessage),
                                      std::end(udsMessage));
                    if (!mCpuComClient.sendCommand(FIRMWARE_RESPONSE_MSG_NOTIFICATION,
                                                   cmdPayload)) {
                        MLOGW(LogFuncId::NRVC,
                              LogId::FirmwareResponseMsg_send_couldntSentResponseMsgToVCPU);
                    }
                    mFirmwareUpdateStateHandler.onFirmwareUpdateCompleted();
                    break;
                }
                else {  // invalid message length
                    sendCpuComNotification(UDS_NRC_RESPONSE_TOO_LONG);
                    break;
                }
            }
            else {  // unexpected frameType
                sendCpuComNotification(UDS_NRC_RESPONSE_TOO_LONG);
                break;
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::FirmwareResponseMsg_send_receivedInvalidData,
                  static_cast<uint8_t>(readData.size()));

            sendCpuComNotification(UDS_NRC_NO_RESPONSE_FROM_SUBNET_COMPONENT);
            break;
        }
    } while (false);

    return status;
}

inline void FirmwareResponseMsg::sendCpuComNotification(const uint8_t responseStatus)
{
    mFirmwareUpdateStateHandler.onFirmwareUpdateCompleted();

    std::vector<uint8_t> cmdPayload;
    cmdPayload.push_back(FIRMWARE_RESPONSE_MSG_TARGET_ECU_CAMERA);
    cmdPayload.push_back(FIRMWARE_RESPONSE_MSG_END_OF_DATA_TRANSMISSION);
    cmdPayload.push_back(UDS_SID_NEGATIVE_RESPONSE);
    cmdPayload.push_back(mRequestServiceId);
    cmdPayload.push_back(responseStatus);
    mCpuComClient.sendCommand(FIRMWARE_RESPONSE_MSG_NOTIFICATION, cmdPayload);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
