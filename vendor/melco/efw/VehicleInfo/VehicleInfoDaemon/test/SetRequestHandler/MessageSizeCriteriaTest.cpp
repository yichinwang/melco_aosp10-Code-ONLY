/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageSizeCriteria.h"
#include "ChangeRequestData.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

const uint8_t MAX_MESSAGE_SIZE = 100;

class MessageSizeCriteriaTest : public Test {
public:
    MessageSizeCriteriaTest()
        : messageSizeCriteria{MAX_MESSAGE_SIZE}
    {
        changeRequestData.mData = std::vector<uint8_t>(42);
    }
    ~MessageSizeCriteriaTest();

    ChangeRequestData changeRequestData;
    MessageSizeCriteria messageSizeCriteria;
};

/*
 * Define empty desctructor in order to supress out-of-line
 * definition warning.
 */
MessageSizeCriteriaTest::~MessageSizeCriteriaTest() {}

TEST_F(MessageSizeCriteriaTest, trigger_all_destructors_for_different_memory_types)
{
    auto messageSizeCriteria{std::make_unique<MessageSizeCriteria>(MAX_MESSAGE_SIZE)};
}

TEST_F(MessageSizeCriteriaTest, sendingIsNotEligibleOnNewlyCreatedInstance)
{
    EXPECT_FALSE(messageSizeCriteria.isSendingEligible());
}

TEST_F(MessageSizeCriteriaTest, sendingIsNotEligibleWhenSizeLessThanMax)
{
    messageSizeCriteria.updateState(changeRequestData);

    EXPECT_FALSE(messageSizeCriteria.isSendingEligible());
}

TEST_F(MessageSizeCriteriaTest, sendingIsNotEligibleWhenSizeMoreThanMax)
{
    messageSizeCriteria.updateState(changeRequestData);
    messageSizeCriteria.updateState(changeRequestData);
    messageSizeCriteria.updateState(changeRequestData);

    EXPECT_TRUE(messageSizeCriteria.isSendingEligible());
}

TEST_F(MessageSizeCriteriaTest, resetCountsInMessageSize)
{
    // size = 0

    messageSizeCriteria.resetState(changeRequestData);
    // size = 42

    messageSizeCriteria.updateState(changeRequestData);
    // size = 84

    messageSizeCriteria.updateState(changeRequestData);
    // size = 126
    EXPECT_TRUE(messageSizeCriteria.isSendingEligible());
}

TEST_F(MessageSizeCriteriaTest, clearSetsMessageSizeToZero)
{
    // size = 0

    messageSizeCriteria.updateState(changeRequestData);
    // size = 42

    messageSizeCriteria.updateState(changeRequestData);
    // size = 84

    messageSizeCriteria.clearState();
    // size = 0

    messageSizeCriteria.updateState(changeRequestData);
    // size = 42
    EXPECT_FALSE(messageSizeCriteria.isSendingEligible());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
