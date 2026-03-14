/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileMap.h"

using namespace android;

FileMap::FileMap(void)
    : mDataPtr(nullptr)
    , mDataLength(0)
{
}

FileMap::~FileMap(void) {}
