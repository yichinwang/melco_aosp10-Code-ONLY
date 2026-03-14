/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"
#include "TbonValidation.h"

#include "GetStatusResponseValidator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

bool validateResultResponse(const std::vector<TbonParameter>& data)
{
    const std::vector<TbonParamType> responseParamTypes = {
        TbonParamType::STRING,      // active executable
        TbonParamType::STRING,      // chip name
        TbonParamType::STRING_ARR,  // application and configuration identifiers
        TbonParamType::ENUM8,       // device reset reason
        TbonParamType::UINT64,      // local system uptime
        TbonParamType::UINT32,      // max log size
        TbonParamType::UINT32,      // current log size
        TbonParamType::ENUM8};      // log file state
    return validateTbonTypes(data, responseParamTypes);
}

bool validateErrorResponse(const std::vector<TbonParameter>& data)
{
    const std::vector<TbonParamType> responseParamTypes = {TbonParamType::ENUM8};  // error code
    return validateTbonTypes(data, responseParamTypes);
}

bool validateResponse(const std::vector<TbonParameter>& data)
{
    const std::vector<TbonParamType> getStatusResponseParamTypes = {
        TbonParamType::UINT16,   // method
        TbonParamType::ENUM8,    // type
        TbonParamType::OBJECT,   // response or error object
        TbonParamType::UINT16};  // checksum

    return validateTbonTypes(data, getStatusResponseParamTypes);
}

bool GetStatusResponseValidator::isValid(const std::vector<TbonParameter>& data) const
{
    constexpr int IDX_GS_RESPONSE_TYPE{1};
    constexpr int IDX_GS_RESPONSE_BODY{2};
    bool validationResult{false};
    if (validateResponse(data)) {
        const auto responseType = tbon_toEnum8<TbonResponse>(data[IDX_GS_RESPONSE_TYPE].data);
        const auto responseObject = fromByteArray(data[IDX_GS_RESPONSE_BODY].data);
        validationResult = responseType == TbonResponse::RESULT
                               ? validateResultResponse(responseObject)
                               : validateErrorResponse(responseObject);
    }
    return validationResult;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
