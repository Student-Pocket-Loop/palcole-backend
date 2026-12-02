package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Integer> {

  boolean existsByTransaction_TransactionIdAndReviewer_UserId(
      Integer transactionId, Integer reviewerId);

  List<ReviewEntity> findAllByReviewee_UserIdAndDeletedAtIsNullOrderByCreatedAtDescReviewIdDesc(
      Integer revieweeId);
}
