package br.prandini.cosmomatrix.controller;

import br.prandini.cosmomatrix.model.*;
import br.prandini.cosmomatrix.service.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    
    @FXML private Label statusLabel;
    @FXML private TabPane mainTabPane;
    
    @FXML private VBox spacexContainer;
    @FXML private Label spacexStatusLabel;
    
    @FXML private VBox apodContainer;
    @FXML private Label apodStatusLabel;
    
    @FXML private FlowPane marsPhotosContainer;
    @FXML private ComboBox<String> roverComboBox;
    @FXML private TextField solTextField;
    @FXML private Label marsStatusLabel;
    
    @FXML private VBox cnsaContainer;
    @FXML private Label cnsaStatusLabel;
    
    @FXML private VBox dashboardContainer;
    @FXML private Label dashboardStatusLabel;
    
    @FXML private VBox neoContainer;
    @FXML private Label neoStatusLabel;
    
    @FXML private VBox issContainer;
    @FXML private Label issStatusLabel;
    
    private final SpacexService spacexService = new SpacexService();
    private final NasaApodService nasaApodService = new NasaApodService();
    private final NasaRoverService nasaRoverService = new NasaRoverService();
    private final CnsaService cnsaService = new CnsaService();
    private final br.prandini.cosmomatrix.service.NasaNeoService nasaNeoService = new br.prandini.cosmomatrix.service.NasaNeoService();
    private final br.prandini.cosmomatrix.service.IssLocationService issLocationService = new br.prandini.cosmomatrix.service.IssLocationService();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roverComboBox.getItems().addAll("curiosity", "perseverance", "opportunity", "spirit");
        roverComboBox.setValue("curiosity");
        updateStatus("✨ Aplicação iniciada - Pronto para explorar o espaço!");
        
        roverComboBox.setStyle("-fx-font-size: 13px;");
        solTextField.setStyle("-fx-font-size: 13px;");
        
        // Carregar dashboard automaticamente ao iniciar
        Platform.runLater(() -> {
            loadDashboard();
        });
    }
    
    @FXML
    private void loadDashboard() {
        dashboardStatusLabel.setText("⏳ Carregando dashboard...");
        dashboardContainer.getChildren().clear();
        updateStatus("📊 Carregando dashboard centralizado...");
        
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                // Carregar dados de todas as APIs para o dashboard
                loadDashboardData();
                return null;
            }
        };
        
        task.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                dashboardStatusLabel.setText("✅ Dashboard atualizado");
                updateStatus("📊 Dashboard carregado com sucesso");
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                dashboardStatusLabel.setText("❌ Erro ao carregar dashboard");
                updateStatus("❌ Erro ao carregar dashboard");
                showError("Erro", "Não foi possível carregar o dashboard", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    private void loadDashboardData() {
        Platform.runLater(() -> {
            // Card de Próximo Lançamento SpaceX
            try {
                List<Launch> launches = spacexService.getUpcomingLaunches();
                if (launches != null && !launches.isEmpty()) {
                    Launch nextLaunch = launches.get(0);
                    VBox card = createDashboardCard("🚀 PRÓXIMO LANÇAMENTO", 
                        nextLaunch.getName() != null ? nextLaunch.getName() : "Lançamento SpaceX",
                        nextLaunch.getDateUtc() != null ? "Data: " + formatDate(nextLaunch.getDateUtc()) : "",
                        nextLaunch.getDetails());
                    dashboardContainer.getChildren().add(card);
                }
            } catch (Exception e) {
                // Ignorar erros silenciosamente no dashboard
            }
            
            // Card de APOD
            try {
                Apod apod = nasaApodService.getApod();
                if (apod != null) {
                    VBox card = createDashboardCard("🌌 IMAGEM DO DIA", 
                        apod.getTitle() != null ? apod.getTitle() : "Astronomy Picture of the Day",
                        apod.getDate() != null ? "Data: " + apod.getDate() : "",
                        apod.getExplanation() != null ? apod.getExplanation().substring(0, Math.min(200, apod.getExplanation().length())) + "..." : "");
                    dashboardContainer.getChildren().add(card);
                }
            } catch (Exception e) {
                // Ignorar erros silenciosamente no dashboard
            }
            
            // Card de ISS Location
            try {
                br.prandini.cosmomatrix.model.IssLocation iss = issLocationService.getCurrentLocation();
                if (iss != null && iss.getIssPosition() != null) {
                    String location = issLocationService.getFormattedLocation();
                    VBox card = createDashboardCard("🌍 ESTAÇÃO ESPACIAL INTERNACIONAL", 
                        "Localização Atual",
                        location,
                        "A ISS orbita a Terra aproximadamente a 400 km de altitude");
                    dashboardContainer.getChildren().add(card);
                }
            } catch (Exception e) {
                // Ignorar erros silenciosamente no dashboard
            }
            
            // Card de Asteroides Hoje
            try {
                List<br.prandini.cosmomatrix.model.NearEarthObject> neos = nasaNeoService.getNearEarthObjectsToday();
                if (neos != null && !neos.isEmpty()) {
                    long hazardous = neos.stream().filter(n -> n.getIsPotentiallyHazardous() != null && n.getIsPotentiallyHazardous()).count();
                    VBox card = createDashboardCard("☄️ ASTEROIDES HOJE", 
                        neos.size() + " asteroides próximos detectados",
                        hazardous > 0 ? hazardous + " potencialmente perigosos" : "Nenhum perigoso",
                        "Monitoramento de objetos próximos à Terra pela NASA");
                    dashboardContainer.getChildren().add(card);
                }
            } catch (Exception e) {
                // Ignorar erros silenciosamente no dashboard
            }
        });
    }
    
    private VBox createDashboardCard(String title, String subtitle, String info, String description) {
        VBox card = new VBox(12);
        card.getStyleClass().add("launch-card");
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: #00D1FF; -fx-letter-spacing: 1px;");
        
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: #E5F7FF;");
        
        if (info != null && !info.isEmpty()) {
            Label infoLabel = new Label(info);
            infoLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #9CA3AF;");
            card.getChildren().addAll(titleLabel, subtitleLabel, infoLabel);
        } else {
            card.getChildren().addAll(titleLabel, subtitleLabel);
        }
        
        if (description != null && !description.isEmpty()) {
            Label descLabel = new Label(description);
            descLabel.setWrapText(true);
            descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280; -fx-padding: 10px 0 0 0;");
            card.getChildren().add(descLabel);
        }
        
        return card;
    }
    
    private String formatDate(String dateUtc) {
        if (dateUtc == null) return "";
        try {
            return dateUtc.replace("T", " ").replace("Z", " UTC").substring(0, Math.min(19, dateUtc.length()));
        } catch (Exception e) {
            return dateUtc;
        }
    }
    
    @FXML
    private void loadSpaceXLaunches() {
        spacexStatusLabel.setText("Carregando...");
        spacexContainer.getChildren().clear();
        updateStatus("Carregando lançamentos SpaceX...");
        
        Task<List<Launch>> task = new Task<List<Launch>>() {
            @Override
            protected List<Launch> call() throws IOException {
                return spacexService.getUpcomingLaunches();
            }
        };
        
        task.setOnSucceeded(e -> {
            List<Launch> launches = task.getValue();
            Platform.runLater(() -> {
                if (launches != null && !launches.isEmpty()) {
                    spacexStatusLabel.setText(launches.size() + " lançamentos encontrados");
                    updateStatus(launches.size() + " lançamentos SpaceX carregados");
                    
                    for (Launch launch : launches) {
                        VBox card = createLaunchCard(launch);
                        spacexContainer.getChildren().add(card);
                    }
                } else {
                    spacexStatusLabel.setText("Nenhum lançamento encontrado");
                    updateStatus("Nenhum lançamento SpaceX encontrado");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                spacexStatusLabel.setText("Erro ao carregar");
                updateStatus("Erro ao carregar lançamentos SpaceX");
                showError("Erro", "Não foi possível carregar os lançamentos SpaceX", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    @FXML
    private void loadApod() {
        apodStatusLabel.setText("⏳ Carregando...");
        apodContainer.getChildren().clear();
        updateStatus("Carregando imagem astronômica do dia...");
        
        Task<Apod> task = new Task<Apod>() {
            @Override
            protected Apod call() throws IOException {
                return nasaApodService.getApod();
            }
        };
        
        task.setOnSucceeded(e -> {
            Apod apod = task.getValue();
            Platform.runLater(() -> {
                if (apod != null) {
                    apodStatusLabel.setText("Imagem do dia carregada");
                    updateStatus("APOD carregado - " + apod.getTitle());
                    
                    VBox card = createApodCard(apod);
                    apodContainer.getChildren().add(card);
                } else {
                    apodStatusLabel.setText("Nenhum dado encontrado");
                    updateStatus("APOD não encontrado");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                apodStatusLabel.setText("Erro ao carregar");
                updateStatus("Erro ao carregar APOD");
                showError("Erro", "Não foi possível carregar a imagem do dia", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    @FXML
    private void loadMarsPhotos() {
        String rover = roverComboBox.getValue();
        String solText = solTextField.getText().trim();
        
        if (solText.isEmpty()) {
            marsStatusLabel.setText("Informe um valor de sol");
            return;
        }
        
        try {
            Integer sol = Integer.parseInt(solText);
            marsStatusLabel.setText("Carregando...");
            marsPhotosContainer.getChildren().clear();
            updateStatus("Carregando fotos do rover " + rover + "...");
            
            Task<List<MarsPhoto>> task = new Task<List<MarsPhoto>>() {
                @Override
                protected List<MarsPhoto> call() throws IOException {
                    return nasaRoverService.getPhotos(rover, sol);
                }
            };
            
            task.setOnSucceeded(e -> {
                List<MarsPhoto> photos = task.getValue();
                Platform.runLater(() -> {
                    if (photos != null && !photos.isEmpty()) {
                        marsStatusLabel.setText(photos.size() + " fotos encontradas");
                        updateStatus(photos.size() + " fotos do rover " + rover + " carregadas");
                        
                        for (MarsPhoto photo : photos) {
                            VBox card = createPhotoCard(photo);
                            marsPhotosContainer.getChildren().add(card);
                        }
                    } else {
                        marsStatusLabel.setText("Nenhuma foto encontrada para sol " + solText);
                        updateStatus("Nenhuma foto encontrada");
                    }
                });
            });
            
            task.setOnFailed(e -> {
                Platform.runLater(() -> {
                    marsStatusLabel.setText("Erro ao carregar");
                    updateStatus("Erro ao carregar fotos do rover");
                    showError("Erro", "Não foi possível carregar as fotos do rover", task.getException());
                });
            });
            
            new Thread(task).start();
        } catch (NumberFormatException ex) {
            marsStatusLabel.setText("Valor de sol inválido");
        }
    }
    
    @FXML
    private void loadCnsaMissions() {
        cnsaStatusLabel.setText("Carregando...");
        cnsaContainer.getChildren().clear();
        updateStatus("🇨🇳 Carregando missões chinesas...");
        
        Task<List<Satellite>> task = new Task<List<Satellite>>() {
            @Override
            protected List<Satellite> call() throws IOException {
                return cnsaService.getSatellites();
            }
        };
        
        task.setOnSucceeded(e -> {
            List<Satellite> satellites = task.getValue();
            Platform.runLater(() -> {
                if (satellites != null && !satellites.isEmpty()) {
                    cnsaStatusLabel.setText(satellites.size() + " missões encontradas");
                    updateStatus(satellites.size() + " missões chinesas carregadas");
                    
                    for (Satellite sat : satellites) {
                        VBox card = createMissionCard(sat);
                        cnsaContainer.getChildren().add(card);
                    }
                } else {
                    cnsaStatusLabel.setText("Nenhuma missão encontrada");
                    updateStatus("Nenhuma missão chinesa encontrada");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                cnsaStatusLabel.setText("Erro ao carregar");
                updateStatus("Erro ao carregar missões chinesas");
                showError("Erro", "Não foi possível carregar as missões chinesas", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    private VBox createLaunchCard(Launch launch) {
        VBox card = new VBox(15);
        card.getStyleClass().add("launch-card");
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);
        
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label("🚀");
        iconLabel.getStyleClass().add("icon-large");
        
        VBox titleBox = new VBox(8);
        Label nameLabel = new Label(launch.getName() != null ? launch.getName() : "Lançamento SpaceX");
        nameLabel.getStyleClass().add("launch-name");
        titleBox.getChildren().add(nameLabel);
        
        if (launch.getFlightNumber() != null) {
            HBox flightBox = new HBox(8);
            Label flightIcon = new Label("🔢");
            Label flightLabel = new Label("VOO #" + launch.getFlightNumber());
            flightLabel.getStyleClass().add("detail-label");
            flightLabel.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-size: 11px; -fx-letter-spacing: 2px;");
            flightBox.getChildren().addAll(flightIcon, flightLabel);
            titleBox.getChildren().add(flightBox);
        }
        
        headerBox.getChildren().addAll(iconLabel, titleBox);
        card.getChildren().add(headerBox);
        
        VBox infoSection = new VBox(12);
        infoSection.getStyleClass().add("info-section");
        
        if (launch.getDateUtc() != null) {
            HBox dateBox = new HBox(10);
            dateBox.getStyleClass().add("info-row");
            Label dateIcon = new Label("📅");
            dateIcon.getStyleClass().add("icon-medium");
            VBox dateInfo = new VBox(3);
            Label dateLabel = new Label("DATA UTC");
            dateLabel.getStyleClass().add("detail-label");
            Label dateValue = new Label(formatDate(launch.getDateUtc()));
            dateValue.getStyleClass().add("detail-value");
            dateValue.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-size: 12px;");
            dateInfo.getChildren().addAll(dateLabel, dateValue);
            dateBox.getChildren().addAll(dateIcon, dateInfo);
            infoSection.getChildren().add(dateBox);
        }
        
        if (launch.getDateLocal() != null && !launch.getDateLocal().equals(launch.getDateUtc())) {
            HBox localDateBox = new HBox(10);
            localDateBox.getStyleClass().add("info-row");
            Label localIcon = new Label("🌍");
            localIcon.getStyleClass().add("icon-medium");
            VBox localInfo = new VBox(3);
            Label localLabel = new Label("DATA LOCAL");
            localLabel.getStyleClass().add("detail-label");
            Label localValue = new Label(launch.getDateLocal());
            localValue.getStyleClass().add("detail-value");
            localInfo.getChildren().addAll(localLabel, localValue);
            localDateBox.getChildren().addAll(localIcon, localInfo);
            infoSection.getChildren().add(localDateBox);
        }
        
        HBox statusRow = new HBox(15);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        
        if (launch.getUpcoming() != null) {
            HBox statusBox = new HBox(10);
            statusBox.getStyleClass().add("info-row");
            Label statusIcon = new Label(launch.getUpcoming() ? "⏳" : "✅");
            statusIcon.getStyleClass().add("icon-medium");
            VBox statusInfo = new VBox(3);
            Label statusLabel = new Label("STATUS");
            statusLabel.getStyleClass().add("detail-label");
            Label statusValue = new Label(launch.getUpcoming() ? "PRÓXIMO LANÇAMENTO" : "LANÇADO");
            statusValue.getStyleClass().add("detail-value");
            statusValue.setStyle(launch.getUpcoming() ? 
                "-fx-text-fill: #F59E0B; -fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;" :
                "-fx-text-fill: #10B981; -fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;");
            statusInfo.getChildren().addAll(statusLabel, statusValue);
            statusBox.getChildren().addAll(statusIcon, statusInfo);
            statusRow.getChildren().add(statusBox);
        }
        
        if (launch.getSuccess() != null) {
            HBox successBox = new HBox(10);
            successBox.getStyleClass().add("info-row");
            Label successIcon = new Label(launch.getSuccess() ? "✅" : "❌");
            successIcon.getStyleClass().add("icon-medium");
            VBox successInfo = new VBox(3);
            Label successLabel = new Label("RESULTADO");
            successLabel.getStyleClass().add("detail-label");
            Label successValue = new Label(launch.getSuccess() ? "SUCESSO" : "FALHA");
            successValue.setStyle(launch.getSuccess() ? 
                "-fx-text-fill: #10B981; -fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;" :
                "-fx-text-fill: #EF4444; -fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;");
            successValue.getStyleClass().add("detail-value");
            successInfo.getChildren().addAll(successLabel, successValue);
            successBox.getChildren().addAll(successIcon, successInfo);
            statusRow.getChildren().add(successBox);
        }
        
        if (!statusRow.getChildren().isEmpty()) {
            infoSection.getChildren().add(statusRow);
        }
        
        if (!infoSection.getChildren().isEmpty()) {
            card.getChildren().add(infoSection);
        }
        
        if (launch.getDetails() != null && !launch.getDetails().isEmpty()) {
            VBox detailsBox = new VBox(8);
            Label detailsTitle = new Label("📋 DETALHES DA MISSÃO");
            detailsTitle.getStyleClass().add("detail-label");
            detailsTitle.setStyle("-fx-font-size: 13px; -fx-letter-spacing: 1px;");
            Label detailsLabel = new Label(launch.getDetails());
            detailsLabel.setWrapText(true);
            detailsLabel.getStyleClass().add("launch-detail");
            detailsLabel.setMaxWidth(Double.MAX_VALUE);
            detailsBox.getChildren().addAll(detailsTitle, detailsLabel);
            card.getChildren().add(detailsBox);
        }
        
        return card;
    }
    
    private VBox createApodCard(Apod apod) {
        VBox card = new VBox(25);
        card.getStyleClass().add("apod-card");
        card.setPadding(new Insets(35));
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(950);
        
        HBox headerBox = new HBox(20);
        headerBox.setAlignment(Pos.CENTER);
        
        Label iconLabel = new Label("🌌");
        iconLabel.setStyle("-fx-font-size: 48px;");
        iconLabel.getStyleClass().add("glow-purple");
        
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label(apod.getTitle() != null ? apod.getTitle() : "Astronomy Picture of the Day");
        titleLabel.getStyleClass().add("apod-title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(850);
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        titleBox.getChildren().add(titleLabel);
        
        if (apod.getDate() != null) {
            HBox dateRow = new HBox(8);
            dateRow.setAlignment(Pos.CENTER);
            Label dateIcon = new Label("📅");
            Label dateLabel = new Label(apod.getDate());
            dateLabel.getStyleClass().add("apod-date");
            dateRow.getChildren().addAll(dateIcon, dateLabel);
            titleBox.getChildren().add(dateRow);
        }
        
        headerBox.getChildren().addAll(iconLabel, titleBox);
        card.getChildren().add(headerBox);
        
        if (apod.getUrl() != null && apod.getMediaType() != null && apod.getMediaType().equals("image")) {
            try {
                VBox imageContainer = new VBox(12);
                imageContainer.setAlignment(Pos.CENTER);
                imageContainer.setPadding(new Insets(20, 0, 0, 0));
                
                ImageView imageView = new ImageView(new Image(apod.getUrl(), true));
                imageView.setFitWidth(880);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                imageView.setCache(true);
                imageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(106, 75, 255, 0.4), 30, 0, 0, 0);");
                
                imageView.fitWidthProperty().bind(card.widthProperty().subtract(70));
                
                imageContainer.getChildren().add(imageView);
                
                if (apod.getHdurl() != null && !apod.getHdurl().isEmpty()) {
                    HBox hdBox = new HBox(8);
                    hdBox.setAlignment(Pos.CENTER);
                    Label hdIcon = new Label("💎");
                    Label hdLabel = new Label("VERSÃO HD DISPONÍVEL");
                    hdLabel.getStyleClass().add("detail-label");
                    hdLabel.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 2px;");
                    hdBox.getChildren().addAll(hdIcon, hdLabel);
                    imageContainer.getChildren().add(hdBox);
                }
                
                card.getChildren().add(imageContainer);
            } catch (Exception e) {
                Label errorLabel = new Label("❌ Erro ao carregar imagem");
                errorLabel.getStyleClass().add("error-label");
                card.getChildren().add(errorLabel);
            }
        }
        
        if (apod.getExplanation() != null && !apod.getExplanation().isEmpty()) {
            VBox explanationBox = new VBox(12);
            explanationBox.setPadding(new Insets(25, 0, 0, 0));
            explanationBox.setAlignment(Pos.TOP_CENTER);
            
            HBox titleRow = new HBox(10);
            titleRow.setAlignment(Pos.CENTER);
            Label explanationIcon = new Label("📖");
            Label explanationTitle = new Label("EXPLICAÇÃO");
            explanationTitle.getStyleClass().add("detail-label");
            explanationTitle.setStyle("-fx-font-size: 14px; -fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 2px;");
            titleRow.getChildren().addAll(explanationIcon, explanationTitle);
            
            Label explanationLabel = new Label(apod.getExplanation());
            explanationLabel.getStyleClass().add("apod-explanation");
            explanationLabel.setWrapText(true);
            explanationLabel.setMaxWidth(880);
            explanationLabel.setTextAlignment(javafx.scene.text.TextAlignment.JUSTIFY);
            
            explanationBox.getChildren().addAll(titleRow, explanationLabel);
            card.getChildren().add(explanationBox);
        }
        
        return card;
    }
    
    private VBox createPhotoCard(MarsPhoto photo) {
        VBox card = new VBox(12);
        card.getStyleClass().add("photo-card");
        card.setPrefWidth(340);
        card.setMaxWidth(340);
        
        try {
            ImageView imageView = new ImageView(new Image(photo.getImgSrc(), true));
            imageView.setFitWidth(310);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setCache(true);
            imageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(106, 75, 255, 0.5), 20, 0, 0, 0);");
            card.getChildren().add(imageView);
        } catch (Exception e) {
            VBox errorBox = new VBox(8);
            errorBox.setAlignment(Pos.CENTER);
            errorBox.setPrefHeight(220);
            Label errorIcon = new Label("❌");
            errorIcon.setStyle("-fx-font-size: 48px;");
            Label errorLabel = new Label("Erro ao carregar");
            errorLabel.getStyleClass().add("error-label");
            errorBox.getChildren().addAll(errorIcon, errorLabel);
            card.getChildren().add(errorBox);
        }
        
        VBox infoBox = new VBox(10);
        infoBox.setPadding(new Insets(10, 0, 0, 0));
        infoBox.setSpacing(10);
        
        if (photo.getSol() != null) {
            HBox solBox = new HBox(10);
            solBox.getStyleClass().add("info-row");
            Label solIcon = new Label("☀️");
            solIcon.getStyleClass().add("icon-medium");
            VBox solInfo = new VBox(3);
            Label solLabel = new Label("SOL");
            solLabel.getStyleClass().add("detail-label");
            Label solValue = new Label(String.valueOf(photo.getSol()));
            solValue.getStyleClass().add("detail-value");
            solValue.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;");
            solInfo.getChildren().addAll(solLabel, solValue);
            solBox.getChildren().addAll(solIcon, solInfo);
            infoBox.getChildren().add(solBox);
        }
        
        if (photo.getRover() != null) {
            HBox roverBox = new HBox(10);
            roverBox.getStyleClass().add("info-row");
            Label roverIcon = new Label("🔴");
            roverIcon.getStyleClass().add("icon-medium");
            VBox roverInfo = new VBox(3);
            Label roverLabel = new Label("ROVER");
            roverLabel.getStyleClass().add("detail-label");
            Label roverValue = new Label(photo.getRover().getName().toUpperCase());
            roverValue.getStyleClass().add("detail-value");
            roverValue.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700; -fx-text-fill: #00D1FF;");
            roverInfo.getChildren().addAll(roverLabel, roverValue);
            roverBox.getChildren().addAll(roverIcon, roverInfo);
            infoBox.getChildren().add(roverBox);
            
            if (photo.getRover().getStatus() != null) {
                HBox statusBox = new HBox(10);
                statusBox.getStyleClass().add("info-row");
                Label statusIcon = new Label(photo.getRover().getStatus().equals("active") ? "✅" : "⏸️");
                statusIcon.getStyleClass().add("icon-medium");
                VBox statusInfo = new VBox(3);
                Label statusLabel = new Label("STATUS");
                statusLabel.getStyleClass().add("detail-label");
                Label statusValue = new Label(photo.getRover().getStatus().toUpperCase());
                statusValue.getStyleClass().add("detail-value");
                statusValue.setStyle(photo.getRover().getStatus().equals("active") ?
                    "-fx-text-fill: #10B981; -fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;" :
                    "-fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700;");
                statusInfo.getChildren().addAll(statusLabel, statusValue);
                statusBox.getChildren().addAll(statusIcon, statusInfo);
                infoBox.getChildren().add(statusBox);
            }
        }
        
        if (photo.getCamera() != null) {
            HBox cameraBox = new HBox(10);
            cameraBox.getStyleClass().add("info-row");
            Label cameraIcon = new Label("📷");
            cameraIcon.getStyleClass().add("icon-medium");
            VBox cameraInfo = new VBox(3);
            Label cameraLabel = new Label("CÂMERA");
            cameraLabel.getStyleClass().add("detail-label");
            Label cameraValue = new Label(photo.getCamera().getFullName());
            cameraValue.getStyleClass().add("photo-info");
            cameraValue.setWrapText(true);
            cameraInfo.getChildren().addAll(cameraLabel, cameraValue);
            cameraBox.getChildren().addAll(cameraIcon, cameraInfo);
            infoBox.getChildren().add(cameraBox);
        }
        
        if (photo.getEarthDate() != null) {
            HBox dateBox = new HBox(10);
            dateBox.getStyleClass().add("info-row");
            Label dateIcon = new Label("🌍");
            dateIcon.getStyleClass().add("icon-medium");
            VBox dateInfo = new VBox(3);
            Label dateLabel = new Label("DATA TERRA");
            dateLabel.getStyleClass().add("detail-label");
            Label dateValue = new Label(photo.getEarthDate());
            dateValue.getStyleClass().add("detail-value");
            dateInfo.getChildren().addAll(dateLabel, dateValue);
            dateBox.getChildren().addAll(dateIcon, dateInfo);
            infoBox.getChildren().add(dateBox);
        }
        
        if (!infoBox.getChildren().isEmpty()) {
            card.getChildren().add(infoBox);
        }
        
        return card;
    }
    
    private VBox createMissionCard(Satellite sat) {
        VBox card = new VBox(15);
        card.getStyleClass().add("mission-card");
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);
        
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label("🛰️");
        iconLabel.getStyleClass().add("icon-large");
        
        VBox titleBox = new VBox(8);
        Label nameLabel = new Label(sat.getName() != null ? sat.getName() : "Missão Chinesa");
        nameLabel.getStyleClass().add("mission-name");
        titleBox.getChildren().add(nameLabel);
        
        headerBox.getChildren().addAll(iconLabel, titleBox);
        card.getChildren().add(headerBox);
        
        VBox infoSection = new VBox(12);
        infoSection.getStyleClass().add("info-section");
        
        HBox statusRow = new HBox(15);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        
        if (sat.getStatus() != null) {
            HBox statusBox = new HBox(10);
            statusBox.getStyleClass().add("info-row");
            Label statusIcon = new Label(getStatusIcon(sat.getStatus()));
            statusIcon.getStyleClass().add("icon-medium");
            VBox statusInfo = new VBox(3);
            Label statusLabel = new Label("STATUS");
            statusLabel.getStyleClass().add("detail-label");
            Label statusValue = new Label(sat.getStatus().toUpperCase());
            statusValue.getStyleClass().add("detail-value");
            statusValue.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-font-weight: 700; -fx-text-fill: #9C6BFF;");
            statusInfo.getChildren().addAll(statusLabel, statusValue);
            statusBox.getChildren().addAll(statusIcon, statusInfo);
            statusRow.getChildren().add(statusBox);
        }
        
        if (sat.getCountry() != null) {
            HBox countryBox = new HBox(10);
            countryBox.getStyleClass().add("info-row");
            Label countryIcon = new Label("🇨🇳");
            countryIcon.getStyleClass().add("icon-medium");
            VBox countryInfo = new VBox(3);
            Label countryLabel = new Label("PAÍS");
            countryLabel.getStyleClass().add("detail-label");
            Label countryValue = new Label(sat.getCountry().toUpperCase());
            countryValue.getStyleClass().add("detail-value");
            countryValue.setStyle("-fx-font-family: 'Orbitron', sans-serif;");
            countryInfo.getChildren().addAll(countryLabel, countryValue);
            countryBox.getChildren().addAll(countryIcon, countryInfo);
            statusRow.getChildren().add(countryBox);
        }
        
        if (!statusRow.getChildren().isEmpty()) {
            infoSection.getChildren().add(statusRow);
        }
        
        HBox detailsRow = new HBox(15);
        detailsRow.setAlignment(Pos.CENTER_LEFT);
        
        if (sat.getLaunchDate() != null) {
            HBox dateBox = new HBox(10);
            dateBox.getStyleClass().add("info-row");
            Label dateIcon = new Label("🚀");
            dateIcon.getStyleClass().add("icon-medium");
            VBox dateInfo = new VBox(3);
            Label dateLabel = new Label("LANÇAMENTO");
            dateLabel.getStyleClass().add("detail-label");
            Label dateValue = new Label(sat.getLaunchDate());
            dateValue.getStyleClass().add("detail-value");
            dateValue.setStyle("-fx-font-family: 'Orbitron', sans-serif;");
            dateInfo.getChildren().addAll(dateLabel, dateValue);
            dateBox.getChildren().addAll(dateIcon, dateInfo);
            detailsRow.getChildren().add(dateBox);
        }
        
        if (sat.getOperator() != null) {
            HBox operatorBox = new HBox(10);
            operatorBox.getStyleClass().add("info-row");
            Label operatorIcon = new Label("🏢");
            operatorIcon.getStyleClass().add("icon-medium");
            VBox operatorInfo = new VBox(3);
            Label operatorLabel = new Label("OPERADOR");
            operatorLabel.getStyleClass().add("detail-label");
            Label operatorValue = new Label(sat.getOperator().toUpperCase());
            operatorValue.getStyleClass().add("detail-value");
            operatorValue.setStyle("-fx-font-family: 'Orbitron', sans-serif;");
            operatorInfo.getChildren().addAll(operatorLabel, operatorValue);
            operatorBox.getChildren().addAll(operatorIcon, operatorInfo);
            detailsRow.getChildren().add(operatorBox);
        }
        
        if (!detailsRow.getChildren().isEmpty()) {
            infoSection.getChildren().add(detailsRow);
        }
        
        if (!infoSection.getChildren().isEmpty()) {
            card.getChildren().add(infoSection);
        }
        
        if (sat.getDescription() != null && !sat.getDescription().isEmpty()) {
            VBox descBox = new VBox(10);
            descBox.setPadding(new Insets(10, 0, 0, 0));
            HBox descTitleRow = new HBox(8);
            Label descIcon = new Label("📝");
            Label descTitle = new Label("DESCRIÇÃO");
            descTitle.getStyleClass().add("detail-label");
            descTitle.setStyle("-fx-font-size: 13px; -fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 1px;");
            descTitleRow.getChildren().addAll(descIcon, descTitle);
            Label descLabel = new Label(sat.getDescription());
            descLabel.setWrapText(true);
            descLabel.getStyleClass().add("mission-detail");
            descLabel.setMaxWidth(Double.MAX_VALUE);
            descBox.getChildren().addAll(descTitleRow, descLabel);
            card.getChildren().add(descBox);
        }
        
        return card;
    }
    
    private String getStatusIcon(String status) {
        if (status == null) return "❓";
        String lowerStatus = status.toLowerCase();
        if (lowerStatus.contains("active") || lowerStatus.contains("operational")) {
            return "✅";
        } else if (lowerStatus.contains("completed")) {
            return "✔️";
        } else if (lowerStatus.contains("planned") || lowerStatus.contains("scheduled")) {
            return "📅";
        } else {
            return "⏸️";
        }
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
    
    @FXML
    private void loadNeoToday() {
        neoStatusLabel.setText("⏳ Carregando asteroides de hoje...");
        neoContainer.getChildren().clear();
        updateStatus("☄️ Carregando asteroides próximos de hoje...");
        
        Task<List<br.prandini.cosmomatrix.model.NearEarthObject>> task = new Task<List<br.prandini.cosmomatrix.model.NearEarthObject>>() {
            @Override
            protected List<br.prandini.cosmomatrix.model.NearEarthObject> call() throws IOException {
                return nasaNeoService.getNearEarthObjectsToday();
            }
        };
        
        task.setOnSucceeded(e -> {
            List<br.prandini.cosmomatrix.model.NearEarthObject> neos = task.getValue();
            Platform.runLater(() -> {
                if (neos != null && !neos.isEmpty()) {
                    neoStatusLabel.setText("✅ " + neos.size() + " asteroides encontrados hoje");
                    updateStatus("☄️ " + neos.size() + " asteroides carregados");
                    
                    for (br.prandini.cosmomatrix.model.NearEarthObject neo : neos) {
                        VBox card = createNeoCard(neo);
                        neoContainer.getChildren().add(card);
                    }
                } else {
                    neoStatusLabel.setText("⚠️ Nenhum asteroide encontrado hoje");
                    updateStatus("⚠️ Nenhum asteroide encontrado");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                neoStatusLabel.setText("❌ Erro ao carregar");
                updateStatus("❌ Erro ao carregar asteroides");
                showError("Erro", "Não foi possível carregar os asteroides", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    @FXML
    private void loadNeoWeek() {
        neoStatusLabel.setText("⏳ Carregando asteroides desta semana...");
        neoContainer.getChildren().clear();
        updateStatus("☄️ Carregando asteroides desta semana...");
        
        Task<List<br.prandini.cosmomatrix.model.NearEarthObject>> task = new Task<List<br.prandini.cosmomatrix.model.NearEarthObject>>() {
            @Override
            protected List<br.prandini.cosmomatrix.model.NearEarthObject> call() throws IOException {
                return nasaNeoService.getNearEarthObjectsThisWeek();
            }
        };
        
        task.setOnSucceeded(e -> {
            List<br.prandini.cosmomatrix.model.NearEarthObject> neos = task.getValue();
            Platform.runLater(() -> {
                if (neos != null && !neos.isEmpty()) {
                    neoStatusLabel.setText("✅ " + neos.size() + " asteroides encontrados esta semana");
                    updateStatus("☄️ " + neos.size() + " asteroides desta semana carregados");
                    
                    for (br.prandini.cosmomatrix.model.NearEarthObject neo : neos) {
                        VBox card = createNeoCard(neo);
                        neoContainer.getChildren().add(card);
                    }
                } else {
                    neoStatusLabel.setText("⚠️ Nenhum asteroide encontrado esta semana");
                    updateStatus("⚠️ Nenhum asteroide encontrado");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                neoStatusLabel.setText("❌ Erro ao carregar");
                updateStatus("❌ Erro ao carregar asteroides");
                showError("Erro", "Não foi possível carregar os asteroides", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    private VBox createNeoCard(br.prandini.cosmomatrix.model.NearEarthObject neo) {
        VBox card = new VBox(15);
        card.getStyleClass().add("mission-card");
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);
        
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(neo.getIsPotentiallyHazardous() != null && neo.getIsPotentiallyHazardous() ? "⚠️" : "☄️");
        iconLabel.getStyleClass().add("icon-large");
        if (neo.getIsPotentiallyHazardous() != null && neo.getIsPotentiallyHazardous()) {
            iconLabel.setStyle("-fx-font-size: 32px; -fx-effect: dropshadow(gaussian, rgba(239, 68, 68, 0.8), 15, 0, 0, 0);");
        }
        
        VBox titleBox = new VBox(8);
        Label nameLabel = new Label(neo.getName() != null ? neo.getName() : "Asteroide Desconhecido");
        nameLabel.getStyleClass().add("mission-name");
        titleBox.getChildren().add(nameLabel);
        
        if (neo.getIsPotentiallyHazardous() != null && neo.getIsPotentiallyHazardous()) {
            Label hazardLabel = new Label("⚠️ POTENCIALMENTE PERIGOSO");
            hazardLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: 700; -fx-font-family: 'Orbitron', sans-serif; -fx-font-size: 11px; -fx-letter-spacing: 1px;");
            titleBox.getChildren().add(hazardLabel);
        }
        
        headerBox.getChildren().addAll(iconLabel, titleBox);
        card.getChildren().add(headerBox);
        
        VBox infoSection = new VBox(12);
        infoSection.getStyleClass().add("info-section");
        
        if (neo.getEstimatedDiameter() != null && neo.getEstimatedDiameter().getKilometers() != null) {
            HBox diamBox = new HBox(10);
            diamBox.getStyleClass().add("info-row");
            Label diamIcon = new Label("📏");
            diamIcon.getStyleClass().add("icon-medium");
            VBox diamInfo = new VBox(3);
            Label diamLabel = new Label("DIÂMETRO ESTIMADO");
            diamLabel.getStyleClass().add("detail-label");
            String diamMin = String.format("%.2f", neo.getEstimatedDiameter().getKilometers().getMin());
            String diamMax = String.format("%.2f", neo.getEstimatedDiameter().getKilometers().getMax());
            Label diamValue = new Label(diamMin + " - " + diamMax + " km");
            diamValue.getStyleClass().add("detail-value");
            diamInfo.getChildren().addAll(diamLabel, diamValue);
            diamBox.getChildren().addAll(diamIcon, diamInfo);
            infoSection.getChildren().add(diamBox);
        }
        
        if (neo.getAbsoluteMagnitudeH() != null) {
            HBox magBox = new HBox(10);
            magBox.getStyleClass().add("info-row");
            Label magIcon = new Label("⭐");
            magIcon.getStyleClass().add("icon-medium");
            VBox magInfo = new VBox(3);
            Label magLabel = new Label("MAGNITUDE ABSOLUTA");
            magLabel.getStyleClass().add("detail-label");
            Label magValue = new Label(String.format("%.2f", neo.getAbsoluteMagnitudeH()));
            magValue.getStyleClass().add("detail-value");
            magInfo.getChildren().addAll(magLabel, magValue);
            magBox.getChildren().addAll(magIcon, magInfo);
            infoSection.getChildren().add(magBox);
        }
        
        if (neo.getCloseApproachData() != null && !neo.getCloseApproachData().isEmpty()) {
            br.prandini.cosmomatrix.model.NearEarthObject.CloseApproach approach = neo.getCloseApproachData().get(0);
            HBox approachBox = new HBox(10);
            approachBox.getStyleClass().add("info-row");
            Label approachIcon = new Label("📅");
            approachIcon.getStyleClass().add("icon-medium");
            VBox approachInfo = new VBox(3);
            Label approachLabel = new Label("PRÓXIMA APROXIMAÇÃO");
            approachLabel.getStyleClass().add("detail-label");
            Label approachValue = new Label(approach.getCloseApproachDate() != null ? approach.getCloseApproachDate() : "N/A");
            approachValue.getStyleClass().add("detail-value");
            approachInfo.getChildren().addAll(approachLabel, approachValue);
            approachBox.getChildren().addAll(approachIcon, approachInfo);
            infoSection.getChildren().add(approachBox);
            
            if (approach.getMissDistance() != null && approach.getMissDistance().getKilometers() != null) {
                HBox distanceBox = new HBox(10);
                distanceBox.getStyleClass().add("info-row");
                Label distanceIcon = new Label("📏");
                distanceIcon.getStyleClass().add("icon-medium");
                VBox distanceInfo = new VBox(3);
                Label distanceLabel = new Label("DISTÂNCIA MÍNIMA");
                distanceLabel.getStyleClass().add("detail-label");
                double distanceKm = Double.parseDouble(approach.getMissDistance().getKilometers());
                String distanceStr = distanceKm > 1000000 ? 
                    String.format("%.2f milhões de km", distanceKm / 1000000) :
                    String.format("%.2f km", distanceKm);
                Label distanceValue = new Label(distanceStr);
                distanceValue.getStyleClass().add("detail-value");
                distanceValue.setStyle("-fx-text-fill: #10B981; -fx-font-weight: 700;");
                distanceInfo.getChildren().addAll(distanceLabel, distanceValue);
                distanceBox.getChildren().addAll(distanceIcon, distanceInfo);
                infoSection.getChildren().add(distanceBox);
            }
            
            if (approach.getRelativeVelocity() != null && approach.getRelativeVelocity().getKilometersPerSecond() != null) {
                HBox velocityBox = new HBox(10);
                velocityBox.getStyleClass().add("info-row");
                Label velocityIcon = new Label("🚀");
                velocityIcon.getStyleClass().add("icon-medium");
                VBox velocityInfo = new VBox(3);
                Label velocityLabel = new Label("VELOCIDADE RELATIVA");
                velocityLabel.getStyleClass().add("detail-label");
                Label velocityValue = new Label(approach.getRelativeVelocity().getKilometersPerSecond() + " km/s");
                velocityValue.getStyleClass().add("detail-value");
                velocityInfo.getChildren().addAll(velocityLabel, velocityValue);
                velocityBox.getChildren().addAll(velocityIcon, velocityInfo);
                infoSection.getChildren().add(velocityBox);
            }
        }
        
        if (!infoSection.getChildren().isEmpty()) {
            card.getChildren().add(infoSection);
        }
        
        return card;
    }
    
    @FXML
    private void loadIssLocation() {
        issStatusLabel.setText("⏳ Carregando localização da ISS...");
        issContainer.getChildren().clear();
        updateStatus("🌍 Carregando localização da Estação Espacial Internacional...");
        
        Task<br.prandini.cosmomatrix.model.IssLocation> task = new Task<br.prandini.cosmomatrix.model.IssLocation>() {
            @Override
            protected br.prandini.cosmomatrix.model.IssLocation call() throws IOException {
                return issLocationService.getCurrentLocation();
            }
        };
        
        task.setOnSucceeded(e -> {
            br.prandini.cosmomatrix.model.IssLocation iss = task.getValue();
            Platform.runLater(() -> {
                if (iss != null && iss.getIssPosition() != null) {
                    issStatusLabel.setText("✅ Localização atualizada");
                    updateStatus("🌍 Localização da ISS carregada");
                    
                    VBox card = createIssCard(iss);
                    issContainer.getChildren().add(card);
                } else {
                    issStatusLabel.setText("⚠️ Localização não disponível");
                    updateStatus("⚠️ Localização da ISS não disponível");
                }
            });
        });
        
        task.setOnFailed(e -> {
            Platform.runLater(() -> {
                issStatusLabel.setText("❌ Erro ao carregar");
                updateStatus("❌ Erro ao carregar localização da ISS");
                showError("Erro", "Não foi possível carregar a localização da ISS", task.getException());
            });
        });
        
        new Thread(task).start();
    }
    
    private VBox createIssCard(br.prandini.cosmomatrix.model.IssLocation iss) {
        VBox card = new VBox(25);
        card.getStyleClass().add("apod-card");
        card.setPadding(new Insets(35));
        card.setAlignment(Pos.TOP_CENTER);
        card.setMaxWidth(700);
        
        HBox headerBox = new HBox(20);
        headerBox.setAlignment(Pos.CENTER);
        
        Label iconLabel = new Label("🌍");
        iconLabel.setStyle("-fx-font-size: 60px;");
        iconLabel.getStyleClass().add("glow-blue");
        
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("ESTAÇÃO ESPACIAL INTERNACIONAL");
        titleLabel.getStyleClass().add("apod-title");
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        titleBox.getChildren().add(titleLabel);
        
        if (iss.getIssPosition() != null) {
            HBox coordsRow = new HBox(20);
            coordsRow.setAlignment(Pos.CENTER);
            
            VBox latBox = new VBox(5);
            Label latLabel = new Label("LATITUDE");
            latLabel.getStyleClass().add("detail-label");
            latLabel.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 1px;");
            Label latValue = new Label(iss.getIssPosition().getLatitude() + "°");
            latValue.getStyleClass().add("detail-value");
            latValue.setStyle("-fx-font-size: 24px; -fx-font-weight: 700; -fx-text-fill: #00D1FF; -fx-font-family: 'Orbitron', sans-serif;");
            latBox.getChildren().addAll(latLabel, latValue);
            latBox.setAlignment(Pos.CENTER);
            
            Label separator = new Label("|");
            separator.setStyle("-fx-font-size: 24px; -fx-text-fill: #6B7280;");
            
            VBox lonBox = new VBox(5);
            Label lonLabel = new Label("LONGITUDE");
            lonLabel.getStyleClass().add("detail-label");
            lonLabel.setStyle("-fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 1px;");
            Label lonValue = new Label(iss.getIssPosition().getLongitude() + "°");
            lonValue.getStyleClass().add("detail-value");
            lonValue.setStyle("-fx-font-size: 24px; -fx-font-weight: 700; -fx-text-fill: #00D1FF; -fx-font-family: 'Orbitron', sans-serif;");
            lonBox.getChildren().addAll(lonLabel, lonValue);
            lonBox.setAlignment(Pos.CENTER);
            
            coordsRow.getChildren().addAll(latBox, separator, lonBox);
            titleBox.getChildren().add(coordsRow);
        }
        
        headerBox.getChildren().addAll(iconLabel, titleBox);
        card.getChildren().add(headerBox);
        
        VBox infoBox = new VBox(15);
        infoBox.setPadding(new Insets(25, 0, 0, 0));
        infoBox.setAlignment(Pos.CENTER);
        
        Label infoTitle = new Label("INFORMAÇÕES");
        infoTitle.getStyleClass().add("detail-label");
        infoTitle.setStyle("-fx-font-size: 14px; -fx-font-family: 'Orbitron', sans-serif; -fx-letter-spacing: 2px;");
        
        Label info1 = new Label("• Altitude: ~400 km");
        info1.getStyleClass().add("detail-value");
        Label info2 = new Label("• Velocidade: ~27,600 km/h");
        info2.getStyleClass().add("detail-value");
        Label info3 = new Label("• Período orbital: ~90 minutos");
        info3.getStyleClass().add("detail-value");
        Label info4 = new Label("• Latitude/Longitude atualizadas em tempo real");
        info4.getStyleClass().add("detail-value");
        
        infoBox.getChildren().addAll(infoTitle, info1, info2, info3, info4);
        card.getChildren().add(infoBox);
        
        if (iss.getTimestamp() != null) {
            java.util.Date date = new java.util.Date(iss.getTimestamp() * 1000);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            Label timeLabel = new Label("Atualizado: " + sdf.format(date) + " UTC");
            timeLabel.getStyleClass().add("apod-date");
            card.getChildren().add(timeLabel);
        }
        
        return card;
    }
    
    private void showError(String title, String message, Throwable exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message + "\n\nDetalhes: " + (exception != null ? exception.getMessage() : "Erro desconhecido"));
        alert.showAndWait();
    }
}

