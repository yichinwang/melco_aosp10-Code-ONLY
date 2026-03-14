/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LdtControl.h"
#include "CyclicReceiveCallback.h"
#include "MockILdtConfigProvider.h"
#include "MockILdtEventListener.h"

#include <mock/mock_LargeDataTrans.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::Mock;
using ::testing::NiceMock;
using ::testing::Return;

using largedatatrans::CyclicReceiveCallbackStatus;
using largedatatrans::RequestResult;

using MockILargeDataTrans = largedatatrans::mock_ILargeDataTrans;

ACTION(GetRequestResultSucceeded)
{
    std::promise<RequestResult> resultPromise;
    resultPromise.set_value(RequestResult::Succeeded);
    return resultPromise.get_future();
}

ACTION(GetRequestResultFailed)
{
    std::promise<RequestResult> resultPromise;
    resultPromise.set_value(RequestResult::Failed);
    return resultPromise.get_future();
}

ACTION(GetRequestResultCanceled)
{
    std::promise<RequestResult> resultPromise;
    resultPromise.set_value(RequestResult::Canceled);
    return resultPromise.get_future();
}

ACTION(GetRequestResultBusy)
{
    std::promise<RequestResult> resultPromise;
    resultPromise.set_value(RequestResult::Busy);
    return resultPromise.get_future();
}

ACTION(GetRequestResultUnexpected)
{
    using IntType = typename std::underlying_type<RequestResult>::type;
    RequestResult RequestResultUnexpected =
        static_cast<RequestResult>(static_cast<IntType>(RequestResult::Busy) + 1);

    std::promise<RequestResult> resultPromise;
    resultPromise.set_value(RequestResultUnexpected);
    return resultPromise.get_future();
}

class LdtControlTest : public ::testing::Test {
protected:
    LdtControlTest()
        : mMockILargeDataTrans{new NiceMock<MockILargeDataTrans>()}
        , mCyclicReceiveCallback{mMockLdtConfigProvider}
        , mLdtControl{std::unique_ptr<MockILargeDataTrans>(mMockILargeDataTrans),
                      mCyclicReceiveCallback, mMockLdtConfigProvider}
    {
    }
    ~LdtControlTest() override;

    void SetUp() override
    {
        ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
            .WillByDefault(GetRequestResultSucceeded());
        ON_CALL(mMockLdtConfigProvider, getCyclicDataSize()).WillByDefault(Return(100));
        ON_CALL(mMockLdtConfigProvider, getCyclicPeriod()).WillByDefault(Return(200));
    }

    NiceMock<MockILargeDataTrans>* mMockILargeDataTrans;

    NiceMock<MockILdtConfigProvider> mMockLdtConfigProvider;
    CyclicReceiveCallback mCyclicReceiveCallback;

    LdtControl mLdtControl;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
LdtControlTest::~LdtControlTest() {}

TEST_F(LdtControlTest, trigger_all_destructors_for_different_memory_types)
{
    auto ldtControl{
        std::make_unique<LdtControl>(nullptr, mCyclicReceiveCallback, mMockLdtConfigProvider)};
}

/**
 * Check that LdtControl transceive request for cyclicDataReceive to
 * LDT daemon.
 *
 * Expect result:
 *      Call largedatatrans::ILargeDataTrans.cyclicReceiveStart(...)
 *      when LdtControl.cyclicDataReceiveRequest() called
 */
TEST_F(LdtControlTest, cyclicDataReceiveRequest)
{
    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

/**
 * Check that LdtControl transceive request for cyclicReceiveStop to
 * LDT daemon.
 *
 * Expect result:
 *      Call largedatatrans::ILargeDataTrans.cyclicReceiveStop(...)
 *      when LdtControl.cyclicDataReceiveStopNotify() called
 */
TEST_F(LdtControlTest, cyclicDataReceiveStopNotify)
{
    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStop(_)).Times(1);

    mLdtControl.cyclicDataReceiveStopNotify();
}

TEST_F(LdtControlTest, must_use_correct_CyclicDataSize)
{
    constexpr int correctCyclicDataSize{140};
    constexpr uint32_t expectedCyclicDataSize{correctCyclicDataSize};

    ON_CALL(mMockLdtConfigProvider, getCyclicDataSize())
        .WillByDefault(Return(correctCyclicDataSize));

    std::unique_ptr<NiceMock<MockILargeDataTrans>> mockILargeDataTrans{
        std::make_unique<NiceMock<MockILargeDataTrans>>()};
    NiceMock<MockILargeDataTrans>* mockILargeDataTransRaw{mockILargeDataTrans.get()};
    ON_CALL(*mockILargeDataTransRaw, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultSucceeded());

    LdtControl ldtControl{std::move(mockILargeDataTrans), mCyclicReceiveCallback,
                          mMockLdtConfigProvider};

    EXPECT_CALL(*mockILargeDataTransRaw, cyclicReceiveStart(_, _, Eq(expectedCyclicDataSize), _))
        .Times(1);

    ldtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, negative_CyclicDataSize_must_be_zero)
{
    constexpr int negativeCyclicDataSize{-1};
    constexpr uint32_t expectedCyclicDataSize{0};

    ON_CALL(mMockLdtConfigProvider, getCyclicDataSize())
        .WillByDefault(Return(negativeCyclicDataSize));

    std::unique_ptr<NiceMock<MockILargeDataTrans>> mockILargeDataTrans{
        std::make_unique<NiceMock<MockILargeDataTrans>>()};
    NiceMock<MockILargeDataTrans>* mockILargeDataTransRaw{mockILargeDataTrans.get()};
    ON_CALL(*mockILargeDataTransRaw, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultSucceeded());

    LdtControl ldtControl{std::move(mockILargeDataTrans), mCyclicReceiveCallback,
                          mMockLdtConfigProvider};

    EXPECT_CALL(*mockILargeDataTransRaw, cyclicReceiveStart(_, _, Eq(expectedCyclicDataSize), _))
        .Times(1);

    ldtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, must_handle_Succeeded_result_of_cyclicDataReceiveRequest)
{
    ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultSucceeded());

    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, must_handle_Failed_result_of_cyclicDataReceiveRequest)
{
    ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultFailed());

    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, must_handle_Canceled_result_of_cyclicDataReceiveRequest)
{
    ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultCanceled());

    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, must_handle_Busy_result_of_cyclicDataReceiveRequest)
{
    ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultBusy());

    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

TEST_F(LdtControlTest, must_handle_Unexpected_result_of_cyclicDataReceiveRequest)
{
    ON_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _))
        .WillByDefault(GetRequestResultUnexpected());

    EXPECT_CALL(*mMockILargeDataTrans, cyclicReceiveStart(_, _, _, _)).Times(1);

    mLdtControl.cyclicDataReceiveRequest();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
