package jyscos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Unit tests for UserManager: creating accounts, logging in, and keeping the
 * accounts in a file without storing the passwords as text. Each test uses its
 * own temporary folder, so the real data folder is never touched.
 *
 * Student number: 21327332
 */
public class UserManagerTest {

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private String folder;
    private UserManager users;

    @Before
    public void setUp() {
        folder = temp.getRoot().getPath();
        users = new UserManager(folder);
    }

    private List<String> readUserLines() throws IOException {
        return Files.readAllLines(new File(folder, "users.txt").toPath(), StandardCharsets.UTF_8);
    }

    @Test(expected = IllegalArgumentException.class)
    public void aBlankFolderNameIsRejected() {
        new UserManager("  ");
    }

    @Test
    public void aNewManagerHasNoUsers() {
        assertFalse(users.hasUsers());
    }

    @Test
    public void loadingWhenThereIsNoFileGivesNoUsers() throws IOException {
        users.load();
        assertFalse(users.hasUsers());
    }

    // ---------- creating accounts ----------

    @Test
    public void aValidAccountCanBeCreated() {
        users.register("ann", "secret1");
        assertTrue(users.hasUsers());
    }

    @Test(expected = IllegalArgumentException.class)
    public void aTooShortUsernameIsRejected() {
        users.register("an", "secret1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void aUsernameWithASpaceIsRejected() {
        users.register("ann lee", "secret1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void aUsernameWithThePipeCharacterIsRejected() {
        users.register("ann|lee", "secret1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void aTooShortPasswordIsRejected() {
        users.register("ann", "12345");
    }

    @Test(expected = IllegalArgumentException.class)
    public void aMissingUsernameOrPasswordIsRejected() {
        users.register(null, "secret1");
    }

    @Test
    public void aUsernameCannotBeTakenTwiceEvenInADifferentCase() {
        users.register("ann", "secret1");
        try {
            users.register("  ANN ", "another1");
            assertTrue("should have been rejected", false);
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already taken"));
        }
    }

    // ---------- logging in ----------

    @Test
    public void theRightPasswordLogsIn() {
        users.register("ann", "secret1");
        assertTrue(users.login("ann", "secret1"));
    }

    @Test
    public void aWrongPasswordIsRefused() {
        users.register("ann", "secret1");
        assertFalse(users.login("ann", "secret2"));
        assertFalse(users.login("ann", "Secret1"));
        assertFalse(users.login("ann", ""));
    }

    @Test
    public void anUnknownUsernameIsRefused() {
        users.register("ann", "secret1");
        assertFalse(users.login("bob", "secret1"));
    }

    @Test
    public void missingValuesAreRefusedWithoutCrashing() {
        users.register("ann", "secret1");
        assertFalse(users.login(null, "secret1"));
        assertFalse(users.login("ann", null));
    }

    @Test
    public void theUsernameIgnoresCaseAndSurroundingSpaces() {
        users.register("Ann", "secret1");
        assertTrue(users.login("ANN", "secret1"));
        assertTrue(users.login("  ann  ", "secret1"));
    }

    // ---------- the users file ----------

    @Test
    public void accountsSurviveSavingAndLoading() throws IOException {
        users.register("ann", "secret1");
        users.register("bob", "hunter22");
        users.save();

        UserManager reloaded = new UserManager(folder);
        reloaded.load();
        assertTrue(reloaded.hasUsers());
        assertTrue(reloaded.login("ann", "secret1"));
        assertTrue(reloaded.login("bob", "hunter22"));
        assertFalse(reloaded.login("ann", "hunter22"));
    }

    @Test
    public void thePasswordIsNotWrittenToTheFile() throws IOException {
        users.register("ann", "secret1");
        users.save();
        for (String line : readUserLines()) {
            assertFalse(line.contains("secret1"));
        }
    }

    @Test
    public void thePasswordIsHashedWithARandomSaltSoTwoEqualPasswordsLookDifferent() throws IOException {
        users.register("ann", "samepass1");
        users.register("bob", "samepass1");
        users.save();
        List<String> lines = readUserLines();
        assertEquals(2, lines.size());
        String[] first = lines.get(0).split("\\|");
        String[] second = lines.get(1).split("\\|");
        assertEquals(3, first.length);
        assertNotEquals(first[1], second[1]);   // different salts
        assertNotEquals(first[2], second[2]);   // so different hashes
        assertEquals(64, first[2].length());    // SHA-256 as hex
    }

    @Test
    public void savingCreatesTheFolderIfItDoesNotExist() throws IOException {
        String newFolder = new File(folder, "does/not/exist").getPath();
        UserManager other = new UserManager(newFolder);
        other.register("ann", "secret1");
        other.save();
        assertTrue(new File(newFolder, "users.txt").exists());
    }

    @Test
    public void damagedLinesInTheFileAreSkipped() throws IOException {
        users.register("ann", "secret1");
        users.save();
        List<String> lines = readUserLines();
        lines.add("junk");
        lines.add("");
        lines.add("||");
        Files.write(new File(folder, "users.txt").toPath(), lines, StandardCharsets.UTF_8);

        UserManager reloaded = new UserManager(folder);
        reloaded.load();
        assertTrue(reloaded.login("ann", "secret1"));
    }

    @Test
    public void aFileWithOnlyDamagedLinesGivesNoUsers() throws IOException {
        Files.write(new File(folder, "users.txt").toPath(), "junk\n||\n".getBytes(StandardCharsets.UTF_8));
        users.load();
        assertFalse(users.hasUsers());
    }
}
