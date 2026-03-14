/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyConverter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class KeyConverterTest : public ::testing::Test {
protected:
    KeyConverterTest()
        : m_keyConverter(std::make_unique<KeyConverter>())
    {
    }

    std::unique_ptr<KeyConverter> m_keyConverter;
};

TEST_F(KeyConverterTest, EKeyInvalidKeyUniqueId)
{
    KeyUniqueId keyUniqueId = KeyUniqueId::KEYS_COUNT;
    EKey actualKey;

    ASSERT_FALSE(m_keyConverter->keyUniqueIdToEkey(keyUniqueId, actualKey));
}

TEST_F(KeyConverterTest, EKeyValidKeyUniqueId)
{
    KeyUniqueId keyUniqueId = KeyUniqueId::SEEK_DOWN;
    EKey actualKey;

    ASSERT_TRUE(m_keyConverter->keyUniqueIdToEkey(keyUniqueId, actualKey));
    EXPECT_EQ(actualKey, SEEK_DOWN);
}

TEST_F(KeyConverterTest, AndroidFwKeyInvalidKeyUniqueId)
{
    KeyUniqueId keyUniqueId = KeyUniqueId::KEYS_COUNT;
    AndroidFwKey actualKey;

    ASSERT_FALSE(m_keyConverter->keyUniqueIdToAndroidFwKey(keyUniqueId, actualKey));
}

TEST_F(KeyConverterTest, SecondPartyAppKeyInvalidKeyUniqueId)
{
    KeyUniqueId keyUniqueId = KeyUniqueId::KEYS_COUNT;
    SecondPartyAppKey actualKey;

    ASSERT_FALSE(m_keyConverter->keyUniqueIdToSecondPartyAppKey(keyUniqueId, actualKey));
}

TEST_F(KeyConverterTest, InvalidSecondPartyAppKey)
{
    SecondPartyAppKey secondPartyAppKey = SecondPartyAppKey::UNKNOWN;
    KeyUniqueId actualKeyUniqueId;

    ASSERT_FALSE(
        m_keyConverter->secondPartyAppKeyToKeyUniqueId(secondPartyAppKey, actualKeyUniqueId));
}

TEST_F(KeyConverterTest, SecondPartyAppKeyToEkeyInvalid)
{
    SecondPartyAppKey secondPartyAppKey = SecondPartyAppKey::UNKNOWN;
    EKey actualKey;

    ASSERT_FALSE(m_keyConverter->secondPartyAppKeyToEkey(secondPartyAppKey, actualKey));
}

TEST_F(KeyConverterTest, EKeyToKeyUniqueIdInvalid)
{
    EKey key = KEYS_COUNT;
    KeyUniqueId actualKeyUniqueId;

    ASSERT_FALSE(m_keyConverter->eKeyToKeyUniqueId(key, actualKeyUniqueId));
}

TEST_F(KeyConverterTest, EKeyToKeyUniqueIdValid)
{
    EKey key = BROWSE_ENTER;
    KeyUniqueId actualKeyUniqueId;

    ASSERT_TRUE(m_keyConverter->eKeyToKeyUniqueId(key, actualKeyUniqueId));
    EXPECT_EQ(actualKeyUniqueId, KeyUniqueId::BROWSE_ENTER);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
