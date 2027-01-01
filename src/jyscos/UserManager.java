package jyscos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;

/**
 * This class looks after the user accounts that the login screen uses. Passwords are never
 * stored as text. Each account keeps a random "salt" and a SHA-256 hash of the
 * salt plus the password, so the file does not show the passwords. It
 * does no window work, so it can be tested on its own.
 *
 * Student number: 21327332
 */
public class UserManager {

    private static final String USER_FILE = "users.txt";
    private static final String SEPARATOR = "|";
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 6;

    private ArrayList<String> usernames = new ArrayList<String>();
    private ArrayList<String> salts = new ArrayList<String>();
    private ArrayList<String> hashes = new ArrayList<String>();
    private String folder;

    /**
     * This creates a user manager.
     *
     * @param folder the folder the users file is kept in
     * @throws IllegalArgumentException if the folder name is empty
     */
    public UserManager(String folder) {
        if (folder == null || folder.trim().isEmpty()) {
            throw new IllegalArgumentException("Folder name cannot be empty.");
        }
        this.folder = folder.trim();
    }

    /** @return true if at least one account exists */
    public boolean hasUsers() {
        return !usernames.isEmpty();
    }

    /**
     * This creates a new account. It is only kept in memory, so call {@link #save()} to keep it.
     *
     * @param username the new username (3 or more characters, no spaces, no "|")
     * @param password the new password (6 or more characters)
     * @throws IllegalArgumentException if the username or password is not allowed,
     *         or the username is already taken
     */
    public void register(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        String name = username.trim().toLowerCase();
        if (name.length() < MIN_USERNAME_LENGTH) {
            throw new IllegalArgumentException("Username must be at least " + MIN_USERNAME_LENGTH + " characters.");
        }
        if (name.contains(" ") || name.contains(SEPARATOR)) {
            throw new IllegalArgumentException("Username cannot contain spaces or the | character.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (usernames.contains(name)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        String salt = makeSalt();
        usernames.add(name);
        salts.add(salt);
        hashes.add(hash(salt, password));
    }

    /**
     * This checks a username and password.
     *
     * @param username the username typed in (upper/lower case does not matter)
     * @param password the password typed in
     * @return true if they match an account
     */
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        int index = usernames.indexOf(username.trim().toLowerCase());
        if (index < 0) {
            return false;
        }
        byte[] typed = hash(salts.get(index), password).getBytes();
        byte[] stored = hashes.get(index).getBytes();
        return MessageDigest.isEqual(typed, stored);
    }

    /** This makes 16 random bytes, written as 32 hex characters. */
    private static String makeSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    /** This hashes the salt and then the password together with SHA-256. */
    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest((salt + password).getBytes("UTF-8")));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available.", e);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 is not available.", e);
        }
    }

    /**
     * This turns bytes into lower case hexadecimal text so they can be saved in a file.
     *
     * @param bytes the bytes to convert
     * @return the hexadecimal text
     */
    private static String toHex(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (byte b : bytes) {
            text.append(String.format("%02x", b));
        }
        return text.toString();
    }

    /**
     * This writes all the accounts to the users file.
     *
     * @throws IOException if the file cannot be written
     */
    public void save() throws IOException {
        File dir = new File(folder);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create the folder " + folder);
        }
        PrintWriter out = new PrintWriter(new FileWriter(new File(folder, USER_FILE)));
        try {
            for (int i = 0; i < usernames.size(); i++) {
                out.println(usernames.get(i) + SEPARATOR + salts.get(i) + SEPARATOR + hashes.get(i));
            }
        } finally {
            out.close();
        }
    }

    /**
     * This reads the accounts from the users file. A missing file means there are no accounts
     * yet. Lines that cannot be understood are skipped.
     *
     * @throws IOException if the file exists but cannot be read
     */
    public void load() throws IOException {
        usernames.clear();
        salts.clear();
        hashes.clear();
        File file = new File(folder, USER_FILE);
        if (!file.exists()) {
            return;
        }
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 3 && !parts[0].isEmpty() && !usernames.contains(parts[0])) {
                    usernames.add(parts[0]);
                    salts.add(parts[1]);
                    hashes.add(parts[2]);
                }
                line = in.readLine();
            }
        } finally {
            in.close();
        }
    }
}
