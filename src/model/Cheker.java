package model;

import java.util.regex.Pattern;

public class Cheker {
    // mail [nome] . [qualcosa] @ [dominio] . [qualcosa] . [domain tipo .com . yahoo ecc](>=2)
    private static final String EMAIL_REGEX = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
            + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

    private static final String TELEFONO_REGEX = "^\\+?[0-9]{8,15}$";

    private static final String CF_REGEX = "^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]";

    private static final String IVA_REGEX = "[0-9]{11}";

    private static boolean validate(String input, String regex) {
        Pattern pattern = Pattern.compile(regex);
        return pattern.matcher(input).matches();
    }

    public boolean validEmail(String email){
        if(email == null || email.isBlank()) return false;
        email = email.trim();
        return validate(email,EMAIL_REGEX);
    }

    public boolean validCodiceFiscale(String codiceFiscale){
        if(codiceFiscale == null || codiceFiscale.isBlank()) return false;
        codiceFiscale = codiceFiscale.trim().toUpperCase();
        return validate(codiceFiscale,CF_REGEX);
    }

    public boolean validTelefono(String telefono){
        if(telefono == null || telefono.isBlank()) return false;
        telefono = telefono.trim();
        telefono = telefono.replaceAll(" ","");
        return validate(telefono,TELEFONO_REGEX);
    }

    public boolean validIVA(String IVA){
        if(IVA == null || IVA.isBlank()) return false;
        IVA = IVA.trim();
        return validate(IVA,IVA_REGEX);
    }
}
