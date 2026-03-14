/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToIntConvertor.h"
#include "MockICyclicSignalConfigProvider.h"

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
using ::testing::Test;

class RxDataToIntConvertorTest : public Test {
protected:
    ~RxDataToIntConvertorTest();

    void initRxDataToIntConvertor(bool empty);

    std::string mSignalName{"sigName"};
    std::vector<uint8_t> mSrc;
    std::vector<uint8_t> mDst;

    int mSize{3};
    int mStart{4};
    float mFactor{2.0};
    float mOffset{5};

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    std::unordered_map<std::string, FrameParamConfig> mCanStorage;

    NiceMock<MockICyclicSignalConfigProvider> mMockICyclicSignalConfigProvider;
    std::unique_ptr<RxDataToIntConvertor> mRxDataToIntConvertor;
};

RxDataToIntConvertorTest::~RxDataToIntConvertorTest() {}

void RxDataToIntConvertorTest::initRxDataToIntConvertor(bool empty)
{
    if (!empty) {
        FrameParamConfig signalConfig{mSignalName, mSize,   mStart,
                                      mFactor,     mOffset, ByteOrder::BigEndian};
        mCanStorage.insert({mSignalName, signalConfig});
    }

    ON_CALL(mMockICyclicSignalConfigProvider, getCyclicSignalConfig())
        .WillByDefault(ReturnRef(mCanStorage));
    mRxDataToIntConvertor =
        std::make_unique<RxDataToIntConvertor>(mDataPacker, mMockICyclicSignalConfigProvider);
}

TEST_F(RxDataToIntConvertorTest, convert_should_return_false_if_name_signal_not_in_config)
{
    initRxDataToIntConvertor(true);
    mSrc = std::vector<uint8_t>(4);

    ASSERT_FALSE(mRxDataToIntConvertor->convert(mSignalName, mSrc, mDst));
}

TEST_F(RxDataToIntConvertorTest, convert_should_return_false_if_source_data_size_eq_0)
{
    initRxDataToIntConvertor(false);
    ASSERT_FALSE(mRxDataToIntConvertor->convert(mSignalName, mSrc, mDst));
}

TEST_F(RxDataToIntConvertorTest, convert_should_return_false_if_source_data_size_greater_than_4)
{
    initRxDataToIntConvertor(false);
    mSrc = std::vector<uint8_t>(5);

    ASSERT_FALSE(mRxDataToIntConvertor->convert(mSignalName, mSrc, mDst));
}

TEST_F(RxDataToIntConvertorTest, convert_should_return_true_and_converted_value)
{
    initRxDataToIntConvertor(false);

    int expectedData{7869499};
    mSrc = mDataPacker.pack(expectedData);  // std::vector<uint8_t>{0x3b, 0x14, 0x78, 0x00};

    ASSERT_TRUE(mRxDataToIntConvertor->convert(mSignalName, mSrc, mDst));

    int rawData{0};
    if (mDataPacker.unpack(mDst, rawData)) {
        int data = static_cast<int>((rawData - mOffset) / mFactor);  // inverted formula
        ASSERT_EQ(data, expectedData);
    }
    else {
        FAIL() << "Unpack failure.";
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
