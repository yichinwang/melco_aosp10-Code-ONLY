/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToInt64Converter.h"
#include "DataPacker.h"
#include "MockICyclicSignalConfigProvider.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Matcher;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class RxDataToInt64ConverterTest : public Test {
protected:
    RxDataToInt64ConverterTest()
        : mTestValue{0x3ffffffff}  // more than 32 bits
        , mTestOffset{1}
        , mTestFactor{1.1f}
        , mExpectedResult{static_cast<int64_t>((mTestValue * mTestFactor) + mTestOffset)}
        , mTestName{"testName"}
        , mFrameParamConfig{"", 0, 0, mTestFactor, mTestOffset, ByteOrder::BigEndian}
        // name, size and size here are unimportant, so let's set them to 0
        , mSrc{mDataPacker.pack(mTestValue)}
        , mDataMap{{mTestName, mFrameParamConfig}}
        , mConverter{mMockIDataPacker, mMockCyclicSignalConfigProvider}
    {
        ON_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).WillByDefault(Return(true));
        ON_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_)))
            .WillByDefault(Return(mExpectedResVector));
    }
    ~RxDataToInt64ConverterTest() override;

    common::DataPacker mDataPacker;
    NiceMock<MockIDataPacker> mMockIDataPacker;

    const int64_t mTestValue;
    const float mTestOffset;
    const float mTestFactor;
    const int64_t mExpectedResult;
    const std::string mTestName;
    const FrameParamConfig mFrameParamConfig;
    const std::vector<uint8_t> mSrc;
    const std::vector<uint8_t> mExpectedResVector{1, 1};
    const std::unordered_map<std::string, FrameParamConfig> mDataMap;

    NiceMock<MockICyclicSignalConfigProvider> mMockCyclicSignalConfigProvider;

    RxDataToInt64Converter mConverter;
};

RxDataToInt64ConverterTest::~RxDataToInt64ConverterTest() {}

TEST_F(RxDataToInt64ConverterTest, trigger_all_destructors_for_different_memory_types)
{
    auto rxDataToInt64Converter{
        std::make_unique<RxDataToInt64Converter>(mDataPacker, mMockCyclicSignalConfigProvider)};
}

TEST_F(RxDataToInt64ConverterTest, must_return_true_if_conversion_successful)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    std::vector<uint8_t> dst;
    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(1);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_TRUE(converted);
    ASSERT_EQ(mExpectedResVector, dst);
}

TEST_F(RxDataToInt64ConverterTest, must_return_false_on_wrong_config)
{
    const std::string differentName{"wrong_name"};
    const std::unordered_map<std::string, FrameParamConfig> map{{differentName, mFrameParamConfig}};

    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig()).WillByDefault(ReturnRef(map));

    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(0);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_FALSE(converted);
    ASSERT_NE(mExpectedResVector, dst);
}

TEST_F(RxDataToInt64ConverterTest, must_return_false_if_data_too_big)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    const std::vector<uint8_t> invalidSrc{1, 2, 3, 4, 5, 6, 7, 8, 9};
    std::vector<uint8_t> dst{};

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(0);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, invalidSrc, dst)};

    ASSERT_FALSE(converted);
    ASSERT_NE(mExpectedResVector, dst);
}

TEST_F(RxDataToInt64ConverterTest, must_return_true_if_data_too_low)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    const std::vector<uint8_t> invalidSrc{1, 2};
    const std::vector<uint8_t> validSrc{1, 2, 0, 0, 0, 0, 0, 0};

    std::vector<uint8_t> dst{};
    EXPECT_CALL(mMockIDataPacker, unpack(validSrc, Matcher<int64_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(1);

    const bool converted{mConverter.convert(mTestName, invalidSrc, dst)};

    ASSERT_TRUE(converted);
    ASSERT_EQ(mExpectedResVector, dst);
}

TEST_F(RxDataToInt64ConverterTest, must_return_false_if_config_is_NOT_found)
{
    const std::unordered_map<std::string, FrameParamConfig> emptyConfig;

    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(emptyConfig));

    std::vector<uint8_t> dst;
    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(0);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_FALSE(converted);
}

TEST_F(RxDataToInt64ConverterTest, must_return_false_if_unpack_failed)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));
    ON_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).WillByDefault(Return(false));

    std::vector<uint8_t> dst;
    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_FALSE(converted);
    ASSERT_NE(mExpectedResVector, dst);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
