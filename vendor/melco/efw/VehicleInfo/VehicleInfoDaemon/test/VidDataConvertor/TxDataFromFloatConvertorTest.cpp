/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromFloatConvertor.h"
#include "MockICanSignalConfigProvider.h"

#include "MockIDataPacker.h"
#include <DataPacker.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;
using ::testing::NiceMock;

class TxDataFromFloatConvertorTest : public Test {
protected:
    TxDataFromFloatConvertorTest()

    {
        const CanSignalConfig testCanSignalConfig1(mTestValue1, 55, 32, 5, 1, 42.42f, 1.0, 10.1, "",
                                                   "");
        const CanSignalConfig testCanSignalConfig2(mTestValue2, 80, 8, 3, 2, 99.99f, 2.0, 11.2, "",
                                                   "");
        const CanSignalConfig testCanSignalConfig3(mTestValue3, 90, 0, 9, 4, 10.00f, 3.0, 12.3, "",
                                                   "");
        const CanSignalConfig testCanSignalConfig4(mTestValue4, 90, 48, 9, 4, 10.00f, 4.0, 13.4, "",
                                                   "");
        const CanSignalConfig testCanSignalConfig5(mTestValue5, 90, 48, 9, 4, 0.0f, 5.0, 14.5, "",
                                                   "");
        const CanSignalConfig testCanSignalConfig6(mTestValue6, 55, 9, 5, 1, 42.42f, 1.0, 10.1, "",
                                                   "");

        mTestMap.insert(std::make_pair(testCanSignalConfig1.mSignalName, testCanSignalConfig1));
        mTestMap.insert(std::make_pair(testCanSignalConfig2.mSignalName, testCanSignalConfig2));
        mTestMap.insert(std::make_pair(testCanSignalConfig3.mSignalName, testCanSignalConfig3));
        mTestMap.insert(std::make_pair(testCanSignalConfig4.mSignalName, testCanSignalConfig4));
        mTestMap.insert(std::make_pair(testCanSignalConfig5.mSignalName, testCanSignalConfig5));
        mTestMap.insert(std::make_pair(testCanSignalConfig6.mSignalName, testCanSignalConfig6));

        ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig())
            .WillByDefault(ReturnRef(mTestMap));

        mTxFloatConvertor.reset(
            new TxDataFromFloatConvertor(mDataPacker, mMockCanSignalConfigProvider));
    }
    ~TxDataFromFloatConvertorTest() override;

    const std::string mTestValue1 = "testValue1";
    const std::string mTestValue2 = "testValue2";
    const std::string mTestValue3 = "testValue3";
    const std::string mTestValue4 = "testValue4";
    const std::string mTestValue5 = "testValue5";
    const std::string mTestValue6 = "testValue6";

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    NiceMock<MockICanSignalConfigProvider> mMockCanSignalConfigProvider;
    std::unique_ptr<TxDataFromFloatConvertor> mTxFloatConvertor;
    std::unordered_map<std::string, CanSignalConfig> mTestMap;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
TxDataFromFloatConvertorTest::~TxDataFromFloatConvertorTest() {}

TEST_F(TxDataFromFloatConvertorTest, testConversion)
{
    constexpr float testValue = 305.7f;
    constexpr float testFactor = 42.42f;
    constexpr int testOffset = 1;
    constexpr float expectedResult = static_cast<int32_t>((testValue - testOffset) / testFactor);
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue1, source, result);
    int32_t actualResult;
    mDataPacker.unpack(result, actualResult);
    ASSERT_TRUE(success);
    ASSERT_EQ(actualResult, expectedResult);
}

TEST_F(TxDataFromFloatConvertorTest, testOutputSize)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue2, source, result);
    ASSERT_TRUE(success);
    ASSERT_EQ(result.size(), 1UL);
}

TEST_F(TxDataFromFloatConvertorTest, testIncorrectSize)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue4, source, result);
    ASSERT_FALSE(success);
}

TEST_F(TxDataFromFloatConvertorTest, testNullFactor)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue5, source, result);
    ASSERT_FALSE(success);
}

TEST_F(TxDataFromFloatConvertorTest, testNotInMap)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert("StrangeValue", source, result);
    ASSERT_FALSE(success);
}

TEST_F(TxDataFromFloatConvertorTest, testNullSize)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue3, source, result);
    ASSERT_FALSE(success);
}

TEST_F(TxDataFromFloatConvertorTest, convert_must_fail_if_source_is_empty)
{
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue1, {}, result);
    ASSERT_FALSE(success);
}

TEST_F(TxDataFromFloatConvertorTest, convert_must_handle_not_aligned_config_size)
{
    constexpr float testValue = 5.7f;
    const std::vector<uint8_t> source = mDataPacker.pack(testValue);
    std::vector<uint8_t> result(sizeof(int32_t));
    const bool success = mTxFloatConvertor->convert(mTestValue6, source, result);
    ASSERT_TRUE(success);
    ASSERT_EQ(result.size(), 2UL);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
