/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateResponseValidator.h"

#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"
#include "TbonValidation.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static bool validateResponse(const std::vector<TbonParameter>& data)
{
    // Because of hidden branches inside vector, which cannot be covered in this test
    // LCOV_EXCL_LINE should be used to improve branch coverage report
    // clang-format off
    static const std::vector<TbonParamType> responseParamTypes = { // LCOV_EXCL_LINE
        // clang-format on
        TbonParamType::UINT16,   // Method
        TbonParamType::ENUM8,    // Type
        TbonParamType::OBJECT,   // Result/Error parameters
        TbonParamType::UINT16};  // ID

    return validateTbonTypes(data, responseParamTypes);
}

static bool validateResponseObject(const std::vector<TbonParameter>& data)
{
    // clang-format off
    static const std::vector<TbonParamType> reponseObjectTypes = { // LCOV_EXCL_LINE
        TbonParamType::ENUM8};
    // clang-format on
    return validateTbonTypes(data, reponseObjectTypes);
}

bool GetStateResponseValidator::isValid(const std::vector<TbonParameter>& data) const
{
    bool validationResult{false};
    if (validateResponse(data)) {
        validationResult = validateResponseObject(fromByteArray(data[2].data));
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
