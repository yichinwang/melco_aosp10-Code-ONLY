/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICpuCom.h"

#include "CpuCom.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<cpucom::mock_ICpuCom> spMockICpuCom;

class mock_ICpuCom_proxy : public cpucom::ICpuCom {
    std::shared_ptr<cpucom::ICpuCom> mpMock_ICpuCom;
    NaggyMock<cpucom::mock_ICpuCom> mDefaultMock_ICpuCom;

public:
    mock_ICpuCom_proxy(std::shared_ptr<cpucom::ICpuCom> mockCpuCom)
        : mpMock_ICpuCom{mockCpuCom}
    {
    }

    virtual void send(const common::CpuCommand& command, const std::vector<uint8_t>& data) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->send(command, data);
        }
        else {
            mDefaultMock_ICpuCom.send(command, data);
        }
    }
    virtual void subscribe(const common::CpuCommand& command,
                           cpucom::ICpuCommandListener* listener) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->subscribe(command, listener);
        }
        else {
            mDefaultMock_ICpuCom.subscribe(command, listener);
        }
    }
    virtual void subscribe(const std::list<common::CpuCommand>& commands,
                           cpucom::ICpuCommandListener* listener) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->subscribe(commands, listener);
        }
        else {
            mDefaultMock_ICpuCom.subscribe(commands, listener);
        }
    }
    virtual void unsubscribe(const common::CpuCommand& command,
                             cpucom::ICpuCommandListener* listener) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->unsubscribe(command, listener);
        }
        else {
            mDefaultMock_ICpuCom.unsubscribe(command, listener);
        }
    }
    virtual void unsubscribe(const std::list<common::CpuCommand>& commands,
                             cpucom::ICpuCommandListener* listener) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->unsubscribe(commands, listener);
        }
        else {
            mDefaultMock_ICpuCom.unsubscribe(commands, listener);
        }
    }
    virtual void setErrorCallback(cpucom::ICpuCommandErrorListener* callback) override
    {
        if (mpMock_ICpuCom) {
            mpMock_ICpuCom->setErrorCallback(callback);
        }
        else {
            mDefaultMock_ICpuCom.setErrorCallback(callback);
        }
    }
};

std::shared_ptr<cpucom::mock_ICpuCom> getMockICpuCom()
{
    auto mockPtr{spMockICpuCom.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<cpucom::mock_ICpuCom>();
        spMockICpuCom = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc

std::unique_ptr<cpucom::ICpuCom> cpucom::ICpuCom::create()
{
    return std::unique_ptr<ICpuCom>{
        new normalrvc::mock_ICpuCom_proxy{normalrvc::spMockICpuCom.lock()}};
}
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
