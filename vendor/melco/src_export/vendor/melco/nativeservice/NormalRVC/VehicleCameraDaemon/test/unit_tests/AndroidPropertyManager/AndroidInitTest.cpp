/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "AndroidPropertyManager/AndroidInit.h"
#include "MockAndroidInitRequest.h"
#include "Utils/Actions.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class AndroidInitTest : public ::testing::Test {
protected:
    const std::string mPropertyName = "PropertyName";
    const std::string mPropertyValue = "PropertyValue";
    std::shared_ptr<MockAndroidInitRequest> mAndroidInitRequestMock = getAndroidInitRequestMock();
};

using namespace testing;

TEST_F(AndroidInitTest, property_set_return_false)
{
    AndroidInit androidInit;
    EXPECT_CALL(*mAndroidInitRequestMock,
                property_set(mPropertyName.c_str(), mPropertyValue.c_str()))
        .WillOnce(testing::Return(10));
    EXPECT_FALSE(androidInit.propertySet(mPropertyName, mPropertyValue));
}

TEST_F(AndroidInitTest, property_set_return_true)
{
    AndroidInit androidInit;
    EXPECT_CALL(*mAndroidInitRequestMock,
                property_set(mPropertyName.c_str(), mPropertyValue.c_str()))
        .WillOnce(testing::Return(0));
    EXPECT_TRUE(androidInit.propertySet(mPropertyName, mPropertyValue));
}

TEST_F(AndroidInitTest, property_get_return_false)
{
    AndroidInit androidInit;
    EXPECT_CALL(*mAndroidInitRequestMock, property_get(mPropertyName.c_str(), _, nullptr))
        .WillOnce(testing::Return(0));
    std::string propertyValue;
    EXPECT_FALSE(androidInit.propertyGet(mPropertyName, propertyValue));
}

TEST_F(AndroidInitTest, property_get_return_true)
{
    AndroidInit androidInit;
    std::string returnedPropertyValue = "foo";
    EXPECT_CALL(*mAndroidInitRequestMock, property_get(mPropertyName.c_str(), _, nullptr))
        .WillOnce(DoAll(::testing::SetCStringArg<1>(returnedPropertyValue.c_str()),
                        testing::Return(returnedPropertyValue.size())));
    std::string propertyValue;
    EXPECT_TRUE(androidInit.propertyGet(mPropertyName, propertyValue));
    EXPECT_EQ(propertyValue, returnedPropertyValue);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com