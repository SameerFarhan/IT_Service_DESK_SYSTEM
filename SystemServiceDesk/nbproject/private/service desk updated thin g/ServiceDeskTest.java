        // Initialise database and services once before all tests
package sds.test;

import org.junit.*;
import static org.junit.Assert.*;
import sds.dao.*;
import sds.model.*;
import sds.enums.*;
import sds.service.*;

public class ServiceDeskTest {

    private static UserDAO userDAO;
    private static TicketDAO ticketDAO;
    private static UserService userService;
    private static TicketService ticketService;

    @BeforeClass
    public static void setUp() {
        // Initialise database and services once before all tests
        DatabaseManager.getInstance();
        userDAO      = DAOFactory.getInstance().getUserDAO();
        ticketDAO    = DAOFactory.getInstance().getTicketDAO();
        userService  = new UserService();
        ticketService = new TicketService();
    }

    // ─── Test 1: Save user to database ───────────────────────────────────
    @Test
    public void testSaveUser() {
        System.out.println("TEST 1: Save user to database");
        boolean result = userDAO.save("testemployee", "pass123", "Employee");
        assertTrue("User should be saved successfully", result);

        // Cleanup
        User saved = userDAO.findByName("testemployee");
        if (saved != null) userDAO.delete(saved.getId());
    }

    // ─── Test 2: Find user by name ────────────────────────────────────────
    @Test
    public void testFindUserByName() {
        System.out.println("TEST 2: Find user by name");
        userDAO.save("searchuser", "pass123", "Employee");

        User found = userDAO.findByName("searchuser");
        assertNotNull("User should be found by name", found);
        assertEquals("Username should match", "searchuser", found.getName());

        // Cleanup
        userDAO.delete(found.getId());
    }

    // ─── Test 3: Save ticket to database ─────────────────────────────────
    @Test
    public void testSaveTicket() {
        System.out.println("TEST 3: Save ticket to database");

        // Create temp employee
        userDAO.save("ticketcreator", "pass123", "Employee");
        Employee emp = (Employee) userDAO.findByName("ticketcreator");
        assertNotNull("Employee must exist to create ticket", emp);

        Ticket ticket = new Incident(0, "Test Ticket",
            "Test description", Priority.HIGH, emp);
        boolean result = ticketDAO.save(ticket);
        assertTrue("Ticket should be saved successfully", result);

        // Cleanup
        Ticket saved = ticketDAO.findAll()
            .stream()
            .filter(t -> t.getTitle().equals("Test Ticket"))
            .findFirst()
            .orElse(null);
        if (saved != null) ticketDAO.delete(saved.getId());
        userDAO.delete(emp.getId());
    }

    // ─── Test 4: Find ticket by ID ────────────────────────────────────────
    @Test
    public void testFindTicketById() {
        System.out.println("TEST 4: Find ticket by ID");

        // Create temp employee and ticket
        userDAO.save("finderuser", "pass123", "Employee");
        Employee emp = (Employee) userDAO.findByName("finderuser");
        assertNotNull(emp);

        Ticket ticket = new Incident(0, "Find Me",
            "Test description", Priority.MEDIUM, emp);
        ticketDAO.save(ticket);

        // Find the saved ticket
        Ticket saved = ticketDAO.findAll()
            .stream()
            .filter(t -> t.getTitle().equals("Find Me"))
            .findFirst()
            .orElse(null);

        assertNotNull("Ticket should be found", saved);
        Ticket found = ticketDAO.findById(saved.getId());
        assertNotNull("Ticket should be retrievable by ID", found);
        assertEquals("Ticket title should match", "Find Me", found.getTitle());

        // Cleanup
        ticketDAO.delete(saved.getId());
        userDAO.delete(emp.getId());
    }

    // ─── Test 5: Delete user ──────────────────────────────────────────────
    @Test
    public void testDeleteUser() {
        System.out.println("TEST 5: Delete user");
        userDAO.save("deleteuser", "pass123", "Agent");

        User user = userDAO.findByName("deleteuser");
        assertNotNull("User should exist before deletion", user);

        boolean deleted = userDAO.delete(user.getId());
        assertTrue("User should be deleted successfully", deleted);

        User afterDelete = userDAO.findByName("deleteuser");
        assertNull("User should not exist after deletion", afterDelete);
    }

    // ─── Test 6: Login with valid credentials ─────────────────────────────
    @Test
    public void testLoginValidCredentials() {
        System.out.println("TEST 6: Login with valid credentials");
        userDAO.save("loginuser", "securepass", "Employee");

        User user = userService.login("loginuser", "securepass");
        assertNotNull("Login should succeed with correct credentials", user);
        assertEquals("Logged in user should match", "loginuser", user.getName());

        // Cleanup
        userDAO.delete(user.getId());
    }

    // ─── Test 7: Login with invalid credentials ───────────────────────────
    @Test
    public void testLoginInvalidCredentials() {
        System.out.println("TEST 7: Login with invalid credentials");
        User user = userService.login("wronguser", "wrongpass");
        assertNull("Login should fail with incorrect credentials", user);
    }

    // ─── Test 8: SLA breach logic ─────────────────────────────────────────
    @Test
    public void testSLABreachLogic() {
        System.out.println("TEST 8: SLA breach logic");

        // High priority = 24 hours
        SLA highSLA = new SLA(24);
        assertFalse("SLA should not be breached at 20 hours",
            highSLA.isBreached(20));
        assertTrue("SLA should be breached at 25 hours",
            highSLA.isBreached(25));

        // Low priority = 72 hours
        SLA lowSLA = new SLA(72);
        assertFalse("SLA should not be breached at 70 hours",
            lowSLA.isBreached(70));
        assertTrue("SLA should be breached at 73 hours",
            lowSLA.isBreached(73));
    }

    @AfterClass
    public static void tearDown() {
        // Close database connection after all tests
        DatabaseManager.getInstance().closeConnection();
    }
}