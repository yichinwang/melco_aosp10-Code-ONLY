/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogValidator.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Test;

class SystemLogValidatorTest : public Test {
protected:
    SystemLogValidator mSystemLogValidator;
};

TEST_F(SystemLogValidatorTest, invalidTypes_wrongType)
{
    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
        {TbonParamType::UINT8_ARR, {0x00, 0x01, 0x02, 0x03}},
    };

    EXPECT_FALSE(mSystemLogValidator.isValid(wrongParams));
}

TEST_F(SystemLogValidatorTest, invalidTypes_tooManyParams)
{
    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
        {TbonParamType::UINT8_ARR, {0x00, 0x01, 0x02, 0x03}},
        {TbonParamType::UINT8, tbon_fromUint8(0x01)},
    };

    EXPECT_FALSE(mSystemLogValidator.isValid(wrongParams));
}

TEST_F(SystemLogValidatorTest, invalidTypes_tooFewParams)
{
    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
    };

    EXPECT_FALSE(mSystemLogValidator.isValid(wrongParams));
}

TEST_F(SystemLogValidatorTest, correctTypes_tooShortMessage)
{
    constexpr int minLength = 16;

    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
        {TbonParamType::UINT32_ARR, std::vector<uint8_t>(0, minLength - 1)},
    };

    EXPECT_FALSE(mSystemLogValidator.isValid(wrongParams));
}

TEST_F(SystemLogValidatorTest, correctTypes_tooLongMeessage)
{
    constexpr int maxLength = 64;

    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
        {TbonParamType::UINT32_ARR, std::vector<uint8_t>(0, maxLength + 1)},
    };

    EXPECT_FALSE(mSystemLogValidator.isValid(wrongParams));
}

TEST_F(SystemLogValidatorTest, correctTypes_validMessage)
{
    constexpr int validLength = 32;

    const std::vector<TbonParameter> wrongParams = {
        {TbonParamType::UINT8, tbon_fromUint8(0x00)},
        {TbonParamType::UINT32_ARR, std::vector<uint8_t>(validLength, 0)},
    };

    EXPECT_TRUE(mSystemLogValidator.isValid(wrongParams));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
