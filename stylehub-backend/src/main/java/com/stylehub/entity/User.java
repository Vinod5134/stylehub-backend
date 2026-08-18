package com.stylehub.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.stylehub.enums.Gender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Data
@Entity
@Table(name = "USERS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq_generator")
	@SequenceGenerator(name = "user_seq_generator", sequenceName = "USER_SEQ", allocationSize = 1)
	@Column(name = "USER_ID")
	private Long id;

	@Column(name = "FIRST_NAME", nullable = false, length = 50)
	private String firstName;

	@Column(name = "LAST_NAME", nullable = false, length = 50)
	private String lastName;

	@Column(name = "EMAIL", nullable = false, unique = true, length = 100)
	private String email;

	@Column(name = "PASSWORD", nullable = false)
	private String password;

	@Column(name = "PHONE_NUMBER", nullable = false, unique = true, length = 15)
	private String phoneNumber;

	@Enumerated(EnumType.STRING)
	@Column(name = "GENDER", nullable = false)
	private Gender gender;

	@Column(name = "DATE_OF_BIRTH")
	private LocalDate dateOfBirth;

	@Column(name = "ENABLED", nullable = false)
	@Builder.Default
	private Boolean enabled = true;

	@Column(name = "EMAIL_VERIFIED", nullable = false)
	@Builder.Default
	private Boolean emailVerified = false;

	@Column(name = "ACCOUNT_NON_LOCKED", nullable = false)
	@Builder.Default
	private Boolean accountNonLocked = true;

	@Column(name = "ACCOUNT_NON_EXPIRED", nullable = false)
	@Builder.Default
	private Boolean accountNonExpired = true;

	@Column(name = "CREDENTIALS_NON_EXPIRED", nullable = false)
	@Builder.Default
	private Boolean credentialsNonExpired = true;

	@Column(name = "VERIFICATION_TOKEN", length = 255)
	private String verificationToken;

	@Column(name = "VERIFICATION_TOKEN_EXPIRY")
	private LocalDateTime verificationTokenExpiry;

	@Column(name = "RESET_TOKEN", length = 255)
	private String resetToken;

	@Column(name = "RESET_TOKEN_EXPIRY")
	private LocalDateTime resetTokenExpiry;

	@CreationTimestamp
	@Column(name = "CREATED_AT", nullable = false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	@Column(name = "UPDATED_AT" ,nullable = false)
	private LocalDateTime updatedAt;

	@ManyToOne
	@JoinColumn(name = "ROLE_ID", nullable = false)
	private Role role;

	@OneToMany(mappedBy = "user")
	private List<Address> addresses;
	 
}