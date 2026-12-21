package Func;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

public class Handle_Keyboard {

    public static void KeyEvents(Scene scene, Button button, MenuItem menuitem) {

        if (scene == null) return;

        // Handle button shortcuts
        if (button != null && button.getId() != null) {
            switch (button.getId()) {
                case "load_file_button":
                    scene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.L, KeyCombination.CONTROL_DOWN),
                        button::fire
                    );
                    break;
                case "analysis_button":
                    scene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.I, KeyCombination.CONTROL_DOWN),
                        button::fire
                    );
                    break;
            }
        }

        // Handle MenuItem shortcuts
        if (menuitem != null && menuitem.getId() != null) {
        	
            switch (menuitem.getId()) {
            
                case "screen_btn":
                	
                	scene.getAccelerators().put(
                		    new KeyCodeCombination(KeyCode.B , KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                		    () -> menuitem.fire()  
                	
                    );
                    
                    break;
            }
        }
    }
}
