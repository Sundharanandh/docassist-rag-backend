import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;


public class LocalSecrets {

    public static void main(String[] args) {

        SecureRandom random = new SecureRandom();

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        byte[] bytes = new byte[32];

        for (String user : List.of("A", "B")) {

            random.nextBytes(bytes);

            String password = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

            System.out.println("Password " + user + " = " + password);

            System.out.println("DOCASSIST_HASH_" + user + "=" + encoder.encode(password));
        }

        random.nextBytes(bytes);

        System.out.println("DOCASSIST_JWT_SECRET=" + Base64.getEncoder().encodeToString(bytes));
    }
}