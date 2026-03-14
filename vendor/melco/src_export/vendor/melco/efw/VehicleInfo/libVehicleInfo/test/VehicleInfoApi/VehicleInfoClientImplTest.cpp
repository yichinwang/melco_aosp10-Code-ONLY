/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "IGetRequestHandlerMock.h"
#include "IListenerHolderMock.h"
#include "ISetRequestHandlerMock.h"
#include "ISubscriptionManagerMock.h"
#include "IVehicleInfoLibServiceLocatorMock.h"
#include "IVehicleInfoListener.h"
#include "VehicleInfoClientImpl.h"

using namespace testing;

using namespace com::mitsubishielectric::ahu::vehicleinfo;
using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

class VehicleInfoListener : public IVehicleInfoListener {
public:
    void notifyChange(const std::string&,
                      const std::string&,
                      const std::string&,
                      const std::vector<uint8_t>) override
    {
    }
    void notifyChange(const std::string&,
                      const std::string&,
                      const std::string&,
                      const int32_t) override
    {
    }
    void notifyChange(const std::string&,
                      const std::string&,
                      const std::string&,
                      const int64_t) override
    {
    }
    void notifyChange(const std::string&,
                      const std::string&,
                      const std::string&,
                      const float) override
    {
    }
};

/**
 * Test Fixtures for VehicleInfoClientImpl class
 */
class VehicleInfoClientImplTest : public Test {
public:
    VehicleInfoClientImplTest() {}

private:
    void createVehicleInfoClientImplInstance()
    {
        EXPECT_CALL(mIVehicleInfoLibServiceLocatorMock, getListenerHandler()).Times(1);
        EXPECT_CALL(mIVehicleInfoLibServiceLocatorMock, getSubscriptionManager()).Times(1);
        EXPECT_CALL(mIVehicleInfoLibServiceLocatorMock, getRequestHandler()).Times(1);
        EXPECT_CALL(mIVehicleInfoLibServiceLocatorMock, setRequestHandler()).Times(1);

        mVehicleInfoClientImpl.reset(new VehicleInfoClientImpl(mIVehicleInfoLibServiceLocatorMock));
    }

protected:
    void SetUp() override
    {
        ON_CALL(mIVehicleInfoLibServiceLocatorMock, getListenerHandler())
            .WillByDefault(ReturnRef(mIListenerHolderMock));
        ON_CALL(mIVehicleInfoLibServiceLocatorMock, getSubscriptionManager())
            .WillByDefault(ReturnRef(mISubscriptionManagerMock));
        ON_CALL(mIVehicleInfoLibServiceLocatorMock, getRequestHandler())
            .WillByDefault(ReturnRef(mIGetRequestHandlerMock));
        ON_CALL(mIVehicleInfoLibServiceLocatorMock, setRequestHandler())
            .WillByDefault(ReturnRef(mISetRequestHandlerMock));

        createVehicleInfoClientImplInstance();
    }

    void TearDown() override { mVehicleInfoClientImpl.reset(nullptr); }

    IListenerHolderMock mIListenerHolderMock;
    ISubscriptionManagerMock mISubscriptionManagerMock;
    IGetRequestHandlerMock mIGetRequestHandlerMock;
    ISetRequestHandlerMock mISetRequestHandlerMock;
    IVehicleInfoLibServiceLocatorMock mIVehicleInfoLibServiceLocatorMock;

    std::unique_ptr<VehicleInfoClientImpl> mVehicleInfoClientImpl;
};

TEST_F(VehicleInfoClientImplTest, get)
{
    // SetUp
    auto return_value{GetResponseStatus::OK};
    const std::string default_name{"default name"};
    std::vector<uint8_t> default_data{0, 1, 2, 3};

    ON_CALL(mIGetRequestHandlerMock, get(_, Matcher<std::vector<uint8_t>&>(default_data)))
        .WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mIGetRequestHandlerMock, get(default_name, default_data)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->get(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, getInt)
{
    // SetUp
    auto return_value{GetResponseStatus::OK};
    const std::string default_name{"default name"};
    int32_t default_data{123456789};

    ON_CALL(mIGetRequestHandlerMock, get(_, default_data)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mIGetRequestHandlerMock, get(default_name, default_data)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->get(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, getInt64)
{
    // SetUp
    auto return_value{GetResponseStatus::OK};
    const std::string default_name{"default name"};
    int64_t default_data{123456789};

    ON_CALL(mIGetRequestHandlerMock, get(_, default_data)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mIGetRequestHandlerMock, get(default_name, default_data)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->get(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, getFloat)
{
    // SetUp
    auto return_value{GetResponseStatus::OK};
    const std::string default_name{"default name"};
    float default_data{123456.789f};

    ON_CALL(mIGetRequestHandlerMock, get(_, default_data)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mIGetRequestHandlerMock, get(default_name, default_data)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->get(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, registerNotificationListener)
{
    // SetUp
    std::weak_ptr<IVehicleInfoListener> item;
    auto listener = std::make_shared<VehicleInfoListener>();

    ON_CALL(mIListenerHolderMock, setListener(_)).WillByDefault(SaveArg<0>(&item));

    // Call checks
    EXPECT_CALL(mIListenerHolderMock, setListener(_)).Times(1);

    // Actions
    mVehicleInfoClientImpl->registerNotificationlistener(
        std::weak_ptr<IVehicleInfoListener>(listener));

    // Checks
    ASSERT_EQ(listener, item.lock());
}

TEST_F(VehicleInfoClientImplTest, set)
{
    // SetUp
    auto return_value{SetResponseStatus::OK};
    const std::string default_name{"default name"};
    std::vector<uint8_t> default_data{0, 1, 2, 3};

    ON_CALL(mISetRequestHandlerMock, set(_, default_data)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISetRequestHandlerMock, set(default_name, default_data)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->set(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, setInt)
{
    // SetUp
    auto return_value{SetResponseStatus::OK};
    const std::string default_name{"default name"};
    constexpr int32_t default_data{123456789};

    ON_CALL(mISetRequestHandlerMock, set(_, Matcher<int32_t>(default_data)))
        .WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISetRequestHandlerMock, set(default_name, Matcher<int32_t>(default_data)))
        .Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->set(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, setInt64)
{
    // SetUp
    auto return_value{SetResponseStatus::OK};
    const std::string default_name{"default name"};
    constexpr int64_t default_data{123456789};

    ON_CALL(mISetRequestHandlerMock, set(_, Matcher<int64_t>(default_data)))
        .WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISetRequestHandlerMock, set(default_name, Matcher<int64_t>(default_data)))
        .Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->set(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, setFloat)
{
    // SetUp
    auto return_value{SetResponseStatus::OK};
    const std::string default_name{"default name"};
    constexpr float default_data{123456.789f};

    ON_CALL(mISetRequestHandlerMock, set(_, Matcher<float>(default_data)))
        .WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISetRequestHandlerMock, set(default_name, Matcher<float>(default_data))).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->set(default_name, default_data);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, subscribe)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, subscribe(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, subscribe(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->subscribe(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, subscribeInt)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, subscribeInt(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, subscribeInt(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->subscribeInt(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, subscribeInt64)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, subscribeInt64(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, subscribeInt64(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->subscribeInt64(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, subscribeFloat)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, subscribeFloat(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, subscribeFloat(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->subscribeFloat(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, unsubscribe)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, unsubscribe(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, unsubscribe(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->unsubscribe(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, unsubscribeInt)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, unsubscribeInt(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, unsubscribeInt(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->unsubscribeInt(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, unsubscribeInt64)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, unsubscribeInt64(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, unsubscribeInt64(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->unsubscribeInt64(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}

TEST_F(VehicleInfoClientImplTest, unsubscribeFloat)
{
    // SetUp
    auto return_value{SubscriptionResponseStatus::OK};
    const std::string default_name{"default name"};

    ON_CALL(mISubscriptionManagerMock, unsubscribeFloat(_)).WillByDefault(Return(return_value));

    // Call checks
    EXPECT_CALL(mISubscriptionManagerMock, unsubscribeFloat(default_name)).Times(1);

    // Actions
    auto status = mVehicleInfoClientImpl->unsubscribeFloat(default_name);

    // Checks
    ASSERT_EQ(status, return_value);
}
