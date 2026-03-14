/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_event_listener.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

TEST(U_MRL12189_DcsdEventTest, EmptyConstructor)
{
    DcsdEvent event;

    ASSERT_EQ(0, event.id);
    ASSERT_EQ(0, event.timestamp);
    ASSERT_EQ(0, event.crc);
    ASSERT_EQ(0, event.data.size());
}

TEST(U_MRL12189_DcsdEventTest, SeparatedCrc)
{
    DcsdEvent event(0x123, 0x01, {0x00, 0x01, 0x02}, 0x0001);

    ASSERT_EQ(0x01, event.id);
    ASSERT_EQ(0x123, event.timestamp);
    ASSERT_EQ(0x0001, event.crc);
    ASSERT_EQ(std::vector<uint8_t>({0x00, 0x01, 0x02}), event.data);
}

TEST(U_MRL12189_DcsdEventTest, PayloadWithCrc)
{
    const std::vector<uint8_t> testVector{0x00, 0x01, 0x02, 0x00, 0x01};
    DcsdEvent event(0x123, 0x01, testVector);

    ASSERT_EQ(0x01, event.id);
    ASSERT_EQ(0x123, event.timestamp);
    ASSERT_EQ(0x0001, event.crc);
    ASSERT_EQ(std::vector<uint8_t>({0x00, 0x01, 0x02}), event.data);
}

TEST(U_MRL12189_DcsdEventTest, DumpData)
{
    DcsdEvent event(0x123, 0x01, {0x00, 0x01, 0x02, 0x00, 0x01});

    ASSERT_EQ(std::string("id: 1\t0 1 2 "), DcsdEvent::dumpData(event));
}

TEST(U_MRL12189_DcsdEventTest, CoverCopyConstructor)
{
    DcsdEvent event(0x123, 0x01, {0x00, 0x01, 0x02, 0x00, 0x01});

    DcsdEvent copiedEvent(event);

    ASSERT_EQ(0x01, copiedEvent.id);
    ASSERT_EQ(0x123, copiedEvent.timestamp);
    ASSERT_EQ(0x0001, copiedEvent.crc);
    ASSERT_EQ(std::vector<uint8_t>({0x00, 0x01, 0x02}), copiedEvent.data);
}

TEST(U_MRL12189_DcsdEventTest, CoverMoveConstructor)
{
    DcsdEvent event(0x123, 0x01, {0x00, 0x01, 0x02, 0x00, 0x01});

    DcsdEvent movedEvent(std::move(event));

    ASSERT_EQ(0x01, movedEvent.id);
    ASSERT_EQ(0x123, movedEvent.timestamp);
    ASSERT_EQ(0x0001, movedEvent.crc);
    ASSERT_EQ(std::vector<uint8_t>({0x00, 0x01, 0x02}), movedEvent.data);
}