/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestHandler.h"
#include "IRequestIdGeneratorMock.h"
#include "ISetRequestSenderMock.h"
#include "ISetResponseMock.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>
#include <VimConst.h>

#include <gtest/gtest.h>

#include <memory>

using namespace testing;

using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

class SetRequestHandlerTest : public Test {
protected:
    void SetUp() override
    {
        mSetRequestHandler.reset(new SetRequestHandler(mSetRequestSenderMock, mSetResponseMock,
                                                       mRequestIdGeneratorMock, mDataPacker));
        mData = std::vector<uint8_t>(MAX_DATA_SIZE, 123);
        mName = std::string(MAX_KEY_SIZE, ' ');
    }

    void TearDown() override { mSetRequestHandler.reset(nullptr); }

    DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    NiceMock<IRequestIdGeneratorMock> mRequestIdGeneratorMock;
    ISetResponseMock mSetResponseMock;
    ISetRequestSenderMock mSetRequestSenderMock;
    std::string mName;
    std::vector<uint8_t> mData;
    const int mRequestId{123};

    std::unique_ptr<ISetRequestHandler> mSetRequestHandler;
};

TEST_F(SetRequestHandlerTest, setRawData)
{
    constexpr auto status{SetResponseStatus::OK};
    constexpr auto paramType{ParamType::TYPE_RAW};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(mRequestId));

    EXPECT_CALL(mSetResponseMock, initResult(mRequestId)).Times(1);
    EXPECT_CALL(mSetRequestSenderMock, send(mRequestId, mName, mData, paramType)).Times(1);
    EXPECT_CALL(mSetResponseMock, getResult(mRequestId)).WillOnce(Return(status));

    auto result = mSetRequestHandler->set(mName, mData);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, setIntData)
{
    constexpr auto status{SetResponseStatus::OK};
    constexpr auto paramType{ParamType::TYPE_INT};
    constexpr int32_t value{123456789};
    const auto data{mDataPacker.pack(value)};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(mRequestId));

    EXPECT_CALL(mSetResponseMock, initResult(mRequestId)).Times(1);
    EXPECT_CALL(mSetRequestSenderMock, send(mRequestId, mName, data, paramType)).Times(1);
    EXPECT_CALL(mSetResponseMock, getResult(mRequestId)).WillOnce(Return(status));

    auto result = mSetRequestHandler->set(mName, value);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, setInt64Data)
{
    constexpr auto status{SetResponseStatus::OK};
    constexpr auto paramType{ParamType::TYPE_INT64};
    // Test value overflows int32_t
    const int64_t value{int64_t{1} << sizeof(int32_t) * 8};
    const auto data{mDataPacker.pack(value)};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(mRequestId));

    EXPECT_CALL(mSetResponseMock, initResult(mRequestId)).Times(1);
    EXPECT_CALL(mSetRequestSenderMock, send(mRequestId, mName, data, paramType)).Times(1);
    EXPECT_CALL(mSetResponseMock, getResult(mRequestId)).WillOnce(Return(status));

    auto result = mSetRequestHandler->set(mName, value);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, setFloatData)
{
    constexpr auto status{SetResponseStatus::OK};
    constexpr auto paramType{ParamType::TYPE_FLOAT};
    constexpr float value{123456.789f};
    const auto data{mDataPacker.pack(value)};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(mRequestId));

    EXPECT_CALL(mSetResponseMock, initResult(mRequestId)).Times(1);
    EXPECT_CALL(mSetRequestSenderMock, send(mRequestId, mName, data, paramType)).Times(1);
    EXPECT_CALL(mSetResponseMock, getResult(mRequestId)).WillOnce(Return(status));

    auto result = mSetRequestHandler->set(mName, value);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, keyIsEmpty)
{
    mName.clear();
    constexpr auto status{SetResponseStatus::INVALID_KEY_SIZE};

    EXPECT_CALL(mSetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSetRequestSenderMock, send(_, _, _, _)).Times(0);
    EXPECT_CALL(mSetResponseMock, getResult(_)).Times(0);

    auto result = mSetRequestHandler->set(mName, mData);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, invalidKeySize)
{
    mName.push_back(' ');
    constexpr auto status{SetResponseStatus::INVALID_KEY_SIZE};

    EXPECT_CALL(mSetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSetRequestSenderMock, send(_, _, _, _)).Times(0);
    EXPECT_CALL(mSetResponseMock, getResult(_)).Times(0);

    auto result = mSetRequestHandler->set(mName, mData);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, dataIsEmpty)
{
    mData.clear();
    constexpr auto status{SetResponseStatus::INVALID_DATA_SIZE};

    EXPECT_CALL(mSetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSetRequestSenderMock, send(_, _, _, _)).Times(0);
    EXPECT_CALL(mSetResponseMock, getResult(_)).Times(0);

    auto result = mSetRequestHandler->set(mName, mData);
    ASSERT_EQ(result, status);
}

TEST_F(SetRequestHandlerTest, invalidDataSize)
{
    mData.push_back(123);
    constexpr auto status{SetResponseStatus::INVALID_DATA_SIZE};

    EXPECT_CALL(mSetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSetRequestSenderMock, send(_, _, _, _)).Times(0);
    EXPECT_CALL(mSetResponseMock, getResult(_)).Times(0);

    auto result = mSetRequestHandler->set(mName, mData);
    ASSERT_EQ(result, status);
}
