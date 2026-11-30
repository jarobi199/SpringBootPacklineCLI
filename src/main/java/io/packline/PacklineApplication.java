package io.packline;

import io.packline.menu.MainMenu;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PacklineApplication implements CommandLineRunner {

    private final MainMenu mainMenu;

    public PacklineApplication(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
    }

    static void main(String[] args) {
        SpringApplication.run(PacklineApplication.class, args);
    }

    @Override
    public void run(String @NonNull ... args) {
        mainMenu.show();
    }

}
