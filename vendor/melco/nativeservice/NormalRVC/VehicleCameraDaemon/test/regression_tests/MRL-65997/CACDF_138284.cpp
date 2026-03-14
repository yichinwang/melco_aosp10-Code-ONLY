/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_138284_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_138284_H_

#include "AndroidInit/AndroidInitMockHolder.h"
#include "ISM/BootdClientCreatorMockHolder.h"
#include "PowerManagement/MockNativeClient.h"
#include "QCarCam/QCarCamMockHolder.h"
#include "VehicleConfig/VehicleConfigReaderMockHolder.h"
#include "test/functional_tests/SAD_v2/General/NCDCreator.h"
#include "test/functional_tests/SAD_v2/General/SequenceBase.h"

using namespace ::testing;

namespace {
const uint8_t PROXI_VALUE_PRESENT{1};
const uint8_t PROXI_VALUE_ABSENT{0};
const time_t PROPERTY_GET_EXECUTION_DELAY_SEC{1};
const std::string ActivationPropertyName{"vendor.vcd.activation"};

ACTION_P(DelayInExecution, delayInSeconds) { sleep(delayInSeconds); }
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_138284
    : public Test
    , public SequenceBase
    , public VehicleConfigReaderMockHolder
    , public BootdClientCreatorMockHolder
    , public AndroidInitMockHolder
    , public QCarCamMockHolder {
public:
    void setUpSequence() override
    {
        // NCD initialization expectations
        EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_));
        EXPECT_CALL(getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(getVehicleConfigMock(), getByte("CAN_ARCHI", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                                  Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_VEHICLE_LINE", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ)),
                                  Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_REAR_CAMERA_PRESENT", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_ABSENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_CHMSL_CAMERA", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getBootdClientCreatorMock(), createCameraDaemonClient(_));
        auto mockNativeClient = getMockINativeClient();
        EXPECT_CALL(*mockNativeClient, subscribe(_));
        EXPECT_CALL(*mockNativeClient, unsubscribe());

        // emulating delay in process of property_get() system call
        EXPECT_CALL(getAndroidInitMock(), property_get(StrEq(ActivationPropertyName.c_str()), _, _))
            .WillOnce(DoAll(DelayInExecution(PROPERTY_GET_EXECUTION_DELAY_SEC), Return(0)));

        mNCDCreator.createNCD();
    }

    void TearDown() { EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize()); }

protected:
    NCDCreator mNCDCreator;
};

TEST_F(CACDF_138284, check_if_daemon_execution_was_blocked_by_property_get_delay)
{
    time_t executionStart{0};
    time_t executionEnd{0};
    double executionTime{0};

    time(&executionStart);
    setUpSequence();
    time(&executionEnd);
    executionTime = double(executionEnd - executionStart);

    ASSERT_TRUE(executionTime < double(PROPERTY_GET_EXECUTION_DELAY_SEC));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_138284_H_