package com.repaso.endpoints;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
    public User get(@PathVariable Long id) {
        User user = users.get(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return user;
    }

    // POST /api/users  + body JSON -> @RequestBody, responde 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody UserDTO dto) {
        return save(dto.name(), dto.email());
    }

    // PUT /api/users/1 + body JSON -> @PathVariable (qué) + @RequestBody (datos nuevos)
    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody UserDTO dto) {
        if (!users.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        User updated = new User(id, dto.name(), dto.email());
        users.put(id, updated);
        return updated;
    }

    // DELETE /api/users/1 -> 204 sin cuerpo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (users.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    // GET /api/users/me  con cabecera X-User-Id -> @RequestHeader
    @GetMapping("/me")
    public User me(@RequestHeader("X-User-Id") Long userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return user;
    }

    private User save(String name, String email) {
        User user = new User(sequence.incrementAndGet(), name, email);
        users.put(user.id(), user);
        return user;
    }
}
