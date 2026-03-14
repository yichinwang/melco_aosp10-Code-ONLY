/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockConfigValidityChecker.h"
#include "MockISelfRebootRequester.h"
#include "MockLdtControl.h"
#include "MockLdtSubscription.h"
#include "MockVehicleInfoRequest.h"
#include "MockVehicleInfoStateSubscription.h"
#include "MockVpdClient.h"

#include "StartupSequenceControl.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;
using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StartupSequenceControlTest : public ::testing::Test {
public:
    StartupSequenceControlTest()
        : mStartupSequenceControl{mMockVehicleInfoStateSubscription,
                                  mMockConfigValidityChecker,
                                  mMockLdtSubscription,
                                  mMockVehicleInfoRequest,
                                  mMockLdtControl,
                                  mVpdClient,
                                  mMockISelfRebootRequester}
    {
    }
    ~StartupSequenceControlTest() override;

    NiceMock<MockVehicleInfoStateSubscription> mMockVehicleInfoStateSubscription;
    NiceMock<MockConfigValidityChecker> mMockConfigValidityChecker;
    NiceMock<MockLdtSubscription> mMockLdtSubscription;
    NiceMock<MockVehicleInfoRequest> mMockVehicleInfoRequest;
    NiceMock<MockLdtControl> mMockLdtControl;
    NiceMock<MockVpdClient> mVpdClient;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    StartupSequenceControl mStartupSequenceControl;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartupSequenceControlTest::~StartupSequenceControlTest() {}

TEST_F(StartupSequenceControlTest, StartupStateMachine_must_be_set_to_the_correct_initial_state)
{
    // Because a StateMachine Mock can't be used in this case, the check is done this way:
    // trigger the first expected event, and check if it behaves as expected.

    EXPECT_CALL(mMockVehicleInfoStateSubscription, subscribe(_)).Times(1);

    mStartupSequenceControl.getVehiclePowerStateListener().onAppStartColdboot();
}

TEST_F(StartupSequenceControlTest,
       StartupSequenceControl_must_subscribe_to_ILdtSubscription_in_ctor)
{
    EXPECT_CALL(mMockLdtSubscription, subscribe(_)).Times(1);

    StartupSequenceControl startupSequenceControl{mMockVehicleInfoStateSubscription,
                                                  mMockConfigValidityChecker,
                                                  mMockLdtSubscription,
                                                  mMockVehicleInfoRequest,
                                                  mMockLdtControl,
                                                  mVpdClient,
                                                  mMockISelfRebootRequester};
}

TEST_F(StartupSequenceControlTest,
       StartupSequenceControl_must_unsubscribe_from_ILdtSubscription_in_dtor)
{
    {
        StartupSequenceControl startupSequenceControl{mMockVehicleInfoStateSubscription,
                                                      mMockConfigValidityChecker,
                                                      mMockLdtSubscription,
                                                      mMockVehicleInfoRequest,
                                                      mMockLdtControl,
                                                      mVpdClient,
                                                      mMockISelfRebootRequester};
        EXPECT_CALL(mMockLdtSubscription, unsubscribe(_)).Times(1);
    }
    Mock::VerifyAndClearExpectations(&mMockLdtSubscription);
}

TEST_F(StartupSequenceControlTest,
       StartupSequenceControl_must_unsubscribe_from_IVehicleInfoStateSubscription_in_dtor)
{
    {
        StartupSequenceControl startupSequenceControl{mMockVehicleInfoStateSubscription,
                                                      mMockConfigValidityChecker,
                                                      mMockLdtSubscription,
                                                      mMockVehicleInfoRequest,
                                                      mMockLdtControl,
                                                      mVpdClient,
                                                      mMockISelfRebootRequester};
        EXPECT_CALL(mMockVehicleInfoStateSubscription, unsubscribe(_)).Times(1);
    }
    Mock::VerifyAndClearExpectations(&mMockVehicleInfoStateSubscription);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
