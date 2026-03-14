/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTrans.h"

#include "Internal.h"
#include "Socket.h"

#include "CyclicReceiver.h"
#include "DataPacker.h"
#include "Executors.h"
#include "LargeDataTransMessageParser.h"
#include "Sender.h"

#include "libLargeDataTrans.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::Socket;

class LargeDataTrans : public ILargeDataTrans {
public:
    LargeDataTrans()
        : m_callbackExecutor(std::make_shared<common::SingleThreadExecutor>())
    {
    }

    virtual std::future<RequestResult> send(const TransferID& transferID,
                                            std::vector<uint8_t> data,
                                            uint16_t splitSize) override
    {
        return std::async(std::launch::async, [transferID, data = std::move(data), splitSize] {
            Sender sender(std::make_unique<Socket>(), std::make_unique<DataPacker>(),
                          std::make_unique<LargeDataTransMessageParser>());
            return sender.send(transferID, std::move(data), splitSize);
        });
    }

    virtual void cancelSend(const TransferID& transferID) override
    {
        std::async(std::launch::async, [transferID] {
            Sender sender(std::make_unique<Socket>(), std::make_unique<DataPacker>(),
                          std::make_unique<LargeDataTransMessageParser>());
            return sender.cancel(transferID);
        });
    }

    virtual std::future<RequestResult> cyclicReceiveStart(
        const TransferID& transferID,
        CyclicReceiveCallback callback,
        uint32_t dataSize,
        std::chrono::milliseconds interval) override
    {
        std::future<RequestResult> result;
        std::unique_lock<std::mutex> lock(m_cyclicReceiverMutex);
        if (!m_cyclicReceiver || m_cyclicReceiver->isFinished()) {
            m_cyclicReceiver = std::make_shared<CyclicReceiver>(
                std::make_unique<Socket>(), m_callbackExecutor, std::make_unique<DataPacker>(),
                std::make_unique<LargeDataTransMessageParser>());
            result = std::async(std::launch::async, [receiver = m_cyclicReceiver, transferID,
                                                     callback = std::move(callback), dataSize,
                                                     interval] {
                return receiver->start(transferID, std::move(callback), dataSize, interval).get();
            });
        }
        else {
            std::promise<RequestResult> resultPromise;
            resultPromise.set_value(RequestResult::Busy);
            result = resultPromise.get_future();
        }
        return result;
    }

    virtual void cyclicReceiveStop(const TransferID& transferID) override
    {
        std::unique_lock<std::mutex> lock(m_cyclicReceiverMutex);
        if (m_cyclicReceiver && !m_cyclicReceiver->isFinished()) {
            std::async(std::launch::async,
                       [receiver = m_cyclicReceiver, transferID] { receiver->stop(transferID); });
        }
        else if (m_cyclicReceiver) {
            std::async(std::launch::async,
                       [receiver = m_cyclicReceiver] { receiver->stopOnFail(); });
        }
    }

private:
    std::shared_ptr<common::IExecutor> m_callbackExecutor;
    std::shared_ptr<CyclicReceiver> m_cyclicReceiver;
    std::mutex m_cyclicReceiverMutex;
};

}  // namespace impl

std::unique_ptr<ILargeDataTrans> ILargeDataTrans::create()
{
    InitializeLibLargeDataTransLogMessages();
    return std::make_unique<impl::LargeDataTrans>();
}

}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
