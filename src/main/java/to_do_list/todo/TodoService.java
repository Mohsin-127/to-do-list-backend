package to_do_list.todo;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import to_do_list.common.ResourceNotFoundException;
import to_do_list.todo.dto.TodoRequest;
import to_do_list.todo.dto.TodoResponse;
import to_do_list.user.UserContext;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todos;
    private final UserContext userContext;

    public List<TodoResponse> findAll(Boolean completed, Priority priority, String query) {
        return todos.findByUserIdOrderByCreatedAtDesc(userContext.currentUserId()).stream()
                .filter(todo -> completed == null || todo.isCompleted() == completed)
                .filter(todo -> priority == null || todo.getPriority() == priority)
                .filter(todo -> matchesQuery(todo, query))
                .map(TodoResponse::from)
                .toList();
    }

    @Transactional
    public TodoResponse create(TodoRequest request) {
        Todo todo = new Todo();
        apply(todo, request);
        todo.setUser(userContext.currentUser());
        return TodoResponse.from(todos.save(todo));
    }

    @Transactional
    public TodoResponse update(Long id, TodoRequest request) {
        Todo todo = findOwned(id);
        apply(todo, request);
        return TodoResponse.from(todo);
    }

    @Transactional
    public TodoResponse toggle(Long id) {
        Todo todo = findOwned(id);
        todo.setCompleted(!todo.isCompleted());
        return TodoResponse.from(todo);
    }

    @Transactional
    public void delete(Long id) {
        todos.delete(findOwned(id));
    }

    private Todo findOwned(Long id) {
        return todos.findByIdAndUserId(id, userContext.currentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Todo " + id + " was not found"));
    }

    private void apply(Todo todo, TodoRequest request) {
        todo.setTitle(request.title().trim());
        todo.setDescription(request.description());
        if (request.completed() != null) {
            todo.setCompleted(request.completed());
        }
        if (request.priority() != null) {
            todo.setPriority(request.priority());
        }
        todo.setDueDate(request.dueDate());
    }

    private boolean matchesQuery(Todo todo, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        return todo.getTitle().toLowerCase().contains(query.trim().toLowerCase());
    }
}
