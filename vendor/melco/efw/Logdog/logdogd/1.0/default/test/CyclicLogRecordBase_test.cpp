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

#include "CyclicLogRecordBase.h"
#include "logdogdDefine.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CyclicLogFileHeader;
using mitsubishielectric::ahu::logdogdaemon::CyclicLogRecordBase;
using mitsubishielectric::ahu::logdogdaemon::LogWriteInfo;

CyclicLogRecordBase* cyclic_log_obj = nullptr;
LogWriteParameter param;
CyclicLogFileHeader header;
const unsigned char* data;

class CyclicLogRecordBaseTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(CyclicLogRecordBaseTest, initializeObject)
{
    std::cerr << "CyclicLogRecordBaseTest_0" << std::endl;
    unsigned int data_size = 100;
    char* data_pre = reinterpret_cast<char*>(
        malloc(sizeof(unsigned char) * data_size));
    strcpy(data_pre, "data\0");
    data = const_cast<const unsigned char*>(
        reinterpret_cast<unsigned char*>(data_pre));
    cyclic_log_obj
        = new CyclicLogRecordBase(data, data_size, &param, &header);
}

TEST_F(CyclicLogRecordBaseTest, siftTailRecord)
{
    param.fileSize = 25;
    cyclic_log_obj->siftTailRecord();

    param.fileSize = 0;
    cyclic_log_obj->siftTailRecord();
}

TEST_F(CyclicLogRecordBaseTest, updateInnerParameter)
{
    cyclic_log_obj->updateInnerParameter();
    cyclic_log_obj->getWriteAddr();
    cyclic_log_obj->setWriteAddr(1);
}

unsigned char wdata[128] = {0};

TEST_F(CyclicLogRecordBaseTest, error)
{
    CyclicLogRecordBase* cyclic_log_obj2 = nullptr;
    unsigned int data_size;
    LogWriteInfo writeInfo;
    data_size = 0;
    cyclic_log_obj2 = new CyclicLogRecordBase(wdata, data_size, &param, &header);
    cyclic_log_obj2->getLogWriteInfo(&writeInfo);
    delete cyclic_log_obj2;

    data_size = 128;
    cyclic_log_obj2 = new CyclicLogRecordBase(wdata, data_size, &param, &header);
    char buf[] =  { 1, 2, 3, 4, 5, 6 };
    cyclic_log_obj2->rollbackLogWriteInfo(writeInfo);
    cyclic_log_obj2->getLogWriteInfo(&writeInfo);
    writeInfo.add( 1, 1, (void*)buf, sizeof(buf));
    writeInfo.add( 1, 1, (void*)buf, sizeof(buf));
    cyclic_log_obj2->rollbackLogWriteInfo(writeInfo);
    delete cyclic_log_obj2;
}

TEST_F(CyclicLogRecordBaseTest, deleteObj)
{
    delete cyclic_log_obj;
    std::cerr << "CyclicLogRecordBaseTest_1" << std::endl;
}
} // namespace
