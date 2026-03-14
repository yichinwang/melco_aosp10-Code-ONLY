/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIByteOrderExtractor.h"

#include "BigEndianExtractor.h"
#include "CyclicParamExtractor.h"
#include "LittleEndianExtractor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::AllOf;
using ::testing::Field;
using ::testing::NiceMock;
using ::testing::Test;

class CyclicParamExtractorTest : public Test {
public:
    ~CyclicParamExtractorTest();

    CyclicParamExtractorTest()
        : mCyclicParamExtractor{mDataFrames}
    {
        mBigEndByteOrderExtractorMock = new NiceMock<MockIByteOrderExtractor>();
        mLitEndByteOrderExtractorMock = new NiceMock<MockIByteOrderExtractor>();

        mCyclicParamExtractor.addExtractor(ByteOrder::BigEndian, mBigEndByteOrderExtractorMock);
        mCyclicParamExtractor.addExtractor(ByteOrder::LittleEndian, mLitEndByteOrderExtractorMock);
    }

protected:
    NiceMock<MockIByteOrderExtractor>* mBigEndByteOrderExtractorMock;
    NiceMock<MockIByteOrderExtractor>* mLitEndByteOrderExtractorMock;
    CyclicParamExtractor mCyclicParamExtractor;

    std::vector<uint8_t> mDataFrames;
};

CyclicParamExtractorTest::~CyclicParamExtractorTest() {}

auto MatchFrameParamConfig(const FrameParamConfig& expected)
{
    return AllOf(Field(&FrameParamConfig::mName, expected.mName),
                 Field(&FrameParamConfig::mSize, expected.mSize),
                 Field(&FrameParamConfig::mStart, expected.mStart),
                 Field(&FrameParamConfig::mFactor, expected.mFactor),
                 Field(&FrameParamConfig::mOffset, expected.mOffset),
                 Field(&FrameParamConfig::mByteOrder, expected.mByteOrder));
}

TEST_F(CyclicParamExtractorTest, extract_must_call_IByteOrderExtractor_big_end_extruct)
{
    const std::string frameParamName{"SomeName"};
    constexpr int frameParamSize{123};
    constexpr int frameParamStart{12};

    FrameParamConfig frameParamConfig{
        frameParamName, frameParamSize, frameParamStart, 0.0, 0.0, ByteOrder::BigEndian};

    EXPECT_CALL(*mBigEndByteOrderExtractorMock,
                extract(MatchFrameParamConfig(frameParamConfig), mDataFrames))
        .Times(1);
    mCyclicParamExtractor.extract(frameParamConfig);
}

TEST_F(CyclicParamExtractorTest, extract_must_call_IByteOrderExtractor_lit_end_extruct)
{
    const std::string frameParamName{"SomeName"};
    constexpr int frameParamSize{123};
    constexpr int frameParamStart{12};
    constexpr float frameParamFactor{0.0};
    constexpr float frameParamOffset{0.0};
    constexpr ByteOrder ByteOrder{ByteOrder::LittleEndian};

    FrameParamConfig frameParamConfig{frameParamName,   frameParamSize,   frameParamStart,
                                      frameParamFactor, frameParamOffset, ByteOrder};

    EXPECT_CALL(*mLitEndByteOrderExtractorMock,
                extract(MatchFrameParamConfig(frameParamConfig), mDataFrames))
        .Times(1);
    mCyclicParamExtractor.extract(frameParamConfig);
}

TEST_F(CyclicParamExtractorTest, add_nullptr_extractor)
{
    std::vector<uint8_t> data;
    CyclicParamExtractor extractor{data};

    FrameParamConfig bigEndFrame{"name", 100, 200, 0.1f, 0.2f, ByteOrder::BigEndian};
    FrameParamConfig litEndFrame{"name", 100, 200, 0.1f, 0.2f, ByteOrder::LittleEndian};

    extractor.addExtractor(ByteOrder::BigEndian, nullptr);
    extractor.addExtractor(ByteOrder::LittleEndian, nullptr);

    auto resultBigEnd = extractor.extract(bigEndFrame);
    auto resultLitEnd = extractor.extract(litEndFrame);

    ASSERT_TRUE(resultBigEnd.empty());
    ASSERT_TRUE(resultLitEnd.empty());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
