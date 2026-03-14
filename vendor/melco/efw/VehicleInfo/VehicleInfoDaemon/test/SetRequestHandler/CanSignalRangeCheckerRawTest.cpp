/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerRaw.h"
#include "CanSignalConfig.h"
#include "SetRequest.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using testing::Test;

class CanSignalRangeCheckerRawTest : public Test {
protected:
    const CanSignalConfig mCanSignalConfig{{}, {}, {}, {}, {}, {}, {}, {}, {}, {}};
    common::SetRequest setRequest;
    CanSignalRangeCheckerRaw mCanSignalRangeCheckerRaw;
};

TEST_F(CanSignalRangeCheckerRawTest, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalRangeCheckerRaw{std::make_unique<CanSignalRangeCheckerRaw>()};
}

TEST_F(CanSignalRangeCheckerRawTest, validate_must_return_true_if_type_is_raw)
{
    ASSERT_TRUE(mCanSignalRangeCheckerRaw.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerRawTest, validate_must_return_false_if_type_is_int)
{
    setRequest.mType = common::ParamType::TYPE_INT;
    ASSERT_FALSE(mCanSignalRangeCheckerRaw.validate(setRequest, mCanSignalConfig));
}

TEST_F(CanSignalRangeCheckerRawTest, validate_must_return_false_if_type_is_float)
{
    setRequest.mType = common::ParamType::TYPE_FLOAT;
    ASSERT_FALSE(mCanSignalRangeCheckerRaw.validate(setRequest, mCanSignalConfig));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
