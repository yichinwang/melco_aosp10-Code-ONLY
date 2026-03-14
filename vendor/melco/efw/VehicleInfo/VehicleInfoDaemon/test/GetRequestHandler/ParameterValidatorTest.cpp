/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParameterValidator.h"
#include "GetResponse.h"
#include "GetResponseStatus.h"
#include "MockIDataBrowse.h"
#include "MockIDataValidatorCheck.h"
#include "MockIGetRequestHandler.h"
#include "MockIGetResponseSender.h"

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

MATCHER_P(GetResponseEqual, resp, "") { return arg.mStatus == resp.mStatus; }

class ParameterValidatorTest : public ::testing::Test {
public:
    ParameterValidatorTest()
        : mParameterValidator{mMockIDataBrowse, mMockIDataValidatorCheck, mMockIGetRequestHandler,
                              mMockIGetResponseSender}
    {
        mRequest.mRequestId = mRequestID;
        mRequest.mKey = mName;

        mResponse.mRequest = mRequestID;

        ON_CALL(mMockIDataBrowse, isKeyExist(_)).WillByDefault(Return(true));
        ON_CALL(mMockIDataValidatorCheck, isParamValid(_)).WillByDefault(Return(true));
    }
    ~ParameterValidatorTest() override;

    const int mClientID{1};
    const int mRequestID{2};
    const std::string mName{"NAME"};

    common::GetRequest mRequest;
    common::GetResponse mResponse;

    NiceMock<MockIDataBrowse> mMockIDataBrowse;
    NiceMock<MockIDataValidatorCheck> mMockIDataValidatorCheck;
    NiceMock<MockIGetRequestHandler> mMockIGetRequestHandler;
    NiceMock<MockIGetResponseSender> mMockIGetResponseSender;

    ParameterValidator mParameterValidator;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ParameterValidatorTest::~ParameterValidatorTest(){};

TEST_F(ParameterValidatorTest, trigger_all_destructors_for_different_memory_types)
{
    auto getRequestHandler{
        std::make_unique<ParameterValidator>(mMockIDataBrowse, mMockIDataValidatorCheck,
                                             mMockIGetRequestHandler, mMockIGetResponseSender)};
}

TEST_F(ParameterValidatorTest, isKeyExistAndisParamValid)
{
    EXPECT_CALL(mMockIGetRequestHandler, handleGet(mClientID, _)).Times(1);

    mParameterValidator.handleGet(mClientID, mRequest);
}

TEST_F(ParameterValidatorTest, isNotKeyExist)
{
    mResponse.mStatus = common::GetResponseStatus::KEY_NOT_FOUND;
    ON_CALL(mMockIDataBrowse, isKeyExist(_)).WillByDefault(Return(false));

    EXPECT_CALL(mMockIGetRequestHandler, handleGet(mClientID, _)).Times(0);
    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, GetResponseEqual(mResponse)))
        .Times(1);

    mParameterValidator.handleGet(mClientID, mRequest);
}

TEST_F(ParameterValidatorTest, isNotParamValid)
{
    mResponse.mStatus = common::GetResponseStatus::NO_VALID_DATA;
    ON_CALL(mMockIDataValidatorCheck, isParamValid(_)).WillByDefault(Return(false));

    EXPECT_CALL(mMockIGetRequestHandler, handleGet(mClientID, _)).Times(0);
    EXPECT_CALL(mMockIGetResponseSender, sendGetResponse(mClientID, GetResponseEqual(mResponse)))
        .Times(1);

    mParameterValidator.handleGet(mClientID, mRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
