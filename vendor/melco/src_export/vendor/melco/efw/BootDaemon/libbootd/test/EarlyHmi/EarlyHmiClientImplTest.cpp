/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "EarlyHmiClientImpl.h"
#include "EarlyHmiListenerMock.h"
#include "InBootdEvent.h"
#include "OutBootdEvent.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using ::testing::StrictMock;

const std::vector<common::OutBootdEvent> wrongEvents{
    common::OutBootdEvent::switchCameraRole,
    common::OutBootdEvent::switchRoleOfTouchControl,
};

const std::vector<common::OutBootdEvent> EVENTS{
    common::OutBootdEvent::displayHmiViaEarlyDrm,
    common::OutBootdEvent::displayHmiViaSurfaceflinger,
    common::OutBootdEvent::showStartupAnimationViaEarlyDrm,
    common::OutBootdEvent::showStartupAnimationViaSurfaceflinger,
    common::OutBootdEvent::displaySplashScreenViaSurfaceflinger,
    common::OutBootdEvent::displayDisclaimerViaEarlyDrm,
    common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm,
    common::OutBootdEvent::displayDisclaimerViaSurfaceflinger,
    common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger,
    common::OutBootdEvent::displayTouchViaEarlyDrm,
    common::OutBootdEvent::displayTouchViaSurfaceflinger,
    common::OutBootdEvent::hideTouchScreen,
    common::OutBootdEvent::showBlackScreenViaEarlyDrm,
    common::OutBootdEvent::showBlackScreenViaSurfaceflinger,
    common::OutBootdEvent::showShutdownAnimationViaEarlyDrm,
    common::OutBootdEvent::showShutdownAnimationViaSurfaceflinger,
    common::OutBootdEvent::cancelShutdownAnimation,
    common::OutBootdEvent::showAcceptButton,
    common::OutBootdEvent::finishRole,
    common::OutBootdEvent::endScreen,
    common::OutBootdEvent::switchCameraRole,
    common::OutBootdEvent::switchRoleOfTouchControl,
};

class EarlyHmiClientImplTest : public ::testing::Test {
public:
    EarlyHmiClientImplTest();

    std::shared_ptr<StrictMock<EarlyHmiListenerMock>> mEarlyHmiListenerMock;
    EarlyHmiClientImpl mEarlyHmiClientImpl;
};

EarlyHmiClientImplTest::EarlyHmiClientImplTest()
    : mEarlyHmiListenerMock(std::make_shared<StrictMock<EarlyHmiListenerMock>>())
    , mEarlyHmiClientImpl(mEarlyHmiListenerMock)
{
}

TEST_F(EarlyHmiClientImplTest, trigger_all_destructors)
{
    auto earlyHmiClientImpl{std::make_unique<EarlyHmiClientImpl>(mEarlyHmiListenerMock)};
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayHmiViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayHmiViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayHmiViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayHmiViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayHmiViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayHmiViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showStartupAnimationViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showStartupAnimationViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::showStartupAnimationViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showStartupAnimationViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showStartupAnimationViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(
        common::OutBootdEvent::showStartupAnimationViaSurfaceflinger);
}

TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displaySplashScreenViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displaySplashScreenViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(
        common::OutBootdEvent::displaySplashScreenViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayDisclaimerViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayDisclaimerViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayDisclaimerViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayDisclaimerWithAcceptButtonViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayDisclaimerWithAcceptButtonViaEarlyDrm())
        .Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(
        common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayDisclaimerViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayDisclaimerViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayDisclaimerViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest,
       onEventReceived_calls_displayDisclaimerWithAcceptButtonViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayDisclaimerWithAcceptButtonViaSurfaceflinger())
        .Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(
        common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayTouchViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayTouchViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayTouchViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_displayTouchViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), displayTouchViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::displayTouchViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_hideTouchScreen)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), hideTouchScreen()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::hideTouchScreen);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showBlackScreenViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showBlackScreenViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::showBlackScreenViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showBlackScreenViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showBlackScreenViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::showBlackScreenViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showShutdownAnimationViaEarlyDrm)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showShutdownAnimationViaEarlyDrm()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::showShutdownAnimationViaEarlyDrm);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showShutdownAnimationViaSurfaceflinger)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showShutdownAnimationViaSurfaceflinger()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(
        common::OutBootdEvent::showShutdownAnimationViaSurfaceflinger);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_cancelShutdownAnimation)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), cancelShutdownAnimation()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::cancelShutdownAnimation);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_showAcceptButton)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), showAcceptButton()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::showAcceptButton);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_finishRole)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), finishRole()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::finishRole);
}

/**
 * Verifies that the function onEventReceived() calls only the corresponding function
 * from the interface IEarlyHmiListener according do received event
 * and do not call any other function.
 */
TEST_F(EarlyHmiClientImplTest, onEventReceived_calls_endScreen)
{
    // Expectation
    EXPECT_CALL(*mEarlyHmiListenerMock.get(), endScreen()).Times(1);

    // Action
    mEarlyHmiClientImpl.onEventReceived(common::OutBootdEvent::endScreen);
}

/**
 * This test verifies that any methods will not be called from invalid listener. Strict mock will
 * check it without explisit expectation
 */
TEST_F(EarlyHmiClientImplTest, invalidListenerTest)
{
    std::shared_ptr<StrictMock<EarlyHmiListenerMock>> nullEarlyHmiListenerMock;
    EarlyHmiClientImpl earlyHmiClientImpl{nullEarlyHmiListenerMock};

    for (const auto& event : EVENTS) {
        earlyHmiClientImpl.onEventReceived(event);
    }
}

/**
 * This test verifies that any methods will not be called is received wrong event.
 * Strict mock will check it without explisit expectation
 */
TEST_F(EarlyHmiClientImplTest, wrongEventReceivedTest)
{
    for (const auto& event : wrongEvents) {
        mEarlyHmiClientImpl.onEventReceived(event);
    }
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
