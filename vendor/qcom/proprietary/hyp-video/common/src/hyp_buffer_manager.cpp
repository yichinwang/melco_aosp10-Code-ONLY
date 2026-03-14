/*===========================================================================
 Video hypervisor IO buffer management

 *//** @file hyp_buffer_manager.cpp
 This file provides functions to map the virtual address between local and remote process
 using habmm APIs

Copyright (c) 2016-2019 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.

 *//*========================================================================*/

/*===========================================================================
 Edit History

$Header: //deploy/qcom/qct/platform/qnp/qnx/auto/components/rel/vm_video.qxa_qa/1.0/common/src/hyp_buffer_manager.c#4 $

when(mm/dd/yy)     who         what, where, why
-------------      --------    -------------------------------------------------------
07/10/19           sm          Avoid HAB export retry in OOM
05/31/19           sm          Add HAB export retry on failure
05/30/19           sm          Add support for hab export using ion fd
03/06/19           rz          Handle decoder output dynamic map/unmap/export/unexport buffers
02/15/19           rz          Update logs for hab export
02/05/19           rz          Bringup changes for 8155
10/30/18           sm          Clean buffer mapping based on buffer type
08/21/18           aw          Fix Klockwork P1, compilation and MISRA warning
07/10/18           sm          Add support to use pmem handle for video buffersadb
02/15/18           sm          Update habmm header location
09/20/17           sm          Add import/export 4k alignment to meet HAB requirement
09/18/17           sm          Use official habmm header
06/28/17           aw          Unify and update all logs in hyp-video
06/23/17           sm          Streamline hypervisor context structure and definitions
05/08/17           sm          Update for new hyp-video architecture
01/30/17           sm          Remove dependency on PPGA
08/16/16           rz          Fix hypv_map_cleanup crash
08/16/16           rz          Dynamically loading hab library
07/15/16           hl          Add code to support LA target
06/22/16           hl          Add dynamic buffer mode support
06/01/16           hl          Add FE and BE to support Hypervisor interface

=============================================================================*/

/*========================================================================
 Define Macro
 ========================================================================*/

/*===========================================================================
 Include Files
 ============================================================================*/
#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
#include <string.h>
#include <errno.h>
#include "hyp_buffer_manager.h"
#include "MMDebugMsg.h"
#include "habmm.h"
#include "hyp_debug.h"

#define MAX_EXPORT_RETRY 5

//###############################################################
static pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;

/**===========================================================================

FUNCTION hypv_map_from_lookup

@brief  Given an exported  buffer id finds an entry node

@param [in] queue queue handle
@param [in] bufferid  the buffer id exported by the remote process

@dependencies
  None

@return
  Returns the entry node that associates with the buffer id

===========================================================================*/
hypv_map_entry_t* hypv_map_from_lookup
(
    hypv_lookup_table_t* queue,
    uint32 bufferid
)
{
    hypv_map_entry_t* aEntry = queue->linkhead;

    pthread_mutex_lock(&mutex);

    while (aEntry)
    {
        if ( aEntry->bufferid == bufferid )
        {
            break;
        }
        aEntry = aEntry->next;
    }

    pthread_mutex_unlock(&mutex);

    return aEntry;
}

/**===========================================================================

FUNCTION hypv_map_to_lookup

@brief  Given a virtual address of the buffer finds an entry node

@param [in] queue queue handle
@param [in] va  the virtual address given by the local process

@dependencies
  None

@return
  Returns the entry node that associates with the virtual address

===========================================================================*/
hypv_map_entry_t* hypv_map_to_lookup
(
    hypv_lookup_table_t* queue,
    void* va
)
{
    hypv_map_entry_t* aEntry = queue->linkhead;

    pthread_mutex_lock(&mutex);

    while (aEntry)
    {
        if (aEntry->va == va)
        {
            break;
        }
        aEntry = aEntry->next;
    }

    pthread_mutex_unlock(&mutex);

    return aEntry;
}

/**===========================================================================

FUNCTION hypv_map_free

@brief  Given a virtual address in the server process
        free its cached map entry if there is any

@param [in] hab API interface
@param [in] queue queue handle
@param [in] virt  the server virtual address that was cached

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type hypv_map_free
(
    habIf*                pHab_if,
    hypv_lookup_table_t* queue,
    void* virt
)
{
    hypv_status_type aStatus = HYPV_STATUS_FAIL;
    hypv_map_entry_t* aPrev = NULL;
    hypv_map_entry_t* aEntry = queue->linkhead;

    if ( !pHab_if || !pHab_if->pfUnImport || !pHab_if->pfUnExport)
    {
        HYP_VIDEO_MSG_ERROR("NULL pHab_if or pfUnImport or pfUnExport");
        return HYPV_STATUS_FAIL;
    }

    pthread_mutex_lock(&mutex);

    while (aEntry)
    {
        if (aEntry->va == virt)
        {
            aStatus = HYPV_STATUS_SUCCESS;
            aEntry->refcnt -= 1;
            if (aEntry->refcnt != 0)
            {
               break;
            }
            if (0 == aEntry->is_export)
            {
#ifdef USE_BUFFER_HANDLE
               if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, HABMM_EXPIMP_FLAGS_FD))
#else
               if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, 0))
#endif
               {
                  HYP_VIDEO_MSG_ERROR("failed to unimport buffer id %d va 0x%p", aEntry->bufferid, aEntry->va);
                  aStatus = HYPV_STATUS_FAIL;
               }
            }
            else
            {
               if (0 != pHab_if->pfUnExport(aEntry->habmmhandle, aEntry->bufferid, 0))
               {
                  HYP_VIDEO_MSG_ERROR("failed to unexport buffer id %d", aEntry->bufferid);
                  aStatus = HYPV_STATUS_FAIL;
               }
            }
            if (aPrev)
            {
               aPrev->next = aEntry->next;
            }
            else
            {
               queue->linkhead = aEntry->next;
            }
            if (queue->linktail == aEntry)
            {
               queue->linktail = aPrev;
            }

            free(aEntry);
            break;
        }
        aPrev = aEntry;
        aEntry = aEntry->next;
    }
    pthread_mutex_unlock(&mutex);
    return aStatus;
}

/**===========================================================================

FUNCTION hypv_map_cleanup

@brief  free all allocated heap entries

@param [in] hab API interface
@param [in] queue queue handle

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type hypv_map_cleanup
(
    habIf*                pHab_if,
    hypv_lookup_table_t* queue
)
{
    void* aPtr = NULL;
    hypv_map_entry_t* aEntry = NULL;
    hypv_status_type rc = HYPV_STATUS_SUCCESS;


    if ( !pHab_if || !pHab_if->pfUnImport || !pHab_if->pfUnExport)
    {
        HYP_VIDEO_MSG_ERROR("NULL pHab_if or pfUnImport or pfUnExport");
        return HYPV_STATUS_FAIL;
    }

    pthread_mutex_lock(&mutex);
    aEntry = queue->linkhead;
    while (aEntry)
    {
        aPtr = aEntry;
        if (0 == aEntry->is_export)
        {
#ifdef USE_BUFFER_HANDLE
           if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, HABMM_EXPIMP_FLAGS_FD))
#else
           if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, 0))
#endif
           {
              HYP_VIDEO_MSG_ERROR("failed to unimport buffer id %d", aEntry->bufferid);
              rc = HYPV_STATUS_FAIL;
           }
        }
        else
        {
           if (0 != pHab_if->pfUnExport(aEntry->habmmhandle, aEntry->bufferid, 0))
           {
              HYP_VIDEO_MSG_ERROR("failed to unexport buffer id %d", aEntry->bufferid);
              rc = HYPV_STATUS_FAIL;
           }
        }
        aEntry = aEntry->next;
        free(aPtr);
    }
    queue->linkhead = NULL;
    queue->linktail = NULL;
    pthread_mutex_unlock(&mutex);
    return rc;
}

/**===========================================================================

FUNCTION hypv_map_cleanup_buf_type

@brief  free all allocated heap entries of a buffer type

@param [in] hab API interface
@param [in] queue queue handle
@param [in] buffer type

@dependencies
  None

@return
  Returns hypv_status_type

===========================================================================*/
hypv_status_type hypv_map_cleanup_buf_type
(
    habIf*                pHab_if,
    hypv_lookup_table_t* queue,
    vidc_buffer_type buf_type
)
{
    hypv_status_type aStatus = HYPV_STATUS_FAIL;
    hypv_map_entry_t* aPrev = NULL, *aTemp = NULL;
    hypv_map_entry_t* aEntry = queue->linkhead;

    if ( !pHab_if || !pHab_if->pfUnImport || !pHab_if->pfUnExport)
    {
        HYP_VIDEO_MSG_ERROR("NULL pHab_if or pfUnImport or pfUnExport");
        return HYPV_STATUS_FAIL;
    }

    pthread_mutex_lock(&mutex);
    while (aEntry)
    {
        if (aEntry->buf_type == buf_type)
        {
            aStatus = HYPV_STATUS_SUCCESS;
            if (0 == aEntry->is_export)
            {
#ifdef USE_BUFFER_HANDLE
               if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, HABMM_EXPIMP_FLAGS_FD))
#else
               if (0 != pHab_if->pfUnImport(aEntry->habmmhandle, aEntry->bufferid, aEntry->va, 0))
#endif
               {
                  HYP_VIDEO_MSG_ERROR("failed to unimport buffer id %d va 0x%p", aEntry->bufferid, aEntry->va);
                  aStatus = HYPV_STATUS_FAIL;
               }
            }
            else
            {
               if (0 != pHab_if->pfUnExport(aEntry->habmmhandle, aEntry->bufferid, 0))
               {
                  HYP_VIDEO_MSG_ERROR("failed to unexport buffer id %d", aEntry->bufferid);
                  aStatus = HYPV_STATUS_FAIL;
               }
            }

            if (aPrev)
            {
               aPrev->next = aEntry->next;
            }
            else
            {
               queue->linkhead = aEntry->next;
            }
            if (queue->linktail == aEntry)
            {
               queue->linktail = aPrev;
            }

            aTemp = aEntry;
            aEntry = aEntry->next;
            free(aTemp);
        }
        else
        {
            aPrev = aEntry;
            aEntry = aEntry->next;
        }
    }
    pthread_mutex_unlock(&mutex);

    return aStatus;
}

/**===========================================================================

FUNCTION hypv_map_add_from_remote

@brief

   This function creates a map entry if the entry does not exist or add a reference
   count for existing map entry

@param [in] hab API interface
@param [in] queue queue handle
@param [in] habmmhandle   the virtual channel(habmm handle) from habmm open
@param [in] size  size of memory chunk to be mapped
@param [in] bufferid  the buffer id exported by the remote process
@param [in] buf_type  either input or output

@dependencies
  None

@return
  Returns virtual address pointer mapped into the local process

===========================================================================*/
void* hypv_map_add_from_remote
(
    habIf*                 pHab_if,
    hypv_lookup_table_t*   queue,
    int32                  habmmhandle,  /* the virtual channel(habmm handle) from habmm open */
    uint32                 size,        /* size of the memory chunk to be allocated */
    uint32                 bufferid,     /* the buffer id exported by the remote process */
    vidc_buffer_type       buf_type /* either input or otuput buffer */
)
{
    hypv_map_entry_t* aEntry;
    hypv_map_entry_t* find_entry;
    void* ret_va = NULL;

    if ( !pHab_if || !pHab_if->pfImport )
    {
        HYP_VIDEO_MSG_ERROR("NULL pHab_if or pfImport, pHab_if = 0x%p", pHab_if);
        return NULL;
    }

    pthread_mutex_lock(&mutex);

    find_entry = queue->linkhead;

    while (find_entry)
    {
        if (find_entry->bufferid == bufferid)
        {
            break;
        }
        find_entry = find_entry->next;
    }

    if ( NULL == find_entry )
    {
       if (size)
       {
#ifdef USE_BUFFER_HANDLE
          if (0 != pHab_if->pfImport(habmmhandle, (void**)&ret_va, V4L2FE_ALIGN(size, 4096), bufferid, HABMM_EXPIMP_FLAGS_FD))
#else
          if (0 != pHab_if->pfImport(habmmhandle, (void**)&ret_va, V4L2FE_ALIGN(size, 4096), bufferid, 0))
#endif
          {
             HYP_VIDEO_MSG_ERROR("failed to import buffer id %d", bufferid);
          }
          else if (NULL == ret_va)
          {
             HYP_VIDEO_MSG_ERROR("returned va is NULL for bufferid(%d), import failed", bufferid);
          }
          else
          {
             aEntry = (hypv_map_entry_t*) malloc(sizeof(hypv_map_entry_t));
             if (aEntry == NULL)
             {
                HYP_VIDEO_MSG_ERROR("malloc failed");
                ret_va = NULL;
             }
             else
             {
                aEntry->va = ret_va;
                aEntry->bufferid = bufferid;
                aEntry->next = NULL;
                aEntry->size = size;
                aEntry->refcnt = 1;
                aEntry->habmmhandle = habmmhandle;
                aEntry->is_export = 0;
                aEntry->buf_type = buf_type;

                if (queue->linktail)
                {
                    queue->linktail->next = aEntry;
                }
                else
                {
                    queue->linkhead = aEntry;
                }
                queue->linktail = aEntry;
             }
          }
       }
    }
    else
    {
       find_entry->refcnt++;
       ret_va = find_entry->va;
    }

    pthread_mutex_unlock(&mutex);

    return ret_va;
}

/**===========================================================================

FUNCTION hypv_map_add_to_remote

@brief

   This function creates a map entry if the entry does not exist or add a reference
   count for existing map entry

@param [in] hab API interface
@param [in] queue queue handle
@param [in] habmmhandle  the virtual channel(habmm handle) from habmm open
@param [in] virt  local process virtual address
@param [in] size  size of memory chunk to be mapped
@param [in] buf_type  either input or output

@dependencies
  None

@return
  Returns export id into the remote process

===========================================================================*/
uint32 hypv_map_add_to_remote
(
    habIf*                 pHab_if,
    hypv_lookup_table_t*   queue,
    int32                  habmmhandle,   /* the virtual channel(habmm handle) from habmm open */
    void*                  virt,          /* local process virtual address */
    uint32                 size,          /* size of the memory chunk to be allocated */
    vidc_buffer_type       buf_type       /* either input or otuput buffer */
)
{
    uint32 export_id = 0;
    hypv_map_entry_t*   find_entry;
    hypv_map_entry_t*   aEntry;
    int32 rc = 0;

    if ( !pHab_if || !pHab_if->pfExport || !pHab_if->pfUnExport)
    {
        HYP_VIDEO_MSG_ERROR("NULL pHab_if or pfExport, pHab_if = %p", pHab_if);
        return 0;
    }

    pthread_mutex_lock(&mutex);

    find_entry = queue->linkhead;

    while (find_entry)
    {
        if (find_entry->va == virt)
        {
            break;
        }
        find_entry = find_entry->next;
    }

    if (NULL == find_entry)
    {
       if (size)
       {
          uint32 export_flag = 0;
#ifndef __QNXNTO__
          if (VIDC_BUFFER_INPUT == buf_type ||
              VIDC_BUFFER_OUTPUT == buf_type ||
              VIDC_BUFFER_OUTPUT2 == buf_type)
          {
              export_flag = HABMM_EXPIMP_FLAGS_FD;
          }
          else
          {
              export_flag = HABMM_EXP_MEM_TYPE_DMA;
          }
#endif
          for (int i = 0; i < MAX_EXPORT_RETRY && -ENOMEM != rc; i++)
          {
              if (0 != (rc = pHab_if->pfExport(habmmhandle, virt, V4L2FE_ALIGN(size, 4096), &export_id, export_flag)))
              {
                  HYP_VIDEO_MSG_ERROR("failed to export virt addr %p size %d buf type 0x%x retry %d rc %d",
                                       virt, V4L2FE_ALIGN(size, 4096), buf_type, i, rc);
              }
              else
              {
                  if (i > 0)
                  {
                     HYP_VIDEO_MSG_ERROR("Retry export success virt addr %p size %d buf type 0x%x export id %d retry %d",
                                          virt, V4L2FE_ALIGN(size, 4096), buf_type, export_id, i);
                  }
                  break;
              }
          }
          if (0 == export_id)
          {
              HYP_VIDEO_MSG_ERROR("failed to export. export id 0 virt addr %p size %d buf type 0x%x",
                                   virt, size, buf_type);
          }
          else
          {
              aEntry = ( hypv_map_entry_t* ) malloc(sizeof(hypv_map_entry_t));
              if (aEntry == NULL)
              {
                  HYP_VIDEO_MSG_ERROR( "malloc failed");
                  if (0 != pHab_if->pfUnExport(habmmhandle, export_id, 0))
                  {
                     HYP_VIDEO_MSG_ERROR("failed to unexport id %d", export_id);
                  }
                  export_id = 0;
              }
              else
              {
                  HYP_VIDEO_MSG_INFO("export virt addr/fd %p size %d export id %d buf type 0x%x",
                                      virt, size, export_id, buf_type);
                  aEntry->va = virt;
                  aEntry->bufferid = export_id;
                  aEntry->next = NULL;
                  aEntry->size = size;
                  aEntry->refcnt = 1;
                  aEntry->habmmhandle = habmmhandle;
                  aEntry->buf_type = buf_type;
                  aEntry->is_export = 1;

                  if (queue->linktail)
                  {
                      queue->linktail->next = aEntry;
                  }
                  else
                  {
                      queue->linkhead = aEntry;
                  }
                  queue->linktail = aEntry;
              }
          }
       }
    }
    else
    {
       export_id = find_entry->bufferid;
       find_entry->refcnt++;
    }

    pthread_mutex_unlock(&mutex);

    return export_id;
}
