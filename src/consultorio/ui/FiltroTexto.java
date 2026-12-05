package consultorio.ui;

import java.awt.Toolkit;
import java.util.regex.Pattern;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/**
 * Filtro de escritura: limita la cantidad de caracteres y solo deja pasar
 * los caracteres permitidos. Funciona al teclear y al pegar texto.
 */
public class FiltroTexto extends DocumentFilter {

    public static final String LETRAS_Y_ESPACIOS = "[\\p{L} ]";
    public static final String LETRAS_Y_NUMEROS = "[A-Za-z0-9]";
    public static final String DIGITOS = "[0-9]";
    public static final String FECHA = "[0-9/]";
    public static final String HORA = "[0-9:]";
    public static final String CORREO = "[\\w.+@-]";
    public static final String CUALQUIERA = "(?s).";

    private final int maximo;
    private final Pattern caracter;
    private final boolean mayusculas;

    public FiltroTexto(int maximo, String regexCaracter, boolean mayusculas) {
        this.maximo = maximo;
        this.caracter = Pattern.compile(regexCaracter);
        this.mayusculas = mayusculas;
    }

    /** Pone el filtro en un campo de texto o área de texto. */
    public static void aplicar(JTextComponent componente, int maximo, String regexCaracter,
            boolean mayusculas) {
        ((AbstractDocument) componente.getDocument())
                .setDocumentFilter(new FiltroTexto(maximo, regexCaracter, mayusculas));
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
            throws BadLocationException {
        replace(fb, offset, 0, texto, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int longitud, String texto, AttributeSet attr)
            throws BadLocationException {
        if (texto == null) {
            texto = "";
        }
        boolean rechazado = false;
        StringBuilder limpio = new StringBuilder();
        for (char c : texto.toCharArray()) {
            if (caracter.matcher(String.valueOf(c)).matches()) {
                limpio.append(mayusculas ? Character.toUpperCase(c) : c);
            } else {
                rechazado = true;
            }
        }
        int disponible = Math.max(0, maximo - (fb.getDocument().getLength() - longitud));
        if (limpio.length() > disponible) {
            limpio.setLength(disponible);
            rechazado = true;
        }
        if (rechazado) {
            Toolkit.getDefaultToolkit().beep();
        }
        if (limpio.length() > 0 || longitud > 0) {
            super.replace(fb, offset, longitud, limpio.toString(), attr);
        }
    }
}
