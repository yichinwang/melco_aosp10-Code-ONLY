/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HeaderReader.h"
#include "MockIStorageDevice.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class HeaderReaderTest : public Test {
public:
    HeaderReaderTest() {}

protected:
    MockIStorageDevice mMockIStorageDevice;
    HeaderReader mHeaderReader;
};

TEST_F(HeaderReaderTest, trigger_all_destructors_for_different_memory_types)
{
    auto headerReader{std::make_unique<HeaderReader>()};
}

TEST_F(HeaderReaderTest, must_return_true_if_read_is_successful)
{
    EXPECT_CALL(mMockIStorageDevice, read(_, _)).WillOnce([](void* buffer, uint32_t) {
        memcpy(buffer, LOGO_IMG_MAGIC, LOGO_IMG_MAGIC_SIZE);
        return true;
    });

    EXPECT_CALL(mMockIStorageDevice, setPosition(_)).WillOnce(Return(true));

    auto header = mHeaderReader.read(mMockIStorageDevice);

    EXPECT_TRUE(header != nullptr);
}

TEST_F(HeaderReaderTest, must_return_false_if_read_failed)
{
    EXPECT_CALL(mMockIStorageDevice, read(_, _)).WillOnce(Return(false));

    auto header = mHeaderReader.read(mMockIStorageDevice);

    EXPECT_TRUE(header == nullptr);
}

TEST_F(HeaderReaderTest, must_return_false_if_set_position_failed)
{
    EXPECT_CALL(mMockIStorageDevice, read(_, _)).WillOnce([](void* buffer, uint32_t) {
        memcpy(buffer, LOGO_IMG_MAGIC, LOGO_IMG_MAGIC_SIZE);
        return true;
    });

    EXPECT_CALL(mMockIStorageDevice, setPosition(_)).WillOnce(Return(false));

    auto header = mHeaderReader.read(mMockIStorageDevice);

    EXPECT_TRUE(header == nullptr);
}

TEST_F(HeaderReaderTest, must_return_false_if_header_is_invalid)
{
    EXPECT_CALL(mMockIStorageDevice, read(_, _)).WillOnce([](void* buffer, uint32_t) {
        memcpy(buffer, "INVALID!", LOGO_IMG_MAGIC_SIZE);
        return true;
    });

    auto header = mHeaderReader.read(mMockIStorageDevice);

    EXPECT_TRUE(header == nullptr);
}
