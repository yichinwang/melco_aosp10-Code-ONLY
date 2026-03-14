/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxConvertionDecorator.h"
#include "MockICanChangeProcessor.h"
#include "MockIVidDataConvertor.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class TxConvertionDecoratorTest : public Test {
protected:
    TxConvertionDecoratorTest()
        : mTxConvertionDecorator{mMockCanChangeProcessor, mMockVidDataConvertor}
    {
    }
    ~TxConvertionDecoratorTest() override;

    MockICanChangeProcessor mMockCanChangeProcessor;
    MockIVidDataConvertor mMockVidDataConvertor;

    TxConvertionDecorator mTxConvertionDecorator;
    const int mClientId{1};
    const common::SetRequest mSetRequest{};
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
TxConvertionDecoratorTest::~TxConvertionDecoratorTest() {}

TEST_F(TxConvertionDecoratorTest, trigger_all_destructors_for_different_memory_types)
{
    auto txConvertionDecorator{
        std::make_unique<TxConvertionDecorator>(mMockCanChangeProcessor, mMockVidDataConvertor)};
}

TEST_F(TxConvertionDecoratorTest, testConversionSuccess)
{
    const std::vector<std::uint8_t> data{1, 2, 3};
    ON_CALL(mMockVidDataConvertor, convert(_, _, _)).WillByDefault(Return(data));
    ON_CALL(mMockCanChangeProcessor, process(_, _))
        .WillByDefault(Return(common::SetResponseStatus::OK));

    EXPECT_CALL(mMockVidDataConvertor,
                convert(mSetRequest.mKey, mSetRequest.mValue, mSetRequest.mType))
        .Times(1);
    EXPECT_CALL(mMockCanChangeProcessor, process(mClientId, _)).Times(1);

    const auto status = mTxConvertionDecorator.process(mClientId, mSetRequest);
    ASSERT_EQ(status, common::SetResponseStatus::OK);
}

TEST_F(TxConvertionDecoratorTest, testConversionFailure)
{
    const std::vector<std::uint8_t> data{};
    ON_CALL(mMockVidDataConvertor, convert(_, _, _)).WillByDefault(Return(data));

    EXPECT_CALL(mMockVidDataConvertor,
                convert(mSetRequest.mKey, mSetRequest.mValue, mSetRequest.mType))
        .Times(1);
    EXPECT_CALL(mMockCanChangeProcessor, process(mClientId, _)).Times(0);

    const auto status = mTxConvertionDecorator.process(mClientId, mSetRequest);
    ASSERT_EQ(status, common::SetResponseStatus::CONVERSION_ERROR);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
