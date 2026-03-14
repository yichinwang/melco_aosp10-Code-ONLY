/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromInt64Converter.h"
#include "MockICanSignalConfigProvider.h"

#include "VehicleInfoDaemonLog.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>

#include <memory>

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

class TxDataFromInt64ConverterTest : public Test {
protected:
    TxDataFromInt64ConverterTest()
        : mTestSignalName{"test_signal_name"}
        , CanSignalId{1}
        , mSignalSizeBits{40}
        , mFrameId{1}
        , mTestOffset{1}
        , mTestFactor{1.1f}
        , mMinValidValue{1.1}
        , mMaxValidValue{10.2}
        , mTestValue{0x3ffffffff}  // more than 32 bits
        , mExpectedResult{static_cast<int64_t>((mTestValue - mTestOffset) / mTestFactor)}
        , mCanSignalConfig{mTestSignalName, CanSignalId, mSignalSizeBits, mFrameId,
                           mTestOffset,     mTestFactor, mMinValidValue,  mMaxValidValue,
                           mChannelName,    mFrameName}
        , mCanSignalConfigFactorTooLow{mTestSignalName, CanSignalId,    mSignalSizeBits,
                                       mFrameId,        mTestOffset,    0.0f,
                                       mMinValidValue,  mMaxValidValue, mChannelName,
                                       mFrameName}
        , mCanSignalConfigSizeTooLow{mTestSignalName, CanSignalId,    0,
                                     mFrameId,        mTestOffset,    mTestFactor,
                                     mMinValidValue,  mMaxValidValue, mChannelName,
                                     mFrameName}
        , mCanSignalConfigSizeTooBig{mTestSignalName, CanSignalId,    65,
                                     mFrameId,        mTestOffset,    mTestFactor,
                                     mMinValidValue,  mMaxValidValue, mChannelName,
                                     mFrameName}
        , mCanSignalConfigSizeNotAligned{mTestSignalName, CanSignalId,    9,
                                         mFrameId,        mTestOffset,    mTestFactor,
                                         mMinValidValue,  mMaxValidValue, mChannelName,
                                         mFrameName}

        , mSrc{mDataPacker.pack(mTestValue)}
        , mDataMap{{mTestSignalName, mCanSignalConfig}}
    {
        // InitializeVehicleInfoDaemonLogMessages();
        ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig())
            .WillByDefault(ReturnRef(mDataMap));
        mConverter =
            std::make_unique<TxDataFromInt64Converter>(mDataPacker, mMockCanSignalConfigProvider);
    }
    ~TxDataFromInt64ConverterTest() override;

    common::DataPacker mDataPacker;
    NiceMock<MockIDataPacker> mMockIDataPacker;

    const std::string mTestSignalName;
    const int CanSignalId;
    const int mSignalSizeBits;
    const int mFrameId;
    const int mTestOffset;
    const float mTestFactor;
    const double mMinValidValue;
    const double mMaxValidValue;
    const std::string mChannelName;
    const std::string mFrameName;

    const int64_t mTestValue;
    const int64_t mExpectedResult;

    const CanSignalConfig mCanSignalConfig;
    const CanSignalConfig mCanSignalConfigFactorTooLow;
    const CanSignalConfig mCanSignalConfigSizeTooLow;
    const CanSignalConfig mCanSignalConfigSizeTooBig;
    const CanSignalConfig mCanSignalConfigSizeNotAligned;
    const std::vector<uint8_t> mSrc;
    const std::unordered_map<std::string, CanSignalConfig> mDataMap;

    NiceMock<MockICanSignalConfigProvider> mMockCanSignalConfigProvider;

    std::unique_ptr<TxDataFromInt64Converter> mConverter;
};

static auto unpackFromByteArr(const std::vector<uint8_t>& src, int64_t& value) -> bool
{
    // DataConverter::unpack requires "size-of-vector" == "bytes-in-type"
    const int mMaxDataSizeBytes{sizeof(value)};
    std::vector<uint8_t> newSrc{src};
    if (src.size() < mMaxDataSizeBytes) {
        const uint8_t diff = static_cast<uint8_t>(mMaxDataSizeBytes - src.size());
        for (uint8_t i = 0; i < diff; i++) {
            newSrc.emplace_back(0);
        }
    }

    common::DataPacker dataPacker;
    return dataPacker.unpack(newSrc, value);
}

TxDataFromInt64ConverterTest::~TxDataFromInt64ConverterTest()
{
    // TerminateVehicleInfoDaemonLogMessages();
}

TEST_F(TxDataFromInt64ConverterTest, testConversionSuccessful)
{
    std::vector<uint8_t> dst;
    const bool converted{mConverter->convert(mTestSignalName, mSrc, dst)};

    int64_t result{};
    bool success{false};
    if (converted) {
        success = unpackFromByteArr(dst, result);
    }

    ASSERT_TRUE(converted);
    ASSERT_TRUE(success);
    ASSERT_FLOAT_EQ(mExpectedResult, result);
}

TEST_F(TxDataFromInt64ConverterTest, testWrongConfig)
{
    const std::string differentName{"wrong_name"};
    const std::unordered_map<std::string, CanSignalConfig> map{{differentName, mCanSignalConfig}};

    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(map));
    auto mConverter{
        std::make_unique<TxDataFromInt64Converter>(mDataPacker, mMockCanSignalConfigProvider)};

    std::vector<uint8_t> dst;
    const bool converted{mConverter->convert(mTestSignalName, mSrc, dst)};

    int64_t result{};
    bool success{false};
    if (converted) {
        success = unpackFromByteArr(dst, result);
    }

    ASSERT_FALSE(converted);
    ASSERT_FALSE(success);
    ASSERT_NE(mExpectedResult, result);
}

TEST_F(TxDataFromInt64ConverterTest, testDataTooBig)
{
    const std::vector<uint8_t> invalidSrc{1, 2, 3, 4, 5, 6, 7, 8, 9};
    std::vector<uint8_t> dst{};
    const bool converted{mConverter->convert(mTestSignalName, invalidSrc, dst)};

    int64_t result{};
    bool success{false};
    if (converted) {
        success = unpackFromByteArr(dst, result);
    }

    ASSERT_FALSE(converted);
    ASSERT_FALSE(success);
    ASSERT_NE(mExpectedResult, result);
}

TEST_F(TxDataFromInt64ConverterTest, testDataTooLow)
{
    const std::vector<uint8_t> invalidSrc{1, 2};
    const std::vector<uint8_t> validSrc{1, 2, 0, 0, 0, 0, 0, 0};

    std::vector<uint8_t> dst1{};
    std::vector<uint8_t> dst2{};
    const bool converted1{mConverter->convert(mTestSignalName, invalidSrc, dst1)};
    const bool converted2{mConverter->convert(mTestSignalName, validSrc, dst2)};

    int64_t result{};
    bool success{false};
    if (converted1) {
        success = unpackFromByteArr(dst1, result);
    }

    int64_t testValue{};
    const bool converted3{unpackFromByteArr(validSrc, testValue)};
    const int64_t expectedResult{static_cast<int64_t>((testValue - mTestOffset) / mTestFactor)};
    ASSERT_TRUE(converted1);
    ASSERT_TRUE(converted2);
    ASSERT_TRUE(converted3);
    ASSERT_TRUE(success);
    ASSERT_EQ(dst1, dst2);
    ASSERT_FLOAT_EQ(expectedResult, result);
}

TEST_F(TxDataFromInt64ConverterTest, convert_must_fail_if_Config_Factor_is_too_low)
{
    const std::unordered_map<std::string, CanSignalConfig> dataMap{
        {mTestSignalName, mCanSignalConfigFactorTooLow}};

    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(dataMap));

    TxDataFromInt64Converter converter{mDataPacker, mMockCanSignalConfigProvider};

    std::vector<uint8_t> dst;
    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};

    ASSERT_FALSE(converted);
}

TEST_F(TxDataFromInt64ConverterTest, convert_must_fail_if_Config_Size_is_too_big)
{
    const std::unordered_map<std::string, CanSignalConfig> dataMap{
        {mTestSignalName, mCanSignalConfigSizeTooBig}};

    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(dataMap));

    TxDataFromInt64Converter converter{mDataPacker, mMockCanSignalConfigProvider};

    std::vector<uint8_t> dst;
    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};

    ASSERT_FALSE(converted);
}

TEST_F(TxDataFromInt64ConverterTest, convert_must_fail_if_Config_Size_is_too_low)
{
    const std::unordered_map<std::string, CanSignalConfig> dataMap{
        {mTestSignalName, mCanSignalConfigSizeTooLow}};

    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(dataMap));

    TxDataFromInt64Converter converter{mDataPacker, mMockCanSignalConfigProvider};

    std::vector<uint8_t> dst;
    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};

    ASSERT_FALSE(converted);
}

TEST_F(TxDataFromInt64ConverterTest, convert_must_handle_not_aligned_Config_Size)
{
    const std::unordered_map<std::string, CanSignalConfig> dataMap{
        {mTestSignalName, mCanSignalConfigSizeNotAligned}};

    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(dataMap));

    TxDataFromInt64Converter converter{mDataPacker, mMockCanSignalConfigProvider};

    std::vector<uint8_t> dst;
    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};

    ASSERT_TRUE(converted);
    ASSERT_EQ(dst.size(), 2u);
}

TEST_F(TxDataFromInt64ConverterTest, convert_must_return_false_if_unpack_failed)
{
    ON_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).WillByDefault(Return(false));

    TxDataFromInt64Converter converter{mMockIDataPacker, mMockCanSignalConfigProvider};
    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(0);

    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};
    ASSERT_FALSE(converted);
}

TEST_F(TxDataFromInt64ConverterTest, convert_successfully_trim_unused_bytes)
{
    std::vector<uint8_t> lowVector{1};
    ON_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).WillByDefault(Return(true));
    ON_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).WillByDefault(Return(lowVector));

    TxDataFromInt64Converter converter{mMockIDataPacker, mMockCanSignalConfigProvider};
    std::vector<uint8_t> dst;

    EXPECT_CALL(mMockIDataPacker, unpack(_, Matcher<int64_t&>(_))).Times(1);
    EXPECT_CALL(mMockIDataPacker, pack(Matcher<int64_t>(_))).Times(1);

    const bool converted{converter.convert(mTestSignalName, mSrc, dst)};
    ASSERT_TRUE(converted);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
