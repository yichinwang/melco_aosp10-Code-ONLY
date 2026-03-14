/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InBootdEvent.h"
#include "MockICameraDaemonListener.h"
#include "OutBootdEvent.h"

#include "CameraDaemonClientImpl.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using ::testing::NiceMock;
using ::testing::StrictMock;

const std::vector<common::OutBootdEvent> EVENTS{
    common::OutBootdEvent::displayHmiViaEarlyDrm,
    common::OutBootdEvent::displayHmiViaSurfaceflinger,
    common::OutBootdEvent::showStartupAnimationViaEarlyDrm,
    common::OutBootdEvent::showStartupAnimationViaSurfaceflinger,
    common::OutBootdEvent::displayDisclaimerViaEarlyDrm,
    common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm,
    common::OutBootdEvent::displayDisclaimerViaSurfaceflinger,
    common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger,
    common::OutBootdEvent::displayTouchViaEarlyDrm,
    common::OutBootdEvent::displayTouchViaSurfaceflinger,
    common::OutBootdEvent::showBlackScreenViaEarlyDrm,
    common::OutBootdEvent::showBlackScreenViaSurfaceflinger,
    common::OutBootdEvent::showShutdownAnimationViaEarlyDrm,
    common::OutBootdEvent::showShutdownAnimationViaSurfaceflinger,
    common::OutBootdEvent::cancelShutdownAnimation,
    common::OutBootdEvent::showAcceptButton,
    common::OutBootdEvent::finishRole,
    common::OutBootdEvent::endScreen,
    common::OutBootdEvent::switchCameraRole,
    common::OutBootdEvent::switchRoleOfTouchControl};

class CameraDaemonClientImplTest : public ::testing::Test {
protected:
    CameraDaemonClientImplTest()
        : mCameraDaemonListenerMock{std::make_shared<StrictMock<MockICameraDaemonListener>>()}
        , mCameraDaemonClientImpl{mCameraDaemonListenerMock}
    {
    }
    ~CameraDaemonClientImplTest() override;

    std::shared_ptr<StrictMock<MockICameraDaemonListener>> mCameraDaemonListenerMock;
    CameraDaemonClientImpl mCameraDaemonClientImpl;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CameraDaemonClientImplTest::~CameraDaemonClientImplTest() {}

TEST_F(CameraDaemonClientImplTest, trigger_all_destructors)
{
    auto cameraDaemonClientImpl{
        std::make_unique<CameraDaemonClientImpl>(mCameraDaemonListenerMock)};
}

TEST_F(CameraDaemonClientImplTest, switchCameraRoleTest)
{
    EXPECT_CALL(*mCameraDaemonListenerMock, switchCameraRole()).Times(1);
    mCameraDaemonClientImpl.onEventReceived(common::OutBootdEvent::switchCameraRole);
}

TEST_F(CameraDaemonClientImplTest, switchRoleOfTouchControlTest)
{
    EXPECT_CALL(*mCameraDaemonListenerMock, switchRoleOfTouchControl()).Times(1);
    mCameraDaemonClientImpl.onEventReceived(common::OutBootdEvent::switchRoleOfTouchControl);
}

/**
 * This test verifies that any methods will not be called is received wrong event.
 * Strict mock will check it without explisit expectation
 */
TEST_F(CameraDaemonClientImplTest, wrongEventReceivedTest)
{
    for (const auto& event : EVENTS) {
        if (event != common::OutBootdEvent::switchCameraRole &&
            event != common::OutBootdEvent::switchRoleOfTouchControl) {
            mCameraDaemonClientImpl.onEventReceived(event);
        }
    }
}

/**
 * This test verifies that any methods will not be called from invalid listener. Strict mock will
 * check it without explisit expectation
 */
TEST_F(CameraDaemonClientImplTest, invalidListenerTest)
{
    std::shared_ptr<StrictMock<MockICameraDaemonListener>> nullCameraDaemonListenerMock;
    CameraDaemonClientImpl cameraDaemonClientImpl{nullCameraDaemonListenerMock};

    for (const auto& event : EVENTS) {
        cameraDaemonClientImpl.onEventReceived(event);
    }
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
