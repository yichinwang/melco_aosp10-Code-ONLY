/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestHandler.h"
#include "IGetRequestSenderMock.h"
#include "IGetResponseMock.h"
#include "IRequestIdGeneratorMock.h"
#include "ParamType.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>
#include <VimConst.h>

#include <gtest/gtest.h>

#include <memory>

using namespace testing;

using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

class GetRequestHandlerTest : public Test {
protected:
    void SetUp() override
    {
        mGetRequestHandler.reset(new GetRequestHandler(mGetRequestSenderMock, mGetResponseMock,
                                                       mRequestIdGeneratorMock, mDataPacker));
    }

    void TearDown() override { mGetRequestHandler.reset(nullptr); }

    DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    NiceMock<IRequestIdGeneratorMock> mRequestIdGeneratorMock;
    IGetResponseMock mGetResponseMock;
    IGetRequestSenderMock mGetRequestSenderMock;
    std::vector<uint8_t> mData;
    int32_t mData_int;
    int64_t mData_int64;
    float mData_flo;

    std::unique_ptr<IGetRequestHandler> mGetRequestHandler;
};

TEST_F(GetRequestHandlerTest, getResponseRawInitResult)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseRawSend)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_RAW};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseRawGetResult)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetResponseMock, getResult(requestId, mData)).Times(1);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseRawSequence)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_RAW};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    InSequence seq;

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);
    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);
    EXPECT_CALL(mGetResponseMock, getResult(requestId, mData)).Times(1);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseIntInitResult)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseIntSend)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_INT};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseIntSequence)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_INT};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    InSequence seq;

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);
    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseInt64InitResult)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int64);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseInt64Send)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_INT64};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int64);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseInt64Sequence)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_INT64};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    InSequence seq;

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);
    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_int64);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseFloatInitResult)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_flo);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseFloatSend)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_FLOAT};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_flo);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, getResponseFloatSequence)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::OK};
    constexpr ParamType pType{ParamType::TYPE_FLOAT};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    InSequence seq;

    EXPECT_CALL(mGetResponseMock, initResult(requestId)).Times(1);
    EXPECT_CALL(mGetRequestSenderMock, send(requestId, name, pType)).Times(1);

    auto result = mGetRequestHandler->get(name, mData_flo);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, keyIsEmpty)
{
    const std::string name;
    constexpr auto status{GetResponseStatus::INVALID_KEY_SIZE};

    EXPECT_CALL(mGetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mGetRequestSenderMock, send(_, _, _)).Times(0);
    EXPECT_CALL(mGetResponseMock, getResult(_, _)).Times(0);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, invalidKeySize)
{
    std::string name(MAX_KEY_SIZE + 1, ' ');
    constexpr auto status{GetResponseStatus::INVALID_KEY_SIZE};

    EXPECT_CALL(mGetResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mGetRequestSenderMock, send(_, _, _)).Times(0);
    EXPECT_CALL(mGetResponseMock, getResult(_, _)).Times(0);

    auto result = mGetRequestHandler->get(name, mData);
    ASSERT_EQ(result, status);
}

TEST_F(GetRequestHandlerTest, get_Int_must_return_INVALID_KEY_SIZE_if_RequestId_allocation_failed)
{
    const int invalidId{-1};
    const std::string name{"key"};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(invalidId));

    auto result = mGetRequestHandler->get(name, mData_int);

    ASSERT_EQ(GetResponseStatus::INVALID_KEY_SIZE, result);
}

TEST_F(GetRequestHandlerTest,
       get_Int_must_not_unpack_Response_data_if_Response_status_is_unsuccessful)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::GET_RESPONSE_TIMEOUT};

    int data{42};
    const int dataCopy{data};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    auto result = mGetRequestHandler->get(name, data);

    ASSERT_EQ(result, status);
    ASSERT_EQ(data, dataCopy);
}

TEST_F(GetRequestHandlerTest, get_Int64_must_return_INVALID_KEY_SIZE_if_RequestId_allocation_failed)
{
    const int invalidId{-1};
    const std::string name{"key"};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(invalidId));

    auto result = mGetRequestHandler->get(name, mData_int64);

    ASSERT_EQ(GetResponseStatus::INVALID_KEY_SIZE, result);
}

TEST_F(GetRequestHandlerTest,
       get_Int64_must_not_unpack_Response_data_if_Response_status_is_unsuccessful)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::GET_RESPONSE_TIMEOUT};

    int64_t data{42};
    const int64_t dataCopy{data};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    auto result = mGetRequestHandler->get(name, data);

    ASSERT_EQ(result, status);
    ASSERT_EQ(data, dataCopy);
}

TEST_F(GetRequestHandlerTest, get_Float_must_return_INVALID_KEY_SIZE_if_RequestId_allocation_failed)
{
    const int invalidId{-1};
    const std::string name{"key"};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(invalidId));

    auto result = mGetRequestHandler->get(name, mData_flo);

    ASSERT_EQ(GetResponseStatus::INVALID_KEY_SIZE, result);
}

TEST_F(GetRequestHandlerTest,
       get_Float_must_not_unpack_Response_data_if_Response_status_is_unsuccessful)
{
    const std::string name{"key"};
    constexpr int requestId{123};
    constexpr auto status{GetResponseStatus::GET_RESPONSE_TIMEOUT};

    float data{42.f};
    const float dataCopy{data};

    ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(requestId));
    ON_CALL(mGetResponseMock, getResult(_, _)).WillByDefault(Return(status));

    auto result = mGetRequestHandler->get(name, data);

    ASSERT_EQ(result, status);
    ASSERT_EQ(data, dataCopy);
}
