package edu.classproject.tracking.adapter;

/**
 * Represents a dispatch event in the format published by Team 12's dispatch module.
 * (This is the "Adaptee" — the incompatible interface we cannot modify.)
 */
public class DispatchEvent {
    public final String orderRef;
    public final String driverRef;
    public final long epochMillis;
    public final String status; // "PICKED_UP" | "COMPLETED" | "FAILED"

    public DispatchEvent(String orderRef, String driverRef, long epochMillis, String status) {
        this.orderRef    = orderRef;
        this.driverRef   = driverRef;
        this.epochMillis = epochMillis;
        this.status      = status;
    }
}
