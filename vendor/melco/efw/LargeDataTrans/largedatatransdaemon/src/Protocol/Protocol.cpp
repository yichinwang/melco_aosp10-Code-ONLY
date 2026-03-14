/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Protocol.h"
#include "LargeDataTransDaemonLogs.h"

#include <Checksum.h>
#include <IODevice.h>
#include <Log.h>
#include <Message.h>

#include <arpa/inet.h>
#include <chrono>
#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::FunctionID;
using common::IODevice;
using cpucom::v2::ICpuComResponse;
using daemon::LogID;

namespace {
// Time to wait for GPIO to become low after previous transfer
const std::chrono::milliseconds kGpioLowTimeout{10};
}  // namespace

Protocol::Protocol(std::unique_ptr<cpucom::v2::ICpuCom> cpuCom,
                   std::unique_ptr<common::IODevice> gpio,
                   std::unique_ptr<common::IODevice> spi,
                   std::unique_ptr<ISendStateMachine> sendStateMachine,
                   std::unique_ptr<ICyclRecvStateMachine> cyclRecvStateMachine)
    : m_cpuCom{std::move(cpuCom)}
    , m_gpio{std::move(gpio)}
    , m_spi{std::move(spi)}
    , m_sendStateMachine{std::move(sendStateMachine)}
    , m_cyclRecvStateMachine{std::move(cyclRecvStateMachine)}
{
    using std::placeholders::_1;

    // clang-format off
    m_sendStateMachine->addState("start", std::bind(&Protocol::commonDummyState, this, _1));
    m_sendStateMachine->addState("finish", std::bind(&Protocol::commonFinish, this, _1));

    m_sendStateMachine->addState("failure",
                           std::bind(&Protocol::sendSetResult, this, _1, RequestResult::Failed));
    m_sendStateMachine->addState("cancel",
                           std::bind(&Protocol::sendSetResult, this, _1, RequestResult::Canceled));
    m_sendStateMachine->addState("success",
                           std::bind(&Protocol::sendSetResult, this, _1, RequestResult::Succeeded));

    m_sendStateMachine->addState("cpuComRequest",
                           std::bind(&Protocol::sendCpuComRequest, this, _1));
    m_sendStateMachine->addState("cpuComPeekResult",
                           std::bind(&Protocol::sendCpuComCheckResult, this, _1,
                                     kTimeoutImmediate));
    m_sendStateMachine->addState("gpioFirstWait",
                           std::bind(&Protocol::commonGpioWait, this, _1, kTimeout1));
    m_sendStateMachine->addState("gpioWait",
                           std::bind(&Protocol::commonGpioWait, this, _1, kTimeout3));
    m_sendStateMachine->addState("spiSendData",
                           std::bind(&Protocol::sendSpiSendData, this, _1));
    m_sendStateMachine->addState("cpuComCheckResult",
                           std::bind(&Protocol::sendCpuComCheckResult, this, _1, kTimeout4));
    m_sendStateMachine->addState("checkIfFinished",
                           std::bind(&Protocol::sendCheckIfFinished, this, _1));
    m_sendStateMachine->addState("checkIfCanceled",
                           std::bind(&Protocol::sendCheckIfCanceled, this, _1));

    m_sendStateMachine->setInitialState("start");
    m_sendStateMachine->setFinalState("finish");

    m_sendStateMachine->addTransition("start", Event::Success, "cpuComRequest");
    m_sendStateMachine->addTransition("failure", Event::Success, "finish");
    m_sendStateMachine->addTransition("cancel", Event::Success, "finish");
    m_sendStateMachine->addTransition("success", Event::Success, "finish");

    m_sendStateMachine->addTransition("cpuComRequest", Event::Success, "gpioFirstWait");

    m_sendStateMachine->addTransition("gpioFirstWait", Event::Success, "cpuComPeekResult");
    m_sendStateMachine->addTransition("gpioFirstWait", Event::Failure, "failure");

    m_sendStateMachine->addTransition("cpuComPeekResult", Event::Success, "checkIfCanceled");
    m_sendStateMachine->addTransition("cpuComPeekResult", Event::Failure, "failure");
    m_sendStateMachine->addTransition("cpuComPeekResult", Event::Timeout, "checkIfCanceled");

    m_sendStateMachine->addTransition("checkIfCanceled", Event::Success, "cancel");
    m_sendStateMachine->addTransition("checkIfCanceled", Event::Failure, "spiSendData");

    m_sendStateMachine->addTransition("spiSendData", Event::Success, "checkIfFinished");
    m_sendStateMachine->addTransition("spiSendData", Event::Failure, "failure");

    m_sendStateMachine->addTransition("checkIfFinished", Event::Success, "cpuComCheckResult");
    m_sendStateMachine->addTransition("checkIfFinished", Event::Failure, "gpioWait");

    m_sendStateMachine->addTransition("gpioWait", Event::Success, "cpuComPeekResult");
    m_sendStateMachine->addTransition("gpioWait", Event::Failure, "failure");

    m_sendStateMachine->addTransition("cpuComCheckResult", Event::Success, "success");
    m_sendStateMachine->addTransition("cpuComCheckResult", Event::Failure, "failure");
    m_sendStateMachine->addTransition("cpuComCheckResult", Event::Timeout, "failure");

    // Cyclic receive
    m_cyclRecvStateMachine->addState("start", std::bind(&Protocol::commonDummyState, this, _1));
    m_cyclRecvStateMachine->addState("finish", std::bind(&Protocol::commonFinish, this, _1));

    m_cyclRecvStateMachine->addState("startSuccess",
                               std::bind(&Protocol::cyclRecvSendResult, this, _1,
                                         RequestResult::Succeeded));
    m_cyclRecvStateMachine->addState("startFailure",
                               std::bind(&Protocol::cyclRecvSendResult, this, _1,
                                         RequestResult::Failed));
    m_cyclRecvStateMachine->addState("transferSuccess",
                               std::bind(&Protocol::cyclRecvSendStatus, this, _1,
                                         CyclicReceiveCallbackStatus::Succeeded));
    m_cyclRecvStateMachine->addState("transferFailure",
                               std::bind(&Protocol::cyclRecvSendStatus, this, _1,
                                         CyclicReceiveCallbackStatus::Failed));
    m_cyclRecvStateMachine->addState("transferStopped",
                               std::bind(&Protocol::cyclRecvSendStatus, this, _1,
                                         CyclicReceiveCallbackStatus::Stopped));

    m_cyclRecvStateMachine->addState("cpuComStartRequest",
                               std::bind(&Protocol::cyclRecvCpuComStartRequest, this, _1));
    m_cyclRecvStateMachine->addState("cpuComStartErrorCheck",
                               std::bind(&Protocol::commonCpuComCheckResult, this, _1,
                                         kTimeoutImmediate));
    m_cyclRecvStateMachine->addState("cpuComTransferErrorCheck",
                               std::bind(&Protocol::commonCpuComCheckResult, this, _1,
                                         kTimeoutImmediate));
    m_cyclRecvStateMachine->addState("cpuComStopRequest",
                               std::bind(&Protocol::cyclRecvCpuComStopRequest, this, _1));

    m_cyclRecvStateMachine->addState("gpioFirstWait",
                               std::bind(&Protocol::commonGpioWait, this, _1, kTimeout1));
    m_cyclRecvStateMachine->addState("gpioWait",
                               std::bind(&Protocol::cyclRecvGpioWait, this, _1));
    m_cyclRecvStateMachine->addState("spiRecvData",
                               std::bind(&Protocol::cyclRecvSpiRecvData, this, _1));
    m_cyclRecvStateMachine->addState("checkData",
                               std::bind(&Protocol::cyclRecvCheckData, this, _1));
    m_cyclRecvStateMachine->addState("checkIfStopped",
                               std::bind(&Protocol::cyclRecvCheckIfStopped, this, _1));

    m_cyclRecvStateMachine->setInitialState("start");
    m_cyclRecvStateMachine->setFinalState("finish");

    m_cyclRecvStateMachine->addTransition("start", Event::Success, "cpuComStartRequest");

    m_cyclRecvStateMachine->addTransition("startFailure", Event::Success, "finish");
    m_cyclRecvStateMachine->addTransition("startSuccess", Event::Success, "spiRecvData");

    m_cyclRecvStateMachine->addTransition("transferSuccess", Event::Success, "gpioWait");
    m_cyclRecvStateMachine->addTransition("transferFailure", Event::Success, "finish");
    m_cyclRecvStateMachine->addTransition("transferStopped", Event::Success, "cpuComStopRequest");

    m_cyclRecvStateMachine->addTransition("cpuComStartRequest", Event::Success, "gpioFirstWait");

    m_cyclRecvStateMachine->addTransition("gpioFirstWait", Event::Success, "cpuComStartErrorCheck");
    m_cyclRecvStateMachine->addTransition("gpioFirstWait", Event::Failure, "startFailure");

    // Success = error received, Timeout = no error
    m_cyclRecvStateMachine->addTransition("cpuComStartErrorCheck", Event::Success, "startFailure");
    m_cyclRecvStateMachine->addTransition("cpuComStartErrorCheck", Event::Timeout, "startSuccess");
    m_cyclRecvStateMachine->addTransition("cpuComStartErrorCheck", Event::Failure, "startFailure");

    m_cyclRecvStateMachine->addTransition("spiRecvData", Event::Success, "checkIfStopped");
    m_cyclRecvStateMachine->addTransition("spiRecvData", Event::Failure, "transferFailure");

    m_cyclRecvStateMachine->addTransition("checkIfStopped", Event::Success, "transferStopped");
    m_cyclRecvStateMachine->addTransition("checkIfStopped", Event::Failure, "checkData");

    m_cyclRecvStateMachine->addTransition("checkData", Event::Success, "transferSuccess");
    m_cyclRecvStateMachine->addTransition("checkData", Event::Failure, "gpioWait");

    m_cyclRecvStateMachine->addTransition("gpioWait", Event::Success, "cpuComTransferErrorCheck");
    m_cyclRecvStateMachine->addTransition("gpioWait", Event::Failure, "transferFailure");

    // Success = error received, Timeout = no error
    m_cyclRecvStateMachine->addTransition("cpuComTransferErrorCheck", Event::Success, "transferFailure");
    m_cyclRecvStateMachine->addTransition("cpuComTransferErrorCheck", Event::Timeout, "spiRecvData");
    m_cyclRecvStateMachine->addTransition("cpuComTransferErrorCheck", Event::Failure, "transferFailure");

    m_cyclRecvStateMachine->addTransition("cpuComStopRequest", Event::Success, "finish");
    // clang-format on
}

bool Protocol::initialize()
{
    using namespace std::placeholders;

    bool success = false;
    if (m_gpio->open(IODevice::OpenMode::ReadOnly)) {
        MLOGD(FunctionID::largedatatrans_daemon, LogID::GPIOOpenSuccess);
        if (m_spi->open(IODevice::OpenMode::ReadWrite)) {
            MLOGD(FunctionID::largedatatrans_daemon, LogID::SPIOpenSuccess);
            if (m_cpuCom->initialize(std::bind(&Protocol::onCpuComCommandError, this, _1, _2),
                                     std::bind(&Protocol::onCpuComConnectionClosed, this))) {
                MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComInitSuccess);
                if (m_cpuCom->connect()) {
                    MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComConnectSuccess);
                    success = true;
                }
                else {
                    MLOGE(FunctionID::largedatatrans_daemon, LogID::CpuComConnectFailure);
                }
            }
            else {
                MLOGE(FunctionID::largedatatrans_daemon, LogID::CpuComInitFailure);
            }
        }
        else {
            MLOGE(FunctionID::largedatatrans_daemon, LogID::SPIOpenFailure, errno);
        }
    }
    else {
        MLOGE(FunctionID::largedatatrans_daemon, LogID::GPIOOpenFailure, errno);
    }
    return success;
}

RequestResult Protocol::send(TransferID transferID, std::vector<uint8_t> data, size_t splitSize)
{
    SendContext context(std::move(transferID), std::move(data), splitSize);
    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolSendStart, context.mData.size(),
          context.mSplitSize);
    m_cancelSend = false;
    m_sendStateMachine->run(context);
    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolSendFinish);
    return context.mResult;
}

void Protocol::cancelSend() { m_cancelSend = true; }

void Protocol::cyclicReceiveStart(TransferID transferID,
                                  size_t dataSize,
                                  std::chrono::milliseconds interval,
                                  CyclRecvResultCallback resultCallback,
                                  CyclRecvDataCallback dataCallback)
{
    CyclRecvContext context(std::move(transferID), dataSize, interval, std::move(resultCallback),
                            std::move(dataCallback));
    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolCyclRecvStart, dataSize,
          static_cast<uint16_t>(interval.count()));
    m_cyclRecvStop = false;
    m_cyclRecvStateMachine->run(context);
    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolCyclRecvFinish);
}

void Protocol::cyclicReceiveStop() { m_cyclRecvStop = true; }

void Protocol::onCpuComCommandError(common::CpuCommand command, int errorCode)
{
    MLOGW(FunctionID::largedatatrans_daemon, LogID::CpuComCommandError, command.first,
          command.second, errorCode);
}

// LCOV_EXCL_START
void Protocol::onCpuComConnectionClosed() {}
// LCOV_EXCL_STOP

Event Protocol::commonDummyState(CommonContext&) { return Event::Success; }

Event Protocol::commonCpuComRequest(CommonContext& context,
                                    common::CpuCommand requestCommand,
                                    common::CpuCommand resultCommand,
                                    const std::vector<uint8_t>& data)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComRequest, requestCommand.first,
          requestCommand.second);
    context.mCpuComResponse = m_cpuCom->request(requestCommand, data, resultCommand);
    return Event::Success;
}

Event Protocol::commonCpuComCheckResult(CommonContext& context, std::chrono::milliseconds timeout)
{
    Event result = Event::Failure;
    if (context.mCpuComResult) {
        result = Event::Success;
    }
    else {
        if (context.mCpuComResponse->wait_for(timeout) == std::future_status::ready) {
            auto commandResult = context.mCpuComResponse->data();
            if (!commandResult.empty()) {
                context.mNullCpuComData = false;
                context.mCpuComResult = std::make_unique<uint8_t>();
                common::unpack(commandResult, *context.mCpuComResult);
                MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComResponse,
                      static_cast<uint8_t>(*context.mCpuComResult));
                result = Event::Success;
            }
            else {
                MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComResponseEmpty);
                context.mNullCpuComData = true;
            }
        }
        else {
            result = Event::Timeout;
        }
    }

    return result;
}

Event Protocol::commonGpioWait(CommonContext&, std::chrono::milliseconds timeout)
{
    Event result = Event::Failure;
    uint8_t state = 0;
    std::this_thread::sleep_for(kGpioLowTimeout);
    auto ioResult = m_gpio->read(&state, timeout);
    while (ioResult == IODevice::Result::Success && state != '1') {
        ioResult = m_gpio->poll(timeout);
        if (ioResult == IODevice::Result::Success) {
            ioResult = m_gpio->read(&state, timeout);
        }
    }

    if (ioResult == IODevice::Result::Success) {
        result = Event::Success;
    }
    else {
        MLOGW(FunctionID::largedatatrans_daemon, LogID::GPIOWaitFailure,
              static_cast<uint32_t>(ioResult));
    }

    return result;
}

Event Protocol::commonFinish(CommonContext& context)
{
    if (!context.mCpuComResult && !context.mNullCpuComData) {
        commonCpuComCheckResult(context, kTimeout4);
    }
    return Event::Success;
}

Event Protocol::sendCpuComRequest(SendContext& context)
{
    auto data = common::pack(context.mTransferID.command, context.mTransferID.subcommand,
                             htonl(context.mData.size()), htons(context.mSplitSize));
    return commonCpuComRequest(context, kSendRequestCommand, kSendResultCommand, data);
}

Event Protocol::sendCpuComCheckResult(SendContext& context, std::chrono::milliseconds timeout)
{
    Event result = commonCpuComCheckResult(context, timeout);
    if (result == Event::Success) {
        if (*context.mCpuComResult != static_cast<uint8_t>(CpuComSendResult::Success)) {
            result = Event::Failure;
        }
    }
    return result;
}

Event Protocol::sendSpiSendData(SendContext& context)
{
    Event result = Event::Failure;

    auto chunk = context.getNextDataChunk();
    uint8_t checksum = common::checksum(chunk.mBegin, chunk.mEnd);
    size_t writeSize = chunk.mEnd - chunk.mBegin;
    auto writeResult = m_spi->write(&*chunk.mBegin, writeSize);
    if (writeResult.first == IODevice::Result::Success && writeResult.second == writeSize) {
        writeSize = sizeof(checksum);
        writeResult = m_spi->write(&checksum, sizeof(checksum));
        if (writeResult.first == IODevice::Result::Success && writeResult.second == writeSize) {
            MLOGD(FunctionID::largedatatrans_daemon, LogID::SPISendSuccess,
                  std::distance(context.mData.begin(), chunk.mEnd), context.mData.size());
            result = Event::Success;
        }
        else {
            MLOGW(FunctionID::largedatatrans_daemon, LogID::SPISendFailure, errno);
        }
    }
    else {
        MLOGW(FunctionID::largedatatrans_daemon, LogID::SPISendFailure, errno);
    }
    return result;
}

Event Protocol::sendCheckIfFinished(SendContext& context)
{
    return context.hasNextDataChunk() ? Event::Failure : Event::Success;
}

Event Protocol::sendCheckIfCanceled(SendContext&)
{
    return m_cancelSend ? Event::Success : Event::Failure;
}

Event Protocol::sendSetResult(SendContext& context, RequestResult result)
{
    context.mResult = result;
    return Event::Success;
}

Event Protocol::cyclRecvSendResult(CyclRecvContext& context, RequestResult result)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolCyclRecvStartResult,
          static_cast<uint8_t>(result));
    context.mResultCallback(result);
    return Event::Success;
}

Event Protocol::cyclRecvSendStatus(CyclRecvContext& context, CyclicReceiveCallbackStatus status)
{
    if (status != CyclicReceiveCallbackStatus::Succeeded) {
        context.mData.clear();
    }

    MLOGD(FunctionID::largedatatrans_daemon, LogID::ProtocolCyclRecvStatus,
          static_cast<uint8_t>(status));
    context.mDataCallback(context.mData, status);
    return Event::Success;
}

Event Protocol::cyclRecvCpuComStartRequest(CyclRecvContext& context)
{
    auto data = common::pack(context.mTransferID.command, context.mTransferID.subcommand,
                             htonl(context.mDataSize), htons(context.mInterval.count()));
    return commonCpuComRequest(context, kCyclicRecvRequestCommand, kCyclicRecvErrorCommand, data);
}

Event Protocol::cyclRecvGpioWait(CyclRecvContext& context)
{
    return commonGpioWait(
        context, std::chrono::milliseconds(llround(context.mInterval.count() * kTimeout5Factor)));
}

Event Protocol::cyclRecvSpiRecvData(CyclRecvContext& context)
{
    Event result = Event::Success;
    size_t totalSize = context.mDataSize + 1;
    context.mData.resize(totalSize);

    size_t bytesRead = 0;
    while (bytesRead < totalSize) {
        auto readResult =
            m_spi->read(context.mData.data() + bytesRead, totalSize - bytesRead, kTimeout2);
        if (readResult.first == IODevice::Result::Success) {
            bytesRead += readResult.second;
            MLOGD(FunctionID::largedatatrans_daemon, LogID::SPIRecvSuccess, bytesRead, totalSize);
        }
        else {
            result = Event::Failure;
            MLOGW(FunctionID::largedatatrans_daemon, LogID::SPIRecvFailure,
                  static_cast<uint32_t>(readResult.first), errno);
            break;
        }
    }
    return result;
}

Event Protocol::cyclRecvCheckData(CyclRecvContext& context)
{
    Event result = Event::Failure;
    uint8_t actualChecksum = context.mData.back();
    context.mData.pop_back();
    uint8_t expectedChecksum = common::checksum(context.mData.begin(), context.mData.end());
    if (actualChecksum == expectedChecksum) {
        result = Event::Success;
    }
    else {
        MLOGW(FunctionID::largedatatrans_daemon, LogID::ProtocolCyclRecvInvalidChecksum,
              expectedChecksum, actualChecksum);
    }
    return result;
}

Event Protocol::cyclRecvCpuComStopRequest(CyclRecvContext& context)
{
    MLOGD(FunctionID::largedatatrans_daemon, LogID::CpuComRequest, kCyclicRecvStopCommand.first,
          kCyclicRecvStopCommand.second);
    auto data = common::pack(context.mTransferID.command, context.mTransferID.subcommand);
    m_cpuCom->send(kCyclicRecvStopCommand, data);
    return Event::Success;
}

Event Protocol::cyclRecvCheckIfStopped(CyclRecvContext&)
{
    return m_cyclRecvStop ? Event::Success : Event::Failure;
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
