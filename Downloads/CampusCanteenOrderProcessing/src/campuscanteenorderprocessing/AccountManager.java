
package campuscanteenorderprocessing;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AccountManager {

    private static final String FILE_NAME = "accounts.txt";

    // Register a new account
    public static boolean register(String name, String username,
                                   String password) throws IOException {

        Path file = Paths.get(FILE_NAME);

        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file)) {

                String[] account = line.split("\\|", -1);

                if (account.length == 3 &&
                    account[0].equals(username)) {
                    return false;
                }
            }
        }

        String hashedPassword = hashPassword(password);

        String record = username + "|" + name + "|" + hashedPassword;

        Files.write(file,
                (record + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);

        return true;
    }

    // Verify login credentials
    public static boolean login(String username, String password)
            throws IOException {

        Path file = Paths.get(FILE_NAME);

        if (!Files.exists(file)) {
            return false;
        }

        String hashedPassword = hashPassword(password);

        for (String line : Files.readAllLines(file)) {

            String[] account = line.split("\\|", -1);

            if (account.length == 3 &&
                account[0].equals(username) &&
                account[2].equals(hashedPassword)) {

                return true;
            }
        }

        return false;
    }

    // Hash password
    private static String hashPassword(String password) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(
                    password.getBytes(StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
