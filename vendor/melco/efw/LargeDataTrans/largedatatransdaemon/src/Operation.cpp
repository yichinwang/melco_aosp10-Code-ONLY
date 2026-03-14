/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Operation.h"
#include "Protocol/Protocol.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

Operation::Operation(common::UUID sessionID, TransferID transferID, ResultCallback resultCallback)
    : m_sessionID(std::move(sessionID))
    , m_transferID(std::move(transferID))
    , m_resultCallback(std::move(resultCallback))
{
}

const common::UUID& Operation::getSessionID() const { return m_sessionID; }
const TransferID& Operation::getTransferID() const { return m_transferID; }
void Operation::setResult(RequestResult result) { m_resultCallback(result); }

SendOperation::SendOperation(common::UUID sessionID,
                             TransferID transferID,
                             std::vector<uint8_t> data,
                             uint16_t splitSize,
                             ResultCallback resultCallback)
    : Operation(std::move(sessionID), std::move(transferID), std::move(resultCallback))
    , m_data(move(data))
    , m_splitSize(splitSize)
{
}

bool SendOperation::isQueueable() const { return true; }

void SendOperation::perform(Protocol& protocol)
{
    setResult(protocol.send(getTransferID(), std::move(m_data), m_splitSize));
}

void SendOperation::cancel(Protocol& protocol) { protocol.cancelSend(); }

CyclRecvOperation::CyclRecvOperation(common::UUID sessionID,
                                     TransferID transferID,
                                     uint32_t dataSize,
                                     uint16_t interval,
                                     ResultCallback resultCallback,
                                     DataCallback dataCallback)
    : Operation(std::move(sessionID), std::move(transferID), std::move(resultCallback))
    , m_dataSize(dataSize)
    , m_interval(interval)
    , m_dataCallback(std::move(dataCallback))
{
}

bool CyclRecvOperation::isQueueable() const { return false; }

void CyclRecvOperation::perform(Protocol& protocol)
{
    protocol.cyclicReceiveStart(getTransferID(), m_dataSize, std::chrono::milliseconds(m_interval),
                                std::bind(&Operation::setResult, this, std::placeholders::_1),
                                m_dataCallback);
}

void CyclRecvOperation::cancel(Protocol& protocol) { protocol.cyclicReceiveStop(); }

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
