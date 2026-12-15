package com.repaso.endpoints;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Repaso 01: GET, POST, PUT, DELETE y paso de parámetros.
 * Los datos se guardan en memoria para no depender de una base de datos.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public UserController() {
        save("Ana", "ana@mail.com");
        save("Luis", "luis@mail.com");
        save("Marta", "marta@mail.com");
    }

    // GET /api/users            -> todos
    // GET /api/users?name=an    -> filtra por nombre (@RequestParam opcional)
    @GetMapping
    public List<User> list(@RequestParam(required = false) String name,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        return users.values().stream()
                .filter(u -> name == null || u.name().toLowerCase().contains(name.toLowerCase()))
                .sorted((a, b) -> a.id().compareTo(b.id()))
                .skip((long) page * size)
                .limit(size)
                .toList();
    }

    // GET /api/users/1  -> @PathVariable
    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable Long id) {
        User user = users.get(id);
        return user == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(user);
    }

    // POST /api/users  + body JSON -> @RequestBody, responde 201
    @PostMapping
    public ResponseEntity<User> create(@RequestBody UserDTO dto) {
        User created = save(dto.name(), dto.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/users/1 + body JSON -> @PathVariable (qué) + @RequestBody (datos nuevos)
    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody UserDTO dto) {
        if (!users.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        User updated = new User(id, dto.name(), dto.email());
        users.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/users/1 -> 204 sin cuerpo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return users.remove(id) == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.noContent().build();
    }

    // GET /api/users/me  con cabecera X-User-Id -> @RequestHeader
    @GetMapping("/me")
    public ResponseEntity<User> me(@RequestHeader("X-User-Id") Long userId) {
        User user = users.get(userId);
        return user == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(user);
    }

    private User save(String name, String email) {
        User user = new User(sequence.incrementAndGet(), name, email);
        users.put(user.id(), user);
        return user;
    }
}
