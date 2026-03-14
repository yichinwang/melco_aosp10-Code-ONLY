/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <string>

#include "Error.h"

#include "Actions.h"
#include "AutoTest.h"
#include "Getter.h"
#include "Setter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace tools {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

common::Error autoTestDeadreckoning()
{
    std::string strValueSeted;
    std::string strValueGeted;
    auto result = ERR_SUCCESS;
    Getter<KeyType::ByteArray> getter{};
    Setter<KeyType::ByteArray> setter{};

    if (result == ERR_SUCCESS) {
        const std::string DEADRECKONING_PITCH{"DEADRECKONING.PITCH"};
        result = getter.getKey(DEADRECKONING_PITCH, strValueGeted);
        if (result == ERR_SUCCESS) {
            strValueSeted = std::string("112233");
            result = setter.setKey(DEADRECKONING_PITCH, strValueSeted);
        }
        if (result == ERR_SUCCESS) {
            result = getter.getKey(DEADRECKONING_PITCH, strValueGeted);
        }
        if (result == ERR_SUCCESS && strValueSeted.compare(strValueGeted) == 0) {
            std::cout << "Passed auto-test with key DEADRECKONING.PITCH" << std::endl;
        }
        else {
            std::cout << "FAILED test with key DEADRECKONING.PITCH" << std::endl;
            result = ERR_FAILED;
        }
    }

    if (result == ERR_SUCCESS) {
        const std::string DEADRECKONING_ROLL{"DEADRECKONING.ROLL"};
        result = getter.getKey(DEADRECKONING_ROLL, strValueGeted);
        if (result == ERR_SUCCESS) {
            strValueSeted = std::string("AABBCC");
            result = setter.setKey(DEADRECKONING_ROLL, strValueSeted);
        }
        if (result == ERR_SUCCESS) {
            result = getter.getKey(DEADRECKONING_ROLL, strValueGeted);
        }
        if (result == ERR_SUCCESS && strValueSeted.compare(strValueGeted) == 0) {
            std::cout << "Passed auto-test with key DEADRECKONING.ROLL" << std::endl;
        }
        else {
            std::cout << "FAILED test with key DEADRECKONING.ROLL" << std::endl;
            result = ERR_FAILED;
        }
    }

    if (result == ERR_SUCCESS) {
        const std::string DEADRECKONING_YAW{"DEADRECKONING.YAW"};
        result = getter.getKey(DEADRECKONING_YAW, strValueGeted);
        if (result == ERR_SUCCESS) {
            strValueSeted = std::string("123456");
            result = setter.setKey(DEADRECKONING_YAW, strValueSeted);
        }
        if (result == ERR_SUCCESS) {
            result = getter.getKey(DEADRECKONING_YAW, strValueGeted);
        }
        if (result == ERR_SUCCESS && strValueSeted.compare(strValueGeted) == 0) {
            std::cout << "Passed auto-test with key DEADRECKONING.YAW" << std::endl;
        }
        else {
            std::cout << "FAILED test with key DEADRECKONING.YAW" << std::endl;
            result = ERR_FAILED;
        }
    }

    return result;
}

}  // namespace tools
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
