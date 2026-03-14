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

#include "CyclicLogDefTable.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CyclicLogDefTable;

CyclicLogDefTable* cyclic_log_table_obj = nullptr;

class CyclicLogDefTableTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(CyclicLogDefTableTest, initializeObject)
{
    std::cerr << "CyclicLogDefTableTest_0" << std::endl;
    cyclic_log_table_obj = new CyclicLogDefTable();
}

TEST_F(CyclicLogDefTableTest, test)
{
    int a;
    cyclic_log_table_obj->getFuncID(5, &a);

    cyclic_log_table_obj->read();

    cyclic_log_table_obj->getFuncID(5, nullptr);
}

TEST_F(CyclicLogDefTableTest, test2)
{
    int a;
    cyclic_log_table_obj->getFuncID(0x7FFFFFFF, &a);
    cyclic_log_table_obj->read();
}

TEST_F(CyclicLogDefTableTest, getOutputLevel)
{
    int key = 1;
    int index = -1;
    cyclic_log_table_obj->getOutputLevel(key, index);
}

TEST_F(CyclicLogDefTableTest, getTriggerLevel)
{
    int key = 1;
    int index = -1;
    cyclic_log_table_obj->getTriggerLevel(key, index);
}

TEST_F(CyclicLogDefTableTest, deleteObj)
{
    delete cyclic_log_table_obj;
    std::cerr << "CyclicLogDefTableTest_1" << std::endl;
}
} // namespace
