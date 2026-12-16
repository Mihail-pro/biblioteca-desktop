package md.ceiti.biblioteca.model;

import javafx.beans.property.*;

import javax.print.DocFlavor;
import java.time.Year;

public class Carte {
    public static final int AN_MINIM = 1450;

    private final IntegerProperty id = new SimpleIntegerProperty(this, "id", 0);
    private final StringProperty titlu = new SimpleStringProperty(this, "titlu", "");
    private final StringProperty autor = new SimpleStringProperty(this, "autor", "");
    private final IntegerProperty an = new SimpleIntegerProperty(this, "an", Year.now().getValue());
    private final BooleanProperty disponibila = new SimpleBooleanProperty(this, "disponibila", true);

    public Carte() {

    }
    public Carte(String titlu, String autor, int an, boolean disponibila) {
        this(0, titlu, autor, an, disponibila);
    }

    public Carte(int id, String titlu, String autor, int an, boolean disponibila) {
        setId(id);
        setTitlu(titlu);
        setAutor(autor);
        setAn(an);
        setDisponibila(disponibila);
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public StringProperty titluProperty() {
        return titlu;
    }

    public String getTitlu() {
        return titlu.get();
    }

    public void setTitlu(String titlu) {
        this.titlu.set(titlu);
    }

    public StringProperty autorProperty() {
        return autor;
    }

    public String getAutor() {
        return autor.get();
    }

    public void setAutor(String autor) {
        this.autor.set(autor);
    }

    public IntegerProperty anProperty() {
        return an;
    }

    public int getAn() {
        return an.get();
    }

    public void setAn(int an) {
        this.an.set(an);
    }

    public BooleanProperty disponibilaProperty() {
        return  disponibila;
    }

    public boolean isDisponibila() {
        return disponibila.get();
    }

    public void setDisponibila(boolean disponibila) {
        this.disponibila.set(disponibila);
    }

    public static  String valideazaTitlu(String titlu) {
        if (titlu == null || titlu.isBlank()) {
            return "Titlul nu poate fi gol";
        } else {
            return "";
        }
    }

    public static String valideazaAn(String text) {
        int anCurent = Year.now().getValue();
        String mesaj = "Anul trebuie să fie între " + AN_MINIM + " și " + anCurent + ".";
        if (text == null || text.isBlank()) {
            return mesaj;
        }
        try {
            int valoare = Integer.parseInt(text.trim());
            if (valoare < AN_MINIM || valoare > anCurent) {
                return mesaj;
            } else {
                return "";
            }
        } catch (NumberFormatException e) {
            return "Anul trebuie să fie un număr întreg.";
        }
    }

    @Override
    public String toString() {
        return getTitlu() + " (" + getAutor() + ", " + getAn() + " )";
    }
 }
