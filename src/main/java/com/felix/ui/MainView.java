package com.felix.ui;

import com.felix.model.User;
import com.felix.model.event.*;
import com.felix.model.invite.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MainView {

    // ── people & groups ───────────────────────────────────────────────────────
    private static final User FELIX = new User("felix", "Felix");
    private static final User ANNA  = new User("anna",  "Anna");
    private static final User OMAR  = new User("omar",  "Omar");
    private static final User LINA  = new User("lina",  "Lina");
    private static final User SARA  = new User("sara",  "Sara");
    private static final FriendGroup BOARD_GAMES = new FriendGroup("Board game club")
            .add(new Friend(OMAR)).add(new Friend(LINA));
    private static final FriendGroup UNI_FRIENDS = new FriendGroup("Uni friends")
            .add(new Friend(ANNA)).add(BOARD_GAMES);

    // ── form controls ─────────────────────────────────────────────────────────
    private final TextField  titleField    = new TextField();
    private final DatePicker datePicker    = new DatePicker(LocalDate.now().plusDays(7));
    private final TextField  timeField     = new TextField("19:00");
    private final TextField  locationField = new TextField();
    private final CheckBox   annaBox       = new CheckBox("Anna");
    private final CheckBox   omarBox       = new CheckBox("Omar");
    private final CheckBox   linaBox       = new CheckBox("Lina");
    private final CheckBox   saraBox       = new CheckBox("Sara");
    private final CheckBox   boardGamesBox = new CheckBox("Board game club  (Omar, Lina)");
    private final CheckBox   uniFriendsBox = new CheckBox("Uni friends  (Anna, Omar, Lina)");
    private final Label      errorLabel    = new Label();

    // ── dashboard widgets ─────────────────────────────────────────────────────
    private final Label  dashTitle     = new Label();
    private final Label  stateBadge    = new Label();
    private final Label  infoLabel     = new Label();
    private final Button openBtn       = new Button("Open");
    private final Button confirmBtn    = new Button("Confirm");
    private final Button completeBtn   = new Button("Complete");
    private final Button cancelBtn     = new Button("Cancel");
    private final VBox   rsvpBox       = new VBox(8);
    private final Label  summaryLabel  = new Label();
    private final Label  placeholder   = new Label("Create an event to get started.");
    private final VBox   dashboardPane = new VBox(14);

    private Event event;

    // ── scene ─────────────────────────────────────────────────────────────────

    public Scene buildScene() {
        StackPane dashStack = new StackPane(placeholder, dashboardPane);
        dashStack.setStyle("-fx-background-color: white;");
        StackPane.setAlignment(placeholder, Pos.CENTER);
        placeholder.setStyle("-fx-text-fill: #9e9e9e; -fx-font-size: 14;");
        dashboardPane.setVisible(false);

        HBox root = new HBox(buildForm(), dashStack);
        HBox.setHgrow(dashStack, Priority.ALWAYS);
        return new Scene(root, 960, 580);
    }

    // ── left: create form ─────────────────────────────────────────────────────

    private VBox buildForm() {
        Label orgNote = new Label("Organizer: Felix");
        orgNote.setStyle("-fx-text-fill: #666;");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        addRow(grid, 0, "Title",    titleField);
        addRow(grid, 1, "Date",     datePicker);
        addRow(grid, 2, "Time",     timeField);
        addRow(grid, 3, "Location", locationField);
        locationField.setPromptText("optional");

        boardGamesBox.setOnAction(e -> {
            omarBox.setSelected(boardGamesBox.isSelected());
            linaBox.setSelected(boardGamesBox.isSelected());
        });
        uniFriendsBox.setOnAction(e -> {
            annaBox.setSelected(uniFriendsBox.isSelected());
            omarBox.setSelected(uniFriendsBox.isSelected());
            linaBox.setSelected(uniFriendsBox.isSelected());
        });

        Button createBtn = new Button("Create Event");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> createEvent());

        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-wrap-text: true;");
        errorLabel.setMaxWidth(240);

        VBox form = new VBox(12,
                bold("New Event", 16), orgNote, grid,
                bold("Invite", 13),
                annaBox, omarBox, linaBox, saraBox, boardGamesBox, uniFriendsBox,
                createBtn, errorLabel);
        form.setPadding(new Insets(20));
        form.setPrefWidth(280);
        form.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-width: 0 1 0 0;");
        return form;
    }

    private void addRow(GridPane g, int row, String text, Control field) {
        Label lbl = new Label(text);
        lbl.setMinWidth(60);
        g.add(lbl, 0, row);
        g.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        ((Region) field).setMaxWidth(Double.MAX_VALUE);
    }

    // ── right: dashboard ──────────────────────────────────────────────────────

    private void setupDashboard() {
        openBtn.setOnAction(e    -> { event.open();     refresh(); });
        confirmBtn.setOnAction(e -> { event.confirm();  refresh(); });
        completeBtn.setOnAction(e-> { event.complete(); refresh(); });
        cancelBtn.setOnAction(e  -> { event.cancel();   refresh(); });
        styleOutline(openBtn,     "#1976d2");
        styleOutline(confirmBtn,  "#388e3c");
        styleOutline(completeBtn, "#6a1b9a");
        styleOutline(cancelBtn,   "#c62828");

        HBox titleRow = new HBox(10, dashTitle, stateBadge);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        dashTitle.setFont(Font.font(null, FontWeight.BOLD, 20));

        infoLabel.setStyle("-fx-text-fill: #555;");
        summaryLabel.setStyle("-fx-text-fill: #555;");

        dashboardPane.getChildren().addAll(
                titleRow, infoLabel,
                new HBox(8, openBtn, confirmBtn, completeBtn, cancelBtn),
                new Separator(), rsvpBox, summaryLabel);
        dashboardPane.setPadding(new Insets(24));
    }

    // ── actions ───────────────────────────────────────────────────────────────

    private void createEvent() {
        errorLabel.setText("");
        LocalDateTime dt;
        try {
            LocalTime t = LocalTime.parse(timeField.getText().strip(),
                    DateTimeFormatter.ofPattern("H:mm"));
            dt = datePicker.getValue().atTime(t);
        } catch (Exception ex) {
            errorLabel.setText("Time must be HH:MM.");
            return;
        }

        Event.Builder b = Event.builder(titleField.getText(), dt, FELIX);
        if (!locationField.getText().isBlank()) b.location(locationField.getText());
        if (annaBox.isSelected())       b.invite(new Friend(ANNA));
        if (omarBox.isSelected())       b.invite(new Friend(OMAR));
        if (linaBox.isSelected())       b.invite(new Friend(LINA));
        if (saraBox.isSelected())       b.invite(new Friend(SARA));
        if (boardGamesBox.isSelected()) b.invite(BOARD_GAMES);
        if (uniFriendsBox.isSelected()) b.invite(UNI_FRIENDS);

        try {
            event = b.build();
        } catch (InvalidEventException ex) {
            errorLabel.setText(String.join("\n", ex.getProblems()));
            return;
        }

        if (dashboardPane.getChildren().isEmpty()) setupDashboard();
        placeholder.setVisible(false);
        dashboardPane.setVisible(true);
        refresh();
    }

    private void refresh() {
        String state = event.getStateName();
        dashTitle.setText(event.getTitle());

        String color = switch (state) {
            case "Open"      -> "#1976d2";
            case "Confirmed" -> "#388e3c";
            case "Cancelled" -> "#c62828";
            case "Completed" -> "#6a1b9a";
            default          -> "#9e9e9e";
        };
        stateBadge.setText(state);
        stateBadge.setStyle("-fx-background-color: " + color
                + "; -fx-text-fill: white; -fx-background-radius: 12; -fx-padding: 2 10;");

        String loc = event.getLocation().map(l -> "  ·  " + l).orElse("");
        infoLabel.setText(event.getDateTime()
                .format(DateTimeFormatter.ofPattern("EEE d MMM yyyy, HH:mm")) + loc);

        openBtn.setDisable(    !state.equals("Draft"));
        confirmBtn.setDisable( !state.equals("Open"));
        completeBtn.setDisable(!state.equals("Confirmed"));
        cancelBtn.setDisable(   state.equals("Cancelled") || state.equals("Completed"));

        rsvpBox.getChildren().clear();
        boolean canRsvp = state.equals("Open") || state.equals("Confirmed");
        if (event.getInvitees().isEmpty()) {
            rsvpBox.getChildren().add(new Label("No invitees."));
        } else {
            rsvpBox.getChildren().add(bold("RSVPs", 13));
            for (User u : event.getInvitees()) {
                rsvpBox.getChildren().add(buildRsvpRow(u, canRsvp));
            }
        }

        int going   = event.getInviteesWith(RsvpStatus.GOING).size();
        int pending = event.getPendingInvitees().size();
        summaryLabel.setText("Attending: " + event.getAttendeeCount()
                + "  (organizer + " + going + " going)"
                + "    ·    Pending: " + pending);
    }

    private HBox buildRsvpRow(User user, boolean enabled) {
        Label name = new Label(user.displayName());
        name.setMinWidth(80);
        RsvpStatus current = event.getResponse(user).orElse(null);
        HBox row = new HBox(8, name,
                rsvpBtn("Going",    RsvpStatus.GOING,    current, "#388e3c", user, enabled),
                rsvpBtn("Maybe",    RsvpStatus.MAYBE,    current, "#f57c00", user, enabled),
                rsvpBtn("Can't go", RsvpStatus.CANT_GO,  current, "#c62828", user, enabled));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Button rsvpBtn(String label, RsvpStatus status, RsvpStatus current,
                            String color, User user, boolean enabled) {
        Button btn = new Button(label);
        if (status == current) {
            btn.setStyle("-fx-background-color: " + color
                    + "; -fx-text-fill: white; -fx-background-radius: 4; -fx-padding: 2 10;");
        } else {
            styleOutline(btn, color);
        }
        btn.setDisable(!enabled);
        btn.setOnAction(e -> { event.rsvp(user, status); refresh(); });
        return btn;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private static Label bold(String text, int size) {
        Label l = new Label(text);
        l.setFont(Font.font(null, FontWeight.BOLD, size));
        return l;
    }

    private static void styleOutline(Button btn, String color) {
        btn.setStyle("-fx-border-color: " + color + "; -fx-text-fill: " + color
                   + "; -fx-background-color: transparent; -fx-border-radius: 4; -fx-padding: 2 10;");
    }
}
