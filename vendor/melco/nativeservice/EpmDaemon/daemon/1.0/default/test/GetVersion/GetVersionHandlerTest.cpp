/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetVersionHandler.h"
#include "MockIReadMetaInfoResponseListener.h"
#include "MockIReadMetaInfoSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

class GetVersionHandlerTest : public testing::Test {
public:
    GetVersionHandlerTest()
        : mIReadMetaInfoResponseListenerMock{std::make_shared<IReadMetaInfoResponseListenerMock>()}
    {
    }

protected:
    IReadMetaInfoSenderMock mIReadMetaInfoSenderMock;
    std::shared_ptr<IReadMetaInfoResponseListenerMock> mIReadMetaInfoResponseListenerMock;
};

TEST_F(GetVersionHandlerTest, trigger_all_destructors_for_different_memory_types)
{
    std::make_unique<GetVersionHandler>(mIReadMetaInfoSenderMock,
                                        mIReadMetaInfoResponseListenerMock);
}

TEST_F(GetVersionHandlerTest, requestVersion)
{
    GetVersionHandler getVersionHandler{mIReadMetaInfoSenderMock,
                                        mIReadMetaInfoResponseListenerMock};

    EXPECT_CALL(mIReadMetaInfoSenderMock,
                requestMetaInfo(testing::Eq(mIReadMetaInfoResponseListenerMock)))
        .Times(1);

    getVersionHandler.requestVersion();
}

TEST_F(GetVersionHandlerTest, requestVersionIReadMetaInfoResponseListenerIsNull)
{
    GetVersionHandler getVersionHandler{mIReadMetaInfoSenderMock, nullptr};

    EXPECT_CALL(mIReadMetaInfoSenderMock,
                requestMetaInfo(testing::Eq(mIReadMetaInfoResponseListenerMock)))
        .Times(0);

    getVersionHandler.requestVersion();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
