
package UNN;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class Controller {

    @FXML private ListView<String> commandList;
    @FXML private TextField commandInput;
    @FXML private Label registers;
    @FXML private TextArea memory;
    @FXML private TextArea statsArea;
    @FXML private TextArea output;
    @FXML private Label status;
    @FXML private ComboBox<String> registerFilter;

    private CPU cpu = new CPU();
    private int position = 0;

    private ObservableList<String> commands = FXCollections.observableArrayList(
            "init 10 20",
            "init 11 25",
            "init 12 5",
            "ld a 10",
            "ld b 11",
            "ld c 12",
            "add",
            "print",
            "mv a d",
            "mv b c",
            "div",
            "print"
    );

    @FXML
    private void initialize() { //Метод который запускается в начале
        commandList.setItems(commands); //передаем список

        registerFilter.getItems().addAll("a", "b", "c", "d");
        registerFilter.setValue("a");
        registerFilter.setOnAction(e -> showStatistics());

        showRegisters();
        showMemory();
        showStatistics();
    }


    @FXML
    private void step() { //пробегаемся по командам
        if (position >= commands.size()) {
            status.setText("Программа завершена");
            return;
        }

        String text = commands.get(position);
        Comand c = new Comand(text);

        cpu.exec(c);

        commandList.getSelectionModel().select(position);
        commandList.scrollTo(position);
        position++;

        if (c.getName().equals("print")) {
            output.appendText(
                    cpu.getRegister("a") + " " +
                            cpu.getRegister("b") + " " +
                            cpu.getRegister("c") + " " +
                            cpu.getRegister("d") + "\n"
            );
        }

        status.setText("Выполнено: " + text);
        showRegisters();
        showMemory();
    }


    @FXML
    private void reset() { //сбрасываем команды
        cpu = new CPU();
        position = 0;

        output.clear();
        commandList.getSelectionModel().clearSelection();

        showRegisters();
        showMemory();
        status.setText("Сброс выполнен");
    }

    private void showRegisters() { //показать регистры
        registers.setText(
                "a = " + cpu.getRegister("a") +
                        "   b = " + cpu.getRegister("b") +
                        "   c = " + cpu.getRegister("c") +
                        "   d = " + cpu.getRegister("d")
        );
    }

    private void showMemory() { //показать память
        StringBuilder text = new StringBuilder();

        for (int i = 0; i < 1024; i++) {
            text.append(i).append(" = ")
                    .append(cpu.getMemory(i)).append("\n");
        }

        memory.setText(text.toString());
    }


    @FXML
    private void addCommand() { //команды процесора
        String text = commandInput.getText().trim();

        if (text.isEmpty()) {
            return;
        }

        commands.add(text);
        commandInput.clear();

        reset();
        showStatistics();
    }


    @FXML
    private void removeCommand() { //удалить команлы
        int i = commandList.getSelectionModel().getSelectedIndex();

        if (i < 0)
            return;

        commands.remove(i);
        reset();
        showStatistics();
    }

    @FXML
    private void moveUp() {
        int i = commandList.getSelectionModel().getSelectedIndex();

        if (i <= 0)
            return;

        Collections.swap(commands, i, i - 1);
        reset();
    }

    @FXML
    private void moveDown() {
        int i = commandList.getSelectionModel().getSelectedIndex();

        if (i < 0 || i >= commands.size() - 1)
            return;

        Collections.swap(commands, i, i + 1);
        reset();
    }


    private Program makeProgram() { //превращает наш список команд из интерфейса в объект Program
        Program p = new Program();

        for (String text : commands) {
            p.add(new Comand(text));
        }

        return p;
    }



    @FXML
    private void showStatistics() {
        if (commands.isEmpty()) {
            statsArea.setText("Программа пустая");
            return;
        }

        Program p = makeProgram();
        String r = registerFilter.getValue();

        String text = "Самая частая: " + p.mostPopularInstruction() + "\n"
                + "По частоте: " + p.sortedInstructions() + "\n"
                + "Диапазон адресов: " + p.getMemoryAddressRange() + "\n"
                + "Группировка:\n";

        var groups = p.groupCommands();

        for (String name : groups.keySet()) {
            text += name + ": " + groups.get(name).size() + "\n";
        }

        text += "Команды регистра " + r + ":\n";

        for (Comand c : p.findbyRegister(r)) {
            text += c.get_text() + "\n";
        }

        statsArea.setText(text);
    }
    
    };

