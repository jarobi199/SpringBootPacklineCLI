package io.packline.menu;

import io.packline.enums.Role;
import io.packline.interfaces.IMenu;
import io.packline.service.AuthenticationService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class AuthenticateMenu implements IMenu {

    private final AuthenticationService authenticationService;

    public AuthenticateMenu(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public void show() {
        boolean authenticated = false;

        while (!authenticated) {
            System.out.println("Please enter your username:");
            String username = InputHandler.getStringInput();
            System.out.println("Please enter your password:");
            String password = InputHandler.getStringInput();
            authenticated = authenticationService.authenticate(username, password);
            if (authenticated) {
                System.out.println("You have successfully logged in with the username: " + username + "!");
            } else {
                System.out.println("Invalid username or password!\n");
            }
        }
    }

    @Override
    public void printOptions() {
        //No options
    }

    public void initialize() {
        authenticationService.initializeUser("Dan Stucky", "dstucky", "password", Role.ADMINISTRATOR);
    }

    public void automaticLogin() {
        authenticationService.authenticate("dstucky", "password");
    }

}
