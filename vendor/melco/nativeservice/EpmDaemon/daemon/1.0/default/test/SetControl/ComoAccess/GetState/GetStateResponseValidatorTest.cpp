/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateResponseValidator.h"

#include "ELinkState.h"
#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

class GetStateResponseValidatorTest : public Test {
protected:
    GetStateResponseValidator mGetStateResponseValidator;
};

TEST_F(GetStateResponseValidatorTest, invalid_response)
{
    const std::vector<TbonParameter> TEST_DATA{};

    EXPECT_FALSE(mGetStateResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStateResponseValidatorTest, invalid_response_object)
{
    const std::vector<TbonParameter> TEST_REPONSE_DATA{
        {TbonParamType::UINT16, tbon_fromUint16(0)},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_REPONSE_DATA)},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_FALSE(mGetStateResponseValidator.isValid(TEST_DATA));
}

TEST_F(GetStateResponseValidatorTest, valid_response_object)
{
    const std::vector<TbonParameter> TEST_REPONSE_DATA{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(ELinkState::AVB_SYNC))},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_REPONSE_DATA)},
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_TRUE(mGetStateResponseValidator.isValid(TEST_DATA));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
