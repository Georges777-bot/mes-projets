package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySenderUser(User senderUser);
    List<Transaction> findByReceiverUser(User receiverUser);
    List<Transaction> findBySenderUserOrReceiverUser(User senderUser, User receiverUser);
    List<Transaction> findByStatus(String status);
    List<Transaction> findBySenderUserIdOrReceiverUserId(Long senderId, Long receiverId);
}