/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingChangeResponseReceiver.h"
#include "CpuComCommands.h"
#include "Formater.h"
#include "ISignalChangeResponseListener.h"
#include "SignalChangeResponseStatus.h"
#include "VehicleInfoDaemonLog.h"

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SettingChangeResponseReceiver::SettingChangeResponseReceiver()
    : mListener(nullptr)
{
}

void SettingChangeResponseReceiver::subscribe(ISignalChangeResponseListener* inListener)
{
    if (!inListener) {
        MLOGW(LogFuncId::VID, LogId::SCRR_subscribe_fail);
        return;
    }

    MLOGI(LogFuncId::VID, LogId::SCRR_subscribe_success, reinterpret_cast<uintptr_t>(inListener));
    mListener = inListener;
}

void SettingChangeResponseReceiver::unsubscribe(ISignalChangeResponseListener* inListener)
{
    if (!inListener) {
        MLOGW(LogFuncId::VID, LogId::SCRR_unsubscribe_fail);
        return;
    }

    MLOGI(LogFuncId::VID, LogId::SCRR_unsubscribe_success, reinterpret_cast<uintptr_t>(inListener));
    mListener = nullptr;
}

void SettingChangeResponseReceiver::onReceiveCmd(const CpuCommand& command,
                                                 const std::vector<uint8_t>& data)
{
    const uint32_t MIN_DATA_SIZE = 2U;
    const uint32_t MIN_DATA_SIZE_FAILURE = 4U;

    std::string dataStr = common::formatCollection(data);
    MLOGI(LogFuncId::VID, LogId::SCRR_onReceiveCmd_data, command.first, command.second,
          dataStr.c_str());

    if (data.size() < MIN_DATA_SIZE) {
        MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_empty_data);
        return;
    }

    if (!mListener) {
        MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_null_ptr);
        return;
    }

    if (command.first != SETTING_CHANGE_RESPONSE.first ||
        command.second != SETTING_CHANGE_RESPONSE.second) {
        MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_wrong_command);
        return;
    }

    if (!isPaired(data.size())) {
        MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_data_no_pair);
        return;
    }

    uint8_t errorInfo = data[1];
    std::vector<int> signalIDs;
    switch (errorInfo) {
    case 0:
        if (data.size() > MIN_DATA_SIZE) {
            MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_SUCCESS_incorrect_data);
        }
        mListener->onReceiveResponse(data[0], SignalChangeResponseStatus::SUCCESS, signalIDs);
        break;
    case 1:
        if (data.size() < MIN_DATA_SIZE_FAILURE) {
            MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_data_size_less_4);
            break;
        }
        signalIDs = extractFailedSignals(data);
        mListener->onReceiveResponse(data[0], SignalChangeResponseStatus::FAILURE, signalIDs);
        break;
    default:
        MLOGW(LogFuncId::VID, LogId::SCRR_onReceiveCmd_wrong_status);
        return;
    }
    MLOGI(LogFuncId::VID, LogId::SCRR_response_sent);
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<int> SettingChangeResponseReceiver::extractFailedSignals(
    const std::vector<uint8_t>& inData)
{
    const int BITS_IN_BYTE = 8;
    const int FIRST_SIGNAL_ID_POS = 2;
    std::vector<int> outSignalIDs;
    int outSigID;
    int inDataSize = inData.size();
    for (int i = FIRST_SIGNAL_ID_POS; i < inDataSize; i += 2) {
        outSigID = (int)inData[i];
        outSigID <<= BITS_IN_BYTE;
        outSigID |= inData[i + 1];
        outSignalIDs.push_back(outSigID);
    }
    return outSignalIDs;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

inline bool SettingChangeResponseReceiver::isPaired(size_t inSize) { return !(inSize % 2); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
