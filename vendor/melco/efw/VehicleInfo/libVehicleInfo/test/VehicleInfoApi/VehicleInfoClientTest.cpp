/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoClient.h"

#include "IVehicleInfoClient.h"
#include "IVehicleInfoListenerMock.h"
#include "SocketMock.h"
#include <GetResponse.h>

#include <cstdint>
#include <future>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>
#include <string>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

class VehicleInfoClientTest : public ::testing::Test {
protected:
    VehicleInfoClientTest()
        : mVehicleInfoListenerMockPtr{std::make_shared<NiceMock<IVehicleInfoListenerMock>>()}
        , mRawVehicleInfoListener{mVehicleInfoListenerMockPtr.get()}
        , mSocketMockPtr{std::make_unique<NiceMock<SocketMock>>()}
        , mRawSocketMock{mSocketMockPtr.get()}
        , mVehicleInfoClient{std::move(mSocketMockPtr)}
    {
        ON_CALL(*mRawSocketMock, valid()).WillByDefault(Return(false));
    }

    std::string mChannelName{"channelName"};
    std::string mFrameName{"frameName"};
    std::string mSignalName{"parameter"};
    std::vector<uint8_t> mOutData{1, 2, 3, 4, 5};
    std::vector<uint8_t> mInData{};

    std::shared_ptr<NiceMock<IVehicleInfoListenerMock>> mVehicleInfoListenerMockPtr;
    const NiceMock<IVehicleInfoListenerMock>* mRawVehicleInfoListener;

    std::unique_ptr<NiceMock<SocketMock>> mSocketMockPtr;
    const NiceMock<SocketMock>* mRawSocketMock;

    VehicleInfoClient mVehicleInfoClient;
};

TEST_F(VehicleInfoClientTest, must_call_connect_method_during_client_creation)
{
    std::unique_ptr<NiceMock<SocketMock>> socketPtr = std::make_unique<NiceMock<SocketMock>>();
    auto rawSocketPtr = socketPtr.get();

    EXPECT_CALL(*rawSocketPtr, connect(_)).Times(1);

    VehicleInfoClient client{std::move(socketPtr)};
}

TEST_F(VehicleInfoClientTest, must_call_disconnect_method_during_client_destruction)
{
    std::unique_ptr<NiceMock<SocketMock>> socketPtr = std::make_unique<NiceMock<SocketMock>>();
    auto rawSocketPtr = socketPtr.get();

    EXPECT_CALL(*rawSocketPtr, connect(_)).Times(1);
    EXPECT_CALL(*rawSocketPtr, disconnect()).Times(2);

    {
        VehicleInfoClient client{std::move(socketPtr)};
    }
}

TEST_F(VehicleInfoClientTest, must_successfully_register_listener)
{
    std::unique_ptr<NiceMock<SocketMock>> socketPtr = std::make_unique<NiceMock<SocketMock>>();
    std::shared_ptr<NiceMock<IVehicleInfoListenerMock>> listenerMock =
        std::make_shared<NiceMock<IVehicleInfoListenerMock>>();

    VehicleInfoClient client{std::move(socketPtr)};
    client.registerNotificationListener(listenerMock);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_get_method_with_vector)
{
    std::vector<uint8_t> data{};
    mVehicleInfoClient.get(mChannelName, mFrameName, mSignalName, data);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_get_method_with_int32_t)
{
    int32_t value{};
    mVehicleInfoClient.get(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_get_method_with_int64_t)
{
    int64_t value{};
    mVehicleInfoClient.get(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_get_method_with_float)
{
    float value{};
    mVehicleInfoClient.get(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_set_method_with_vector)
{
    std::vector<uint8_t> data{};
    (void)mVehicleInfoClient.set(mChannelName, mFrameName, mSignalName, data);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_set_method_with_int32_t)
{
    int32_t value{};
    (void)mVehicleInfoClient.set(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_set_method_with_int64_t)
{
    int64_t value{};
    (void)mVehicleInfoClient.set(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_set_method_with_float)
{
    float value{};
    (void)mVehicleInfoClient.set(mChannelName, mFrameName, mSignalName, value);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_subscribe_method)
{
    (void)mVehicleInfoClient.subscribe(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_subscribeInt_method)
{
    (void)mVehicleInfoClient.subscribeInt(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_subscribeInt64_method)
{
    (void)mVehicleInfoClient.subscribeInt64(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_subscribeFloat_method)
{
    (void)mVehicleInfoClient.subscribeFloat(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_unsubscribe_method)
{
    (void)mVehicleInfoClient.unsubscribe(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_unsubscribeInt_method)
{
    (void)mVehicleInfoClient.unsubscribeInt(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_unsubscribeInt64_method)
{
    (void)mVehicleInfoClient.unsubscribeInt64(mChannelName, mFrameName, mSignalName);
}

TEST_F(VehicleInfoClientTest, must_provide_possibility_to_call_unsubscribeFloat_method)
{
    (void)mVehicleInfoClient.unsubscribeFloat(mChannelName, mFrameName, mSignalName);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
