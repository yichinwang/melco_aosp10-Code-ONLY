/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromIntConvertor.h"
#include "MockICanSignalConfigProvider.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;

class TxDataFromIntConvertorTest : public ::testing::Test {
public:
    TxDataFromIntConvertorTest();

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    size_t dstRefSize = 4;
    std::vector<uint8_t> mSrc;
    std::vector<uint8_t> mDstRef;  // reference value

    int offset = 5;
    float factor = 2.5;
    int size = 32;
    double min = 1.1;
    double max = 10.2;
    const std::string mSignalName1;
    const std::string mSignalName2;
    const std::string mSignalName3;
    const std::string mSignalName4;
    const std::string mSignalName5;
    CanSignalConfig sigConf;
    CanSignalConfig sigConfFactorTooLow;
    CanSignalConfig sigConfSizeTooBig;
    CanSignalConfig sigConfSizeTooLow;
    CanSignalConfig sigConfSizeNotAligned;
    std::unordered_map<std::string, CanSignalConfig> signals;

    NiceMock<MockICanSignalConfigProvider> mMockCanSignalConfigProvider;
    std::unique_ptr<TxDataFromIntConvertor> mTxDataFromIntConvertor;
};

TxDataFromIntConvertorTest::TxDataFromIntConvertorTest()
    : mSrc{1, 2, 3, 4}
    , mDstRef(dstRefSize, 0)
    , mSignalName1{"Param1"}
    , mSignalName2{"Param2"}
    , mSignalName3{"Param3"}
    , mSignalName4{"Param4"}
    , mSignalName5{"Param5"}
    , sigConf(mSignalName1, 1, size, 1, offset, factor, min, max, "", "")
    , sigConfFactorTooLow{mSignalName2, 1, size, 1, offset, 0.0f, min, max, "", ""}
    , sigConfSizeTooBig{mSignalName3, 1, 64, 1, offset, factor, min, max, "", ""}
    , sigConfSizeTooLow{mSignalName4, 1, 0, 1, offset, factor, min, max, "", ""}
    , sigConfSizeNotAligned(mSignalName5, 1, 9, 1, offset, factor, min, max, "", "")

    , signals{{mSignalName1, sigConf},
              {mSignalName2, sigConfFactorTooLow},
              {mSignalName3, sigConfSizeTooBig},
              {mSignalName4, sigConfSizeTooLow},
              {mSignalName5, sigConfSizeNotAligned}}
{
    ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig()).WillByDefault(ReturnRef(signals));
    mTxDataFromIntConvertor.reset(
        new TxDataFromIntConvertor(mDataPacker, mMockCanSignalConfigProvider));

    // Calculates reference value
    const int bitsInByte = 8;
    int32_t integerVar = 0;
    for (size_t i = 0; i < sizeof(int32_t) && i < mSrc.size(); i++) {
        integerVar |= static_cast<int32_t>(mSrc[mSrc.size() - 1 - i]);
        if (i < 3) {
            integerVar <<= bitsInByte;
        }
    }
    float floatCanValue = (static_cast<float>(integerVar - offset) / static_cast<float>(factor));
    uint32_t canValue = static_cast<uint32_t>(floor(floatCanValue));
    for (size_t i = 0; i < dstRefSize && i < sizeof(int32_t); i++) {
        uint8_t tempVal = static_cast<uint8_t>(canValue & static_cast<uint32_t>(0xFF));
        mDstRef[i] = tempVal;
        canValue >>= bitsInByte;
    }
}

/**
 * Verifies that TxDataFromIntConvertor::convert() calculates correct value.
 * For verification, obtained value is being compared with refernce value.
 */
TEST_F(TxDataFromIntConvertorTest, must_calculate_the_same_value_as_reference_value)
{
    // Arrangements
    std::vector<uint8_t> dst;

    // Action
    bool result = mTxDataFromIntConvertor->convert(mSignalName1, mSrc, dst);

    // Verification
    EXPECT_TRUE(result);
    EXPECT_EQ(dst.size(), mDstRef.size());
    for (size_t i = 0; i < dstRefSize && i < dst.size(); i++) {
        EXPECT_EQ(dst[i], mDstRef[i]);
    }
}

/**
 * Verifies that TxDataFromIntConvertor::convert() will not calculate if
 * signal is not found in Can Signal Config file.
 */
TEST_F(TxDataFromIntConvertorTest, does_not_calculate_if_signal_is_not_found_in_config_file)
{
    // Arrangements
    std::vector<uint8_t> dst;

    // Action
    bool result = mTxDataFromIntConvertor->convert("Prm", mSrc, dst);

    // Verification
    EXPECT_FALSE(result);
}

/**
 * Verifies that TxDataFromIntConvertor::convert() will not calculate if
 * input data have incorrect size.
 */
TEST_F(TxDataFromIntConvertorTest, does_not_calculate_if_input_data_have_incorrect_size)
{
    // Arrangements
    std::vector<uint8_t> src = {1, 2, 3};
    std::vector<uint8_t> dst;

    // Action
    bool result = mTxDataFromIntConvertor->convert(mSignalName1, src, dst);

    // Verification
    EXPECT_FALSE(result);
}

TEST_F(TxDataFromIntConvertorTest, conversion_must_fail_if_Config_Factor_is_too_low)
{
    std::vector<uint8_t> dst;

    const bool result = mTxDataFromIntConvertor->convert(mSignalName2, mSrc, dst);

    EXPECT_FALSE(result);
}

TEST_F(TxDataFromIntConvertorTest, conversion_must_fail_if_Config_Size_is_too_big)
{
    std::vector<uint8_t> dst;

    const bool result = mTxDataFromIntConvertor->convert(mSignalName3, mSrc, dst);

    EXPECT_FALSE(result);
}

TEST_F(TxDataFromIntConvertorTest, conversion_must_fail_if_Config_Size_is_too_low)
{
    std::vector<uint8_t> dst;

    const bool result = mTxDataFromIntConvertor->convert(mSignalName4, mSrc, dst);

    EXPECT_FALSE(result);
}

TEST_F(TxDataFromIntConvertorTest, conversion_must_handle_not_aligned_Config_Size)
{
    std::vector<uint8_t> dst;

    const bool result = mTxDataFromIntConvertor->convert(mSignalName5, mSrc, dst);

    EXPECT_TRUE(result);
    EXPECT_EQ(dst.size(), 2u);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
