/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "AndroidPropertyManager/AndroidPropertyBoolProvider.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string True{"1"};
const std::string False{"0"};
const std::string Unknown{"unknown"};
}  // namespace

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

class AndroidPropertyBoolProviderTest : public ::testing::Test {
protected:
    MockIAndroidInit mMockIAndroidInit;
};

TEST_F(AndroidPropertyBoolProviderTest, readTrueFromAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertyGet("", _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    bool result;
    ASSERT_TRUE(mAndroidPropertyBoolProvider.readValue("", result));
    ASSERT_TRUE(result);
}

TEST_F(AndroidPropertyBoolProviderTest, readFalseFromAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertyGet("", _))
        .WillOnce(DoAll(SetArgReferee<1>(False), Return(true)));

    bool result;
    ASSERT_TRUE(mAndroidPropertyBoolProvider.readValue("", result));
    ASSERT_FALSE(result);
}

TEST_F(AndroidPropertyBoolProviderTest, readUnknownFromAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertyGet("", _))
        .WillOnce(DoAll(SetArgReferee<1>(Unknown), Return(true)));

    bool result;
    ASSERT_TRUE(mAndroidPropertyBoolProvider.readValue("", result));
    ASSERT_FALSE(result);
}

TEST_F(AndroidPropertyBoolProviderTest, errorWhileReadingFromAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertyGet("", _)).WillOnce(Return(false));

    bool result;
    ASSERT_FALSE(mAndroidPropertyBoolProvider.readValue("", result));
    ASSERT_FALSE(result);
}

TEST_F(AndroidPropertyBoolProviderTest, errorWhileWritingToAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertySet("", _)).Times(2).WillRepeatedly(Return(false));

    ASSERT_FALSE(mAndroidPropertyBoolProvider.writeValue("", false));
    ASSERT_FALSE(mAndroidPropertyBoolProvider.writeValue("", true));
}

TEST_F(AndroidPropertyBoolProviderTest, writeToAndroidProperty)
{
    AndroidPropertyBoolProvider mAndroidPropertyBoolProvider{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertySet("", _)).Times(2).WillRepeatedly(Return(true));

    ASSERT_TRUE(mAndroidPropertyBoolProvider.writeValue("", false));
    ASSERT_TRUE(mAndroidPropertyBoolProvider.writeValue("", true));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
