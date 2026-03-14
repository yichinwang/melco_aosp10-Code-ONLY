/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ClientCreator.h>
#include <PowerManagement/MockNativeClient.h>

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class mock_INativeClient_proxy : public vehiclepwrmgr::lib::INativeClient {
    std::shared_ptr<INativeClient> mpMockNativeClient;
    NaggyMock<MockINativeClient> mDefaultMockNativeClient;

public:
    mock_INativeClient_proxy(std::shared_ptr<INativeClient> mockNativeClient)
        : mpMockNativeClient{mockNativeClient}
    {
    }

    virtual vehiclepwrmgr::common::EVpdState GetVPDState() override
    {
        if (mpMockNativeClient) {
            return mpMockNativeClient->GetVPDState();
        }
        return mDefaultMockNativeClient.GetVPDState();
    }

    virtual void stopProcessingComplete() override
    {
        if (mpMockNativeClient) {
            mpMockNativeClient->stopProcessingComplete();
        }
        else {
            mDefaultMockNativeClient.stopProcessingComplete();
        }
    }

    virtual void subscribe(vehiclepwrmgr::lib::INativeCallback* callback) override
    {
        if (mpMockNativeClient) {
            mpMockNativeClient->subscribe(callback);
        }
        else {
            mDefaultMockNativeClient.subscribe(callback);
        }
    }

    virtual void unsubscribe() override
    {
        if (mpMockNativeClient) {
            mpMockNativeClient->unsubscribe();
        }
        else {
            mDefaultMockNativeClient.unsubscribe();
        }
    }
};

static std::weak_ptr<MockINativeClient> spMockINativeClient;

std::shared_ptr<MockINativeClient> getMockINativeClient()
{
    auto mockPtr{spMockINativeClient.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockINativeClient>();
        spMockINativeClient = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc

vehiclepwrmgr::lib::INativeClient* vehiclepwrmgr::lib::ClientCreator::CreateNativeClient()
{
    return new normalrvc::mock_INativeClient_proxy{normalrvc::spMockINativeClient.lock()};
}

}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
