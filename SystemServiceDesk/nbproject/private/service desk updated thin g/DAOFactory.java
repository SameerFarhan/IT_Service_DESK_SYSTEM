package sds.dao;

public class DAOFactory {

    // Singleton instance
    private static DAOFactory instance;

    // DAO instances
    private UserDAO userDAO;
    private TicketDAO ticketDAO;

    // Private constructor - Singleton + Factory pattern
    private DAOFactory() {
        this.userDAO   = new UserDAO();
        this.ticketDAO = new TicketDAO();
    }

    // Get single instance of DAOFactory
    public static DAOFactory getInstance() {
        if (instance == null) {
            instance = new DAOFactory();
        }
        return instance;
    }

    // Factory methods
    public UserDAO getUserDAO() {
        return userDAO;
    }

    public TicketDAO getTicketDAO() {
        return ticketDAO;
    }
}