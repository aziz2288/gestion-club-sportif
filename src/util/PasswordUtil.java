package util;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    private static final String ALGORITHME  = "SHA-256";
    private static final int    TAILLE_SEL  = 16;  // octets
    private static final String SEPARATEUR  = ":";

    /** Classe utilitaire — instanciation interdite */
    private PasswordUtil() {}

    /** Générateur de nombres aléatoires cryptographiquement sûr */
    private static final SecureRandom RANDOM = new SecureRandom();
    
    public static String hacher(String motDePasseClair) {
        if (motDePasseClair == null || motDePasseClair.isEmpty())
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide.");

        // 1. Générer un sel aléatoire unique
        byte[] sel = new byte[TAILLE_SEL];
        RANDOM.nextBytes(sel);

        // 2. Calculer SHA-256(sel + motDePasse)
        byte[] hash = sha256(sel, motDePasseClair);

        // 3. Encoder en Base64 et assembler
        String selB64  = Base64.getEncoder().encodeToString(sel);
        String hashB64 = Base64.getEncoder().encodeToString(hash);

        return selB64 + SEPARATEUR + hashB64;
    }
    
    public static boolean verifier(String motDePasseClair, String hashStocke) {
        if (motDePasseClair == null || hashStocke == null)
            return false;

        // 1. Séparer sel et hash depuis la chaîne stockée
        String[] parties = hashStocke.split(SEPARATEUR);
        if (parties.length != 2) return false; // format invalide

        try {
            byte[] sel         = Base64.getDecoder().decode(parties[0]);
            byte[] hashAttendu  = Base64.getDecoder().decode(parties[1]);

            // 2. Recalculer SHA-256(sel + motDePasseSaisi)
            byte[] hashCalcule = sha256(sel, motDePasseClair);

            // 3. Comparaison en temps constant (évite les timing attacks)
            return comparaisonSecurisee(hashAttendu, hashCalcule);

        } catch (IllegalArgumentException e) {
            // Base64 invalide — hash corrompu en base
            return false;
        }
    }
    
    private static byte[] sha256(byte[] sel, String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHME);

            // Incorporer le sel en premier
            md.update(sel);

            // Puis le mot de passe encodé en UTF-8
            md.update(motDePasse.getBytes(StandardCharsets.UTF_8));

            return md.digest();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256 est garanti par la spec Java SE — cette exception ne peut pas se produire
            throw new RuntimeException("Algorithme SHA-256 indisponible.", e);
        }
    }
    
    private static boolean comparaisonSecurisee(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= (a[i] ^ b[i]); // XOR : 0 si identiques, ≠0 sinon
        }
        return diff == 0;
    }
    
    public static boolean estAssezSolide(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 6) return false;
        boolean aLettre  = false;
        boolean aChiffre = false;
        for (char c : motDePasse.toCharArray()) {
            if (Character.isLetter(c))  aLettre  = true;
            if (Character.isDigit(c))   aChiffre = true;
            if (aLettre && aChiffre)    break;
        }
        return aLettre && aChiffre;
    }
}
