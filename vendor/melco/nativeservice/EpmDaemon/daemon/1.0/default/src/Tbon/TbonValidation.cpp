/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TbonValidation.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

bool validateTbonTypes(const std::vector<TbonParameter>& data,
                       const std::vector<TbonParamType>& paramTypes)
{
    bool validationResult = true;
    if (data.size() == paramTypes.size()) {
        for (size_t i = 0; i < data.size(); i++) {
            validationResult = validationResult && data[i].type == paramTypes[i];
        }
    }
    else {
        validationResult = false;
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
