package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.TransactionalFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionalFileServiceImpl implements TransactionalFileService {

    private final ObjectStorageService objectStorageService;

    @Override
    public void deleteAfterCommit(String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return;
        }

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteQuietly(objectKey);
                }
            });
        } else {
            log.warn("No active transaction found for deleteAfterCommit. Deleting file immediately: {}", objectKey);
            deleteQuietly(objectKey);
        }
    }

    @Override
    public void deleteAfterRollback(String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        deleteQuietly(objectKey);
                    }
                }
            });
        } else {
            log.warn("No active transaction found for deleteAfterRollback. File will not be deleted: {}", objectKey);
        }
    }

    private void deleteQuietly(String objectKey) {
        try {
            objectStorageService.delete(objectKey);
            log.info("Cleaned up file from storage: {}", objectKey);
        } catch (Exception ex) {
            log.warn("Failed to clean up file from storage: {}", objectKey, ex);
        }
    }
}
