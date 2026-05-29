package sds.service;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author sameerfarhan
 */

public class ServiceMediator {

    private final UserService userService;
    private final TicketService ticketService;
    private final NotificationService notificationService;
    private final ArticleService articleService;

    private static ServiceMediator instance;

    private ServiceMediator() {
        this.userService          = new UserService();
        this.notificationService  = new NotificationService();
        this.articleService       = new ArticleService();
        this.ticketService        = new TicketService();
        // wire observer
        this.ticketService.addObserver(notificationService);
    }

    public static synchronized ServiceMediator getInstance() {
        if (instance == null) instance = new ServiceMediator();
        return instance;
    }

    public UserService        users()         { return userService; }
    public TicketService      tickets()       { return ticketService; }
    public NotificationService notifications() { return notificationService; }
    public ArticleService     articles()      { return articleService; }
}