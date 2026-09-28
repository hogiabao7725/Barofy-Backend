package com.hogiabao7725.barofy.service;

public interface TransactionalFileService {

    // Delete old file after successful database commit
    void deleteAfterCommit(String objectKey);

    // Delete newly uploaded file if database transaction rollbacks
    void deleteAfterRollback(String objectKey);
}
