/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirwareRequestMsgListGenerator.h"

#include "Base/CRC/CRCTools.h"
#include "FirmwareMsg.h"

#include <algorithm>
#include <chrono>
#include <utility>

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t LVDS_TP_SINGLE_FRAME_SIZE{122};
const uint8_t LVDS_TP_FIRST_FRAME_SIZE{122};
const uint8_t LVDS_TP_CONSECUTIVE_FRAME_SIZE{123};
const uint8_t LVDS_TP_PCI0_SINGLE_FRAME{0};
const uint8_t LVDS_TP_PCI0_FIRST_FRAME{1};
const uint8_t LVDS_TP_PCI0_CONSECUTIVE_FRAME{2};

const std::chrono::microseconds LAST_FRAME_INTERVAL{50ms};
const std::chrono::microseconds CONSECUTIVE_FRAME_INTERVAL{10ms};

const uint8_t LAST_LOOP_INDEX{0xf};
const uint8_t OFFSET_FIMWARE_DATA{2};

std::vector<uint8_t> readFromVector(std::vector<uint8_t>& data, uint8_t numberOfReadItems)
{
    if (numberOfReadItems > data.size()) {
        numberOfReadItems = data.size();
    }

    std::vector<uint8_t> result;
    result.insert(std::end(result), std::begin(data), std::begin(data) + numberOfReadItems);
    data.erase(std::begin(data), std::begin(data) + numberOfReadItems);

    return result;
}

void addPackageMetadata(std::vector<uint8_t>& data, uint8_t messageSize)
{
    data.insert(std::begin(data), messageSize);
}

}  // namespace

FirwareRequestMsgListGenerator::FirwareRequestMsgListGenerator(ILvdsMsgSender& lvdsMsgSender)
    : mLvdsMsgSender{lvdsMsgSender}
{
}

std::list<std::unique_ptr<IFirmwareMsg>> FirwareRequestMsgListGenerator::generateMsgListAndClear()
{
    std::list<std::unique_ptr<IFirmwareMsg>> messages;

    uint16_t firmwareSize = mFirmwareUpdateData.size();

    if (firmwareSize > LVDS_TP_SINGLE_FRAME_SIZE) {
        std::vector<uint8_t> firstMultipleMessage =
            readFromVector(mFirmwareUpdateData, LVDS_TP_FIRST_FRAME_SIZE);
        uint8_t highPciByte = (LVDS_TP_PCI0_FIRST_FRAME << 4) | ((firmwareSize & 0x0f00) >> 8);
        uint8_t lowPciByte = firmwareSize & 0xff;
        firstMultipleMessage.insert(std::begin(firstMultipleMessage), lowPciByte);
        firstMultipleMessage.insert(std::begin(firstMultipleMessage), highPciByte);

        addPackageMetadata(firstMultipleMessage, firstMultipleMessage.size());

        messages.push_back(std::make_unique<FirmwareMsg>(
            mLvdsMsgSender, ELvdsMsgIds::FirmwareRequest, std::move(firstMultipleMessage),
            CONSECUTIVE_FRAME_INTERVAL));

        uint8_t currentCfFrameIndex = 1;

        std::chrono::microseconds msgInterval;
        firmwareSize = mFirmwareUpdateData.size();
        for (uint16_t consecutiveFrameNumber = 0; consecutiveFrameNumber < firmwareSize;
             consecutiveFrameNumber += LVDS_TP_CONSECUTIVE_FRAME_SIZE) {
            std::vector<uint8_t> consecutiveFrame =
                readFromVector(mFirmwareUpdateData, LVDS_TP_CONSECUTIVE_FRAME_SIZE);
            uint8_t pciByte = (LVDS_TP_PCI0_CONSECUTIVE_FRAME << 4) | (currentCfFrameIndex & 0xF);
            consecutiveFrame.insert(std::begin(consecutiveFrame), pciByte);
            addPackageMetadata(consecutiveFrame, consecutiveFrame.size());

            msgInterval =
                mFirmwareUpdateData.empty() ? LAST_FRAME_INTERVAL : CONSECUTIVE_FRAME_INTERVAL;

            messages.push_back(
                std::make_unique<FirmwareMsg>(mLvdsMsgSender, ELvdsMsgIds::FirmwareRequest,
                                              std::move(consecutiveFrame), msgInterval));

            currentCfFrameIndex != LAST_LOOP_INDEX ? currentCfFrameIndex++
                                                   : currentCfFrameIndex = 0;
        }
    }
    else {
        uint8_t highPciByte = (LVDS_TP_PCI0_SINGLE_FRAME << 4) | ((firmwareSize & 0x0f00) >> 8);
        uint8_t lowPciByte = firmwareSize & 0xff;
        mFirmwareUpdateData.insert(std::begin(mFirmwareUpdateData), lowPciByte);
        mFirmwareUpdateData.insert(std::begin(mFirmwareUpdateData), highPciByte);

        addPackageMetadata(mFirmwareUpdateData, mFirmwareUpdateData.size());

        messages.push_back(
            std::make_unique<FirmwareMsg>(mLvdsMsgSender, ELvdsMsgIds::FirmwareRequest,
                                          std::move(mFirmwareUpdateData), LAST_FRAME_INTERVAL));
    }

    return messages;
}

void FirwareRequestMsgListGenerator::addFirmwareChunk(std::vector<uint8_t>&& data)
{
    if (!data.empty()) {
        mFirmwareUpdateData.insert(std::end(mFirmwareUpdateData),
                                   std::begin(data) + OFFSET_FIMWARE_DATA, std::end(data));
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
