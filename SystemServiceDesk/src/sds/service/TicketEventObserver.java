/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sds.service;

import sds.model.Ticket;

/**
 *
 * @author sameerfarhan
 */
public interface TicketEventObserver {

    /** Called when a new ticket is submitted by an employee. */
    void onTicketCreated(Ticket ticket);

    /** Called when an admin assigns a ticket to an agent. */
    void onTicketAssigned(Ticket ticket, String agentName);

    /** Called when an agent changes the status of a ticket. */
    void onStatusChanged(Ticket ticket, String changedBy);

    /** Called when an agent resolves or closes a ticket. */
    void onTicketResolved(Ticket ticket);
}
