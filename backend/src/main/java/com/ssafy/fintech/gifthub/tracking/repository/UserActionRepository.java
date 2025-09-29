package com.ssafy.fintech.gifthub.tracking.repository;

import com.ssafy.fintech.gifthub.tracking.entity.ActionType;
import com.ssafy.fintech.gifthub.tracking.entity.UserAction;
import com.ssafy.fintech.gifthub.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction, Long> {

    List<UserAction> findByUserAndTimestampAfterOrderByTimestampDesc(User user, LocalDateTime timestamp);

    List<UserAction> findByUserAndActionTypeAndTimestampAfterOrderByTimestampDesc(
            User user, ActionType actionType, LocalDateTime timestamp);

    @Query("SELECT ua FROM UserAction ua WHERE ua.user = :user " +
           "AND ua.timestamp >= :fromDate AND ua.timestamp <= :toDate " +
           "ORDER BY ua.timestamp DESC")
    List<UserAction> findUserActionsBetweenDates(@Param("user") User user,
                                                @Param("fromDate") LocalDateTime fromDate,
                                                @Param("toDate") LocalDateTime toDate);

    @Query("SELECT ua.actionType, COUNT(ua) FROM UserAction ua " +
           "WHERE ua.user = :user AND ua.timestamp >= :fromDate " +
           "GROUP BY ua.actionType")
    List<Object[]> countActionsByTypeForUser(@Param("user") User user,
                                           @Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT COUNT(ua) FROM UserAction ua " +
           "WHERE ua.sessionId = :sessionId AND ua.actionType = :actionType")
    Long countSessionActions(@Param("sessionId") String sessionId,
                           @Param("actionType") ActionType actionType);
}