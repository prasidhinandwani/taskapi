package com.taskapi.repository;

import com.taskapi.model.Task;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TaskRepository {
    private final Map<Long, Task> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public Task save(Task task) {
        if (task.getId() == null) task.setId(idSeq.getAndIncrement());
        store.put(task.getId(), task); return task;
    }
    public Optional<Task> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    public List<Task> findAll() { return new ArrayList<>(store.values()); }
    public List<Task> findByOwnerUsername(String username) {
        return store.values().stream().filter(t -> username.equals(t.getOwnerUsername())).collect(Collectors.toList());
    }
    public void deleteById(Long id) { store.remove(id); }
    public boolean existsById(Long id) { return store.containsKey(id); }
}
