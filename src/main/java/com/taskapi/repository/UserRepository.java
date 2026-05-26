package com.taskapi.repository;

import com.taskapi.model.User;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {
    private final Map<String, User> store = new HashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public User save(User user) {
        if (user.getId() == null) user.setId(idSeq.getAndIncrement());
        store.put(user.getUsername(), user);
        return user;
    }
    public Optional<User> findByUsername(String username) { return Optional.ofNullable(store.get(username)); }
    public boolean existsByUsername(String username) { return store.containsKey(username); }
}
