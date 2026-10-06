package psp.taskmanager;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class TaskManagerController {

    /** Folder where the output of every launched process is saved. */
    private static final Path LOG_DIR = Path.of("logs");

    // ---------- Tab 1: my processes ----------
    @FXML private TextField commandField;
    @FXML private TableView<ManagedProcess> processTable;
    @FXML private TableColumn<ManagedProcess, Long> pidColumn;
    @FXML private TableColumn<ManagedProcess, String> commandColumn;
    @FXML private TableColumn<ManagedProcess, String> startColumn;
    @FXML private TableColumn<ManagedProcess, String> statusColumn;
    @FXML private TableColumn<ManagedProcess, String> exitCodeColumn;
    @FXML private Label logLabel;
    @FXML private TextArea logArea;

    // ---------- Tab 2: system processes ----------
    @FXML private TextField filterField;
    @FXML private CheckBox autoRefreshCheck;
    @FXML private TableView<ProcessHandle> systemTable;
    @FXML private TableColumn<ProcessHandle, Long> sysPidColumn;
    @FXML private TableColumn<ProcessHandle, String> sysParentColumn;
    @FXML private TableColumn<ProcessHandle, String> sysUserColumn;
    @FXML private TableColumn<ProcessHandle, String> sysCommandColumn;
    @FXML private Label systemInfoLabel;

    private final ObservableList<ManagedProcess> processes = FXCollections.observableArrayList();
    private final ObservableList<ProcessHandle> systemProcesses = FXCollections.observableArrayList();

    // TODO 1.5: a ScheduledService that refreshes the system processes every 2 seconds

    // TODO 2.4: a LogTailService that follows the log of the selected process

    @FXML
    private void initialize() {
        pidColumn.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPid()));
        commandColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCommand()));
        startColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getStartTime()));
        statusColumn.setCellValueFactory(d -> d.getValue().statusProperty());
        exitCodeColumn.setCellValueFactory(d -> d.getValue().exitCodeProperty());
        processTable.setItems(processes);

        // TODO 1.1: the table must show SystemProcess objects, not ProcessHandle objects.
        //           The cell value factories only read the fields of the record.
        sysPidColumn.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().pid()));
        sysParentColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().parent().map(p -> String.valueOf(p.pid())).orElse("-")));
        sysUserColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().info().user().orElse("?")));
        sysCommandColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(commandOf(d.getValue())));
        systemTable.setItems(systemProcesses);

        // TODO 1.5: start the service when autoRefreshCheck is selected and stop it when it is not

        // TODO 2.4: when the selected process changes, follow its log.
        //           When the service reads new text, add it at the end of logArea.
    }

    // =====================================================================
    // Level 1: launch processes
    // =====================================================================

    @FXML
    private void onLaunch() {
        String text = commandField.getText().trim();
        if (text.isEmpty()) {
            showWarning("Type a command first.");
            return;
        }

        try {
            // 1. Each process writes its output (stdout + stderr) into its own log file
            Files.createDirectories(LOG_DIR);
            Path logFile = Files.createTempFile(LOG_DIR, "process-", ".log");

            // 2. Program and arguments must be separate strings
            ProcessBuilder pb = new ProcessBuilder(CommandLine.split(text));
            pb.redirectOutput(logFile.toFile());
            pb.redirectErrorStream(true);

            // 3. Launch it and add it to the table
            Process process = pb.start();
            ManagedProcess item = new ManagedProcess(process, text, logFile);
            processes.add(item);
            processTable.getSelectionModel().select(item);
            commandField.clear();

            // Level 3 (optional): update the row automatically when the process ends.
            // onExit() runs the action in another thread, so runLater() sends the change
            // to the JavaFX thread, the only one allowed to modify the window.
            process.onExit().thenAccept(p ->
                    Platform.runLater(() -> item.markFinished(p.exitValue())));

        } catch (IOException e) {
            showError("Cannot launch \"" + text + "\":\n" + e.getMessage());
        }
    }

    // =====================================================================
    // Level 2: control processes
    // =====================================================================

    @FXML
    private void onStop() {
        ManagedProcess item = getSelectedRunning();
        if (item != null) {
            item.getProcess().destroy();
        }
    }

    @FXML
    private void onForceKill() {
        ManagedProcess item = getSelectedRunning();
        if (item != null) {
            item.getProcess().destroyForcibly();
        }
    }

    @FXML
    private void onRefresh() {
        for (ManagedProcess item : processes) {
            Process process = item.getProcess();
            if (!item.isFinished() && !process.isAlive()) {
                item.markFinished(process.exitValue());
            }
        }
    }

    // TODO 2.1: remove this method and its button (the log will update itself)
    @FXML
    private void onShowLog() {
        ManagedProcess item = processTable.getSelectionModel().getSelectedItem();
        if (item == null) {
            showWarning("Select a process first.");
            return;
        }

        try {
            // new String(...) replaces invalid characters instead of throwing an exception
            byte[] bytes = Files.readAllBytes(item.getLogFile());
            logArea.setText(new String(bytes, Charset.defaultCharset()));
            logArea.positionCaret(logArea.getLength()); // scroll to the end
            logLabel.setText("Log of PID " + item.getPid() + " (" + item.getLogFile().toAbsolutePath() + "):");
        } catch (IOException e) {
            showError("Cannot read the log file:\n" + e.getMessage());
        }
    }

    @FXML
    private void onRemoveFinished() {
        onRefresh();
        processes.removeIf(ManagedProcess::isFinished);
        logArea.clear();
        logLabel.setText("Log of the selected process:");
    }

    /**
     * Called when the user closes the window (see TaskManagerApp).
     * Call event.consume() to keep the window open.
     */
    public void onCloseRequest(WindowEvent event, Stage stage) {
        // TODO 3 (optional): orderly shutdown with a ShutdownTask and a progress window

        List<ManagedProcess> running = processes.stream()
                .filter(item -> item.getProcess().isAlive())
                .toList();
        if (running.isEmpty()) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "There are " + running.size() + " processes still running. Stop them before closing?",
                ButtonType.YES, ButtonType.NO);
        alert.setHeaderText("Running processes");
        alert.showAndWait()
                .filter(answer -> answer == ButtonType.YES)
                .ifPresent(answer -> running.forEach(item -> item.getProcess().destroy()));
    }

    /** Called by JavaFX when the application ends (see TaskManagerApp.stop()). */
    public void dispose() {
        // TODO 2.5: stop the background services
    }

    // =====================================================================
    // System processes
    // =====================================================================

    @FXML
    private void onRefreshSystem() {
        // TODO 1.2: take the snapshot in a Task (SystemProcess.snapshot()) that runs in a background
        //           thread. Read the filter in the JavaFX thread, before the task starts.
        // TODO 1.3: while it runs, show "Loading...". Then show the result (TODO 1.4).
        // TODO 1.4: keep the selected process selected and show "N processes found. Updated at HH:mm:ss."
        String filter = filterField.getText().trim().toLowerCase();

        List<ProcessHandle> found = ProcessHandle.allProcesses()
                .filter(p -> commandOf(p).toLowerCase().contains(filter))
                .sorted(Comparator.comparingLong(ProcessHandle::pid))
                .toList();

        systemProcesses.setAll(found);
        systemInfoLabel.setText(found.size() + " processes found.");
    }

    @FXML
    private void onKillSystem() {
        ProcessHandle handle = systemTable.getSelectionModel().getSelectedItem();
        if (handle == null) {
            showWarning("Select a process first.");
            return;
        }
        if (handle.pid() == ProcessHandle.current().pid()) {
            showWarning("This is the task manager itself!");
            return;
        }

        // TODO 1.6: the table shows a snapshot. Get the ProcessHandle again with ProcessHandle.of()
        //           and check that it still exists and has the same command.

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Kill process " + handle.pid() + "?\n" + commandOf(handle),
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Kill process");
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        // destroy() returns false if the OS does not allow it (for example, a process of another user)
        if (!handle.destroy()) {
            showError("The process " + handle.pid() + " could not be killed.\n"
                    + "It may belong to another user or have already finished.");
        }
        onRefreshSystem();
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Returns the selected process if it is running. Otherwise shows a warning and returns null. */
    private ManagedProcess getSelectedRunning() {
        ManagedProcess item = processTable.getSelectionModel().getSelectedItem();
        if (item == null) {
            showWarning("Select a process first.");
            return null;
        }
        if (!item.getProcess().isAlive()) {
            showWarning("The process " + item.getPid() + " has already finished.");
            return null;
        }
        return item;
    }

    private static String commandOf(ProcessHandle handle) {
        return handle.info().command().orElse("");
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
