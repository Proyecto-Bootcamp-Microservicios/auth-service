package com.bootcamp.ntt.auth_service.entity;

import com.bootcamp.ntt.auth_service.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class AuthUser {

  @Id
  private String id;

  @Indexed(unique = true)
  @Field("username")
  private String username;

  @Field("password")
  private String password;

  @Indexed(unique = true)
  @Field("email")
  private String email;

  @Field("role")
  private UserRole role;

  @Field("active")
  private boolean active;

  @Field("status")
  private String status;

  @Field("created_at")
  private Instant createdAt;

  @Field("updated_at")
  private Instant updatedAt;
}
