/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Operations.h"
#include "LargeDataTrans.h"
#include "Utils.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace client {

namespace {
const common::CpuCommand kSendRequestCommand{0x82, 0x03};
const common::CpuCommand kSendResponseCommand{0x82, 0x83};
}  // namespace

SendOperation::SendOperation(cpucom::v2::ICpuCom& cpuCom,
                             ILargeDataTrans& ldt,
                             std::vector<uint8_t> data,
                             uint16_t splitSize)
    : IOperation(cpuCom, ldt)
    , m_data(std::move(data))
    , m_splitSize(splitSize)
    , m_transferID(kSendRequestCommand.first, kSendRequestCommand.second)
{
}

bool SendOperation::start()
{
    bool success = false;
    if (!m_data.empty()) {
        if (sendCpuComRequest(m_cpuCom, kSendRequestCommand, {}, kSendResponseCommand)) {
            printf("[LDT] -> send(transferID: [%02x, %02x], data: [%s], splitSize: %d)\n",
                   m_transferID.command, m_transferID.subcommand, byteArrayToStr(m_data).c_str(),
                   m_splitSize);
            m_result = m_ldt.send(m_transferID, std::move(m_data), m_splitSize);
            success = true;
        }
    }
    else {
        fprintf(stderr, "No data to send.\n");
    }
    return success;
}

void SendOperation::stop()
{
    printf("[LDT] -> cancelSend(transferID: [%02x, %02x])\n", m_transferID.command,
           m_transferID.subcommand);
    m_ldt.cancelSend(m_transferID);
}

bool SendOperation::wait(std::chrono::milliseconds timeout)
{
    bool success = false;
    if (m_result.wait_for(timeout) == std::future_status::ready) {
        printf("[LDT] <- return(result: %s)\n", resultToStr(m_result.get()));
        success = true;
    }
    return success;
}

namespace {
const common::CpuCommand kCyclRecvRequestCommand{0xF9, 0x0D};
const common::CpuCommand kCyclRecvResponseCommand{0xF9, 0x8D};
const std::chrono::milliseconds kCyclRecvResultTimeout{1000};
}  // namespace

CyclRecvOperation::CyclRecvOperation(cpucom::v2::ICpuCom& cpuCom,
                                     ILargeDataTrans& ldt,
                                     uint32_t dataSize,
                                     std::chrono::milliseconds interval)
    : IOperation(cpuCom, ldt)
    , m_dataSize(dataSize)
    , m_interval(interval)
    , m_transferID(kCyclRecvRequestCommand.first, kCyclRecvRequestCommand.second)
    , m_finishedFuture(m_finishedPromise.get_future())
{
}

bool CyclRecvOperation::start()
{
    using namespace std::placeholders;
    bool success = false;
    if (sendCpuComRequest(m_cpuCom, kCyclRecvRequestCommand, {}, kCyclRecvResponseCommand)) {
        printf("[LDT] -> cyclicReceiveStart(transferID: [%02x, %02x], dataSize: %zu, interval: "
               "%lld)\n",
               m_transferID.command, m_transferID.subcommand, m_dataSize, m_interval.count());
        auto resultFuture = m_ldt.cyclicReceiveStart(
            m_transferID, std::bind(&CyclRecvOperation::onDataReceived, this, _1, _2), m_dataSize,
            m_interval);

        if (resultFuture.wait_for(kCyclRecvResultTimeout) == std::future_status::ready) {
            RequestResult result = resultFuture.get();
            printf("[LDT] <- return(result: %s)\n", resultToStr(result));
            if (result == RequestResult::Succeeded) {
                success = true;
            }
        }
        else {
            printf("[LDT] <- timeout\n");
        }
    }
    return success;
}

void CyclRecvOperation::stop()
{
    printf("[LDT] -> cyclicReceiveStop(transferID: [%02x, %02x])\n", m_transferID.command,
           m_transferID.subcommand);
    m_ldt.cyclicReceiveStop(m_transferID);
}

bool CyclRecvOperation::wait(std::chrono::milliseconds timeout)
{
    return m_finishedFuture.wait_for(timeout) == std::future_status::ready;
}

void CyclRecvOperation::onDataReceived(std::vector<uint8_t> data,
                                       CyclicReceiveCallbackStatus status)
{
    printf("[LDT] <- callback(status: %s, data: [%s])\n", statusToStr(status),
           byteArrayToStr(data).c_str());
    if (status == CyclicReceiveCallbackStatus::Failed) {
        std::this_thread::sleep_for(std::chrono::seconds(1));
        while (!start())
            ;
    }
    else if (status == CyclicReceiveCallbackStatus::Stopped) {
        m_finishedPromise.set_value();
    }
}

}  // namespace client
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
