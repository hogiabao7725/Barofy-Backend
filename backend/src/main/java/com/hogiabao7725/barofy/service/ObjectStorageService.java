package com.hogiabao7725.barofy.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Provides operations for storing and managing objects in object storage.
 *
 * <p>
 * The underlying implementation may use an S3-compatible storage service
 * such as Cloudflare R2, Amazon S3, MinIO, or RustFS.</p>
 */
public interface ObjectStorageService {

    /**
     * Uploads a file to the specified folder.
     *
     * @param file   the file to upload
     * @param folder the folder or key prefix under which the file is stored
     * @return the object key of the uploaded file
     */
    String upload(MultipartFile file, String folder);

    /**
     * Deletes an object from storage.
     *
     * @param objectKey the key of the object to delete
     */
    void delete(String objectKey);

    /**
     * Deletes an object from storage with async.
     *
     * @param objectKey the key of the object to delete
     */
    void deleteAsync(String objectKey);

    /**
     * Resolves an object key to its publicly accessible URL.
     *
     * @param objectKey the key of the object
     * @return the public URL of the object
     */
    String getPublicUrl(String objectKey);
}
