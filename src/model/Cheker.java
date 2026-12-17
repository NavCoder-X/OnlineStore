package model;

import java.util.regex.Pattern;
import java.util.Locale;

public class Cheker {
    // mail [nome] . [qualcosa] @ [dominio] . [qualcosa] . [domain tipo .com . yahoo ecc](>=2)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9_+-]+(?:\\.[A-Za-z0-9_+-]+)*@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^\\+?[0-9]{8,15}$");
    private static final Pattern CF_PATTERN = Pattern.compile("^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$");
    private static final Pattern IVA_PATTERN = Pattern.compile("^[0-9]{11}$");

    public boolean validEmail(String email){
        if(email == null || email.isBlank()) return false;
        email = email.trim();
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public boolean validCodiceFiscale(String codiceFiscale){
        if(codiceFiscale == null || codiceFiscale.isBlank()) return false;
        codiceFiscale = codiceFiscale.trim().toUpperCase(Locale.ROOT);
        return CF_PATTERN.matcher(codiceFiscale).matches();
    }

    public boolean validTelefono(String telefono){
        if(telefono == null || telefono.isBlank()) return false;
        telefono = telefono.trim();
        telefono = telefono.replaceAll(" ","");
        return TELEFONO_PATTERN.matcher(telefono).matches();
    }

    public boolean validIVA(String IVA){
        if(IVA == null || IVA.isBlank()) return false;
        IVA = IVA.trim();
        return IVA_PATTERN.matcher(IVA).matches();
    }
}
