/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestHandler.h"
#include "MockICanChangeProcessor.h"
#include "MockISetResponseSender.h"

#include <SetResponse.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

MATCHER_P(SetRequestEqual, sr, "")
{
    return arg.mKey == sr.mKey && arg.mValue == sr.mValue && arg.mRequestId == sr.mRequestId;
}

MATCHER_P(SetResponseEqual, sr, "")
{
    return arg.mStatus == sr.mStatus && arg.mRequest == sr.mRequest;
}

class SetRequestHandlerTest : public Test {
public:
    MockICanChangeProcessor mMockICanChangeProcessor;
    MockISetResponseSender mMockISetResponseSender;
};

TEST_F(SetRequestHandlerTest, trigger_all_destructors_for_different_memory_types)
{
    auto setRequestHandler{
        std::make_unique<SetRequestHandler>(mMockICanChangeProcessor, mMockISetResponseSender)};
}

TEST_F(SetRequestHandlerTest, handleSet)
{
    SetRequestHandler setRequestHandler(mMockICanChangeProcessor, mMockISetResponseSender);

    common::SetResponseStatus givenStatus = common::SetResponseStatus::KEY_NOT_FOUND;
    int givenRequestId = 69;
    common::SetRequest givenSetRequest{
        givenRequestId, "givenKey", {1, 5, 7}, common::ParamType::TYPE_RAW};
    int givenClientId = 1337;
    common::SetResponse givenSetResponse{givenRequestId, givenStatus, common::ParamType::TYPE_RAW};

    EXPECT_CALL(mMockICanChangeProcessor, process(givenClientId, SetRequestEqual(givenSetRequest)))
        .WillOnce(Return(givenStatus));
    EXPECT_CALL(mMockISetResponseSender,
                sendResponse(givenClientId, SetResponseEqual(givenSetResponse)));

    setRequestHandler.handleSet(givenClientId, givenSetRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
