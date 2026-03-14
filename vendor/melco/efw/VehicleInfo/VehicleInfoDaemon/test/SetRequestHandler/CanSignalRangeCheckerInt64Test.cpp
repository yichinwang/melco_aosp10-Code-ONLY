/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerInt64.h"
#include "CanSignalConfig.h"
#include <SetRequest.h>

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>

#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class CanSignalRangeCheckerInt64Test : public Test {
protected:
    CanSignalRangeCheckerInt64Test()
        : mCanSignalRangeCheckerInt64{mDataPacker}
    {
    }
    ~CanSignalRangeCheckerInt64Test() override;

    const CanSignalConfig mGivenConfig{{}, {}, {}, {}, {}, {}, 125, 127, {}, {}};

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    CanSignalRangeCheckerInt64 mCanSignalRangeCheckerInt64;
};

TEST_F(CanSignalRangeCheckerInt64Test, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalRangeCheckerInt64{std::make_unique<CanSignalRangeCheckerInt64>(mDataPacker)};
}

CanSignalRangeCheckerInt64Test::~CanSignalRangeCheckerInt64Test() {}

TEST_F(CanSignalRangeCheckerInt64Test, validate_sucssess)
{
    // 126; 8 bytes
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111110, 0, 0, 0, 0, 0, 0, 0}, common::ParamType::TYPE_INT64};

    ASSERT_TRUE(mCanSignalRangeCheckerInt64.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerInt64Test, validate_invalidDataType)
{
    // 126; 4 bytes; TYPE_RAW instead of INT64
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111110, 0, 0, 0}, common::ParamType::TYPE_RAW};

    ASSERT_FALSE(mCanSignalRangeCheckerInt64.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerInt64Test, validate_outOfRangeMin)
{
    // 124; 8 bytes;
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111100, 0, 0, 0, 0, 0, 0, 0}, common::ParamType::TYPE_INT64};

    ASSERT_FALSE(mCanSignalRangeCheckerInt64.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerInt64Test, validate_outOfRangeMax)
{
    // 128; 8 bytes;
    const common::SetRequest givenSetRequest{
        {}, {}, {0b10000000, 0, 0, 0, 0, 0, 0, 0}, common::ParamType::TYPE_INT64};

    ASSERT_FALSE(mCanSignalRangeCheckerInt64.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerInt64Test, validate_invalidSize)
{
    // 126; 1 byte;
    const common::SetRequest givenSetRequest{{}, {}, {0b01111110}, common::ParamType::TYPE_INT64};

    ASSERT_FALSE(mCanSignalRangeCheckerInt64.validate(givenSetRequest, mGivenConfig));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
