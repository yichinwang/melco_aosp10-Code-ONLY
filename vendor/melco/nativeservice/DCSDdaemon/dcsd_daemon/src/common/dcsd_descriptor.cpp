/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_descriptor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

DcsdDescriptor::DcsdDescriptor(DcsdType type,
                               const char* name,
                               uint32_t maxX,
                               uint32_t maxY,
                               DcsdProtocol proto)
    : dcsdType_{type}
    , name_{name}
    , maxX_{maxX}
    , maxY_{maxY}
    , protocol_{proto}
{
}

DcsdType DcsdDescriptor::getDcsdType() const noexcept { return dcsdType_; }

const char* DcsdDescriptor::getName() const noexcept { return name_; }

uint32_t DcsdDescriptor::getMaxX() const noexcept { return maxX_; }

uint32_t DcsdDescriptor::getMaxY() const noexcept { return maxY_; }

DcsdProtocol DcsdDescriptor::getProtocol() const noexcept { return protocol_; }

void DcsdDescriptor::setProtocol(DcsdProtocol proto) { protocol_ = proto; }

using DcsdDescriptorMap = std::pair<DcsdType, DcsdDescriptor>;
static const std::vector<DcsdDescriptorMap> descArray = {{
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
}};
std::vector<DcsdDescriptorMap> DcsdDescriptor::customDescArray = descArray;

const DcsdDescriptor* DcsdDescriptor::getDescriptor(DcsdType type)
{
    const DcsdDescriptor* result = nullptr;
    if (type < DCSD_TYPE_MAXVAL && type >= DCSD_TYPE_OFFSET) {
        result = &customDescArray[type - DCSD_TYPE_OFFSET].second;
    }
    return result;
}

void DcsdDescriptor::setDescriptorsArray(std::vector<DcsdDescriptorMap>& subsDescriptors)
{
    customDescArray.assign(subsDescriptors.begin(), subsDescriptors.end());
}

void DcsdDescriptor::resetsetDescriptorsArray()
{
    customDescArray.assign(descArray.begin(), descArray.end());
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
