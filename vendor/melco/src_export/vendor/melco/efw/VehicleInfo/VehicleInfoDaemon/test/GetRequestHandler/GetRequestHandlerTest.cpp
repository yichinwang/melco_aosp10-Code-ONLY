/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestHandler.h"
#include "GetResponse.h"
#include "GetResponseStatus.h"
#include "MockIDataBrowse.h"
#include "MockIGetResponseSender.h"
#include "MockIVidDataConvertor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Matcher;
using ::testing::NiceMock;
using ::testing::Return;

MATCHER_P(GetResponseEqual, resp, "")
{
    return arg.mRequest == resp.mRequest && arg.mStatus == resp.mStatus && arg.mData == resp.mData;
}

class GetRequestHandlerTest : public ::testing::Test {
public:
    GetRequestHandlerTest()
        : mGetRequestHandler{mMockIDataBrowse, mMockIGetResponseSender, mMockIVidDataConvertor}
    {
        mRequest.mRequestId = mRequestID;
        mRequest.mKey = mName;

        mResponse.mRequest = mRequestID;

        ON_CALL(mMockIDataBrowse, getValue(_)).WillByDefault(Return(mEmptyData));
        ON_CALL(mMockIDataBrowse, isKeyExist(_)).WillByDefault(Return(true));
        ON_CALL(mMockIVidDataConvertor, convert(_, _, _)).WillByDefault(Return(mTestData));
    }
    ~GetRequestHandlerTest() override;

    const int mClientID{1};
    const int mRequestID{2};
    const std::string mName{"NAME"};
    std::vector<uint8_t> mEmptyData;
    std::vector<uint8_t> mTestData = {'t'};

    common::GetRequest mRequest;
    common::GetResponse mResponse;

    NiceMock<MockIDataBrowse> mMockIDataBrowse;
    NiceMock<MockIGetResponseSender> mMockIGetResponseSender;
    NiceMock<MockIVidDataConvertor> mMockIVidDataConvertor;

    GetRequestHandler mGetRequestHandler;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
GetRequestHandlerTest::~GetRequestHandlerTest(){};

TEST_F(GetRequestHandlerTest, trigger_all_destructors_for_different_memory_types)
{
    auto getRequestHandler{std::make_unique<GetRequestHandler>(
        mMockIDataBrowse, mMockIGetResponseSender, mMockIVidDataConvertor)};
}

/** Verifies that the function isKeyExist() of the interface IDataBrowse
 * can be called from GetRequestHandler.
 */
TEST_F(GetRequestHandlerTest, isKeyExistCallgetValueCallSendGetResponseCall)
{
    EXPECT_CALL(mMockIDataBrowse, isKeyExist(mRequest.mKey)).Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/** Verifies that the function getValue() of the interface IDataBrowse
 * can be called from GetRequestHandler,
 * and the function sendGetResponse() of the interface IGetResponseSender
 * can be called from GetRequestHandler.
 */
TEST_F(GetRequestHandlerTest, getValueCallSendGetResponseCall)
{
    EXPECT_CALL(mMockIDataBrowse, getValue(mRequest.mKey)).Times(1);
    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, _)).Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/** Verifies that the function getValue() of the interface IDataBrowse
 * cannot be called from GetRequestHandler,
 * and the function sendGetResponse() of the interface IGetResponseSender
 * can be called from GetRequestHandler.
 */
TEST_F(GetRequestHandlerTest, getValueNoCallSendGetResponseCall)
{
    ON_CALL(mMockIDataBrowse, isKeyExist(_)).WillByDefault(Return(false));

    EXPECT_CALL(mMockIDataBrowse, getValue(mRequest.mKey)).Times(0);
    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, _)).Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/**
 * Verifies that the function convert() of the IVidDataConvertor and getValue() of the interface
 * IDataBrowse can be called from handleGet if key exist
 */
TEST_F(GetRequestHandlerTest, mustCallConverterIfKeyExist)
{
    EXPECT_CALL(mMockIVidDataConvertor, convert(mRequest.mKey, _, _)).Times(1);
    EXPECT_CALL(mMockIDataBrowse, getValue(mRequest.mKey)).Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/**
 * Verifies that the function convert() of the IVidDataConvertor and getValue() of the IDataBrowse
 * cannot be called if key does not exist
 */
TEST_F(GetRequestHandlerTest, mustNOTCallConverterIfKeyDoesNotExist)
{
    ON_CALL(mMockIDataBrowse, isKeyExist(_)).WillByDefault(Return(false));

    EXPECT_CALL(mMockIVidDataConvertor, convert(_, _, _)).Times(0);
    EXPECT_CALL(mMockIDataBrowse, getValue(_)).Times(0);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/**
 * Verifies that response data would not be changed if the function convert() of the
 * IVidDataConvertor failed
 */
TEST_F(GetRequestHandlerTest, mustNotSetDataIfConversionFailed)
{
    mResponse.mStatus = common::GetResponseStatus::DATA_CONVERSION_ERROR;
    ON_CALL(mMockIVidDataConvertor, convert(_, _, _)).WillByDefault(Return(mEmptyData));

    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, GetResponseEqual(mResponse)))
        .Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/**
 * Verifies that the convert() function of IVidDataConvertor takes the data, which are returned from
 * getValue() function of IDataBrowse
 */
TEST_F(GetRequestHandlerTest, convertFunctionMustTakesCorrectDataForConversion)
{
    ON_CALL(mMockIDataBrowse, getValue(_)).WillByDefault(Return(mTestData));

    EXPECT_CALL(mMockIDataBrowse, getValue(mRequest.mKey)).Times(1);
    EXPECT_CALL(mMockIVidDataConvertor, convert(mRequest.mKey, mTestData, _)).Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

/**
 * Verifies that sendGetResponse() function takes correct GetResponse object after all checkings and
 * conversions
 */
TEST_F(GetRequestHandlerTest, responseDataShouldBeEqualToConversionResult)
{
    mResponse.mStatus = common::GetResponseStatus::OK;
    mResponse.mData = mTestData;

    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, GetResponseEqual(mResponse)))
        .Times(1);

    mGetRequestHandler.handleGet(mClientID, mRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
