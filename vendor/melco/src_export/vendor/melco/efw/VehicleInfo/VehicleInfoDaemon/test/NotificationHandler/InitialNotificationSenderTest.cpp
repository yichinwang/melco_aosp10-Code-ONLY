/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialNotificationSender.h"
#include "MockIChangeNotificationSender.h"
#include "MockIDataBrowse.h"
#include "MockIVidDataConvertor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

class InitialNotificationSenderTest : public ::testing::Test {
public:
    InitialNotificationSenderTest()
        : mInitialNotificationSender{mMockIDataBrowse, mMockIChangeNotificationSender,
                                     mMockIVidDataConvertor}
    {
        ON_CALL(mMockIDataBrowse, isKeyExist(mKey)).WillByDefault(Return(true));
        ON_CALL(mMockIDataBrowse, getValue(mKey)).WillByDefault(Return(mData));
        ON_CALL(mMockIVidDataConvertor, convert(_, _, _)).WillByDefault(Return(mData));
    }

    const std::string mKey{"qwerty"};
    const std::vector<uint8_t> mData{1, 1, 1, 1, 1};

    NiceMock<MockIDataBrowse> mMockIDataBrowse;
    NiceMock<MockIChangeNotificationSender> mMockIChangeNotificationSender;
    NiceMock<MockIVidDataConvertor> mMockIVidDataConvertor;

    InitialNotificationSender mInitialNotificationSender;
};

TEST_F(InitialNotificationSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto initialNotificationSender{std::make_unique<InitialNotificationSender>(
        mMockIDataBrowse, mMockIChangeNotificationSender, mMockIVidDataConvertor)};
}

//  Test for send properley data structure for right subscribers
TEST_F(InitialNotificationSenderTest, sendInitialNotification)
{
    common::ParamType paramType = common::ParamType::TYPE_RAW;
    const int givenClientId = 16;
    common::CyclicNotification givenCyclicNotification{mKey, mData, paramType};

    EXPECT_CALL(mMockIDataBrowse, getValue(mKey)).Times(1);
    EXPECT_CALL(mMockIChangeNotificationSender,
                sendNotification(givenClientId, givenCyclicNotification))
        .Times(1);
    EXPECT_CALL(mMockIVidDataConvertor, convert(_, _, _)).Times(1);

    mInitialNotificationSender.sendInitialNotification(givenClientId, mKey, paramType);
}

TEST_F(InitialNotificationSenderTest, isKeyExist_shouldCall_isKeyExist)
{
    EXPECT_CALL(mMockIDataBrowse, isKeyExist(mKey)).Times(1);

    mInitialNotificationSender.isKeyExist(mKey);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
