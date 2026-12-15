package io.packline.service;

import io.packline.authentication.PasswordEncryptor;
import io.packline.authentication.SessionContext;
import io.packline.enums.Role;
import io.packline.model.User;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import io.packline.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final TripRepository tripRepository;
    private final GearItemRepository gearItemRepository;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository,  TripRepository tripRepository,  GearItemRepository gearItemRepository) {
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
        this.gearItemRepository = gearItemRepository;
    }

    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void changePassword(String currentPassword, String newPassword) {
        User user = SessionContext.getUser();

        if (!PasswordEncryptor.authenticate(currentPassword, user.getPassword())) {
            System.out.println("Your current password is incorrect. Your password was not changed.");
        }
        else if (newPassword.equals(currentPassword)) {
            System.out.println("The new password must be different from your current password.");
        }
        else
        {
            user.setPassword(PasswordEncryptor.encrypt(newPassword));
            userRepository.save(user);
            System.out.println("Your password has been changed!");
        }
    }

    public boolean addUser(String fullName, String username, String password, Role role) {
        boolean result = false;
        if(userRepository.findByUsername(username).isEmpty()) {
            User user = new User(fullName, username, PasswordEncryptor.encrypt(password), role);
            userRepository.save(user);
            result = true;
        }

        return result;
    }

    public void deleteUser(String username) {
        Optional<User> toDelete = userRepository.findByUsername(username);

        if(toDelete.isPresent()) {
            User user = toDelete.get();
            tripRepository.deleteAll(tripRepository.findByUserId(user.getId()));
            gearItemRepository.deleteAll(gearItemRepository.findByUserId(user.getId()));
            userRepository.delete(user);
            System.out.println("User " + username + " has been deleted!");
        }
        else
        {
            System.out.println("User not found!");
        }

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
