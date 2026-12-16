package md.ceiti.biblioteca;

import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.binding.StringBinding;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import md.ceiti.biblioteca.model.Carte;

import java.sql.SQLException;
import java.time.Year;
import java.util.Locale;
import java.util.Optional;


public class MainController {

    private static final PseudoClass INDISPONIBILA = PseudoClass.getPseudoClass("indisponibila");
    private static final PseudoClass EROARE = PseudoClass.getPseudoClass("eroare");

    private Scene scene;
    private final CarteDao dao = new  CarteDao();

    private final ObservableList<Carte> carti = FXCollections.observableArrayList(c -> new Observable[] {
       c.titluProperty(), c.autorProperty(), c.anProperty(), c.disponibilaProperty()});
    private FilteredList<Carte> filtrate;

    // tabel și căutare
    @FXML private TextField txtCautare;
    @FXML private TableView<Carte> tabel;
    @FXML private TableColumn<Carte, Number> colId;
    @FXML private TableColumn<Carte, String> colTitlu;
    @FXML private TableColumn<Carte, String> colAutor;
    @FXML private TableColumn<Carte, Number> colAn;
    @FXML private TableColumn<Carte, Boolean> colDisponibila;

    // formular
    @FXML private Label lblModFormular;
    @FXML private TextField txtTitlu;
    @FXML private TextField txtAutor;
    @FXML private TextField txtAn;
    @FXML private CheckBox chkDisponibila;
    @FXML private Label lblEroareTitlu;
    @FXML private Label lblEroareAn;
    @FXML private Button btnSalveaza;
    @FXML private Button btnSterge;

    // panoul cu detaliile cărții selectate (sub listă)
    @FXML private Label lblFaraSelectie;
    @FXML private HBox boxDetalii;
    @FXML private Label lblDetTitlu;
    @FXML private Label lblDetAutor;
    @FXML private Label lblDetAn;
    @FXML private Label lblDetId;
    @FXML private Label lblDetStare;
    private Carte carteDetalii;
    private final ChangeListener<Boolean> laSchimbareaStare =
            (obs, vechi, disponibila) -> lblDetStare.pseudoClassStateChanged(INDISPONIBILA, !disponibila);

    // meniu și bara de stare
    @FXML private MenuItem miSalveaza;
    @FXML private MenuItem miSterge;
    @FXML private CheckMenuItem miTemaIntunecata;
    @FXML private Label lblDisponibile;
    @FXML private Label lblMesaj;

    @FXML
    private void initialize() {
        configureazaColoane();
        configureazaRanduri();
        incarcaDate();
        configureazaFiltrareSiSortare();
        configureazaFormular();
        configureazaValidare();
        configureazaIndicator();
        golesteFormular();
    }

    private void configureazaColoane() {
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colTitlu.setCellValueFactory(c -> c.getValue().titluProperty());
        colAutor.setCellValueFactory(c -> c.getValue().autorProperty());
        colAn.setCellValueFactory(c -> c.getValue().anProperty());
        colDisponibila.setCellValueFactory(c -> c.getValue().disponibilaProperty());
        colDisponibila.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean valoare, boolean gol) {
                super.updateItem(valoare, gol);
                setText (gol || valoare == null ? null : (valoare ? "Da" : "Nu"));
            }
        });
    }

    private void configureazaRanduri() {
        tabel.setRowFactory(tv -> {
            TableRow<Carte> rand = new TableRow<>();
            ChangeListener<Boolean> laSchimbare = (obs, vechi, disponibila) -> rand.pseudoClassStateChanged(INDISPONIBILA, !disponibila);
            rand.itemProperty().addListener((obs, cartePrecedenta, carteNoua) -> {
                if (cartePrecedenta != null) {
                    cartePrecedenta.disponibilaProperty().removeListener(laSchimbare);
                }
                if (carteNoua != null) {
                    carteNoua.disponibilaProperty().addListener(laSchimbare);
                }
                rand.pseudoClassStateChanged(INDISPONIBILA, carteNoua != null && !carteNoua.isDisponibila());
            });
            return rand;
        });
    }

    private void incarcaDate() {
        try {
            Db.initializeaza();
            carti.setAll(dao.citesteToate());
            mesaj("Au fost încărcate " + carti.size() + " cărți din baza de date.");
        } catch (SQLException e) {
            arataEroare("Baza de date nu poate fi deschisă", e);
        }
    }

    private void mesaj(String text) {
        lblMesaj.setText(text);
    }

    private static Text text(String continut, String clasaCss) {
        Text t = new Text(continut);
        t.getStyleClass().addAll("ghid", clasaCss);
        return t;
    }

    private void arataEroare(String titlu, SQLException e) {
        mesaj(titlu + ".");
        Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
        alerta.setTitle("Eroare");
        alerta.setHeaderText(titlu);
        alerta.showAndWait();
    }

    private void configureazaFiltrareSiSortare() {
        filtrate = new FilteredList<>(carti, c -> true);
        txtCautare.textProperty().addListener((obs, vechi, text) -> filtrate.setPredicate(c -> potriveste(c, text)));
        SortedList<Carte> sortate = new SortedList<>(filtrate);
        sortate.comparatorProperty().bind(tabel.comparatorProperty());
        tabel.setItems(sortate);
    }

    private boolean potriveste(Carte c, String text) {
        if (text == null || text.isBlank()) {
            return true;
        }
        String cautat = text.trim().toLowerCase(Locale.ROOT);
        return c.getTitlu().toLowerCase(Locale.ROOT).contains(cautat) || c.getAutor().toLowerCase(Locale.ROOT).contains(cautat) || String.valueOf(c.getAn()).contains(cautat);
    }

    private void configureazaFormular() {
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, vechi, carte) -> {
            arataDetalii(carte);
            if (carte == null) {
                golesteFormular();
            } else {
                txtTitlu.setText(carte.getTitlu());
                txtAutor.setText(carte.getAutor());
                txtAn.setText(String.valueOf(carte.getAn()));
                chkDisponibila.setSelected(carte.isDisponibila());
            }
        });
        lblModFormular.textProperty().bind(Bindings.createStringBinding(() -> {
            Carte sel = tabel.getSelectionModel().getSelectedItem();
            return sel == null ? "Carte nouă" : "Modificare carte #" + sel.getId();
        }, tabel.getSelectionModel().selectedItemProperty()));

        BooleanBinding nimicSelectat = tabel.getSelectionModel().selectedItemProperty().isNull();
        btnSterge.disableProperty().bind(nimicSelectat);
        miSterge.disableProperty().bind(nimicSelectat);
    }

    private void arataDetalii(Carte carte) {
        if (carteDetalii != null) {
            carteDetalii.disponibilaProperty().removeListener(laSchimbareaStare);
        }
        carteDetalii = carte;
        boolean areCarte = carte != null;
        boxDetalii.setVisible(areCarte);
        lblFaraSelectie.setVisible(!areCarte);
        if (!areCarte) {
            return;
        }
        lblDetTitlu.textProperty().bind(carte.titluProperty());
        lblDetAutor.textProperty().bind(Bindings.when(carte.autorProperty().isEmpty()).then("autor necunoscut").otherwise(Bindings.concat("de ", carte.autorProperty())));
        lblDetAn.textProperty().bind(Bindings.createStringBinding(() -> {
            int vechime = Year.now().getValue() - carte.getAn();
            return "Anul apariției: " + carte.getAn() + " (acum " + vechime + " ani)";
        }, carte.anProperty()));
        lblDetId.textProperty().bind(Bindings.concat("Cod în bibliotecă: #", carte.idProperty().asString()));
        lblDetStare.textProperty().bind(Bindings.when(carte.disponibilaProperty()).then("Disponibilă").otherwise("Indisponibilă"));
        lblDetStare.pseudoClassStateChanged(INDISPONIBILA, !carte.isDisponibila());
        carte.disponibilaProperty().addListener(laSchimbareaStare);
    }

    private void configureazaValidare() {
        StringBinding eroareTitlu = Bindings.createStringBinding(
                () -> Carte.valideazaTitlu(txtTitlu.getText()), txtTitlu.textProperty());
        StringBinding eroareAn = Bindings.createStringBinding(
                () -> Carte.valideazaAn(txtAn.getText()), txtAn.textProperty());

        lblEroareTitlu.textProperty().bind(eroareTitlu);
        lblEroareAn.textProperty().bind(eroareAn);
        marcheazaEroare(txtTitlu, eroareTitlu);
        marcheazaEroare(txtAn, eroareAn);

        BooleanBinding nevalidat = eroareTitlu.isNotEmpty().or(eroareAn.isNotEmpty());
        btnSalveaza.disableProperty().bind(nevalidat);
        miSalveaza.disableProperty().bind(nevalidat);
    }

    private void marcheazaEroare(Node camp, StringBinding eroare) {
        camp.pseudoClassStateChanged(EROARE, !eroare.get().isEmpty());
        eroare.addListener((obs, vechi, nou) -> camp.pseudoClassStateChanged(EROARE, !nou.isEmpty()));
    }

    private void configureazaIndicator() {
        IntegerBinding disponibile = Bindings.createIntegerBinding(
                () -> (int) carti.stream().filter(Carte::isDisponibila).count(), carti
        );
        lblDisponibile.textProperty().bind(Bindings.format(
                "Cărți disponibile: %d din %d", disponibile, Bindings.size(carti)
        ));
    }

    @FXML
    private void onNou() {
        tabel.getSelectionModel().clearSelection();
        golesteFormular();
        txtTitlu.requestFocus();
        mesaj("Completați datele cărții noi.");
    }

    @FXML
    private void onSalveaza() {
        if (btnSalveaza.isDisabled()) {
            return;
        }

        String titlu = txtTitlu.getText().trim();
        String autor = txtAutor.getText() == null ? "" : txtAutor.getText().trim();
        int an = Integer.parseInt(txtAn.getText().trim());
        boolean disponibila = chkDisponibila.isSelected();
        Carte selectata = tabel.getSelectionModel().getSelectedItem();
        try {
            if (selectata == null) {
                Carte noua = new Carte(titlu, autor, an, disponibila);
                dao.adauga(noua);
                carti.add(noua);
                tabel.getSelectionModel().select(noua);
                tabel.scrollTo(noua);
                mesaj("Cartea '" + titlu + "' a fost adăugată.");
            } else {
                dao.modifica(new Carte(selectata.getId(), titlu, autor, an, disponibila));
                selectata.setTitlu(titlu);
                selectata.setAutor(autor);
                selectata.setAn(an);
                selectata.setDisponibila(disponibila);
                mesaj("Cartea '" + titlu + "' a fost modificată.");
            }
        } catch (SQLException e) {
            arataEroare("Cartea nu a putut fi salvată", e);
        }
    }

    @FXML
    private void onSterge() {
        Carte selectata = tabel.getSelectionModel().getSelectedItem();
        if (selectata == null) {
            return;
        }

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION,
                "Sigur doriți să ștergeți cartea '" + selectata.getTitlu() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirmare.setTitle("Confirmare ștergere");
        confirmare.setHeaderText("Ștergere carte");
        confirmare.initOwner(tabel.getScene().getWindow());
        Optional<ButtonType> raspuns = confirmare.showAndWait();
        if (raspuns.isEmpty() || raspuns.get() != ButtonType.YES) {
            mesaj("Ștergerea a fost anulată.");
            return;
        }
        try {
            dao.sterge(selectata);
            carti.remove(selectata);
            mesaj("Cartea '" + selectata.getTitlu() + "' a fost ștearsă.");
        } catch (SQLException e) {
            arataEroare("Cartea nu a putut fi ștearsă", e);
        }
    }

    @FXML
    private void onIesire() {
        Platform.exit();
    }

    @FXML
    private void onTema() {
        aplicaTema(miTemaIntunecata.isSelected());
        mesaj(miTemaIntunecata.isSelected() ? "Tema întunecată activată." : "Tema luminoasă activată.");
    }

    @FXML
    private void onDespre() {
        TextFlow ghid = new TextFlow(
                text("Biblioteca\n", "ghid-titlu"),
                text("Varianta 1 - autor: Marțenco Mihail\n\n", "ghid-subtitlu"),
                text("Ghidul utilizatorului\n", "ghid-sectiune"),
                text("- Adaugare: ", "ghid-bold"),
                text("apasati Nou (Ctrl + N), completati formularul de deasupra listei si apasati Salveaza (Ctrl + S).\n", "ghid"),
                text(" - Detalii: ", "ghid-bold"),
                text("faceti click pe o carte din lista si informatiile ei apar in panoul de sub lista.\n", "ghid"),
                text(" - Modificare: ", "ghid-bold"),
                text("dupa click pe o carte din lista, datele ei se autocompleteaza in campurile formularului de deasupra listei, care pot fi inlocuite cu alte date noi. Dupa modificarea datelor cartilor apasati Salveaza (Ctrl + S)\n", "ghid"),
                text(" - Stergere: ", "ghid-bold"),
                text("selectati un camp si apasati Sterge, iar in dialog operatia trebuie confirmata\n", "ghid"),
                text(" - Cautare: ", "ghid-bold"),
                text("scrieti in campul Cautare o parte din titlu, autor sau an.\n", "ghid"),
                text(" - Sortare: ", "ghid-bold"),
                text("faceti click pe antetul unei coloane.\n", "ghid"),
                text(" - Teme: ", "ghid-bold"),
                text("din meniu de sus intrati la Vizualizare pe Tema intunecata (Ctrl + T).\n\n", "ghid"),
                text(" - Reguli: ", "ghid-bold"),
                text("titlul nu poate fi gol, iar anul trebuie sa fie intre " + Carte.AN_MINIM + " si anul curent. Cartile indisponibile apar in tabel cu texxt gri. " + "Bara de stare arata numarul de carti disponibile.",  "ghid"));
        ghid.setLineSpacing(3);

        Stage fereastra = new Stage();
        Button inchide = new Button("Închide");
        inchide.setDefaultButton(true);
        inchide.setOnAction(e -> fereastra.close());
        HBox butoane = new HBox(inchide);
        butoane.setAlignment(Pos.CENTER_RIGHT);

        VBox radacina = new VBox(14, ghid, butoane);
        radacina.setPadding(new Insets(18));
        radacina.getStyleClass().add("despre");

        Scene scenaDespre = new Scene(radacina, 540, 500);
        scenaDespre.getStylesheets().setAll(scene.getStylesheets());
        fereastra.setScene(scenaDespre);
        fereastra.setTitle("Despre - Biblioteca");
        fereastra.initOwner(scene.getWindow());
        fereastra.initModality(Modality.WINDOW_MODAL);
        fereastra.setResizable(false);
        fereastra.showAndWait();
    }

    private void golesteFormular() {
        txtTitlu.clear();
        txtAutor.clear();
        txtAn.clear();
        chkDisponibila.setSelected(true);
    }

    void setScene(Scene scene) {
        this.scene = scene;
    }
    
    void aplicaTema(boolean intunecata) {
        String css = intunecata ? "intunecata.css" : "luminoasa.css";
        scene.getStylesheets().setAll(MainApp.class.getResource(css).toExternalForm(),
        MainApp.class.getResource("comun.css").toExternalForm());
    }
    
}
