package com.oskott.oskottbackend.pushup;

import com.oskott.oskottbackend.user.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PushupEntryRepository extends JpaRepository<PushupEntry, Long> {

    Optional<PushupEntry> findByUserAndEntryDate(User user, LocalDate entryDate);

    List<PushupEntry> findByUserOrderByEntryDateAsc(User user);

    @Query("select coalesce(sum(e.amount), 0) from PushupEntry e where e.user = :user")
    long sumAmountByUser(@Param("user") User user);

    @Query(
            "select e.user.id as userId, coalesce(sum(e.amount), 0) as total "
                    + "from PushupEntry e group by e.user.id")
    List<UserTotal> findTotalsByUser();

    interface UserTotal {
        Long getUserId();

        long getTotal();
    }
}
