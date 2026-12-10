package io.packline.service;

import io.packline.authentication.PasswordEncryptor;
import io.packline.authentication.SessionContext;
import io.packline.enums.Role;
import io.packline.model.User;
import io.packline.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void saveUser(User user) {
        userRepository.save(user);
    }

    public void changePassword(String newPassword) {
        String encodedPassword = PasswordEncryptor.encrypt(newPassword);
        SessionContext.getUser().setPassword(encodedPassword);
        userRepository.save(SessionContext.getUser());
        System.out.println("Your password has been changed!");
    }

    public void addUser(String fullName, String username, String password, Role role) {
        User user = new User(fullName, username, PasswordEncryptor.encrypt(password), role);
        userRepository.save(user);
    }

    public void deleteUser(String username) {
        Optional<User> toDelete = userRepository.findByUsername(username);
        toDelete.ifPresent(user -> {
            userRepository.delete(user);
            System.out.println("User " + username + " has been deleted!");
        });
    }

    public void setBaseWeightLimit(int baseLimit) {
        SessionContext.getUser().setBaseWeightLimitGrams(baseLimit);
        userRepository.save(SessionContext.getUser());
        System.out.println("The base weight limit in grams has been set to " + baseLimit + ".");
    }

    public void setMaxResupplyGap(int maxSupplyGap) {
        SessionContext.getUser().setMaxResupplyGapKm(maxSupplyGap);
        userRepository.save(SessionContext.getUser());
        System.out.println("The maximum resupply gap in kilometers has been set to " + maxSupplyGap + ".");
    }

}
