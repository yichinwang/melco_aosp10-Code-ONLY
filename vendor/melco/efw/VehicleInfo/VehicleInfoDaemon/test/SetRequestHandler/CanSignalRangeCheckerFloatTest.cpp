/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerFloat.h"

#include "CanSignalConfig.h"
#include "SetRequest.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

class CanSignalRangeCheckerFloatTest : public ::testing::Test {
protected:
    CanSignalRangeCheckerFloatTest()
        : mCanSignalConfig{"KEY",  // signal name
                           0,      // signal id
                           32,     // size
                           0,      // frameId
                           0,      // offset
                           1,      // factor
                           -10.0,  // min
                           10.0,   // max
                           "",    ""}
        , mCanSignalRangeCheckerFloat{mDataPacker}
    {
    }

    ~CanSignalRangeCheckerFloatTest() override;

    CanSignalConfig mCanSignalConfig;

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    CanSignalRangeCheckerFloat mCanSignalRangeCheckerFloat;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CanSignalRangeCheckerFloatTest::~CanSignalRangeCheckerFloatTest() {}

TEST_F(CanSignalRangeCheckerFloatTest, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalRangeCheckerFloat{std::make_unique<CanSignalRangeCheckerFloat>(mDataPacker)};
}

TEST_F(CanSignalRangeCheckerFloatTest,
       validate_must_return_true_if_value_fits_range_and_type_is_float)
{
    common::SetRequest setRequest{
        0,                              // requestId
        "KEY",                          // key
        {0x66, 0x66, 0xa6, 0x40},       // value = 5.2
        common::ParamType::TYPE_FLOAT,  // paramType
    };

    EXPECT_TRUE(mCanSignalRangeCheckerFloat.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerFloatTest,
       validate_must_return_true_if_value_fits_range_and_type_is_float_negative_value)
{
    common::SetRequest setRequest{
        0,                              // requestId
        "KEY",                          // key
        {0xcd, 0xcc, 0xcc, 0xc0},       // value = -6.4
        common::ParamType::TYPE_FLOAT,  // paramType
    };

    EXPECT_TRUE(mCanSignalRangeCheckerFloat.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerFloatTest, validate_must_return_false_if_value_less_than_min)
{
    common::SetRequest setRequest{
        0,                              // requestId
        "KEY",                          // key
        {0x33, 0x33, 0x33, 0xc1},       // value = -11.2
        common::ParamType::TYPE_FLOAT,  // paramType
    };

    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerFloatTest, validate_must_return_false_if_value_more_than_max)
{
    common::SetRequest setRequest{
        0,                              // requestId
        "KEY",                          // key
        {0xcd, 0xcc, 0x54, 0x41},       // value = 13.3
        common::ParamType::TYPE_FLOAT,  // paramType
    };

    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerFloatTest, validate_must_return_false_if_value_is_not_4_bytes)
{
    common::SetRequest setRequestLessBytes{
        0,                              // requestId
        "KEY",                          // key
        {0xcd, 0xcc, 0x54},             // value
        common::ParamType::TYPE_FLOAT,  // paramType
    };
    common::SetRequest setRequestMoreBytes{
        0,                               // requestId
        "KEY",                           // key
        {0xcd, 0xcc, 0x54, 0x01, 0x02},  // value
        common::ParamType::TYPE_FLOAT,   // paramType
    };

    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequestLessBytes, mCanSignalConfig));
    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequestMoreBytes, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerFloatTest, validate_must_return_false_if_value_is_not_float)
{
    common::SetRequest setRequestInt{
        0,                            // requestId
        "KEY",                        // key
        {0x41, 0x54, 0xcc, 0xcd},     // value
        common::ParamType::TYPE_INT,  // paramType
    };

    common::SetRequest setRequestRaw{
        0,                            // requestId
        "KEY",                        // key
        {0x41, 0x54, 0xcc, 0xcd},     // value
        common::ParamType::TYPE_RAW,  // paramType
    };

    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequestInt, mCanSignalConfig));
    EXPECT_FALSE(mCanSignalRangeCheckerFloat.validate(setRequestRaw, mCanSignalConfig));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
