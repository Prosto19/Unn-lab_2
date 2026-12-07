package UNN;
//Берем интерфейс из файла main.fxml - и показываем тута
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CpuApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/UNN/main.fxml")); //Берем из этого файла

        Scene scene = new Scene(loader.load());

        stage.setTitle("CPU Emulator");
        stage.setScene(scene);
        stage.show();
    }
}