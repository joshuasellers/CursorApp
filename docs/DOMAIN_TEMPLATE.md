# Domain Template Guide

This guide shows you how to quickly add a new domain to the application. We'll use a **User** domain as an example.

## Step-by-Step Guide

### 1. Create the Entity

Create `backend/src/main/java/com/cursorapp/model/User.java`:

```java
package com.cursorapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String name;
    
    @Column
    private String phoneNumber;
}
```

### 2. Create the Repository

Create `backend/src/main/java/com/cursorapp/repository/UserRepository.java`:

```java
package com.cursorapp.repository;

import com.cursorapp.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends BaseRepository<User> {
    Optional<User> findByEmail(String email);
}
```

### 3. Create DTOs

Create `backend/src/main/java/com/cursorapp/dto/request/UserRequest.java`:

```java
package com.cursorapp.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    private String phoneNumber;
}
```

Create `backend/src/main/java/com/cursorapp/dto/response/UserResponse.java`:

```java
package com.cursorapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private String phoneNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 4. Create the Mapper

Create `backend/src/main/java/com/cursorapp/mapper/UserMapper.java`:

```java
package com.cursorapp.mapper;

import com.cursorapp.dto.request.UserRequest;
import com.cursorapp.dto.response.UserResponse;
import com.cursorapp.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    
    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getPhoneNumber(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
    
    public User toEntity(UserRequest request) {
        if (request == null) return null;
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPhoneNumber(request.getPhoneNumber());
        return user;
    }
}
```

### 5. Create the Service

Create `backend/src/main/java/com/cursorapp/service/UserService.java`:

```java
package com.cursorapp.service;

import com.cursorapp.exception.ResourceNotFoundException;
import com.cursorapp.model.User;
import com.cursorapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements BaseService<User> {
    
    private final UserRepository repository;
    
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public User create(User entity) {
        return repository.save(entity);
    }
    
    @Override
    public List<User> findAll() {
        return repository.findAll();
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }
    
    @Override
    public User getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
    
    @Override
    public User update(Long id, User entity) {
        User existing = getById(id);
        existing.setEmail(entity.getEmail());
        existing.setName(entity.getName());
        existing.setPhoneNumber(entity.getPhoneNumber());
        return repository.save(existing);
    }
    
    @Override
    public void delete(Long id) {
        User user = getById(id);
        repository.delete(user);
    }
    
    @Override
    public boolean exists(Long id) {
        return repository.existsById(id);
    }
    
    // Domain-specific methods
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email);
    }
}
```

### 6. Create the Controller

Create `backend/src/main/java/com/cursorapp/api/rest/UserController.java`:

```java
package com.cursorapp.api.rest;

import com.cursorapp.dto.request.UserRequest;
import com.cursorapp.dto.response.ApiResponse;
import com.cursorapp.dto.response.UserResponse;
import com.cursorapp.mapper.UserMapper;
import com.cursorapp.model.User;
import com.cursorapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody UserRequest request) {
        User user = userMapper.toEntity(request);
        User created = userService.create(user);
        UserResponse response = userMapper.toResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "User created successfully"));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAll() {
        List<UserResponse> users = userService.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        UserResponse response = userMapper.toResponse(user);
        return ResponseEntity.ok(ApiResponse.success(response, "User retrieved successfully"));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        User user = userMapper.toEntity(request);
        User updated = userService.update(id, user);
        UserResponse response = userMapper.toResponse(updated);
        return ResponseEntity.ok(ApiResponse.success(response, "User updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }
}
```

### 7. Create Frontend Components (Optional)

You can use the generic components:

```jsx
import { useData } from '../hooks/useData';
import DataList from '../components/common/DataList';
import DataForm from '../components/common/DataForm';
import DataView from '../components/common/DataView';

function UsersPage() {
  const { items, loading, error, create, update, remove, select, selectedItem } = useData('users');
  
  const fields = [
    { name: 'email', label: 'Email', type: 'email', required: true },
    { name: 'name', label: 'Name', type: 'text', required: true },
    { name: 'phoneNumber', label: 'Phone', type: 'text' },
  ];
  
  return (
    <div>
      <DataForm
        fields={fields}
        onSubmit={create}
        submitLabel="Create User"
      />
      <DataList
        items={items}
        renderItem={(user) => (
          <div>
            <strong>{user.name}</strong> - {user.email}
          </div>
        )}
        onItemClick={select}
        onItemDelete={remove}
      />
      {selectedItem && (
        <DataView
          data={selectedItem}
          fields={fields}
          onClose={() => select(null)}
        />
      )}
    </div>
  );
}
```

## Quick Checklist

- [ ] Entity extends `BaseEntity`
- [ ] Repository extends `BaseRepository<T>`
- [ ] Service implements `BaseService<T>`
- [ ] Controller uses `ApiResponse<T>` wrapper
- [ ] DTOs have validation annotations
- [ ] Mapper converts between Entity and DTOs
- [ ] Global exception handler catches errors
- [ ] Tests written for service and controller

## Time Estimate

Following this template, you can add a new domain in **15-30 minutes**:
- Entity + Repository: 5 minutes
- DTOs + Mapper: 5 minutes
- Service: 5 minutes
- Controller: 5 minutes
- Frontend (optional): 10 minutes

