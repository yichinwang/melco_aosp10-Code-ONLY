/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToFloatConverter.h"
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

using namespace testing;

class RxDataToFloatConverterTest : public Test {
protected:
    RxDataToFloatConverterTest()
        : mConverter{mMockIDataPacker, mMockCyclicSignalConfigProvider}
        , mTestValue{123456}
        , mTestOffset{1}
        , mTestFactor{1.1f}
        , mExpectedResult{(mTestValue * mTestFactor) + mTestOffset}
        , mTestName{"testName"}
        , mFrameParamConfig{"", 0, 0, mTestFactor, mTestOffset, ByteOrder::BigEndian}
        // name, size and size here are unimportant, so let's set them to 0
        , mSrc{mDataPacker.pack(mTestValue)}
        , mDataMap{{mTestName, mFrameParamConfig}}
    {
        ON_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).WillByDefault(Return(true));
        ON_CALL(mMockIDataPacker, pack(Matcher<float>(_)))
            .WillByDefault(Return(mExpectedResVector));
    }
    ~RxDataToFloatConverterTest() override;

    common::DataPacker mDataPacker;
    NiceMock<MockIDataPacker> mMockIDataPacker;
    NiceMock<MockICyclicSignalConfigProvider> mMockCyclicSignalConfigProvider;

    const RxDataToFloatConverter mConverter;
    const int mTestValue;
    const float mTestOffset;
    const float mTestFactor;
    const float mExpectedResult;
    const std::string mTestName;
    const FrameParamConfig mFrameParamConfig;
    const std::vector<uint8_t> mSrc;
    const std::vector<uint8_t> mExpectedResVector{1, 1};
    const std::unordered_map<std::string, FrameParamConfig> mDataMap;
};

RxDataToFloatConverterTest::~RxDataToFloatConverterTest() {}

TEST_F(RxDataToFloatConverterTest, must_return_correct_result_if_convert_method_successfull)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<float>(_))).Times(1);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_TRUE(converted);
    ASSERT_EQ(mExpectedResVector, dst);
}

TEST_F(RxDataToFloatConverterTest, must_return_false_on_wrong_config)
{
    const std::string differentName{"wrong_name"};
    const std::unordered_map<std::string, FrameParamConfig> map{{differentName, mFrameParamConfig}};

    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig()).WillByDefault(ReturnRef(map));

    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).Times(0);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<float>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_FALSE(converted);
    ASSERT_NE(mExpectedResVector, dst);
}

TEST_F(RxDataToFloatConverterTest, must_return_false_if_test_data_too_big)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    const std::vector<uint8_t> invalidSrc{1, 2, 3, 4, 5};
    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).Times(0);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<float>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, invalidSrc, dst)};

    ASSERT_FALSE(converted);
    ASSERT_NE(mExpectedResVector, dst);
}

TEST_F(RxDataToFloatConverterTest, must_return_true_if_test_data_too_low)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));

    const std::vector<uint8_t> invalidSrc{1, 2};
    const std::vector<uint8_t> validSrc{1, 2, 0, 0};

    std::vector<uint8_t> dst{};
    EXPECT_CALL(mMockIDataPacker, unpack(validSrc, Matcher<int32_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<float>(_))).Times(1);

    const bool converted{mConverter.convert(mTestName, invalidSrc, dst)};

    ASSERT_TRUE(converted);
    ASSERT_EQ(mExpectedResVector, dst);
}

TEST_F(RxDataToFloatConverterTest, must_return_false_if_unpack_failed)
{
    ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mDataMap));
    ON_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).WillByDefault(Return(false));

    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int32_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<float>(_))).Times(0);

    const bool converted{mConverter.convert(mTestName, mSrc, dst)};

    ASSERT_FALSE(converted);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
