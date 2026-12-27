import controllers.ItemController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import views.ItemTab;

/**
 * Main library file to run the app
 *
 * @author Iliya Ahmadi Poorzadeh
 */
public class LibraryMain extends Application {
  @Override
  public void start(Stage stage) {
    ItemTab tab = new ItemTab();
    new ItemController(tab);

    stage.setScene(new Scene(new TabPane(tab), 820, 480));
    stage.setTitle("Library System");
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
