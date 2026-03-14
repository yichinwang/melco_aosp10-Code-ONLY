/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "protocol_handler.h"
#include "DcsdLog.h"
#include "IVehicleConfigReader.h"
#include "debug_logger.h"
#include <fcntl.h>
#include <linux/i2c-dev.h>
#include <linux/i2c.h>
#include <linux/limits.h>
#include <sys/ioctl.h>

#include <iomanip>
#include <map>
#include <sstream>

#ifndef IGNORE_CRC
#include "crc16.h"
#endif

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

constexpr uint32_t VERSION_POLL_TIMEOUT_MS = 1000;
constexpr uint32_t VERSION_POLL_STR_DELAY_MS = 1200;
constexpr uint32_t VERSION_POLL_MSG_ERR_DELAY_MS = 100;
constexpr uint32_t MAX_RETRY_COUNT = 10;
const std::string VEHICLE_MODEL = "VEHICLE_MODEL";

ProtocolHandler::ProtocolHandler(IWaitWrapper& waitWrapper,
                                 IMutexWrapper& mutexWrapper,
                                 const Callback& callback,
                                 DataHandler& handler,
                                 IDevinfoUpdater& updater,
                                 std::unique_ptr<vehicleconfig::IVehicleConfigReader> configReader)
    : waitWrapper_{waitWrapper}
    , mutexWrapper_{mutexWrapper}
    , i2cHandler_{handler}
    , exception_{"ProtocolHandler -> "}
    , notify_{callback}
    , updater_{updater}
    , libVehicleConfigReader_(std::move(configReader))
    , resumeHandled_{true}
    , vpdState_{EVpdState::APP_START_NA}
{
}

void ProtocolHandler::init()
{
    initVersionData();
    initDescriptor();
    MLOGI(id, DcsdEventReaderProtocolHandlerDetectVersionDataSuccess, versionData_.getDcsdType(),
          versionData_.getVersionMajor(), versionData_.getVersionMinor(),
          versionData_.getVersionPatch(), versionData_.getTouchPoints(), descData_.getName());
    LOGI("Detected: %s, type: %u, version (hex): %x.%x.%x, touch points: %u", descData_.getName(),
         versionData_.getDcsdType(), versionData_.getVersionMajor(), versionData_.getVersionMinor(),
         versionData_.getVersionPatch(), versionData_.getTouchPoints());

    if (descData_.getProtocol() == DCSD_PROTOCOL_V2P8 && versionData_.getVersionMajor() != 0x01) {
        descData_.setProtocol(DCSD_PROTOCOL_V2P9);
    }
}

int ProtocolHandler::handleEvent()
{
    static constexpr uint16_t MESSAGE_ID_LENGTH = sizeof(MessageType);
    static constexpr size_t MESSAGE_BODY_OFFSET = MESSAGE_ID_LENGTH;
    MessageType msgType;
    uint16_t msgLength;
    std::tie(msgType, msgLength) = getMsgProperties(getEventType());
    if (msgType != MSG_TYPE_INVALID) {
        DynByteBuf buf(msgLength + MESSAGE_ID_LENGTH);
        buf[0] = msgType;
        int retval = i2cHandler_.readMessage(msgType, &buf[MESSAGE_BODY_OFFSET], msgLength);
        if (retval >= 0) {
            if (checkCrc(&buf[MESSAGE_BODY_OFFSET], msgLength)) {
                notify_(buf);
                return 0;
            }
            else {
                MLOGW(id, DcsdEventReaderProtocolHandlerInvalidCrcForMessageType,
                      static_cast<uint8_t>(msgType));
                LOGE("Invalid CRC for message type %d", msgType);
                return -EIO;
            }
        }
        else {
            MLOGW(id, DcsdEventReaderProtocolHandlerFailedToReadMessageType,
                  static_cast<uint8_t>(msgType));
            LOGE("Failed to read message type %d", msgType);
            return retval;
        }
    }
    else {
        MLOGW(id, DcsdEventReaderProtocolHandlerFailedToGetMessageType);
        LOGE("Failed to get message type");
        return -1;
    }
}

ProtocolHandler::MessageProperty ProtocolHandler::getMsgProperties(IntType eventType)
{
    MessageType type{};
    uint8_t msgLength{};
    switch (eventType) {
    case INT_TYPE_TOUCH:
        std::tie(type, msgLength) = getTouchMessageProperties();
        break;
    case INT_TYPE_BUTTON:
        type = MSG_TYPE_BUTTON_CTRL;
        msgLength = MSG_LEN_BUTTON_CTRL;
        break;
    case INT_TYPE_KNOB:
        type = MSG_TYPE_KNOB_CTRL;
        msgLength = MSG_LEN_KNOB_CTRL;
        break;
    default:
        type = MSG_TYPE_INVALID;
    }

    return {type, msgLength};
}

ProtocolHandler::MessageProperty ProtocolHandler::getTouchMessageProperties()
{
    MessageType type;
    uint8_t msgLength{};
    switch (getDescriptor().getDcsdType()) {
    case DCSD84_NOMT:
        type = MSG_TYPE_TOUCH_LITE;
        msgLength = MSG_LEN_TOUCH_LITE;
        break;
    case DCSD_8_4P_MT:
        type = MSG_TYPE_MT2_10BIT;
        msgLength = MSG_LEN_MT2_10BIT;
        break;
    case DCSD_12_0P_MT:
        type = MSG_TYPE_MT2_11BIT;
        msgLength = MSG_LEN_MT2_11BIT;
        break;
    case DCSD_8_4L_MT:
    case DCSD_10_1L_MT:
    case DCSD_10_1L_MT_CC:
    case DCSD_12_0L_MT_CC:
    case DCSD_7_0L_MT_CL:
    case DCSD_7_0L_MT:
    case DCSD_10_25L_MT:
    case DCSD_12_3L_MT:
    case DCSD_10_1P_MT:
    case DCSD_12P_MT:
    case DCSD_10_0P_MT:
        type = MSG_TYPE_MT5_11BIT;
        if (getDescriptor().getProtocol() == DCSD_PROTOCOL_V2P8) {
            msgLength = MSG_LEN_MT5_11BIT_V2P8;
        }
        else {
            msgLength = MSG_LEN_MT5_11BIT_V2P9;
        }
        break;
    default:
        type = MSG_TYPE_INVALID;
    }
    return {type, msgLength};
}

const DcsdDescriptor& ProtocolHandler::getDescriptor() const { return descData_; }

const DcsdVersion& ProtocolHandler::getVersion() const { return versionData_; }

ProtocolCase ProtocolHandler::getProtocolCase()
{
    ProtocolCase protocolCase;
    switch (getDescriptor().getDcsdType()) {
    case DCSD84_NOMT:
        protocolCase = PROTOCOL_CASE_RADIO_SLAVE_DCSD_MASTER;
        break;
    case DCSD_8_4P_MT:
    case DCSD_8_4L_MT:
    case DCSD_10_1L_MT:
    case DCSD_10_1L_MT_CC:
    case DCSD_12_0P_MT:
    case DCSD_12_0L_MT_CC:
    case DCSD_7_0L_MT:
    case DCSD_10_25L_MT:
    case DCSD_12_3L_MT:
    case DCSD_10_1P_MT:
    case DCSD_12P_MT:
    case DCSD_10_0P_MT:
        protocolCase = PROTOCOL_CASE_RADIO_MASTER_DCSD_SLAVE;
        break;
    case DCSD_7_0L_MT_CL:
        protocolCase = PROTOCOL_CASE_RADIO_MASTER_DCSD_SLAVE_WO_CAN;
        break;
    default:
        protocolCase = PROTOCOL_CASE_INVALID;
    }
    return protocolCase;
}

IntType ProtocolHandler::getEventType()
{
    IntType result;
    switch (getProtocolCase()) {
    case PROTOCOL_CASE_RADIO_SLAVE_DCSD_MASTER:
    case PROTOCOL_CASE_RADIO_MASTER_DCSD_SLAVE:
        result = INT_TYPE_TOUCH;
        break;
    case PROTOCOL_CASE_RADIO_MASTER_DCSD_SLAVE_WO_CAN: {
        result = readEventType();
        break;
    }
    default:
        result = INT_TYPE_INVALID;
    }
    return result;
}

IntType ProtocolHandler::readEventType()
{
    IntType result = INT_TYPE_INVALID;
    LOGI("Read event type.");
    ByteBuf<MSG_LEN_INT_TYPE> msg{};
    int ret = i2cHandler_.readMessage(MSG_TYPE_INT_TYPE, msg.data(), msg.size());
    if (ret >= 0) {
        if (checkCrc(msg)) {
            result = static_cast<IntType>(msg[0]);
        }
        else {
            MLOGW(id, DcsdEventReaderProtocolHandlerInvalidCrcForEventType);
            LOGE("Invalid CRC for EventType message");
        }
    }
    else {
        MLOGW(id, DcsdEventReaderProtocolHandlerFailedToReadEventType);
        LOGE("Failed to read EventType");
    }
    return result;
}

bool ProtocolHandler::checkCrc(const uint8_t* buf, uint16_t len)
{
#ifndef IGNORE_CRC
    static constexpr size_t CRC_LENGTH = sizeof(uint16_t);
    static constexpr uint16_t CRC_INIT = 0xFFFF;
    static Crc16 crcCalc{CRC_INIT};
    uint16_t evaluatedCrc;

    uint16_t payloadLength = len - CRC_LENGTH;
    try {
        evaluatedCrc = crcCalc(buf, payloadLength);
    }
    catch (std::invalid_argument const& ex) {
        MLOGW(id, DcsdEventReaderProtocolHandlerIncorrectCrcFullMsg, ex.what());
        LOGE("CRC error, msg: %s", ex.what());
        return false;
    }

    uint16_t crcMsbIndex = payloadLength;
    uint16_t crcLsbIndex = payloadLength + 1;
    if (crcMsbIndex >= len || crcLsbIndex >= len) {
        return false;
    }
    uint16_t payloadCrc = static_cast<uint16_t>(buf[crcMsbIndex] << 8 | buf[crcLsbIndex]);
    bool correct = (evaluatedCrc == payloadCrc);
    if (!correct) {
        std::ostringstream os;
        for (int i = 0; i < len; ++i) {
            os << std::hex << std::setw(3) << (int)buf[i];
        }
        MLOGW(id, DcsdEventReaderProtocolHandlerIncorrectCrc, payloadCrc, evaluatedCrc);
        MLOGW(id, DcsdEventReaderProtocolHandlerIncorrectCrcFullMsg, os.str());
        LOGE("CRC is incorrect, %04x != %04x", payloadCrc, evaluatedCrc);
        LOGE("CRC error, msg: %s", os.str().c_str());
    }
    return correct;
#else
    (void)buf;
    (void)len;
    return true;
#endif
}

void ProtocolHandler::onSystemStateChange(EVpdState vpdState)
{
    std::lock_guard<std::mutex> lock{vpdMutex_};
    vpdState_ = vpdState;
    if (vpdState_ == EVpdState::APP_RESUME) {
        resumeHandled_ = false;
    }
    vpdCondVar_.notify_all();
}

void ProtocolHandler::initVersionData()
{
    DynByteBuf msg(DcsdVersion::getMessageLength());
    int retries = 0;
    int retries_msg = 0;
    while (true) {
        std::unique_lock<std::mutex> lock{vpdMutex_};
        waitWrapper_.wait(vpdCondVar_, lock, [this] { return vpdState_ != EVpdState::APP_STOP; });

        if (!resumeHandled_) {
            MLOGI(id, DcsdEventReaderProtocolHandlerDelayAfterResume);
            mutexWrapper_.unlockUnique(lock);
            waitWrapper_.sleepForMs(VERSION_POLL_STR_DELAY_MS);
            mutexWrapper_.lockUnique(lock);
            resumeHandled_ = true;
        }

        int ret = i2cHandler_.readMessage(MSG_TYPE_VERSION_DATA, msg.data(),
                                          DcsdVersion::getMessageLength());
        if (ret >= 0) {
            if (!checkCrc(msg.data(), DcsdVersion::getMessageLength())) {
                MLOGW(id, DcsdEventReaderProtocolHandlerInvalidCrcForVersion);
                LOGE("Invalid CRC for version message");
            }
            else {
                if (msg.data()[MSG_VD_ERROR_STATUS] != STATUS_NO_ERROR) {
                    MLOGW(id, DcsdVersionIncorrectMsgProtoHandler,
                          std::to_string(msg.data()[MSG_VD_ERROR_STATUS]).c_str());
                    if (retries_msg < MAX_RETRY_COUNT) {
                        retries_msg++;
                        if (retries_msg == MAX_RETRY_COUNT) {
                            MLOGW(id, DcsdVersionIncorrectMsgProtoHandlerRetriesExc);
                            break;
                        }
                    }
                    waitWrapper_.sleepForMs(VERSION_POLL_MSG_ERR_DELAY_MS);
                    continue;
                }
                break;
            }
        }
        else {
            MLOGW(id, DcsdEventReaderProtocolHandlerFailedToReadVersion);
            LOGE("Failed to read version data");
        }

        if (retries < MAX_RETRY_COUNT) {
            retries++;
            if (retries == MAX_RETRY_COUNT) {
                MLOGE(id, DcsdEventReaderProtocolHandlerMaxRetriesExceeded);
                LOGE("Failed to read version data. Max retires exceeded.");
                std::string currentModel;
                libVehicleConfigReader_->getString(VEHICLE_MODEL, currentModel);
                if (currentModel == "-") {
                    MLOGI(id, DcsdEventReaderProtocolHandlerClearDevinfo);
                    LOGI("Clearing me-devinfo");
                    updater_.clearDevinfo();
                }
                else {
                    MLOGI(id, DcsdEventReaderProtocolHandlerSkipWriteMeDevinfo);
                }
            }
        }

        mutexWrapper_.unlockUnique(lock);
        MLOGI(id, DcsdEventReaderProtocolHandlerWaitBeforeNextVersionPoll);
        LOGI("Waiting one second before next poll for version data");
        waitWrapper_.sleepForMs(VERSION_POLL_TIMEOUT_MS);
    }
    versionData_ = DcsdVersion{msg.data()};
    updater_.setDisplayResolutionAndAngle(versionData_.getDcsdType());
    msg.insert(msg.begin(), MSG_TYPE_VERSION_DATA);
    try {
        notify_(msg);
    }
    catch (const std::bad_function_call& e) {
        LOGE("Callback/notify exception, msg: %s", e.what());
    }
}

void ProtocolHandler::initDescriptor()
{
    const DcsdDescriptor* desc = DcsdDescriptor::getDescriptor(versionData_.getDcsdType());
    if (!desc) {
        throw exception_("Unsupported DCSD type %d", versionData_.getDcsdType());
    }
    descData_ = *desc;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
