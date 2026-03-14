/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigReader.h"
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

using ByteConfigGetter = ConfigGetter<uint8_t,
                                      VehicleConfigMessageID::GetByte,
                                      VehicleConfigMessageID::GetByteResult,
                                      MessengerWrapperMock>;
using IntConfigGetter = ConfigGetter<int32_t,
                                     VehicleConfigMessageID::GetInt,
                                     VehicleConfigMessageID::GetIntResult,
                                     MessengerWrapperMock>;
using StringConfigGetter = ConfigGetter<std::string,
                                        VehicleConfigMessageID::GetString,
                                        VehicleConfigMessageID::GetStringResult,
                                        MessengerWrapperMock>;
using ArrayConfigGetter = ConfigGetter<std::vector<uint8_t>,
                                       VehicleConfigMessageID::GetArray,
                                       VehicleConfigMessageID::GetArrayResult,
                                       MessengerWrapperMock>;
using SizeConfigGetter = ConfigGetter<std::size_t,
                                      VehicleConfigMessageID::GetSize,
                                      VehicleConfigMessageID::GetSizeResult,
                                      MessengerWrapperMock>;
using KeysConfigGetter = ConfigGetter<std::vector<KeyInfo>,
                                      VehicleConfigMessageID::GetAllKeys,
                                      VehicleConfigMessageID::GetAllKeysResult,
                                      MessengerWrapperMock>;

class VehicleConfigReaderTest : public ::testing::Test {
public:
    VehicleConfigReaderTest()
    {
        auto messengerWrapperMockUniquePtr{std::make_unique<MessengerWrapperMock>()};
        mMessengerWrapperMockPtr = messengerWrapperMockUniquePtr.get();

        ByteConfigGetter* byteConfigGetterPtr{};
        auto getByteResultFunction = &ByteConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetByteResult, getByteResultFunction, _))
            .WillOnce(SaveArg<2>(&byteConfigGetterPtr));

        IntConfigGetter* intConfigGetterPtr{};
        auto getIntResultFunction = &IntConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetIntResult, getIntResultFunction, _))
            .WillOnce(SaveArg<2>(&intConfigGetterPtr));

        StringConfigGetter* stringConfigGetterPtr{};
        auto getStringResultFunction = &StringConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetStringResult, getStringResultFunction, _))
            .WillOnce(SaveArg<2>(&stringConfigGetterPtr));

        ArrayConfigGetter* arrayConfigGetterPtr{};
        auto getArrayResultFunction = &ArrayConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetArrayResult, getArrayResultFunction, _))
            .WillOnce(SaveArg<2>(&arrayConfigGetterPtr));

        SizeConfigGetter* sizeConfigGetterPtr{};
        auto getSizeResultFunction = &SizeConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetSizeResult, getSizeResultFunction, _))
            .WillOnce(SaveArg<2>(&sizeConfigGetterPtr));

        KeysConfigGetter* keysConfigGetterPtr{};
        auto getKeyResultFunction = &KeysConfigGetter::onGetResult;
        EXPECT_CALL(
            *mMessengerWrapperMockPtr,
            setMessageHandler(VehicleConfigMessageID::GetAllKeysResult, getKeyResultFunction, _))
            .WillOnce(SaveArg<2>(&keysConfigGetterPtr));

        EXPECT_CALL(*mMessengerWrapperMockPtr, initialize(_, _)).WillOnce(Return(true));
        EXPECT_CALL(*mMessengerWrapperMockPtr, connect()).WillOnce(Return(true));

        mVehicleConfigReader = std::make_unique<VehicleConfigReader<MessengerWrapperMock>>(
            std::move(messengerWrapperMockUniquePtr));

        mOnGetByteResult =
            std::bind((&ByteConfigGetter::onGetResult), byteConfigGetterPtr, _1, _2, _3);
        mOnGetIntResult =
            std::bind((&IntConfigGetter::onGetResult), intConfigGetterPtr, _1, _2, _3);
        mOnGetStringResult =
            std::bind((&StringConfigGetter::onGetResult), stringConfigGetterPtr, _1, _2, _3);
        mOnGetArrayResult =
            std::bind((&ArrayConfigGetter::onGetResult), arrayConfigGetterPtr, _1, _2, _3);
        mOnGetSizeResult =
            std::bind((&SizeConfigGetter::onGetResult), sizeConfigGetterPtr, _1, _2, _3);
        mOnGetKeysResult =
            std::bind((&KeysConfigGetter::onGetResult), keysConfigGetterPtr, _1, _2, _3);
    }

    ~VehicleConfigReaderTest()
    {
        testing::Mock::VerifyAndClearExpectations(mMessengerWrapperMockPtr);
    }

protected:
    MessengerWrapperMock* mMessengerWrapperMockPtr{};
    std::unique_ptr<VehicleConfigReader<MessengerWrapperMock>> mVehicleConfigReader;
    std::function<void(common::UUID, int, uint8_t)> mOnGetByteResult;
    std::function<void(common::UUID, int, int)> mOnGetIntResult;
    std::function<void(common::UUID, int, std::string)> mOnGetStringResult;
    std::function<void(common::UUID, int, std::vector<uint8_t>)> mOnGetArrayResult;
    std::function<void(common::UUID, int, size_t)> mOnGetSizeResult;
    std::function<void(common::UUID, int, std::vector<KeyInfo>)> mOnGetKeysResult;
};

TEST_F(VehicleConfigReaderTest, getByteTest)
{
    std::string key{};
    uint8_t value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetByte, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetByteResult(reqId, common::ERR_SUCCESS, 1);
            return std::future<void>();
        }));
    mVehicleConfigReader->getByte(key, value);
}

TEST_F(VehicleConfigReaderTest, getIntTest)
{
    std::string key{};
    int value = 0;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetInt, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetIntResult(reqId, common::ERR_SUCCESS, 1);
            return std::future<void>();
        }));
    mVehicleConfigReader->getInt(key, value);
}

TEST_F(VehicleConfigReaderTest, getStringTest)
{
    std::string key{};
    std::string value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetString, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetStringResult(reqId, common::ERR_SUCCESS, std::string("test string"));
            return std::future<void>();
        }));
    mVehicleConfigReader->getString(key, value);
}

TEST_F(VehicleConfigReaderTest, getByteArrayTest)
{
    std::string key{};
    std::vector<uint8_t> value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetArray, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetArrayResult(reqId, common::ERR_SUCCESS, std::vector<uint8_t>{});
            return std::future<void>();
        }));
    mVehicleConfigReader->getByteArray(key, value);
}

TEST_F(VehicleConfigReaderTest, getRawByteArrayTest)
{
    std::string key{};
    std::vector<uint8_t> value{1, 2, 3};
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetArray, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetArrayResult(reqId, common::ERR_SUCCESS, std::vector<uint8_t>{});
            return std::future<void>();
        }));
    mVehicleConfigReader->getByteArray(key, value.data());
}

TEST_F(VehicleConfigReaderTest, getArraySizeTest)
{
    std::string key{"Size"};
    size_t value{};
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetSize, _, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId, const std::string&) {
            mOnGetSizeResult(reqId, common::ERR_SUCCESS, 1);
            return std::future<void>();
        }));
    mVehicleConfigReader->getValueSizeInBytes(key, value);
}

TEST_F(VehicleConfigReaderTest, getAllKeyTest)
{
    std::string key{};
    std::vector<KeyInfo> value{};
    common::UUID requestID;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetAllKeys, _))
        .WillOnce(Invoke([this](VehicleConfigMessageID, common::UUID& reqId) {
            mOnGetKeysResult(reqId, common::ERR_SUCCESS, std::vector<KeyInfo>{});
            return std::future<void>();
        }));
    mVehicleConfigReader->getAllKeys(value);
}

TEST_F(VehicleConfigReaderTest, getKeyTimeoutErrorTest)
{
    std::string key{};
    std::vector<KeyInfo> value{};
    common::UUID requestID;
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetAllKeys, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getAllKeys(value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, getByteTimeoutErrorTest)
{
    std::string key{};
    uint8_t value = 0;
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetByte, _, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getByte(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, getIntTimeoutErrorTest)
{
    std::string key{};
    int value = 0;
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetInt, _, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getInt(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, getStringTimeoutErrorTest)
{
    std::string key{};
    std::string value{};
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetString, _, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getString(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, getByteArrayTimeoutErrorTest)
{
    std::string key{};
    std::vector<uint8_t> value{};
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetArray, _, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getByteArray(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, getSizeTimeoutErrorTest)
{
    std::string key{};
    size_t value = 0;
    constexpr auto MAX_ATTEMPTS = 30;
    EXPECT_CALL(*mMessengerWrapperMockPtr, sendMessage(VehicleConfigMessageID::GetSize, _, _))
        .Times(MAX_ATTEMPTS);
    EXPECT_EQ(mVehicleConfigReader->getValueSizeInBytes(key, value), common::ERR_TIMEOUT);
}

TEST_F(VehicleConfigReaderTest, createVehicleConfigReaderTest)
{
    /*Create VehicleConfigReader just for increase of code coverage*/
    IVehicleConfigReader::create();
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com