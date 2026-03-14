/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "SerialLogDefTable.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::SerialLogDefTable;

SerialLogDefTable* obj = nullptr;

TEST(SerialLogDefTableTest, initialize)
{
    std::cerr << "SerialLogDefTableTest_0" << std::endl;
    obj = new SerialLogDefTable();
}

TEST(SerialLogDefTableTest, getFuncID_getBuffIdByIndex)
{
    obj->getFuncID(0, nullptr);
    obj->getBuffIdByIndex(0);

    obj->read();

    obj->getFuncID(0, nullptr);
    obj->getBuffIdByIndex(0);
}

TEST(SerialLogDefTableTest, delete)
{
    delete obj;
    std::cerr << "SerialLogDefTableTest_1" << std::endl;
}

} // namespace
