/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_143778_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_143778_H_

#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "ISM/IsmdClientCreator.h"
#include "ISM/MockICameraDaemonClient.h"
#include "ISMInteraction/IsmDaemonNotifier.h"
#include <chrono>
#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_143778 {
public:
    CACDF_143778()
        : mCameraDaemonClient{std::make_shared<MockICameraDaemonClient>()}
        , mIsmDaemonNotifier{std::make_unique<IsmDaemonNotifier>(mCameraDaemonClient)}
    {
    }
    void setUpSequence()
    {
        using namespace std::chrono_literals;

        EXPECT_CALL(*mCameraDaemonClient, rvcCancelation());
        mIsmDaemonNotifier->onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    }
    std::shared_ptr<MockICameraDaemonClient> mCameraDaemonClient;
    std::unique_ptr<IsmDaemonNotifier> mIsmDaemonNotifier;
};

TEST(CACDF_143778, test)
{
    CACDF_143778 testSuite;
    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_143778_H_