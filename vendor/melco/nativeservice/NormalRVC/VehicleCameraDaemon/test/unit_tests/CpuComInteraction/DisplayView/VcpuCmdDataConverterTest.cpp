/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/DisplayView/Data/VcpuCmdDataConverter.h"
#include "CpuComInteraction/DisplayView/Data/CameraViewData/CameraDisplayViewData.h"
#include "CpuComInteraction/DisplayView/Data/TrailerViewData/TrailerDisplayViewData.h"

#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Camera display view data position
const uint32_t CAMERA_DISPLAY_VIEW_INDEX = 0;
const uint32_t IMAGE_DEFEAT_INDEX = 1;
const uint32_t IMAGE_MORE_CAMS_STS_INDEX = 2;
const uint32_t AUX_CAMS_STS_INDEX = 3;

// Trailer display view data position
const uint32_t TRAILER_INFO_INDEX = 0;
const uint32_t TRAILER_DISPLAY_VIEW_INDEX = 1;
const uint32_t TRAILER_IMAGE_DEFEAT_INDEX = 2;
const uint32_t TRAILER_MORE_CAMS_STS_INDEX = 3;

TEST(DisplayViewDataConvertor, convert_camera_display_view_data)
{
    std::vector<uint8_t> payload{static_cast<uint8_t>(EDisplayView::VIEW_2),
                                 static_cast<uint8_t>(EImageDefeat::PRESSED),
                                 static_cast<uint8_t>(EImageMoreCamsSts::NOT_PRESSED),
                                 static_cast<uint8_t>(EAuxCamSts::NOT_PRESSED)};

    CameraDisplayViewData data{};

    ASSERT_EQ(payload.size(), sizeof(CameraDisplayViewData));

    ASSERT_TRUE(VcpuCmdDataConverter<CameraDisplayViewData>::convert(payload, data));

    EXPECT_EQ(data.CameraDisplayView,
              static_cast<EDisplayView>(payload[CAMERA_DISPLAY_VIEW_INDEX]));
    EXPECT_EQ(data.CameraImageDefeatSts, static_cast<EImageDefeat>(payload[IMAGE_DEFEAT_INDEX]));
    EXPECT_EQ(data.CameraImageMoreCamsSts,
              static_cast<EImageMoreCamsSts>(payload[IMAGE_MORE_CAMS_STS_INDEX]));
    EXPECT_EQ(data.CameraAuxCamSts, static_cast<EAuxCamSts>(payload[AUX_CAMS_STS_INDEX]));
}

TEST(DisplayViewDataConvertor, convert_trailer_display_view_data)
{
    std::vector<uint8_t> payload{static_cast<uint8_t>(ETrailerInfo::PROGRAMMED),
                                 static_cast<uint8_t>(ETrailerDisplayView::VIEW_2),
                                 static_cast<uint8_t>(ETrailerImageDefeat::PRESSED),
                                 static_cast<uint8_t>(ETrailerMoreCamsSts::NOT_PRESSED)};

    TrailerDisplayViewData data{};

    ASSERT_EQ(payload.size(), sizeof(TrailerDisplayViewData));

    ASSERT_TRUE(VcpuCmdDataConverter<TrailerDisplayViewData>::convert(payload, data));

    EXPECT_EQ(data.TrailerInfo, static_cast<ETrailerInfo>(payload[TRAILER_INFO_INDEX]));
    EXPECT_EQ(data.TrailerDisplayView,
              static_cast<ETrailerDisplayView>(payload[TRAILER_DISPLAY_VIEW_INDEX]));
    EXPECT_EQ(data.TrailerImageDefeatSts,
              static_cast<ETrailerImageDefeat>(payload[TRAILER_IMAGE_DEFEAT_INDEX]));
    EXPECT_EQ(data.TrailerImageMoreCamsSts,
              static_cast<ETrailerMoreCamsSts>(payload[TRAILER_MORE_CAMS_STS_INDEX]));
}

TEST(DisplayViewDataConvertor, convert_camera_display_view_wrong_payload)
{
    std::vector<uint8_t> payload{static_cast<uint8_t>(EDisplayView::VIEW_2),
                                 static_cast<uint8_t>(EImageDefeat::PRESSED),
                                 static_cast<uint8_t>(EImageMoreCamsSts::NOT_PRESSED),
                                 static_cast<uint8_t>(EAuxCamSts::NOT_PRESSED),
                                 static_cast<uint8_t>(EImageMoreCamsSts::NOT_PRESSED)};

    CameraDisplayViewData data{};

    EXPECT_FALSE(VcpuCmdDataConverter<CameraDisplayViewData>::convert(payload, data));

    // Check for default value
    EXPECT_EQ(data.CameraDisplayView, EDisplayView::OFF);
    EXPECT_EQ(data.CameraImageDefeatSts, EImageDefeat::NOT_PRESSED);
    EXPECT_EQ(data.CameraImageMoreCamsSts, EImageMoreCamsSts::NOT_PRESSED);
    EXPECT_EQ(data.CameraAuxCamSts, EAuxCamSts::NOT_PRESSED);
}

TEST(DisplayViewDataConvertor, convert_trailer_display_view_wrong_payload)
{
    std::vector<uint8_t> payload{static_cast<uint8_t>(ETrailerInfo::PROGRAMMED),
                                 static_cast<uint8_t>(ETrailerDisplayView::VIEW_2),
                                 static_cast<uint8_t>(ETrailerImageDefeat::PRESSED),
                                 static_cast<uint8_t>(ETrailerMoreCamsSts::NOT_PRESSED),
                                 static_cast<uint8_t>(ETrailerMoreCamsSts::NOT_PRESSED)};

    TrailerDisplayViewData data{};

    EXPECT_FALSE(VcpuCmdDataConverter<TrailerDisplayViewData>::convert(payload, data));

    // Check for default value
    EXPECT_EQ(data.TrailerInfo, ETrailerInfo::NOT_PROGRAMMED);
    EXPECT_EQ(data.TrailerDisplayView, ETrailerDisplayView::OFF);
    EXPECT_EQ(data.TrailerImageDefeatSts, ETrailerImageDefeat::NOT_PRESSED);
    EXPECT_EQ(data.TrailerImageMoreCamsSts, ETrailerMoreCamsSts::NOT_PRESSED);
}

TEST(DisplayViewDataConvertor, convert_camera_display_view_empty_payload)
{
    std::vector<uint8_t> payload{};

    CameraDisplayViewData data{};

    ASSERT_FALSE(VcpuCmdDataConverter<CameraDisplayViewData>::convert(payload, data));

    // Check for default value
    EXPECT_EQ(data.CameraDisplayView, EDisplayView::OFF);
    EXPECT_EQ(data.CameraImageDefeatSts, EImageDefeat::NOT_PRESSED);
    EXPECT_EQ(data.CameraImageMoreCamsSts, EImageMoreCamsSts::NOT_PRESSED);
}

TEST(DisplayViewDataConvertor, convert_trailer_display_view_empty_payload)
{
    std::vector<uint8_t> payload{};

    TrailerDisplayViewData data{};

    EXPECT_FALSE(VcpuCmdDataConverter<TrailerDisplayViewData>::convert(payload, data));

    // Check for default value
    EXPECT_EQ(data.TrailerInfo, ETrailerInfo::NOT_PROGRAMMED);
    EXPECT_EQ(data.TrailerDisplayView, ETrailerDisplayView::OFF);
    EXPECT_EQ(data.TrailerImageDefeatSts, ETrailerImageDefeat::NOT_PRESSED);
    EXPECT_EQ(data.TrailerImageMoreCamsSts, ETrailerMoreCamsSts::NOT_PRESSED);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
