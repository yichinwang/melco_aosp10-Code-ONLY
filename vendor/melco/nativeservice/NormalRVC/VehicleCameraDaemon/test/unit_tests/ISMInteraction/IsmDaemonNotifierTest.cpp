/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ISMInteraction/IsmDaemonNotifier.h"
#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "ISM/IsmdClientCreator.h"
#include "ISM/MockICameraDaemonClient.h"
#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::NiceMock;
using namespace std::chrono_literals;

class IsmDaemonNotifierTest : public ::testing::Test {
protected:
    IsmDaemonNotifierTest()
    {
        mCameraDaemonClient = std::make_shared<MockICameraDaemonClient>();
        mIsmDaemonNotifier = std::make_unique<IsmDaemonNotifier>(mCameraDaemonClient);
    }
    std::shared_ptr<MockICameraDaemonClient> mCameraDaemonClient;
    std::unique_ptr<IsmDaemonNotifier> mIsmDaemonNotifier;
};

TEST_F(IsmDaemonNotifierTest, onCameraEvent_rvcDisplayCompleted)
{
    EXPECT_CALL(*mCameraDaemonClient, rvcDisplayCompleted());
    mIsmDaemonNotifier->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(IsmDaemonNotifierTest, onCameraEvent_rvcCancelation)
{
    EXPECT_CALL(*mCameraDaemonClient, rvcCancelation());
    mIsmDaemonNotifier->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
}

TEST_F(IsmDaemonNotifierTest, isRoleChanged)
{
    mIsmDaemonNotifier->onRoleChanged();
    EXPECT_CALL(*mCameraDaemonClient, rvcDisplayCompleted()).Times(0);
    mIsmDaemonNotifier->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com