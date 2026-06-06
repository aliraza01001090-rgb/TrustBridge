package com.trustbridge.trustbridge.ui;

import com.trustbridge.trustbridge.core.DonationSystem;
import com.trustbridge.trustbridge.models.Campaign;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class MainApp {
    private DonationSystem system;
    private Stage stage;
    private BorderPane mainLayoutRoot;
    private VBox centerContentArea;

    private String activeUserAccountName = "Ali Raza";
    private String currentSecurityRoleType = "Donor";
    private double personalCapitalVolumeDonated = 0.0;

    public void startApp(Stage primaryStage) {
        this.stage = primaryStage;
        this.system = new DonationSystem();
        showAuthGatewayScreen();
    }

    public void showAuthGatewayScreen() {
        VBox container = new VBox(20);
        container.getStyleClass().add("login-container");
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(50));

        Label logo = new Label("🤝 TrustBridge");
        logo.getStyleClass().add("login-logo");

        Label sub = new Label("Institutional Open Crowdfunding Terminal");
        sub.getStyleClass().add("login-subtitle");

        TextField nameIn = new TextField(); nameIn.setPromptText("Enter Full Name"); nameIn.setMaxWidth(280);
        PasswordField passIn = new PasswordField(); passIn.setPromptText("Security Token Pass"); passIn.setMaxWidth(280);

        HBox optionsBar = new HBox(20); optionsBar.setAlignment(Pos.CENTER);
        ToggleGroup grp = new ToggleGroup();
        RadioButton rb1 = new RadioButton("Access as Donor"); rb1.setToggleGroup(grp); rb1.setSelected(true);
        RadioButton rb2 = new RadioButton("Access as Recipient"); rb2.setToggleGroup(grp);
        optionsBar.getChildren().addAll(rb1, rb2);

        Button loginBtn = new Button("Initialize Workspace Terminal");
        loginBtn.getStyleClass().add("action-btn"); loginBtn.setMaxWidth(280);

        container.getChildren().addAll(logo, sub, nameIn, passIn, optionsBar, loginBtn);

        loginBtn.setOnAction(e -> {
            if (!nameIn.getText().trim().isEmpty() && passIn.getText().length() >= 4) {
                this.activeUserAccountName = nameIn.getText().trim();
                this.currentSecurityRoleType = rb1.isSelected() ? "Donor" : "Recipient";
                showMainPlatformDashboard();
            }
        });

        Scene sc = new Scene(container, 480, 540);
        sc.getStylesheets().add(getClass().getResource("/com/trustbridge/trustbridge/css/style.css").toExternalForm());
        stage.setScene(sc);
        stage.show();
    }

    public void showMainPlatformDashboard() {
        mainLayoutRoot = new BorderPane();

        VBox sidebar = new VBox(15);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(35, 15, 35, 15));
        sidebar.setPrefWidth(250);

        Label title = new Label("🤝 TrustBridge");
        title.getStyleClass().add("logo");
        title.setPadding(new Insets(0, 0, 15, 0));

        Button navFeed = new Button("📋 View Requests Feed"); navFeed.getStyleClass().addAll("nav-btn", "active-nav");
        Button navCreate = new Button("➕ Create Request Node"); navCreate.getStyleClass().add("nav-btn");
        Button navProfile = new Button("👤 My Account Profile"); navProfile.getStyleClass().add("nav-btn");
        Button logout = new Button("Disconnect"); logout.getStyleClass().add("logout-button"); logout.setMaxWidth(Double.MAX_VALUE);

        // Sidebar Profile Avatar Integration Widget
        VBox profileBox = new VBox(8);
        profileBox.getStyleClass().add("profile-card-container");
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(12));

        ImageView avatarView = new ImageView();
        try {
            java.net.URL avatarUrl = getClass().getResource("/com/trustbridge/trustbridge/images/avatar.jpg");
            if (avatarUrl != null) {
                avatarView.setImage(new Image(avatarUrl.toExternalForm()));
            }
            avatarView.setFitWidth(60);
            avatarView.setFitHeight(60);
            avatarView.setClip(new Circle(30, 30, 30));
        } catch (Exception ex) {
            System.out.println("Profile avatar resource unresolvable.");
        }
        Label sideUserLabel = new Label(activeUserAccountName);
        sideUserLabel.getStyleClass().add("session-user");
        profileBox.getChildren().addAll(avatarView, sideUserLabel);

        sidebar.getChildren().addAll(title, profileBox, navFeed, navCreate, navProfile, new Region(), logout);
        VBox.setVgrow(sidebar.getChildren().get(5), Priority.ALWAYS);
        mainLayoutRoot.setLeft(sidebar);

        centerContentArea = new VBox(25);
        centerContentArea.getStyleClass().add("main-content");
        centerContentArea.setPadding(new Insets(35));

        ScrollPane scroller = new ScrollPane(centerContentArea);
        scroller.setFitToWidth(true);
        scroller.getStyleClass().add("transparent-scroll");
        mainLayoutRoot.setCenter(scroller);

        navFeed.setOnAction(e -> { removeActiveState(navFeed, navCreate, navProfile); navFeed.getStyleClass().add("active-nav"); renderRequestsFeedPage(); });
        navCreate.setOnAction(e -> { removeActiveState(navFeed, navCreate, navProfile); navCreate.getStyleClass().add("active-nav"); renderCreateCampaignFormPage(); });
        navProfile.setOnAction(e -> { removeActiveState(navFeed, navCreate, navProfile); navProfile.getStyleClass().add("active-nav"); renderMyAccountProfilePage(); });
        logout.setOnAction(e -> showAuthGatewayScreen());

        renderRequestsFeedPage();

        Scene sc = new Scene(mainLayoutRoot, 1200, 750);
        sc.getStylesheets().add(getClass().getResource("/com/trustbridge/trustbridge/css/style.css").toExternalForm());
        stage.setScene(sc);
        stage.setTitle("TrustBridge Core Platform Infrastructure");
    }

    private void removeActiveState(Button... btns) {
        for (Button b : btns) b.getStyleClass().remove("active-nav");
    }

    public void renderRequestsFeedPage() {
        centerContentArea.getChildren().clear();
        Label header = new Label("Active Peer-to-Peer Support Requests");
        header.getStyleClass().add("header-title");

        VBox containerStackList = new VBox(20);
        centerContentArea.getChildren().addAll(header, containerStackList);

        DashboardController ctrl = new DashboardController(system, containerStackList, this);
        ctrl.loadCampaignCards();
    }

    public void renderCreateCampaignFormPage() {
        centerContentArea.getChildren().clear();

        // 🔒 Recipient Profile Node Creation Restriction Enforcement
        if (currentSecurityRoleType.equalsIgnoreCase("Recipient")) {
            VBox accessDeniedCard = new VBox(15);
            accessDeniedCard.getStyleClass().add("denied-alert-card");
            accessDeniedCard.setAlignment(Pos.CENTER_LEFT);

            Label deniedTitle = new Label("🛡️ Access Denied. Verification Required.");
            deniedTitle.getStyleClass().add("denied-title");

            Label deniedDesc = new Label("Hello " + activeUserAccountName + ", your account session is registered under the Recipient profile tier. "
                    + "To prevent platform fraud, verify systemic compliance, and coordinate internal data tracking, self-provisioning open funding requests is restricted. "
                    + "Only vetted administrators can issue open capital lines. Please contact an authorized TrustBridge verification agent to attest your documents and launch your campaign node manually.");
            deniedDesc.getStyleClass().add("denied-desc");
            deniedDesc.setWrapText(true);

            accessDeniedCard.getChildren().addAll(deniedTitle, deniedDesc);
            centerContentArea.getChildren().add(accessDeniedCard);
            return;
        }

        Label header = new Label("Publish Your Personal Funding Request Node");
        header.getStyleClass().add("header-title");

        VBox formCard = new VBox(15);
        formCard.getStyleClass().add("form-panel-card");

        Label labelName = new Label("Recipient/Applicant Full Name Signature Identification:"); labelName.getStyleClass().add("form-label");
        TextField fieldName = new TextField(); fieldName.setText(activeUserAccountName); fieldName.setEditable(false);

        Label labelCause = new Label("Initiative Summary Objective Title:"); labelCause.getStyleClass().add("form-label");
        TextField fieldCause = new TextField(); fieldCause.setPromptText("e.g., Higher Education Sponsoring / Urgent Medical Backing");

        Label labelTarget = new Label("Target Capital Limit Budget Bounds Required (USD):"); labelTarget.getStyleClass().add("form-label");
        TextField fieldTarget = new TextField(); fieldTarget.setPromptText("Enter numeric value (e.g. 5000)");

        Label labelBio = new Label("Detailed Case Disclosure Statement & Verification Logs Context:"); labelBio.getStyleClass().add("form-label");
        TextArea fieldBio = new TextArea(); fieldBio.setPromptText("Describe the absolute necessity and contextual parameters of your case file transparently...");
        fieldBio.setPrefHeight(100);

        Button submitBtn = new Button("Broadcast Request Node to Network Live Feed");
        submitBtn.getStyleClass().add("action-btn");

        formCard.getChildren().addAll(labelName, fieldName, labelCause, fieldCause, labelTarget, fieldTarget, labelBio, fieldBio, submitBtn);
        centerContentArea.getChildren().addAll(header, formCard);

        submitBtn.setOnAction(e -> {
            try {
                String cause = fieldCause.getText().trim();
                double target = Double.parseDouble(fieldTarget.getText().trim());
                String bio = fieldBio.getText().trim();

                if (!cause.isEmpty() && target > 0 && !bio.isEmpty()) {
                    Campaign newCampaign = new Campaign(activeUserAccountName, cause, target, 0, 1, false, "Standard Member Node", bio, "/com/trustbridge/trustbridge/images/medical.jpg");
                    system.registerNewCampaignInstanceNode(newCampaign);
                    renderRequestsFeedPage();
                }
            } catch (Exception ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Verify budget fields possess valid numeric formatting entries.", ButtonType.OK);
                a.showAndWait();
            }
        });
    }

    public void renderMyAccountProfilePage() {
        centerContentArea.getChildren().clear();
        Label header = new Label("My Secure Platform Identity Dashboard");
        header.getStyleClass().add("header-title");

        VBox card = new VBox(12); card.getStyleClass().add("profile-panel-card");
        Label l1 = new Label("Account Identity: " + activeUserAccountName); l1.getStyleClass().add("profile-title");
        Label l2 = new Label("Assigned Authorization Role Module: " + currentSecurityRoleType); l2.getStyleClass().add("profile-meta-text");

        card.getChildren().addAll(l1, l2);

        if (currentSecurityRoleType.equalsIgnoreCase("Donor")) {
            Label statsLabel = new Label(String.format("Total Capital Contributions Logged: $%,.2f USD", personalCapitalVolumeDonated));
            statsLabel.getStyleClass().add("session-stats");
            card.getChildren().add(statsLabel);
        } else {
            Label levelTag = new Label("Ecosystem Standing Level: Silver Track Base Certified Recipient Node");
            levelTag.setStyle("-fx-text-fill: #c084fc; -fx-font-weight: bold;");
            Label trustTag = new Label("Ecosystem Integrity Score: 96% Baseline Operational Capacity Compliant");
            trustTag.getStyleClass().add("session-stats");
            card.getChildren().addAll(levelTag, trustTag);
        }

        centerContentArea.getChildren().addAll(header, card);
    }

    public void showDedicatedInstantChatWindowHUD(Campaign recipientCampaignTargetInstance) {
        centerContentArea.getChildren().clear();
        Label header = new Label("Secure Stream Channel ➔ Chatting with " + recipientCampaignTargetInstance.getTitle());
        header.getStyleClass().add("header-title");

        VBox boxWrapper = new VBox(15); boxWrapper.getStyleClass().add("chat-window-box");
        VBox dialogueStackArea = new VBox(12);
        dialogueStackArea.setPadding(new Insets(10));

        ScrollPane dialogueScroller = new ScrollPane(dialogueStackArea);
        dialogueScroller.setFitToWidth(true); dialogueScroller.setPrefHeight(350);
        dialogueScroller.getStyleClass().add("transparent-scroll");

        Label greeting = new Label(recipientCampaignTargetInstance.getTitle() + ": Hello! Thank you for reviewing my verification logs context. Let me know if you have any questions.");
        greeting.getStyleClass().add("chat-bubble-incoming");
        greeting.setWrapText(true);
        greeting.maxWidthProperty().bind(dialogueScroller.widthProperty().subtract(40));
        dialogueStackArea.getChildren().add(greeting);

        HBox controlInputRowBar = new HBox(10);
        TextField messageField = new TextField(); messageField.setPromptText("Write entry message securely..."); HBox.setHgrow(messageField, Priority.ALWAYS);
        Button sendActionBtn = new Button("Dispatch Message"); sendActionBtn.getStyleClass().add("action-btn");
        Button backBtn = new Button("Return to Feed"); backBtn.getStyleClass().add("action-btn-secondary");

        controlInputRowBar.getChildren().addAll(messageField, sendActionBtn, backBtn);
        boxWrapper.getChildren().addAll(dialogueScroller, controlInputRowBar);
        centerContentArea.getChildren().addAll(header, boxWrapper);

        backBtn.setOnAction(e -> renderRequestsFeedPage());

        Runnable dispatchProcess = () -> {
            String clientMessageText = messageField.getText().trim();
            if (!clientMessageText.isEmpty()) {
                Label outBubble = new Label(activeUserAccountName + ": " + clientMessageText);
                outBubble.getStyleClass().add("chat-bubble-outgoing");
                outBubble.setWrapText(true);
                outBubble.maxWidthProperty().bind(dialogueScroller.widthProperty().subtract(40));
                dialogueStackArea.getChildren().add(outBubble);
                messageField.clear();
                dialogueScroller.setVvalue(1.0);

                final String lowerMsg = clientMessageText.toLowerCase();
                final String responseText;

                if (lowerMsg.contains("hello") || lowerMsg.contains("how are you")) {
                    responseText = "Hello! I am doing fine, thank you for reaching out to review my profile line.";
                } else if (lowerMsg.contains("what work you do") || lowerMsg.contains("what work")) {
                    responseText = "I work as an apprentice developer and parts coordinator to manage family livelihoods here while completing my tracks.";
                } else if (lowerMsg.contains("why should i trust you") || lowerMsg.contains("trust")) {
                    responseText = "My case is genuine. Here are my documents. Every file is officially attested and logged transparently into the framework.";
                } else {
                    responseText = "Thank you for the message. My case files are completely transparent and verified under the ledger framework constraints.";
                }

                new Thread(() -> {
                    try { Thread.sleep(600); } catch (Exception ex) { }
                    Platform.runLater(() -> {
                        Label incBubble = new Label(recipientCampaignTargetInstance.getTitle() + ": " + responseText);
                        incBubble.getStyleClass().add("chat-bubble-incoming");
                        incBubble.setWrapText(true);
                        incBubble.maxWidthProperty().bind(dialogueScroller.widthProperty().subtract(40));
                        dialogueStackArea.getChildren().add(incBubble);
                        dialogueScroller.setVvalue(1.0);
                    });
                }).start();
            }
        };

        sendActionBtn.setOnAction(e -> dispatchProcess.run());
        messageField.setOnAction(e -> dispatchProcess.run());
    }

    public void logSuccessfulDonorContributionValue(double val) { this.personalCapitalVolumeDonated += val; }
}