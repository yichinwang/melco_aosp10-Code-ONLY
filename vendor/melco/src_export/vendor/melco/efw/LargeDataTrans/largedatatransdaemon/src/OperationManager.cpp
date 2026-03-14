/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OperationManager.h"
#include "Operation.h"

#include "IExecutor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

OperationManager::OperationManager(Protocol& protocol, common::IExecutor& executor)
    : m_protocol(protocol)
    , m_executor(executor)
{
}

bool SingleOperationManager::hasQueue() const { return false; }
bool SingleOperationManager::hasOperations() const { return m_operation != nullptr; }

void SingleOperationManager::process(std::unique_ptr<Operation> operation)
{
    std::unique_lock<std::mutex> lock(m_operationMutex);
    if (!m_operation) {
        m_operation = std::move(operation);
        m_executor.execute([this] {
            m_operation->perform(m_protocol);
            {
                std::unique_lock<std::mutex> lock(m_operationMutex);
                m_operation.reset();
            }
        });
    }
    else {
        operation->setResult(RequestResult::Busy);
    }
}

void SingleOperationManager::cancel(const TransferID& transferID)
{
    std::unique_lock<std::mutex> lock(m_operationMutex);
    if (m_operation && m_operation->getTransferID() == transferID) {
        m_operation->cancel(m_protocol);
    }
}

void SingleOperationManager::cancel(const common::UUID& sessionID)
{
    std::unique_lock<std::mutex> lock(m_operationMutex);
    if (m_operation && m_operation->getSessionID() == sessionID) {
        m_operation->cancel(m_protocol);
    }
}

bool QueuedOperationManager::hasQueue() const { return true; }

void QueuedOperationManager::process(std::unique_ptr<Operation> operation)
{
    if (operation->isQueueable()) {
        m_queue.push(std::move(operation));
        std::unique_lock<std::mutex> lock(m_operationMutex);
        if (!m_operation) {
            m_executor.execute(std::bind(&QueuedOperationManager::processQueue, this));
        }
    }
    else {
        operation->setResult(RequestResult::Busy);
    }
}

void QueuedOperationManager::cancel(const TransferID& transferID)
{
    SingleOperationManager::cancel(transferID);
    m_queue.removeIf([&transferID](auto&& operation) {
        bool result = false;
        if (operation->getTransferID() == transferID) {
            operation->setResult(RequestResult::Canceled);
            result = true;
        }
        return result;
    });
}

void QueuedOperationManager::cancel(const common::UUID& sessionID)
{
    SingleOperationManager::cancel(sessionID);
    m_queue.removeIf([&sessionID](auto&& operation) {
        bool result = false;
        if (operation->getSessionID() == sessionID) {
            operation->setResult(RequestResult::Canceled);
            result = true;
        }
        return result;
    });
}

void QueuedOperationManager::processQueue()
{
    std::unique_lock<std::mutex> lock(m_operationMutex);
    while (m_queue.pop(m_operation)) {
        lock.unlock();
        m_operation->perform(m_protocol);
        lock.lock();
    }
    m_operation.reset();
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
