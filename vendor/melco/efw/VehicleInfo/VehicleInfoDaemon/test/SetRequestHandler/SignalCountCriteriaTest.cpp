/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalCountCriteria.h"
#include "ChangeRequestData.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

const uint8_t MAX_MESSAGE_COUNT = 10;

class SignalCountCriteriaTest : public Test {
public:
    SignalCountCriteriaTest()
        : signalCountCriteria{MAX_MESSAGE_COUNT}
    {
    }
    ~SignalCountCriteriaTest();

    SignalCountCriteria signalCountCriteria;
};

/*
 * Define empty desctructor in order to supress out-of-line
 * definition warning.
 */
SignalCountCriteriaTest::~SignalCountCriteriaTest() {}

TEST_F(SignalCountCriteriaTest, trigger_all_destructors_for_different_memory_types)
{
    auto signalCountCriteria{std::make_unique<SignalCountCriteria>(MAX_MESSAGE_COUNT)};
}

TEST_F(SignalCountCriteriaTest, sendingIsNotEligibleOnNewlyCreatedInstance)
{
    EXPECT_FALSE(signalCountCriteria.isSendingEligible());
}

TEST_F(SignalCountCriteriaTest, sendingIsEligibleAfterNumberOfMessageExceedsMaximum)
{
    // criteria should indicate that sending is eligible when it's update by
    // MAX_COUNT + 1 signal
    for (int i = 0; i < MAX_MESSAGE_COUNT + 1; i++) {
        signalCountCriteria.updateState(ChangeRequestData{});
    }
    EXPECT_TRUE(signalCountCriteria.isSendingEligible());
}

TEST_F(SignalCountCriteriaTest, sendingIsNotEligibleAfterClearState)
{
    for (int i = 0; i < MAX_MESSAGE_COUNT + 1; i++) {
        signalCountCriteria.updateState(ChangeRequestData{});
    }
    signalCountCriteria.clearState();
    EXPECT_FALSE(signalCountCriteria.isSendingEligible());
}

TEST_F(SignalCountCriteriaTest, counterIsOneAfterResetWithData)
{
    for (int i = 0; i < MAX_MESSAGE_COUNT; i++) {
        signalCountCriteria.updateState(ChangeRequestData{});
    }
    signalCountCriteria.resetState(ChangeRequestData{});
    for (int i = 0; i < MAX_MESSAGE_COUNT; i++) {
        signalCountCriteria.updateState(ChangeRequestData{});
    }
    EXPECT_TRUE(signalCountCriteria.isSendingEligible());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
