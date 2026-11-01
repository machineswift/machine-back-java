package com.machine.starter.mq.support;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * MQ 发送事务辅助
 */
public class MqTransactionHelper {

    private MqTransactionHelper() {
    }

    public static void afterCommit(Runnable action) {
        afterCommit(action, null);
    }

    public static void afterCommit(Runnable onCommit,
                                   Runnable onRollback) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    onCommit.run();
                }

                @Override
                public void afterCompletion(int status) {
                    if (STATUS_ROLLED_BACK == status && null != onRollback) {
                        onRollback.run();
                    }
                }
            });
        } else {
            onCommit.run();
        }
    }

}
