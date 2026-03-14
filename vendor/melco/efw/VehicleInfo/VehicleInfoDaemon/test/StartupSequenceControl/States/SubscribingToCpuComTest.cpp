/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscribingToCpuCom.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "MockVehicleInfoResponseListener.h"
#include "MockVehicleInfoStateSubscription.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Ref;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class SubscribingToCpuComTest : public ::testing::Test {
protected:
    SubscribingToCpuComTest()
        : mMockConfigCheck{std::make_unique<NiceMock<MockStartupState>>()}
        , mConfigCheck{mMockConfigCheck.get()}
        , mSubscribingToCpuCom{mMockStartupStateMachine, mMockStartupStatesFactory,
                               mMockVehicleInfoStateSubscription, mMockVehicleInfoResponseListener}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::ConfigCheck))
            .WillByDefault(Return(ByMove(std::move(mMockConfigCheck))));
    }
    ~SubscribingToCpuComTest() override;

    std::unique_ptr<MockStartupState> mMockConfigCheck;
    MockStartupState* const mConfigCheck;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockVehicleInfoStateSubscription> mMockVehicleInfoStateSubscription;
    NiceMock<MockVehicleInfoResponseListener> mMockVehicleInfoResponseListener;

    SubscribingToCpuCom mSubscribingToCpuCom;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SubscribingToCpuComTest::~SubscribingToCpuComTest() {}

TEST_F(SubscribingToCpuComTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"SubscribingToCpuCom"};
    EXPECT_THAT(mSubscribingToCpuCom.getName(), Eq(expectedStateName));
}

TEST_F(SubscribingToCpuComTest,
       must_subscribe_IVehicleInfoResponseListener_to_IVehicleInfoStateSubscription_in_enter_method)
{
    EXPECT_CALL(mMockVehicleInfoStateSubscription, subscribe(Ref(mMockVehicleInfoResponseListener)))
        .Times(1);
    mSubscribingToCpuCom.enter();
}

TEST_F(SubscribingToCpuComTest, state_must_be_set_to_ConfigCheck_in_enter_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mConfigCheck)).Times(1);
    mSubscribingToCpuCom.enter();
}

TEST_F(SubscribingToCpuComTest, setState_must_be_the_last_method_to_call_in_enter_method)
{
    ::testing::Sequence s1;
    EXPECT_CALL(mMockVehicleInfoStateSubscription, subscribe(_)).InSequence(s1);
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).InSequence(s1);
    mSubscribingToCpuCom.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
