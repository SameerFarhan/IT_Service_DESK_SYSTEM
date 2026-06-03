/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds;

/**
 * JUnit 4 test suite for the IT Service Desk System.
 *
 * Covers all three layers of the application:
 *   - Database operations (UserDAO, TicketDAO, ArticleDAO)
 *   - Business logic validation (UserService, TicketService, ArticleService)
 *   - Ticket lifecycle (create, assign, update status, resolve, history)
 *
 * A separate Derby database is created in a temp folder for each test run
 * so tests never touch the live application database.
 *
 * @author sameerfarhan
 */

import org.junit.*;
import static org.junit.Assert.*;
import sds.dao.*;
import sds.model.*;
import sds.service.*;
import sds.enums.*;
import java.util.List;

public class ServiceDeskTest {

    private static DatabaseManager db;
    private static UserDAO         userDAO;
    private static TicketDAO       ticketDAO;
    private static ArticleDAO      articleDAO;
    private static UserService     userService;
    private static TicketService   ticketService;
    private static ArticleService  articleService;

    // ── Setup / Teardown ──────────────────────────────────────────────────────

    /**
     * Runs once before all tests.
     * Points Derby at a fresh temp directory so tests use an isolated database.
     */
    @BeforeClass
    public static void setUpClass() {
        System.setProperty("derby.system.home",
            System.getProperty("java.io.tmpdir") + "/sds_test_" + System.currentTimeMillis());
        db             = DatabaseManager.getInstance();
        userDAO        = new UserDAO(db);
        ticketDAO      = new TicketDAO(db);
        articleDAO     = new ArticleDAO(db);
        userService    = new UserService(userDAO);
        ticketService  = new TicketService(ticketDAO, new UserDAO(db));
        articleService = new ArticleService(articleDAO);
    }

    /**
     * Runs once after all tests.
     * Shuts Derby down cleanly so the temp folder can be released.
     */
    @AfterClass
    public static void tearDownClass() {
        db.shutdown();
    }


    // ── User / Authentication Tests ───────────────────────────────────────────

    /**
     * Test 1: The default admin account must exist after database seed.
     * Verifies DatabaseManager seeds the admin account on first run.
     */
    @Test
    public void test01_defaultAdminExists() {
        User admin = userDAO.findByCredentials("admin", "admin");
        assertNotNull("Default admin should exist after DB seed", admin);
        assertEquals("Role must be Admin", "Admin", admin.getRole());
    }

    /**
     * Test 2: The default agent account must exist after database seed.
     * Verifies the seed data creates the sample agent account.
     */
    @Test
    public void test02_defaultAgentExists() {
        User agent = userDAO.findByCredentials("agent1", "agent1");
        assertNotNull("Default agent should exist after DB seed", agent);
        assertEquals("Role must be Agent", "Agent", agent.getRole());
    }

    /**
     * Test 3: Login with a wrong password must return null.
     * Verifies the service rejects incorrect credentials.
     */
    @Test
    public void test03_loginWithWrongPassword() {
        User user = userService.login("admin", "wrongpassword");
        assertNull("Login with wrong password should return null", user);
    }

    /**
     * Test 4: Login with a blank username must return null.
     * Verifies the service applies the blank-username validation rule.
     */
    @Test
    public void test04_loginWithBlankUsername() {
        User user = userService.login("", "admin");
        assertNull("Login with blank username should return null", user);
    }

    /**
     * Test 5: Creating a new Employee account with valid data must succeed.
     * Verifies the user is persisted and retrievable from the database.
     */
    @Test
    public void test05_createUserSuccess() {
        String result = userService.createUser(
            "testuser", "pass123", "Employee", "test@test.com", "IT");
        assertNull("createUser should return null on success", result);

        User created = userDAO.findByCredentials("testuser", "pass123");
        assertNotNull("Created user should exist in DB", created);
        assertEquals("Role must be Employee", "Employee", created.getRole());
    }

    /**
     * Test 6: Creating a user with a duplicate username must be rejected.
     * Verifies the unique constraint is enforced at the service layer.
     */
    @Test
    public void test06_createUserDuplicateUsername() {
        // "admin" already exists from seed data
        String result = userService.createUser(
            "admin", "newpass", "Employee", "a@a.com", "IT");
        assertNotNull("Duplicate username should return an error message", result);
    }

    /**
     * Test 7: Creating a user with a password shorter than 4 characters must fail.
     * Verifies the password length validation rule in UserService.
     */
    @Test
    public void test07_createUserShortPassword() {
        String result = userService.createUser(
            "newuser2", "abc", "Employee", "b@b.com", "HR");
        assertNotNull("Password shorter than 4 chars should return an error message", result);
    }


    // ── Ticket Tests ──────────────────────────────────────────────────────────

    /**
     * Test 8: Creating a ticket with valid data must succeed.
     * Verifies the ticket is saved to the database and retrievable by creator.
     */
    @Test
    public void test08_createTicketSuccess() {
        User emp = userDAO.findByCredentials("emp1", "emp1");
        assertNotNull("emp1 must exist for this test", emp);

        String result = ticketService.createTicket(
            "Incident", "Test Ticket", "Test description",
            "HIGH", emp.getId(), emp.getName());
        assertNull("createTicket should return null on success", result);

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse("Ticket list should not be empty after creation", tickets.isEmpty());
    }

    /**
     * Test 9: Creating a ticket with a blank title must be rejected.
     * Verifies the title validation rule in TicketService.
     */
    @Test
    public void test09_createTicketBlankTitle() {
        String result = ticketService.createTicket(
            "Incident", "", "Some description", "LOW", 1, "emp1");
        assertNotNull("Blank title should return an error message", result);
    }

    /**
     * Test 10: Assigning a ticket to an agent must change its status to IN_PROGRESS.
     * Verifies the assign operation updates both the assigned agent and ticket status.
     */
    @Test
    public void test10_assignTicket() {
        User emp   = userDAO.findByCredentials("emp1", "emp1");
        User agent = userDAO.findByCredentials("agent1", "agent1");
        assertNotNull("emp1 must exist for this test", emp);
        assertNotNull("agent1 must exist for this test", agent);

        ticketService.createTicket("Incident", "Assign Test",
            "Testing assign", "MEDIUM", emp.getId(), emp.getName());

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse("Ticket list must not be empty", tickets.isEmpty());

        Ticket t  = tickets.get(0);
        boolean ok = ticketService.assignTicket(t.getId(), agent.getId(), agent.getName());
        assertTrue("assignTicket should return true", ok);

        Ticket updated = ticketDAO.findById(t.getId());
        assertEquals("Status should be IN_PROGRESS after assignment",
            TicketStatus.IN_PROGRESS, updated.getStatus());
    }


    // ── Knowledge Base Tests ──────────────────────────────────────────────────

    /**
     * Test 11: The knowledge base must contain articles after the database seed.
     * Verifies seed data populates the KNOWLEDGE_BASE table on first run.
     */
    @Test
    public void test11_knowledgeBaseNotEmpty() {
        List<Article> articles = articleService.getAll();
        assertFalse("Knowledge base should have seed articles after DB init",
            articles.isEmpty());
    }

    /**
     * Test 12: Creating and then deleting an article must both succeed.
     * Verifies full create/search/delete lifecycle in the ArticleDAO.
     */
    @Test
    public void test12_createAndDeleteArticle() {
        String result = articleService.createArticle(
            "Test Article", "Test content for the article.", "General");
        assertNull("createArticle should return null on success", result);

        List<Article> articles = articleService.search("Test Article");
        assertFalse("Search should find the newly created article", articles.isEmpty());

        Article created = articles.get(0);
        boolean deleted = articleService.deleteArticle(created.getId());
        assertTrue("deleteArticle should return true on success", deleted);

        // Confirm it is gone from the database
        List<Article> afterDelete = articleService.search("Test Article");
        assertTrue("Article should no longer exist after deletion", afterDelete.isEmpty());
    }


    // ── Extended Ticket Lifecycle Tests ───────────────────────────────────────

    /**
     * Test 13: Resolving a ticket must save the resolution note and set status to RESOLVED.
     * Verifies the full resolution flow including persistence of the resolution text.
     */
    @Test
    public void test13_resolveTicketSavesResolution() {
        User emp = userDAO.findByCredentials("emp1", "emp1");
        assertNotNull("emp1 must exist for this test", emp);

        ticketService.createTicket("Incident", "Resolve Test",
            "This ticket needs resolving", "LOW", emp.getId(), emp.getName());

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse("Ticket list must not be empty", tickets.isEmpty());
        int id = tickets.get(0).getId();

        boolean ok = ticketService.resolveTicket(id, "Fixed by restarting the service.");
        assertTrue("resolveTicket should return true on success", ok);

        Ticket resolved = ticketDAO.findById(id);
        assertEquals("Status must be RESOLVED after resolveTicket",
            TicketStatus.RESOLVED, resolved.getStatus());
        assertNotNull("Resolution note must be saved to the database",
            resolved.getResolution());
        assertTrue("Resolution text must match what was saved",
            resolved.getResolution().contains("Fixed by restarting"));
    }

    /**
     * Test 14: Status counts must add up to the total number of tickets.
     * Verifies the getStatusCounts() query is consistent with the full ticket list.
     */
    @Test
    public void test14_statusCountsSumToTotal() {
        int[] counts = ticketService.getStatusCounts();
        assertEquals("getStatusCounts must return an array of 4 values", 4, counts.length);

        int sum   = counts[0] + counts[1] + counts[2] + counts[3];
        int total = ticketDAO.findAll().size();

        assertEquals("Sum of all status counts must equal total ticket count", total, sum);
    }

    /**
     * Test 15: Updating a ticket's status must create a history record.
     * Verifies the TICKET_HISTORY table is written to on every status change.
     */
    @Test
    public void test15_statusChangeCreatesHistoryRecord() {
        User emp = userDAO.findByCredentials("emp1", "emp1");
        assertNotNull("emp1 must exist for this test", emp);

        ticketService.createTicket("Problem", "History Test",
            "Track this ticket's history", "MEDIUM", emp.getId(), emp.getName());

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse("Ticket list must not be empty", tickets.isEmpty());
        int id = tickets.get(0).getId();

        ticketService.updateStatus(id, TicketStatus.IN_PROGRESS,
            "agent1", "Starting work on this issue");

        List<Object[]> history = ticketService.getHistory(id);
        assertFalse("History must not be empty after a status change", history.isEmpty());

        // Verify the recorded new status is correct
        Object[] latestEntry = history.get(0);
        assertEquals("History record must show IN_PROGRESS as the new status",
            "IN_PROGRESS", latestEntry[1].toString());
    }
}