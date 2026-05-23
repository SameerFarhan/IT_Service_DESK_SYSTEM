/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds;

/**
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
    private static UserDAO userDAO;
    private static TicketDAO ticketDAO;
    private static ArticleDAO articleDAO;
    private static UserService userService;
    private static TicketService ticketService;
    private static ArticleService articleService;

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

    @AfterClass
    public static void tearDownClass() {
        db.shutdown();
    }

    // ── User tests ────────────────────────────────────────────────────────────

    @Test
    public void test01_defaultAdminExists() {
        User admin = userDAO.findByCredentials("admin", "admin");
        assertNotNull("Default admin should exist", admin);
        assertEquals("Admin", admin.getRole());
    }

    @Test
    public void test02_defaultAgentExists() {
        User agent = userDAO.findByCredentials("agent1", "agent1");
        assertNotNull("Default agent should exist", agent);
        assertEquals("Agent", agent.getRole());
    }

    @Test
    public void test03_loginWithWrongPassword() {
        User user = userService.login("admin", "wrongpassword");
        assertNull("Login with wrong password should return null", user);
    }

    @Test
    public void test04_loginWithBlankUsername() {
        User user = userService.login("", "admin");
        assertNull("Login with blank username should return null", user);
    }

    @Test
    public void test05_createUserSuccess() {
        String result = userService.createUser(
            "testuser", "pass123", "Employee", "test@test.com", "IT");
        assertNull("createUser should return null on success", result);

        User created = userDAO.findByCredentials("testuser", "pass123");
        assertNotNull("Created user should exist in DB", created);
        assertEquals("Employee", created.getRole());
    }

    @Test
    public void test06_createUserDuplicateUsername() {
        // admin already exists from seed data
        String result = userService.createUser(
            "admin", "newpass", "Employee", "a@a.com", "IT");
        assertNotNull("Duplicate username should return error message", result);
    }

    @Test
    public void test07_createUserShortPassword() {
        String result = userService.createUser(
            "newuser2", "abc", "Employee", "b@b.com", "HR");
        assertNotNull("Short password should return error message", result);
    }

    // ── Ticket tests ──────────────────────────────────────────────────────────

    @Test
    public void test08_createTicketSuccess() {
        User emp = userDAO.findByCredentials("emp1", "emp1");
        assertNotNull(emp);

        String result = ticketService.createTicket(
            "Incident", "Test Ticket", "Test description",
            "HIGH", emp.getId(), emp.getName());
        assertNull("createTicket should return null on success", result);

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse("Ticket list should not be empty", tickets.isEmpty());
    }

    @Test
    public void test09_createTicketBlankTitle() {
        String result = ticketService.createTicket(
            "Incident", "", "Some description", "LOW", 1, "emp1");
        assertNotNull("Blank title should return error message", result);
    }

    @Test
    public void test10_assignTicket() {
        User emp   = userDAO.findByCredentials("emp1", "emp1");
        User agent = userDAO.findByCredentials("agent1", "agent1");
        assertNotNull(emp); assertNotNull(agent);

        ticketService.createTicket("Incident", "Assign Test",
            "Testing assign", "MEDIUM", emp.getId(), emp.getName());

        List<Ticket> tickets = ticketDAO.findByCreator(emp.getId());
        assertFalse(tickets.isEmpty());

        Ticket t = tickets.get(0);
        boolean ok = ticketService.assignTicket(t.getId(), agent.getId(), agent.getName());
        assertTrue("assignTicket should return true", ok);

        Ticket updated = ticketDAO.findById(t.getId());
        assertEquals("Status should be IN_PROGRESS after assign",
            TicketStatus.IN_PROGRESS, updated.getStatus());
    }

    // ── Article tests ─────────────────────────────────────────────────────────

    @Test
    public void test11_knowledgeBaseNotEmpty() {
        List<Article> articles = articleService.getAll();
        assertFalse("Knowledge base should have seed articles", articles.isEmpty());
    }

    @Test
    public void test12_createAndDeleteArticle() {
        String result = articleService.createArticle(
            "Test Article", "Test content for the article.", "General");
        assertNull("createArticle should return null on success", result);

        List<Article> articles = articleService.search("Test Article");
        assertFalse("Search should find the new article", articles.isEmpty());

        Article created = articles.get(0);
        boolean deleted = articleService.deleteArticle(created.getId());
        assertTrue("deleteArticle should return true", deleted);
    }
}