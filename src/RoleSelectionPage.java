package asuHelloWorldJavaFX;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Set;

/**
 * <p> RoleSelectionPage Class </p>
 * 
 * <p> Description: This class represents the role selection page where users can choose a role such as Admin, Student, or Instructor.</p>
 * 
 * <p> Copyright: Group 39 © 2024 </p>
 * 
 * @author Group 39
 * 
 * @version 1.00        2024-10-10 Initial version for role selection functionality in JavaFX
 */
public class RoleSelectionPage {

    private Stage primaryStage;

    private final String storedRoles; // the user's own roles, e.g. "STUDENT,INSTRUCTOR,"

    /**
     * @param storedRoles the comma-separated roles saved on this user's account.
     *                    Only these roles are offered, so a user cannot pick a role
     *                    (such as Admin) that an administrator never granted.
     */
    public RoleSelectionPage(Stage primaryStage, String storedRoles) {
        this.primaryStage = primaryStage;
        this.storedRoles = storedRoles;
    }

    public void show() {
        Set<String> roles = RoleAccess.parse(storedRoles);

        if (roles.isEmpty()) {
            showError("No role assigned", "Your account has no role yet. Ask an administrator to assign one.");
            new LoginPage(primaryStage).show();
            return;
        }
        if (roles.size() == 1) {
            // Single role: no choice to make, route straight to it
            handleRoleSelection(roles.iterator().next());
            return;
        }

        VBox roleLayout = new VBox(10);
        roleLayout.setPadding(new Insets(20));
        roleLayout.setAlignment(Pos.CENTER);
        roleLayout.setStyle("-fx-background-color: #FFFFFF;");

        Label appNameLabel = new Label("BLOOM");
        appNameLabel.setStyle("-fx-font-size: 24px;");

        ComboBox<String> roleDropdown = new ComboBox<>();
        roleDropdown.getItems().addAll(roles); // only the roles this user holds
        roleDropdown.setValue(roles.iterator().next());

        Button selectRoleButton = new Button("Select Role");
        selectRoleButton.setOnAction(e -> handleRoleSelection(roleDropdown.getValue()));

        roleLayout.getChildren().addAll(appNameLabel, roleDropdown, selectRoleButton);

        Scene roleScene = new Scene(roleLayout, 600, 400);
        primaryStage.setScene(roleScene);
        primaryStage.setTitle("Role Selection");
        primaryStage.show();
    }

    private void handleRoleSelection(String role) {
        // Re-check on the server side of the UI: never trust the dropdown value alone
        if (!RoleAccess.canEnter(storedRoles, role)) {
            showError("Access denied", "You do not have the " + role + " role.");
            return;
        }
        if (RoleAccess.ADMIN.equalsIgnoreCase(role)) {
            new AdminDashboard(primaryStage).show();
        } else {
            new UserDashboard(primaryStage).show();
        }
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Role Selection");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}