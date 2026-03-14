/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestIdGenerator.h"
#include <climits>

using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;

RequestIdGenerator::RequestIdGenerator(int start_value)
    : mNextId{start_value}
{
}

int RequestIdGenerator::allocateRequestId() { return mNextId++; }
