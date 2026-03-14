/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootRequestSender.h"

#include "ISetControlCommandSender.h"
#include "Tbon.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

constexpr uint16_t SYSTEM_DESCRIPTOR_INDEX = 0x0000;

RebootRequestSender::RebootRequestSender(
    std::shared_ptr<ISetControlCommandSender> setControlCommandSender)
    : mSetControlCommandSender{setControlCommandSender}
{
}

void RebootRequestSender::sendRebootRequest(const std::string& executableName)
{
    MLOGI(LogId::RebootRequestSender_sendRebootRequest, executableName.c_str());

    // LCOV_EXCL_START
    const std::vector<TbonParameter> REQUEST_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(executableName)},
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> START_UPDATE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},      // Method 0000 - System update
        {TbonParamType::OBJECT, toByteArray(REQUEST_OBJECT)},  // Request object
    };

    mSetControlCommandSender->send(SYSTEM_DESCRIPTOR_INDEX, START_UPDATE_REQUEST,
                                   DEFAULT_AVDECC_TIMEOUT, true);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
