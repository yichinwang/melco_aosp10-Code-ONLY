/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSurfaceFlinger.h"

#include "MockCpuComClient.h"
#include "MockIBootdStateMachine.h"
#include "MockISurfaceflingerDetector.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class WaitSurfaceFlingerTest : public ::testing::Test {
public:
    WaitSurfaceFlingerTest()
        : mWaitSurfaceFlinger{mMockIBootdStateMachine, mMockISurfaceflingerDetector,
                              mMockCpuComClient}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitSurfaceFlingerTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockISurfaceflingerDetector> mMockISurfaceflingerDetector;
    NiceMock<MockCpuComClient> mMockCpuComClient;

    WaitSurfaceFlinger mWaitSurfaceFlinger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitSurfaceFlingerTest::~WaitSurfaceFlingerTest() {}

TEST_F(WaitSurfaceFlingerTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitSurfaceFlinger";
    EXPECT_THAT(mWaitSurfaceFlinger.getName(), StrEq(expectedStateName));
}

TEST_F(WaitSurfaceFlingerTest, must_call_SurfaceflingerDetector_start_in_onEnter_method)
{
    EXPECT_CALL(mMockISurfaceflingerDetector, start()).Times(1);
    mWaitSurfaceFlinger.onEnter();
}

TEST_F(WaitSurfaceFlingerTest, must_call_connect_from_CpuComClient_in_onExit_method)
{
    EXPECT_CALL(mMockCpuComClient, connect()).Times(1);
    mWaitSurfaceFlinger.onExit();
}

TEST_F(
    WaitSurfaceFlingerTest,
    must_switch_to_WaitEarlyShiftPositionNormal_state_in_surfaceflingerAvailable_method_if_earlyCamera_ON)
{
    mBootdFsmContext.setEarlyCameraOn(true);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyShiftPositionNormal))
        .Times(1);
    mWaitSurfaceFlinger.surfaceflingerAvailable();
}

TEST_F(WaitSurfaceFlingerTest,
       must_switch_to_WaitCameraReady_state_in_surfaceflingerAvailable_method_if_earlyCamera_Off)
{
    mBootdFsmContext.setEarlyCameraOn(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitCameraReady)).Times(1);
    mWaitSurfaceFlinger.surfaceflingerAvailable();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
