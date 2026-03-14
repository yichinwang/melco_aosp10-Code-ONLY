/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZipFileRO.h"
#include <string.h>

using namespace android;

static const char fileNameDummy[] = "";

ZipFileRO* ZipFileRO::open(const char* zipFileName)
{
    (void)zipFileName;
    return mZipOpenReturnMock;
}

bool ZipFileRO::getEntryInfo(ZipEntryRO entry,
                             uint16_t* pMethod,
                             uint32_t* pUncompLen,
                             uint32_t* pCompLen,
                             off64_t* pOffset,
                             uint32_t* pModWhen,
                             uint32_t* pCrc32) const
{
    (void)entry;
    (void)pUncompLen;
    (void)pCompLen;
    (void)pOffset;
    (void)pModWhen;
    (void)pCrc32;
    *pMethod = mEntryInfoMethodMock;
    return mGetEntryInfoReturnMock;
}

FileMap* ZipFileRO::createEntryFileMap(ZipEntryRO entry) const
{
    (void)entry;
    return mCreateEntryFileMapReturnMock;
}

bool ZipFileRO::startIteration(void** cookie)
{
    (void)cookie;
    return mStartIterationReturnMock;
}

ZipEntryRO ZipFileRO::nextEntry(void* cookie)
{
    (void)cookie;
    ZipEntryRO ret = mNextEntryReturnMock;
    if (!nextEntryReturnsQueue.empty()) {
        ret = nextEntryReturnsQueue.front();
        nextEntryReturnsQueue.pop();
    }
    return ret;
}

void ZipFileRO::endIteration(void* cookie) { (void)cookie; }

int ZipFileRO::getEntryFileName(ZipEntryRO entry, char* buffer, size_t bufLen) const
{
    (void)entry;
    (void)bufLen;
    strcpy(buffer, mGetEntryFileNameBufferMock);
    int ret = mGetEntryFileNameReturnMock;
    if (!entryFileNameQueue.empty()) {
        ret = entryFileNameQueue.front();
        entryFileNameQueue.pop();
    }
    return ret;
}

// Mocks

void ZipFileRO::setOpenReturnMock(ZipFileRO* mock) { mZipOpenReturnMock = mock; }

void ZipFileRO::setEntryInfoMethodMock(uint16_t mock) { mEntryInfoMethodMock = mock; }

void ZipFileRO::setNextEntryReturnMock(ZipEntryRO mock) { mNextEntryReturnMock = mock; }

void ZipFileRO::addNextEntryReturn(ZipEntryRO mock) { nextEntryReturnsQueue.push(mock); }

void ZipFileRO::addNextEntryReturn(ZipEntryRO mock, ssize_t n)
{
    for (int i = 0; i < n; ++i) {
        nextEntryReturnsQueue.push(mock);
    }
}

void ZipFileRO::setCreateEntryFileMapReturnMock(FileMap* mock)
{
    mCreateEntryFileMapReturnMock = mock;
}

void ZipFileRO::setStartIterationReturnMock(bool mock) { mStartIterationReturnMock = mock; }

void ZipFileRO::addGetEntryFileNameReturn(int mock) { entryFileNameQueue.push(mock); }

void ZipFileRO::setGetEntryFileNameBufferMock(char* mock) { mGetEntryFileNameBufferMock = mock; }

void ZipFileRO::setGetEntryInfoReturnMock(bool mock) { mGetEntryInfoReturnMock = mock; }

ZipFileRO* ZipFileRO::mZipOpenReturnMock = nullptr;
ZipEntryRO ZipFileRO::mNextEntryReturnMock = nullptr;
std::queue<ZipEntryRO> ZipFileRO::nextEntryReturnsQueue;
uint16_t ZipFileRO::mEntryInfoMethodMock = 0;
FileMap* ZipFileRO::mCreateEntryFileMapReturnMock = nullptr;
bool ZipFileRO::mStartIterationReturnMock = true;
int ZipFileRO::mGetEntryFileNameReturnMock = 0;
std::queue<int> ZipFileRO::entryFileNameQueue;
char* ZipFileRO::mGetEntryFileNameBufferMock = (char*)fileNameDummy;
bool ZipFileRO::mGetEntryInfoReturnMock = true;
