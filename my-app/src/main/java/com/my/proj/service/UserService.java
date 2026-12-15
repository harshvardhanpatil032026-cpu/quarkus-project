package com.my.proj.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jboss.logging.Logger;

import com.my.proj.dto.DateOfBirth;
import com.my.proj.entity.User;
import com.my.proj.exception.EmailAlreadyExistsException;
import com.my.proj.exception.InvalidCredentialsException;
import com.my.proj.exception.UserNotFoundException;
import com.my.proj.repository.UserRepository;
import com.my.proj.repository.UserRoleRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserService {

    private static final Logger LOG = Logger.getLogger(UserService.class);

    private static final String EMAIL = "email";
    private static final int MAX_AGE_YEARS = 120;

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public UserService(UserRepository userRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.listAll();
    }

    public User getUserById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    /**
     * Finds the user registered with this email. The lookup is case-insensitive: the email is
     * trimmed and lower-cased the same way {@link #createUser} stores it.
     *
     * @throws IllegalArgumentException if the email is blank
     * @throws UserNotFoundException if no user has this email
     */
    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        String normalised = email.trim().toLowerCase(Locale.ROOT);
        String domain = normalised.substring(normalised.indexOf('@') + 1);
        User user = userRepository.find(EMAIL, normalised).firstResult();
        if (user == null) {
            throw new UserNotFoundException(normalised);
        }
        return user;
    }

    public User createUser(String name, String email, String password) {
        return createUser(name, email, password, null);
    }

    @Transactional
    public User createUser(String name, String email, String password, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        LocalDate dob = parseDateOfBirth(dateOfBirth);
        email = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.count(EMAIL, email) > 0) {
            throw new EmailAlreadyExistsException(email);
        }
        User user = new User();
        user.setDateOfBirth(dob);
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        // Salted, adaptive bcrypt hash; the plain-text password is never stored or logged.
        user.setPasswordHash(PasswordHashing.hash(password));
        userRepository.persist(user);
        return user;
    }

    /**
     * Replaces the user's password hash once the current password is confirmed. Runs in one
     * transaction: the managed entity's new hash is flushed on commit, or not at all.
     *
     * @throws IllegalArgumentException if a field is blank or the new password equals the current one
     * @throws InvalidCredentialsException if the email is unknown, the user has no stored hash, or
     *         the current password is wrong (the same exception for all three)
     */
    @Transactional
    public void resetPassword(String email, String currentPassword, String newPassword) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException("Current password cannot be null or empty");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("New password cannot be null or empty");
        }
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }

        User user = userRepository.find(EMAIL, email.trim().toLowerCase(Locale.ROOT)).firstResult();
        // A missing user or hash still costs one bcrypt check, so timing reveals nothing.
        boolean matches = PasswordHashing.matches(currentPassword, user == null ? null : user.getPasswordHash());
        if (user == null || !matches) {
            throw InvalidCredentialsException.forPasswordReset();
        }
        user.setPasswordHash(PasswordHashing.hash(newPassword));
    }

    /** Sets, changes or (with null) clears the phone of the user with this id. The format is validated at the API. */
    @Transactional
    public User updatePhone(Long id, String phone) {
        User user = getUserById(id);
        user.setPhone(phone);
        return user;
    }

    /**
     * Changes the user's name and/or email. A null argument leaves that field unchanged; the name
     * is expected trimmed and the email normalised (see UpdateUserRequest).
     *
     * @throws UserNotFoundException if no user has {@code email}
     * @throws EmailAlreadyExistsException if {@code newEmail} belongs to another user
     */
    @Transactional
    public User updateUser(String email, String newName, String newEmail) {
        return updateUser(email, newName, newEmail, null);
    }

    /**
     * As above. {@code dateOfBirth} null leaves the date of birth unchanged, an empty string
     * removes it, otherwise it is validated and stored.
     *
     * @throws IllegalArgumentException if the date of birth is malformed, in the future or over 120 years ago
     */
    @Transactional
    public User updateUser(String email, String newName, String newEmail, String dateOfBirth) {
        User user = getUserByEmail(email);
        LocalDate dob = parseDateOfBirth(dateOfBirth);
        if (newEmail != null && !newEmail.equals(user.getEmail())) {
            if (userRepository.count(EMAIL, newEmail) > 0) {
                throw new EmailAlreadyExistsException(newEmail);
            }
            user.setEmail(newEmail);
        }
        if (newName != null) {
            user.setName(newName);
        }
        if (dateOfBirth != null) {
            user.setDateOfBirth(dob);
        }
        return user;
    }

    /**
     * Parses and validates a dd/mm/yyyy date of birth. Null or blank gives null (none).
     *
     * @throws IllegalArgumentException if malformed, in the future, or more than 120 years ago
     */
    LocalDate parseDateOfBirth(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        LocalDate dob = DateOfBirth.parse(text.strip());
        LocalDate today = LocalDate.now(Clock.systemDefaultZone());
        if (dob.isAfter(today)) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        if (dob.isBefore(today.minusYears(MAX_AGE_YEARS))) {
            throw new IllegalArgumentException(
                    "Date of birth is too far in the past: users cannot be older than " + MAX_AGE_YEARS + " years.");
        }
        return dob;
    }

    /**
     * Replaces the password of the user with this email once the current password is confirmed.
     * Every rule is checked here, so a refusal lists all the broken rules at once. Rules that need
     * the user's details are checked only after the current password is confirmed, so nothing
     * about the account is revealed to a caller who does not know it.
     *
     * @throws IllegalArgumentException listing every broken rule (400)
     * @throws InvalidCredentialsException if the user is unknown or the current password is wrong (401)
     */
    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.isBlank()) {
            List<String> problems = new ArrayList<>();
            problems.add("currentPassword is required");
            problems.addAll(PasswordPolicy.formatProblems(newPassword));
            throw new IllegalArgumentException(String.join("; ", problems));
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("newPassword is required");
        }

        User user = email == null ? null : userRepository.find(EMAIL, email.trim().toLowerCase(Locale.ROOT)).firstResult();
        // A missing user or hash still costs one bcrypt check, so timing reveals nothing.
        boolean matches = PasswordHashing.matches(currentPassword, user == null ? null : user.getPasswordHash());
        if (user == null || !matches) {
            throw InvalidCredentialsException.forPasswordReset();
        }

        List<String> problems = PasswordPolicy.problems(newPassword, currentPassword, user.getEmail(), user.getName());
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", problems));
        }

        user.setPasswordHash(PasswordHashing.hash(newPassword));
        // Log the user id only: never the password or its hash.
        LOG.infof("Password changed for user %s", user.id);
    }

    @Transactional
    public void deleteUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        String normalised = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.find(EMAIL, normalised).firstResult();
        if (user == null) {
            throw new UserNotFoundException(normalised);
        }
        // Role grants reference the user, so they go first.
        userRoleRepository.deleteForUser(user.id);
        userRepository.delete(user);
    }
}
