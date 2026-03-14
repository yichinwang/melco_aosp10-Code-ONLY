/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDaemonClient.h"

#include "MockICameraDaemonListener.h"
#include "MockSocketClient.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using ::testing::NiceMock;
using ::testing::StrictMock;

class CameraDaemonClientTest : public ::testing::Test {
public:
    CameraDaemonClientTest()
        : mSocketClientMock{std::make_unique<NiceMock<MockSocketClient>>()}
        , mSocketClientMockRaw{mSocketClientMock.get()}
        , mCameraDaemonListenerMock{std::make_shared<StrictMock<MockICameraDaemonListener>>()}
        , mCameraDaemonClient{std::move(mSocketClientMock), mCameraDaemonListenerMock}
    {
    }

    ~CameraDaemonClientTest() override;

    std::unique_ptr<NiceMock<MockSocketClient>> mSocketClientMock;
    NiceMock<MockSocketClient>* mSocketClientMockRaw;
    std::shared_ptr<StrictMock<MockICameraDaemonListener>> mCameraDaemonListenerMock;
    CameraDaemonClient mCameraDaemonClient;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CameraDaemonClientTest::~CameraDaemonClientTest() {}

TEST_F(CameraDaemonClientTest, trigger_all_destructors)
{
    auto cameraDaemonClient{std::make_unique<CameraDaemonClient>(
        std::make_unique<NiceMock<MockSocketClient>>(), mCameraDaemonListenerMock)};
}

TEST_F(CameraDaemonClientTest, performsCorrectInitializationInCtor)
{
    using ::testing::_;
    using ::testing::InSequence;

    std::unique_ptr<NiceMock<MockSocketClient>> socketClientMock =
        std::make_unique<NiceMock<MockSocketClient>>();
    NiceMock<MockSocketClient>* socketClientMockRaw = socketClientMock.get();
    std::shared_ptr<StrictMock<MockICameraDaemonListener>> cameraDaemonListenerMock =
        std::make_shared<StrictMock<MockICameraDaemonListener>>();

    {
        InSequence s;

        EXPECT_CALL(*socketClientMockRaw, setDisconnectListener(_)).Times(1);
        EXPECT_CALL(*socketClientMockRaw, setReceiver(_)).Times(1);
        EXPECT_CALL(*socketClientMockRaw, start()).Times(1);
        EXPECT_CALL(*socketClientMockRaw, send(common::InBootdEvent::cameraDaemonSubscribed))
            .Times(1);
    }

    CameraDaemonClient cameraDaemonClient{std::move(socketClientMock), cameraDaemonListenerMock};
}

TEST_F(CameraDaemonClientTest, sendsCameraReadyEvent)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::cameraReady)).Times(1);
    mCameraDaemonClient.cameraReady();
}

TEST_F(CameraDaemonClientTest, sendsRvcDisplayCompletedEvent)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::rvcDisplayCompleted)).Times(1);
    mCameraDaemonClient.rvcDisplayCompleted();
}

TEST_F(CameraDaemonClientTest, sendsRvcCancelationEvent)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::rvcCancelation)).Times(1);
    mCameraDaemonClient.rvcCancelation();
}

TEST_F(CameraDaemonClientTest, sendsCameraDaemonSubscribedOnConnectionLost)
{
    EXPECT_CALL(*mSocketClientMockRaw, send(common::InBootdEvent::cameraDaemonSubscribed)).Times(1);
    mCameraDaemonClient.onConnectionLost();
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
