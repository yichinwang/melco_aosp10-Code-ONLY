/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestHandlerHolder.h"
#include "MockIDataBrowse.h"
#include "MockIDataValidatorCheck.h"
#include "MockIGetResponseSender.h"
#include "MockIVidDataConvertor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;

class GetRequestHandlerHolderTest : public ::testing::Test {
public:
    GetRequestHandlerHolderTest()
        : mGetRequestHandlerHolder{mMockIDataBrowse, mMockIGetResponseSender,
                                   mMockIVidDataConvertor, mMockIDataValidatorCheck}
    {
    }
    ~GetRequestHandlerHolderTest() override;

    NiceMock<MockIDataBrowse> mMockIDataBrowse;
    NiceMock<MockIGetResponseSender> mMockIGetResponseSender;
    NiceMock<MockIVidDataConvertor> mMockIVidDataConvertor;
    NiceMock<MockIDataValidatorCheck> mMockIDataValidatorCheck;

    GetRequestHandlerHolder mGetRequestHandlerHolder;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
GetRequestHandlerHolderTest::~GetRequestHandlerHolderTest(){};

TEST_F(GetRequestHandlerHolderTest, trigger_all_destructors_for_different_memory_types)
{
    auto getRequestHandler{std::make_unique<GetRequestHandler>(
        mMockIDataBrowse, mMockIGetResponseSender, mMockIVidDataConvertor)};
}

/** Verifies that the function isKeyExist() of the interface IDataBrowse
 * can be called from GetRequestHandler.
 */
TEST_F(GetRequestHandlerHolderTest, must_return_IGetRequestHandler_be_ref)
{
    IGetRequestHandler& getRequestHandler = mGetRequestHandlerHolder.getGetRequestHandler();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
