/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseTimeoutProcessor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <functional>
#include <map>
#include <memory>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::Return;

enum class TimerId;

class SetResponseTimeoutProcessorTest : public ::testing::Test {
public:
    SetResponseTimeoutProcessorTest()
        : mNoResponseTimeoutHandler{[&]() { mCalledFunctionName = "NoResponseTimeoutHandler"; }}
        , mRepeatRequestTimeoutHandler{[&]() {
            mCalledFunctionName = "RepeatRequestTimeoutHandler";
        }}
        , mTimeoutHandlers{{TimerId::WaitForSetRequestResponse, mNoResponseTimeoutHandler},
                           {TimerId::WaitBeforeRepeatSetRequest, mRepeatRequestTimeoutHandler}}
        , mSetResponseTimeoutProcessor{mTimeoutHandlers}
    {
    }
    ~SetResponseTimeoutProcessorTest() override;

    std::function<void()> mNoResponseTimeoutHandler;
    std::function<void()> mRepeatRequestTimeoutHandler;
    const std::map<TimerId, std::function<void()>> mTimeoutHandlers;

    std::string mCalledFunctionName;  // is used to check a function call.

    SetResponseTimeoutProcessor mSetResponseTimeoutProcessor;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SetResponseTimeoutProcessorTest::~SetResponseTimeoutProcessorTest(){};

TEST_F(SetResponseTimeoutProcessorTest, trigger_all_destructors_for_different_memory_types)
{
    auto setResponseTimeoutProcessor{
        std::make_unique<SetResponseTimeoutProcessor>(mTimeoutHandlers)};
}

TEST_F(SetResponseTimeoutProcessorTest,
       must_call_NoResponseTimeoutHandler_if_TimerId_isWaitForSetRequestResponse)
{
    const std::string expectedFunctionName{"NoResponseTimeoutHandler"};
    mSetResponseTimeoutProcessor.onTimeout(TimerId::WaitForSetRequestResponse);
    EXPECT_THAT(mCalledFunctionName, Eq(expectedFunctionName));
}

TEST_F(SetResponseTimeoutProcessorTest,
       must_call_RepeatRequestTimeoutHandler_is_TimerId_is_WaitBeforeRepeatSetRequest)
{
    const std::string expectedFunctionName{"RepeatRequestTimeoutHandler"};
    mSetResponseTimeoutProcessor.onTimeout(TimerId::WaitBeforeRepeatSetRequest);
    EXPECT_THAT(mCalledFunctionName, Eq(expectedFunctionName));
}

TEST_F(SetResponseTimeoutProcessorTest, must_do_nothing_if_TimerId_is_not_registered)
{
    const std::string expectedFunctionName{""};
    mSetResponseTimeoutProcessor.onTimeout(TimerId::InvalidId);
    EXPECT_THAT(mCalledFunctionName, Eq(expectedFunctionName));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
