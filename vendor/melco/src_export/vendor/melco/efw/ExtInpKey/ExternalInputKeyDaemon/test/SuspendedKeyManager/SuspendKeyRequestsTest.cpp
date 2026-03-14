/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendKeyRequests.h"
#include "KeyConverter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class SuspendKeyRequestsTest : public ::testing::Test {
protected:
    SuspendKeyRequestsTest()
        : mKey(BROWSE_ENTER)
        , mInvalidKey(KEYS_COUNT)
        , mSuspendKeyRequests(std::make_unique<SuspendKeyRequests>(mKeyConverter))
    {
    }

    KeyConverter mKeyConverter;
    const EKey mKey;
    const EKey mInvalidKey;
    std::unique_ptr<SuspendKeyRequests> mSuspendKeyRequests;
};

TEST_F(SuspendKeyRequestsTest, AddInvalidKey)
{
    ASSERT_FALSE(mSuspendKeyRequests->add(mInvalidKey));
}

TEST_F(SuspendKeyRequestsTest, AddValidKey) { ASSERT_TRUE(mSuspendKeyRequests->add(mKey)); }

TEST_F(SuspendKeyRequestsTest, RemoveKey)
{
    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_TRUE(mSuspendKeyRequests->remove(mKey));
}

TEST_F(SuspendKeyRequestsTest, RemoveInvalidKey)
{
    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_FALSE(mSuspendKeyRequests->remove(mInvalidKey));
}

TEST_F(SuspendKeyRequestsTest, RemoveAnotherKey)
{
    EKey anotherKey = SCREEN_OFF;

    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_FALSE(mSuspendKeyRequests->remove(anotherKey));
}

TEST_F(SuspendKeyRequestsTest, DoubleAdding)
{
    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_TRUE(mSuspendKeyRequests->remove(mKey));
}

TEST_F(SuspendKeyRequestsTest, IsKeyNotificationSuspendedKeyNotAdded)
{
    KeyUniqueId keyUniqueId;

    mKeyConverter.eKeyToKeyUniqueId(mKey, keyUniqueId);

    ASSERT_FALSE(mSuspendKeyRequests->isKeyNotificationSuspended(keyUniqueId));
}

TEST_F(SuspendKeyRequestsTest, IsKeyNotificationSuspended)
{
    KeyUniqueId keyUniqueId;

    mKeyConverter.eKeyToKeyUniqueId(mKey, keyUniqueId);

    ASSERT_TRUE(mSuspendKeyRequests->add(mKey));
    ASSERT_TRUE(mSuspendKeyRequests->isKeyNotificationSuspended(keyUniqueId));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
