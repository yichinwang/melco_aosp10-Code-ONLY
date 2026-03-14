/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IsmdClientCreator.h"
#include <libbootd/BootdClientCreator.h>
#include <libbootd/ICameraDaemonListener.h>

#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::bootdaemon::lib;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class mock_ICameraDaemonClient_proxy : public ICameraDaemonClient {
    std::shared_ptr<ICameraDaemonClient> mpMockCameraDaemonClient;
    testing::NaggyMock<MockICameraDaemonClient> mDefaultMockNormalRvcClient;

public:
    mock_ICameraDaemonClient_proxy(std::shared_ptr<ICameraDaemonClient> mockCameraDaemonClient)
        : mpMockCameraDaemonClient{mockCameraDaemonClient}
    {
    }

    virtual void cameraReady() override
    {
        if (mpMockCameraDaemonClient) {
            mpMockCameraDaemonClient->cameraReady();
        }
        else {
            mDefaultMockNormalRvcClient.cameraReady();
        }
    }

    virtual void rvcDisplayCompleted() override
    {
        if (mpMockCameraDaemonClient) {
            mpMockCameraDaemonClient->rvcDisplayCompleted();
        }
        else {
            mDefaultMockNormalRvcClient.rvcDisplayCompleted();
        }
    }

    virtual void rvcCancelation() override
    {
        if (mpMockCameraDaemonClient) {
            mpMockCameraDaemonClient->rvcCancelation();
        }
        else {
            mDefaultMockNormalRvcClient.rvcCancelation();
        }
    }
};

static std::weak_ptr<MockICameraDaemonClient> spMockICameraDaemonClient;

static std::weak_ptr<ICameraDaemonListener> sCameraDaemonListener;

static std::weak_ptr<MockBootdClientCreator> spMockBootdClientCreator;

std::shared_ptr<MockBootdClientCreator> getMockBootdClientCreator()
{
    auto mockPtr{spMockBootdClientCreator.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockBootdClientCreator>();
        spMockBootdClientCreator = mockPtr;
    }
    return mockPtr;
}

std::shared_ptr<MockICameraDaemonClient> getMockICameraDaemonClient()
{
    auto mockPtr{spMockICameraDaemonClient.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockICameraDaemonClient>();
        spMockICameraDaemonClient = mockPtr;
    }
    return mockPtr;
}

std::weak_ptr<ICameraDaemonListener> getCameraDaemonListener() { return sCameraDaemonListener; }

}  // namespace normalrvc

std::unique_ptr<ICameraDaemonClient> BootdClientCreator::createCameraDaemonClient(
    std::weak_ptr<ICameraDaemonListener> wCameraDaemonListener)
{
    normalrvc::sCameraDaemonListener = wCameraDaemonListener;
    normalrvc::getMockBootdClientCreator()->createCameraDaemonClient(wCameraDaemonListener);
    return std::make_unique<normalrvc::mock_ICameraDaemonClient_proxy>(
        normalrvc::spMockICameraDaemonClient.lock());
}

}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
