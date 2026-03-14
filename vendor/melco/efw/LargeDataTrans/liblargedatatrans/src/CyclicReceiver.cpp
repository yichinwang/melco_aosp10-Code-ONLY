/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicReceiver.h"

#include "Internal.h"
#include "LargeDataTransMessage.h"
#include "Log.h"
#include "Socket.h"
#include "libLargeDataTrans.h"

#include <poll.h>
#include <sys/eventfd.h>
#include <unistd.h>
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::FunctionID;

CyclicReceiver::CyclicReceiver(std::unique_ptr<common::Socket> socket,
                               std::shared_ptr<common::IExecutor> callbackExecutor,
                               std::unique_ptr<IDataPacker> dataPacker,
                               std::unique_ptr<ILargeDataTransMessageParser> msgParser)
    : m_socket(std::move(socket))
    , m_callbackExecutor(std::move(callbackExecutor))
    , m_dataPacker{std::move(dataPacker)}
    , m_msgParser{std::move(msgParser)}
    , m_stopEvent(-1)
    , m_state(State::Created)
{
}

CyclicReceiver::~CyclicReceiver()
{
    stopMessageThread();
    if (m_messageThread.joinable()) {
        m_messageThread.join();
    }
    ::close(m_stopEvent);
}

bool CyclicReceiver::isFinished() const { return m_state == State::Finished; }

std::future<RequestResult> CyclicReceiver::start(const TransferID& transferID,
                                                 CyclicReceiveCallback callback,
                                                 uint32_t dataSize,
                                                 std::chrono::milliseconds interval)
{
    if (initialize()) {
        LargeDataTransMessage message(
            LargeDataTransMessageId::CyclicReceiveStartRequest,
            m_dataPacker->pack(transferID, dataSize, static_cast<uint16_t>(interval.count())));
        m_socket->write(message.serialize());
        m_transferID = transferID;
        m_callback = std::move(callback);
        startMessageThread();
    }
    else {
        m_requestResult.set_value(RequestResult::Failed);
        m_state = State::Finished;
    }

    return m_requestResult.get_future();
}

void CyclicReceiver::stop(const TransferID& transferID)
{
    if (transferID == m_transferID) {
        LargeDataTransMessage message(LargeDataTransMessageId::CyclicReceiveStopRequest,
                                      m_dataPacker->pack(m_transferID));
        m_socket->write(message.serialize());
    }
}

bool CyclicReceiver::initialize()
{
    bool success = false;
    if (m_socket->connect(kLargeDataTransferSocketName)) {
        MLOGD(FunctionID::largedatatrans_lib, LogID::SocketConnectSuccess);
        m_stopEvent = eventfd(0, 0);
        // LCOV_EXCL_START - eventfd() is an external dependency
        if (m_stopEvent != -1) {
            success = true;
        }
        // LCOV_EXCL_STOP
    }
    else {
        MLOGW(FunctionID::largedatatrans_lib, LogID::SocketConnectFailure, errno);
    }
    return success;
}

void CyclicReceiver::startMessageThread()
{
    m_messageThread = std::thread(&CyclicReceiver::messageThreadFunction, this);
}

void CyclicReceiver::stopMessageThread()
{
    uint64_t stopFlag = 1;
    static_cast<void>(::write(m_stopEvent, &stopFlag, sizeof(stopFlag)));
}

void CyclicReceiver::messageThreadFunction()
{
    // LCOV_EXCL_START - poll() is an external dependency
    pollfd fds[] = {{m_socket->getFileDescriptor(), POLLIN, 0}, {m_stopEvent, POLLIN, 0}};

    while (true) {
        int count = poll(fds, sizeof(fds) / sizeof(*fds), -1);
        if (count > 0) {
            if (fds[0].revents & POLLIN) {
                onReadyReadFromDaemon();
            }

            if (fds[1].revents & POLLIN) {
                break;
            }
        }
        else {
            break;
        }
    }
    // LCOV_EXCL_STOP
}

void CyclicReceiver::onReadyReadFromDaemon()
{
    std::vector<uint8_t> data = m_socket->readAll();
    if (!data.empty()) {
        std::vector<LargeDataTransMessage> messages = m_msgParser->parse(data);
        for (auto&& message : messages) {
            switch (message.type()) {
            case LargeDataTransMessageId::RequestResult:
                onResultReceived(message.data());
                break;
            case LargeDataTransMessageId::CyclicReceiveData:
                onDataReceived(message.data());
                break;
            default:
                break;
            }
        }
    }
    else {
        onErrorReadFromDaemon();
    }
}

void CyclicReceiver::onErrorReadFromDaemon()
{
    if (m_state != State::Finished) {
        if (m_state != State::Started) {
            m_requestResult.set_value(RequestResult::Failed);
        }
        else {
            stopMessageThread();
            m_socket->disconnect();
            m_callbackExecutor->execute([callback = m_callback] {
                if (callback) {
                    callback({}, CyclicReceiveCallbackStatus::Failed);
                }
            });
        }
        m_state = State::Finished;
    }
}

void CyclicReceiver::onResultReceived(const std::vector<uint8_t>& data)
{
    TransferID transferID;
    RequestResult requestResult = RequestResult::Failed;
    auto it = m_dataPacker->unpack(data, transferID, requestResult);
    if (it == data.end()) {
        if (transferID == m_transferID) {
            if (requestResult == RequestResult::Succeeded) {
                m_state = State::Started;
            }
            else {
                stopMessageThread();
                m_socket->disconnect();
                m_state = State::Finished;
            }

            m_requestResult.set_value(requestResult);
        }
    }
}

void CyclicReceiver::onDataReceived(const std::vector<uint8_t>& data)
{
    TransferID transferID;
    auto status = CyclicReceiveCallbackStatus::Failed;
    std::vector<uint8_t> cyclicData;
    auto it = m_dataPacker->unpack(data, transferID, cyclicData, status);
    if (it == data.end()) {
        if (status != CyclicReceiveCallbackStatus::Succeeded) {
            m_state = State::Finished;
            stopMessageThread();
            m_socket->disconnect();
        }

        m_callbackExecutor->execute([callback = m_callback, data = std::move(cyclicData), status] {
            if (callback) {
                callback(std::move(data), status);
            }
        });
    }
}

void CyclicReceiver::stopOnFail()
{
    m_callbackExecutor->execute([callback = m_callback] {
        if (callback) {
            callback({}, CyclicReceiveCallbackStatus::Failed);
        }
    });
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
