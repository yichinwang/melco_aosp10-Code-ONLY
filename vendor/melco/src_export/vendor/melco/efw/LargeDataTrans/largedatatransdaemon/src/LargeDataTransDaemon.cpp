/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransDaemon.h"

#include <linux/spi/spidev.h>
#include <sys/ioctl.h>

#include "Executors.h"
#include "IODevice.h"
#include "Log.h"
#include "ServerSocket.h"
#include "Socket.h"

#include "GPIODevice.h"
#include "LargeDataTransDaemonLogs.h"
#include "Operation.h"
#include "OperationManager.h"
#include "Protocol/CyclRecvStateMachine.h"
#include "Protocol/Protocol.h"
#include "Protocol/SendStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {

using common::FunctionID;
using common::pack;
using common::SingleThreadExecutor;
using common::unpack;
using daemon::LogID;
using impl::CyclRecvStateMachine;
using impl::LargeDataTransMessage;
using impl::LargeDataTransMessageId;
using impl::Protocol;
using impl::SendStateMachine;
using namespace std::placeholders;

namespace {
const char* const kGpioDevicePath = "/sys/devices/platform/vcpu-gpio/spi_req_vtm";
const char* const kSpiDevicePath = "/dev/spidev7.0";

const uint32_t kSpiSpeedHz = 5000000;
const uint32_t kIsSpiOrderLSB = false;

bool configureSPI(int fd)
{
    bool success = true;
    if (ioctl(fd, SPI_IOC_WR_MAX_SPEED_HZ, &kSpiSpeedHz) >= 0) {
        if (kIsSpiOrderLSB) {
            if (ioctl(fd, SPI_IOC_WR_LSB_FIRST, SPI_LSB_FIRST) < 0) {
                success = false;
                MLOGE(FunctionID::largedatatrans_daemon, LogID::SPIConfigLSBFailure, errno);
            }
        }
    }
    else {
        success = false;
        MLOGE(FunctionID::largedatatrans_daemon, LogID::SPIConfigSpeedFailure, errno);
    }
    return success;
}
}  // namespace

LargeDataTransDaemon::LargeDataTransDaemon(std::unique_ptr<MessageServer> messageServer)
    : m_messageServer(std::move(messageServer))
    , m_protocol(std::make_unique<impl::Protocol>(
          cpucom::v2::ICpuCom::create(),
          std::make_unique<impl::GPIODevice>(kGpioDevicePath),
          std::make_unique<common::IODevice>(kSpiDevicePath, configureSPI),
          std::make_unique<SendStateMachine>(),
          std::make_unique<CyclRecvStateMachine>()))
    , m_operationExecutor(std::make_unique<SingleThreadExecutor>())
{
}

LargeDataTransDaemon::~LargeDataTransDaemon() {}

bool LargeDataTransDaemon::start()
{
    bool success = false;
    if (m_protocol->initialize()) {
        if (m_messageServer->initialize(
                std::bind(&LargeDataTransDaemon::onClientConnected, this, _1),
                std::bind(&LargeDataTransDaemon::onClientDisconnected, this, _1))) {
            m_messageServer->setMessageHandler(LargeDataTransMessageId::SendRequest,
                                               &LargeDataTransDaemon::onSendRequest, this);
            m_messageServer->setMessageHandler(LargeDataTransMessageId::CancelSendRequest,
                                               &LargeDataTransDaemon::onCancelSendRequest, this);
            m_messageServer->setMessageHandler(LargeDataTransMessageId::CyclicReceiveStartRequest,
                                               &LargeDataTransDaemon::onCyclRecvStartRequest, this);
            m_messageServer->setMessageHandler(LargeDataTransMessageId::CyclicReceiveStopRequest,
                                               &LargeDataTransDaemon::onCyclRecvStopRequest, this);
            m_messageServer->start();
            success = true;
        }
    }
    return success;
}

void LargeDataTransDaemon::stop() { m_messageServer->stop(); }

void LargeDataTransDaemon::onClientConnected(SessionID sessionID)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonClientConnected, sessionID.toString());
}

void LargeDataTransDaemon::onClientDisconnected(SessionID sessionID)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonClientDisconnected, sessionID.toString());
    m_manager->cancel(sessionID);
}

void LargeDataTransDaemon::onSendRequest(SessionID sessionID,
                                         TransferID transferID,
                                         std::vector<uint8_t> data,
                                         size_t splitSize)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonSendRequest, transferID.command,
          transferID.subcommand, transferID.id.toString(), splitSize);

    if (!m_manager || (!m_manager->hasOperations() && !m_manager->hasQueue())) {
        m_manager =
            std::make_unique<impl::QueuedOperationManager>(*m_protocol, *m_operationExecutor);
    }

    auto operation = std::make_unique<impl::SendOperation>(
        sessionID, transferID, std::move(data), splitSize,
        std::bind(&LargeDataTransDaemon::sendRequestResult, this, sessionID, transferID, _1));
    m_manager->process(std::move(operation));
}

void LargeDataTransDaemon::onCancelSendRequest(SessionID /*sessionID*/, TransferID transferID)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonCancelSendRequest, transferID.command,
          transferID.subcommand, transferID.id.toString());

    if (m_manager) {
        m_manager->cancel(transferID);
    }
}

void LargeDataTransDaemon::onCyclRecvStartRequest(SessionID sessionID,
                                                  TransferID transferID,
                                                  uint32_t dataSize,
                                                  uint16_t interval)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonCyclRecvStartRequest, transferID.command,
          transferID.subcommand, transferID.id.toString(), dataSize, interval);

    if (!m_manager || (!m_manager->hasOperations() && m_manager->hasQueue())) {
        m_manager =
            std::make_unique<impl::SingleOperationManager>(*m_protocol, *m_operationExecutor);
    }

    auto operation = std::make_unique<impl::CyclRecvOperation>(
        sessionID, transferID, dataSize, interval,
        std::bind(&LargeDataTransDaemon::sendRequestResult, this, sessionID, transferID, _1),
        std::bind(&LargeDataTransDaemon::sendCyclRecvData, this, sessionID, transferID, _1, _2));
    m_manager->process(std::move(operation));
}

void LargeDataTransDaemon::onCyclRecvStopRequest(SessionID /*sessionID*/, TransferID transferID)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonCyclRecvStopRequest, transferID.command,
          transferID.subcommand, transferID.id.toString());

    if (m_manager) {
        m_manager->cancel(transferID);
    }
}

void LargeDataTransDaemon::sendRequestResult(SessionID sessionID,
                                             TransferID transferID,
                                             RequestResult result)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonRequestResult, transferID.command,
          transferID.subcommand, transferID.id.toString(), static_cast<uint8_t>(result));
    m_messageServer->sendMessage(sessionID, LargeDataTransMessageId::RequestResult, transferID,
                                 result);
}

void LargeDataTransDaemon::sendCyclRecvData(SessionID sessionID,
                                            TransferID transferID,
                                            std::vector<uint8_t> data,
                                            CyclicReceiveCallbackStatus status)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::DaemonCyclRecvData, transferID.command,
          transferID.subcommand, transferID.id.toString(), static_cast<uint8_t>(status));
    m_messageServer->sendMessage(sessionID, LargeDataTransMessageId::CyclicReceiveData, transferID,
                                 data, status);
}

}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
