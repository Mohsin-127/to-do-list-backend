package to_do_list.todo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Todo> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndCompleted(Long userId, boolean completed);
}
