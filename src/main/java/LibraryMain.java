import controllers.DigitalResourceController;
import controllers.ItemController;
import controllers.MemberController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import views.DigitalResourceTab;
import views.ItemTab;
import views.MemberTab;

/**
 * @author Iliya Ahmadi Poorzadeh
 */
public class LibraryMain extends Application {
    @Override
    public void start(Stage stage) {
        ItemTab itemTab = new ItemTab();
        ItemController itemController = new ItemController(itemTab);

        MemberTab memberTab = new MemberTab();
        MemberController memberController = new MemberController(memberTab);

        DigitalResourceTab digitalResourceTab = new DigitalResourceTab();
        DigitalResourceController digitalResourceController =
                new DigitalResourceController(digitalResourceTab);

        stage.setOnCloseRequest(e -> {
            itemController.saveQuietly();
            memberController.saveQuietly();
            digitalResourceController.saveQuietly();
        });

        stage.setScene(new Scene(new TabPane(itemTab, memberTab, digitalResourceTab), 860, 500));
        stage.setTitle("Library System");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
