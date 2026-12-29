import controllers.DigitalResourceController;
import controllers.ItemController;
import controllers.MemberController;
import controllers.StaffController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import views.DigitalResourceTab;
import views.ItemTab;
import views.MemberTab;
import views.StaffTab;
import controllers.BookingController;
import views.BookingTab;

/**
 * Main application for the Library System.
 *
 * @author Iliya Ahmadi Poorzadeh
 * @author Yasin Hadavand
 * @author Sepeher Eydi Dalir
 * @author Najmeh Alsadat Hashemizadeh Haghighi
 * @author Parsa Roustaei
 * 
 */
public class LibraryMain extends Application {
    @Override
    public void start(Stage stage) {
        ItemTab itemTab = new ItemTab();
        ItemController itemController = new ItemController(itemTab);

        MemberTab memberTab = new MemberTab();
        MemberController memberController = new MemberController(memberTab);

        StaffTab staffTab = new StaffTab();
        StaffController staffController = new StaffController(staffTab);

        DigitalResourceTab digitalResourceTab = new DigitalResourceTab();
        DigitalResourceController digitalResourceController =
                new DigitalResourceController(digitalResourceTab);


        BookingTab bookingTab = new BookingTab();
        BookingController bookingController = new BookingController(bookingTab);

        stage.setOnCloseRequest(e -> {
            itemController.saveQuietly();
            memberController.saveQuietly();
            staffController.saveQuietly();
            digitalResourceController.saveQuietly();
            bookingController.saveQuietly();
        });

        stage.setScene(
                new Scene(new TabPane(itemTab, memberTab, staffTab, digitalResourceTab, bookingTab), 860, 500));
        stage.setTitle("Library System");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
