/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>
#include <string>

#include "VehicleConfigDaemon.h"
#include "VehicleConfigMessageServerMock.h"
#include "VehicleConfigReaderInternalMock.h"
#include "VehicleConfigTypes.h"
#include "VehicleConfigWriterInternalMock.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using ::testing::_;
using ::testing::Args;
using ::testing::DoAll;
using ::testing::ElementsAreArray;
using ::testing::Matcher;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::TypedEq;

struct VehicleConfigDaemonTest : public ::testing::Test {
    const IVehicleConfigMessageServer::SessionID sessionID{"sid"};
    const common::UUID requestID{"rid"};
    const std::string key{"key"};
    const int status{42};

    std::unique_ptr<VehicleConfigReaderInternalMock> mReader;
    VehicleConfigReaderInternalMock* mReaderRawPtr;

    std::unique_ptr<VehicleConfigWriterInternalMock> mWriter;
    VehicleConfigWriterInternalMock* mWriterRawPtr;

    std::unique_ptr<VehicleConfigMessageServerMock> mMessageServer;
    VehicleConfigMessageServerMock* mMessageServerRawPtr;

    std::unique_ptr<VehicleConfigDaemon> mDaemon;

    void SetUp()
    {
        mReader.reset(new VehicleConfigReaderInternalMock);
        mReaderRawPtr = mReader.get();

        mWriter.reset(new VehicleConfigWriterInternalMock);
        mWriterRawPtr = mWriter.get();

        mMessageServer.reset(new VehicleConfigMessageServerMock);
        mMessageServerRawPtr = mMessageServer.get();

        mDaemon.reset(new VehicleConfigDaemon{std::move(mMessageServer), std::move(mReader),
                                              std::move(mWriter)});
    }
};

TEST_F(VehicleConfigDaemonTest, daemon_start_performs_valid_message_server_initialization)
{
    auto daemonRawPtr = mDaemon.get();

    EXPECT_CALL(*mMessageServerRawPtr, initialize(_, _)).WillOnce(Return(true));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetByte, &VehicleConfigDaemon::onGetByte,
                                  daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetInt, &VehicleConfigDaemon::onGetInt,
                                  daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetString,
                                  &VehicleConfigDaemon::onGetString, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetArray,
                                  &VehicleConfigDaemon::onGetArray, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetSize, &VehicleConfigDaemon::onGetSize,
                                  daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::GetAllKeys,
                                  &VehicleConfigDaemon::onGetAllKeys, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::SetByte, &VehicleConfigDaemon::onSetByte,
                                  daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::SetInt, &VehicleConfigDaemon::onSetInt,
                                  daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::SetString,
                                  &VehicleConfigDaemon::onSetString, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::SetArray,
                                  &VehicleConfigDaemon::onSetArray, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr,
                setMessageHandler(VehicleConfigMessageID::InitializeAllConfig,
                                  &VehicleConfigDaemon::onInitializeAllConfig, daemonRawPtr));

    EXPECT_CALL(*mMessageServerRawPtr, start());

    mDaemon->start();
}

TEST_F(VehicleConfigDaemonTest, on_get_byte_sends_correct_message)
{
    uint8_t initialValue{};
    const uint8_t resultValue{1};

    EXPECT_CALL(*mReaderRawPtr, getByte(key, initialValue))
        .WillOnce(DoAll(SetArgReferee<1>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetByteResult, requestID, status,
                            TypedEq<uint8_t>(resultValue)));

    mDaemon->onGetByte(sessionID, requestID, key);
}

TEST_F(VehicleConfigDaemonTest, on_get_int_sends_correct_message)
{
    int32_t initialValue{};
    const int32_t resultValue{1};

    EXPECT_CALL(*mReaderRawPtr, getInt(key, Matcher<int32_t&>(initialValue)))
        .WillOnce(DoAll(SetArgReferee<1>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetIntResult, requestID, status,
                            TypedEq<int32_t>(resultValue)));

    mDaemon->onGetInt(sessionID, requestID, key);
}

TEST_F(VehicleConfigDaemonTest, on_get_string_sends_correct_message)
{
    std::string initialValue{};
    const std::string resultValue{"result value"};

    EXPECT_CALL(*mReaderRawPtr, getString(key, initialValue))
        .WillOnce(DoAll(SetArgReferee<1>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetStringResult, requestID, status,
                            resultValue));

    mDaemon->onGetString(sessionID, requestID, key);
}

TEST_F(VehicleConfigDaemonTest, on_get_array_sends_correct_message)
{
    std::vector<uint8_t> initialValue{};
    const std::vector<uint8_t> resultValue{1, 2, 3};

    EXPECT_CALL(*mReaderRawPtr, getByteArray(key, initialValue))
        .WillOnce(DoAll(SetArgReferee<1>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetArrayResult, requestID, status,
                            resultValue));

    mDaemon->onGetArray(sessionID, requestID, key);
}

TEST_F(VehicleConfigDaemonTest, on_get_size_sends_correct_message)
{
    std::size_t initialValue{};
    const std::size_t resultValue{1};

    EXPECT_CALL(*mReaderRawPtr, getValueSizeInBytes(key, initialValue))
        .WillOnce(DoAll(SetArgReferee<1>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetSizeResult, requestID, status,
                            TypedEq<std::size_t>(resultValue)));

    mDaemon->onGetSize(sessionID, requestID, key);
}

TEST_F(VehicleConfigDaemonTest, on_get_all_keys_sends_correct_message)
{
    std::vector<KeyInfo> initialValue{};
    const std::vector<KeyInfo> resultValue{{"str", KeyType::Undefined}};

    EXPECT_CALL(*mReaderRawPtr, getAllKeys(initialValue))
        .WillOnce(DoAll(SetArgReferee<0>(resultValue), Return(status)));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::GetAllKeysResult, requestID, status,
                            resultValue));

    mDaemon->onGetAllKeys(sessionID, requestID);
}

TEST_F(VehicleConfigDaemonTest, on_set_byte_sends_correct_message)
{
    const uint8_t value{1};

    EXPECT_CALL(*mWriterRawPtr, setByte(key, value)).WillOnce(Return(status));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::SetByteResult, requestID, status));

    mDaemon->onSetByte(sessionID, requestID, key, value);
}

TEST_F(VehicleConfigDaemonTest, on_set_int_sends_correct_message)
{
    const int32_t value{1};

    EXPECT_CALL(*mWriterRawPtr, setInt(key, value)).WillOnce(Return(status));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::SetIntResult, requestID, status));

    mDaemon->onSetInt(sessionID, requestID, key, value);
}

TEST_F(VehicleConfigDaemonTest, on_set_string_sends_correct_message)
{
    const std::string value{"str"};

    EXPECT_CALL(*mWriterRawPtr, setString(key, value)).WillOnce(Return(status));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::SetStringResult, requestID, status));

    mDaemon->onSetString(sessionID, requestID, key, value);
}

TEST_F(VehicleConfigDaemonTest, on_set_array_sends_correct_message)
{
    const std::vector<uint8_t> value{1};
    const uint8_t valueArray[]{1};

    EXPECT_CALL(*mWriterRawPtr, setByteArray(key, _, value.size()))
        .With(Args<1, 2>(testing::ElementsAreArray(valueArray)))
        .WillOnce(Return(status));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::SetArrayResult, requestID, status));

    mDaemon->onSetArray(sessionID, requestID, key, value);
}

TEST_F(VehicleConfigDaemonTest, on_initialize_all_config_sends_correct_message)
{
    EXPECT_CALL(*mWriterRawPtr, initializeAllConfig()).WillOnce(Return(status));

    EXPECT_CALL(*mMessageServerRawPtr,
                sendMessage(sessionID, VehicleConfigMessageID::InitializeAllConfigResult, requestID,
                            status));

    mDaemon->onInitializeAllConfig(sessionID, requestID);
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
