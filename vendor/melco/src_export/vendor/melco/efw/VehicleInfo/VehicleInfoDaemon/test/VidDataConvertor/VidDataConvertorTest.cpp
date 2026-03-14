/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VidDataConvertor.h"
#include "MockIDataConverter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class VidDataConvertorTest : public Test {
protected:
    VidDataConvertorTest()
        : mName{"test"}
        , mData{1, 2, 3, 4}
        , mMockIntDataConverter{nullptr}
        , mMockFloatDataConverter{nullptr}
        , mMockRawDataConverter{nullptr}
    {
        auto intConverter{std::make_unique<MockIDataConverter>()};
        mMockIntDataConverter = intConverter.get();
        mVidDataConvertor.addConverter(common::ParamType::TYPE_INT, std::move(intConverter));

        auto floatConverter{std::make_unique<MockIDataConverter>()};
        mMockFloatDataConverter = floatConverter.get();
        mVidDataConvertor.addConverter(common::ParamType::TYPE_FLOAT, std::move(floatConverter));

        auto rawConverter{std::make_unique<MockIDataConverter>()};
        mMockRawDataConverter = rawConverter.get();
        mVidDataConvertor.addConverter(common::ParamType::TYPE_RAW, std::move(rawConverter));

        ON_CALL(*mMockIntDataConverter, convert(mName, mData, _)).WillByDefault(Return(true));
        ON_CALL(*mMockFloatDataConverter, convert(mName, mData, _)).WillByDefault(Return(true));
        ON_CALL(*mMockRawDataConverter, convert(mName, mData, _)).WillByDefault(Return(true));
    }
    ~VidDataConvertorTest() override;

    VidDataConvertor mVidDataConvertor;
    const std::string mName;
    const std::vector<uint8_t> mData;

    MockIDataConverter* mMockIntDataConverter;
    MockIDataConverter* mMockFloatDataConverter;
    MockIDataConverter* mMockRawDataConverter;
};

VidDataConvertorTest::~VidDataConvertorTest() {}

TEST_F(VidDataConvertorTest, trigger_all_destructors_for_different_memory_types)
{
    auto vidDataConvertor{std::make_unique<VidDataConvertor>()};
}

TEST_F(VidDataConvertorTest, testIntConversionSuccessful)
{
    EXPECT_CALL(*mMockIntDataConverter, convert(mName, mData, _)).Times(1);
    EXPECT_CALL(*mMockFloatDataConverter, convert(mName, mData, _)).Times(0);
    EXPECT_CALL(*mMockRawDataConverter, convert(mName, mData, _)).Times(0);
    mVidDataConvertor.convert(mName, mData, common::ParamType::TYPE_INT);
}

TEST_F(VidDataConvertorTest, testFloatConversionSuccessful)
{
    EXPECT_CALL(*mMockFloatDataConverter, convert(mName, mData, _)).Times(1);
    EXPECT_CALL(*mMockIntDataConverter, convert(mName, mData, _)).Times(0);
    EXPECT_CALL(*mMockRawDataConverter, convert(mName, mData, _)).Times(0);
    mVidDataConvertor.convert(mName, mData, common::ParamType::TYPE_FLOAT);
}

TEST_F(VidDataConvertorTest, testRawConversionSuccessful)
{
    EXPECT_CALL(*mMockRawDataConverter, convert(mName, mData, _)).Times(1);
    EXPECT_CALL(*mMockIntDataConverter, convert(mName, mData, _)).Times(0);
    EXPECT_CALL(*mMockFloatDataConverter, convert(mName, mData, _)).Times(0);
    mVidDataConvertor.convert(mName, mData, common::ParamType::TYPE_RAW);
}

TEST_F(VidDataConvertorTest, convert_must_return_empty_result_if_conversion_failed)
{
    ON_CALL(*mMockIntDataConverter, convert(mName, mData, _)).WillByDefault(Return(false));
    EXPECT_CALL(*mMockIntDataConverter, convert(mName, mData, _)).Times(1);
    const auto result{mVidDataConvertor.convert(mName, mData, common::ParamType::TYPE_INT)};
    ASSERT_TRUE(result.empty());
}

TEST_F(VidDataConvertorTest,
       convert_must_return_empty_result_if_converter_for_data_type_is_not_defined)
{
    VidDataConvertor vidDataConverter;
    const auto result{vidDataConverter.convert(mName, mData, common::ParamType::TYPE_INT)};
    ASSERT_TRUE(result.empty());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
