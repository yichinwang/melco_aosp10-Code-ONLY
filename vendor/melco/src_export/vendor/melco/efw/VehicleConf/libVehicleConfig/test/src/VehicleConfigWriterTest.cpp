/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigWriter.h"
#include "MessengerWrapperMock.h"

#include <functional>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using std::placeholders::_1;
using std::placeholders::_2;
using std::placeholders::_3;
using ::testing::_;
using ::testing::Invoke;
using ::testing::Return;
using ::testing::SaveArg;

class VehicleConfigWriterTest : public ::testing::Test {
public:
    VehicleConfigWriterTest()
    {
        auto messengerWrapperMockUniquePtr{std::make_unique<MessengerWrapperMock>()};
        mMessengerWrapperMockPtr = messengerWrapperMockUniquePtr.get();

        VehicleConfigWriter<MessengerWrapperMock>* vehicleConfigWriterPtr{};
        auto getResultFunction = &VehicleConfigWriter<MessengerWrapperMock>::onResult;
        EXPECT_CALL(*mMessengerWrapperMockPtr,
                    setMessageHandler(VehicleConfigMessageID::SetByteResult, getResultFunction, _))
            .WillOnce(SaveArg<2>(&vehicleConfigWriterPtr));
        EXPECT_CALL(*mMessengerWrapperMockPtr,
                    setMessageHandler(VehicleConfigMessageID::SetIntResult, getResultFunction, _))
            .Times(1);
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::SetStringResult, getResultFunction, _))
            .Times(1);
        EXPECT_CALL(*mMessengerWrapperMockPtr,
                    setMessageHandler(VehicleConfigMessageID::SetArrayResult, getResultFunction, _))
            .Times(1);
        EXPECT_CALL(*mMessengerWrapperMockPtr,
                    setMessageHandler(VehicleConfigMessageID::InitializeAllConfigResult,
                                      getResultFunction, _))
            .Times(1);

        EXPECT_CALL(*mMessengerWrapperMockPtr, initialize(_, _)).WillOnce(Return(true));
        EXPECT_CALL(*mMessengerWrapperMockPtr, connect()).WillOnce(Return(true));

        mVehicleConfigWriter = std::make_unique<VehicleConfigWriter<MessengerWrapperMock>>(
            std::move(messengerWrapperMockUniquePtr));

        mOnResultCallback = std::bind((&VehicleConfigWriter<MessengerWrapperMock>::onResult),
                                      vehicleConfigWriterPtr, _1, _2);
    }

    ~VehicleConfigWriterTest()
    {
        testing::Mock::VerifyAndClearExpectations(mMessengerWrapperMockPtr);
    }

protected:
    MessengerWrapperMock* mMessengerWrapperMockPtr{};
    std::unique_ptr<VehicleConfigWriter<MessengerWrapperMock>> mVehicleConfigWriter;
    std::function<void(common::UUID, int)> mOnResultCallback;
};

TEST_F(VehicleConfigWriterTest, setByteTest)
{
    std::string key{};
    uint8_t value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetByte, _, _, value))
        .WillOnce(Invoke(
            [this](VehicleConfigMessageID, common::UUID& reqId, const std::string&, uint8_t&) {
                mOnResultCallback(reqId, common::ERR_SUCCESS);
                return std::future<void>();
            }));
    mVehicleConfigWriter->setByte(key, value);
}

TEST_F(VehicleConfigWriterTest, setIntTest)
{
    std::string key{};
    int value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::SetInt, _, _, value))
        .WillOnce(
            Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&, int&) {
                mOnResultCallback(reqId, common::ERR_SUCCESS);
                return std::future<void>();
            }));
    mVehicleConfigWriter->setInt(key, value);
}

TEST_F(VehicleConfigWriterTest, setStringTest)
{
    std::string key{};
    std::string value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetString, _, _, value))
        .WillOnce(Invoke(
            [this](VehicleConfigMessageID, common::UUID& reqId, const std::string&, std::string&) {
                mOnResultCallback(reqId, common::ERR_SUCCESS);
                return std::future<void>();
            }));
    mVehicleConfigWriter->setString(key, value);
}

TEST_F(VehicleConfigWriterTest, setByteArrayTest)
{
    std::string key{};
    std::vector<uint8_t> value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetArray, _, _, value))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&,
                                std::vector<uint8_t>&) {
            mOnResultCallback(reqId, common::ERR_SUCCESS);
            return std::future<void>();
        }));
    mVehicleConfigWriter->setByteArray(key, value.data(), value.size());
}

TEST_F(VehicleConfigWriterTest, initializeAllConfigTest)
{
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::InitializeAllConfig, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId) {
            mOnResultCallback(reqId, common::ERR_SUCCESS);
            return std::future<void>();
        }));
    mVehicleConfigWriter->initializeAllConfig();
}

TEST_F(VehicleConfigWriterTest, initializeAllConfigTimeoutTest)
{
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::InitializeAllConfig, _))
        .Times(1);
    EXPECT_EQ(mVehicleConfigWriter->initializeAllConfig(), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigWriterTest, setByteTimeoutTest)
{
    std::string key{};
    uint8_t value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetByte, _, _, value))
        .Times(1);
    EXPECT_EQ(mVehicleConfigWriter->setByte(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigWriterTest, setIntTimeoutTest)
{
    std::string key{};
    int value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::SetInt, _, _, value))
        .Times(1);
    EXPECT_EQ(mVehicleConfigWriter->setInt(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigWriterTest, setStringTimeoutTest)
{
    std::string key{};
    std::string value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetString, _, _, value))
        .Times(1);
    EXPECT_EQ(mVehicleConfigWriter->setString(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigWriterTest, setArrayByteTimeoutTest)
{
    std::string key{};
    std::vector<uint8_t> value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr,
                sendMessage(VehicleConfigMessageID::SetArray, _, _, value))
        .Times(1);
    EXPECT_EQ(mVehicleConfigWriter->setByteArray(key, value.data(), value.size()),
              common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigWriterTest, createVehicleConfigWriterTest)
{
    /*Create VehicleConfigWriter just for increase of code coverage*/
    IVehicleConfigWriter::create();
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com