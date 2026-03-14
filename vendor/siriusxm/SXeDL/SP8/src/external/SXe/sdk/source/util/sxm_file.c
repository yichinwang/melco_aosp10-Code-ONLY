/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_file.c
* \author Leslie French
* \date 8/20/2013
* \brief File-Related operations. Please, refer to \ref sxe_file_page for more details
*
* \page sxe_file_page File System Storage Class Types
*
* In many embedded systems, the amount of nvRAM available for writing is very
* limited, and resides on a separate device from the main filing system. The
* type parameter indicates that the file path should be allocated on a device
* with particular characteristics as shown in the following table:
*
* | Type | Characteristic                                                      |
* |:----:|:--------------------------------------------------------------------|
* |  F   | A 'regular' file in the filing system that can be created, deleted, read, written |
* |  R   | A read-only file, that will never be written to (once it has been created) |
* |  T   | A transient save file that will be written to during normal vehicle operation |
* |  W   | A file that will be written to (updated) during normal vehicle operation |
*
* Transient files are used to hold data over power cycles. This includes
* partially-gathered RFD files and state that is saved across power cycles. These
* files may be written quite frequently (one or more times per power cycle). However,
* they are non-critical, in that if the write fails, the contents can be discarded.
* In contrast, the Writable files contain baseline information that must be preserved. 
* Updates to these files are infrequent (typically every four or six months). Every
* effort should be made to ensure the files are synchronized correctly, though the SXe
* SDK ensures that any failure to complete a write will not damage the file.
*
* The SXe SDK is able to pre-allocate the file space for files of type \c T and \c W since
* their sizes and names can be known in advance. In contrast the generic F-type files
* are more like traditional user files.  A typical use of regular files is to hold
* channel-graphic logos, whose names are not pre-determined.
*
* When shutting the system down, priority should be given to ensure the \c W (baseline)
* files are synchronized, then regular F files, and the lastly the transient files.
*
* Read-Only files contain information that is only ever updated in stable operating
* conditions (i.e. at factory install or dealer upgrades). These files are only ever
* read during normal operation. 
*
* The file type above does not indicate the open mode of the file. An updatable
* baseline file must be allocated in the \c W file system, though most of the
* time it is opened read-only.  The combination of module and file together provide
* a unique name for the file being requested.
*
* A system with separate \c nvRAM types (usually a small writable device and a much
* larger read-only device) may allocate, for example:
*
* | Type | Mount point            | Mode            |
* |:----:|:-----------------------|:----------------|
* |  R   | mmc0:/sxm-data/...     | large read-only |
* |  F   | mmc1:/filesys/...      | writable        |
* |  T   | mmc1:/transient/...    | writable        |
* |  W   | mmc1:/sxm-databases/...| writable        |
*
* for two different grades of flash memory.
*
*******************************************************************************/

#define DEBUG_TAG "file"

#include <sxm_build.h>

#include <stdarg.h>
#include <sys/stat.h>

#ifdef WIN32
    #include <sys/types.h>
    #include <direct.h>
#else
    #include <unistd.h>
    #include <sys/select.h>
#endif

#include <sxm_stdtrace.h>

#ifndef SDKFILES_STANDALONE_BUILD
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#else
#include <sxm_common.h>
#endif

#include <util/sxm_cfile.h>
#include <util/sxm_file_internal.h>

#define SXM_PRINTF_STR(_s) ((_s) ? (_s) : "(null)")

#if SXM_FILE_PATH_HEAP_ALLOCATION
    #define SXM_FILE_PATH_ALLOC(_name, _size) \
        char *_name = (char*)sxe_malloc(_size); \
        if (!(_name)) { \
            sxm_file_log("Failed to allocate memory at line %d (%d bytes)", \
                         __LINE__, (_size)); } else
    #define SXM_FILE_PATH_FREE(_name) \
        sxe_free(_name)
#else
    /**
     * Array allocation method which behaves depending on
     * \ref SXM_FILE_PATH_HEAP_ALLOCATION value.
     * \param[in] _name variable name to keep the allocated memory
     * \param[in] _size the array size in bytes
     */
    #define SXM_FILE_PATH_ALLOC(_name, _size) \
        char _name[_size];

    /**
     * Array release method which behaves depending on
     * \ref SXM_FILE_PATH_HEAP_ALLOCATION value.
     * \param[in] _name variable name which keeps allocated memory
     *                  address.
     */
    #define SXM_FILE_PATH_FREE(_name)
#endif

/** Keeps current make path callback \sa sxm_sdk_start */
static SXMMakePathCallback_t sxm_makepath = (SXMMakePathCallback_t)NULL;

#ifdef SDKFILES_STANDALONE_BUILD

#ifdef PLOG_UTL
#undef PLOG_UTL
#endif
#define PLOG_UTL(...)

#endif /* ifdef SDKFILES_STANDALONE_BUILD */

/***************************************************************************//**
 * Initializes make-path callback function
 *
 * \param make_path_func a pointer to a function that generates file paths
 *                       in an implementation specific way for the different files
 *                       created and/or used by SXe. Refer to #SXMMakePathCallback_t
 *                       for the requirements of this function.
 *******************************************************************************/
void sxm_file_init(SXMMakePathCallback_t make_path_func) {
    sxm_makepath = make_path_func;
    return;
}

/***************************************************************************//**
* Opens a file (in the filing system) as a FILE structure
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] mode open mode ("rb" etc.)
* \param[in] makepath callback to generate file path, can be null
*
* \return an open file description, or NULL in case of error
*
*******************************************************************************/
SXM_FILE *sxm_file_open_cust(char type, const char *module, const char *file,
    const char *mode, SXMMakePathCallback_t makepath)
{
    SXM_FILE *result = NULL;
    if ((module != NULL) && (file != NULL) && (mode != NULL) &&
        ((makepath != NULL) || (sxm_makepath != NULL)))
    {
        SXM_FILE_PATH_ALLOC(temp, SXE_FILE_PATH_MAX_SIZE)
        {
            const char *path;
            if (makepath == NULL)
            {
                makepath = sxm_makepath;
            }

            path = makepath(temp, SXE_FILE_PATH_MAX_SIZE, type, module, file);
            if (path != NULL)
            {
                result = sxm_fopen(path, mode);
                if (result == NULL)
                {
                    PLOG_UTL("Failed to open file (%c/%s/%s) as %s in mode %s, errno: %d",
                        type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file), path,
                        SXM_PRINTF_STR(mode), errno);
                }
            }
            else
            {
                PLOG_UTL("No path provided for (%c/%s/%s) to open",
                    type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file));
            }
            SXM_FILE_PATH_FREE(temp);
        }
    }
    return result;
}

/***************************************************************************//**
* Opens a file (in the filing system) as a FILE structure
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] mode open mode ("rb" etc.)
*
* \return an open file description, or NULL in case of error
*
*******************************************************************************/
SXM_FILE *sxm_file_open(char type, const char *module, const char *file, const char *mode)
{
    return sxm_file_open_cust(type, module, file, mode, NULL);
}

/***************************************************************************//**
* Opens a file (in the filing system) as a FILE structure in accordance
* with requested mode. If file is absent it will be created and provided to
* the caller in the required mode.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] mode open mode ("rb" etc.)
*
* \return an open file description, or NULL in case of error
*
*******************************************************************************/
SXM_FILE *sxm_file_open_or_create(char type, const char *module,
    const char *file, const char *mode)
{
    return sxm_file_open_or_create_cust(type, module, file, mode, NULL);
}

/***************************************************************************//**
* Opens a file (in the filing system) as a FILE structure in accordance
* with requested mode. If file is absent it will be created and provided to
* the caller in the required mode.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] mode open mode ("rb" etc.)
* \param[in] makepath callback to generate file path, can be null
*
* \return an open file description, or NULL in case of error
*
*******************************************************************************/
SXM_FILE *sxm_file_open_or_create_cust(char type, const char *module,
    const char *file, const char *mode, SXMMakePathCallback_t makepath)
{
    SXM_FILE *result = NULL;
    if ((module != NULL) && (file != NULL) && (mode != NULL) &&
        ((makepath != NULL) || (sxm_makepath != NULL)))
    {
        SXM_FILE_PATH_ALLOC(temp, SXE_FILE_PATH_MAX_SIZE)
        {
            const char *path;
            if (makepath == NULL)
            {
                makepath = sxm_makepath;
            }

            path = makepath(temp, SXE_FILE_PATH_MAX_SIZE, type, module, file);
            if (path != NULL)
            {
                /* Open file in reading mode to check its existence */
                result = sxm_fopen(path, "r+b");
                if (result == NULL)
                {
                    /* Try to create this file */
                    result = sxm_fopen(path, "w+b");
                }

                if (result != NULL)
                {
                    /* Close somehow previously opened file */
                    sxm_fclose(result);
                    /* One of the previous commands were successfully, so,
                       just re-open file in the requested mode. */
                    result = sxm_fopen(path, mode);
                }
                /* Eventually do the last check if it still no opened file */
                if (result == NULL)
                {
                    PLOG_UTL("Failed to open or create file "
                             "'%c/%s/%s' as '%s' in mode '%s', errno: %d",
                             type, SXM_PRINTF_STR(module),
                             SXM_PRINTF_STR(file), path,
                             SXM_PRINTF_STR(mode), errno);
                }
            }
            else
            {
                PLOG_UTL("No path provided for '%c/%s/%s'",
                    type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file));
            }
            SXM_FILE_PATH_FREE(temp);
        }
    }
    return result;

}

/***************************************************************************//**
* Closes a file (in the filing system) as a FILE structure
*
* \param[in] FILE pointer
*
* \retval SXM_E_OK Success
* \retval SXM_E_FAULT Null parameter
* \retval SXM_E_PIPE File operation failed
*
*******************************************************************************/
int sxm_file_close(SXM_FILE *pFile) {
    SXMResultCode rc;

    /* sanity check */
    if (pFile == NULL) {
        rc = SXM_E_FAULT;
    }
    /* now close the file stream */
    else if (sxm_fclose(pFile) != 0) {
        rc = SXM_E_PIPE;
    }
    else {
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
* Loads file into the memory provides by the caller
* 
* \param[in] type the file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] buffer the callers buffer to accommodate file content
* \param[in] buffer_size the size of the \c buffer in bytes
* \param[out] size provides number of read bytes
*
* \retval 0 in case of success
* \retval -1 in case of error
*
*******************************************************************************/
int sxm_file_load_type(char type, const char *module, const char *file, void *buffer,
                       size_t buffer_size, size_t *size)
{
    int rc = -1;
    size_t fsize;
    
    if (sxm_file_size(type, module, file, &fsize) != -1) {
        if (fsize <= buffer_size) {
            SXM_FILE *in = sxm_file_open(type, module, file, "rb");
            if (in != NULL) {
                *size = sxm_fread(buffer, 1, fsize, in);
                sxm_file_close(in);
                if (*size == fsize) {
                    rc = 0;
                }
            }
        }
    }

    return rc;
}

/***************************************************************************//**
* Loads regular file (type ['F'](\ref sxe_file_page)) into the memory provides by the caller
* 
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] buffer the callers buffer to accommodate file content
* \param[in] buffer_size the size of the \c buffer in bytes
* \param[out] size provides number of read bytes
*
* \retval 0 in case of success
* \retval -1 in case of error
*
*******************************************************************************/
int sxm_file_load(const char *module, const char *file, void *buffer,
                  size_t buffer_size, size_t *size)
{
    return sxm_file_load_type('F', module, file, buffer, buffer_size, size);
}

/***************************************************************************//**
* Deletes a file in the filing system.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] makepath callback to generate file path, can be null
*
* \retval 0 in case of success and -1 in case of error.
*
*******************************************************************************/
int sxm_file_remove_cust(char type, const char *module, const char *file,
    SXMMakePathCallback_t makepath)
{
    int result = -1;
    if ((module != NULL) && (file != NULL) && ((makepath != NULL) || (sxm_makepath != NULL)))
    {
        SXM_FILE_PATH_ALLOC(temp, SXE_FILE_PATH_MAX_SIZE)
        {
            const char *path;
            if (makepath == NULL)
            {
                makepath = sxm_makepath;
            }

            path = makepath(temp, SXE_FILE_PATH_MAX_SIZE, type, module, file);
            if (path != NULL)
            {
                result = sxm_remove(path);
                if ((result == -1) && (errno != ENOENT))
                {
                    PLOG_UTL("Failed to remove file '%c/%s/%s' as '%s', errno: %d",
                        type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file), path, errno);
                }
            }
            else
            {
                PLOG_UTL("No path provided for '%c/%s/%s'",
                    type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file));
            }

            SXM_FILE_PATH_FREE(temp);
        }
    }
   
    return result;
}

/***************************************************************************//**
* Deletes a file in the filing system.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
*
* \retval 0 in case of success and -1 in case of error.
*
*******************************************************************************/
int sxm_file_remove(char type, const char *module, const char *file)
{
    return sxm_file_remove_cust(type, module, file, NULL);
}

/***************************************************************************//**
* The rename routine changes the name of a file.
* \note This is only supported for files of the same type and within the same module.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] from file name of the existing file
* \param[in] to the file name the file will have in case of success
*
* \return On success, zero is returned. On error, -1 is returned.
*
*******************************************************************************/
int sxm_file_rename(char type, const char *module, const char *from, const char *to)
{
    int result = -1;

    if ((module != NULL) && (from != NULL) && (to != NULL) && (sxm_makepath != NULL))
    {
        SXM_FILE_PATH_ALLOC(tempf, SXE_FILE_PATH_MAX_SIZE)
        {
            SXM_FILE_PATH_ALLOC(tempt, SXE_FILE_PATH_MAX_SIZE)
            {
                const char *from_path =
                    sxm_makepath(tempf, SXE_FILE_PATH_MAX_SIZE, type, module, from);
                const char *to_path =
                    sxm_makepath(tempt, SXE_FILE_PATH_MAX_SIZE, type, module, to);
                if ((from_path != NULL) && (to_path != NULL))
                {
                    result = sxm_rename(from_path, to_path);
                    if (result == -1)
                    {
                        PLOG_UTL("Failed to rename file '%c/%s/%s'"
                                 " to '*/*/%s' as '%'s to '%s', errno: %d",
                                 type, SXM_PRINTF_STR(module),
                                 SXM_PRINTF_STR(from), SXM_PRINTF_STR(to),
                                 from_path, to_path, errno);
                    }
                }
                else
                {
                    PLOG_UTL("No path provided for '%c/%s/%s' and/or '*/*/%s'",
                             type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(from),
                             SXM_PRINTF_STR(to));
                }
                SXM_FILE_PATH_FREE(tempt);
            }
            SXM_FILE_PATH_FREE(tempf);
        }
    }

    return result;
}

/***************************************************************************//**
* Makes a copy of the existing file.
*
* \note This is only supported for files of the same type and within the same module.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] from file name of the existing file
* \param[in] to the name of the copied file
*
* \retval SXM_E_OK Success
* \retval SXM_E_ERROR internal file operation has failed
*
*******************************************************************************/
int sxm_file_copy(char type, const char *module, const char *from, const char *to)
{
    SXM_FILE *pSrcFile;
    SXMResultCode rc;

    pSrcFile = sxm_file_open(type, module, from, "rb");
    if (pSrcFile == NULL)
    {
        rc = SXM_E_ERROR;
    }
    else
    {
        SXM_FILE *pDstFile = sxm_file_open(type, module, to, "wb");
        if (pDstFile == NULL)
        {
            sxm_fclose(pSrcFile);
            rc = SXM_E_ERROR;
        }
        else {
            byte readBuf[SXM_ARCH_FILE_SECTOR_SIZE];
            size_t bytesRead;

            rc = SXM_E_OK;
            /* Just copy the input file to the output file */
            while ((bytesRead = sxm_fread(readBuf, 1, sizeof(readBuf), pSrcFile)) > 0)
            {
                if (sxm_fwrite(readBuf, bytesRead, 1, pDstFile) != 1)
                {
                    rc = SXM_E_ERROR;
                    break;
                }
            }
            sxm_fclose(pDstFile);
            sxm_fclose(pSrcFile);
        }
    }

    return rc;
}

/***************************************************************************//**
* Saves data into the regular file (type ['F'](\ref sxe_file_page))
* 
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[in] buffer the data to be saved into the file
* \param[out] size the size of the \c buffer in bytes
*
* \retval 0 in case of success and -1 in case of error.
*
*******************************************************************************/
int sxm_file_save(const char *module, const char *file, const void *buffer, size_t size)
{
    int rc;
    SXM_FILE *out;

    out = sxm_file_open('F', module, file, "wb");
    if (out == NULL) {
        rc = -1;
    }
    else {
        if ((buffer != NULL) && (size > 0U)) {
            rc = (sxm_fwrite(buffer, size, 1U, out) == 1) ? 0 : -1;
        }
        else {
            rc = (size == 0U) ? 0 : -1;
        }
        sxm_fclose(out);
    }
    return rc;
}

/***************************************************************************//**
* The size routine returns the size (in bytes) of a file.
* This routine may also be used to check if the file exists or not
* (by checking the return code).
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[out] size size of the file in bytes in case of success
*
* \return 0 in case of success or -1 in case of error.
*
*******************************************************************************/
int sxm_file_size(char type, const char *module, const char *file, size_t *size) {

    int result = -1;
    if ((module != NULL) && (file != NULL) && (size != NULL) && (sxm_makepath != NULL))
    {
        SXM_FILE_PATH_ALLOC(temp, SXE_FILE_PATH_MAX_SIZE)
        {
            const char *path;
            path = sxm_makepath(temp, SXE_FILE_PATH_MAX_SIZE, type, module, file);
            if (path != NULL)
            {
                result = sxm_fsize(path, size);
            }
            else
            {
                PLOG_UTL("No path provided for '%c/%s/%s'",
                    type, SXM_PRINTF_STR(module), SXM_PRINTF_STR(file));
            }
            SXM_FILE_PATH_FREE(temp);
        }
    }

    return result;
}

/***************************************************************************//**
 * Utility function to create a new directory.
 * \note The function can create only one new directory per call, so only the
 *       last component of \p pPath can name a new directory
 * \warning This function should be used only if the caller has a full confident
 *          this should be called to create any entity which can be called 
 *          directory.
 *
 * \param[in] pPath Path for a new directory.
 *
 * \return 0 in case of success or -1 in case of error.
 *******************************************************************************/
int sxm_file_mkdir(const char * pPath) {
    return (pPath != NULL) ? sxm_mkdir(pPath) : -1;
}

/***************************************************************************//**
* This function allows to generate the file path via \ref sxm_makepath callback.
*
* \param[in] type file type (\ref sxe_file_page)
* \param[in] module the name of the module requesting the file
* \param[in] file the name of the file, relative to the module name
* \param[out] out a pointer to a character buffer used to contain the final file path
* \param[in] size size of the memory addressed by the \p out 
* 
* \return address of the memory where to find the generated path or NULL in case of error
*
*******************************************************************************/
char *sxm_file_make_path(char type, const char *module, const char *file, char *out, size_t size)
{
    char *res;
    if (sxm_makepath != NULL) {
        res = sxm_makepath(out, (uint)size, type, module, file);
    }
    else {
        res = NULL;
    }
    return res;
}

/***************************************************************************//**
* The routine gets the current function that generates file paths.
*
* \retval Pointer to currently set makepath function
*
*******************************************************************************/
SXMMakePathCallback_t sxm_sdk_get_makepath( void )
{
    return sxm_makepath;
}
