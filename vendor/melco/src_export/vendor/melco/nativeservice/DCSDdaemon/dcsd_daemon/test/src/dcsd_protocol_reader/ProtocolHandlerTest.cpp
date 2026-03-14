/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleConfigReader.h"
#include "MutexWrapperMock.h"
#include "WaitWrapperMock.h"
#include "devinfo_updater.h"
#include "protocol_handler.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class DataHandlerMock : public DataHandler {
public:
    MOCK_METHOD3(readMessage, int(MessageType, uint8_t*, uint16_t));
};

class DevinfoUpdaterMock : public IDevinfoUpdater {
public:
    MOCK_METHOD1(setDisplayResolutionAndAngle, void(DcsdType));
    MOCK_METHOD0(clearDevinfo, void(void));

private:
};

class ProtocolHandlerTest : public ::testing::Test {
public:
protected:
    NiceMock<WaitWrapperMock> mWaitWrapperMock;
    NiceMock<MutexWrapperMock> mMutexWrapperMock;
    NiceMock<DataHandlerMock> mDataHandlerMock;
    NiceMock<DevinfoUpdaterMock> mDevinfoUpdaterMock;
};

TEST_F(ProtocolHandlerTest, openFdWithExceptionTest)
{
    auto callback = [](const DynByteBuf&) {};

    ProtocolHandler protocolHandler{
        mWaitWrapperMock, mMutexWrapperMock,   callback,
        mDataHandlerMock, mDevinfoUpdaterMock, vehicleconfig::IVehicleConfigReader::create()};
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com