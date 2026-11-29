package io.packline.menu;

import io.packline.interfaces.IMenu;
import org.springframework.stereotype.Component;

@Component
public class GoodbyeMenu implements IMenu {

    @Override
    public void show() {
        System.out.println("Goodbye!");
    }

    @Override
    public void printOptions() {
        //No options
    }

}