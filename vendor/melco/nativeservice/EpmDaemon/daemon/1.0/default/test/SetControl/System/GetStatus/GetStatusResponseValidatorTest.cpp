/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponseValidator.h"

#include "Tbon.h"
#include "TbonResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Return;
using ::testing::Test;

class GetStatusResponseValidatorTest : public Test {
public:
    GetStatusResponseValidatorTest() {}

protected:
    GetStatusResponseValidator mGetStatusResponseValidator;
};

TEST_F(GetStatusResponseValidatorTest, invalid_response)
{
    std::vector<TbonParameter> TEST_DATA = {};

    EXPECT_FALSE(mGetStatusResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStatusResponseValidatorTest, invalid_error_response)
{
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(std::vector<TbonParameter>())},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_FALSE(mGetStatusResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStatusResponseValidatorTest, invalid_result_response)
{
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(std::vector<TbonParameter>())},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_FALSE(mGetStatusResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStatusResponseValidatorTest, valid_error_response)
{
    static const std::vector<TbonParameter> TEST_ERROR_OBJECT = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_ERROR_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_TRUE(mGetStatusResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStatusResponseValidatorTest, valid_result_response)
{
    static const std::vector<TbonParameter> TEST_RESULT_OBJECT = {
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::STRING_ARR, tbon_fromStringArr(std::vector<std::string>{"", ""})},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::UINT64, tbon_fromUint64(1)},
        {TbonParamType::UINT32, tbon_fromUint32(1)},
        {TbonParamType::UINT32, tbon_fromUint32(1)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_RESULT_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_TRUE(mGetStatusResponseValidator.isValid(TEST_DATA));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
