/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "sxmPowerController.h"

#include <chrono>
#include <utility>

#include "libCpuCom.h"

namespace
{
    const CpuCommand kPowerControlRequestCommad = std::make_pair(0x22, 0x30);
    const CpuCommand kPowerControlReplyCommad = std::make_pair(0x22, 0xB0);
    const size_t kSizeDataReply = 1;
    const uint8_t kProcessingResultSuccess = 0x00;
    const uint8_t kProcessingResultFailed = 0x01;
    const std::chrono::milliseconds kTimeOutProcessing(1000);
}

enum class SxmPowerController::Request : uint8_t
{
    PowerInit = 0x00,
    PowerUp = 0x01,
    PowerDown = 0x02
};

SxmPowerController::SxmPowerController(std::unique_ptr<ICpuCom> libCpuCom)
    : m_libCpuCom(std::move(libCpuCom))
{
    com::mitsubishielectric::ahu::cpucom::InitializeLibCpuComLogMessages();
    m_libCpuCom->setErrorCallback(this);
    m_libCpuCom->subscribe(kPowerControlReplyCommad, this);
}

SxmPowerController::~SxmPowerController()
{
    m_libCpuCom->unsubscribe(kPowerControlReplyCommad, this);
    m_libCpuCom->setErrorCallback(nullptr);
    com::mitsubishielectric::ahu::cpucom::TerminateLibCpuComLogMessages();
}

void SxmPowerController::onReceiveCommand(const CpuCommand &command, const std::vector<uint8_t> &data)
{
    (void)(command);
    {
        std::lock_guard<std::mutex> lg(m_resultMutex);

        if (data.size() == kSizeDataReply)
        {
            m_result.second = data[0];
        }

        m_result.first = true;
        m_resultCV.notify_all();
    }
}

void SxmPowerController::onError(const CpuCommand &command, int errorCode)
{
    (void)(errorCode);
    (void)(command);
    {
        std::lock_guard<std::mutex> lg(m_resultMutex);

        m_result = std::make_pair(false, kProcessingResultFailed);
        m_resultCV.notify_all();
    }
}

Error SxmPowerController::initializeSXM()
{
    return sendRequestToVCPU(SxmPowerController::Request::PowerInit);
}

Error SxmPowerController::powerUpSXM()
{
    return sendRequestToVCPU(SxmPowerController::Request::PowerUp);
}

Error SxmPowerController::powerDownSXM()
{
    return sendRequestToVCPU(SxmPowerController::Request::PowerDown);
}

Error SxmPowerController::sendRequestToVCPU(const SxmPowerController::Request requestType)
{
    auto res = Error::ERR_FAILED;

    const std::vector<uint8_t> requestData(kSizeDataReply, static_cast<uint8_t>(requestType));
    {
        std::unique_lock<std::mutex> ul(m_resultMutex);

        m_result = std::make_pair(false, kProcessingResultFailed);
        m_libCpuCom->send(kPowerControlRequestCommad, requestData);
        if (m_resultCV.wait_for(ul, kTimeOutProcessing, [this]{ return m_result.first; }))
        {
            if (m_result.second == kProcessingResultSuccess)
            {
                res = Error::ERR_SUCCESS;
            }
        }
    }

    return res;
}
