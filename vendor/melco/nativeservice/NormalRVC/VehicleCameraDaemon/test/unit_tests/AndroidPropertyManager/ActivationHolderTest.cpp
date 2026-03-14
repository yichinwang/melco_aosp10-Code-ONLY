/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "AndroidPropertyManager/ActivationHolder.h"
#include "AndroidPropertyManager/MockIAndroidInit.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace testing;

class ActivationHolderTest : public ::testing::Test {
protected:
    MockIAndroidInit mMockIAndroidInit;
};

TEST_F(ActivationHolderTest, set_activate)
{
    ActivationHolder mActivationHolder{mMockIAndroidInit};

    EXPECT_CALL(mMockIAndroidInit, propertySet(ActivationPropertyName, ActivationPropertyValue));

    mActivationHolder.setActivate();
}

TEST_F(ActivationHolderTest, is_activated_true)
{
    ActivationHolder mActivationHolder{mMockIAndroidInit};
    EXPECT_CALL(mMockIAndroidInit, propertyGet(ActivationPropertyName, _))
        .WillOnce(DoAll(SetArgReferee<1>(ActivationPropertyValue), Return(true)));

    EXPECT_TRUE(mActivationHolder.isActivated());
}

TEST_F(ActivationHolderTest, is_activated_false)
{
    ActivationHolder mActivationHolder{mMockIAndroidInit};
    EXPECT_CALL(mMockIAndroidInit, propertyGet(ActivationPropertyName, _))
        .WillOnce(DoAll(SetArgReferee<1>(ActivationPropertyValue), Return(false)));

    EXPECT_FALSE(mActivationHolder.isActivated());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com