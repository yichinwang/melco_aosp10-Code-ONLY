/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_version.h"
#include "dcsdproto_constants.h"
#include <gtest/gtest.h>
#include <iostream>
#include <memory>
#include <numeric>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

TEST(U_MRL18425_DcsdVersion, StatusError)
{
    std::vector<uint8_t> dataWithError{0x01, 0x00, 0x01, 0x01, 0x04, 0x05, 0x06, 0x07, 0x03, 0xBB};
    DcsdVersion{dataWithError.data()};
}

TEST(U_MRL18425_DcsdVersion, NullRawData)
{
    EXPECT_THROW(DcsdVersion{nullptr}, std::invalid_argument);
}

TEST(U_MRL18425_DcsdVersion, RawDataParse)
{
    uint8_t rawData[] = {STATUS_NO_ERROR, 0x00, 0x01, 0x02, 0x03, 0x05, 0x06, 0x07, 0xAD, 0x47};
    DcsdVersion desc(rawData);

    EXPECT_EQ(0x00, desc.getVersionMajor());
    EXPECT_EQ(0x01, desc.getVersionMinor());
    EXPECT_EQ(0x02, desc.getVersionPatch());
    EXPECT_EQ(0x03, desc.getDcsdType());
    EXPECT_EQ(0x05, desc.getTouchPoints());
}

TEST(U_MRL18425_DcsdVersion, MsgLength)
{
    EXPECT_EQ(DcsdVersion::getMessageLength(), MSG_LEN_VERSION_DATA);
}

TEST(U_MRL18425_DcsdVersion, isPortraitTypeTest)
{
    constexpr int numberOfDcsdTypes{14};
    std::vector<uint8_t> dcsdTypes;
    dcsdTypes.resize(numberOfDcsdTypes);
    std::iota(dcsdTypes.begin(), dcsdTypes.end(), 1);
    for (auto dcsdType : dcsdTypes) {
        std::vector<uint8_t> config{0, 0, 0, 0, dcsdType, 0};
        DcsdVersion dcsdVersion{config.data()};

        switch (dcsdType) {
        case DCSD_8_4P_MT:
        case DCSD_12_0P_MT:
        case DCSD_10_1P_MT:
        case DCSD_12P_MT:
        case DCSD_10_0P_MT: {
            EXPECT_TRUE(dcsdVersion.isPortraitType());
        } break;
        default:
            EXPECT_FALSE(dcsdVersion.isPortraitType());
        }
    }
}