/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerInt.h"

#include "CanSignalConfig.h"
#include <SetRequest.h>

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class CanSignalRangeCheckerIntTest : public Test {
protected:
    CanSignalRangeCheckerIntTest()
        : mCanSignalRangeCheckerInt{mDataPacker}
    {
    }
    ~CanSignalRangeCheckerIntTest() override;

    const CanSignalConfig mGivenConfig{{}, {}, {}, {}, {}, {}, 125, 127, {}, {}};

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    CanSignalRangeCheckerInt mCanSignalRangeCheckerInt;
};

CanSignalRangeCheckerIntTest::~CanSignalRangeCheckerIntTest() {}

TEST_F(CanSignalRangeCheckerIntTest, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalRangeCheckerInt{std::make_unique<CanSignalRangeCheckerInt>(mDataPacker)};
}

TEST_F(CanSignalRangeCheckerIntTest, validate_sucssess)
{
    // 126; 4 bytes
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111110, 0, 0, 0}, common::ParamType::TYPE_INT};

    ASSERT_TRUE(mCanSignalRangeCheckerInt.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerIntTest, validate_invalidDataType)
{
    // 126; 4 bytes; TYPE_RAW instead of INT
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111110, 0, 0, 0}, common::ParamType::TYPE_RAW};

    ASSERT_FALSE(mCanSignalRangeCheckerInt.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerIntTest, validate_outOfRangeMin)
{
    // 124; 4 bytes;
    const common::SetRequest givenSetRequest{
        {}, {}, {0b01111100, 0, 0, 0}, common::ParamType::TYPE_INT};

    ASSERT_FALSE(mCanSignalRangeCheckerInt.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerIntTest, validate_outOfRangeMax)
{
    // 128; 4 bytes;
    const common::SetRequest givenSetRequest{
        {}, {}, {0b10000000, 0, 0, 0}, common::ParamType::TYPE_INT};

    ASSERT_FALSE(mCanSignalRangeCheckerInt.validate(givenSetRequest, mGivenConfig));
}

TEST_F(CanSignalRangeCheckerIntTest, validate_invalidSize)
{
    // 126; 1 byte;
    const common::SetRequest givenSetRequest{{}, {}, {0b01111110}, common::ParamType::TYPE_INT};

    ASSERT_FALSE(mCanSignalRangeCheckerInt.validate(givenSetRequest, mGivenConfig));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
