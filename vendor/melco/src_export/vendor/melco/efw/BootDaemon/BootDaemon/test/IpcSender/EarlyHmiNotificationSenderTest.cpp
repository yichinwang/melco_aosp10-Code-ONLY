/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Message.h>

#include "IClientIdProviderMock.h"
#include <EarlyHmiNotificationSender.h>

#include "IRawMessageSenderMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using com::mitsubishielectric::ahu::common::Message;
using ::testing::NiceMock;
using ::testing::Return;

class EarlyHmiNotificationSenderTest : public ::testing::Test {
public:
    EarlyHmiNotificationSenderTest()
        : mEarlyHmiNotificationSender{mRawMessageSenderMock, mClientIdProviderMock}
    {
    }
    ~EarlyHmiNotificationSenderTest();

    void SetUp() override
    {
        EXPECT_CALL(mClientIdProviderMock, getClientId(ClientType::EarlyHmi))
            .WillOnce(Return(mDefaultClientId));
    }

    const ClientId mDefaultClientId;
    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientIdProviderMock;

    EarlyHmiNotificationSender mEarlyHmiNotificationSender;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
EarlyHmiNotificationSenderTest::~EarlyHmiNotificationSenderTest() {}

TEST_F(EarlyHmiNotificationSenderTest, trigger_all_destructors)
{
    // Prevent failure due to EXPECT_CALL setted in SetUp
    mClientIdProviderMock.getClientId(ClientType::EarlyHmi);

    auto earlyHmiNotificationSender{
        std::make_unique<EarlyHmiNotificationSender>(mRawMessageSenderMock, mClientIdProviderMock)};
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_event_displayHmiViaEarlyDrm)
{
    const auto testEvent = common::OutBootdEvent::displayHmiViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayHmiViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displayHmiViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::displayHmiViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayHmiViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showStartupAnimationViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::showStartupAnimationViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showStartupAnimationViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showStartupAnimationViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::showStartupAnimationViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showStartupAnimationViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displaySplashScreenViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::displaySplashScreenViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displaySplashScreenViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displayDisclaimerViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::displayDisclaimerViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayDisclaimerViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest,
       should_send_displayDisclaimerWithAcceptButtonViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayDisclaimerWithAcceptButtonViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displayDisclaimerViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::displayDisclaimerViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayDisclaimerViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest,
       should_send_displayDisclaimerWithAcceptButtonViaSurfaceflinger_message)
{
    const auto testEvent =
        common::OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayDisclaimerWithAcceptButtonViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displayTouchViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::displayTouchViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayTouchViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_displayTouchViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::displayTouchViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_hideTouchScreen_message)
{
    const auto testEvent = common::OutBootdEvent::hideTouchScreen;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.hideTouchScreen();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showBlackScreenViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::showBlackScreenViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showBlackScreenViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showBlackScreenViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::showBlackScreenViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showBlackScreenViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showShutdownAnimationViaEarlyDrm_message)
{
    const auto testEvent = common::OutBootdEvent::showShutdownAnimationViaEarlyDrm;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showShutdownAnimationViaEarlyDrm();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showShutdownAnimationViaSurfaceflinger_message)
{
    const auto testEvent = common::OutBootdEvent::showShutdownAnimationViaSurfaceflinger;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showShutdownAnimationViaSurfaceflinger();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_cancelShutdownAnimation_message)
{
    const auto testEvent = common::OutBootdEvent::cancelShutdownAnimation;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.cancelShutdownAnimation();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_showAcceptButton_message)
{
    const auto testEvent = common::OutBootdEvent::showAcceptButton;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.showAcceptButton();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_finishRole_message)
{
    const auto testEvent = common::OutBootdEvent::finishRole;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.finishRole();
}

TEST_F(EarlyHmiNotificationSenderTest, should_send_endScreen_message)
{
    const auto testEvent = common::OutBootdEvent::endScreen;

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mEarlyHmiNotificationSender.endScreen();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
