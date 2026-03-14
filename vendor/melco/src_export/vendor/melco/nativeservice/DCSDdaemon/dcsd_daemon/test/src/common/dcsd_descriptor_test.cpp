/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_descriptor.h"
#include "dcsdproto_constants.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class U_MRL18427_DcsdDescriptor : public ::testing::Test {
public:
    U_MRL18427_DcsdDescriptor() {}
    ~U_MRL18427_DcsdDescriptor() override = default;

protected:
    void SetUp() override;
};

void U_MRL18427_DcsdDescriptor::SetUp() {}

static const std::map<DcsdType, DcsdDescriptor> descReferenceMap = {
    {DCSD84_NOMT, {DCSD84_NOMT, "DCSD84_noMTouch", 1023, 767}},
    {DCSD_8_4P_MT, {DCSD_8_4P_MT, "DCSD84_wMTouch", 1023, 767}},
    {DCSD_8_4L_MT, {DCSD_8_4L_MT, "DCSD8.4_Landscape5MT", 1023, 767}},
    {DCSD_10_1L_MT, {DCSD_10_1L_MT, "DCSD10.1_Landscape5MT", 1919, 1199}},
    {DCSD_10_1L_MT_CC, {DCSD_10_1L_MT_CC, "DCSD10.1_Landscape5MT_wCtrls", 1919, 1199}},
    {DCSD_12_0P_MT, {DCSD_12_0P_MT, "DCSD120_wMTouch", 1279, 799}},
    {DCSD_12_0L_MT_CC, {DCSD_12_0L_MT_CC, "DCSD12_Landscape5MT_wCtrls", 1919, 1199}},
    {DCSD_7_0L_MT_CL, {DCSD_7_0L_MT_CL, "DCSD7Landscape5MT_wCtrls_NoCAN", 1279, 767}},
    {DCSD_7_0L_MT, {DCSD_7_0L_MT, "DCSD7Landscape5MT", 1279, 767}},
    {DCSD_10_25L_MT, {DCSD_10_25L_MT, "DCSD10.25Landscape5MT", 1919, 719}},
    {DCSD_12_3L_MT, {DCSD_12_3L_MT, "DCSD12.3Landscape5MT", 1919, 719}},
    {DCSD_10_1P_MT, {DCSD_10_1P_MT, "DCSD10.1_Portrait5MT", 1199, 1919}},
    {DCSD_12P_MT, {DCSD_12P_MT, "DCSD12_Portrait5MT", 1199, 1919}},
    {DCSD_10_0P_MT, {DCSD_10_0P_MT, "DCSD10.0_PortraitMT", 1919, 1199}},
};

TEST_F(U_MRL18427_DcsdDescriptor, ValidDataType)
{
    for (uint8_t type = DCSD84_NOMT; type < DCSD_TYPE_MAXVAL; type++) {
        auto search = descReferenceMap.find(DcsdType(type));
        if (search != descReferenceMap.end()) {
            const DcsdDescriptor* actual = DcsdDescriptor::getDescriptor(DcsdType(type));
            const DcsdDescriptor* ref = &search->second;
            EXPECT_EQ(strcmp(actual->getName(), ref->getName()), 0);
            EXPECT_EQ(actual->getDcsdType(), ref->getDcsdType());
            EXPECT_EQ(actual->getProtocol(), ref->getProtocol());
            EXPECT_EQ(actual->getMaxX(), ref->getMaxX());
            EXPECT_EQ(actual->getMaxY(), ref->getMaxY());
        }
        else {
            FAIL();
        }
    }
}

TEST_F(U_MRL18427_DcsdDescriptor, InvalidDataType)
{
    const DcsdDescriptor* desc = DcsdDescriptor::getDescriptor(DcsdType(0));
    EXPECT_EQ(desc, nullptr);
    desc = DcsdDescriptor::getDescriptor(DcsdType(DCSD_TYPE_MAXVAL));
    EXPECT_EQ(desc, nullptr);
}

TEST_F(U_MRL18427_DcsdDescriptor, CustomDescriptor)
{
    DcsdDescriptor customDesc(DCSD84_NOMT, "DCSDCustom", 100, 200);
    EXPECT_EQ(customDesc.getDcsdType(), DCSD84_NOMT);
    EXPECT_EQ(strcmp(customDesc.getName(), "DCSDCustom"), 0);
    EXPECT_EQ(customDesc.getMaxX(), 100);
    EXPECT_EQ(customDesc.getMaxY(), 200);
    EXPECT_EQ(customDesc.getProtocol(), DCSD_PROTOCOL_V2P8);

    customDesc.setProtocol(DCSD_PROTOCOL_UNDEFINED);
    EXPECT_EQ(customDesc.getProtocol(), DCSD_PROTOCOL_UNDEFINED);
}
