/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DummyStartupState.h"
#include "MockStartupStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Eq;
using ::testing::StrictMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class DummyStartupStateTest : public ::testing::Test {
public:
    DummyStartupStateTest()
        : mDummyStartupState{mMockStartupStateMachine}
    {
    }
    ~DummyStartupStateTest() override;

    StrictMock<MockStartupStateMachine> mMockStartupStateMachine;

    DummyStartupState mDummyStartupState;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
DummyStartupStateTest::~DummyStartupStateTest() {}

TEST_F(DummyStartupStateTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"DummyStartupState"};
    EXPECT_THAT(mDummyStartupState.getName(), Eq(expectedStateName));
}

TEST_F(DummyStartupStateTest, the_state_must_not_call_anything_outside_itself_in_enter_method)
{
    mDummyStartupState.enter();
}

TEST_F(DummyStartupStateTest, the_state_must_not_call_anything_outside_itself_in_exit_method)
{
    mDummyStartupState.exit();
}

TEST_F(DummyStartupStateTest,
       the_state_must_not_call_anything_outside_itself_in_onAppRestart_method)
{
    mDummyStartupState.onAppRestart();
}

TEST_F(DummyStartupStateTest, the_state_must_not_call_anything_outside_itself_in_onAppResume_method)
{
    mDummyStartupState.onAppResume();
}

TEST_F(DummyStartupStateTest,
       the_state_must_not_call_anything_outside_itself_in_onAppStartColdboot_method)
{
    mDummyStartupState.onAppStartColdboot();
}

TEST_F(DummyStartupStateTest,
       the_state_must_not_call_anything_outside_itself_in_onAppStartNa_method)
{
    mDummyStartupState.onAppStartNa();
}

TEST_F(DummyStartupStateTest, the_state_must_not_call_anything_outside_itself_in_onAppStop_method)
{
    mDummyStartupState.onAppStop();
}

TEST_F(DummyStartupStateTest,
       the_state_must_not_call_anything_outside_itself_in_onCancelEvent_method)
{
    mDummyStartupState.onCancelEvent();
}

TEST_F(DummyStartupStateTest,
       the_state_must_not_call_anything_outside_itself_in_vehicleInfoStateDataResponse_method)
{
    const bool anyRequestResult = true;
    mDummyStartupState.vehicleInfoStateDataResponse(anyRequestResult);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
