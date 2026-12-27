package com.univ.yaounde.inf151.flexwallet.repository;

import com.univ.yaounde.inf151.flexwallet.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  @Query("SELECT t FROM Transaction t WHERE t.senderUser.id = :userId OR t.receiverUser.id = :userId ORDER BY t.createdAt DESC")
  List<Transaction> findByUserIdOrderByCreatedAtDesc(Long userId);

  @Query("SELECT t FROM Transaction t WHERE t.senderUser.id = :userId OR t.receiverUser.id = :userId")
  List<Transaction> findBySenderUserIdOrReceiverUserId(Long userId);
}