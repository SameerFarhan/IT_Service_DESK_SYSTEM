/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import java.util.List;
import sds.dao.NotificationDAO;
import sds.dao.UserDAO;
import sds.model.Notification;
import sds.model.Ticket;

/**
 *
 * @author sameerfarhan
 */
public class NotificationService implements TicketEventObserver {

    private final NotificationDAO notifDAO;
    private final UserDAO         userDAO;

    public NotificationService() {
        this.notifDAO = new NotificationDAO();
        this.userDAO  = new UserDAO();
    }

    // ── TicketEventObserver implementation ────────────────────────────────────

    @Override
    public void onTicketCreated(Ticket t) {
        String msg = "🎫 New ticket #" + t.getId() + ": \"" + truncate(t.getTitle(), 40) +
                     "\" submitted by " + t.getCreatedByName() + " [" + t.getPriority() + "]";
        notifyAllAdmins(msg, "TICKET_CREATED");
    }

    @Override
    public void onTicketAssigned(Ticket t, String agentName) {
        // Notify the employee
        push(t.getCreatedById(),
             "👤 Your ticket #" + t.getId() + " \"" + truncate(t.getTitle(), 35) +
             "\" has been assigned to agent " + agentName + ".",
             "TICKET_ASSIGNED");

        // Notify the assigned agent
        if (t.getAssignedToId() != null) {
            push(t.getAssignedToId(),
                 "👤 Ticket #" + t.getId() + " \"" + truncate(t.getTitle(), 35) +
                 "\" has been assigned to you by Admin. Priority: " + t.getPriority() + ".",
                 "TICKET_ASSIGNED");
        }
    }

    @Override
    public void onStatusChanged(Ticket t, String changedBy) {
        String status = t.getStatus().display();
        // Notify employee
        push(t.getCreatedById(),
             "🔄 Your ticket #" + t.getId() + " status changed to " + status +
             " by " + changedBy + ".",
             "STATUS_CHANGED");
        // Notify admins
        notifyAllAdmins("🔄 Ticket #" + t.getId() + " \"" + truncate(t.getTitle(), 30) +
             "\" status → " + status + " (by " + changedBy + ")",
             "STATUS_CHANGED");
    }

    @Override
    public void onTicketResolved(Ticket t) {
        // Notify employee
        push(t.getCreatedById(),
             "✅ Great news! Your ticket #" + t.getId() + " \"" + truncate(t.getTitle(), 35) +
             "\" has been resolved.",
             "RESOLVED");
        // Notify admins
        notifyAllAdmins("✅ Ticket #" + t.getId() + " \"" + truncate(t.getTitle(), 30) +
             "\" resolved by agent " + t.getAssignedToName() + ".",
             "RESOLVED");
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public List<Notification> getForUser(int userId) {
        return notifDAO.findByUser(userId);
    }

    public int getUnreadCount(int userId) {
        return notifDAO.countUnread(userId);
    }

    public void markAllRead(int userId) {
        notifDAO.markAllRead(userId);
    }

    public void markRead(int notifId) {
        notifDAO.markRead(notifId);
    }

    public void clearAll(int userId) {
        notifDAO.clearAll(userId);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void push(int userId, String message, String type) {
        notifDAO.create(userId, message, type);
    }

    private void notifyAllAdmins(String message, String type) {
        userDAO.findAll().stream()
            .filter(u -> "Admin".equals(u.getRole()))
            .forEach(u -> push(u.getId(), message, type));
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
