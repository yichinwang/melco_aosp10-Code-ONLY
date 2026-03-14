/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Sender.h"
#include "Internal.h"
#include "LargeDataTransMessage.h"
#include "libLargeDataTrans.h"

#include <Log.h>
#include <Socket.h>

#include <cerrno>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::FunctionID;

Sender::Sender(std::unique_ptr<common::Socket> socket,
               std::unique_ptr<IDataPacker> dataPacker,
               std::unique_ptr<ILargeDataTransMessageParser> msgParser)
    : m_socket(std::move(socket))
    , m_dataPacker{std::move(dataPacker)}
    , m_msgParser{std::move(msgParser)}
{
}

RequestResult Sender::send(const TransferID& transferID,
                           std::vector<uint8_t> data,
                           uint16_t splitSize)
{
    RequestResult result = RequestResult::Failed;
    bool connected = m_socket->connect(kLargeDataTransferSocketName);
    if (connected) {
        MLOGD(FunctionID::largedatatrans_lib, LogID::SocketConnectSuccess);
        LargeDataTransMessage message(LargeDataTransMessageId::SendRequest,
                                      m_dataPacker->pack(transferID, data, splitSize));
        m_socket->write(message.serialize());

        if (readMessage(message)) {
            if (message.type() == LargeDataTransMessageId::RequestResult) {
                TransferID messageTransferID;
                RequestResult messageResult = RequestResult::Failed;
                auto it = m_dataPacker->unpack(message.data(), messageTransferID, messageResult);
                if (it == message.data().cend()) {
                    if (messageTransferID == transferID) {
                        result = messageResult;
                    }
                }
            }
        }
    }
    else {
        MLOGW(FunctionID::largedatatrans_lib, LogID::SocketConnectFailure, errno);
    }
    return result;
}

void Sender::cancel(const TransferID& transferID)
{
    bool connected = m_socket->connect(kLargeDataTransferSocketName);
    if (connected) {
        MLOGD(FunctionID::largedatatrans_lib, LogID::SocketConnectSuccess);
        LargeDataTransMessage message(LargeDataTransMessageId::CancelSendRequest,
                                      m_dataPacker->pack(transferID));
        m_socket->write(message.serialize());
    }
    else {
        MLOGW(FunctionID::largedatatrans_lib, LogID::SocketConnectFailure, errno);
    }
}

bool Sender::readMessage(LargeDataTransMessage& message)
{
    bool success = false;
    std::vector<uint8_t> response = m_socket->read();
    while (!response.empty()) {
        auto messages = m_msgParser->parse(response);
        if (!messages.empty()) {
            message = messages.front();
            success = true;
            break;
        }
        response = m_socket->read();
    }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff
    return success;
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
