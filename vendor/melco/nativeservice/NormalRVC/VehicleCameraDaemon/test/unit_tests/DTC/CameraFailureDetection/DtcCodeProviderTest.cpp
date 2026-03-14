/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <algorithm>
#include <iterator>
#include <vector>

#include "ConfigProvider/Config.h"
#include "DTC/CameraFailureDetection/DtcCodeProvider.h"
#include "DTC/CameraFailureDetection/FailureDetectionType.h"

#include "ConfigProvider/MockICameraTypeProvider.h"

using namespace testing;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class DtcCodeProviderTest : public ::testing::Test {
protected:
    MockICameraTypeProvider mCameraTypeProvider;

    void process(const CarlineType carline, const CamType camera, const DtcCodeMap& controlValues)
    {
        EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(camera));

        DtcCodeProvider dtcCodeProvider{carline, mCameraTypeProvider};
        auto dtcCodes = dtcCodeProvider.getDtcCodes();

        ASSERT_EQ(dtcCodeProvider.getDtcCodes().size(), controlValues.size());

        for (const auto& pair : controlValues) {
            ASSERT_EQ(pair.second, dtcCodeProvider.getDtcCode(pair.first));
        }
    }
};

// Pnet
TEST_F(DtcCodeProviderTest, DtcCodes_DS_ARVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xA8, 0x0B, 0x00}},
    };
    process(CarlineType::CL_DS, CamType::CT_ARVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_RU_ARVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xA8, 0x0B, 0x00}},
    };
    process(CarlineType::CL_RU, CamType::CT_ARVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_HDCC_ARVC)
{
    const DtcCodeMap controlValues{};
    process(CarlineType::CL_D2, CamType::CT_ARVC, controlValues);
    process(CarlineType::CL_DJ, CamType::CT_ARVC, controlValues);
    process(CarlineType::CL_DD, CamType::CT_ARVC, controlValues);
    process(CarlineType::CL_DF, CamType::CT_ARVC, controlValues);
    process(CarlineType::CL_DP, CamType::CT_ARVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_HDCC_DRVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xC2, 0x64, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_D2, CamType::CT_DRVC, controlValues);
    process(CarlineType::CL_DJ, CamType::CT_DRVC, controlValues);
    process(CarlineType::CL_DD, CamType::CT_DRVC, controlValues);
    process(CarlineType::CL_DF, CamType::CT_DRVC, controlValues);
    process(CarlineType::CL_DP, CamType::CT_DRVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_HDCC_TRSC_RVCM)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0xCA, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_D2, CamType::CT_TRSC_RVCM, controlValues);
    process(CarlineType::CL_DJ, CamType::CT_TRSC_RVCM, controlValues);
    process(CarlineType::CL_DD, CamType::CT_TRSC_RVCM, controlValues);
    process(CarlineType::CL_DF, CamType::CT_TRSC_RVCM, controlValues);
    process(CarlineType::CL_DP, CamType::CT_TRSC_RVCM, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_HDCC_SVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0x96, 0x00}},
    };
    process(CarlineType::CL_D2, CamType::CT_SVC, controlValues);
    process(CarlineType::CL_DJ, CamType::CT_SVC, controlValues);
    process(CarlineType::CL_DD, CamType::CT_SVC, controlValues);
    process(CarlineType::CL_DF, CamType::CT_SVC, controlValues);
    process(CarlineType::CL_DP, CamType::CT_SVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_HDCC_TRSC_CVPM)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0xCA, 0x00}},
    };
    process(CarlineType::CL_D2, CamType::CT_TRSC_CVPM, controlValues);
    process(CarlineType::CL_DJ, CamType::CT_TRSC_CVPM, controlValues);
    process(CarlineType::CL_DD, CamType::CT_TRSC_CVPM, controlValues);
    process(CarlineType::CL_DF, CamType::CT_TRSC_CVPM, controlValues);
    process(CarlineType::CL_DP, CamType::CT_TRSC_CVPM, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_DT_DRVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xC2, 0x64, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_DT, CamType::CT_DRVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_DT_TRSC_RVCM)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0xCA, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_DT, CamType::CT_TRSC_RVCM, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_DT_SVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0x96, 0x00}},
    };
    process(CarlineType::CL_DT, CamType::CT_SVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_DT_TRSC_CVPM)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0xCA, 0x00}},
    };
    process(CarlineType::CL_DT, CamType::CT_TRSC_CVPM, controlValues);
}

// AtlHi
TEST_F(DtcCodeProviderTest, DtcCodes_DT25_DRVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xC2, 0x64, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_DT25, CamType::CT_DRVC, controlValues);
    process(CarlineType::CL_DT25, CamType::CT_TRSC_RVCM, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_DT25_CVADAS)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0x96, 0x00}},
    };
    process(CarlineType::CL_DT25, CamType::CT_CVADAS, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_WL_DRVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0xC2, 0x64, 0x00}},
        {FailureDetectionType::InternalError, DtcCode{0xA2, 0x99, 0x00}},
        {FailureDetectionType::ExternalError, DtcCode{0xA1, 0x7A, 0x9A}},
        {FailureDetectionType::Timeout, DtcCode{0xA1, 0x7A, 0x87}},
    };
    process(CarlineType::CL_WL, CamType::CT_DRVC, controlValues);
}

TEST_F(DtcCodeProviderTest, DtcCodes_WL_SVC)
{
    const DtcCodeMap controlValues{
        {FailureDetectionType::VideoInputMissing, DtcCode{0x94, 0x96, 0x00}},
        {FailureDetectionType::Misconfiguration, DtcCode{0xA2, 0x3B, 0x00}},
    };
    process(CarlineType::CL_WL, CamType::CT_SVC, controlValues);
    process(CarlineType::CL_WL, CamType::CT_FFC, controlValues);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
