/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHmiClient.h"

#include "EarlyHmiListenerMock.h"
#include "MockSocketClient.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using ::testing::NiceMock;
using ::testing::StrictMock;

class EarlyHmiClientTest : public ::testing::Test {
public:
    EarlyHmiClientTest()
        : mSocketClientMock{std::make_unique<NiceMock<MockSocketClient>>()}
        , mSocketClientMockRaw{mSocketClientMock.get()}
        , mEarlyHmiListenerMock{std::make_shared<StrictMock<EarlyHmiListenerMock>>()}
        , mEarlyHmiClient{std::move(mSocketClientMock), mEarlyHmiListenerMock}
    {
    }

    ~EarlyHmiClientTest() override;

    std::unique_ptr<NiceMock<MockSocketClient>> mSocketClientMock;
    NiceMock<MockSocketClient>* mSocketClientMockRaw;
    std::shared_ptr<StrictMock<EarlyHmiListenerMock>> mEarlyHmiListenerMock;
    EarlyHmiClient mEarlyHmiClient;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
EarlyHmiClientTest::~EarlyHmiClientTest() {}

TEST_F(EarlyHmiClientTest, trigger_all_destructors)
{
    auto earlyHmiClient{std::make_unique<EarlyHmiClient>(
        std::make_unique<NiceMock<MockSocketClient>>(), mEarlyHmiListenerMock)};
}

TEST_F(EarlyHmiClientTest, performsCorrectInitializationInCtor)
{
    using ::testing::_;
    using ::testing::InSequence;

    std::unique_ptr<NiceMock<MockSocketClient>> socketClientMock =
        std::make_unique<NiceMock<MockSocketClient>>();
    NiceMock<MockSocketClient>* socketClientMockRaw = socketClientMock.get();
    std::shared_ptr<StrictMock<EarlyHmiListenerMock>> earlyHmiListenerMock =
        std::make_shared<StrictMock<EarlyHmiListenerMock>>();

    {
        InSequence s;

        EXPECT_CALL(*socketClientMockRaw, setDisconnectListener(_)).Times(1);
        EXPECT_CALL(*socketClientMockRaw, setReceiver(_)).Times(1);
        EXPECT_CALL(*socketClientMockRaw, start()).Times(1);
        EXPECT_CALL(*socketClientMockRaw, send(common::InBootdEvent::earlyHmiSubscribed)).Times(1);
    }

    EarlyHmiClient earlyHmiClient{std::move(socketClientMock), earlyHmiListenerMock};
}

TEST_F(EarlyHmiClientTest, sendsNotifyEarlyHmiReady)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::notifyEarlyHmiReady)).Times(1);

    mEarlyHmiClient.notifyEarlyHmiReady();
}

TEST_F(EarlyHmiClientTest, sendsDisclaimerIsReadyToEnd)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::disclaimerReadyToEnd)).Times(1);

    mEarlyHmiClient.disclaimerIsReadyToEnd();
}

TEST_F(EarlyHmiClientTest, sendsSplashScreenDisplayEnd)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::splashscreenReadyToEnd)).Times(1);

    mEarlyHmiClient.splashScreenDisplayEnd();
}

TEST_F(EarlyHmiClientTest, sendsShutdownScreenDisplayEnd)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::shutdownScreenDisplayEnd))
        .Times(1);

    mEarlyHmiClient.shutdownScreenDisplayEnd();
}

TEST_F(EarlyHmiClientTest, sendsEarlyHmiSubscribedOnConnectionLost)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::earlyHmiSubscribed)).Times(1);

    mEarlyHmiClient.onConnectionLost();
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
