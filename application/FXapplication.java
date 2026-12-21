package application;
import controllers.Controller ;


import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FXapplication extends Application {
	
	private Image icon = new Image ("assets/icon.png") ;
	private boolean full_screen = false ;
	public static Scene scene ;
	public static Stage stage ;
	

	// just launch the app 
	public static void launchApp ( String [] args ) {
		Application.launch(args);
	}
	
	@Override
	public void start(Stage stage) throws Exception {
		// TODO Auto-generated method stub
	
		Parent root = FXMLLoader.load( getClass().getResource("Main.fxml" ) ) ;
		this.stage = stage ;
		this.scene = new Scene (root) ;
		
		this.stage.getIcons().add( icon );
		this.stage.setScene(scene) ;
		this.stage.show();
		this.stage.setMaximized(true);
			
	}
	
	


}
