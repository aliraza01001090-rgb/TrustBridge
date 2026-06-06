package com.trustbridge.trustbridge.ui;

import com.trustbridge.trustbridge.core.DonationSystem;
import com.trustbridge.trustbridge.models.Campaign;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DashboardController {
    private DonationSystem system;
    private VBox campaignContainer;
    private MainApp mainApp;

    public DashboardController(DonationSystem system, VBox campaignContainer, MainApp mainApp) {
        this.system = system;
        this.campaignContainer = campaignContainer;
        this.mainApp = mainApp;
    }

    public void loadCampaignCards() {
        campaignContainer.getChildren().clear();

        for (Campaign campaign : system.getCampaigns()) {
            HBox cardShell = new HBox(22);
            cardShell.getStyleClass().add("recipient-card");
            cardShell.setPadding(new Insets(20));
            cardShell.setAlignment(Pos.CENTER_LEFT);
            cardShell.setEffect(new DropShadow(8, Color.rgb(0, 0, 0, 0.2)));

            // Absolute Stream Path Image Layout Processor Block
            StackPane imageContainer = new StackPane();
            imageContainer.setPrefSize(110, 110);
            imageContainer.setMinSize(110, 110);
            imageContainer.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 16px;");

            ImageView thumbView = new ImageView();
            try {
                java.net.URL url = getClass().getResource(campaign.getImageResourcePath());
                if (url != null) {
                    Image img = new Image(url.toExternalForm());
                    thumbView.setImage(img);
                    thumbView.setFitWidth(110);
                    thumbView.setFitHeight(110);
                    thumbView.setPreserveRatio(false);

                    javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(110, 110);
                    clip.setArcWidth(16);
                    clip.setArcHeight(16);
                    thumbView.setClip(clip);
                } else {
                    System.out.println("Resource path target missing: " + campaign.getImageResourcePath());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            imageContainer.getChildren().add(thumbView);

            VBox contextDetailsBox = new VBox(10);
            HBox.setHgrow(contextDetailsBox, Priority.ALWAYS);

            HBox titleRow = new HBox(12); titleRow.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(campaign.getTitle()); name.getStyleClass().add("card-name");
            Label cause = new Label("• " + campaign.getDescription()); cause.getStyleClass().add("card-cause");

            Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

            Label trustBadge = new Label("Trust Score: " + campaign.calculateTrustScore() + "%");
            trustBadge.getStyleClass().addAll("status-pill", "score-high");
            Label tierBadge = new Label(campaign.getVerificationTierLevelString());
            tierBadge.getStyleClass().addAll("status-pill", "level-badge");

            titleRow.getChildren().addAll(name, cause, spacer, tierBadge, trustBadge);

            Label longBio = new Label(campaign.getExpandedLongDescriptionTextBioPayload());
            longBio.getStyleClass().add("card-details"); longBio.setWrapText(true);

            ProgressBar pb = new ProgressBar(campaign.getProgress()); pb.setMaxWidth(Double.MAX_VALUE);

            HBox controlsBar = new HBox(12); controlsBar.setAlignment(Pos.CENTER_LEFT);
            TextField amountInput = new TextField(); amountInput.setPromptText("Value ($)"); amountInput.setPrefWidth(110);
            Button supportBtn = new Button("Deploy Capital Support"); supportBtn.getStyleClass().add("action-btn");
            Button initChatBtn = new Button("💬 Secure Message Stream"); initChatBtn.getStyleClass().add("action-btn-secondary");

            Label valuesSummary = new Label(String.format("$%,.0f funded of $%,.0f target", campaign.getCurrentAmount("USD", 1.0), campaign.getTargetAmount("USD", 1.0)));
            valuesSummary.getStyleClass().add("card-stats");

            controlsBar.getChildren().addAll(amountInput, supportBtn, initChatBtn, valuesSummary);
            contextDetailsBox.getChildren().addAll(titleRow, longBio, pb, controlsBar);

            cardShell.getChildren().addAll(imageContainer, contextDetailsBox);
            campaignContainer.getChildren().add(cardShell);

            supportBtn.setOnAction(e -> {
                try {
                    double inputVal = Double.parseDouble(amountInput.getText().trim());
                    if (inputVal > 0) {
                        launchSecureCheckoutModalOverlay(campaign, inputVal);
                    }
                } catch (Exception ex) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Enter standard numeral value limits.", ButtonType.OK);
                    a.showAndWait();
                }
            });

            initChatBtn.setOnAction(e -> mainApp.showDedicatedInstantChatWindowHUD(campaign));
        }
    }

    private void launchSecureCheckoutModalOverlay(Campaign targetCampaign, double pledgeValue) {
        Stage modalStage = new Stage();
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle("TrustBridge Core Secure Gateway Payment Module");

        GridPane layoutGrid = new GridPane();
        layoutGrid.getStyleClass().add("checkout-modal-container");
        layoutGrid.setPadding(new Insets(25));
        layoutGrid.setHgap(15);
        layoutGrid.setVgap(12);

        Label billingHeader = new Label("1. Personal & Contact Parameters Statement");
        billingHeader.getStyleClass().add("checkout-section-header");
        layoutGrid.add(billingHeader, 0, 0, 2, 1);

        TextField txtFirst = new TextField(); txtFirst.setPromptText("First Name");
        TextField txtLast = new TextField(); txtLast.setPromptText("Last Name");
        layoutGrid.add(new Label("Donor Name:"), 0, 1);
        HBox nameRow = new HBox(10, txtFirst, txtLast); layoutGrid.add(nameRow, 1, 1);

        TextField txtStreet = new TextField(); txtStreet.setPromptText("Street Address & Unit Number");
        layoutGrid.add(new Label("Street:"), 0, 2); layoutGrid.add(txtStreet, 1, 2);

        TextField txtCity = new TextField(); txtCity.setPromptText("City");
        TextField txtProvince = new TextField(); txtProvince.setPromptText("Province / State");
        layoutGrid.add(new Label("Region:"), 0, 3);
        HBox regionRow = new HBox(10, txtCity, txtProvince); layoutGrid.add(regionRow, 1, 3);

        TextField txtZip = new TextField(); txtZip.setPromptText("Zip / Postal Code");
        TextField txtCountry = new TextField(); txtCountry.setPromptText("Country");
        layoutGrid.add(new Label("Location:"), 0, 4);
        HBox locationRow = new HBox(10, txtZip, txtCountry); layoutGrid.add(locationRow, 1, 4);

        TextField txtEmail = new TextField(); txtEmail.setPromptText("donor@network.com");
        TextField txtPhone = new TextField(); txtPhone.setPromptText("+92 300 1234567");
        layoutGrid.add(new Label("Communications:"), 0, 5);
        HBox commsRow = new HBox(10, txtEmail, txtPhone); layoutGrid.add(commsRow, 1, 5);

        Label financialHeader = new Label("2. Credit / Debit Financial Gateway Allocation");
        financialHeader.getStyleClass().add("checkout-section-header");
        layoutGrid.add(financialHeader, 0, 6, 2, 1);

        TextField txtCardNumber = new TextField(); txtCardNumber.setPromptText("4242 •••• •••• 4242"); txtCardNumber.setPrefWidth(220);
        layoutGrid.add(new Label("Card Number:"), 0, 7); layoutGrid.add(txtCardNumber, 1, 7);

        TextField txtExpiry = new TextField(); txtExpiry.setPromptText("MM / YY"); txtExpiry.setPrefWidth(90);
        TextField txtCvv = new TextField(); txtCvv.setPromptText("CVV"); txtCvv.setPrefWidth(70);
        layoutGrid.add(new Label("Security Attributes:"), 0, 8);
        HBox cardMetaRow = new HBox(10, txtExpiry, txtCvv); layoutGrid.add(cardMetaRow, 1, 8);

        Button processBtn = new Button("Authorize Gateway Transfer of $" + String.format("%,.0f", pledgeValue));
        processBtn.getStyleClass().add("action-btn"); processBtn.setMaxWidth(Double.MAX_VALUE);
        layoutGrid.add(processBtn, 1, 9);

        processBtn.setOnAction(e -> {
            if (!txtFirst.getText().trim().isEmpty() && !txtLast.getText().trim().isEmpty() &&
                    !txtStreet.getText().trim().isEmpty() && !txtCity.getText().trim().isEmpty() &&
                    !txtProvince.getText().trim().isEmpty() && !txtZip.getText().trim().isEmpty() &&
                    !txtCountry.getText().trim().isEmpty() && !txtEmail.getText().trim().isEmpty() &&
                    !txtPhone.getText().trim().isEmpty() && txtCardNumber.getText().trim().length() >= 12 &&
                    !txtExpiry.getText().trim().isEmpty() && txtCvv.getText().trim().length() >= 3) {

                targetCampaign.addDonation(pledgeValue);
                mainApp.logSuccessfulDonorContributionValue(pledgeValue);

                modalStage.close();
                loadCampaignCards();
            } else {
                Alert errorAlert = new Alert(Alert.AlertType.WARNING, "All personal checkout attributes and card credentials fields must be completely filled out accurately.", ButtonType.OK);
                errorAlert.showAndWait();
            }
        });

        Scene modalSceneContext = new Scene(layoutGrid, 520, 500);
        modalSceneContext.getStylesheets().add(getClass().getResource("/com/trustbridge/trustbridge/css/style.css").toExternalForm());
        modalStage.setScene(modalSceneContext);
        modalStage.initOwner(campaignContainer.getScene().getWindow());
        modalStage.showAndWait();
    }
}