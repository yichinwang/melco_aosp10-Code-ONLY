/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <map>

#include "Error.h"

#include "PrintInfo.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace tools {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

std::map<KeyType, const char*> KEY_TYPES = {{KeyType::Undefined, "Undefined"},
                                            {KeyType::Byte, "Byte"},
                                            {KeyType::Int, "Int"},
                                            {KeyType::String, "String"},
                                            {KeyType::ByteArray, "ByteArray"}};

void printInfo(const std::string& action,
               KeyType type,
               const std::string& key,
               const std::vector<uint8_t>& value,
               common::Error result)
{
    std::cout << "action:   " << action << std::endl;
    std::cout << "type:     " << KEY_TYPES[type] << std::endl;
    std::cout << "key:      " << key << std::endl;
    std::cout << "value:    ";
    for (auto v : value) {
        std::cout << "0x" << std::hex << std::uppercase << static_cast<uint32_t>(v) << ' ';
    }
    std::cout << std::endl;
    std::cout << "result:   " << (result == ERR_SUCCESS ? "SUCCESS" : "FAILED") << std::endl;
}
void printInfo(const std::string& action,
               KeyType type,
               const std::string& key,
               const uint8_t& value,
               common::Error result)
{
    std::cout << "action:   " << action << std::endl;
    std::cout << "type:     " << KEY_TYPES[type] << std::endl;
    std::cout << "key:      " << key << std::endl;
    std::cout << "value:    0x" << std::hex << std::uppercase << static_cast<uint32_t>(value)
              << std::endl;
    std::cout << "result:   " << (result == ERR_SUCCESS ? "SUCCESS" : "FAILED") << std::endl;
}

}  // namespace tools
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
