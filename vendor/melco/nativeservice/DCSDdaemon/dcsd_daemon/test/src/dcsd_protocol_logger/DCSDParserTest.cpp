/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdParser.h"
#include "LogdogCyclic.h"
#include "dcsd_datatypes.h"
#include "logdog_adapter_impl.h"
#include "logdog_data_adapter_impl.h"
#include <gtest/gtest.h>
#include <memory>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using namespace mitsubishielectric::ahu::logdoglib;

class U_MRL15641_DcsdParserTest : public ::testing::Test {
protected:
    DcsdParser parser;
    LogdogDataAdapterImpl logData;
    U_MRL15641_DcsdParserTest()
        : logData(0x2A, std::make_shared<LogdogAdapterImpl>(1))
    {
    }
    virtual ~U_MRL15641_DcsdParserTest() = default;
    static void SetUpTestCase() {}
    static void TearDownTestCase() {}
};

TEST_F(U_MRL15641_DcsdParserTest, DcsdTouchWithoutTouches)
{
    DcsdTouch touch(0);
    touch.writeTologData(logData);
    EXPECT_EQ(true, touch.getTouch().empty());
    EXPECT_EQ(0, touch.getId());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdParserTouchLite)
{
    const int COORD_OFFSET = 0x3;
    DcsdEvent event = {0xDEADBEAF, 0x01, {0x55, 0x07, 0x26, 0x81, 0x3A, 0xEA}, 0xE54C};
    auto touchLite = std::static_pointer_cast<DcsdTouchLite>(parser.parse(event));

    touchLite->writeTologData(logData);
    DcsdDataTypeCoordinates coord;
    coord.set(&event.data[COORD_OFFSET], 0);

    EXPECT_EQ(event.id, touchLite->getId());
    EXPECT_EQ(event.timestamp, touchLite->getTimestamp());
    EXPECT_EQ(event.crc, touchLite->getCrc());

    ASSERT_EQ(1, touchLite->getTouch().size());

    DcsdDataTypeCoordinates touchCoord = *(touchLite->getTouch().at(0)->getCoordinates());
    EXPECT_EQ(coord.getTouchPresent(), touchCoord.getTouchPresent());
    EXPECT_EQ(coord.getX(), touchCoord.getX());
    EXPECT_EQ(coord.getY(), touchCoord.getY());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdTwoMultiTouch)
{
    DcsdEvent event = {0xDEADBEAF,
                       0x02,
                       {0x55, 0x07, 0x26, 0x81, 0x3A, 0xEA, 0x00, 0xAA, 0x00, 0xBB, 0x81, 0x3A,
                        0xEA, 0x00, 0xAA, 0x00, 0xBB},
                       0xE54C};
    auto twoMultiTouch = std::static_pointer_cast<DcsdTwoMultiTouch>(parser.parse(event));
    twoMultiTouch->writeTologData(logData);

    EXPECT_EQ(event.id, twoMultiTouch->getId());
    EXPECT_EQ(event.timestamp, twoMultiTouch->getTimestamp());
    EXPECT_EQ(event.crc, twoMultiTouch->getCrc());
    ASSERT_EQ(2, twoMultiTouch->getTouch().size());

    DcsdDataTypeCoordinates firstTouchCoord = *(twoMultiTouch->getTouch().at(0)->getCoordinates());
    DcsdDataTypeVelocity firstTouchVelocity = *(twoMultiTouch->getTouch().at(0)->getVelocity());
    DcsdDataTypeCoordinates secondTouchCoord = *(twoMultiTouch->getTouch().at(1)->getCoordinates());
    DcsdDataTypeVelocity secondTouchVelocity = *(twoMultiTouch->getTouch().at(1)->getVelocity());

    EXPECT_EQ(1, firstTouchCoord.getTouchPresent());
    EXPECT_EQ(570, firstTouchCoord.getX());
    EXPECT_EQ(234, firstTouchCoord.getY());
    EXPECT_EQ(170, firstTouchVelocity.getX());
    EXPECT_EQ(187, firstTouchVelocity.getY());
    EXPECT_EQ(1, secondTouchCoord.getTouchPresent());
    EXPECT_EQ(570, secondTouchCoord.getX());
    EXPECT_EQ(234, secondTouchCoord.getY());
    EXPECT_EQ(170, secondTouchVelocity.getX());
    EXPECT_EQ(187, secondTouchVelocity.getY());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdFiveMultiTouch)
{
    DcsdEvent event = {0xDEADBEAF,
                       0x03,
                       {0x55, 0x07, 0x26, 0x81, 0x3A, 0xEA, 0x00, 0xAA, 0x00, 0xBB,
                        0x81, 0x3A, 0xEA, 0x00, 0xAA, 0x00, 0xBB, 0x81, 0x3A, 0xEA,
                        0x00, 0xAA, 0x00, 0xBB, 0x81, 0x3A, 0xEA, 0x00, 0xAA, 0x00,
                        0xBB, 0x81, 0x3A, 0xEA, 0x00, 0xAA, 0x00, 0xBB},
                       0xE54C};
    auto fiveMultiTouch = std::static_pointer_cast<DcsdFiveMultiTouch>(parser.parse(event));

    fiveMultiTouch->writeTologData(logData);
    EXPECT_EQ(event.id, fiveMultiTouch->getId());
    EXPECT_EQ(event.timestamp, fiveMultiTouch->getTimestamp());
    EXPECT_EQ(event.crc, fiveMultiTouch->getCrc());
    ASSERT_EQ(5, fiveMultiTouch->getTouch().size());

    DcsdDataTypeCoordinates firstTouchCoord = *(fiveMultiTouch->getTouch().at(0)->getCoordinates());
    DcsdDataTypeVelocity firstTouchVelocity = *(fiveMultiTouch->getTouch().at(0)->getVelocity());
    DcsdDataTypeCoordinates fifthTouchCoord = *(fiveMultiTouch->getTouch().at(4)->getCoordinates());
    DcsdDataTypeVelocity fifthTouchVelocity = *(fiveMultiTouch->getTouch().at(4)->getVelocity());

    EXPECT_EQ(1, firstTouchCoord.getTouchPresent());
    EXPECT_EQ(570, firstTouchCoord.getX());
    EXPECT_EQ(234, firstTouchCoord.getY());
    EXPECT_EQ(170, firstTouchVelocity.getX());
    EXPECT_EQ(187, firstTouchVelocity.getY());
    EXPECT_EQ(1, fifthTouchCoord.getTouchPresent());
    EXPECT_EQ(570, fifthTouchCoord.getX());
    EXPECT_EQ(234, fifthTouchCoord.getY());
    EXPECT_EQ(170, fifthTouchVelocity.getX());
    EXPECT_EQ(187, fifthTouchVelocity.getY());
}

TEST_F(U_MRL15641_DcsdParserTest, VersionData)
{
    DcsdEvent event = {0xDEADBEAF, 0x05, {0x00, 0x19, 0x26, 0x00, 0x03, 0x05, 0x00, 0x00}, 0xE54C};
    auto versionData = std::static_pointer_cast<VersionData>(parser.parse(event));
    versionData->writeTologData(logData);

    EXPECT_EQ(event.id, versionData->getId());
    EXPECT_EQ(event.timestamp, versionData->getTimestamp());
    EXPECT_EQ(0x00, versionData->getErrorStatus());
    EXPECT_EQ(0x19, versionData->getVersionMajor());
    EXPECT_EQ(0x26, versionData->getVersionMinor());
    EXPECT_EQ(0x00, versionData->getVersionPatch());
    EXPECT_EQ(0x03, versionData->getDcsdType());
    EXPECT_EQ(0x05, versionData->getActualTouchData());
    EXPECT_EQ(event.crc, versionData->getCrc());
}

TEST_F(U_MRL15641_DcsdParserTest, VersionDataNullEvent)
{
    DcsdEvent event;
    bool exceptionFlag = false;
    try {
        VersionData versionData(event);
    }
    catch (std::invalid_argument&) {
        exceptionFlag = true;
    }
    ASSERT_EQ(true, exceptionFlag);
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdTwoMultiTouchElevenBits)
{
    DcsdEvent event = {0xDEADBEAF,
                       0x06,
                       {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE,
                        0xF5, 0x00, 0xAA, 0x00, 0xBB},
                       0xE54C};
    auto twoMultiElevenBits =
        std::static_pointer_cast<DcsdTwoMultiTouchElevenBits>(parser.parse(event));

    twoMultiElevenBits->writeTologData(logData);
    ASSERT_EQ(2, twoMultiElevenBits->getTouch().size());

    DcsdDataTypeCoordinates firstTouchCoord =
        *(twoMultiElevenBits->getTouch().at(0)->getCoordinates());
    DcsdDataTypeVelocity firstTouchVelocity =
        *(twoMultiElevenBits->getTouch().at(0)->getVelocity());

    EXPECT_EQ(event.id, twoMultiElevenBits->getId());
    EXPECT_EQ(event.timestamp, twoMultiElevenBits->getTimestamp());
    EXPECT_EQ(event.crc, twoMultiElevenBits->getCrc());

    EXPECT_EQ(false, firstTouchCoord.getTouchPresent());
    EXPECT_EQ(1470, firstTouchCoord.getX());
    EXPECT_EQ(1525, firstTouchCoord.getY());
    EXPECT_EQ(170, firstTouchVelocity.getX());
    EXPECT_EQ(187, firstTouchVelocity.getY());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdFiveMultiTouchElevenBitsV2P8)
{
    DcsdDescriptor descriptor;
    descriptor.setProtocol(DCSD_PROTOCOL_V2P8);
    DcsdParser parser(descriptor);
    DcsdEvent event = {0xDEADBEAF,
                       0x07,
                       {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB,
                        0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5,
                        0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00,
                        0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB},
                       0xE54C};
    auto fiveMultiElevenBits =
        std::static_pointer_cast<DcsdFiveMultiTouchElevenBits>(parser.parse(event));

    fiveMultiElevenBits->writeTologData(logData);

    EXPECT_EQ(event.id, fiveMultiElevenBits->getId());
    EXPECT_EQ(event.timestamp, fiveMultiElevenBits->getTimestamp());
    EXPECT_EQ(event.crc, fiveMultiElevenBits->getCrc());
    ASSERT_EQ(5, fiveMultiElevenBits->getTouch().size());

    DcsdDataTypeCoordinates firstTouchCoord =
        *(fiveMultiElevenBits->getTouch().at(0)->getCoordinates());
    DcsdDataTypeVelocity firstTouchVelocity =
        *(fiveMultiElevenBits->getTouch().at(0)->getVelocity());
    DcsdDataTypeCoordinates fifthTouchCoord =
        *(fiveMultiElevenBits->getTouch().at(4)->getCoordinates());
    DcsdDataTypeVelocity fifthTouchVelocity =
        *(fiveMultiElevenBits->getTouch().at(4)->getVelocity());

    EXPECT_EQ(false, firstTouchCoord.getTouchPresent());
    EXPECT_EQ(1470, firstTouchCoord.getX());
    EXPECT_EQ(1525, firstTouchCoord.getY());
    EXPECT_EQ(170, firstTouchVelocity.getX());
    EXPECT_EQ(187, firstTouchVelocity.getY());
    EXPECT_EQ(false, fifthTouchCoord.getTouchPresent());
    EXPECT_EQ(1470, fifthTouchCoord.getX());
    EXPECT_EQ(1525, fifthTouchCoord.getY());
    EXPECT_EQ(170, fifthTouchVelocity.getX());
    EXPECT_EQ(187, fifthTouchVelocity.getY());

    descriptor.setProtocol(DCSD_PROTOCOL_UNDEFINED);
    fiveMultiElevenBits =
        std::static_pointer_cast<DcsdFiveMultiTouchElevenBits>(parser.parse(event));
    EXPECT_EQ(nullptr, fiveMultiElevenBits);
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdFiveMultiTouchElevenBitsV2P9)
{
    DcsdDescriptor descriptor;
    descriptor.setProtocol(DCSD_PROTOCOL_V2P9);
    DcsdParser parser(descriptor);
    DcsdEvent event = {0xDEADBEAF,
                       0x07,
                       {0x1C, 0x00, 0x26, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE,
                        0xF5, 0x00, 0xAA, 0x00, 0xBB, 0xB4, 0xBE, 0xF5, 0x00, 0xAA, 0x00},
                       0xE54C};
    auto fiveMultiElevenBits =
        std::static_pointer_cast<DcsdFiveMultiTouchElevenBits>(parser.parse(event));
    fiveMultiElevenBits->writeTologData(logData);

    EXPECT_EQ(event.id, fiveMultiElevenBits->getId());
    EXPECT_EQ(event.timestamp, fiveMultiElevenBits->getTimestamp());
    EXPECT_EQ(event.crc, fiveMultiElevenBits->getCrc());
    ASSERT_EQ(5, fiveMultiElevenBits->getTouch().size());
    for (int i = 0; i < 5; i++) {
        EXPECT_EQ(nullptr, fiveMultiElevenBits->getTouch().at(i)->getVelocity());
    }
    DcsdDataTypeCoordinates firstTouchCoord =
        *(fiveMultiElevenBits->getTouch().at(0)->getCoordinates());
    DcsdDataTypeCoordinates fifthTouchCoord =
        *(fiveMultiElevenBits->getTouch().at(4)->getCoordinates());
    EXPECT_EQ(true, firstTouchCoord.getTouchPresent());
    EXPECT_EQ(0x6B4, firstTouchCoord.getX());
    EXPECT_EQ(0xF5, firstTouchCoord.getY());
    EXPECT_EQ(false, fifthTouchCoord.getTouchPresent());
    EXPECT_EQ(0xF5, fifthTouchCoord.getX());
    EXPECT_EQ(0xAA, fifthTouchCoord.getY());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdINTType)
{
    DcsdEvent tch = {0xDEADBEAF, 0x10, {0x01}, 0xE54C};
    DcsdEvent btn = {0xDEADBEAF, 0x10, {0x02}, 0xE54C};
    DcsdEvent knb = {0xDEADBEAF, 0x10, {0x03}, 0xE54C};
    auto p = std::static_pointer_cast<DcsdINTType>(parser.parse(tch));
    p->writeTologData(logData);
    EXPECT_EQ(tch.id, p->getId());
    EXPECT_EQ(tch.timestamp, p->getTimestamp());
    EXPECT_EQ(tch.crc, p->getCrc());
    EXPECT_EQ(0x01, p->getINTType());
    p = std::static_pointer_cast<DcsdINTType>(parser.parse(btn));
    EXPECT_EQ(0x02, p->getINTType());
    p = std::static_pointer_cast<DcsdINTType>(parser.parse(knb));
    EXPECT_EQ(0x03, p->getINTType());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdINTTypeNullEvent)
{
    DcsdEvent event;
    bool exceptionFlag = false;
    try {
        DcsdINTType intTypeData(event);
    }
    catch (std::invalid_argument&) {
        exceptionFlag = true;
    }
    ASSERT_EQ(true, exceptionFlag);
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdButtonControl)
{
    DcsdEvent ev = {0xDEADBEAF, 0x20, {0x01, 0x00, 0x00, 0x00}, 0xE54C};
    DcsdEvent ev2 = {0xDEADBEAF, 0x20, {0x03, 0x00, 0x00, 0x00}, 0xE54C};
    DcsdEvent ev3 = {0xDEADBEAF, 0x20, {0x07, 0x00, 0x00, 0x00}, 0xE54C};

    auto p = std::static_pointer_cast<DcsdButtonControl>(parser.parse(ev));
    p->writeTologData(logData);
    EXPECT_TRUE(p->getBrowiseEnterButtonDown());
    EXPECT_FALSE(p->getScreenOffButtonDown());
    EXPECT_FALSE(p->getMuteButtonDown());

    p = std::static_pointer_cast<DcsdButtonControl>(parser.parse(ev2));
    EXPECT_TRUE(p->getBrowiseEnterButtonDown());
    EXPECT_TRUE(p->getScreenOffButtonDown());
    EXPECT_FALSE(p->getMuteButtonDown());

    p = std::static_pointer_cast<DcsdButtonControl>(parser.parse(ev3));
    EXPECT_TRUE(p->getBrowiseEnterButtonDown());
    EXPECT_TRUE(p->getScreenOffButtonDown());
    EXPECT_TRUE(p->getMuteButtonDown());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdButtonControlNullEvent)
{
    DcsdEvent event;
    bool exceptionFlag = false;
    try {
        DcsdButtonControl buttonControl(event);
    }
    catch (std::invalid_argument&) {
        exceptionFlag = true;
    }
    ASSERT_EQ(true, exceptionFlag);
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdKnobControl)
{
    DcsdEvent ev = {0xDEADBEAF, 0x21, {0x4C, 0xBC, 0x00, 0x00}, 0xE54C};

    auto p = std::static_pointer_cast<DcsdKnobControl>(parser.parse(ev));
    p->writeTologData(logData);
    EXPECT_EQ(0x01, p->getVolumeKnobDirection());
    EXPECT_EQ(0x0C, p->getVolumeValue());
    EXPECT_EQ(0x02, p->getTuneDirection());
    EXPECT_EQ(0x3C, p->getTuneValue());
}

TEST_F(U_MRL15641_DcsdParserTest, DcsdKnobControlNullEvent)
{
    DcsdEvent event;
    bool exceptionFlag = false;
    try {
        DcsdKnobControl knobControl(event);
    }
    catch (std::invalid_argument&) {
        exceptionFlag = true;
    }
    ASSERT_EQ(true, exceptionFlag);
}

TEST_F(U_MRL15641_DcsdParserTest, UnknownId)
{
    DcsdEvent ev = {0xDEADBEAF, 0x55, {0x4C}, 0xE54C};
    auto p = std::static_pointer_cast<DcsdKnobControl>(parser.parse(ev));
    EXPECT_EQ(nullptr, p);
}