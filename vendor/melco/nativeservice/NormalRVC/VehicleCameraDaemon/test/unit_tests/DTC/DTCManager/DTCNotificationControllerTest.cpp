/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuComInteraction/MockIDTCNotificationSender.h"
#include "DTC/CameraFailureDetection/MockIDtcCodeProvider.h"
#include "DTC/DTCManager/DTCNotificationController.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

namespace {
constexpr DtcCode SUPPORTED_CODE_1{DTC_CODE_HIGH, DTC_CODE_MIDDLE, DTC_CODE_LOW};
constexpr DtcCode SUPPORTED_CODE_2{DTC_CODE_HIGH + 1, DTC_CODE_MIDDLE + 1, DTC_CODE_LOW + 1};
}  // namespace

class DTCNotificationControllerTest : public ::testing::Test {
protected:
    DTCNotificationControllerTest()
        : mMockDtcNotificationSender{}
        , mDTCNotificationController{nullptr}
        , mIDTCGeneralEnableStatusListener{nullptr}
        , mIDTCRequstListener{nullptr}
    {
        EXPECT_CALL(mMockDtcCodeProvider, getDtcCodes())
            .Times(1)
            .WillOnce(Return(std::vector<DtcCode>{SUPPORTED_CODE_1, SUPPORTED_CODE_2}));

        mDTCNotificationController.reset(
            new DTCNotificationController{mMockDtcNotificationSender, mMockDtcCodeProvider});
        mIDTCGeneralEnableStatusListener = mDTCNotificationController;
        mIDTCRequstListener = mDTCNotificationController;

        Mock::VerifyAndClearExpectations(&mMockDtcCodeProvider);
    }

protected:
    MockIDTCNotificationSender mMockDtcNotificationSender;
    MockIDtcCodeProvider mMockDtcCodeProvider;

    std::shared_ptr<DTCNotificationController> mDTCNotificationController;
    std::shared_ptr<IDTCGeneralEnableStatusListener> mIDTCGeneralEnableStatusListener;
    std::shared_ptr<IDTCRequestListener> mIDTCRequstListener;
};

TEST_F(DTCNotificationControllerTest, GeneralEnableStatusDisabledByDefault)
{
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);

    mDTCNotificationController->sendDTCNotification(SUPPORTED_CODE_1, EDTCStatus::OCCUR);
    mIDTCRequstListener->onDTCClearRequest();
}

TEST_F(DTCNotificationControllerTest, GeneralEnableStatusEnableDisable)
{
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, EDTCStatus::RESTORE)).Times(2);

    mIDTCGeneralEnableStatusListener->onDTCGeneralEnableStatusUpdate(true);

    Mock::VerifyAndClearExpectations(&mMockDtcNotificationSender);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, EDTCStatus::OCCUR)).Times(2);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, EDTCStatus::RESTORE)).Times(1);

    mDTCNotificationController->sendDTCNotification(SUPPORTED_CODE_1, EDTCStatus::OCCUR);
    mIDTCRequstListener->onDTCClearRequest();

    Mock::VerifyAndClearExpectations(&mMockDtcNotificationSender);
    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, _)).Times(0);

    mIDTCGeneralEnableStatusListener->onDTCGeneralEnableStatusUpdate(false);

    mDTCNotificationController->sendDTCNotification(SUPPORTED_CODE_1, EDTCStatus::OCCUR);
    mIDTCRequstListener->onDTCClearRequest();
}

TEST_F(DTCNotificationControllerTest, DTCClearRequestSupportedCodeScenario1)
{
    mIDTCGeneralEnableStatusListener->onDTCGeneralEnableStatusUpdate(true);

    EXPECT_CALL(mMockDtcNotificationSender, sendDTCNotification(_, EDTCStatus::RESTORE)).Times(2);

    mIDTCRequstListener->onDTCClearRequest();
}

TEST_F(DTCNotificationControllerTest, DTCClearRequestSupportedScenario2)
{
    mDTCNotificationController->sendDTCNotification(SUPPORTED_CODE_1, EDTCStatus::OCCUR);
    mIDTCGeneralEnableStatusListener->onDTCGeneralEnableStatusUpdate(true);

    EXPECT_CALL(mMockDtcNotificationSender,
                sendDTCNotification(SUPPORTED_CODE_1, EDTCStatus::OCCUR))
        .Times(1);
    EXPECT_CALL(mMockDtcNotificationSender,
                sendDTCNotification(SUPPORTED_CODE_2, EDTCStatus::RESTORE))
        .Times(1);

    mIDTCRequstListener->onDTCClearRequest();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
