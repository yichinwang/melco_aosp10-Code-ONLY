/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UniqueSignalCriteria.h"
#include "ChangeRequestData.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

class UniqueSignalCriteriaTest : public Test {
public:
    UniqueSignalCriteriaTest() {}
    ~UniqueSignalCriteriaTest();

    UniqueSignalCriteria uniqueSignalCriteria;
};

/*
 * Define empty desctructor in order to supress out-of-line
 * definition warning.
 */
UniqueSignalCriteriaTest::~UniqueSignalCriteriaTest() {}

TEST_F(UniqueSignalCriteriaTest, trigger_all_destructors_for_different_memory_types)
{
    auto uniqueSignalCriteria{std::make_unique<UniqueSignalCriteria>()};
}

TEST_F(UniqueSignalCriteriaTest, sendingIsNotEligibleOnNewlyCreatedInstance)
{
    EXPECT_FALSE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, sendingIsNotEligibleAfterAddingOneChangeData)
{
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_FALSE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, sendingIsNotEligibleAfterAddingDataWithDifferentSignals)
{
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 1});
    EXPECT_FALSE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, sendingIsEligibleAfterAddingDataWithSameSignals)
{
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_TRUE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, resetForgetsAllSignals)
{
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_TRUE(uniqueSignalCriteria.isSendingEligible());
    uniqueSignalCriteria.resetState(ChangeRequestData{.mSignalId = 0});
    EXPECT_FALSE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, resetCountsInSignalId)
{
    uniqueSignalCriteria.resetState(ChangeRequestData{.mSignalId = 0});
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_TRUE(uniqueSignalCriteria.isSendingEligible());
}

TEST_F(UniqueSignalCriteriaTest, clearStateClearsSet)
{
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_TRUE(uniqueSignalCriteria.isSendingEligible());
    uniqueSignalCriteria.clearState();
    uniqueSignalCriteria.updateState(ChangeRequestData{.mSignalId = 0});
    EXPECT_FALSE(uniqueSignalCriteria.isSendingEligible());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
