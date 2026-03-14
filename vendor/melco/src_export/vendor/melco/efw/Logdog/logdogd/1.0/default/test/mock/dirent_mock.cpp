/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "dirent_mock.h"

#include <iostream>
#include <stdio.h>
#include <string.h>

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void dirent_mock_scandir_set(dirent_mock_scandir_t dirent_mock_scandir_)
{
    __mock_scandir = dirent_mock_scandir_;
}
