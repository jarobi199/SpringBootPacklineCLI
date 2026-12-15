package io.packline.menu;

import io.packline.authentication.SessionContext;
import io.packline.enums.Role;
import io.packline.interfaces.IMenu;
import io.packline.service.UserService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class SettingsMenu implements IMenu {

    private final UserService userService;

    public SettingsMenu(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> changePassword();
                case 2 -> setBaseWeightLimit();
                case 3 -> setMaxResupplyGap();
                case 4 -> addUser();
                case 5 -> deleteUser();
            }
        }
        while (choice != 0);
    }

    public void deleteUser() {
        if(verifyAdmin()) {
            System.out.println("Enter the username of the user that you want to delete:");
            String username = InputHandler.getStringInput();

            if(SessionContext.getUser().getUsername().equals(username)) {
                System.out.println("You cannot delete yourself! Please enter a different username");
            }
            else
            {
                System.out.println("Are you sure you want to delete this user? (Y/N):");
                String answer = InputHandler.getStringInput();
                if("Y".equalsIgnoreCase(answer)) {
                    userService.deleteUser(username);
                }
            }
        }
    }

    public void addUser() {
        if(verifyAdmin()) {
            System.out.println("Enter your full name:");
            String fullName = InputHandler.getStringInput();
            System.out.println("Enter your username:");
            String username = InputHandler.getStringInput();
            System.out.println("Enter your password:");
            String password = InputHandler.getStringInput();
            System.out.println("Enter your role (ADMINISTRATOR, USER):");
            Role role = Role.valueOf(InputHandler.getStringInput().toUpperCase());

            if(userService.addUser(fullName, username, password, role)) {
                System.out.println("Your user has been added!");
            }
            else
            {
                System.out.println("This user already exists and cannot be added!");
            }
        }
    }

    public void setBaseWeightLimit() {
        System.out .println("Enter the base weight limit in grams:");
        int baseLimit = InputHandler.getIntegerInput();
        userService.setBaseWeightLimit(baseLimit);
    }

    public void setMaxResupplyGap() {
        System.out .println("Enter the max resupply gap in kilometers:");
        int maxSupplyGap = InputHandler.getIntegerInput();
        userService.setMaxResupplyGap(maxSupplyGap);
    }

    public void changePassword() {
        System.out.println("Enter your current password:");
        String currentPassword = InputHandler.getStringInput();
        System.out.println("Enter the new password:");
        String newPassword = InputHandler.getStringInput();
        System.out.println("Confirm the new password:");
        String confirmPassword = InputHandler.getStringInput();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("The passwords do not match. Your password was not changed.");
        }
        else
        {
            userService.changePassword(currentPassword, newPassword);
        }

    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] Change password");
        System.out.println("[2] Set base weight limit");
        System.out.println("[3] Set max resupply gap");
        if(verifyAdmin()) {
            System.out.println("[4] Add user");
            System.out.println("[5] Delete user");
        }
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

    private boolean verifyAdmin() {
        return Role.ADMINISTRATOR.equals(SessionContext.getUser().getRole());
    }
}
